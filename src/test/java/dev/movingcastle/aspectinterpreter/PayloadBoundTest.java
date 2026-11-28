package dev.movingcastle.aspectinterpreter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Received payload counts are refused above what the client's registry could hold, before any allocation. */
class PayloadBoundTest {
    @Test
    void countsWithinTheRegistryPass() {
        assertTrue(PayloadBounds.within(0, 5200));
        assertTrue(PayloadBounds.within(5200, 5200));
    }

    @Test
    void oversizedOrNegativeCountsAreRefused() {
        assertFalse(PayloadBounds.within(5201, 5200));
        assertFalse(PayloadBounds.within(Integer.MAX_VALUE, 5200));
        assertFalse(PayloadBounds.within(-1, 5200));
    }
}
