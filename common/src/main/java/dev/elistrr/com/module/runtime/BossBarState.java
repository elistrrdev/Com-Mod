package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class BossBarState {
    public static String bossName = "";
    public static float healthScale = 1.0f;
    public static boolean active = false;
    public static int iconsTexture = -1;

    private BossBarState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("boss_bar");
    }

    public static ModuleConfigs.BossBarConfig cfg() {
        return ComRuntime.getModuleConfigs().bossBar;
    }

    public static void update(String name, float scale, boolean hasBoss) {
        bossName = name == null ? "" : name;
        healthScale = Math.max(0.0f, Math.min(1.0f, scale));
        active = hasBoss && !bossName.isEmpty();
    }
}