package com.nucleolab.ic;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Persistent NeoForge 1.21.1 DataComponent storing a linked facility/sensor coordinate on an I&C Signal Cable. */
public record IcLinkComponent(int x, int y, int z, String kind) {
    public static final Codec<IcLinkComponent> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("x").forGetter(IcLinkComponent::x),
            Codec.INT.fieldOf("y").forGetter(IcLinkComponent::y),
            Codec.INT.fieldOf("z").forGetter(IcLinkComponent::z),
            Codec.STRING.optionalFieldOf("kind", "facility").forGetter(IcLinkComponent::kind)
    ).apply(i, IcLinkComponent::new));

    public static final StreamCodec<ByteBuf, IcLinkComponent> STREAM_CODEC = new StreamCodec<>() {
        @Override public IcLinkComponent decode(ByteBuf b) {
            return new IcLinkComponent(b.readInt(), b.readInt(), b.readInt(), ByteBufCodecs.STRING_UTF8.decode(b));
        }

        @Override public void encode(ByteBuf b, IcLinkComponent v) {
            b.writeInt(v.x); b.writeInt(v.y); b.writeInt(v.z);
            ByteBufCodecs.STRING_UTF8.encode(b, v.kind);
        }
    };

    public BlockPos pos() {
        return new BlockPos(x, y, z);
    }
}
