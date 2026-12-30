package com.nucleolab.advanced;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.SpectrumDataCardItem;
import com.nucleolab.detector.SpectrumReportComponent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator.CvCurveResult;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator.FourPointResult;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator.HeLeakResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.advanced.AdvancedContent.*;

/**
 * Precision Detector Metrology & QA Characterization Bench:
 *  - Mode 0: C-V Capacitance-Voltage Sweep (1/C^2 vs V) pinpointing exact Full-Depletion Voltage V_fd!
 *  - Mode 1: 4-Point Silicon Resistivity Sorter (CZ 15 Ohm*cm SBD vs FZ 12,000 Ohm*cm PIN/SDD)
 *  - Mode 2: Helium Mass-Spectrometer Vacuum Leak Detector (<= 1e-9 mbar*L/s UHV pass vs breach).
 */
public final class MetrologyBenchBlockEntity extends LabMachine {
    private int mode = 0; // 0=C-V, 1=4-Point, 2=He Leak
    private int sweepMaxV = 200;
    private boolean simulateSealBreach = false;
    private boolean ceramicCleaned = true;

    MetrologyBenchBlockEntity(BlockPos pos, BlockState state) {
        super(METROLOGY_ENTITY.get(), pos, state, METROLOGY_MENU);
    }

    public int mode() { return mode; }

    public void configure(int nextMode, int maxV, boolean breach, boolean cleanCeramic) {
        mode = Math.floorMod(nextMode, 3);
        sweepMaxV = Math.clamp(maxV, 60, 400);
        simulateSealBreach = breach;
        ceramicCleaned = cleanCeramic;
        setChanged();
    }

    private static boolean isGermanium(ItemStack s) {
        return s.is(HPGE_12N_INGOT.get()) || s.is(com.nucleolab.orbital.Orbit.GE.get());
    }

    public static boolean isValidSample(ItemStack s) {
        if (s.isEmpty()) return false;
        return s.is(DetectorContent.N_TYPE_SILICON_WAFER.get())
                || s.is(DetectorContent.HIGH_RESISTIVITY_SILICON_WAFER.get())
                || isGermanium(s)
                || s.is(DetectorContent.PMT_TUBE.get())
                || s.is(DetectorContent.HERMETIC_WINDOW_SEAL.get())
                || s.is(DetectorContent.GAS_DETECTOR_ASSEMBLY.get())
                || s.is(DetectorContent.HPGE_DETECTOR_HEAD.asItem());
    }

    public double sampleResistivityOhmCm() {
        var s = stack(0);
        if (s.is(DetectorContent.HIGH_RESISTIVITY_SILICON_WAFER.get())) return 12_000.0;
        if (isGermanium(s)) return 50_000.0;
        if (s.is(DetectorContent.N_TYPE_SILICON_WAFER.get())) return 15.0;
        return 0.0;
    }

    public CvCurveResult evaluateCv() {
        double rho = sampleResistivityOhmCm();
        return UpstreamProcessSimulator.evaluateCvCurve(Math.max(15.0, rho), 300.0, sweepMaxV);
    }

    public FourPointResult evaluateFourPoint() {
        return UpstreamProcessSimulator.evaluateFourPoint(Math.max(15.0, sampleResistivityOhmCm()), isGermanium(stack(0)));
    }

    public HeLeakResult evaluateHeLeak() {
        return UpstreamProcessSimulator.evaluateHeLeak(!simulateSealBreach, ceramicCleaned);
    }

    public boolean exportQaReport(ServerPlayer player) {
        if (stack(0).isEmpty() || (mode != 2 && sampleResistivityOhmCm() == 0)) return false;
        boolean pass = switch (mode) {
            case 0 -> sampleResistivityOhmCm() > 0 && evaluateCv().fullyDepletedAtTestV();
            case 1 -> sampleResistivityOhmCm() > 0;
            default -> evaluateHeLeak().uhvPass();
        };
        if (stack(1).is(DetectorContent.SPECTRUM_DATA_CARD.get()) && stack(2).isEmpty()) {
            double metric = switch (mode) {
                case 0 -> evaluateCv().fullDepletionVoltageV();
                case 1 -> sampleResistivityOhmCm();
                default -> evaluateHeLeak().log10LeakRate();
            };
            String label = mode == 0 ? "cv_vfd_volts" : mode == 1 ? evaluateFourPoint().classification() : "he_leak_log10";
            var rep = new SpectrumReportComponent("metrology_qa", label, pass, metric, label, metric, pass);
            items.extractItem(1, 1, false);
            items.setStackInSlot(2, SpectrumDataCardItem.of(rep));
        }
        GuideProgress.observeMetrologyQa(player, pass);
        setChanged();
        return pass;
    }

    @Override protected boolean press(ServerPlayer player, int button) {
        switch (button) {
            case 0 -> mode = (mode + 1) % 3;
            case 1 -> sweepMaxV = Math.max(60, sweepMaxV - 40);
            case 2 -> sweepMaxV = Math.min(400, sweepMaxV + 40);
            case 3 -> simulateSealBreach = !simulateSealBreach;
            case 4 -> ceramicCleaned = !ceramicCleaned;
            case 5 -> { return exportQaReport(player); }
            default -> { return false; }
        }
        setChanged();
        return true;
    }

    @Override protected int reading(int index) {
        return switch (index) {
            case 0 -> mode;
            case 1 -> sweepMaxV;
            case 2 -> simulateSealBreach ? 1 : 0;
            case 3 -> ceramicCleaned ? 1 : 0;
            case 4 -> (int) Math.round(sampleResistivityOhmCm());
            case 5 -> stack(0).isEmpty() ? 0 : 1;
            case 6 -> isGermanium(stack(0)) ? 1 : 0;
            default -> 0;
        };
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("m", mode);
        tag.putInt("sv", sweepMaxV);
        tag.putBoolean("br", simulateSealBreach);
        tag.putBoolean("cc", ceramicCleaned);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mode = tag.getInt("m");
        if (tag.contains("sv")) sweepMaxV = tag.getInt("sv");
        simulateSealBreach = tag.getBoolean("br");
        ceramicCleaned = !tag.contains("cc") || tag.getBoolean("cc");
    }
}
