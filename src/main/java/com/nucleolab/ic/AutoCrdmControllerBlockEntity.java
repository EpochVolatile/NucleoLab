package com.nucleolab.ic;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator.ExCoreNisReading;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator.PidState;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.team.Access;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.ic.IcContent.*;

/**
 * Closed-Loop Ex-Core Nuclear Instrumentation System (NIS) & Auto-CRDM PID Power Controller.
 * Reads live thermal power & k_eff from a bound giant Modular Reactor, tracks the 10-decade
 * Ex-Core neutron range (Source -> Intermediate -> Power), and smoothly steps the reactor's
 * real CRDM control rods to hold the requested MWth setpoint with Rod Withdrawal Prohibit (RWP).
 */
public final class AutoCrdmControllerBlockEntity extends LabMachine
        implements IcSignalCableItem.IcLinkTarget, IcSignalCableItem.IcLinkSource {
    private BlockPos linkedReactor;
    private boolean autoPidEnabled;
    private int targetPowerMW = 160;
    private PidState pidState = PidState.initial(0.5);
    private double livePowerMW;
    private double liveKeff = 1.0;
    private double liveRodInsertion = 1.0;
    private boolean reactorLinked;
    private boolean reactorRunning;
    private boolean visualActive;
    private int visualRangeOrdinal;

    AutoCrdmControllerBlockEntity(BlockPos pos, BlockState state) {
        super(AUTO_CRDM_ENTITY.get(), pos, state, AUTO_CRDM_MENU);
    }

    public BlockPos linkedReactor() { return linkedReactor; }
    public boolean autoPidEnabled() { return autoPidEnabled; }
    public int targetPowerMW() { return targetPowerMW; }
    public double livePowerMW() { return livePowerMW; }
    public double liveKeff() { return liveKeff; }
    public double liveRodInsertion() { return liveRodInsertion; }
    public boolean reactorLinked() { return reactorLinked; }
    public boolean reactorRunning() { return reactorRunning; }
    public boolean visualActive() { return visualActive; }
    public int visualRangeOrdinal() { return visualRangeOrdinal; }

    @Override public String icSourceKind() { return "pid"; }

    @Override public boolean bindIcSource(BlockPos sourcePos, String kind) {
        if (!"reactor".equals(kind)) return false;
        if (sourcePos.distSqr(worldPosition) > 48 * 48) return false;
        linkedReactor = sourcePos.immutable();
        stepNow(0.0);
        setChanged();
        return true;
    }

    public void configure(boolean autoOn, int targetMW) {
        autoPidEnabled = autoOn;
        targetPowerMW = Math.clamp(targetMW, 40, 600);
        stepNow(0.0);
        setChanged();
    }

    public void toggleAutoRemote() {
        autoPidEnabled = !autoPidEnabled;
        stepNow(0.0);
        setChanged();
    }

    public static DetectorArchetype mountedNisArchetype(ItemStack s) {
        if (s.isEmpty()) return null;
        if (s.is(HE3_NEUTRON_TUBE.get()) || s.is(BF3_NEUTRON_TUBE.get())) return DetectorArchetype.HE3_PROPORTIONAL;
        if (s.is(FISSION_CHAMBER_PROBE.get())) return DetectorArchetype.FISSION_CHAMBER;
        return NimCrateBlockEntity.archetypeFromStack(s);
    }

    public ExCoreNisReading latestNis() {
        return NuclearIcControllerSimulator.evaluateExCoreNis(
                livePowerMW, reactorRunning, mountedNisArchetype(stack(0)));
    }

    public boolean autoScanReactor() {
        if (!(level instanceof ServerLevel server)) return false;
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (var pos : BlockPos.betweenClosed(worldPosition.offset(-24, -10, -24), worldPosition.offset(24, 10, 24))) {
            if (!server.isLoaded(pos)) continue;
            if (server.getBlockEntity(pos) instanceof PlantReactorControllerBlockEntity) {
                double d = pos.distSqr(worldPosition);
                if (d < bestDist && Access.mayConnect(this,pos)) {
                    bestDist = d;
                    best = pos.immutable();
                }
            }
        }
        if (best != null) {
            linkedReactor = best;
            stepNow(0.0);
            setChanged();
            return true;
        }
        return false;
    }

    public boolean standby() {return level instanceof ServerLevel l && Access.waiting(l,linkedReactor);}

    public void stepNow(double dtSeconds) {
        if (!(level instanceof ServerLevel server) || standby()) return;
        reactorLinked = false;
        reactorRunning = false;
        if (linkedReactor != null && server.isLoaded(linkedReactor)
                && server.getBlockEntity(linkedReactor) instanceof PlantReactorControllerBlockEntity plant) {
            reactorLinked = true;
            reactorRunning = plant.isRunning();
            livePowerMW = plant.liveThermalPowerMW();
            liveKeff = plant.liveKeff();
            liveRodInsertion = plant.rodInsertion();
            if (autoPidEnabled && reactorRunning && Access.mayConnect(this,linkedReactor) && mountedNisArchetype(stack(0)) != null && dtSeconds > 0.0) {
                if (Math.abs(pidState.rodCommand() - liveRodInsertion) > 0.12) {
                    pidState = PidState.initial(liveRodInsertion);
                }
                var step = NuclearIcControllerSimulator.stepAutoCrdmPid(
                        pidState, targetPowerMW, livePowerMW, liveKeff, dtSeconds);
                pidState = step.nextState();
                plant.applyAutoCrdmRod(step.nextRodInsertion());
                liveRodInsertion = plant.rodInsertion();
            }
        }
        syncVisuals();
    }

    @Override protected void tick(ServerLevel world) {
        if (world.getGameTime() % 10 != 0) return;
        stepNow(0.5);
    }

    public void recordObservation(ServerPlayer player) {
        GuideProgress.observeAutoCrdm(player,
                autoPidEnabled && reactorLinked && mountedNisArchetype(stack(0)) != null);
    }

    @Override protected void observe(ServerPlayer player) {
        recordObservation(player);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> autoPidEnabled = !autoPidEnabled;
            case 1 -> targetPowerMW = Math.max(40, targetPowerMW - 20);
            case 2 -> targetPowerMW = Math.min(600, targetPowerMW + 20);
            case 3 -> autoScanReactor();
            default -> { return false; }
        }
        stepNow(0.0);
        recordObservation(player);
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        var nis = latestNis();
        return switch (index) {
            case 0 -> targetPowerMW;
            case 1 -> (int) Math.round(livePowerMW * 10.0);
            case 2 -> (int) Math.round(liveKeff * 10000.0);
            case 3 -> (int) Math.round(liveRodInsertion * 100.0);
            case 4 -> (int) Math.round(nis.logDecade() * 100.0);
            case 5 -> nis.activeRange().ordinal();
            case 6 -> (autoPidEnabled ? 1 : 0) | (reactorLinked ? 2 : 0)
                    | (reactorRunning ? 4 : 0) | (nis.detectorMatchedToRange() ? 8 : 0)
                    | (mountedNisArchetype(stack(0)) != null ? 16 : 0);
            default -> 0;
        };
    }

    private void syncVisuals() {
        var nis = latestNis();
        boolean nextAct = autoPidEnabled && reactorRunning && mountedNisArchetype(stack(0)) != null;
        int nextRange = nis.activeRange().ordinal();
        if (nextAct != visualActive || nextRange != visualRangeOrdinal) {
            visualActive = nextAct;
            visualRangeOrdinal = nextRange;
            if (level instanceof ServerLevel server) {
                server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putBoolean("va", visualActive);
        tag.putInt("vr", visualRangeOrdinal);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (linkedReactor != null) {
            tag.putInt("lx", linkedReactor.getX());
            tag.putInt("ly", linkedReactor.getY());
            tag.putInt("lz", linkedReactor.getZ());
        }
        tag.putBoolean("auto", autoPidEnabled);
        tag.putInt("tgt", targetPowerMW);
        tag.putDouble("pi", pidState.integralError());
        tag.putDouble("pe", pidState.lastError());
        tag.putDouble("pr", pidState.rodCommand());
        tag.putDouble("pmw", livePowerMW);
        tag.putDouble("pk", liveKeff);
        tag.putDouble("rod", liveRodInsertion);
        tag.putBoolean("va", visualActive);
        tag.putInt("vr", visualRangeOrdinal);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, registries);
        linkedReactor = tag.contains("lx")
                ? new BlockPos(tag.getInt("lx"), tag.getInt("ly"), tag.getInt("lz")) : null;
        autoPidEnabled = tag.getBoolean("auto");
        if (tag.contains("tgt")) targetPowerMW = tag.getInt("tgt");
        if (tag.contains("pr")) {
            pidState = new PidState(tag.getDouble("pi"), tag.getDouble("pe"), tag.getDouble("pr"));
        }
        livePowerMW = tag.getDouble("pmw");
        if (tag.contains("pk")) liveKeff = tag.getDouble("pk");
        if (tag.contains("rod")) liveRodInsertion = tag.getDouble("rod");
        visualActive = tag.getBoolean("va");
        visualRangeOrdinal = tag.getInt("vr");
    }
}
