package dev.elistrr.com.animation;

public final class RingAnimator {
    private static final float HALF_SWEEP_DEGREES = 180.0f;
    private static final double CYCLE_MS = 2600.0;
    private static final long PAUSE_GAP_MS = 150L;

    private static long lastCallMs = 0L;
    private static double elapsedMs = 0.0;

    private RingAnimator() {
    }

    public static void reset() {
        lastCallMs = 0L;
        elapsedMs = 0.0;
    }

    public static float getGapAngleDegrees(long nowMs) {
        if (lastCallMs == 0L) {
            lastCallMs = nowMs;
            elapsedMs = 0.0;
        } else {
            long delta = nowMs - lastCallMs;
            lastCallMs = nowMs;
            if (delta > PAUSE_GAP_MS || delta < 0L) {
                elapsedMs = 0.0;
            } else {
                elapsedMs += Math.min(delta, 50L);
            }
        }
        double phase = (elapsedMs % (CYCLE_MS * 2.0)) / CYCLE_MS;
        double progress = phase <= 1.0 ? phase : 2.0 - phase;
        double eased = 0.5 - 0.5 * Math.cos(progress * Math.PI);
        return (float) (eased * HALF_SWEEP_DEGREES);
    }
}