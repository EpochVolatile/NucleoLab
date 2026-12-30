package com.nucleolab.ocean;

import com.nucleolab.isotope.*;
import com.nucleolab.physics.apps.SourceModel;
import com.nucleolab.team.Access;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import static com.nucleolab.ocean.SeaLab.*;
import static com.nucleolab.physics.ocean.OceanModel.CABLE;
import static com.nucleolab.physics.ocean.OceanModel.*;

/** One sealed microcell per line. No automation port and no rebasing an isotope's clock. */
public final class OpticalLine extends BlockEntity {
    public enum Mode { NO_CELL, WEAK, BROKEN, SHALLOW, SINGLE, PAIR, COINCIDENCE, READY }
    private ItemStack module=ItemStack.EMPTY;
    private Mode mode=Mode.NO_CELL;
    private int count,depth,recordDepth;
    private long last=-1;
    public OpticalLine(BlockPos p,BlockState s){super(SENSOR.get(),p,s);}
    public int exposure(){return count;}
    public Mode mode(){return mode;}
    public int depth(){return depth;}
    public int signal(){return count*15/RECORD;}
    public SourceLot lot(){return SourceLot.read(module);}
    static boolean usable(ItemStack stack,long time){
        if(!Isotopes.module(stack))return false;
        var lot=SourceLot.read(stack);
        return lot.epoch()<=time && lot.isotope().family==SourceModel.Family.DIRECT
                && powered(lot.isotope().fe(lot.remaining(time)));
    }
    private double power(long now){
        var lot=lot();
        return lot==null || now<lot.epoch()?0:lot.isotope().fe(lot.remaining(now));
    }
    void install(ItemStack stack){
        if(!module.isEmpty())throw new IllegalStateException("occupied optical line");
        module=stack.split(1);
        setChanged();
    }
    boolean intact(ServerLevel l){
        if(isRemoved() || !l.getBlockState(worldPosition.below()).isFaceSturdy(l,worldPosition.below(),Direction.UP))return false;
        for(int h=1;h<=CABLE;h++)if(!Mooring.riser(l.getBlockState(worldPosition.above(h)),h))return false;
        return true;
    }
    private int column(ServerLevel l){
        int d=CABLE+1;
        while(d<RANGE && Seafloor.wet(l.getBlockState(worldPosition.above(d))))d++;
        return d;
    }
    private boolean available(ServerLevel l){
        return usable(module,l.getGameTime()) && intact(l) && column(l)>=DEEP;
    }
    private boolean partner(ServerLevel l,OpticalLine line){
        return Access.mayConnect(this,line.worldPosition) && Access.mayConnect(line,worldPosition) && line.available(l);
    }
    /** Evaluate local geometry against loaded neighbours only. Never retain a chunk or a peer. */
    private Mode coincident(ServerLevel l){
        int x=worldPosition.getX(),z=worldPosition.getZ();
        var peers=new ArrayList<OpticalLine>();
        for(int i=(x-14)>>4;i<=((x+14)>>4);i++)for(int j=(z-14)>>4;j<=((z+14)>>4);j++){
            var c=l.getChunkSource().getChunkNow(i,j);
            if(c==null)continue;
            for(var b:c.getBlockEntities().values())if(b instanceof OpticalLine line && line!=this){
                int dx=line.worldPosition.getX()-x, dz=line.worldPosition.getZ()-z;
                int r=dx*dx+dz*dz;
                if(r<16||r>196||Math.abs(line.worldPosition.getY()-worldPosition.getY())>8||!partner(l,line))continue;
                for(var first:peers){
                    if(triangle(dx,dz,first.worldPosition.getX()-x,first.worldPosition.getZ()-z)
                            && Math.abs(first.worldPosition.getY()-line.worldPosition.getY())<=8
                            && Access.mayConnect(first,line.worldPosition)&&Access.mayConnect(line,first.worldPosition))
                        return Mode.COINCIDENCE;
                }
                peers.add(line);
            }
        }
        return peers.isEmpty()?Mode.SINGLE:Mode.PAIR;
    }
    // The work lights indicate cell power. The separate foot and the animated
    // flashes show coincidence status. Change only the four markers on a transition.
    private void markers(ServerLevel l,boolean enabled){
        for(int h=2;h<=CABLE;h+=2){
            var p=worldPosition.above(h);
            var s=l.getBlockState(p);
            if(Mooring.riser(s,h)&&s.getValue(Mooring.LIVE)!=enabled)
                l.setBlock(p,s.setValue(Mooring.LIVE,enabled),2);
        }
    }
    void tick(ServerLevel l){
        long now=l.getGameTime();
        if(now==last || Math.floorMod(now+worldPosition.getX()*7L+worldPosition.getZ(),PERIOD)!=0)return;
        last=now;
        int before=signal();
        depth=column(l);
        if(module.isEmpty())mode=Mode.NO_CELL;
        else if(!powered(power(now)))mode=Mode.WEAK;
        else if(!intact(l))mode=Mode.BROKEN;
        else if(depth<DEEP)mode=Mode.SHALLOW;
        else if(count>=RECORD)mode=Mode.READY;
        else mode=coincident(l);
        if(mode==Mode.COINCIDENCE){
            count=Math.min(RECORD,count+com.nucleolab.physics.ocean.OceanModel.exposure(depth,power(now)));
            if(count==RECORD){mode=Mode.READY;recordDepth=depth;}
            setChanged();
        }
        markers(l,mode!=Mode.NO_CELL&&mode!=Mode.WEAK&&mode!=Mode.BROKEN);
        boolean live=mode==Mode.COINCIDENCE||mode==Mode.READY;
        if(getBlockState().getValue(Mooring.LIVE)!=live)
            l.setBlock(worldPosition,getBlockState().setValue(Mooring.LIVE,live),3);
        if(before!=signal())l.updateNeighbourForOutputSignal(worldPosition,BASE.get());
    }
    public Component status(){
        return msg("state",msg("mode."+mode.ordinal()),count,RECORD);
    }
    public Component detail(){
        return msg("depth",depth,noise(Math.max(0,depth-CABLE/2)),lot()==null?"–":lot().isotope().label());
    }
    public Component report(){return msg("report",status(),detail());}

    /** Surface winch and local diver share this same server-side transaction. */
    public void service(ServerPlayer actor,ItemStack input){
        if(!(level instanceof ServerLevel l)||!active(actor)||!Access.write(actor,this)||l.getBlockEntity(worldPosition)!=this)return;
        if(input.is(Items.SHEARS) && !module.isEmpty()){
            var removed=module; module=ItemStack.EMPTY;
            mode=Mode.NO_CELL;
            markers(l,false);
            if(getBlockState().getValue(Mooring.LIVE))l.setBlock(worldPosition,getBlockState().setValue(Mooring.LIVE,false),3);
            setChanged();
            give(actor,removed);
            actor.displayClientMessage(msg("removed"),true);
        }else if(input.is(Items.PAPER) && count>=RECORD){
            if(recordDepth>0){
                com.nucleolab.museum.Archive.observe(actor,com.nucleolab.museum.Piece.ABYSS,"abyss",recordDepth,count,0);
                com.nucleolab.museum.Archive.particle(actor,com.nucleolab.physics.collider.StandardModelParticle.MUON_NEUTRINO,"sea",recordDepth,count);
            }
            count=0;
            recordDepth=0;
            mode=module.isEmpty()?Mode.NO_CELL:Mode.SINGLE;
            if(getBlockState().getValue(Mooring.LIVE))l.setBlock(worldPosition,getBlockState().setValue(Mooring.LIVE,false),3);
            setChanged();
            l.updateNeighbourForOutputSignal(worldPosition,BASE.get());
            input.shrink(1);
            give(actor,TRACE.toStack());
            award(actor,"track");
            actor.displayClientMessage(msg("printed"),true);
        }else if(module.isEmpty()&&usable(input,l.getGameTime())){
            install(input);
            actor.displayClientMessage(msg("linked"),true);
        }else actor.displayClientMessage(report(),true);
    }
    void unload(ServerLevel l){
        var s=module;module=ItemStack.EMPTY;
        if(!s.isEmpty())Block.popResource(l,worldPosition,s);
    }
    @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider r){
        super.saveAdditional(t,r);
        if(!module.isEmpty())t.put("cell",module.save(r));
        t.putInt("exposure",count);
        if(recordDepth>0)t.putInt("recordDepth",recordDepth);
        t.putLong("lastObservation",last);
    }
    @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider r){
        super.loadAdditional(t,r);
        module=ItemStack.parseOptional(r,t.getCompound("cell"));
        count=Math.clamp(t.getInt("exposure"),0,RECORD);
        recordDepth=count==RECORD?t.getInt("recordDepth"):0;
        last=t.getLong("lastObservation");
    }
}
