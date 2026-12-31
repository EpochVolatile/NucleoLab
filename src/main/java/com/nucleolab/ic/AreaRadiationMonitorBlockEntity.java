package com.nucleolab.ic;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator;
import com.nucleolab.radiation.RadiationField;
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
 * Live Area Radiation Monitor (ARM) & Harsh-Field Detector Endurance Station.
 * Measures real 3D RadiationField.at(...) dose rates (alpha/beta/gamma/neutron), outputs live
 * Redstone alarm power (0..15), streams telemetry to the Control Room SCADA Wall, and proves
 * live radiation hardness of CVD Diamond / Fission Chamber vs Silicon SBD/PIN in harsh beams!
 */
public final class AreaRadiationMonitorBlockEntity extends LabMachine implements IcSignalCableItem.IcLinkSource {
    private int alarmThresholdMicroSvH = 25;
    private boolean harshBeamTestMode;
    private double measuredTotalMicroSvH;
    private double measuredNeutronMicroSvH;
    private double measuredGammaMicroSvH;
    private boolean detectorHealthy = true;
    private int redstoneSignal;

    // Client-synced beacon state (0=green, 1=amber warn, 2=red alarm, 3=sensor damaged)
    private int visualAlarmState;

    AreaRadiationMonitorBlockEntity(BlockPos pos, BlockState state) {
        super(ARM_ENTITY.get(), pos, state, ARM_MENU);
    }

    public int alarmThresholdMicroSvH() { return alarmThresholdMicroSvH; }
    public boolean harshBeamTestMode() { return harshBeamTestMode; }
    public double measuredTotalMicroSvH() { return measuredTotalMicroSvH; }
    public double measuredNeutronMicroSvH() { return measuredNeutronMicroSvH; }
    public double measuredGammaMicroSvH() { return measuredGammaMicroSvH; }
    public boolean detectorHealthy() { return detectorHealthy; }
    public int redstoneSignal() { return redstoneSignal; }
    public int visualAlarmState() { return visualAlarmState; }

    @Override public String icSourceKind() { return "arm"; }

    public void configure(int thresholdMicroSvH, boolean harshTest) {
        alarmThresholdMicroSvH = Math.clamp(thresholdMicroSvH, 2, 500);
        harshBeamTestMode = harshTest;
        sampleNow();
        setChanged();
    }

    public DetectorArchetype mountedArchetype() {
        var s = stack(0);
        if (s.isEmpty()) return null;
        if (s.is(HE3_NEUTRON_TUBE.get()) || s.is(BF3_NEUTRON_TUBE.get())) return DetectorArchetype.HE3_PROPORTIONAL;
        if (s.is(FISSION_CHAMBER_PROBE.get())) return DetectorArchetype.FISSION_CHAMBER;
        if (s.is(CLYC_PSD_PROBE.get())) return DetectorArchetype.CLYC_PSD;
        return NimCrateBlockEntity.archetypeFromStack(s);
    }

    public void sampleNow() {
        if (!(level instanceof ServerLevel server)) return;
        var field = RadiationField.at(server, RadiationField.center(worldPosition));
        double total = field.total();
        double neutron = field.neutron();
        double gamma = field.gamma();
        if (harshBeamTestMode) {
            total = Math.max(total, 260.0);
            neutron = Math.max(neutron, 110.0);
            gamma = Math.max(gamma, 150.0);
        }
        measuredTotalMicroSvH = total;
        measuredNeutronMicroSvH = neutron;
        measuredGammaMicroSvH = gamma;

        var arch = mountedArchetype();
        detectorHealthy = arch == null
                || NuclearIcControllerSimulator.detectorSurvivesHarshField(arch, total, neutron);
        int nextSig = NuclearIcControllerSimulator.armAlarmRedstoneLevel(total, alarmThresholdMicroSvH);
        if (nextSig != redstoneSignal) {
            redstoneSignal = nextSig;
            server.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        }
        int nextVis = !detectorHealthy ? 3 : nextSig >= 15 ? 2 : nextSig > 0 ? 1 : 0;
        if (nextVis != visualAlarmState) {
            visualAlarmState = nextVis;
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override protected void tick(ServerLevel world) {
        if (world.getGameTime() % 5 != 0) return;
        sampleNow();
    }

    @Override protected void slotChanged(int slot) {
        sampleNow();
    }

    public void recordObservation(ServerPlayer player) {
        GuideProgress.observeArmMonitor(player, redstoneSignal >= 15 && mountedArchetype() != null);
    }

    @Override protected void observe(ServerPlayer player) {
        recordObservation(player);
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> alarmThresholdMicroSvH = Math.max(2, alarmThresholdMicroSvH - 5);
            case 1 -> alarmThresholdMicroSvH = Math.min(500, alarmThresholdMicroSvH + 5);
            case 2 -> harshBeamTestMode = !harshBeamTestMode;
            default -> { return false; }
        }
        sampleNow();
        recordObservation(player);
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        return switch (index) {
            case 0 -> alarmThresholdMicroSvH;
            case 1 -> (int) Math.min(Integer.MAX_VALUE, Math.round(measuredTotalMicroSvH * 10.0));
            case 2 -> (int) Math.min(Integer.MAX_VALUE, Math.round(measuredGammaMicroSvH * 10.0));
            case 3 -> (int) Math.min(Integer.MAX_VALUE, Math.round(measuredNeutronMicroSvH * 10.0));
            case 4 -> redstoneSignal;
            case 5 -> (detectorHealthy ? 1 : 0) | (harshBeamTestMode ? 2 : 0)
                    | (mountedArchetype() != null ? 4 : 0);
            default -> visualAlarmState;
        };
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putInt("va", visualAlarmState);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("thr", alarmThresholdMicroSvH);
        tag.putBoolean("hb", harshBeamTestMode);
        tag.putDouble("mt", measuredTotalMicroSvH);
        tag.putDouble("mn", measuredNeutronMicroSvH);
        tag.putDouble("mg", measuredGammaMicroSvH);
        tag.putBoolean("dh", detectorHealthy);
        tag.putInt("rs", redstoneSignal);
        tag.putInt("va", visualAlarmState);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        tag=com.nucleolab.server.SavedValues.finiteReadings(tag);
        super.loadAdditional(tag, registries);
        if (tag.contains("thr")) alarmThresholdMicroSvH = tag.getInt("thr");
        harshBeamTestMode = tag.getBoolean("hb");
        measuredTotalMicroSvH = tag.getDouble("mt");
        measuredNeutronMicroSvH = tag.getDouble("mn");
        measuredGammaMicroSvH = tag.getDouble("mg");
        detectorHealthy = !tag.contains("dh") || tag.getBoolean("dh");
        redstoneSignal = tag.getInt("rs");
        visualAlarmState = tag.getInt("va");
    }
}
