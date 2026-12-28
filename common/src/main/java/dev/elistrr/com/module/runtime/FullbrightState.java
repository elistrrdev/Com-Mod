package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.input.Keyboard;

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
        if (keyName == null || keyName.trim().isEmpty() || "NONE".equalsIgnoreCase(keyName.trim())) {
            keyWasDown = false;
            return;
        }
        int code = Keyboard.getKeyIndex(keyName.trim().toUpperCase());
        boolean down = inWorldNoGui && code > 0 && Keyboard.isKeyDown(code);
        if (down && !keyWasDown) {
            ComRuntime.setModuleEnabled("lighting", !ComRuntime.isModuleEnabled("lighting"));
        }
        keyWasDown = down;
    }
}