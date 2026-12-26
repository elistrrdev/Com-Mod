package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class HitColorState {
    private HitColorState() {
    }

    public static boolean enabled() {
        return ComRuntime.isModuleEnabled("hit_color");
    }

    public static boolean shouldColorArmor() {
        return enabled() && ComRuntime.getModuleConfigs().hitColor.shouldColorArmor;
    }

    public static boolean shouldColorHeldItem() {
        return enabled() && ComRuntime.getModuleConfigs().hitColor.shouldColorHeldItem;
    }

    public static int getHitColorArgb() {
        ModuleConfigs.HitColorConfig cfg = ComRuntime.getModuleConfigs().hitColor;
        return HudRenderer.parseArgb(cfg.hitColor, 0x66FF0000);
    }

    public static int getArmorColorArgb() {
        ModuleConfigs.HitColorConfig cfg = ComRuntime.getModuleConfigs().hitColor;
        return HudRenderer.parseArgb(cfg.armorColor, 0x66990000);
    }

    public static int getHeldItemColorArgb() {
        ModuleConfigs.HitColorConfig cfg = ComRuntime.getModuleConfigs().hitColor;
        return HudRenderer.parseArgb(cfg.heldItemColor, 0x66990000);
    }

    public static float r(int argb) {
        return ((argb >>> 16) & 0xFF) / 255.0f;
    }

    public static float g(int argb) {
        return ((argb >>> 8) & 0xFF) / 255.0f;
    }

    public static float b(int argb) {
        return (argb & 0xFF) / 255.0f;
    }

    public static float a(int argb) {
        return ((argb >>> 24) & 0xFF) / 255.0f;
    }
}