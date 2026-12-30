package com.nucleolab.ic;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.SpectrumDataCardItem;
import com.nucleolab.detector.SpectrumReportComponent;
import com.nucleolab.fusionlab.FusionFacilityControllerBlockEntity;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.team.Access;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.ic.IcContent.*;

/**
 * Main Control Room Integrated SCADA Console.
 * Aggregates live telemetry from a bound Fission Reactor or Fusion Facility, an RPS 2-out-of-3
 * Cabinet, an Auto-CRDM PID Controller, and up to 4 Area Radiation Monitors (ARMs), providing
 * unified Ex-Core NIS monitoring, remote hardwired SCRAM, remote PID toggle, and event-log export.
 */
public final class ControlRoomConsoleBlockEntity extends LabMachine implements IcSignalCableItem.IcLinkTarget {
    private BlockPos linkedFacility;
    private BlockPos linkedRps;
    private BlockPos linkedPid;
    private final List<BlockPos> linkedArms = new ArrayList<>();

    // Cached live telemetry for UI & 3D SCADA wall
    private double facilityPowerMW;
    private double facilityKeffOrQ;
    private boolean facilityRunning;
    private boolean facilityTripped;
    private int facilityKind; // 0=none, 1=fission, 2=fusion
    private int rpsTrippedCount;
    private boolean rpsScram;
    private boolean rpsAlarm;
    private boolean pidActive;
    private int pidTargetMW;
    private double maxArmMicroSvH;
    private boolean anyArmDamaged;
    private int visualAlertLevel; // 0=standby, 1=green operating, 2=amber alarm, 3=red SCRAM/trip

    ControlRoomConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(CONTROL_ROOM_ENTITY.get(), pos, state, CONTROL_ROOM_MENU);
    }

    public BlockPos linkedFacility() { return linkedFacility; }
    public BlockPos linkedRps() { return linkedRps; }
    public BlockPos linkedPid() { return linkedPid; }
    public List<BlockPos> linkedArms() { return List.copyOf(linkedArms); }
    public double facilityPowerMW() { return facilityPowerMW; }
    public double facilityKeffOrQ() { return facilityKeffOrQ; }
    public boolean facilityRunning() { return facilityRunning; }
    public boolean facilityTripped() { return facilityTripped; }
    public boolean rpsScram() { return rpsScram; }
    public boolean pidActive() { return pidActive; }
    public double maxArmMicroSvH() { return maxArmMicroSvH; }
    public boolean anyArmDamaged() { return anyArmDamaged; }
    public int visualAlertLevel() { return visualAlertLevel; }

    @Override public boolean bindIcSource(BlockPos sourcePos, String kind) {
        if (sourcePos.distSqr(worldPosition) > 48 * 48) return false;
        var pos = sourcePos.immutable();
        switch (kind) {
            case "reactor", "fusion" -> linkedFacility = pos;
            case "rps" -> linkedRps = pos;
            case "pid" -> linkedPid = pos;
            case "arm" -> {
                if (!linkedArms.contains(pos)) {
                    if (linkedArms.size() >= 4) linkedArms.remove(0);
                    linkedArms.add(pos);
                }
            }
            default -> { return false; }
        }
        pollTelemetry();
        setChanged();
        return true;
    }

    /** Discovers and binds the nearest Facility, RPS Cabinet, Auto-CRDM PID, and up to 4 ARMs within 24 blocks. */
    public int autoWireRoom() {
        if (!(level instanceof ServerLevel server)) return 0;
        int found = 0;
        double bestFac = Double.MAX_VALUE, bestRps = Double.MAX_VALUE, bestPid = Double.MAX_VALUE;
        linkedArms.clear();
        for (var pos : BlockPos.betweenClosed(worldPosition.offset(-24, -10, -24), worldPosition.offset(24, 10, 24))) {
            if (!server.isLoaded(pos)) continue;
            var be = server.getBlockEntity(pos);
            double d = pos.distSqr(worldPosition);
            if (be instanceof PlantReactorControllerBlockEntity
                    || be instanceof PoolReactorControllerBlockEntity
                    || be instanceof FusionFacilityControllerBlockEntity) {
                if (d < bestFac && Access.mayConnect(this,pos)) {
                    bestFac = d;
                    linkedFacility = pos.immutable();
                }
            } else if (be instanceof RpsVotingCabinetBlockEntity) {
                if (d < bestRps) {
                    bestRps = d;
                    linkedRps = pos.immutable();
                }
            } else if (be instanceof AutoCrdmControllerBlockEntity) {
                if (d < bestPid) {
                    bestPid = d;
                    linkedPid = pos.immutable();
                }
            } else if (be instanceof AreaRadiationMonitorBlockEntity && linkedArms.size() < 4) {
                linkedArms.add(pos.immutable());
            }
        }
        if (linkedFacility != null) found++;
        if (linkedRps != null) found++;
        if (linkedPid != null) found++;
        found += linkedArms.size();
        pollTelemetry();
        setChanged();
        return found;
    }

    public boolean triggerRemoteScram() {
        if (!(level instanceof ServerLevel server) || linkedFacility == null || !server.isLoaded(linkedFacility)) {
            return false;
        }
        var be = server.getBlockEntity(linkedFacility);
        boolean ok = false;
        if (be instanceof PlantReactorControllerBlockEntity plant) ok = plant.triggerExternalScram();
        else if (be instanceof PoolReactorControllerBlockEntity pool) ok = pool.triggerExternalScram();
        else if (be instanceof FusionFacilityControllerBlockEntity fusion) ok = fusion.triggerExternalTrip();
        pollTelemetry();
        setChanged();
        return ok;
    }

    public boolean standby() {return level instanceof ServerLevel l && Access.waiting(l,linkedFacility);}

    public void pollTelemetry() {
        if (!(level instanceof ServerLevel server) || standby()) return;
        facilityKind = 0;
        facilityPowerMW = 0.0;
        facilityKeffOrQ = 0.0;
        facilityRunning = false;
        facilityTripped = false;
        if (linkedFacility != null && server.isLoaded(linkedFacility)) {
            var be = server.getBlockEntity(linkedFacility);
            if (be instanceof PlantReactorControllerBlockEntity plant) {
                facilityKind = 1;
                facilityPowerMW = plant.liveThermalPowerMW();
                facilityKeffOrQ = plant.liveKeff();
                facilityRunning = plant.isRunning();
                facilityTripped = plant.isScramLatched();
            } else if (be instanceof PoolReactorControllerBlockEntity pool) {
                facilityKind = 1;
                facilityPowerMW = pool.state().thermalPowerMW();
                facilityKeffOrQ = pool.state().keff();
                facilityRunning = pool.isRunning();
                facilityTripped = pool.state().scramActive();
            } else if (be instanceof FusionFacilityControllerBlockEntity fusion) {
                facilityKind = 2;
                facilityPowerMW = fusion.state().fusionPowerMW();
                facilityKeffOrQ = fusion.state().qPlasma();
                facilityRunning = fusion.isRunning();
                facilityTripped = fusion.state().disruptionLatched();
            }
        }
        rpsTrippedCount = 0;
        rpsScram = false;
        rpsAlarm = false;
        if (linkedRps != null && server.isLoaded(linkedRps)
                && server.getBlockEntity(linkedRps) instanceof RpsVotingCabinetBlockEntity rps) {
            var v = rps.evaluateNow();
            rpsTrippedCount = v.trippedCount();
            rpsScram = v.scramCommanded();
            rpsAlarm = v.singleChannelAlarm();
        }
        pidActive = false;
        pidTargetMW = 0;
        if (linkedPid != null && server.isLoaded(linkedPid)
                && server.getBlockEntity(linkedPid) instanceof AutoCrdmControllerBlockEntity pid) {
            pidActive = pid.autoPidEnabled();
            pidTargetMW = pid.targetPowerMW();
        }
        maxArmMicroSvH = 0.0;
        anyArmDamaged = false;
        for (var pos : linkedArms) {
            if (server.isLoaded(pos) && server.getBlockEntity(pos) instanceof AreaRadiationMonitorBlockEntity arm) {
                maxArmMicroSvH = Math.max(maxArmMicroSvH, arm.measuredTotalMicroSvH());
                if (!arm.detectorHealthy()) anyArmDamaged = true;
            }
        }
        int nextAlert = (facilityTripped || rpsScram) ? 3
                : (rpsAlarm || anyArmDamaged || maxArmMicroSvH >= 25.0) ? 2
                : facilityRunning ? 1 : 0;
        if (nextAlert != visualAlertLevel) {
            visualAlertLevel = nextAlert;
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public boolean exportScadaLog() {
        if (!stack(0).is(DetectorContent.SPECTRUM_DATA_CARD.get()) || !stack(1).isEmpty()) return false;
        pollTelemetry();
        String summaryId = facilityTripped ? "scada_scram_event"
                : facilityKind == 2 ? "scada_fusion_telemetry"
                : facilityKind == 1 ? "scada_fission_telemetry" : "scada_standby";
        var report = new SpectrumReportComponent(
                "control_room_scada",
                rpsScram ? "rps_2of3_scram" : pidActive ? "auto_crdm_pid" : "scada_monitor",
                true,
                Math.max(0.0, facilityPowerMW),
                summaryId,
                maxArmMicroSvH,
                !anyArmDamaged);
        items.extractItem(0, 1, false);
        items.setStackInSlot(1, SpectrumDataCardItem.of(report));
        setChanged();
        return true;
    }

    @Override protected void tick(ServerLevel world) {
        if (world.getGameTime() % 5 != 0) return;
        pollTelemetry();
    }

    public void recordObservation(ServerPlayer player) {
        GuideProgress.observeControlRoomScada(player,
                linkedFacility != null && linkedRps != null && linkedPid != null && !linkedArms.isEmpty());
    }

    @Override protected void observe(ServerPlayer player) {
        recordObservation(player);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        boolean ok = switch (button) {
            case 0 -> linkedFacility!=null && Access.write(player,linkedFacility) && triggerRemoteScram();
            case 1 -> {
                if (level instanceof ServerLevel server && linkedPid != null && server.isLoaded(linkedPid)
                        && server.getBlockEntity(linkedPid) instanceof AutoCrdmControllerBlockEntity pid) {
                    if(!Access.write(player,pid))yield false;
                    pid.toggleAutoRemote();
                    pollTelemetry();
                    yield true;
                }
                yield false;
            }
            case 2 -> {
                autoWireRoom();
                yield true;
            }
            case 3 -> exportScadaLog();
            default -> false;
        };
        if (ok) recordObservation(player);
        return ok;
    }

    @Override protected int reading(int index) {
        return switch (index) {
            case 0 -> facilityKind;
            case 1 -> (int) Math.min(Integer.MAX_VALUE, Math.round(facilityPowerMW * 10.0));
            case 2 -> (int) Math.min(Integer.MAX_VALUE, Math.round(facilityKeffOrQ * 1000.0));
            case 3 -> rpsTrippedCount;
            case 4 -> pidTargetMW;
            case 5 -> (int) Math.min(Integer.MAX_VALUE, Math.round(maxArmMicroSvH * 10.0));
            case 6 -> linkedArms.size();
            case 7 -> (facilityRunning ? 1 : 0) | (facilityTripped ? 2 : 0)
                    | (linkedRps != null ? 4 : 0) | (rpsScram ? 8 : 0)
                    | (rpsAlarm ? 16 : 0) | (linkedPid != null ? 32 : 0)
                    | (pidActive ? 64 : 0) | (anyArmDamaged ? 128 : 0);
            default -> visualAlertLevel;
        };
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putInt("va", visualAlertLevel);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        putPos(tag, "fac", linkedFacility);
        putPos(tag, "rps", linkedRps);
        putPos(tag, "pid", linkedPid);
        var armList = new ListTag();
        for (var pos : linkedArms) {
            var e = new CompoundTag();
            e.putInt("x", pos.getX());
            e.putInt("y", pos.getY());
            e.putInt("z", pos.getZ());
            armList.add(e);
        }
        tag.put("arms", armList);
        tag.putInt("va", visualAlertLevel);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        linkedFacility = getPos(tag, "fac");
        linkedRps = getPos(tag, "rps");
        linkedPid = getPos(tag, "pid");
        linkedArms.clear();
        var armList = tag.getList("arms", Tag.TAG_COMPOUND);
        for (int i = 0; i < armList.size(); i++) {
            var e = armList.getCompound(i);
            linkedArms.add(new BlockPos(e.getInt("x"), e.getInt("y"), e.getInt("z")));
        }
        visualAlertLevel = tag.getInt("va");
    }

    private static void putPos(CompoundTag tag, String key, BlockPos pos) {
        if (pos == null) return;
        tag.putInt(key + "X", pos.getX());
        tag.putInt(key + "Y", pos.getY());
        tag.putInt(key + "Z", pos.getZ());
    }

    private static BlockPos getPos(CompoundTag tag, String key) {
        if (!tag.contains(key + "X")) return null;
        return new BlockPos(tag.getInt(key + "X"), tag.getInt(key + "Y"), tag.getInt(key + "Z"));
    }
}
