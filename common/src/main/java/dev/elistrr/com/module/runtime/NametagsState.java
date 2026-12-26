package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class NametagsState {
    private NametagsState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("nametags");
    }

    public static ModuleConfigs.NametagsConfig cfg() {
        return ComRuntime.getModuleConfigs().nametags;
    }

    public static float getBackgroundAlpha() {
        if (!isEnabled()) {
            return 0.25f;
        }
        return Math.max(0.0f, Math.min(1.0f, cfg().backgroundOpacity));
    }

    public static int getOwnTextColorArgb() {
        if (!isEnabled() || !cfg().replaceOwnNametagColor) {
            return 0xFFFFFFFF;
        }
        return HudRenderer.parseArgb(cfg().ownNametagColor, 0xFFFFFFFF) | 0xFF000000;
    }

    public static boolean shouldUseShadow() {
        return isEnabled() && cfg().nametagShadow;
    }

    public static boolean shouldHideInF1() {
        return isEnabled() && cfg().hideNametagsInF1;
    }

    public static boolean shouldShowOwnNametag(boolean hasPassengers) {
        if (!isEnabled()) {
            return false;
        }
        ModuleConfigs.NametagsConfig c = cfg();
        if (!c.showOwnNametag) {
            return false;
        }
        return !c.hideF5WithPassengers || !hasPassengers;
    }
}