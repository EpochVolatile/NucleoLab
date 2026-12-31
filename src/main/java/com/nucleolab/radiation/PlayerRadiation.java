package com.nucleolab.radiation;

import com.mojang.serialization.Codec;
import com.nucleolab.server.SavedValues;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.radiation.DoseBreakdown;

public record PlayerRadiation(DoseBreakdown rate, double cumulative) {
    public static final Codec<PlayerRadiation> CODEC = RecordCodecBuilder.create(builder -> builder.group(
            SavedValues.NONNEGATIVE.fieldOf("alpha").forGetter(p -> p.rate.alpha()),
            SavedValues.NONNEGATIVE.fieldOf("beta").forGetter(p -> p.rate.beta()),
            SavedValues.NONNEGATIVE.fieldOf("gamma").forGetter(p -> p.rate.gamma()),
            SavedValues.NONNEGATIVE.fieldOf("neutron").forGetter(p -> p.rate.neutron()),
            SavedValues.NONNEGATIVE.fieldOf("cumulative").forGetter(PlayerRadiation::cumulative)
    ).apply(builder, (a, b, g, n, dose) -> new PlayerRadiation(
            Double.isFinite(a+b+g+n) ? new DoseBreakdown(a,b,g,n) : DoseBreakdown.BACKGROUND, dose)));

    public static PlayerRadiation initial() {
        return new PlayerRadiation(DoseBreakdown.BACKGROUND, 0);
    }
}
