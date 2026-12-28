package com.nucleolab.physics.accelerator;

/**
 * Pure-Java Hadron Radiotherapy (Proton / Carbon-12 Bragg Peak vs 6 MV X-Ray) & BNCT (10B(n,alpha)7Li) Kernel.
 */
public final class RadiotherapySimulator {
    private RadiotherapySimulator() {}

    public enum BeamModality {
        XRAY_6MV("xray_6mv", 1.0),
        PROTON_BRAGG("proton_bragg", 1.1),
        CARBON12_BRAGG("carbon12_bragg", 2.8);

        public final String id;
        public final double rbeFactor;

        BeamModality(String id, double rbeFactor) {
            this.id = id;
            this.rbeFactor = rbeFactor;
        }
    }

    public record BraggInput(
            BeamModality modality,
            double tumorDepthCm,
            double beamEnergyMeVPerU,
            boolean sobpModulatorOn
    ) {}

    public record BraggResult(
            double[] depthDose30Cm,
            double entranceDosePct,
            double tumorPeakDosePct,
            double exitDoseBehindTumorPct,
            double peakDepthCm,
            double therapeuticRatio,
            boolean planOptimal,
            String statusCode
    ) {}

    public record BnctInput(
            boolean epithermalBeamFilterOn,
            boolean bpaBoronDrugInfused,
            double tumorBoronPpm
    ) {}

    public record BnctResult(
            double tumorCellDoseGyEq,
            double healthyTissueDoseGyEq,
            double therapeuticRatio,
            boolean bnctQualified,
            String statusCode
    ) {}

    public static BraggResult evaluateBraggPeak(BraggInput in) {
        return com.nucleolab.physics.oncology.BeamModels.evaluateBraggPeak(in);
    }

    public static BnctResult evaluateBnct(BnctInput in) {
        return com.nucleolab.physics.oncology.BeamModels.evaluateBnct(in);
    }
}
