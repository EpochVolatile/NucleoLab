package com.nucleolab.server;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class TelemetryTest {
    @Test void requestWindowsRemainBoundedAcrossTickWrapAndReconnect() {
        for (int interval : new int[]{4, 6}) {
            var display = new Telemetry.Display();
            int start = Integer.MAX_VALUE-2;
            assertTrue(display.request(start, interval));
            for (int i=0; i<interval; i++)
                assertFalse(display.request(start+i, interval));
            assertTrue(display.request(start+interval, interval));
            assertFalse(display.request(start+interval, interval));
            assertTrue(display.request(0, interval));
            assertFalse(display.request(1, interval));
        }
    }
}
