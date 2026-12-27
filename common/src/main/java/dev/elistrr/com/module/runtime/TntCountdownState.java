package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

import java.util.Locale;

public final class TntCountdownState {
    private TntCountdownState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("tnt_countdown");
    }

    public static ModuleConfigs.TntCountdownConfig cfg() {
        return ComRuntime.getModuleConfigs().tntCountdown;
    }

    public static String formatSeconds(int fuseTicks, float partialTicks) {
        int adj = fuseTicks + cfg().adjustFuseTime;
        float sec = Math.max(0.0f, (adj - partialTicks) / 20.0f);
        return String.format(Locale.US, "%.2f", Float.valueOf(sec));
    }

    public static int getCountdownColor(int fuseTicks) {
        ModuleConfigs.TntCountdownConfig c = cfg();
        if (c.staticColor) {
            return HudRenderer.parseArgb(c.color, 0xFF00FF00);
        }
        float maxFuse = Math.max(20.0f, 80.0f + c.adjustFuseTime);
        float t = Math.max(0.0f, Math.min(1.0f, (fuseTicks + c.adjustFuseTime) / maxFuse));
        int r, g, b = 0x55;
        if (t >= 0.5f) {
            float k = (1.0f - t) * 2.0f;
            r = Math.round(0x55 + (0xFF - 0x55) * k);
            g = 0xFF;
        } else {
            float k = t * 2.0f;
            r = 0xFF;
            g = Math.round(0x55 + (0xFF - 0x55) * k);
        }
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static int getPrefixColor() {
        return HudRenderer.parseArgb(cfg().prefixColor, 0xFFFFFFFF);
    }
}