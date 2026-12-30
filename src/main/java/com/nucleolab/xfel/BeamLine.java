package com.nucleolab.xfel;

import com.nucleolab.facility.*;
import com.nucleolab.museum.*;
import com.nucleolab.physics.xfel.FreeElectronLaser;
import com.nucleolab.physics.xfel.FreeElectronLaser.*;
import com.nucleolab.process.ProcessRecipe;
import com.nucleolab.team.Access;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.*;

import static com.nucleolab.xfel.Xfel.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

public final class BeamLine extends Instrument {
    public enum State { IDLE, READY, COOLING, OFF_BAND, PULSE, GAIN, POWER, RUNNING, COMPLETE, FULL, MISSING, WAITING, RESET, INPUT }
    private State state=State.IDLE;
    private int k=190,fs=30,cold,ticks,duration,price,cycles;
    private Sample sample=Sample.TARGET;
    private Spectrum beam=FreeElectronLaser.predict(k,fs);
    private SitePlan.Fault fault;
    private boolean running,repeat,trip,commissioned;
    private int inspectedAgo;
    private UUID operator;
    private ProcessRecipe exposure;

    public BeamLine(BlockPos p,BlockState s){super(UNIT.get(),p,s,160000);}
    static void ports(RegisterCapabilitiesEvent e){
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK,UNIT.get(),(lab,side)->lab.energyPort());
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK,UNIT.get(),(lab,side)->lab.itemPort());
    }
    @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player p){return new BeamMenu(id,inv,this);}
    public PhotonHall hall(){return PhotonHall.of(getBlockState().getValue(HORIZONTAL_FACING).getOpposite());}
    public State state(){return state;}
    public boolean running(){return running;}
    public int cycles(){return cycles;}
    public int progress(){return ticks;}
    public Spectrum beam(){return beam;}
    public Sample sample(){return sample;}
    public SitePlan.Fault fault(){return fault;}
    @Override public boolean protect(ServerLevel l,java.util.function.Consumer<BlockPos> mark){
        return hall().protect(l,worldPosition,mark);
    }
    @Override public boolean asleep(){return state==State.WAITING;}

    public void demonstrate(){
        if(commissioned)return;
        commissioned=true;
        bins.setStackInSlot(0,SPECIMEN.toStack());
        charge(160000);
        setChanged();
    }
    private void tune(int value,int length){
        k=Math.clamp(value,100,235);
        fs=Math.clamp(length,10,80);
        beam=FreeElectronLaser.predict(k,fs);
    }
    private ProcessRecipe request(ServerLevel l){
        var r=ProcessRecipe.find(l,CONSOLE.get(),slot(0),slot(1));
        if(r==null || r.products().size()!=2 || !r.products().get(1).is(MOVIE.get()))return null;
        var product=r.products().getFirst();
        if(product.is(MAP.get()))sample=Sample.TARGET;
        else if(product.is(ARMOUR.get()))sample=Sample.CLADDING;
        else if(product.is(COIL.get()))sample=Sample.TAPE;
        else return null;
        duration=r.ticks();price=r.fe();
        return r;
    }
    private void pause(State reason){
        state=reason;
        lit(false);
    }
    private boolean available(ServerLevel l,boolean inspect){
        var layout=hall();
        var unloaded=layout.outside(l,worldPosition);
        if(unloaded!=null)fault=new SitePlan.Fault(unloaded,net.minecraft.world.level.block.Blocks.AIR,true);
        else if(inspect || fault!=null || asleep()){
            fault=layout.inspect(l,worldPosition);
            inspectedAgo=0;
        }
        if(fault==null)return true;
        if(fault.asleep())pause(State.WAITING);
        else{
            if(running || repeat){
                trip=true;running=repeat=false;operator=null;
                setChanged();
            }
            pause(State.MISSING);
        }
        return false;
    }
    private boolean window(){
        if(!beam.saturated())pause(State.GAIN);
        else if(!sample.inBand(beam))pause(State.OFF_BAND);
        else if(!sample.resolved(beam))pause(State.PULSE);
        else return true;
        return false;
    }
    @Override public void tick(ServerLevel l){
        boolean demand=running || repeat && !slot(0).isEmpty();
        long time=l.getGameTime();
        if(!demand && !getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)
                && Math.floorMod(time+worldPosition.asLong(),20)!=0)return;
        if(!available(l,!demand || !running || ++inspectedAgo>=10 || ticks+1>=duration))return;
        var r=request(l);
        if(r==null){
            running=false;operator=null;
            pause(!slot(2).isEmpty() || !slot(3).isEmpty()?State.COMPLETE:slot(0).isEmpty() && slot(1).isEmpty()?State.IDLE:State.INPUT);
            return;
        }
        if(trip){pause(State.RESET);return;}
        if(!slot(2).isEmpty() || !slot(3).isEmpty()){pause(State.FULL);return;}
        if(!tuning.getAsBoolean())tune(sample.tune,sample.fs);
        if(!window())return;
        if(!demand){pause(State.READY);return;}
        if(exposure!=null && exposure!=r)ticks=0;
        if(ticks>=duration)ticks=0;
        exposure=r;running=true;
        if(com.nucleolab.team.Utility.required(this)&&!com.nucleolab.team.Utility.adjacent(this)){pause(State.POWER);return;}
        pull(l,Math.min(160000,price+2400));
        if(!cooling.getAsBoolean())cold=FreeElectronLaser.COLD_TICKS;
        if(cold<FreeElectronLaser.COLD_TICKS){
            if(charge()<40){pause(State.POWER);return;}
            charge(charge()-40);cold++;
            pause(State.COOLING);return;
        }
        // Require the entire balance before starting RF. Debit only the exact
        // integer share of this frame. A restart cannot duplicate prepaid work.
        int remaining=price-(int)((long)price*ticks/duration);
        if(charge()<remaining){pause(State.POWER);return;}
        if(FreeElectronLaser.linacGeV(FreeElectronLaser.MODULES,FreeElectronLaser.kelvin(cold))<8)return;
        if(ticks==0 || ticks%20==0){
            var screen=worldPosition.offset(hall().stage().subtract(hall().desk()));
            if(l.getBlockEntity(screen) instanceof Stage stage)stage.pulse(sample.ordinal(),k,fs,ticks*1000/duration);
        }
        lit(true);state=State.RUNNING;
        charge(charge()-r.specification().debit(ticks));
        if(++ticks<duration)return;
        var outputs=r.produce(slot(0),0,1);
        var film=outputs.get(1);
        film.set(SHOT.get(),new Movie.Shot(sample,k,fs));
        var p=operator==null?null:l.getServer().getPlayerList().getPlayer(operator);
        if(p!=null && p.level()==l && p.isAlive() && !p.isSpectator() && Access.right(p,worldPosition)==com.nucleolab.team.AccessPolicy.Right.WRITE){
            Archive.signed(p,film,Piece.MOVIE,"xfel",beam.keV(),fs);
            Archive.particle(p,com.nucleolab.physics.collider.StandardModelParticle.PHOTON,"xfel",beam.keV(),fs);
        }else if(Museum.collect.getAsBoolean()){
            film.set(Museum.STAMP.get(),new Stamp(Piece.MOVIE.id(),"xfel","",l.getServer().overworld().getGameTime(),
                    beam.keV(),fs,0));
        }
        for(int i=0;i<r.inputs().size();i++)bins.extractItem(i,1,false);
        bins.setStackInSlot(2,outputs.getFirst());
        bins.setStackInSlot(3,film);
        ticks=0;cycles++;exposure=null;running=false;operator=null;
        pause(State.COMPLETE);
        l.playSound(null,worldPosition,SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.BLOCKS,.7f,1.7f);
        setChanged();
    }
    @Override protected void cancel(){
        running=repeat=false;
        operator=null;exposure=null;ticks=0;
        pause(State.IDLE);setChanged();
    }
    @Override public boolean button(ServerPlayer p,int id){
        if(!near(p) || !Access.write(p,this))return false;
        if(id==BeamMenu.TAKE){take(p,false);return true;}
        if(id==BeamMenu.RETURN){take(p,true);return true;}
        if(id==BeamMenu.REPEAT){
            repeat=!repeat;
            if(repeat)trip=false;
            setChanged();return true;
        }
        if(id==BeamMenu.START){
            if(running){running=repeat=false;pause(State.READY);setChanged();return true;}
            if(!available(p.serverLevel(),true))return false;
            if(request(p.serverLevel())==null){pause(State.INPUT);return false;}
            if(!slot(2).isEmpty() || !slot(3).isEmpty()){pause(State.FULL);return false;}
            if(!tuning.getAsBoolean())tune(sample.tune,sample.fs);
            if(!window())return false;
            trip=false;running=true;operator=p.getUUID();setChanged();return true;
        }
        if(running || ticks>0 || repeat)return false;
        switch(id){
            case BeamMenu.K_MINUS->tune(k-5,fs);
            case BeamMenu.K_PLUS->tune(k+5,fs);
            case BeamMenu.SHORTER->tune(k,FreeElectronLaser.nextDuration(fs,-1));
            case BeamMenu.LONGER->tune(k,FreeElectronLaser.nextDuration(fs,1));
            case BeamMenu.PRESET->{
                if(request(p.serverLevel())==null)sample=Sample.values()[(sample.ordinal()+1)%Sample.values().length];
                tune(sample.tune,sample.fs);
            }
            default->{return false;}
        }
        if(fault==null && !trip && window())state=State.READY;
        setChanged();return true;
    }
    @Override public int meter(int i){
        var point=fault==null?BlockPos.ZERO:fault.pos();
        return switch(i){
            case 0->state.ordinal();case 1->k;case 2->fs;case 3->cold;case 4->ticks&65535;case 5->ticks>>>16;
            case 6->duration&65535;case 7->duration>>>16;case 8->charge()&65535;case 9->charge()>>>16;
            case 10->price&65535;case 11->price>>>16;case 12->sample.ordinal();
            case 13->(running?1:0)|(repeat?2:0)|(trip?4:0);
            case 14->point.getX()&65535;case 15->point.getX()>>16;case 16->point.getY();
            case 17->point.getZ()&65535;case 18->point.getZ()>>16;
            case 19->fault==null?0:BuiltInRegistries.BLOCK.getId(fault.block())&65535;
            case 20->fault==null?0:BuiltInRegistries.BLOCK.getId(fault.block())>>>16;
            case 21->cycles&32767;
            default->0;
        };
    }
    public static Component describe(State state){return text("state."+state.name().toLowerCase(Locale.ROOT));}
    @Override public Component first(){return describe(state);}
    @Override public Component second(){
        if(fault!=null)return fault.asleep()?text("asleep",fault.pos().toShortString()):
                text("need",fault.block().getName(),fault.pos().toShortString());
        return text("hud",Stamp.format(beam.keV()),fs,charge());
    }
    @Override protected void saveAdditional(CompoundTag n,HolderLookup.Provider r){
        super.saveAdditional(n,r);
        n.putInt("K",k);n.putInt("fs",fs);n.putInt("cold",cold);n.putInt("exposure",ticks);
        n.putInt("cycles",cycles);n.putBoolean("on",running);n.putBoolean("auto",repeat);
        n.putBoolean("trip",trip);n.putBoolean("demo",commissioned);
        if(operator!=null)n.putUUID("observer",operator);
    }
    @Override protected void loadAdditional(CompoundTag n,HolderLookup.Provider r){
        super.loadAdditional(n,r);
        tune(n.getInt("K"),n.getInt("fs"));
        cold=Math.clamp(n.getInt("cold"),0,FreeElectronLaser.COLD_TICKS);
        ticks=Math.clamp(n.getInt("exposure"),0,71999);cycles=n.getInt("cycles");
        running=n.getBoolean("on");repeat=n.getBoolean("auto");trip=n.getBoolean("trip");commissioned=n.getBoolean("demo");
        operator=n.hasUUID("observer")?n.getUUID("observer"):null;
        exposure=null;duration=0;fault=null;state=State.IDLE;
    }
}
