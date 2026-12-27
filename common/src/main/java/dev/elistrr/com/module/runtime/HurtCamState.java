package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class HurtCamState {
    private HurtCamState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("hurt_cam");
    }

    public static ModuleConfigs.HurtCamConfig cfg() {
        return ComRuntime.getModuleConfigs().hurtCam;
    }

    public static boolean shouldDisableShake() {
        return (isEnabled() && cfg().disableHurtShake) || Visuals17State.oldHurtCam();
    }
}