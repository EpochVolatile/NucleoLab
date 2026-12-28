package com.nucleolab.metrology;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Persistent ISO/IEC 17025 Traceable Calibration Certificate DataComponent storing:
 * calibration domain (dosimetry / activity / neutron), standard ID, calibrated subject,
 * calibration factor N, expanded uncertainty U (k=2, 95%), and issue game tick.
 */
public record CalibrationCertificateComponent(
        String domain,
        String standardId,
        String subjectId,
        double calFactorN,
        double expandedUncPctK2,
        long issuedTick
) {
    public static final Codec<CalibrationCertificateComponent> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.STRING.fieldOf("domain").forGetter(CalibrationCertificateComponent::domain),
            Codec.STRING.fieldOf("std").forGetter(CalibrationCertificateComponent::standardId),
            Codec.STRING.fieldOf("subj").forGetter(CalibrationCertificateComponent::subjectId),
            Codec.DOUBLE.fieldOf("n").forGetter(CalibrationCertificateComponent::calFactorN),
            Codec.DOUBLE.fieldOf("u95").forGetter(CalibrationCertificateComponent::expandedUncPctK2),
            Codec.LONG.fieldOf("tick").forGetter(CalibrationCertificateComponent::issuedTick)
    ).apply(inst, CalibrationCertificateComponent::new));

    public static final StreamCodec<ByteBuf, CalibrationCertificateComponent> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, CalibrationCertificateComponent::domain,
            ByteBufCodecs.STRING_UTF8, CalibrationCertificateComponent::standardId,
            ByteBufCodecs.STRING_UTF8, CalibrationCertificateComponent::subjectId,
            ByteBufCodecs.DOUBLE, CalibrationCertificateComponent::calFactorN,
            ByteBufCodecs.DOUBLE, CalibrationCertificateComponent::expandedUncPctK2,
            ByteBufCodecs.VAR_LONG, CalibrationCertificateComponent::issuedTick,
            CalibrationCertificateComponent::new);

    public static CalibrationCertificateComponent blank() {
        return new CalibrationCertificateComponent("blank", "unissued", "none", 1.0, 0.0, 0L);
    }

    public boolean isIssued() {
        return !"blank".equals(domain) && !"unissued".equals(standardId);
    }
}
