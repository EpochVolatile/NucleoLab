package com.nucleolab.detector;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.EnvironmentMode;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.ReadoutFrontend;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.SemiconductorResult;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.TestBenchInput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Semiconductor Reverse-Bias, I-V Leakage, Charge-Sensitive Preamp (CSPA) & Stress Calibration Bench.
 *  - Slot 0: SemiconductorDetectorItem (SBD, Si PIN, or CVD Diamond)
 *  - Slot 1: Standard Reference Source (Am-241 alpha, Fe-55 5.9 keV X-ray, Sr-90/Cs-137 beta)
 *  - Slot 2: Blank SpectrumDataCardItem (optional input for AE2/storage logging)
 *  - Slot 3: Exported filled SpectrumDataCardItem (output)
 */
public final class SemiconductorTestBenchBlockEntity extends LabMachine {
    private int reverseBiasV = 60;
    private int readoutIndex = 0; // 0 = CSPA, 1 = DC Electrometer, 2 = Raw Counter
    private boolean guardRingConnected = true;
    private boolean shieldGrounded = true;
    private int environmentIndex = 0; // 0 = 295K Room, 1 = 450K High Temp, 2 = 120x Beam Fluence

    private boolean visualHasChip;
    private boolean visualCalibrated;
    private boolean visualFaulted;
    private int visualColorRgb = DetectorArchetype.SBD_SILICON.emissionRgb;

    SemiconductorTestBenchBlockEntity(BlockPos pos, BlockState state) {
        super(SEMI_BENCH_ENTITY.get(), pos, state, SEMI_BENCH_MENU);
    }

    public ReadoutFrontend readout() {
        var vals = ReadoutFrontend.values();
        return vals[Math.floorMod(readoutIndex, vals.length)];
    }

    public EnvironmentMode environment() {
        var vals = EnvironmentMode.values();
        return vals[Math.floorMod(environmentIndex, vals.length)];
    }

    public boolean visualHasChip() { return visualHasChip; }
    public boolean visualCalibrated() { return visualCalibrated; }
    public boolean visualFaulted() { return visualFaulted; }
    public int visualColorRgb() { return visualColorRgb; }

    public void configure(int biasV, ReadoutFrontend readout, boolean guardConn, boolean shieldGnd, EnvironmentMode env) {
        reverseBiasV = Math.max(0, Math.min(380, biasV));
        readoutIndex = readout.ordinal();
        guardRingConnected = guardConn;
        shieldGrounded = shieldGnd;
        environmentIndex = env.ordinal();
        syncVisuals();
        setChanged();
    }

    public TestBenchInput currentInput() {
        if (!stack(0).is(SEMICONDUCTOR_DETECTOR.get())) return null;
        var chip = SemiconductorDetectorItem.data(stack(0));
        var src = sample(1);
        String srcId = src != null ? src.primaryNuclideId() : "";
        return new TestBenchInput(chip.toSpec(), reverseBiasV, readout(),
                guardRingConnected, shieldGrounded, environment(), srcId);
    }

    public SemiconductorResult measureNow() {
        var in = currentInput();
        return in == null ? null : SemiconductorDetectorSimulator.evaluate(in);
    }

    public boolean calibrateAndExport(ServerPlayer player) {
        var in = currentInput();
        if (in == null) return false;
        var res = SemiconductorDetectorSimulator.evaluate(in);
        if (!res.calibrationReady()) {
            syncVisuals();
            return false;
        }
        var cur = SemiconductorDetectorItem.data(stack(0));
        stack(0).set(SEMICONDUCTOR_DATA.get(), cur.withCalibration(
                reverseBiasV, res.leakageCurrentNanoAmps(), res.fwhmKeV(), res.chargeCollectionEfficiency()));

        if (player != null) {
            GuideProgress.observeSemiconductorCalibration(player, cur.archetype(), true);
        }

        if (stack(2).is(SPECTRUM_DATA_CARD.get()) && stack(3).isEmpty()) {
            var card = new SpectrumReportComponent(
                    cur.archetypeId(),
                    readout().id + "_" + environment().id,
                    true,
                    res.fwhmPercent(),
                    res.identifiedNuclideId(),
                    res.peakEnergyKeV(),
                    true
            );
            items.extractItem(2, 1, false);
            items.setStackInSlot(3, SpectrumDataCardItem.of(card));
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected void slotChanged(int slot) {
        if (slot == 0 || slot == 1) syncVisuals();
    }

    @Override protected void observe(ServerPlayer player) {
        if (stack(0).is(SEMICONDUCTOR_DETECTOR.get())) {
            var cur = SemiconductorDetectorItem.data(stack(0));
            if (cur.calibrated()) GuideProgress.observeSemiconductorCalibration(player, cur.archetype(), true);
        }
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> { return calibrateAndExport(player); }
            case 1 -> reverseBiasV = Math.max(0, reverseBiasV - 20);
            case 2 -> reverseBiasV = Math.min(380, reverseBiasV + 20);
            case 3 -> readoutIndex = (readoutIndex + 1) % ReadoutFrontend.values().length;
            case 4 -> guardRingConnected = !guardRingConnected;
            case 5 -> shieldGrounded = !shieldGrounded;
            case 6 -> environmentIndex = (environmentIndex + 1) % EnvironmentMode.values().length;
            default -> { return false; }
        }
        syncVisuals();
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        return switch (index) {
            case 0 -> reverseBiasV;
            case 1 -> readoutIndex;
            case 2 -> guardRingConnected ? 1 : 0;
            case 3 -> shieldGrounded ? 1 : 0;
            case 4 -> environmentIndex;
            default -> 0;
        };
    }

    private void syncVisuals() {
        visualHasChip = stack(0).is(SEMICONDUCTOR_DETECTOR.get());
        if (visualHasChip) {
            var cur = SemiconductorDetectorItem.data(stack(0));
            visualCalibrated = cur.calibrated();
            visualColorRgb = cur.archetype().emissionRgb;
            var m = measureNow();
            visualFaulted = m != null && !m.faults().isEmpty();
        } else {
            visualCalibrated = false;
            visualFaulted = false;
        }
        if (level instanceof ServerLevel server) {
            var sensor=visualHasChip?SemiconductorDetectorItem.data(stack(0)).archetype():null;
            com.nucleolab.machine.LabFixtures.select(server,this,sensor==null?0:
                    sensor==DetectorArchetype.SBD_SILICON?1:sensor==DetectorArchetype.SI_PIN?2:3);
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = super.getUpdateTag(registries);
        tag.putBoolean("vh", visualHasChip);
        tag.putBoolean("vc", visualCalibrated);
        tag.putBoolean("vf", visualFaulted);
        tag.putInt("vrgb", visualColorRgb);
        return tag;
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("bias")) reverseBiasV = tag.getInt("bias");
        readoutIndex = tag.getInt("ro");
        if (tag.contains("grd")) guardRingConnected = tag.getBoolean("grd");
        if (tag.contains("gnd")) shieldGrounded = tag.getBoolean("gnd");
        environmentIndex = tag.getInt("env");
        visualHasChip = tag.getBoolean("vh");
        visualCalibrated = tag.getBoolean("vc");
        visualFaulted = tag.getBoolean("vf");
        if (tag.contains("vrgb")) visualColorRgb = tag.getInt("vrgb");
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("bias", reverseBiasV);
        tag.putInt("ro", readoutIndex);
        tag.putBoolean("grd", guardRingConnected);
        tag.putBoolean("gnd", shieldGrounded);
        tag.putInt("env", environmentIndex);
        tag.putBoolean("vh", visualHasChip);
        tag.putBoolean("vc", visualCalibrated);
        tag.putBoolean("vf", visualFaulted);
        tag.putInt("vrgb", visualColorRgb);
    }
}
