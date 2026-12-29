package com.nucleolab.grid;

import com.nucleolab.server.Performance;
import com.nucleolab.team.Access;

import com.nucleolab.climate.ClimateUnit;
import com.nucleolab.light.Feed;
import com.nucleolab.physics.climate.Dispatch;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

import static com.nucleolab.grid.GridBlock.*;
import static com.nucleolab.physics.climate.Dispatch.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

/** One local island. No wireless range, chunk tickets or per-tick cable scans. */
public final class Inverter extends BlockEntity {
    public enum State { IDLE, LINE, BATTERY, SHORT, CONFLICT, LIMIT, BORDER, FEEDBACK }
    private static final Priority[] TIERS=Priority.values();
    private boolean isolated, paused, pushed, busy, locked;
    // A cold buffer of unknown origin, pushed FE and removable cells never earn town credit.
    private int unverified;
    private int stored, reserve=25, cursor, signal;
    private long delivered, spent, loss, imported;
    private State state=State.IDLE;
    private int branches, length, capacity, charge, added, drained, line, seconds=-1;
    private final int[] requests=new int[3], paid=new int[3];
    private final long[] critical=new long[8];
    private int samples, sampleAt;

    private final IEnergyStorage inlet=new IEnergyStorage() {
        @Override public boolean canReceive() {
            return !isRemoved() && !busy && !standby() && pushed && !isolated && level instanceof ServerLevel world && !locked(world);
        }
        @Override public int receiveEnergy(int max, boolean test) {
            if (max<=0 || !canReceive()) return 0;
            int n=Math.min(LINK-stored,max);
            if (!test && n>0) accept(n,false);
            return n;
        }
        @Override public int extractEnergy(int n, boolean test) { return 0; }
        @Override public boolean canExtract() { return false; }
        @Override public int getEnergyStored() { return stored; }
        @Override public int getMaxEnergyStored() { return LINK; }
    };

    Inverter(BlockPos p, BlockState s) { super(Grid.BOARD.get(),p,s); }
    private boolean port(Direction side) {
        Direction front=getBlockState().getValue(FACE);
        return side==Direction.DOWN || side==front.getOpposite() || side==front.getClockWise();
    }
    public IEnergyStorage input(Direction side) { return side==null || port(side) ? inlet : null; }
    public int signal() { return signal; }
    public int bankCharge(){return charge;}
    public int bankCapacity(){return capacity;}
    public int lastDelivery(){return paid[0]+paid[1]+paid[2];}
    public long delivered() { return delivered; }
    public long spent() { return spent; }
    public long imported() { return imported; }
    public long loss() { return loss; }
    public State state() { return state; }

    @Override public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel world) world.scheduleTick(worldPosition,getBlockState().getBlock(),1);
    }
    private Frame rack(ServerLevel world) {
        var face=getBlockState().getValue(FACE);
        var next=worldPosition.relative(face.getCounterClockWise());
        return world.isLoaded(next) && world.getBlockEntity(next) instanceof Frame f
                && f.getBlockState().getValue(FACE)==face && Access.mayConnect(this,next) ? f : null;
    }
    private boolean locked(ServerLevel world) {
        for (var side:Direction.values()) {
            var near=worldPosition.relative(side);
            if (world.isLoaded(near) && world.getBlockState(near).getSignal(world,near,side)>0) return true;
        }
        return false;
    }
    private void accept(int amount,boolean nuclear) {
        if(!nuclear)unverified=stored+amount;
        stored+=amount;
        imported+=amount;
        setChanged();
    }
    private void draw(ServerLevel world,int target) {
        if (pushed || locked || isolated || target<=stored) return;
        for (var d:Direction.values()) {
            if (!port(d)) continue;
            var near=worldPosition.relative(d);
            if (!world.isLoaded(near) || !Access.mayConnect(this,near)) continue;
            var turbine=ClimateUnit.turbine(world.getBlockEntity(near));
            var source=turbine!=null ? turbine :
                    world.getCapability(Capabilities.EnergyStorage.BLOCK,near,d.getOpposite());
            if (source==null || !source.canExtract()) continue;
            int n=target-stored;
            int got=Math.clamp(source.extractEnergy(n,false),0,n);
            if (got>0) accept(got,turbine!=null);
            if (stored>=target || isRemoved()) return;
        }
    }

    /** The only electrical connections to the trunk are the sockets below it.
     * At an unloaded continuation stop the ENTIRE island instead of silently
     * demoting a hidden critical branch or overlooking a second inverter. */
    private final GridTopology topology=new GridTopology();
    private State trace(ServerLevel world,List<Branch> taps) {
        int cached=topology.restore(world,taps);
        if(cached>=0){length=cached;return State.IDLE;}
        topology.begin();
        var state=scan(world,taps);
        if(state==State.IDLE)topology.keep(world,taps,length);
        return state;
    }
    private State scan(ServerLevel world, List<Branch> taps) {
        var first=worldPosition.above();
        var seen=new HashSet<BlockPos>();
        var queue=new ArrayDeque<BlockPos>();
        if (!topology.loaded(world,first)) return State.BORDER;
        if (!world.getBlockState(first).is(Grid.BUS.get())) return State.IDLE;
        seen.add(first);
        queue.add(first);
        while (!queue.isEmpty()) {
            var next=queue.removeFirst();
            length++;
            if (length>TRUNK) return State.LIMIT;
            var here=world.getBlockState(next);
            var socket=next.below();
            if (!topology.loaded(world,socket)) return State.BORDER;
            var below=world.getBlockState(socket);
            if (below.is(Grid.HUB.get()) && !socket.equals(worldPosition)) return State.CONFLICT;
            if (below.is(Grid.TAP.get()) && world.getBlockEntity(socket) instanceof Branch tap) {
                taps.add(tap);
                if (taps.size()>BRANCHES) return State.LIMIT;
            }
            for (var side:Direction.values()) {
                var near=next.relative(side);
                if (seen.contains(near)) continue;
                if (!topology.loaded(world,near)) {
                    if ((Bus.mask(here) & 1<<side.ordinal())!=0) return State.BORDER;
                    continue;
                }
                if (world.getBlockState(near).is(Grid.BUS.get())) {
                    seen.add(near);
                    queue.addLast(near);
                }
            }
        }
        return State.IDLE;
    }

    private boolean backfeed(ServerLevel world, Branch tap) {
        var sink=tap.getBlockPos().below();
        if (pushed || isolated || locked) return false;
        for (var d:Direction.values()) {
            if (!port(d) || !worldPosition.relative(d).equals(sink)) continue;
            if (tap.priority(world)>=TIERS.length) return false;
            var out=world.getCapability(Capabilities.EnergyStorage.BLOCK,sink,d.getOpposite());
            var in=world.getCapability(Capabilities.EnergyStorage.BLOCK,sink,Direction.UP);
            return out!=null && out.canExtract() && in!=null && in.canReceive();
        }
        return false;
    }

    private record Load(Branch tap, Priority tier, int need, IEnergyStorage input, Branch bank) {
        int deliver(ServerLevel world,int available,boolean clean) {
            if (available<=0 || tap.isRemoved()) return 0;
            int got;
            if (bank!=null) {
                if (bank.isRemoved()) return 0;
                bank.record(world,available);
                got=available;
            } else if(clean && world.isLoaded(tap.getBlockPos().below()) && world.getBlockEntity(tap.getBlockPos().below()) instanceof Feed feed
                    &&feed.input(Direction.UP)==input) {
                got=feed.metered(available);
           } else got=Math.clamp(input.receiveEnergy(available,false),0,available);
            tap.record(world,got);
            return got;
        }
    }
    private void measure(ServerLevel world,Branch tap,List<Load> loads) {
        int index=tap.priority(world);
        if (index>=TIERS.length) return;
        var p=tap.getBlockPos().below();
        if (!world.isLoaded(p)) return;
        var be=world.getBlockEntity(p);
        if (be instanceof Inverter) return;
        if (!Access.mayConnect(this,tap.getBlockPos()) || !Access.mayConnect(this,p)) return;
        if (be instanceof Branch bank && bank.loadBank()) {
            int need=Dispatch.testRate(bank.setting())*PERIOD;
            if (need>0) loads.add(new Load(tap,TIERS[index],need,null,bank));
        } else {
            var input=be instanceof AnchorEntity anchor?anchor.gridPort():world.getCapability(Capabilities.EnergyStorage.BLOCK,p,Direction.UP);
            if (input==null || !input.canReceive()) return;
            int ask=be instanceof Feed feed ? Math.min(BUS,feed.requestedInput()) : BUS;
            if (ask<=0) return;
            int need=Math.clamp(input.receiveEnergy(ask,true),0,ask);
            if (need>0) loads.add(new Load(tap,TIERS[index],need,input,null));
        }
    }

    public boolean standby() {return state==State.BORDER;}

    // A cold start can occur just before an onLoad tick. Both enter here, so
    // a second anchor or a queued block tick cannot settle an extra interval.
    private long wakeUntil;
    void wake(ServerLevel world){
        long now=world.getGameTime();
        if(busy || isRemoved() || now<wakeUntil)return;
        wakeUntil=now+PERIOD;
        tickGrid(world);
    }
    void dispatchIfDue(ServerLevel world) {
        long delay=wakeUntil-world.getGameTime();
        if(delay>0 && delay<=PERIOD) {
            world.scheduleTick(worldPosition,getBlockState().getBlock(),(int)delay);
            return;
        }
        tickGrid(world);
    }

    void tickGrid(ServerLevel world) {
        if (isRemoved() || busy) return;
        busy=true;
        long sample=Performance.begin(world,Performance.Part.GRID,worldPosition.asLong());
        try {
            Arrays.fill(requests,0);
            Arrays.fill(paid,0);
            locked=locked(world);
            length=added=drained=line=0;
            var taps=new ArrayList<Branch>();
            state=trace(world,taps);
            if(!world.isLoaded(worldPosition.relative(getBlockState().getValue(FACE).getCounterClockWise())))state=State.BORDER;
            if (state==State.IDLE) for (var tap:taps) {
                if(!world.isLoaded(tap.getBlockPos().below())) { state=State.BORDER; break; }
                if (backfeed(world,tap)) { state=State.FEEDBACK; break; }
            }
            branches=taps.size();
            if(state==State.BORDER){
                world.scheduleTick(worldPosition,getBlockState().getBlock(),PERIOD);
                return;
            }
            var frame=rack(world);
            charge=frame==null ? 0 : frame.stored();
            capacity=frame==null ? 0 : frame.capacity();
            if (state==State.IDLE) {
                var loads=new ArrayList<Load>();
                for (var tap:taps) measure(world,tap,loads);
                for (var load:loads) requests[load.tier.ordinal()]+=load.need;
                int demand=requests[0]+requests[1]+requests[2];
                int free=paused ? 0 : capacity-charge;
                int target=Math.min(BUS,demand+Math.min(CHARGE,free));
                draw(world,target);
                var window=new Window(isolated || locked ? 0 : stored,charge,Dispatch.reserve(reserve,capacity));
                boolean rotate=false;
                for (var tier:TIERS) {
                    var row=new ArrayList<Load>();
                    for (var load:loads) if (load.tier==tier) row.add(load);
                    for (int i=0;i<row.size();i++) {
                        var load=row.get((cursor+i)%row.size());
                        int quote=window.quote(tier,load.need);
                        int paidNow=load.deliver(world,quote,line>=unverified&&!isolated&&!locked&&quote<=stored-line);
                        var receipt=window.settle(tier,paidNow);
                        line+=receipt.line();
                        paid[tier.ordinal()]+=paidNow;
                        if (row.size()>1 && paidNow<load.need) rotate=true;
                    }
                }
                if (rotate) { cursor=(cursor+1)%720720; setChanged(); } // LCM of 1..16
                drained=window.discharge();
                int total=line+drained;
                var extra=window.topUp(free,frame==null ? 0 : frame.carry());
                added=extra.saved();
                if (frame!=null) frame.apply(added-drained,extra.carry());
                charge+=added-drained;
                line+=extra.input();
                stored-=line;
                unverified=Math.max(0,unverified-line);
                delivered+=total;
                spent+=drained;
                loss+=extra.dissipated();
                if (line>0 || drained>0) setChanged();
                state=total<demand ? State.SHORT : drained>0 ? State.BATTERY : line>0 ? State.LINE : State.IDLE;
            }
            critical[sampleAt]=requests[0];
            sampleAt=(sampleAt+1)%critical.length;
            samples=Math.min(samples+1,critical.length);
            long sum=0;
            for (long amount:critical) sum+=amount;
            int rate=(int)Math.ceilDiv(sum,PERIOD*samples);
            seconds=capacity>0 && rate*PERIOD<=DISCHARGE ? backupSeconds(charge,rate) : -1;
            int value=capacity==0 ? 0 : Math.ceilDiv(15*charge,capacity);
            var s=getBlockState();
            var target=s.setValue(LIT,line+drained>0).setValue(MODE,Math.min(4,state.ordinal()));
            if (s!=target && !isRemoved()) world.setBlock(worldPosition,target,Block.UPDATE_ALL);
            if (signal!=value) {
                signal=value;
                world.updateNeighbourForOutputSignal(worldPosition,s.getBlock());
            }
            if (!isRemoved()) world.scheduleTick(worldPosition,s.getBlock(),PERIOD);
        } finally { busy=false; Performance.end(world,Performance.Part.GRID,sample); }
    }

    /** The player can open the screen in the same tick as fitting a drawer,
     * before the first dispatch interval. Reading must not advance the network. */
    void storageChanged(ServerLevel world) {
        if (busy || isRemoved()) return;
        var frame=rack(world);
        charge=frame==null ? 0 : frame.stored();
        capacity=frame==null ? 0 : frame.capacity();
        int value=capacity==0 ? 0 : Math.ceilDiv(15*charge,capacity);
        if (signal!=value) {
            signal=value;
            world.updateNeighbourForOutputSignal(worldPosition,getBlockState().getBlock());
        }
    }
    public void open(ServerPlayer user) {
        storageChanged(user.serverLevel());
        user.openMenu(new SimpleMenuProvider((id,inv,p)->new GridMenu(id,inv,this),getBlockState().getBlock().getName()));
    }
    /** Explicit destinations avoid two simultaneous "disconnect" clicks reconnecting. */
    boolean change(int id) {
        switch (id) {
            case 0,1 -> isolated=id==1;
            case 2,3 -> paused=id==3;
            case 4,5,6,7 -> reserve=(id-4)*25;
            case 8,9 -> pushed=id==9;
            default -> { return false; }
        }
        setChanged();
        return true;
    }
    int read(int i) {
        return switch (i) {
            case 0 -> state.ordinal();
            case 1 -> capacity/STORAGE;
            case 2 -> charge & 65535;
            case 3 -> charge>>>16;
            case 4 -> stored;
            case 5 -> reserve;
            case 6 -> isolated ? 1 : 0;
            case 7 -> paused ? 1 : 0;
            case 8 -> pushed ? 1 : 0;
            case 9 -> locked ? 1 : 0;
            case 10,11,12 -> requests[i-10];
            case 13,14,15 -> paid[i-13];
            case 16 -> added;
            case 17 -> drained;
            case 18 -> line;
            case 19 -> branches;
            case 20 -> length;
            case 21 -> seconds;
            case 22,23,24,25 -> (int)(delivered >>> (16*(i-22)))&65535;
            case 26,27,28,29 -> (int)(loss >>> (16*(i-26)))&65535;
            default -> 0;
        };
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider lookup) {
        super.saveAdditional(t,lookup);
        t.putBoolean("island",isolated);
        t.putBoolean("paused",paused);
        t.putBoolean("pushed",pushed);
        t.putInt("reserve",reserve);
        t.putInt("stored",stored);
        t.putInt("cursor",cursor);
        t.putLong("delivered",delivered);
        t.putLong("spent",spent);
        t.putLong("loss",loss);
        t.putLong("imported",imported);
    }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider lookup) {
        super.loadAdditional(t,lookup);
        isolated=t.getBoolean("island");
        paused=t.getBoolean("paused");
        pushed=t.getBoolean("pushed");
        reserve=t.contains("reserve") ? Math.clamp(t.getInt("reserve")/25,0,3)*25 : 25;
        stored=Math.clamp(t.getInt("stored"),0,LINK);
        unverified=stored;
        cursor=Math.clamp(t.getInt("cursor"),0,720719);
        delivered=Math.max(0,t.getLong("delivered"));
        spent=Math.max(0,t.getLong("spent"));
        loss=Math.max(0,t.getLong("loss"));
        imported=Math.max(0,t.getLong("imported"));
    }
}
