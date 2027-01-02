package com.nucleolab.fusion;

import com.nucleolab.team.Access;
import com.nucleolab.LabSounds;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.fusion.FusionFuel;
import com.nucleolab.physics.fusion.TokamakConfig;
import com.nucleolab.physics.fusion.TokamakControlInput;
import com.nucleolab.physics.fusion.TokamakSimulator;
import com.nucleolab.physics.fusion.TokamakState;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

import static com.nucleolab.fusion.FusionContent.*;

public final class TokamakControllerBlockEntity extends LabMachine implements RadiationEmitter {
    public static final int FUEL_TICKS = 1200;
    public static final int HOLD_TICKS = 100;
    public static final List<String> STATUS = List.of("idle", "heat", "gain", "burn", "vacuum", "cryo", "field",
            "beta", "fuel", "power");
    private final Bus bus = new Bus();
    private final int[] reserve = new int[2];
    private TokamakConfig config = new TokamakConfig(0, 0, false, false);
    private TokamakState state = TokamakState.COLD;
    private FusionFuel fuel = FusionFuel.DT;
    private int heat = 20, field = 5, sustained;
    private double breeding;
    private boolean enabled, outage;
    private float visualGlow;

    TokamakControllerBlockEntity(BlockPos pos, BlockState block) {
        super(ENTITY.get(), pos, block, MENU);
    }

    public FusionFuel fuel() { return fuel; }
    public TokamakState state() { return state; }
    public int sustainedTicks() { return sustained; }
    public IEnergyStorage energy() { return bus; }
    public float glow() { return visualGlow; }
    public Direction front() { return getBlockState().getValue(TokamakControllerBlock.FACING); }
    public BlockPos center() { return worldPosition.relative(front().getOpposite(), 2); }

    private boolean waiting, checkedCoverage;
    public boolean standby() {return waiting;}

    public TokamakConfig inspect() {
        if (level instanceof ServerLevel world) {
            waiting=com.nucleolab.server.LoadedArea.missing(world,TokamakStructure.at(worldPosition,front(),0,0,0),
                    TokamakStructure.at(worldPosition,front(),4,0,4))!=null;
            if(!waiting) {
                config = TokamakStructure.inspect(world, worldPosition, front());
                if(!checkedCoverage && config.sealed()) {
                    Access.restoreRing(world,this);
                    checkedCoverage=true;
                }
            }
        }
        return config;
    }

    private boolean stocked() {
        return reserve[fuel.ordinal()] > 0 || stack(0).is(DEUTERIUM.get())
                && stack(1).is(fuel == FusionFuel.DT ? TRITIUM.get() : HELIUM3.get());
    }

    private TokamakControlInput controls(boolean run) {
        return new TokamakControlInput(fuel, heat, field, 1, run);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        inspect();
        if (waiting) return false;
        switch (button) {
            case 0 -> {
                if (enabled || state.disruptionLatched()) return false;
                fuel = fuel == FusionFuel.DT ? FusionFuel.D_HE3 : FusionFuel.DT;
                outage = false;
            }
            case 1, 2 -> field = Math.clamp(field + (button == 1 ? -1 : 1), 0, 12);
            case 3, 4 -> heat = Math.clamp(heat + (button == 3 ? -5 : 5), 5, 90);
            case 5 -> {
                if (level instanceof ServerLevel world) {
                    com.nucleolab.fusionlab.WestPulseNet.activeStopFromConsole(world, worldPosition, player);
                }
                if (enabled) {
                    enabled = false;
                    state = TokamakSimulator.step(state, config, controls(false), 0);
                    sustained = 0;
                } else {
                    if (!config.ready() || state.disruptionLatched() || !stocked() || field == 0) return false;
                    enabled = true;
                    LabSounds.play(this, LabSounds.IGNITE);
                }
                outage = false;
            }
            case 6 -> {
                if (!state.disruptionLatched() || !config.ready() || field == 0) return false;
                state = TokamakSimulator.reset(state, config);
                enabled = false;
                sustained = 0;
            }
            default -> { return false; }
        }
        return true;
    }

    @Override protected void tick(ServerLevel world) {
        if (enabled || world.getGameTime() % 10 == 0) inspect();
        if (waiting) return;
        var old = state;
        if (enabled && !stocked()) enabled = false;
        var next = TokamakSimulator.step(old, config, controls(enabled), .05);
        if (next.disruptionLatched()) enabled = false;
        if (enabled) {
            int net = TokamakSimulator.netFe(next);
            if (net < 0 && !bus.pay(world, com.nucleolab.expedition.Polar.cost(this,-net))) {
                enabled = false;
                outage = true;
                next = TokamakSimulator.step(old, config, controls(false), .05);
            } else {
                int index = fuel.ordinal();
                if (reserve[index] == 0) {
                    items.setStackInSlot(0, ItemStack.EMPTY);
                    items.setStackInSlot(1, ItemStack.EMPTY);
                    reserve[index] = FUEL_TICKS;
                }
                reserve[index]--;
                if (net > 0) bus.export(world, net);
                breeding = Math.min(1, breeding + TokamakSimulator.breedPerSecond(fuel, next, config.blanketCount()) / 20);
                if (breeding >= 1 && stack(2).isEmpty()) {
                    items.setStackInSlot(2, TRITIUM.toStack());
                    breeding = 0;
                }
            }
        }
        state = next;
        sustained = state.breakeven() ? Math.min(HOLD_TICKS, sustained + 1) : 0;
        if (enabled || !state.equals(old)) setChanged();
        float nextGlow = (float) state.plasmaGlow();
        if (Math.abs(nextGlow - visualGlow) > .022 || nextGlow == 0 && visualGlow != 0) {
            visualGlow = nextGlow;
            world.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected void observe(ServerPlayer player) {
        if (sustained >= HOLD_TICKS && state.breakeven()) GuideProgress.award(player, Experiment.TOKAMAK, 0);
    }

    @Override public Optional<PointRadiationSource> emission() {
        if (state.fusionPowerMW() <= 0) return Optional.empty();
        return Optional.of(new PointRadiationSource(RadiationField.center(center()),
                TokamakSimulator.emission(fuel, state.fusionPowerMW(), config.blanketCount())));
    }

    private String status() {
        if (state.disruptionLatched()) return state.statusCode();
        if (!config.sealed()) return "vacuum";
        if (!config.cryoCooled()) return "cryo";
        if (field == 0) return "field";
        if (!enabled && !stocked()) return "fuel";
        return outage ? "power" : enabled ? state.statusCode() : "idle";
    }

    @Override protected int reading(int i) {
        return switch (i) {
            case 0 -> fuel.ordinal();
            case 1 -> heat;
            case 2 -> field;
            case 3 -> enabled ? 1 : state.disruptionLatched() ? (config.ready() ? 2 : 3) : 0;
            case 4 -> STATUS.indexOf(status());
            case 5 -> (int) Math.round(state.temperatureKeV() * 100);
            case 6 -> (int) Math.round(state.density1e20m3() * 1000);
            case 7 -> (int) Math.round(state.confinementTimeS() * 1000);
            case 8 -> (int) Math.round(state.tripleProduct() * 100);
            case 9 -> (int) Math.round(state.fusionPowerMW() * 100);
            case 10 -> (int) Math.round(state.gainQ() * 1000);
            case 11 -> TokamakSimulator.netFe(state);
            case 12 -> (int) Math.round(state.betaRatio() * 1000);
            case 13 -> (int) (breeding * 100);
            case 14 -> reserve[fuel.ordinal()];
            case 15 -> bus.getEnergyStored();
            default -> sustained;
        };
    }

    private final class Bus extends EnergyStorage {
        Bus() { super(64000, 512, 512); }

        @Override public int receiveEnergy(int amount, boolean simulate) {
            int accepted = super.receiveEnergy(amount, simulate);
            if (!simulate && accepted > 0) setChanged();
            return accepted;
        }

        @Override public int extractEnergy(int amount, boolean simulate) {
            int taken = super.extractEnergy(amount, simulate);
            if (!simulate && taken > 0) setChanged();
            return taken;
        }

        private IEnergyStorage adjacent(ServerLevel world, Direction dir) {
            var pos = worldPosition.relative(dir);
            return world.isLoaded(pos) ? world.getCapability(Capabilities.EnergyStorage.BLOCK, pos, dir.getOpposite()) : null;
        }

        boolean pay(ServerLevel world, int cost) {
            for (var dir : Direction.values()) {
                if (energy >= cost) break;
                var supply = adjacent(world, dir);
                if (supply != null && supply.canExtract()) {
                    int request = receiveEnergy(cost - energy, true);
                    if (request > 0 && receiveEnergy(supply.extractEnergy(request, false), false) > 0) setChanged();
                }
            }
            if (energy < cost) return false;
            energy -= cost;
            setChanged();
            return true;
        }

        void export(ServerLevel world, int surplus) {
            int remaining = Math.min(surplus, maxExtract);
            for (var dir : Direction.values()) {
                if (remaining <= 0) break;
                if(!Access.maySupply(TokamakControllerBlockEntity.this,worldPosition.relative(dir)))continue;
                var sink = adjacent(world, dir);
                if (sink != null && sink.canReceive()) remaining -= sink.receiveEnergy(remaining, false);
            }
            // Spill excess when the local and external stores are both saturated.
            energy = Math.min(capacity, energy + surplus - Math.min(surplus, maxExtract) + remaining);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        var tag = new CompoundTag();
        tag.putFloat("light", visualGlow);
        tag.putBoolean("helium", fuel == FusionFuel.D_HE3);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putBoolean("helium", fuel == FusionFuel.D_HE3);
        tag.putBoolean("running", enabled);
        tag.putInt("heat", heat);
        tag.putInt("field", field);
        tag.putInt("held", sustained);
        tag.putIntArray("reserve", reserve);
        tag.putDouble("breeding", breeding);
        tag.put("energy", bus.serializeNBT(lookup));
        tag.putDouble("T", state.temperatureKeV());
        tag.putDouble("n", state.density1e20m3());
        tag.putDouble("tau", state.confinementTimeS());
        tag.putDouble("triple", state.tripleProduct());
        tag.putBoolean("burn", state.ignited());
        tag.putDouble("power", state.fusionPowerMW());
        tag.putDouble("input", state.inputPowerMW());
        tag.putDouble("gain", state.gainQ());
        tag.putDouble("beta", state.betaRatio());
        tag.putDouble("glow", state.plasmaGlow());
        tag.putBoolean("trip", state.disruptionLatched());
        tag.putString("mode", state.statusCode());
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, lookup);
        fuel = tag.getBoolean("helium") ? FusionFuel.D_HE3 : FusionFuel.DT;
        if (tag.contains("light")) {
            visualGlow = tag.getFloat("light");
            return;
        }
        if (!tag.contains("heat")) return;
        enabled = tag.getBoolean("running");
        heat = Math.clamp(tag.getInt("heat"), 5, 90);
        field = Math.clamp(tag.getInt("field"), 0, 12);
        sustained = Math.clamp(tag.getInt("held"), 0, HOLD_TICKS);
        var counts = tag.getIntArray("reserve");
        for (int i = 0; i < reserve.length; i++) reserve[i] = counts.length > i ? Math.clamp(counts[i], 0, FUEL_TICKS) : 0;
        breeding = Math.clamp(tag.getDouble("breeding"), 0, 1);
        if (tag.contains("energy")) bus.deserializeNBT(lookup, tag.get("energy"));
        double t = tag.getDouble("T"), n = tag.getDouble("n"), tau = tag.getDouble("tau"), gain = tag.getDouble("gain");
        state = new TokamakState(t, n, tau, tag.getDouble("triple"), tag.getDouble("power"), tag.getDouble("input"),
                gain, tag.getDouble("beta"), tag.getDouble("glow"), tag.getBoolean("burn"), tag.getBoolean("trip"),
                tag.getString("mode"));
        visualGlow = (float) state.plasmaGlow();
    }
}
