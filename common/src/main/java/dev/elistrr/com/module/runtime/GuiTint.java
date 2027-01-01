package dev.elistrr.com.module.runtime;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

public final class GuiTint {
    private static final FloatBuffer COLOR = BufferUtils.createFloatBuffer(4);
    private static int white = -1;
    private static boolean active = false;

    private GuiTint() {
    }

    public static void begin() {
        active = OverlayState.isEnabled() && OverlayState.cfg().customGuiColors;
        if (active) {
            enable();
        }
    }

    public static void end() {
        if (active) {
            disable();
        }
        active = false;
    }

    public static void pause() {
        if (active) {
            disable();
        }
    }

    public static void resume() {
        if (active) {
            enable();
        }
    }

    private static void enable() {
        int argb = HudRenderer.parseArgb(OverlayState.cfg().guiColor, 0xFFFFFFFF);
        COLOR.clear();
        COLOR.put(((argb >>> 16) & 0xFF) / 255.0f).put(((argb >>> 8) & 0xFF) / 255.0f).put((argb & 0xFF) / 255.0f).put(1.0f).flip();
        GL13.glActiveTexture(GL13.GL_TEXTURE2);
        if (white <= 0) {
            white = GL11.glGenTextures();
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, white);
            ByteBuffer px = BufferUtils.createByteBuffer(4);
            px.put((byte) -1).put((byte) -1).put((byte) -1).put((byte) -1).flip();
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, 1, 1, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, px);
        }
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, white);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL13.GL_COMBINE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_COMBINE_RGB, GL11.GL_MODULATE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_SOURCE0_RGB, GL13.GL_PREVIOUS);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_SOURCE1_RGB, GL13.GL_CONSTANT);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_OPERAND0_RGB, GL11.GL_SRC_COLOR);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_OPERAND1_RGB, GL11.GL_SRC_COLOR);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_COMBINE_ALPHA, GL11.GL_REPLACE);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_SOURCE0_ALPHA, GL13.GL_PREVIOUS);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL13.GL_OPERAND0_ALPHA, GL11.GL_SRC_ALPHA);
        GL11.glTexEnv(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_COLOR, COLOR);
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
    }

    private static void disable() {
        GL13.glActiveTexture(GL13.GL_TEXTURE2);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
    }
}