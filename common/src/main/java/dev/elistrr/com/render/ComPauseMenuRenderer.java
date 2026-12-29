package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.animation.RingAnimator;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.nio.ByteBuffer;

public final class ComPauseMenuRenderer {
    public static final int BTN_SERVER_LIST = 12;
    public static final int BTN_MODS = 13;
    private static final float SLIDE = 28.0f;
    private static final double OPEN_MS = 130.0;

    private static boolean fresh = true;
    private static float away = 0.0f;
    private static int gameTexture = 0;
    private static int gameW = 0;
    private static int gameH = 0;

    private ComPauseMenuRenderer() {
    }

    public static void playing() {
        fresh = true;
    }

    public static void begin(int displayW, int displayH) {
        away = Motion.enter("pause menu", 0, fresh, OPEN_MS);
        fresh = false;
        if (away > 0.0f) {
            captureGame(displayW, displayH);
        }
    }

    public static float slide() {
        return away * SLIDE;
    }

    public static void end(int scaledW, int scaledH) {
        if (away <= 0.0f) {
            return;
        }
        ComGL.beginOverlay(scaledW, scaledH);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, gameTexture);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f - Motion.shown(away));
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex2f(0.0f, 0.0f);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(0.0f, scaledH);
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex2f(scaledW, scaledH);
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex2f(scaledW, 0.0f);
        GL11.glEnd();
        ComGL.endOverlay();
    }

    public static void renderLogo(int scaledW, int scaledH) {
        int baseY = scaledH / 4 - 16;
        float cx = scaledW * 0.5f;
        float cy = Math.max(24.0f, baseY - 12.0f) + slide();
        float gapDeg = RingAnimator.getGapAngleDegrees(System.currentTimeMillis());

        ComGL.beginOverlay(scaledW, scaledH);
        ComGL.drawOscillatingRing(cx, cy, 19.0f, 1.9f, gapDeg, ComConstants.COLOR_ACCENT);
        ComGL.drawLogo(cx, cy, 24.5f, 0xFFFFFFFF);
        ComGL.endOverlay();
    }

    private static void captureGame(int displayW, int displayH) {
        GL11.glPushAttrib(GL11.GL_TEXTURE_BIT);
        if (gameTexture <= 0) {
            gameTexture = GL11.glGenTextures();
        }
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, gameTexture);
        if (gameW != displayW || gameH != displayH) {
            gameW = displayW;
            gameH = displayH;
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGB, displayW, displayH, 0, GL11.GL_RGB, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
        }
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, displayW, displayH);
        GL11.glPopAttrib();
    }
}