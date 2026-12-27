package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.opengl.GL11;

public final class ShinyPotsState {
    private ShinyPotsState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("shiny_pots");
    }

    public static ModuleConfigs.ShinyPotsConfig cfg() {
        return ComRuntime.getModuleConfigs().shinyPots;
    }

    public static void drawSlotGlint(float x, float y, float w, float h, int potionColorRgb, Runnable bindGlint) {
        drawSlotGlint(x, y, w, h, potionColorRgb, bindGlint, null);
    }

    public static void drawSlotGlint(float x, float y, float w, float h, int potionColorRgb, Runnable bindGlint, Runnable restoreState) {
        if (bindGlint == null) {
            return;
        }
        ModuleConfigs.ShinyPotsConfig c = cfg();
        int rgb = c.showPotionColor ? (potionColorRgb & 0x00FFFFFF) : 0xB855FF;
        float r = ((rgb >>> 16) & 0xFF) / 255.0f;
        float g = ((rgb >>> 8) & 0xFF) / 255.0f;
        float b = (rgb & 0xFF) / 255.0f;
        if (c.showPotionColor && r < 0.20f && g < 0.20f && b < 0.20f) {
            r = 0.72f;
            g = 0.33f;
            b = 1.0f;
        }

        long t = System.currentTimeMillis();
        float uOff1 = (t % 3000L) / 3000.0f;
        float vOff1 = (t % 3000L) / 3000.0f;
        float uOff2 = -((t % 4873L) / 4873.0f);
        float vOff2 = (t % 4873L) / 4873.0f;

        boolean lightingWas = GL11.glIsEnabled(GL11.GL_LIGHTING);
        boolean depthWas = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean alphaWas = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        boolean cullWas = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean blendWas = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean texWas = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        int prevTex = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int prevBlendSrc = GL11.glGetInteger(GL11.GL_BLEND_SRC);
        int prevBlendDst = GL11.glGetInteger(GL11.GL_BLEND_DST);

        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        try {
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

            if (c.renderGlintBehindPotion || c.renderGlintOverEntireSlot) {
                GL11.glDisable(GL11.GL_TEXTURE_2D);
                float bgAlpha = c.renderGlintBehindPotion ? 0.72f : 0.34f;
                GL11.glColor4f(r * 0.85f, g * 0.55f, b, bgAlpha);
                GL11.glBegin(GL11.GL_QUADS);
                GL11.glVertex2f(x, y);
                GL11.glVertex2f(x, y + h);
                GL11.glVertex2f(x + w, y + h);
                GL11.glVertex2f(x + w, y);
                GL11.glEnd();
            }

            GL11.glEnable(GL11.GL_TEXTURE_2D);
            bindGlint.run();
            int glintTex = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            if (glintTex > 0) {
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, glintTex);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
            }
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

            float a1 = c.renderGlintBehindPotion ? 0.92f : 0.72f;
            GL11.glColor4f(r, g, b, a1);
            GL11.glBegin(GL11.GL_QUADS);
            GL11.glTexCoord2f(uOff1, vOff1); GL11.glVertex2f(x, y);
            GL11.glTexCoord2f(uOff1, vOff1 + 1.0f); GL11.glVertex2f(x, y + h);
            GL11.glTexCoord2f(uOff1 + 1.0f, vOff1 + 1.0f); GL11.glVertex2f(x + w, y + h);
            GL11.glTexCoord2f(uOff1 + 1.0f, vOff1); GL11.glVertex2f(x + w, y);
            GL11.glEnd();

            float a2 = c.renderGlintBehindPotion ? 0.68f : 0.50f;
            GL11.glColor4f(r, g, b, a2);
            GL11.glBegin(GL11.GL_QUADS);
            GL11.glTexCoord2f(uOff2, vOff2); GL11.glVertex2f(x, y);
            GL11.glTexCoord2f(uOff2, vOff2 + 1.0f); GL11.glVertex2f(x, y + h);
            GL11.glTexCoord2f(uOff2 + 1.0f, vOff2 + 1.0f); GL11.glVertex2f(x + w, y + h);
            GL11.glTexCoord2f(uOff2 + 1.0f, vOff2); GL11.glVertex2f(x + w, y);
            GL11.glEnd();
        } finally {
            GL11.glMatrixMode(GL11.GL_TEXTURE);
            GL11.glPopMatrix();
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            if (restoreState != null) {
                restoreState.run();
            } else {
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevTex);
            }
            GL11.glBlendFunc(prevBlendSrc, prevBlendDst);
            if (texWas) GL11.glEnable(GL11.GL_TEXTURE_2D); else GL11.glDisable(GL11.GL_TEXTURE_2D);
            if (blendWas) GL11.glEnable(GL11.GL_BLEND); else GL11.glDisable(GL11.GL_BLEND);
            if (cullWas) GL11.glEnable(GL11.GL_CULL_FACE); else GL11.glDisable(GL11.GL_CULL_FACE);
            if (alphaWas) GL11.glEnable(GL11.GL_ALPHA_TEST); else GL11.glDisable(GL11.GL_ALPHA_TEST);
            if (depthWas) GL11.glEnable(GL11.GL_DEPTH_TEST); else GL11.glDisable(GL11.GL_DEPTH_TEST);
            if (lightingWas) GL11.glEnable(GL11.GL_LIGHTING); else GL11.glDisable(GL11.GL_LIGHTING);
        }
    }
}