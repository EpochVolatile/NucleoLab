package com.nucleolab.guide;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.medicine.EmergencyDrillSimulator;

public record DrillProgress(int index, int passed, int result, int lastId, boolean issued) {
    public static final Codec<DrillProgress> CODEC = RecordCodecBuilder.create(b -> b.group(
            Codec.INT.fieldOf("index").forGetter(DrillProgress::index),
            Codec.INT.fieldOf("passed").forGetter(DrillProgress::passed),
            Codec.INT.fieldOf("result").forGetter(DrillProgress::result),
            Codec.INT.fieldOf("last").forGetter(DrillProgress::lastId),
            Codec.BOOL.fieldOf("issued").forGetter(DrillProgress::issued)
    ).apply(b, DrillProgress::new));

    public DrillProgress {
        int size = EmergencyDrillSimulator.SCENARIOS.size();
        index = Math.floorMod(index, size);
        passed &= (1 << size) - 1;
        lastId = Math.clamp(lastId, 1, size);
    }

    public static DrillProgress empty() { return new DrillProgress(0, 0, 0, 1, false); }
}
