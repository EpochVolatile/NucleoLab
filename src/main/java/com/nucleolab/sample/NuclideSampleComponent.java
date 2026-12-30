package com.nucleolab.sample;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.nuclide.DecayEngine;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import io.netty.buffer.ByteBuf;
import java.util.Collections;
import java.util.TreeMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The sentinel -1 belongs to a recipe or creative prototype, before its first game timestamp. */
public record NuclideSampleComponent(String primaryNuclideId, Map<String, Double> composition,
                                      long lastUpdatedGameTime, boolean identified) {
    private static final Codec<String> ID = Codec.STRING.validate(id -> NuclideRegistry.all().containsKey(id)
            ? DataResult.success(id) : DataResult.error(() -> "Unknown nuclide " + id));
    private static final Codec<Map<String, Double>> MIXTURE =
            Codec.unboundedMap(ID, Codec.doubleRange(0, 1e12)).validate(mix -> {
                double total = new TreeMap<>(mix).values().stream().mapToDouble(Double::doubleValue).sum();
                return total > 0 && total <= 1e12 ? DataResult.success(mix)
                        : DataResult.error(() -> "Empty or invalid sample");
            });

    public static final Codec<NuclideSampleComponent> CODEC = RecordCodecBuilder.create(b -> b.group(
            ID.fieldOf("primary").forGetter(NuclideSampleComponent::primaryNuclideId),
            MIXTURE.fieldOf("composition").forGetter(NuclideSampleComponent::composition),
            Codec.LONG.validate(t -> t >= -1 ? DataResult.success(t) : DataResult.error(() -> "Negative time"))
                    .fieldOf("updated").forGetter(NuclideSampleComponent::lastUpdatedGameTime),
            Codec.BOOL.fieldOf("identified").forGetter(NuclideSampleComponent::identified)
    ).apply(b, NuclideSampleComponent::new));
    public static final StreamCodec<ByteBuf, NuclideSampleComponent> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public NuclideSampleComponent {
        // Map.copyOf has a per-JVM iteration order. Mixing a nearly intact
        // RTG core with trace daughters in that order changed the fractional
        // FE after a restart. Sort once, preserving every recorded population.
        composition = Map.copyOf(composition);
        if (composition.size() > 1) composition = Collections.unmodifiableMap(new TreeMap<>(composition));
    }

    public static NuclideSampleComponent fresh(String id) {
        NuclideRegistry.require(id);
        return new NuclideSampleComponent(id, Map.of(id, 10000.0), -1, false);
    }

    public NuclideSampleComponent atTime(long now) {return atTime(now,false);}
    public NuclideSampleComponent atTime(long now,boolean stored) {
        if (now <= lastUpdatedGameTime) return this;
        var updated = lastUpdatedGameTime < 0 ? composition
                : DecayEngine.step(composition, com.nucleolab.physics.progression.Honours.decaySeconds(now-lastUpdatedGameTime,primaryNuclideId,stored));
        return new NuclideSampleComponent(primaryNuclideId, updated, now, identified);
    }

    public NuclideSampleComponent identify() {
        return identified ? this : new NuclideSampleComponent(primaryNuclideId, composition, lastUpdatedGameTime, true);
    }

    public Optional<String> leadingDaughter() {
        return composition.entrySet().stream()
                .filter(entry -> !entry.getKey().equals(primaryNuclideId) && entry.getValue() > 0)
                .max(Map.Entry.<String, Double>comparingByValue().thenComparing(Map.Entry.comparingByKey()))
                .map(Map.Entry::getKey);
    }

    public double remainingFraction() {
        double total = composition.values().stream().mapToDouble(Double::doubleValue).sum();
        return composition.getOrDefault(primaryNuclideId, 0.0) / total;
    }
}
