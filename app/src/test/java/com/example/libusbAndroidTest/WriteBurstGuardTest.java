package com.example.libusbAndroidTest;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class WriteBurstGuardTest {
    private static final int MAX = 4;
    private static final long BURST = 60_000;
    private static final long PAUSE = 600_000;

    @Test
    public void normalReconnectsAreNeverLimited() {
        assertTrue(WriteBurstGuard.allows(new long[0], 1000, MAX, BURST, PAUSE));
        assertTrue(WriteBurstGuard.allows(new long[]{1000, 20_000, 40_000}, 41_000, MAX, BURST, PAUSE));
        // Four connects spread over more than a minute are fine.
        assertTrue(WriteBurstGuard.allows(new long[]{0, 30_000, 50_000, 61_000}, 62_000, MAX, BURST, PAUSE));
    }

    @Test
    public void writeResetLoopIsStopped() {
        // One write every ~7 s, as a reset reported as a new connect would cause.
        long[] loop = {10_000, 17_000, 24_000, 31_000};
        assertFalse(WriteBurstGuard.allows(loop, 38_000, MAX, BURST, PAUSE));
        assertFalse(WriteBurstGuard.allows(loop, 31_000 + PAUSE - 1, MAX, BURST, PAUSE));
    }

    @Test
    public void pauseEndsAfterQuietPeriod() {
        long[] loop = {10_000, 17_000, 24_000, 31_000};
        assertTrue(WriteBurstGuard.allows(loop, 31_000 + PAUSE, MAX, BURST, PAUSE));
    }

    @Test
    public void timesFromAnEarlierBootDoNotBlock() {
        // Elapsed time restarts at boot; stale entries lie in the "future".
        long[] stale = {900_000, 901_000, 902_000, 903_000};
        assertTrue(WriteBurstGuard.allows(stale, 5_000, MAX, BURST, PAUSE));
    }
}
