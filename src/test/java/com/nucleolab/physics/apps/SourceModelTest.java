package com.nucleolab.physics.apps;

import com.mojang.serialization.JsonOps;
import com.nucleolab.isotope.SourceLot;
import com.nucleolab.physics.apps.SourceModel.Family;
import com.nucleolab.physics.apps.SourceModel.Isotope;
import com.nucleolab.physics.apps.SourceModel.Medium;
import com.nucleolab.physics.nuclide.DecayEngine;
import io.netty.buffer.Unpooled;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static com.nucleolab.physics.apps.SourceModel.*;
import static org.junit.jupiter.api.Assertions.*;

class SourceModelTest {
    @Test void eachLessonLotKeepsItsOwnDecayClock() {
        for (Isotope i : Isotope.values()) {
            long half = (long) (i.gameSeconds() * 20);
            assertEquals(.65, i.remaining(.65, 87, 1));
            assertEquals(.325, i.remaining(.65, 87, half + 87), 1e-14, i.id);
            assertEquals(.1625, i.remaining(.65, 87, 2 * half + 87), 1e-14);
            assertEquals(i.remaining(.65, 87, half + 101),
                    i.remaining(i.remaining(.65, 87, 101), 101, half + 101), 1e-14);
            if (i != Isotope.NICKEL) {
                double parent = DecayEngine.step(Map.of(i.id, 1.), 30.).get(i.id);
                assertEquals(parent, i.remaining(1, 0, 600), 1e-8, i.id);
            }
        }
        assertEquals(0, Isotope.COBALT.remaining(1, 0, Long.MAX_VALUE));
    }

    @Test void bothHistoricalRtgRatingsArePreserved() {
        for (var i : new Isotope[]{Isotope.PLUTONIUM, Isotope.STRONTIUM})
            for (double f : new double[]{0, .012, .564, 1}) {
                var legacy = RtgModel.output(i.id, f);
                assertEquals(legacy.fePerTick(), i.fe(f), 1e-12);
                assertEquals(legacy.external(), i.external(f));
            }
        assertTrue(Isotope.AMERICIUM.fe(1) < Isotope.STRONTIUM.fe(1));
        for (var i : Isotope.values()) {
            assertEquals(i.fe(.5), .5 * i.fe(1));
            assertEquals(0, i.fe(0));
            assertEquals(i.family == Family.TRANSMISSION, i.fe(1) == 0);
            assertEquals(i.family == Family.DIRECT, fieldSupply(i, 1));
            assertFalse(fieldSupply(i, .01));
        }
    }

    @Test void fractionalPowerDoesNotMintEnergyOrReplayOfflineTicks() {
        for (var i : Isotope.values()) {
            int whole = 0;
            double carry = 0, total = 0;
            for (int t = 0; t < 2000; t++) {
                double amount = i.fe(i.remaining(.9, 100, 100L + t + (t > 100 ? 5000 : 0)));
                total += amount;
                var payment = deliver(carry, amount, 10000);
                whole += payment.whole();
                carry = payment.carry();
                assertTrue(carry >= 0 && carry < 1);
            }
            assertEquals(total, whole + carry, 1e-8);
        }
        assertEquals(new Delivery(0, 0), deliver(.999, .125, 0));
        assertEquals(new Delivery(1, 0), deliver(.5, 8, 1));
        assertEquals(new Delivery(0, .125), deliver(0, .125, 4800));
    }

    @Test void emptyBeamRemainsClearAcrossHalfLives() {
        for (var i : new Isotope[]{Isotope.COBALT, Isotope.CAESIUM}) {
            for (double f : new double[]{1, .577, .25, .075, MINIMUM}) {
                var r = measure(i, 1, f, Medium.AIR, Medium.AIR);
                assertEquals(r.reference(), r.counts());
                assertEquals(1000, r.transmissionPermille());
                assertEquals(1, r.signal());
                assertEquals(16000 * f, r.reference(), .5);
            }
        }
    }

    @Test void gaugeRespondsToMaterialAndPathLengthNotSampleOrder() {
        for (var i : new Isotope[]{Isotope.COBALT, Isotope.CAESIUM}) {
            int last = 1001;
            for (var a : Medium.values()) {
                var one = measure(i, 1, .8, a, Medium.AIR);
                assertTrue(one.transmissionPermille() < last);
                assertEquals(one, measure(i, 1, .8, Medium.AIR, a));
                last = one.transmissionPermille();
                for (var b : Medium.values()) {
                    var both = measure(i, 1, .8, a, b);
                    assertTrue(both.signal() >= one.signal() && both.signal() <= 15);
                    assertTrue(both.counts() <= one.counts());
                    assertEquals(both, measure(i, 1, .8, b, a));
                }
                assertEquals(one.transmissionPermille(),
                        measure(i, 1, .1, a, Medium.AIR).transmissionPermille(), 1);
            }
        }
        assertTrue(measure(Isotope.COBALT, 1, 1, Medium.METAL, Medium.ROCK).counts()
                > measure(Isotope.CAESIUM, 1, 1, Medium.METAL, Medium.ROCK).counts());
    }

    @Test void invalidReadingsAreNotValidZeroSignals() {
        for (double x : new double[]{-1, 1.1, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> Isotope.TRITIUM.fe(x));
            assertThrows(IllegalArgumentException.class, () -> deliver(x, 1, 100));
        }
        assertThrows(IllegalArgumentException.class, () -> deliver(0, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> measure(Isotope.NICKEL, 1, 1, Medium.AIR, Medium.AIR));
        assertThrows(IllegalArgumentException.class, () -> measure(Isotope.COBALT, .7, .8, Medium.AIR, Medium.AIR));
        assertThrows(IllegalArgumentException.class, () -> measure(Isotope.CAESIUM, 1, .001, Medium.AIR, Medium.AIR));
    }

    @Test void serialAndEpochSurviveSaveAndNetworkCodecs() {
        for (Isotope isotope : Isotope.values()) {
            var original = new SourceLot(new UUID(1, isotope.ordinal()), isotope, 1L << 42, .28);
            var json = SourceLot.CODEC.encodeStart(JsonOps.INSTANCE, original).getOrThrow();
            assertEquals(original, SourceLot.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow());
            var buffer = Unpooled.buffer();
            try {
                SourceLot.STREAM.encode(buffer, original);
                assertEquals(original, SourceLot.STREAM.decode(buffer));
                assertFalse(buffer.isReadable());
            } finally { buffer.release(); }
            var bad = json.deepCopy().getAsJsonObject();
            bad.addProperty("initial", 0);
            assertTrue(SourceLot.CODEC.parse(JsonOps.INSTANCE, bad).isError());
            bad = json.deepCopy().getAsJsonObject();
            bad.addProperty("isotope", "unknown");
            assertTrue(SourceLot.CODEC.parse(JsonOps.INSTANCE, bad).isError());
        }
    }
}
