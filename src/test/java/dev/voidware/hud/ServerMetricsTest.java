package dev.voidware.hud;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ServerMetricsTest {
    @Test void estimatesFromPacketsAndResetsOnWorldChanges() {
        ServerMetrics.reset();
        assertTrue(Double.isNaN(ServerMetrics.tps()));
        ServerMetrics.sample(100, 1_000_000_000);
        assertTrue(Double.isNaN(ServerMetrics.tps()));
        ServerMetrics.sample(120, 3_000_000_000L);
        assertEquals(10, ServerMetrics.tps());
        assertEquals(5000, ServerMetrics.silentMillis(8_000_000_000L));
        ServerMetrics.sample(140, 3_500_000_000L);
        assertEquals(20, ServerMetrics.tps());
        ServerMetrics.reset();
        assertEquals(0, ServerMetrics.silentMillis(9_000_000_000L));
        assertTrue(Double.isNaN(ServerMetrics.tps()));
    }
}
