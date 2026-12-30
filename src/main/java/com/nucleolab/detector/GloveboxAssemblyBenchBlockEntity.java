package com.nucleolab.detector;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.detector.OpticalChainModel;
import com.nucleolab.physics.detector.PhotodetectorType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Dry Inert Glovebox for final scintillation detector assembly:
 * - Slot 0: Scintillator ingot (required)
 * - Slot 1: Photodetector (PMT tube or SiPM array, required)
 * - Slot 2: Optical silicone grease (optional; omitting demonstrates air-gap TIR photon loss)
 * - Slot 3: Hermetic Al/Be window seal (optional; omitting leaves NaI(Tl) vulnerable to deliquescence)
 * - Slot 4: Light-tight housing (optional; omitting causes ambient-light flooding)
 * - Slot 5: Finished DetectorProbeItem output
 */
public final class GloveboxAssemblyBenchBlockEntity extends LabMachine {
    GloveboxAssemblyBenchBlockEntity(BlockPos pos, BlockState state) {
        super(GLOVEBOX_ENTITY.get(), pos, state, GLOVEBOX_MENU);
    }

    private PhotodetectorType selectedSensor() {
        if (stack(1).is(PMT_TUBE.get())) return PhotodetectorType.PMT_BIALKALI;
        if (stack(1).is(SIPM_SENSOR.get())) return PhotodetectorType.SIPM_ARRAY;
        return PhotodetectorType.NONE;
    }

    public OpticalChainModel.OpticalChainReport preview() {
        if (!stack(0).is(SCINTILLATOR_INGOT.get())) return null;
        var crystal = ScintillatorIngotItem.data(stack(0));
        var sensor = selectedSensor();
        boolean coupled = stack(2).is(OPTICAL_SILICONE_GREASE.get());
        boolean sealed = stack(3).is(HERMETIC_WINDOW_SEAL.get());
        boolean lightTight = stack(4).is(LIGHT_TIGHT_HOUSING.get());
        var probe = DetectorProbeComponent.assemble(crystal, sensor, coupled, sealed, lightTight);
        return OpticalChainModel.evaluate(probe.toAssemblyInput(0.0, 0.0, lightTight ? 0 : 12));
    }

    public boolean assembleNow() {
        if (!stack(0).is(SCINTILLATOR_INGOT.get()) || selectedSensor() == PhotodetectorType.NONE) return false;
        if (!stack(5).isEmpty()) return false;
        var crystal = ScintillatorIngotItem.unpack(stack(0), level.getGameTime());
        var sensor = selectedSensor();
        boolean coupled = stack(2).is(OPTICAL_SILICONE_GREASE.get());
        boolean sealed = stack(3).is(HERMETIC_WINDOW_SEAL.get());
        boolean lightTight = stack(4).is(LIGHT_TIGHT_HOUSING.get());

        items.extractItem(0, 1, false);
        items.extractItem(1, 1, false);
        if (coupled) items.extractItem(2, 1, false);
        if (sealed) items.extractItem(3, 1, false);
        if (lightTight) items.extractItem(4, 1, false);

        var probe = DetectorProbeComponent.assemble(crystal, sensor, coupled, sealed, lightTight);
        items.setStackInSlot(5, DetectorProbeItem.of(probe));
        setChanged();
        return true;
    }

    @Override protected void observe(ServerPlayer player) {
        if (stack(5).is(DETECTOR_PROBE.get())) {
            GuideProgress.observeDetectorAssembly(player, DetectorProbeItem.data(stack(5)).archetype());
        }
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        if (button == 0 && assembleNow()) {
            if (stack(5).is(DETECTOR_PROBE.get())) {
                GuideProgress.observeDetectorAssembly(player, DetectorProbeItem.data(stack(5)).archetype());
            }
            return true;
        }
        return false;
    }

    @Override protected int reading(int index) {
        var report = preview();
        boolean hasCrystal = stack(0).is(SCINTILLATOR_INGOT.get());
        var sensor = selectedSensor();
        return switch (index) {
            case 0 -> hasCrystal ? 1 : 0;
            case 1 -> sensor.ordinal();
            case 2 -> stack(2).is(OPTICAL_SILICONE_GREASE.get()) ? 1 : 0;
            case 3 -> stack(3).is(HERMETIC_WINDOW_SEAL.get()) ? 1 : 0;
            case 4 -> stack(4).is(LIGHT_TIGHT_HOUSING.get()) ? 1 : 0;
            case 5 -> report != null ? (int) Math.round(report.fwhmPercentAt662KeV() * 10.0) : 0;
            case 6 -> report != null ? (int) Math.round(report.photonCollectionEfficiency() * 100.0) : 0;
            case 7 -> report != null ? (int) Math.round(report.photoelectronsAt662KeV()) : 0;
            case 8 -> report != null ? report.primaryFault().ordinal() : 0;
            case 9 -> (hasCrystal && sensor != PhotodetectorType.NONE && stack(5).isEmpty()) ? 1 : 0;
            default -> 0;
        };
    }
}
