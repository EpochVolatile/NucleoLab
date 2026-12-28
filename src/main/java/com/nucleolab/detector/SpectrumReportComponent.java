package com.nucleolab.detector;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import net.minecraft.network.codec.StreamCodec;

/** Portable MCA Calibration Certificate and Gamma/LSC Spectrum Report stored on a data card. */
public record SpectrumReportComponent(
        String detectorId,
        String photodetectorId,
        boolean calibrated,
        double fwhm662,
        String identifiedNuclideId,
        double primaryPeakKeV,
        boolean passed
) {
    public static final Codec<SpectrumReportComponent> CODEC = RecordCodecBuilder.create(b -> b.group(
            Codec.STRING.fieldOf("detector").forGetter(SpectrumReportComponent::detectorId),
            Codec.STRING.fieldOf("photodetector").forGetter(SpectrumReportComponent::photodetectorId),
            Codec.BOOL.fieldOf("calibrated").forGetter(SpectrumReportComponent::calibrated),
            Codec.DOUBLE.fieldOf("fwhm662").forGetter(SpectrumReportComponent::fwhm662),
            Codec.STRING.fieldOf("nuclide").forGetter(SpectrumReportComponent::identifiedNuclideId),
            Codec.DOUBLE.fieldOf("peak_kev").forGetter(SpectrumReportComponent::primaryPeakKeV),
            Codec.BOOL.fieldOf("passed").forGetter(SpectrumReportComponent::passed)
    ).apply(b, SpectrumReportComponent::new));

    public static final StreamCodec<ByteBuf, SpectrumReportComponent> STREAM_CODEC = new StreamCodec<>() {
        @Override public SpectrumReportComponent decode(ByteBuf buf) {
            String det = readStr(buf);
            String pd = readStr(buf);
            int flags = buf.readUnsignedByte();
            double fwhm = buf.readDouble();
            String nuc = readStr(buf);
            double peak = buf.readDouble();
            return new SpectrumReportComponent(det, pd, (flags & 1) != 0, fwhm, nuc, peak, (flags & 2) != 0);
        }

        @Override public void encode(ByteBuf buf, SpectrumReportComponent v) {
            writeStr(buf, v.detectorId);
            writeStr(buf, v.photodetectorId);
            buf.writeByte((v.calibrated ? 1 : 0) | (v.passed ? 2 : 0));
            buf.writeDouble(v.fwhm662);
            writeStr(buf, v.identifiedNuclideId);
            buf.writeDouble(v.primaryPeakKeV);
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
}
