package xyz.pyrehaven.realsize;

import java.util.function.BooleanSupplier;

/**
 * The game test server runs ticks back to back, but chunk generation and entity-section loading
 * happen on worker threads in wall-clock time. A wait measured only in ticks can therefore run out
 * in a few real seconds on a busy machine (such as a shared CI runner) before the world catches up.
 */
final class WallClock {
    private WallClock() {}

    /**
     * Returns whether {@code ready} holds. While it does not, the server thread sleeps for one
     * normal tick (50 ms) first, so a tick budget covers at least that many real 50 ms ticks of
     * worker time instead of finishing in a burst.
     */
    static boolean ready(BooleanSupplier ready) {
        if (ready.getAsBoolean()) return true;
        java.util.concurrent.locks.LockSupport.parkNanos(50_000_000L);
        return ready.getAsBoolean();
    }
}
