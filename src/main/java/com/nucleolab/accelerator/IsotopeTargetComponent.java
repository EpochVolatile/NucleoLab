package com.nucleolab.accelerator;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Persistent DataComponent tracking irradiated target capsule nuclide, route, and MBq yield before Hot Cell separation. */
public record IsotopeTargetComponent(String nuclideId, String routeId, double activityMBq) {
    public static final Codec<IsotopeTargetComponent> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.STRING.fieldOf("nuc").forGetter(IsotopeTargetComponent::nuclideId),
            Codec.STRING.fieldOf("route").forGetter(IsotopeTargetComponent::routeId),
            Codec.DOUBLE.fieldOf("mbq").forGetter(IsotopeTargetComponent::activityMBq)
    ).apply(inst, IsotopeTargetComponent::new));

    public static final StreamCodec<ByteBuf, IsotopeTargetComponent> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, IsotopeTargetComponent::nuclideId,
            ByteBufCodecs.STRING_UTF8, IsotopeTargetComponent::routeId,
            ByteBufCodecs.DOUBLE, IsotopeTargetComponent::activityMBq,
            IsotopeTargetComponent::new);

    public static IsotopeTargetComponent empty() {
        return new IsotopeTargetComponent("f18", "unirradiated", 0.0);
    }

    public boolean isIrradiated() {
        return activityMBq > 1.0 && !"unirradiated".equals(routeId);
    }
}
