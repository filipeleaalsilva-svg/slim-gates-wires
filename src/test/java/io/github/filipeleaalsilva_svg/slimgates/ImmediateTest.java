package io.github.filipeleaalsilva_svg.slimgates;

import org.junit.Test;
import static org.junit.Assert.*;

public class ImmediateTest {
    @Test public void pathologicalLoopYieldsAndRetainsNextRound() {
        WireTicks loop = new WireTicks();
        int[] calls = {0};
        WireTicks rest = WireTicks.drain(loop, batch -> {
            calls[0]++;
            return batch;
        });
        assertSame(loop,rest);
        assertEquals(10_000,calls[0]);
        assertNull(WireTicks.drain(rest, batch -> null));
        assertNull(WireTicks.drain(null, batch -> { throw new AssertionError(); }));
    }
}
