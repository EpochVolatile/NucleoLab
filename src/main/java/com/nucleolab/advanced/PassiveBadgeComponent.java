package com.nucleolab.advanced;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator.BadgeState;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator.DosimeterKind;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Persistent DataComponent storing accumulated dose, annealing residual & thermal health on TLD/OSL badges. */
public record PassiveBadgeComponent(
        int kindOrdinal,
        double accumulatedMicroSv,
        double residualBackgroundMicroSv,
        boolean thermalCenterDamaged,
        int reuseCycles
) {
    public static final Codec<PassiveBadgeComponent> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.INT.fieldOf("kind").forGetter(PassiveBadgeComponent::kindOrdinal),
            Codec.DOUBLE.fieldOf("acc").forGetter(PassiveBadgeComponent::accumulatedMicroSv),
            Codec.DOUBLE.fieldOf("res").forGetter(PassiveBadgeComponent::residualBackgroundMicroSv),
            Codec.BOOL.fieldOf("dmg").forGetter(PassiveBadgeComponent::thermalCenterDamaged),
            Codec.INT.fieldOf("cyc").forGetter(PassiveBadgeComponent::reuseCycles)
    ).apply(inst, PassiveBadgeComponent::new));

    public static final StreamCodec<ByteBuf, PassiveBadgeComponent> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PassiveBadgeComponent::kindOrdinal,
            ByteBufCodecs.DOUBLE, PassiveBadgeComponent::accumulatedMicroSv,
            ByteBufCodecs.DOUBLE, PassiveBadgeComponent::residualBackgroundMicroSv,
            ByteBufCodecs.BOOL, PassiveBadgeComponent::thermalCenterDamaged,
            ByteBufCodecs.VAR_INT, PassiveBadgeComponent::reuseCycles,
            PassiveBadgeComponent::new);

    public static PassiveBadgeComponent fromState(BadgeState s) {
        return new PassiveBadgeComponent(s.kind().ordinal(), s.accumulatedMicroSv(),
                s.residualBackgroundMicroSv(), s.thermalCenterDamaged(), s.reuseCycles());
    }

    public BadgeState toState() {
        var kinds = DosimeterKind.values();
        return new BadgeState(kinds[Math.floorMod(kindOrdinal, kinds.length)],
                accumulatedMicroSv, residualBackgroundMicroSv, thermalCenterDamaged, reuseCycles);
    }
}
