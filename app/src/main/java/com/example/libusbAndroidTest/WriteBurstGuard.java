package com.example.libusbAndroidTest;

/**
 * Caps automatic volume writes, without depending on Android. Every write
 * resets the DAC; if the system ever reported that reset as a fresh connect
 * after the reset window, each write would trigger the next one and keep the
 * phone busy. After {@code maxWrites} automatic writes within {@code burstMs},
 * automatic writes pause for {@code pauseMs} after the newest one.
 */
final class WriteBurstGuard {
    private WriteBurstGuard() {
    }

    /**
     * @param recent elapsed-realtime times of earlier automatic writes in this
     *               boot, oldest first
     */
    static boolean allows(long[] recent, long now, int maxWrites, long burstMs, long pauseMs) {
        if (recent.length < maxWrites) {
            return true;
        }
        long newest = recent[recent.length - 1];
        long oldestOfBurst = recent[recent.length - maxWrites];
        if (now < newest || newest - oldestOfBurst >= burstMs) {
            return true;
        }
        return now - newest >= pauseMs;
    }
}
