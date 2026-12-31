package com.nucleolab.radiation;

import com.mojang.serialization.Codec;
import com.nucleolab.server.SavedValues;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Integrated exposure since the start of this overworld day, independent of the lifetime counter. */
public record DailyDose(long day, double dose) {
    public static final Codec<DailyDose> CODEC = RecordCodecBuilder.create(b -> b.group(
            Codec.LONG.fieldOf("day").forGetter(DailyDose::day),
            SavedValues.NONNEGATIVE.fieldOf("dose").forGetter(DailyDose::dose)
    ).apply(b, DailyDose::new));

    public static DailyDose empty() { return new DailyDose(Long.MIN_VALUE, 0); }
    public double on(long currentDay) { return day == currentDay ? dose : 0; }
    public DailyDose add(long currentDay, double amount) {
        return new DailyDose(currentDay, on(currentDay) + amount);
    }
}
