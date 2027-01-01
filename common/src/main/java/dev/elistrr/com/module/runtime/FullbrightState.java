package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class FullbrightState {
    private static boolean keyWasDown = false;

    private FullbrightState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("lighting") && !blockedByServer();
    }

    public static boolean blockedByServer() {
        return cfg().autoDisableOnServers && ServerTools.isOnServer();
    }

    public static ModuleConfigs.FullbrightConfig cfg() {
        return ComRuntime.getModuleConfigs().fullbright;
    }

    public static float getEffectiveGamma(float vanillaGamma) {
        if (!isEnabled()) {
            return vanillaGamma;
        }
        return Math.max(vanillaGamma, cfg().boostFactor);
    }

    public static void updateKeys(boolean inWorldNoGui) {
        String keyName = cfg().toggleKey;
        boolean down = inWorldNoGui && KeyHandling.isBindDown(keyName);
        if (down && !keyWasDown) {
            ComRuntime.setModuleEnabled("lighting", !ComRuntime.isModuleEnabled("lighting"));
        }
        keyWasDown = down;
    }
}