package com.nucleolab.expedition;

import com.nucleolab.team.Access;
import com.nucleolab.physics.expedition.FieldPower;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.radiation.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import static com.nucleolab.expedition.Expedition.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

/** Local autonomous recorder. Downstream FE is pulled on demand, never simulated in absent chunks. */
public final class Outpost extends BlockEntity implements RadiationEmitter {
    private final Cells cells=new Cells();
    private ItemStack slate=ItemStack.EMPTY;
    private boolean hold, reserve=true, active;
    private long served, uninterrupted, exported;
    private int signal, sent;
    private long transferAt=-1;

    private final IEnergyStorage output=new Outlet(null);
    private final class Outlet implements IEnergyStorage {
        private final com.nucleolab.light.Feed load;
        private Outlet(com.nucleolab.light.Feed receiver){load=receiver;}
        @Override public int receiveEnergy(int n, boolean simulate) { return 0; }
        @Override public boolean canReceive() { return false; }
        @Override public boolean canExtract() {
            if(!(level instanceof ServerLevel world)||isRemoved()||!cells.hasDrawer()||hold)return false;
            if(load==null)return Access.exposed(Outpost.this);
            var p=load.getBlockPos();
            return !load.isRemoved()&&load.getLevel()==world&&world.isLoaded(p)&&world.getBlockEntity(p)==load
                    &&world.isLoaded(worldPosition)&&world.getBlockEntity(worldPosition)==Outpost.this
                    &&worldPosition.distManhattan(p)==1
                    &&supply(Direction.fromDelta(p.getX()-worldPosition.getX(),p.getY()-worldPosition.getY(),
                    p.getZ()-worldPosition.getZ()))!=null
                    &&!com.nucleolab.command.PlannedPlacement.reserved(world,worldPosition)
                    &&Access.maySupply(Outpost.this,p)&&Access.mayConnect(load,worldPosition);
        }
        @Override public int getEnergyStored() { return cells.charge(); }
        @Override public int getMaxEnergyStored() { return cells.hasDrawer()?FieldPower.CAPACITY:0; }
        @Override public int extractEnergy(int n, boolean simulate) {
            if (n<=0 || !canExtract()) return 0;
            long now=level.getGameTime();
            if (!simulate) account(now);
            int budget=64-(now==transferAt?sent:0);
            int available=simulate?cells.previewCharge(now,true):cells.charge();
            int free=Math.max(0,available-(reserve?FieldPower.CAPACITY/4:0));
            int paid=Math.min(n,Math.min(budget,free));
            if (!simulate && paid>0) {
                if (transferAt!=now) { sent=0; transferAt=now; }
                cells.pay(paid);
                exported+=paid;
                sent+=paid;
                setChanged();
            }
            return paid;
        }
    }

    /** A named internal lighting load still shares the reserve and rate of the anonymous FE port. */
    public IEnergyStorage lighting(com.nucleolab.light.Feed feed){return new Outlet(feed);}

    Outpost(BlockPos p,BlockState s) { super(STATION.get(),p,s); }
    public IEnergyStorage supply(Direction side) {
        return side==null || side==Direction.DOWN || side==getBlockState().getValue(HORIZONTAL_FACING).getOpposite()
                ? output : null;
    }
    public long served() { return served; }
    public long uninterrupted() { return uninterrupted; }
    public long exported() { return exported; }
    public boolean active() { return active; }
    public int charge() { return cells.charge(); }
    public int signal() { return signal; }
    public Transect survey() { return Transect.read(slate); }
    @Override public Optional<PointRadiationSource> emission() {
        if (isRemoved() || level==null) return Optional.empty();
        return cells.emission(level.getGameTime(),RadiationField.center(worldPosition));
    }
    @Override public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel world) {
            account(world.getGameTime());
            world.scheduleTick(worldPosition,getBlockState().getBlock(),1);
        }
    }

    private void account(long now) {
        long n=cells.elapsed(now);
        long run=cells.advance(now,true);
        if (n<=0) return;
        served+=run;
        active=run==n;
        uninterrupted=active?uninterrupted+n:0;
        if (!cells.empty() || run>0) setChanged();
    }

    private void display(ServerLevel world) {
        if (isRemoved()) return;
        var state=getBlockState();
        int fitted=TerminalMesh.sockets(cells);
        var changed=state.setValue(OutpostBlock.FITTED,fitted).setValue(LIT,active).setValue(OCCUPIED,!slate.isEmpty());
        if (changed!=state) world.setBlock(worldPosition,changed,Block.UPDATE_ALL);
        int value=FieldPower.signal(cells.charge());
        if (value!=signal) {
            signal=value;
            world.updateNeighbourForOutputSignal(worldPosition,state.getBlock());
        }
    }

    /** The adjacent dock settles the recorder before charging the actual removable drawer. */
    boolean accepts(KiloDock dock){
        return level instanceof ServerLevel&&!isRemoved()&&!dock.isRemoved()&&dock.getLevel()==level
                &&worldPosition.equals(dock.terminal())&&Access.maySupply(dock,worldPosition)
                &&Access.mayConnect(dock,worldPosition)&&!hold&&cells.hasDrawer();
    }
    int headroom(KiloDock dock){
        if(!accepts(dock))return 0;
        account(level.getGameTime());
        return cells.intake();
    }
    boolean deposit(KiloDock dock,int n){
        if(n<=0||!accepts(dock)||n>cells.intake())return false;
        cells.topUp(n);
        setChanged();
        return true;
    }

    boolean installed(){return cells.hasDrawer();}
    void drawDock(int amount){cells.pay(amount);setChanged();}

    void tickSite(ServerLevel world) {
        if (isRemoved()) return;
        account(world.getGameTime());
        display(world);
        world.scheduleTick(worldPosition,getBlockState().getBlock(),10);
    }

    public boolean insert(ItemStack offered) {
        if (!(level instanceof ServerLevel world) || isRemoved()) return false;
        account(world.getGameTime());
        var record=Transect.read(offered);
        if (record!=null) {
            if (!active || !slate.isEmpty() || !record.full()) return false;
            slate=offered.split(1);
        } else if (!cells.insert(offered,world.getGameTime())) return false;
        display(world);
        setChanged();
        return true;
    }

    void fit(ServerPlayer user,ItemStack held) {
        boolean data=held.is(SLATE.get());
        var line=Transect.read(held);
        if (data && (line==null || !line.full())) {
            user.displayClientMessage(say("incomplete"),true);
            return;
        }
        if (insert(held)) {
            if (data) award(user,"archive");
            user.displayClientMessage(say(data?"archived":"installed",cells.charge()),true);
        } else user.displayClientMessage(say(data && !active?"needSitePower":"busy"),true);
    }

    public void open(ServerPlayer player) {
        account(player.serverLevel().getGameTime());
        if (player.openMenu(new SimpleMenuProvider((id,inv,u)->new OutpostMenu(id,inv,this),
                getBlockState().getBlock().getName())).isPresent() && player.containerMenu instanceof OutpostMenu menu)
            menu.recognizeShift();
    }

    boolean change(ServerPlayer player,int action) {
        var world=player.serverLevel();
        account(world.getGameTime());
        ItemStack take=ItemStack.EMPTY;
        switch (action) {
            case 0,1 -> hold=action==1;
            case 2,3 -> reserve=action==3;
            case 4 -> take=cells.eject(false);
            case 5 -> take=cells.eject(true);
            case 6 -> { take=slate; slate=ItemStack.EMPTY; }
            default -> { return false; }
        }
        if (action>=4 && take.isEmpty()) return false;
        if (!take.isEmpty() && !player.addItem(take)) player.drop(take,false);
        if (cells.empty()) {
            active=false;
            uninterrupted=0;
        }
        setChanged();
        display(world);
        return true;
    }

    void spill(ServerLevel world) {
        account(world.getGameTime());
        var media=slate;
        slate=ItemStack.EMPTY;
        for (var stack:List.of(media,cells.eject(true),cells.eject(false)))
            if (!stack.isEmpty()) Containers.dropItemStack(world,worldPosition.getX()+.5,worldPosition.getY()+.5,
                    worldPosition.getZ()+.5,stack);
    }

    void sample(OutpostMenu data) {
        long now=level.getGameTime();
        data.put(0,cells.charge());
        data.put(1,cells.hasDrawer()?1:0);
        data.put(2,cells.type());
        data.put(3,(int)Math.round(1000*cells.output(now)));
        data.put(4,active?1:0);
        data.put(5,hold?1:0);
        data.put(6,reserve?1:0);
        data.wide(7,served);
        data.wide(11,uninterrupted);
        data.wide(15,exported);
        data.pair(19,cells.lifetime(now));
        var record=survey();
        data.put(21,record==null?0:record.points().size());
        data.put(43,record!=null && record.dimension().equals(level.dimension().location())?1:0);
        if (record!=null) for (int i=0;i<record.points().size();i++) {
            var spot=record.points().get(i);
            int offset=22+i*7;
            data.pair(offset,spot.pos().getX());
            data.put(offset+2,spot.pos().getY());
            data.pair(offset+3,spot.pos().getZ());
            data.pair(offset+5,Float.floatToIntBits((float)spot.rate()));
        }
    }

    @Override protected void saveAdditional(CompoundTag t,HolderLookup.Provider r) {
        super.saveAdditional(t,r);
        cells.save(t,r);
        if (!slate.isEmpty()) t.put("archive",slate.save(r));
        t.putLong("served",served);
        t.putLong("continuous",uninterrupted);
        t.putLong("exported",exported);
        t.putBoolean("hold",hold);
        t.putBoolean("reserve",reserve);
        t.putBoolean("logging",active);
        t.putLong("transferAt",transferAt);
        t.putInt("sent",sent);
    }
    @Override protected void loadAdditional(CompoundTag t,HolderLookup.Provider r) {
        super.loadAdditional(t,r);
        cells.load(t,r);
        slate=ItemStack.parseOptional(r,t.getCompound("archive"));
        served=Math.max(0,t.getLong("served"));
        uninterrupted=Math.clamp(t.getLong("continuous"),0,served);
        exported=Math.max(0,t.getLong("exported"));
        hold=t.getBoolean("hold");
        reserve=!t.contains("reserve") || t.getBoolean("reserve");
        active=t.getBoolean("logging");
        transferAt=t.getLong("transferAt");
        sent=Math.clamp(t.getInt("sent"),0,64);
    }
}
