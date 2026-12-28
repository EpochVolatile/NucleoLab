package com.nucleolab.radiation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.radiation.DoseBreakdown;

public record PlayerRadiation(DoseBreakdown rate, double cumulative) {
    public static final Codec<PlayerRadiation> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            Codec.DOUBLE.fieldOf("alpha").forGetter(p -> p.rate.alpha()),
            Codec.DOUBLE.fieldOf("beta").forGetter(p -> p.rate.beta()),
            Codec.DOUBLE.fieldOf("gamma").forGetter(p -> p.rate.gamma()),
            Codec.DOUBLE.fieldOf("neutron").forGetter(p -> p.rate.neutron()),
            Codec.DOUBLE.fieldOf("cumulative").forGetter(PlayerRadiation::cumulative)
    ).apply(builder, (a, b, g, n, dose) -> new PlayerRadiation(new DoseBreakdown(a, b, g, n), dose)));

    public static PlayerRadiation initial() {
        return new PlayerRadiation(DoseBreakdown.BACKGROUND, 0);
    }
}
