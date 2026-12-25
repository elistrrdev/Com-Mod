package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.animation.RingAnimator;

public final class ComPauseMenuRenderer {
    public static final int BTN_SERVER_LIST = 12;
    public static final int BTN_MODS = 13;

    private ComPauseMenuRenderer() {
    }

    public static void renderLogo(int scaledW, int scaledH) {
        int baseY = scaledH / 4 - 16;
        float cx = scaledW * 0.5f;
        float cy = Math.max(24.0f, baseY - 12.0f);
        float gapDeg = RingAnimator.getGapAngleDegrees(System.currentTimeMillis());

        ComGL.beginOverlay(scaledW, scaledH);
        ComGL.drawOscillatingRing(cx, cy, 19.0f, 1.9f, gapDeg, ComConstants.COLOR_ACCENT);
        ComGL.drawLogo(cx, cy, 24.5f, ComConstants.COLOR_ACCENT);
        ComGL.endOverlay();
    }
}