package com.nucleolab.ic;

import com.nucleolab.fusionlab.FusionFacilityControllerBlockEntity;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator.ChannelState;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator.RpsVoteResult;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.team.Access;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.ic.IcContent.*;

/**
 * Safety-Grade 2-out-of-3 Reactor Protection System (RPS) Voting Cabinet.
 * Mounts 3 independent neutron/radiation channels (Ion Chamber, Fission Chamber, He-3/BF3, CVD/Scint)
 * and links directly via Shielded I&C Signal Cable to a live Modular Reactor, Pool Reactor, or Fusion Facility:
 *  - 1-of-3 tripped -> ALARM only (prevents spurious single-sensor false SCRAMs!).
 *  - 2-of-3 tripped -> Actuates hardwired SCRAM / Fast Plasma Shutdown on the live bound facility
 *    even when the 3rd channel is faulted/bypassed!
 */
public final class RpsVotingCabinetBlockEntity extends LabMachine
        implements IcSignalCableItem.IcLinkTarget, IcSignalCableItem.IcLinkSource {
    private BlockPos linkedFacility;
    private int tripSetpointMW = 250;
    private boolean testTrip1, testTrip2, testTrip3;
    private boolean faultBypass3;
    private double lastLivePowerMW;
    private boolean facilityFound;
    private boolean facilityScrammed;

    // Client-synced LEDs for 3D renderer
    private int visualCh1, visualCh2, visualCh3;
    private boolean visualScram;
    private boolean visualAlarm;

    RpsVotingCabinetBlockEntity(BlockPos pos, BlockState state) {
        super(RPS_ENTITY.get(), pos, state, RPS_MENU);
    }

    public BlockPos linkedFacility() { return linkedFacility; }
    public int tripSetpointMW() { return tripSetpointMW; }
    public boolean faultBypass3() { return faultBypass3; }
    public boolean testTrip(int ch) { return ch == 0 ? testTrip1 : ch == 1 ? testTrip2 : testTrip3; }
    public double lastLivePowerMW() { return lastLivePowerMW; }
    public boolean facilityFound() { return facilityFound; }
    public boolean facilityScrammed() { return facilityScrammed; }
    public int visualCh(int ch) { return ch == 0 ? visualCh1 : ch == 1 ? visualCh2 : visualCh3; }
    public boolean visualScram() { return visualScram; }
    public boolean visualAlarm() { return visualAlarm; }

    @Override public String icSourceKind() { return "rps"; }

    @Override public boolean bindIcSource(BlockPos sourcePos, String kind) {
        if (!"reactor".equals(kind) && !"fusion".equals(kind)) return false;
        if (sourcePos.distSqr(worldPosition) > 48 * 48) return false;
        linkedFacility = sourcePos.immutable();
        pollAndActuate();
        setChanged();
        return true;
    }

    public void setTripSetpointMW(int mw) {
        tripSetpointMW = Math.clamp(mw, 50, 1200);
        pollAndActuate();
        setChanged();
    }

    public void setManualTrips(boolean t1, boolean t2, boolean t3) {
        testTrip1 = t1;
        testTrip2 = t2;
        testTrip3 = t3;
        pollAndActuate();
        setChanged();
    }

    public void setFaultBypass3(boolean fault) {
        faultBypass3 = fault;
        pollAndActuate();
        setChanged();
    }

    public boolean autoScanFacility() {
        if (!(level instanceof ServerLevel server)) return false;
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (var pos : BlockPos.betweenClosed(worldPosition.offset(-24, -10, -24), worldPosition.offset(24, 10, 24))) {
            if (!server.isLoaded(pos)) continue;
            var be = server.getBlockEntity(pos);
            if (be instanceof PlantReactorControllerBlockEntity
                    || be instanceof PoolReactorControllerBlockEntity
                    || be instanceof FusionFacilityControllerBlockEntity) {
                double d = pos.distSqr(worldPosition);
                if (d < bestDist && Access.mayConnect(this,pos)) {
                    bestDist = d;
                    best = pos.immutable();
                }
            }
        }
        if (best != null) {
            linkedFacility = best;
            pollAndActuate();
            setChanged();
            return true;
        }
        return false;
    }

    public static boolean isValidChannelDetector(net.minecraft.world.item.ItemStack s) {
        if (s.isEmpty()) return false;
        return s.is(HE3_NEUTRON_TUBE.get()) || s.is(BF3_NEUTRON_TUBE.get())
                || s.is(FISSION_CHAMBER_PROBE.get()) || s.is(CLYC_PSD_PROBE.get())
                || NimCrateBlockEntity.archetypeFromStack(s) != null;
    }

    public RpsVoteResult evaluateNow() {
        var c1 = NuclearIcControllerSimulator.evaluateChannel(
                isValidChannelDetector(stack(0)), false, testTrip1, lastLivePowerMW, tripSetpointMW);
        var c2 = NuclearIcControllerSimulator.evaluateChannel(
                isValidChannelDetector(stack(1)), false, testTrip2, lastLivePowerMW, tripSetpointMW);
        var c3 = NuclearIcControllerSimulator.evaluateChannel(
                isValidChannelDetector(stack(2)), faultBypass3, testTrip3, lastLivePowerMW, tripSetpointMW);
        return NuclearIcControllerSimulator.evaluateRps2of3(c1, c2, c3);
    }

    public boolean standby() {return level instanceof ServerLevel l && Access.waiting(l,linkedFacility);}

    public void pollAndActuate() {
        if (!(level instanceof ServerLevel server) || standby()) return;
        facilityFound = false;
        facilityScrammed = false;
        lastLivePowerMW = 0.0;
        if (linkedFacility != null && server.isLoaded(linkedFacility)) {
            var be = server.getBlockEntity(linkedFacility);
            if (be instanceof PlantReactorControllerBlockEntity plant) {
                facilityFound = true;
                lastLivePowerMW = plant.liveThermalPowerMW();
                facilityScrammed = plant.isScramLatched();
                var vote = evaluateNow();
                if (vote.scramCommanded() && Access.mayConnect(this,linkedFacility) && !plant.isScramLatched()) {
                    plant.triggerExternalScram();
                    facilityScrammed = plant.isScramLatched();
                }
            } else if (be instanceof PoolReactorControllerBlockEntity pool) {
                facilityFound = true;
                lastLivePowerMW = pool.state().thermalPowerMW();
                facilityScrammed = pool.state().scramActive();
                var vote = evaluateNow();
                if (vote.scramCommanded() && Access.mayConnect(this,linkedFacility) && !pool.state().scramActive()) {
                    pool.triggerExternalScram();
                    facilityScrammed = pool.state().scramActive();
                }
            } else if (be instanceof FusionFacilityControllerBlockEntity fusion) {
                facilityFound = true;
                lastLivePowerMW = fusion.state().fusionPowerMW();
                facilityScrammed = fusion.state().disruptionLatched();
                var vote = evaluateNow();
                if (vote.scramCommanded() && Access.mayConnect(this,linkedFacility) && fusion.isRunning()) {
                    fusion.triggerExternalTrip();
                    facilityScrammed = true;
                }
            }
        }
        syncVisuals();
    }

    public int comparatorLevel() {
        var v = evaluateNow();
        if (v.scramCommanded()) return 15;
        if (v.singleChannelAlarm()) return 8;
        return v.healthyCount() >= 2 ? 3 : 0;
    }

    @Override protected void tick(ServerLevel world) {
        if (world.getGameTime() % 5 != 0) return;
        pollAndActuate();
    }

    @Override protected void slotChanged(int slot) {
        pollAndActuate();
    }

    public void recordObservation(ServerPlayer player) {
        var v = evaluateNow();
        GuideProgress.observeRpsVoting(player,
                v.singleChannelAlarm() && !v.scramCommanded(),
                v.scramCommanded() && facilityFound);
    }

    @Override protected void observe(ServerPlayer player) {
        recordObservation(player);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> testTrip1 = !testTrip1;
            case 1 -> testTrip2 = !testTrip2;
            case 2 -> testTrip3 = !testTrip3;
            case 3 -> faultBypass3 = !faultBypass3;
            case 4 -> tripSetpointMW = Math.max(50, tripSetpointMW - 50);
            case 5 -> tripSetpointMW = Math.min(1200, tripSetpointMW + 50);
            case 6 -> {
                testTrip1 = false;
                testTrip2 = false;
                testTrip3 = false;
                faultBypass3 = false;
            }
            case 7 -> autoScanFacility();
            default -> { return false; }
        }
        pollAndActuate();
        recordObservation(player);
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        var v = evaluateNow();
        return switch (index) {
            case 0 -> v.ch1().ordinal();
            case 1 -> v.ch2().ordinal();
            case 2 -> v.ch3().ordinal();
            case 3 -> tripSetpointMW;
            case 4 -> (int) Math.round(lastLivePowerMW * 10.0);
            case 5 -> (v.scramCommanded() ? 1 : 0) | (v.singleChannelAlarm() ? 2 : 0)
                    | (facilityFound ? 4 : 0) | (facilityScrammed ? 8 : 0)
                    | (faultBypass3 ? 16 : 0);
            case 6 -> (testTrip1 ? 1 : 0) | (testTrip2 ? 2 : 0) | (testTrip3 ? 4 : 0);
            default -> v.trippedCount();
        };
    }

    private void syncVisuals() {
        var v = evaluateNow();
        int n1 = v.ch1().ordinal(), n2 = v.ch2().ordinal(), n3 = v.ch3().ordinal();
        boolean ns = v.scramCommanded(), na = v.singleChannelAlarm();
        if (n1 != visualCh1 || n2 != visualCh2 || n3 != visualCh3 || ns != visualScram || na != visualAlarm) {
            visualCh1 = n1;
            visualCh2 = n2;
            visualCh3 = n3;
            visualScram = ns;
            visualAlarm = na;
            if (level instanceof ServerLevel server) {
                server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putInt("v1", visualCh1);
        tag.putInt("v2", visualCh2);
        tag.putInt("v3", visualCh3);
        tag.putBoolean("vs", visualScram);
        tag.putBoolean("va", visualAlarm);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (linkedFacility != null) {
            tag.putInt("lx", linkedFacility.getX());
            tag.putInt("ly", linkedFacility.getY());
            tag.putInt("lz", linkedFacility.getZ());
        }
        tag.putInt("sp", tripSetpointMW);
        tag.putBoolean("t1", testTrip1);
        tag.putBoolean("t2", testTrip2);
        tag.putBoolean("t3", testTrip3);
        tag.putBoolean("fb3", faultBypass3);
        tag.putDouble("pmw", lastLivePowerMW);
        tag.putBoolean("ff", facilityFound);
        tag.putBoolean("fs", facilityScrammed);
        tag.putInt("v1", visualCh1);
        tag.putInt("v2", visualCh2);
        tag.putInt("v3", visualCh3);
        tag.putBoolean("vs", visualScram);
        tag.putBoolean("va", visualAlarm);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, registries);
        linkedFacility = tag.contains("lx")
                ? new BlockPos(tag.getInt("lx"), tag.getInt("ly"), tag.getInt("lz")) : null;
        if (tag.contains("sp")) tripSetpointMW = tag.getInt("sp");
        testTrip1 = tag.getBoolean("t1");
        testTrip2 = tag.getBoolean("t2");
        testTrip3 = tag.getBoolean("t3");
        faultBypass3 = tag.getBoolean("fb3");
        lastLivePowerMW = tag.getDouble("pmw");
        facilityFound = tag.getBoolean("ff");
        facilityScrammed = tag.getBoolean("fs");
        visualCh1 = tag.getInt("v1");
        visualCh2 = tag.getInt("v2");
        visualCh3 = tag.getInt("v3");
        visualScram = tag.getBoolean("vs");
        visualAlarm = tag.getBoolean("va");
    }
}
