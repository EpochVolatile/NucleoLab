package com.nucleolab.fusionlab;

import java.util.Collections;
import java.util.HashMap;
import org.junit.jupiter.api.Test;
import static com.nucleolab.fusionlab.FusionDesign.*;
import static com.nucleolab.fusionlab.FusionDesign.Part.*;
import static org.junit.jupiter.api.Assertions.*;

class FusionDesignTest {
    @Test void compareEveryAboveGroundPairInTheSameConsoleFrame() {
        for (var a : FusionDesign.values()) for (var b : FusionDesign.values()) if (a.ordinal() < b.ordinal()) {
            var x = new HashMap<>(a.draw());
            var y = new HashMap<>(b.draw());
            x.keySet().removeIf(p -> p.y() <= 0);
            y.keySet().removeIf(p -> p.y() <= 0);
            long same = x.entrySet().stream().filter(e -> y.get(e.getKey()) == e.getValue()).count();
            assertTrue(same < .45 * Math.min(x.size(),y.size()), a + " vs " + b);
            if (a==ITER && b==EAST) {
                long common = x.keySet().stream().filter(y::containsKey).count();
                assertTrue(common < .45 * (x.size()+y.size()-common), "occupied volume");
            }
        }
    }

    @Test void windingAndFuelCycleAreNotInterchangeable() {
        var tokamak = ITER.draw().values();
        assertTrue(tokamak.containsAll(java.util.List.of(BEAM,HELIUM,NEUTRON,TBM,BLANKET,W,CS)));
        var east = EAST.draw();
        assertTrue(east.values().containsAll(java.util.List.of(EC,LH,HELIUM,OPTICS,LTS)));
        assertFalse(east.containsValue(BLANKET));
        for (int level : new int[]{2,6})
            assertTrue(east.entrySet().stream().anyMatch(e -> e.getKey().y()==level && e.getValue()==W));
        assertFalse(SPARC.draw().containsValue(BLANKET));
        assertFalse(JTEXT.draw().containsValue(HELIUM));
        assertFalse(W7X.draw().containsValue(CS));
        assertFalse(RFP.draw().containsValue(CS));
        assertEquals(10, Collections.frequency(W7X.draw().values(), W));
        assertEquals(4, Collections.frequency(NIF.draw().values(), LASER));
        assertTrue(CRAFT.draw().values().containsAll(java.util.List.of(EB,HELIUM,MAG,DIV,RIG,REMOTE)));
    }
}
