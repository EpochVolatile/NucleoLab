package com.nucleolab.radiation;

import com.nucleolab.NucleoLab;
import com.nucleolab.physics.radiation.DoseBreakdown;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SyncDosePayload(PlayerRadiation data) implements CustomPacketPayload {
    public static final Type<SyncDosePayload> TYPE = new Type<>(NucleoLab.id("dose"));
    public static final StreamCodec<FriendlyByteBuf, SyncDosePayload> CODEC = StreamCodec.of(
            (buf, payload) -> {
                var r = payload.data.rate();
                buf.writeDouble(r.alpha()).writeDouble(r.beta()).writeDouble(r.gamma()).writeDouble(r.neutron());
                buf.writeDouble(payload.data.cumulative());
            },
            buf -> new SyncDosePayload(new PlayerRadiation(new DoseBreakdown(buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble()), buf.readDouble())));

    @Override public Type<SyncDosePayload> type() { return TYPE; }
}
