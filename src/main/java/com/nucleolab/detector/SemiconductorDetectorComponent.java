package com.nucleolab.detector;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.SemiconductorChipSpec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Persistent NeoForge 1.21.1 DataComponent storing fabrication, surface hygiene, passivation,
 * crystal quality, Guard Ring, and calibration telemetry of a Semiconductor Detector
 * (Gold-Silicon SBD, Silicon PIN Diode, or CVD Diamond Detector).
 */
public record SemiconductorDetectorComponent(
        String archetypeId,
        boolean surfaceClean,
        double goldThicknessNm,
        double resistivityKOhmCm,
        boolean passivationIntact,
        boolean cvdSingleCrystal,
        double cvdDefectDensity,
        boolean guardRingInstalled,
        boolean ceramicFeedthroughOk,
        boolean hermeticSealed,
        boolean calibrated,
        double calibratedBiasV,
        double measuredLeakageNa,
        double measuredFwhmKeV,
        double measuredCce
) {
    public static final Codec<SemiconductorDetectorComponent> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("archetype").forGetter(SemiconductorDetectorComponent::archetypeId),
            Codec.BOOL.optionalFieldOf("clean", true).forGetter(SemiconductorDetectorComponent::surfaceClean),
            Codec.DOUBLE.optionalFieldOf("au_nm", 30.0).forGetter(SemiconductorDetectorComponent::goldThicknessNm),
            Codec.DOUBLE.optionalFieldOf("rho_kohm", 12.0).forGetter(SemiconductorDetectorComponent::resistivityKOhmCm),
            Codec.BOOL.optionalFieldOf("passivation", true).forGetter(SemiconductorDetectorComponent::passivationIntact),
            Codec.BOOL.optionalFieldOf("sc_cvd", false).forGetter(SemiconductorDetectorComponent::cvdSingleCrystal),
            Codec.DOUBLE.optionalFieldOf("defects", 0.05).forGetter(SemiconductorDetectorComponent::cvdDefectDensity),
            Codec.BOOL.optionalFieldOf("guard", true).forGetter(SemiconductorDetectorComponent::guardRingInstalled),
            Codec.BOOL.optionalFieldOf("ceramic", true).forGetter(SemiconductorDetectorComponent::ceramicFeedthroughOk),
            Codec.BOOL.optionalFieldOf("sealed", true).forGetter(SemiconductorDetectorComponent::hermeticSealed),
            Codec.BOOL.optionalFieldOf("calibrated", false).forGetter(SemiconductorDetectorComponent::calibrated),
            Codec.DOUBLE.optionalFieldOf("bias_v", 0.0).forGetter(SemiconductorDetectorComponent::calibratedBiasV),
            Codec.DOUBLE.optionalFieldOf("leak_na", 0.0).forGetter(SemiconductorDetectorComponent::measuredLeakageNa),
            Codec.DOUBLE.optionalFieldOf("fwhm_kev", 0.0).forGetter(SemiconductorDetectorComponent::measuredFwhmKeV),
            Codec.DOUBLE.optionalFieldOf("cce", 0.0).forGetter(SemiconductorDetectorComponent::measuredCce)
    ).apply(i, SemiconductorDetectorComponent::new));

    public static final StreamCodec<ByteBuf, SemiconductorDetectorComponent> STREAM_CODEC = new StreamCodec<>() {
        @Override public SemiconductorDetectorComponent decode(ByteBuf b) {
            return new SemiconductorDetectorComponent(
                    ByteBufCodecs.STRING_UTF8.decode(b),
                    b.readBoolean(), b.readDouble(), b.readDouble(),
                    b.readBoolean(), b.readBoolean(), b.readDouble(),
                    b.readBoolean(), b.readBoolean(), b.readBoolean(),
                    b.readBoolean(), b.readDouble(), b.readDouble(), b.readDouble(), b.readDouble());
        }

        @Override public void encode(ByteBuf b, SemiconductorDetectorComponent v) {
            ByteBufCodecs.STRING_UTF8.encode(b, v.archetypeId);
            b.writeBoolean(v.surfaceClean); b.writeDouble(v.goldThicknessNm); b.writeDouble(v.resistivityKOhmCm);
            b.writeBoolean(v.passivationIntact); b.writeBoolean(v.cvdSingleCrystal); b.writeDouble(v.cvdDefectDensity);
            b.writeBoolean(v.guardRingInstalled); b.writeBoolean(v.ceramicFeedthroughOk); b.writeBoolean(v.hermeticSealed);
            b.writeBoolean(v.calibrated); b.writeDouble(v.calibratedBiasV); b.writeDouble(v.measuredLeakageNa);
            b.writeDouble(v.measuredFwhmKeV); b.writeDouble(v.measuredCce);
        }
    };

    public static SemiconductorDetectorComponent ideal(DetectorArchetype arch, boolean calibrated) {
        var spec = SemiconductorChipSpec.ideal(arch);
        double bias = arch == DetectorArchetype.SBD_SILICON ? 60.0
                : arch == DetectorArchetype.SI_PIN ? 160.0 : 250.0;
        double leak = arch == DetectorArchetype.SBD_SILICON ? 10.5
                : arch == DetectorArchetype.SI_PIN ? 2.1 : 0.01;
        double fwhm = arch == DetectorArchetype.SBD_SILICON ? 20.5
                : arch == DetectorArchetype.SI_PIN ? 0.19 : 24.0;
        return new SemiconductorDetectorComponent(
                spec.archetype().id, spec.surfaceClean(), spec.goldThicknessNm(),
                spec.resistivityKOhmCm(), spec.passivationIntact(), spec.cvdSingleCrystal(),
                spec.cvdDefectDensity(), spec.guardRingInstalled(), spec.ceramicFeedthroughOk(),
                spec.hermeticSealed(), calibrated, calibrated ? bias : 0.0,
                calibrated ? leak : 0.0, calibrated ? fwhm : 0.0, calibrated ? 0.985 : 0.0);
    }

    public DetectorArchetype archetype() {
        return DetectorArchetype.byId(archetypeId);
    }

    public SemiconductorChipSpec toSpec() {
        return new SemiconductorChipSpec(archetype(), surfaceClean, goldThicknessNm, resistivityKOhmCm,
                passivationIntact, cvdSingleCrystal, cvdDefectDensity,
                guardRingInstalled, ceramicFeedthroughOk, hermeticSealed);
    }

    public SemiconductorDetectorComponent withCalibration(double biasV, double leakNa, double fwhmKeV, double cce) {
        return new SemiconductorDetectorComponent(archetypeId, surfaceClean, goldThicknessNm, resistivityKOhmCm,
                passivationIntact, cvdSingleCrystal, cvdDefectDensity, guardRingInstalled, ceramicFeedthroughOk,
                hermeticSealed, true, biasV, leakNa, fwhmKeV, cce);
    }

    public SemiconductorDetectorComponent contaminated() {
        return new SemiconductorDetectorComponent(archetypeId, false, goldThicknessNm, resistivityKOhmCm,
                passivationIntact, cvdSingleCrystal, cvdDefectDensity, guardRingInstalled, ceramicFeedthroughOk,
                hermeticSealed, false, calibratedBiasV, measuredLeakageNa, measuredFwhmKeV, measuredCce);
    }
}
