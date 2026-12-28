package com.nucleolab.detector;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.GasDetectorSimulator.GasFillType;
import com.nucleolab.physics.detector.GasDetectorSimulator.GasTubeSpec;
import com.nucleolab.physics.detector.GasDetectorSimulator.WiringScheme;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import net.minecraft.network.codec.StreamCodec;

/** Persistent state of a fabricated Gas-Filled Detector (Ionization Chamber, Proportional Counter, or G-M Tube). */
public record GasDetectorComponent(
        String archetypeId,
        boolean electrodesPolished,
        double anodeCentering,
        boolean guardRingInstalled,
        boolean ceramicInsulatorClean,
        boolean vacuumBakedOut,
        boolean leakCheckPassed,
        String gasFillId,
        double p10MethanePercent,
        double quenchLifeRemaining,
        boolean calibrated,
        double calibratedVoltageV,
        String wiringSchemeId,
        double measuredDarkCurrentFa,
        double measuredPlateauSlope
) {
    public static final Codec<GasDetectorComponent> CODEC = RecordCodecBuilder.create(b -> b.group(
            Codec.STRING.fieldOf("archetype").forGetter(GasDetectorComponent::archetypeId),
            Codec.BOOL.fieldOf("polished").forGetter(GasDetectorComponent::electrodesPolished),
            Codec.DOUBLE.fieldOf("centering").forGetter(GasDetectorComponent::anodeCentering),
            Codec.BOOL.fieldOf("guard_ring").forGetter(GasDetectorComponent::guardRingInstalled),
            Codec.BOOL.fieldOf("ceramic_clean").forGetter(GasDetectorComponent::ceramicInsulatorClean),
            Codec.BOOL.fieldOf("baked_out").forGetter(GasDetectorComponent::vacuumBakedOut),
            Codec.BOOL.fieldOf("leak_ok").forGetter(GasDetectorComponent::leakCheckPassed),
            Codec.STRING.fieldOf("gas_fill").forGetter(GasDetectorComponent::gasFillId),
            Codec.DOUBLE.fieldOf("p10_ch4").forGetter(GasDetectorComponent::p10MethanePercent),
            Codec.DOUBLE.fieldOf("quench_life").forGetter(GasDetectorComponent::quenchLifeRemaining),
            Codec.BOOL.optionalFieldOf("calibrated", false).forGetter(GasDetectorComponent::calibrated),
            Codec.DOUBLE.optionalFieldOf("cal_v", 0.0).forGetter(GasDetectorComponent::calibratedVoltageV),
            Codec.STRING.optionalFieldOf("wiring", WiringScheme.SCHEME_A_ANODE_POS_HV.id).forGetter(GasDetectorComponent::wiringSchemeId),
            Codec.DOUBLE.optionalFieldOf("dark_fa", 0.0).forGetter(GasDetectorComponent::measuredDarkCurrentFa),
            Codec.DOUBLE.optionalFieldOf("slope", 0.0).forGetter(GasDetectorComponent::measuredPlateauSlope)
    ).apply(b, GasDetectorComponent::new));

    public static final StreamCodec<ByteBuf, GasDetectorComponent> STREAM_CODEC = new StreamCodec<>() {
        @Override public GasDetectorComponent decode(ByteBuf buf) {
            String arch = readStr(buf);
            int flags = buf.readUnsignedByte();
            double cent = buf.readDouble();
            String gas = readStr(buf);
            double ch4 = buf.readDouble();
            double qlife = buf.readDouble();
            double calV = buf.readDouble();
            String wiring = readStr(buf);
            double dark = buf.readDouble();
            double slope = buf.readDouble();
            return new GasDetectorComponent(arch,
                    (flags & 1) != 0, cent, (flags & 2) != 0, (flags & 4) != 0,
                    (flags & 8) != 0, (flags & 16) != 0, gas, ch4, qlife,
                    (flags & 32) != 0, calV, wiring, dark, slope);
        }

        @Override public void encode(ByteBuf buf, GasDetectorComponent v) {
            writeStr(buf, v.archetypeId);
            int flags = (v.electrodesPolished ? 1 : 0) | (v.guardRingInstalled ? 2 : 0)
                    | (v.ceramicInsulatorClean ? 4 : 0) | (v.vacuumBakedOut ? 8 : 0)
                    | (v.leakCheckPassed ? 16 : 0) | (v.calibrated ? 32 : 0);
            buf.writeByte(flags);
            buf.writeDouble(v.anodeCentering);
            writeStr(buf, v.gasFillId);
            buf.writeDouble(v.p10MethanePercent);
            buf.writeDouble(v.quenchLifeRemaining);
            buf.writeDouble(v.calibratedVoltageV);
            writeStr(buf, v.wiringSchemeId);
            buf.writeDouble(v.measuredDarkCurrentFa);
            buf.writeDouble(v.measuredPlateauSlope);
        }

        private static String readStr(ByteBuf buf) {
            int n = buf.readInt();
            byte[] b = new byte[n];
            buf.readBytes(b);
            return new String(b, StandardCharsets.UTF_8);
        }

        private static void writeStr(ByteBuf buf, String s) {
            byte[] b = s.getBytes(StandardCharsets.UTF_8);
            buf.writeInt(b.length);
            buf.writeBytes(b);
        }
    };

    public static GasDetectorComponent ideal(DetectorArchetype arch, boolean calibrated) {
        var s = GasTubeSpec.ideal(arch);
        double calV = arch == DetectorArchetype.IONIZATION_CHAMBER ? 180.0
                : arch == DetectorArchetype.PROPORTIONAL_COUNTER ? 620.0 : 1050.0;
        String w = arch == DetectorArchetype.IONIZATION_CHAMBER
                ? WiringScheme.ELECTROMETER_DC.id : WiringScheme.SCHEME_A_ANODE_POS_HV.id;
        return new GasDetectorComponent(arch.id, s.electrodesPolished(), s.anodeCentering(),
                s.guardRingInstalled(), s.ceramicInsulatorClean(), s.vacuumBakedOut(), s.leakCheckPassed(),
                s.gasFill().id, s.p10MethanePercent(), s.quenchLifeRemaining(),
                calibrated, calibrated ? calV : 0.0, w, calibrated ? 4.5 : 0.0, calibrated ? 2.8 : 0.0);
    }

    public DetectorArchetype archetype() { return DetectorArchetype.byId(archetypeId); }
    public GasFillType gasFill() { return GasFillType.byId(gasFillId); }
    public WiringScheme wiringScheme() { return WiringScheme.byId(wiringSchemeId); }

    public GasTubeSpec toSpec() {
        return new GasTubeSpec(archetype(), electrodesPolished, anodeCentering, guardRingInstalled,
                ceramicInsulatorClean, vacuumBakedOut, leakCheckPassed, gasFill(),
                p10MethanePercent, quenchLifeRemaining);
    }

    public GasDetectorComponent withCalibration(double voltageV, WiringScheme wiring, double darkFa, double slope) {
        return new GasDetectorComponent(archetypeId, electrodesPolished, anodeCentering, guardRingInstalled,
                ceramicInsulatorClean, vacuumBakedOut, leakCheckPassed, gasFillId, p10MethanePercent,
                quenchLifeRemaining, true, voltageV, wiring.id, darkFa, slope);
    }
}
