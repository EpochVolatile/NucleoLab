package com.nucleolab.detector;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.McaCalibration;
import com.nucleolab.physics.detector.OpticalChainModel;
import com.nucleolab.physics.detector.PhotodetectorType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Persistent state of an assembled scintillation detector probe (crystal + optical grease +
 * hermetic seal + photodetector + light-tight housing + MCA 2-point energy calibration).
 */
public record DetectorProbeComponent(
        ScintillatorCrystalComponent crystal,
        String photodetectorId,
        boolean opticalCoupled,
        boolean lightTightHousing,
        boolean calibrated,
        double calSlope,
        double calIntercept,
        double calGainRef,
        double measuredFwhm662
) {
    public static final Codec<DetectorProbeComponent> CODEC = RecordCodecBuilder.create(b -> b.group(
            ScintillatorCrystalComponent.CODEC.fieldOf("crystal").forGetter(DetectorProbeComponent::crystal),
            Codec.STRING.fieldOf("photodetector").forGetter(DetectorProbeComponent::photodetectorId),
            Codec.BOOL.fieldOf("optical_coupled").forGetter(DetectorProbeComponent::opticalCoupled),
            Codec.BOOL.fieldOf("light_tight").forGetter(DetectorProbeComponent::lightTightHousing),
            Codec.BOOL.optionalFieldOf("calibrated", false).forGetter(DetectorProbeComponent::calibrated),
            Codec.DOUBLE.optionalFieldOf("cal_slope", 8.0).forGetter(DetectorProbeComponent::calSlope),
            Codec.DOUBLE.optionalFieldOf("cal_intercept", 0.0).forGetter(DetectorProbeComponent::calIntercept),
            Codec.DOUBLE.optionalFieldOf("cal_gain", 1.0).forGetter(DetectorProbeComponent::calGainRef),
            Codec.DOUBLE.optionalFieldOf("fwhm662", 0.0).forGetter(DetectorProbeComponent::measuredFwhm662)
    ).apply(b, DetectorProbeComponent::new));

    public static final StreamCodec<ByteBuf, DetectorProbeComponent> STREAM_CODEC = new StreamCodec<>() {
        @Override public DetectorProbeComponent decode(ByteBuf buf) {
            var crystal = ScintillatorCrystalComponent.STREAM_CODEC.decode(buf);
            int len = buf.readInt();
            byte[] bytes = new byte[len];
            buf.readBytes(bytes);
            String pd = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
            int flags = buf.readUnsignedByte();
            double slope = buf.readDouble();
            double intercept = buf.readDouble();
            double gain = buf.readDouble();
            double fwhm = buf.readDouble();
            return new DetectorProbeComponent(crystal, pd,
                    (flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0,
                    slope, intercept, gain, fwhm);
        }

        @Override public void encode(ByteBuf buf, DetectorProbeComponent v) {
            ScintillatorCrystalComponent.STREAM_CODEC.encode(buf, v.crystal);
            byte[] bytes = v.photodetectorId.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            buf.writeInt(bytes.length);
            buf.writeBytes(bytes);
            int flags = (v.opticalCoupled ? 1 : 0) | (v.lightTightHousing ? 2 : 0) | (v.calibrated ? 4 : 0);
            buf.writeByte(flags);
            buf.writeDouble(v.calSlope);
            buf.writeDouble(v.calIntercept);
            buf.writeDouble(v.calGainRef);
            buf.writeDouble(v.measuredFwhm662);
        }
    };

    public static DetectorProbeComponent assemble(ScintillatorCrystalComponent crystal,
                                                  PhotodetectorType photodetector,
                                                  boolean opticalCoupled,
                                                  boolean hermeticSealed,
                                                  boolean lightTightHousing) {
        return new DetectorProbeComponent(
                crystal.withHermeticSeal(hermeticSealed),
                photodetector.id,
                opticalCoupled,
                lightTightHousing,
                false, 8.0, 0.0, 1.0, 0.0
        );
    }

    public static DetectorProbeComponent ideal(DetectorArchetype archetype, PhotodetectorType sensor, boolean calibrated) {
        var c = ScintillatorCrystalComponent.ideal(archetype);
        var base = new DetectorProbeComponent(c, sensor.id, true, true, false, 8.0, 0.0, 1.0, 0.0);
        if (!calibrated) return base;
        var report = OpticalChainModel.evaluate(base.toAssemblyInput(0.0, 0.0, 0));
        return base.withCalibration(new McaCalibration(true, 8.0, 0.0, 1.0, report.fwhmPercentAt662KeV()));
    }

    public DetectorArchetype archetype() { return crystal.archetype(); }
    public PhotodetectorType photodetector() { return PhotodetectorType.byId(photodetectorId); }

    public OpticalChainModel.AssemblyInput toAssemblyInput(double hvOffset, double hvRipple, int ambientLight) {
        return new OpticalChainModel.AssemblyInput(
                crystal.archetype(),
                crystal.crystalQuality(),
                crystal.dopantEfficiency(),
                crystal.cracked(),
                crystal.oxygenQuenched(),
                crystal.annealed(),
                crystal.polished(),
                crystal.reflectorCoated(),
                opticalCoupled,
                crystal.hermeticSealed(),
                crystal.moistureDamage(),
                lightTightHousing,
                photodetector(),
                hvOffset,
                hvRipple,
                ambientLight, crystal.orbital()
        );
    }

    public McaCalibration toCalibration() {
        return calibrated
                ? new McaCalibration(true, calSlope, calIntercept, calGainRef, measuredFwhm662)
                : McaCalibration.uncalibrated();
    }

    public DetectorProbeComponent withCalibration(McaCalibration cal) {
        return new DetectorProbeComponent(crystal, photodetectorId, opticalCoupled, lightTightHousing,
                cal.calibrated(), cal.slopeKeVPerChannel(), cal.interceptKeV(),
                cal.referenceGainFactor(), cal.measuredFwhm662Percent());
    }

    public DetectorProbeComponent advanceMoisture(long currentTick, boolean inRain) {
        var updated = crystal.advanceMoisture(currentTick, inRain);
        if (updated == crystal) return this;
        return new DetectorProbeComponent(updated, photodetectorId, opticalCoupled, lightTightHousing,
                calibrated, calSlope, calIntercept, calGainRef, measuredFwhm662);
    }
}
