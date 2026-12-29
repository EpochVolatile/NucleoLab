package com.nucleolab.light;

import com.nucleolab.team.Access;
import com.nucleolab.climate.ClimateUnit;
import com.nucleolab.isotope.SourceBench;
import com.nucleolab.physics.climate.LightCycle;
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

import static com.nucleolab.physics.climate.LightCycle.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

/** A local lighting branch. Wires carry no inventory. Every check reads
 * loaded blocks only, so cuts, loops, unloaded chunks and repairs are visible. */
public final class Feed extends BlockEntity {
    public enum Supply { NONE, TURBINE, CELL, GRID, GENERATOR, MIXED, FUSION }
    public enum Status { OPEN, SIGNAL, LIMIT, UNWIRED, SWITCHED, EMPTY, SHORT, ONLINE, STANDBY }
    public static final int CAPACITY = LIGHT_LIMIT * 3 * SERVICE;
    private boolean open, external, drawing;
    private int stored, cursor, signal;
    private int requested;
    /** A local priority tap may reserve only the next payment for each enabled light. */
    public int requestedInput() {
        if (!input.canReceive() || (status!=Status.ONLINE && status!=Status.SHORT && status!=Status.EMPTY)) return 0;
        return Math.max(0,requested-stored);
    }
    public void receiveFromGrid() {
        if (!external) { external=true; setChanged(); }
    }
    // Charge the unknown part of the buffer first. A fresh anonymous deposit
    // taints everything already in the box, never a later metered payment.
    private int unverified;
    // Called within a real inverter settlement after the same capability simulation.
    // This is not an exposed energy capability. An anonymous deposit can only clear trust.
    public int metered(int amount) {
        int accepted=input.receiveEnergy(amount,true);
        if(accepted>0)accept(accepted,Supply.GRID,true);
        return accepted;
    }
    private Supply bank = Supply.NONE, last = Supply.NONE;
    private Status status = Status.UNWIRED;
    private long spent, lastDelivery = -1;
    private int wires, lamps, enabled, lit, demand, waiting;
    private final int[] counts = new int[3];
    private final IEnergyStorage input = new IEnergyStorage() {
        @Override public int receiveEnergy(int n, boolean simulate) {
            if (!canReceive() || n <= 0) return 0;
            int accepted = Math.min(n, CAPACITY - stored);
            if (!simulate && accepted > 0) accept(accepted, Supply.GRID);
            return accepted;
        }
        @Override public int extractEnergy(int n, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return stored; }
        @Override public int getMaxEnergyStored() { return CAPACITY; }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() {
            return !isRemoved() && external && !open && !drawing && level instanceof ServerLevel server
                    && server.isLoaded(worldPosition) && server.getBlockEntity(worldPosition) == Feed.this && !standby() && !locked(server);
        }
    };

    Feed(BlockPos p, BlockState s) { super(Lighting.PANEL.get(), p, s); }
    public IEnergyStorage input(Direction side) { return input; }
    public int signal() { return signal; }
    public long spent() { return spent; }
    public int demand() { return demand; }
    public Status status() { return status; }
    public Supply lastSupply() { return last; }

    @Override public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) server.scheduleTick(worldPosition, getBlockState().getBlock(), 1);
    }
    private static Supply mix(Supply a, Supply b) {
        return a == Supply.NONE || a == b ? b : Supply.MIXED;
    }
    private void accept(int received, Supply origin) {
        accept(received,origin,origin==Supply.TURBINE||origin==Supply.FUSION);
    }
    private void accept(int received,Supply origin,boolean verified) {
        if(!verified)unverified=stored+received;
        stored += received;
        bank = mix(bank, origin);
        setChanged();
    }

    /** Prefer a turbine and DEMO, then a direct isotope dock. Neither an
     * anonymous buffer nor externally pushed FE proves an energy source. */
    private boolean draw(ServerLevel world, int target) {
        if (stored >= requested || external) return false;
        record Tap(IEnergyStorage port, Supply origin, boolean outpost) {}
        var taps = new ArrayList<Tap>();
        for (var d : Direction.values()) {
            var near = worldPosition.relative(d);
            if (!world.isLoaded(near) || !Access.mayConnect(this,near)) continue;
            var be = world.getBlockEntity(near);
            var turbine = ClimateUnit.turbine(be);
            var port = turbine != null ? turbine :
                    be instanceof com.nucleolab.expedition.Outpost station ? station.lighting(this) :
                    world.getCapability(Capabilities.EnergyStorage.BLOCK, near, d.getOpposite());
            if (port == null || !port.canExtract()) continue;
            var origin = be instanceof com.nucleolab.field.ProcessUnit demo && demo.generator() ? Supply.FUSION :
                    turbine != null ? Supply.TURBINE : be instanceof SourceBench ? Supply.CELL :
                    be instanceof ClimateUnit ? Supply.GENERATOR : Supply.GRID;
            taps.add(new Tap(port, origin, be instanceof com.nucleolab.expedition.Outpost));
        }
        taps.sort(Comparator.comparingInt(tap -> switch (tap.origin()) {
            case TURBINE -> 0;
            case FUSION -> 1;
            case CELL -> 2;
            case GENERATOR -> 4;
            default -> 3;
        }));
        // A single outpost port can pay only 64 FE per tick. A high-bay
        // lamp needs an 80 FE payment. Start its next instalment in the
        // same reservation window used by the grid, including after reload.
        boolean station = taps.size() == 1 && taps.getFirst().outpost();
        if (station) target = requested;
        int before = stored;
        drawing = true;
        try {
            for (var tap : taps) {
                int n = target - stored;
                if (n <= 0 || isRemoved()) break;
                int got = Math.clamp(tap.port.extractEnergy(n, false), 0, n);
                if (got > 0) accept(got, tap.origin);
            }
        } finally { drawing = false; }
        return station && stored > before && stored < target;
    }

    public boolean standby() {return status==Status.STANDBY;}

    private record Circuit(int length, List<LightPoint> loads, boolean exceeded) {}
    private Circuit trace(ServerLevel world) {
        var seen = new HashSet<BlockPos>();
        var work = new ArrayDeque<BlockPos>();
        var fixtures = new ArrayList<LightPoint>();
        work.add(worldPosition);
        seen.add(worldPosition);
        var panel = getBlockState();
        int length = 0;
        while (!work.isEmpty()) {
            var at = work.removeFirst();
            boolean vertical=world.getBlockState(at).getBlock() instanceof Walkover;
            for (var d : Direction.values()) {
                if(vertical&&d.getAxis().isHorizontal())continue;
                if (at.equals(worldPosition) && !((LightBlock)panel.getBlock()).socket(panel,d)) continue;
                var near = at.relative(d);
                if (seen.contains(near)) continue;
                if (!world.isLoaded(near)) return null;
                var state = world.getBlockState(near);
                if (state.getBlock() instanceof Wire || state.getBlock() instanceof Walkover && d.getAxis().isVertical()) {
                    if (++length > WIRE_LIMIT) return new Circuit(length, fixtures, true);
                    seen.add(near);
                    work.addLast(near);
                } else if (state.getBlock() instanceof LightBlock b && b.fixture != null && b.socket(state, d.getOpposite())
                        && world.getBlockEntity(near) instanceof LightPoint lamp) {
                    seen.add(near);
                    fixtures.add(lamp);
                    if (fixtures.size() > LIGHT_LIMIT) return new Circuit(length, fixtures, true);
                }
            }
        }
        return new Circuit(length, fixtures, false);
    }

    private boolean locked(ServerLevel world) {
        for (var d : Direction.values()) {
            var p = worldPosition.relative(d);
            if (world.isLoaded(p) && world.getBlockState(p).getSignal(world, p, d) > 0) return true;
        }
        return false;
    }

    void check(ServerLevel world) {
        if (isRemoved()) return;
        var circuit = trace(world);
        if(circuit==null) {
            status=Status.STANDBY;
            world.scheduleTick(worldPosition,getBlockState().getBlock(),CHECK);
            return;
        }
        var points = circuit.loads();
        long now = world.getGameTime();
        wires = circuit.length();
        lamps = points.size();
        enabled = demand = waiting = lit = requested = 0;
        Arrays.fill(counts, 0);
        int target = 0;
        for (var f : points) {
            counts[f.fixture.ordinal()]++;
            if (!f.requested()) continue;
            enabled++;
            demand += f.fixture.rate;
            if (f.remaining(now)<=2*CHECK) requested+=f.fixture.pulse();
            if (f.due(now)) target += f.fixture.pulse();
        }
        status = open ? Status.OPEN : locked(world) ? Status.SIGNAL : circuit.exceeded ? Status.LIMIT :
                lamps == 0 ? Status.UNWIRED : enabled == 0 ? Status.SWITCHED : Status.ONLINE;
        boolean instalment = false;
        if (status == Status.ONLINE) {
            instalment = draw(world, target);
            int start = Math.floorMod(cursor, lamps);
            for (int j=0;j<lamps;j++) {
                var point = points.get((start+j) % lamps);
                if (!point.due(now)) continue;
                int cost = point.power(world, stored, unverified==0);
                if (cost == 0) {
                    waiting++;
                    continue;
                }
                last = lastDelivery == now ? mix(last, bank) : bank;
                lastDelivery = now;
                stored -= cost;
                unverified=Math.max(0,unverified-cost);
                requested -= cost;
                spent += cost;
                if (stored == 0) bank = Supply.NONE;
                setChanged();
            }
            int next = LightCycle.next(start,lamps,waiting > 0);
            if (cursor != next) { cursor = next; setChanged(); }
        }
        for (var point : points) if (point.requested() && point.remaining(now) > 0) lit++;
        if (status == Status.ONLINE && lit < enabled) status = lit == 0 ? Status.EMPTY : Status.SHORT;
        int value = status == Status.ONLINE || status == Status.SHORT ? Math.ceilDiv(15*lit, enabled) : 0;
        var state = getBlockState();
        if (state.getValue(LIT) != (value > 0)) world.setBlock(worldPosition, state.setValue(LIT, value > 0), Block.UPDATE_ALL);
        if (signal != value) {
            signal = value;
            world.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
        world.scheduleTick(worldPosition, state.getBlock(), instalment ? CHECK/2 : CHECK);
    }

    public void open(ServerPlayer user) {
        user.openMenu(new SimpleMenuProvider((id, inv, who) -> new FeedMenu(id, inv, this),
                getBlockState().getBlock().getName()));
    }
    void reward(ServerPlayer player) {
        if (status == Status.ONLINE && spent > 0 && lastDelivery >= 0 && level.getGameTime()-lastDelivery <= SERVICE+CHECK) {
            Lighting.award(player, "powered");
            if (last == Supply.TURBINE) Lighting.award(player, "turbine");
        }
    }
    boolean change(int id) {
        if (id == 0) open = !open;
        else if (id == 1) external = !external;
        else return false;
        setChanged();
        return true;
    }
    int read(int i) {
        return switch (i) {
            case 0 -> status.ordinal();
            case 1 -> wires;
            case 2 -> lamps;
            case 3 -> enabled;
            case 4 -> lit;
            case 5 -> demand;
            case 6 -> stored;
            case 7 -> last.ordinal();
            case 8 -> open ? 1 : 0;
            case 9 -> external ? 1 : 0;
            case 10,11,12 -> counts[i-10];
            case 13 -> signal;
            case 14 -> waiting;
            case 15,16,17,18 -> (int)(spent >>> (16*(i-15))) & 65535;
            default -> 0;
        };
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider lookup) {
        super.saveAdditional(t, lookup);
        t.putBoolean("open", open);
        t.putBoolean("external", external);
        t.putInt("stored", stored);
        t.putInt("cursor", cursor);
        t.putString("bank", bank.name());
        t.putString("last", last.name());
        t.putLong("spent", spent);
        t.putLong("lastDelivery", lastDelivery);
    }
    private static Supply supply(String name) {
        for (var type : Supply.values()) if (type.name().equals(name)) return type;
        return Supply.GRID;
    }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider lookup) {
        super.loadAdditional(t, lookup);
        open = t.getBoolean("open");
        external = t.getBoolean("external");
        stored = Math.clamp(t.getInt("stored"), 0, CAPACITY);
        bank = stored > 0 ? supply(t.getString("bank")) : Supply.NONE;
        unverified=bank==Supply.TURBINE||bank==Supply.FUSION?0:stored;
        cursor = Math.clamp(t.getInt("cursor"), 0, LIGHT_LIMIT);
        spent = Math.max(0L, t.getLong("spent"));
        last = spent > 0 ? supply(t.getString("last")) : Supply.NONE;
        lastDelivery = t.contains("lastDelivery") ? t.getLong("lastDelivery") : -1;
    }
}
