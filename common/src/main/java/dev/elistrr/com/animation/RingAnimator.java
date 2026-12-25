package dev.elistrr.com.animation;

public final class RingAnimator {
    private static final float HALF_SWEEP_DEGREES = 180.0f;
    private static final double CYCLE_MS = 2600.0;

    private RingAnimator() {
    }

    public static float getGapAngleDegrees(long nowMs) {
        double phase = (nowMs % (CYCLE_MS * 2.0)) / CYCLE_MS;
        double progress = phase <= 1.0 ? phase : 2.0 - phase;
        double eased = 0.5 - 0.5 * Math.cos(progress * Math.PI);
        return (float) (eased * HALF_SWEEP_DEGREES);
    }
}