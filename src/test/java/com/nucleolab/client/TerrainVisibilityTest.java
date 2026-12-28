package com.nucleolab.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerrainVisibilityTest {
    private final TerrainVisibility.Refresh refresh = new TerrainVisibility.Refresh();

    @Test void idleThenTeleportRecomputesOnceAfterLastArrival() {
        for (int i = 0; i < 100; i++) assertFalse(refresh.due());
        for (int i = 0; i < 1600; i++) refresh.loaded();
        for (int i = 0; i < 5; i++) assertFalse(refresh.due());
        refresh.loaded();
        for (int i = 0; i < 5; i++) assertFalse(refresh.due());
        assertTrue(refresh.due());
        for (int i = 0; i < 100; i++) assertFalse(refresh.due());
    }

    @Test void continuousStreamingCannotPostponeRefreshIndefinitely() {
        int count = 0;
        for (int i = 0; i < 100; i++) {
            refresh.loaded();
            if (refresh.due()) count++;
        }
        assertEquals(2, count);
        refresh.clear();
        for (int i = 0; i < 50; i++) assertFalse(refresh.due());
    }
}
