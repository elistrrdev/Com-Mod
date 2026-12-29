package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

public final class ShinyPotsState {
    private static final int VANILLA_TINT = 0x8040CC;
    private static final float BRIGHTEST = 0.8f;
    private static final float SLOT_UV = 0.25f;

    private ShinyPotsState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("shiny_pots");
    }

    public static ModuleConfigs.ShinyPotsConfig cfg() {
        return ComRuntime.getModuleConfigs().shinyPots;
    }

    public static boolean fillsSlot() {
        return isEnabled() && cfg().renderGlintOverEntireSlot;
    }

    public static int tint(int potionRgb) {
        if (!cfg().showPotionColor) {
            return VANILLA_TINT;
        }
        int r = (potionRgb >>> 16) & 0xFF;
        int g = (potionRgb >>> 8) & 0xFF;
        int b = potionRgb & 0xFF;
        int max = Math.max(r, Math.max(g, b));
        if (max == 0) {
            return VANILLA_TINT;
        }
        float scale = 255.0f * BRIGHTEST / max;
        return (Math.round(r * scale) << 16) | (Math.round(g * scale) << 8) | Math.round(b * scale);
    }

    public static void setTintColor(int rgb) {
        GL11.glColor4f(((rgb >>> 16) & 0xFF) / 255.0f, ((rgb >>> 8) & 0xFF) / 255.0f, (rgb & 0xFF) / 255.0f, 1.0f);
    }

    public static void drawSlot(int x, int y, int glintTexture, int tint) {
        long now = System.currentTimeMillis();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        try {
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1f);
            GL11.glEnable(GL11.GL_BLEND);
            GL14.glBlendFuncSeparate(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_COLOR, GL11.GL_ZERO, GL11.GL_ONE);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, glintTexture);
            setTintColor(tint);
            GL11.glBegin(GL11.GL_QUADS);
            quad(x, y, (now % 3000L) / 3000.0f, -50.0);
            quad(x, y, -(now % 4873L) / 4873.0f, 10.0);
            GL11.glEnd();
        } finally {
            GL11.glPopAttrib();
        }
    }

    private static void quad(int x, int y, float offset, double degrees) {
        float cos = (float) Math.cos(Math.toRadians(degrees)) * SLOT_UV;
        float sin = (float) Math.sin(Math.toRadians(degrees)) * SLOT_UV;
        GL11.glTexCoord2f(offset, 0.0f);
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(offset - sin, cos);
        GL11.glVertex2f(x, y + 16);
        GL11.glTexCoord2f(offset + cos - sin, sin + cos);
        GL11.glVertex2f(x + 16, y + 16);
        GL11.glTexCoord2f(offset + cos, sin);
        GL11.glVertex2f(x + 16, y);
    }
}