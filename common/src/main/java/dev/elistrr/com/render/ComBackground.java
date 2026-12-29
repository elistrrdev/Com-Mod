package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.ComDebug;

public final class ComBackground {
    public interface Panorama {
        void draw(Object mainMenu, int scaledW, int scaledH) throws Exception;
    }

    private static final float[] STOPS = {0.0f, 0.24f, 0.70f, 1.0f};
    private static final int[] SHADE = {0x700E1218, 0x380E1218, 0x380E1218, 0x800E1014};
    private static Panorama panorama = null;
    private static boolean failed = false;

    private ComBackground() {
    }

    public static void setPanorama(Panorama source) {
        panorama = source;
    }

    static void draw(Object mainMenu, int scaledW, int scaledH, int displayW, int displayH) {
        boolean drawn = drawPanorama(mainMenu, scaledW, scaledH);
        ComGL.beginOverlayF(scaledW, scaledH, displayW, displayH);
        try {
            if (drawn) {
                ComGL.blurCurrentFramebufferF(displayW, displayH, scaledW, scaledH);
            } else {
                ComGL.drawRect(0.0f, 0.0f, scaledW, scaledH, ComConstants.COLOR_BG_BASE);
            }
            for (int i = 0; i + 1 < STOPS.length; i++) {
                ComGL.drawVerticalGradient(0.0f, STOPS[i] * scaledH, scaledW, (STOPS[i + 1] - STOPS[i]) * scaledH, SHADE[i], SHADE[i + 1]);
            }
        } finally {
            ComGL.endOverlay();
        }
    }

    private static boolean drawPanorama(Object mainMenu, int scaledW, int scaledH) {
        if (panorama == null || failed) {
            return false;
        }
        try {
            panorama.draw(mainMenu, scaledW, scaledH);
            return true;
        } catch (Throwable ex) {
            failed = true;
            ComDebug.log("panorama failed: " + ex);
            return false;
        }
    }
}