package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class ActionBarState {
    public static volatile String currentText = "";
    public static volatile int timeLeft = 0;
    public static volatile boolean isPlaying = false;

    private ActionBarState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("action_bar");
    }

    public static ModuleConfigs.ActionBarConfig cfg() {
        return ComRuntime.getModuleConfigs().actionBar;
    }
}