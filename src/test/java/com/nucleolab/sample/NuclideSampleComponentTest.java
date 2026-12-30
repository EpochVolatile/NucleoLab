package com.nucleolab.sample;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NuclideSampleComponentTest {
    @Test
    void longLazyStepMatchesRepeatedObservationsForAllCoreSamples() {
        for (var spec : NuclideRegistry.core()) {
            var initial = NuclideSampleComponent.fresh(spec.id()).atTime(300);
            var lazy = initial.atTime(7300);
            var repeated = initial;
            for (int i = 1; i <= 70; i++) repeated = repeated.atTime(300 + i * 100L);
            for (var id : NuclideRegistry.all().keySet()) {
                assertEquals(lazy.composition().getOrDefault(id, 0.0), repeated.composition().getOrDefault(id, 0.0),
                        1e-7, () -> spec.id() + " → " + id);
            }
            assertEquals(1, initial.remainingFraction());
        }
    }

    @Test
    void rtgFractionSurvivesTraceDaughtersAndDifferentInventoryOrders() {
        var sample = NuclideSampleComponent.fresh("pu238").atTime(0).atTime(88);
        var populations = new java.util.TreeMap<>(sample.composition());
        assertTrue(populations.size() > 8);
        double total = populations.values().stream().mapToDouble(Double::doubleValue).sum();
        double expected = populations.get("pu238") / total;
        var entries = new java.util.ArrayList<>(populations.entrySet());
        for (int i = 0; i < entries.size(); i++) {
            java.util.Collections.rotate(entries, 1);
            var history = new java.util.LinkedHashMap<String, Double>();
            for (var member : entries) history.put(member.getKey(), member.getValue());
            var cartridge = new NuclideSampleComponent("pu238", history, 88, true);
            history.clear();
            assertEquals(populations, cartridge.composition());
            assertEquals(expected, cartridge.remainingFraction());
            assertEquals(sample.atTime(288).remainingFraction(), cartridge.atTime(288).remainingFraction());
        }
    }

    @Test
    void recipePrototypeStartsWhenInstantiatedAndTimeCannotRunBackwards() {
        var first = NuclideSampleComponent.fresh("mo99").atTime(9000000);
        assertEquals(1, first.remainingFraction());
        var second = first.identify().atTime(9002400);
        assertEquals(0.5, second.remainingFraction(), 1e-13);
        assertSame(second, second.atTime(9002400));
        assertSame(second, second.atTime(600));
        assertTrue(second.identified());
        assertThrows(UnsupportedOperationException.class, () -> second.composition().clear());
    }

    @Test
    void codecAndWireFormatPreserveARealMixture() {
        var sample = NuclideSampleComponent.fresh("u238").atTime(123).atTime(123456).identify();
        assertTrue(sample.composition().size() > 5);
        var codec = NuclideSampleComponent.CODEC;
        var json = codec.encodeStart(JsonOps.INSTANCE, sample).getOrThrow();
        assertEquals(sample, codec.parse(JsonOps.INSTANCE, json).getOrThrow());
        var buf = Unpooled.buffer();
        try {
            NuclideSampleComponent.STREAM_CODEC.encode(buf, sample);
            assertEquals(sample, NuclideSampleComponent.STREAM_CODEC.decode(buf));
            assertEquals(0, buf.readableBytes());
        } finally {
            buf.release();
        }
    }

    @Test
    void invalidInventoryCannotBeDecoded() {
        for (String mix : new String[]{"{}", "{'u238':-2}", "{'bad':1}", "{'u238':0}"}) {
            var json = JsonParser.parseString("{'primary':'u238','composition':" + mix + ",'updated':2,'identified':false}");
            assertTrue(NuclideSampleComponent.CODEC.parse(JsonOps.INSTANCE, json).isError(), mix);
        }
    }
}
