package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ComSettings;

public final class ComSettingsRenderer {
    public static void drawToggleRow(float x, float y, String label, boolean on, boolean hover) {
        int pillBg = on
            ? (hover ? 0xFF4AD07F : ComConstants.COLOR_ENABLED)
            : (hover ? 0xFFDE4E68 : ComConstants.COLOR_DISABLED);
        ComGL.drawRoundedRect(x, y, 38.0f, 12.0f, 2.5f, 0xFF2B3038);
        float knobX = on ? x : x + 15.0f;
        ComGL.drawRoundedRect(knobX, y, 23.0f, 12.0f, 2.5f, pillBg);
        ComFont.semibold().drawCenteredString(on ? "ON" : "OFF", knobX + 11.5f, y + 2.5f, 6.8f, 0xFFFFFFFF);
        ComFont.regular().drawString(label, x + 44.0f, y + 2.2f, 7.5f, 0xFFE5EAF2);
    }

    private ComSettingsRenderer() {
    }

    public static void render(float x, float y, float w, float h, int scaledW, int scaledH, int displayW, int displayH, int mx, int my) {
        ComSettings s = ComRuntime.getProfiles().getActiveProfile().settings;
        ComFont.semibold().drawString("SETTINGS", x + 2.0f, y + 2.0f, 9.0f, 0xFFFFFFFF);
        ComFont.regular().drawString("Full GENERAL / PERFORMANCE / CONTROLS tabs arrive in Phase 4.7.", x + 2.0f, y + 20.0f, 7.5f, 0xFFB0B8C8);
        drawToggleRow(x + 2.0f, y + 40.0f, "UI Transparency", s.uiTransparency, mx >= x + 2.0f && mx <= x + 40.0f && my >= y + 40.0f && my <= y + 52.0f);
    }

    public static boolean mouseClicked(float x, float y, float w, float h, int mx, int my) {
        if (mx >= x + 2.0f && mx <= x + 40.0f && my >= y + 40.0f && my <= y + 52.0f) {
            ComSettings s = ComRuntime.getProfiles().getActiveProfile().settings;
            s.uiTransparency = !s.uiTransparency;
            return true;
        }
        return true;
    }

    public static void mouseReleased() {
    }
}