package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.opengl.GL11;

public final class DamageTintState {
    private DamageTintState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("damage_tint");
    }

    public static ModuleConfigs.DamageTintConfig cfg() {
        return ComRuntime.getModuleConfigs().damageTint;
    }

    public static void renderVignette(float sw, float sh, boolean hideGui) {
        if (hideGui || !isEnabled()) {
            return;
        }
        float maxHp = ModuleSnapshots.playerMaxHealth;
        if (maxHp <= 0.0f) {
            return;
        }
        ModuleConfigs.DamageTintConfig c = cfg();
        float pct = (ModuleSnapshots.playerHealth / maxHp) * 100.0f;
        float thresh = Math.max(1.0f, Math.min(100.0f, (float) c.showBelowHealthPct));
        if (pct >= thresh) {
            return;
        }
        float frac = Math.max(0.0f, Math.min(1.0f, (thresh - pct) / thresh));
        int baseArgb = HudRenderer.parseArgb(c.tintColor, 0xFFFF0000);
        float baseAlpha = ((baseArgb >>> 24) & 0xFF) / 255.0f;
        float alpha = Math.max(0.0f, Math.min(0.85f, frac * c.intensity * baseAlpha * 0.65f));
        if (alpha <= 0.005f) {
            return;
        }
        float r = ((baseArgb >>> 16) & 0xFF) / 255.0f;
        float g = ((baseArgb >>> 8) & 0xFF) / 255.0f;
        float b = (baseArgb & 0xFF) / 255.0f;

        float edgeW = sw * (0.18f + 0.16f * frac);
        float edgeH = sh * (0.18f + 0.16f * frac);

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
        try {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glShadeModel(GL11.GL_SMOOTH);

            GL11.glBegin(GL11.GL_QUADS);
            GL11.glColor4f(r, g, b, alpha);
            GL11.glVertex2f(0.0f, 0.0f);
            GL11.glVertex2f(sw, 0.0f);
            GL11.glColor4f(r, g, b, 0.0f);
            GL11.glVertex2f(sw, edgeH);
            GL11.glVertex2f(0.0f, edgeH);

            GL11.glColor4f(r, g, b, 0.0f);
            GL11.glVertex2f(0.0f, sh - edgeH);
            GL11.glVertex2f(sw, sh - edgeH);
            GL11.glColor4f(r, g, b, alpha);
            GL11.glVertex2f(sw, sh);
            GL11.glVertex2f(0.0f, sh);

            GL11.glColor4f(r, g, b, alpha);
            GL11.glVertex2f(0.0f, 0.0f);
            GL11.glColor4f(r, g, b, 0.0f);
            GL11.glVertex2f(edgeW, 0.0f);
            GL11.glVertex2f(edgeW, sh);
            GL11.glColor4f(r, g, b, alpha);
            GL11.glVertex2f(0.0f, sh);

            GL11.glColor4f(r, g, b, 0.0f);
            GL11.glVertex2f(sw - edgeW, 0.0f);
            GL11.glColor4f(r, g, b, alpha);
            GL11.glVertex2f(sw, 0.0f);
            GL11.glVertex2f(sw, sh);
            GL11.glColor4f(r, g, b, 0.0f);
            GL11.glVertex2f(sw - edgeW, sh);
            GL11.glEnd();
            GL11.glShadeModel(GL11.GL_FLAT);
        } finally {
            GL11.glPopAttrib();
        }
    }
}