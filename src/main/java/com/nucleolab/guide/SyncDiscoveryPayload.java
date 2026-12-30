package com.nucleolab.guide;

import com.nucleolab.NucleoLab;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.Event;

/** Partial experiments are read from the same advancements that store their completion. */
public record SyncDiscoveryPayload(PlayerDiscoveryData data, int shields, int fuelSteps, boolean open,
                                   boolean standardModel,String honours) implements CustomPacketPayload {
    public SyncDiscoveryPayload(PlayerDiscoveryData data,int shields,int fuelSteps,boolean open,boolean wall){
        this(data,shields,fuelSteps,open,wall,"");
    }
    public SyncDiscoveryPayload(PlayerDiscoveryData data, int shields, int fuelSteps, boolean open) {
        this(data, shields, fuelSteps, open, false);
    }

    public SyncDiscoveryPayload(PlayerDiscoveryData data, int shields, boolean open) {
        this(data, shields, 0, open);
    }

    public static final Type<SyncDiscoveryPayload> TYPE = new Type<>(NucleoLab.id("discovery"));
    public static final StreamCodec<ByteBuf, SyncDiscoveryPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.fromCodec(PlayerDiscoveryData.CODEC), SyncDiscoveryPayload::data,
            ByteBufCodecs.VAR_INT, SyncDiscoveryPayload::shields,
            ByteBufCodecs.VAR_INT, SyncDiscoveryPayload::fuelSteps,
            ByteBufCodecs.BOOL, SyncDiscoveryPayload::open,
            ByteBufCodecs.BOOL, SyncDiscoveryPayload::standardModel, ByteBufCodecs.STRING_UTF8, SyncDiscoveryPayload::honours, SyncDiscoveryPayload::new);

    @Override public Type<SyncDiscoveryPayload> type() { return TYPE; }

    public static final class Received extends Event {
        public final SyncDiscoveryPayload packet;
        public Received(SyncDiscoveryPayload packet) { this.packet = packet; }
    }
}
