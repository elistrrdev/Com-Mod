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
        if (bindGlint == null) {
            return;
        }
        ModuleConfigs.ShinyPotsConfig c = cfg();
        int rgb = c.showPotionColor ? (potionColorRgb & 0x00FFFFFF) : 0x8040CC;
        float r = ((rgb >>> 16) & 0xFF) / 255.0f;
        float g = ((rgb >>> 8) & 0xFF) / 255.0f;
        float b = (rgb & 0xFF) / 255.0f;
        if (c.showPotionColor && r < 0.15f && g < 0.15f && b < 0.15f) {
            r = 0.5f;
            g = 0.25f;
            b = 0.8f;
        }

        long t = System.currentTimeMillis();
        float uOff1 = ((t % 3000L) / 3000.0f);
        float uOff2 = -((t % 4873L) / 4873.0f);

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_TEXTURE_BIT);
        try {
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            bindGlint.run();
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            GL11.glColor4f(r, g, b, 0.72f);

            GL11.glBegin(GL11.GL_QUADS);
            GL11.glTexCoord2f(uOff1, 0.0f); GL11.glVertex2f(x, y);
            GL11.glTexCoord2f(uOff1, 0.5f); GL11.glVertex2f(x, y + h);
            GL11.glTexCoord2f(uOff1 + 0.5f, 0.5f); GL11.glVertex2f(x + w, y + h);
            GL11.glTexCoord2f(uOff1 + 0.5f, 0.0f); GL11.glVertex2f(x + w, y);
            GL11.glEnd();

            GL11.glColor4f(r, g, b, 0.52f);
            GL11.glBegin(GL11.GL_QUADS);
            GL11.glTexCoord2f(uOff2, 0.25f); GL11.glVertex2f(x, y);
            GL11.glTexCoord2f(uOff2, 0.75f); GL11.glVertex2f(x, y + h);
            GL11.glTexCoord2f(uOff2 + 0.5f, 0.75f); GL11.glVertex2f(x + w, y + h);
            GL11.glTexCoord2f(uOff2 + 0.5f, 0.25f); GL11.glVertex2f(x + w, y);
            GL11.glEnd();
        } finally {
            GL11.glPopAttrib();
        }
    }
}