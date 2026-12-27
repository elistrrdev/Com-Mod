package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

import java.util.ArrayList;
import java.util.List;

public final class F3DisplayState {
    public static volatile boolean debugScreenOpen = false;
    public static volatile List<String> leftLines = new ArrayList<String>();
    public static volatile List<String> rightLines = new ArrayList<String>();
    private static volatile float openAnim = 0.0f;
    private static volatile long lastMs = 0L;

    private F3DisplayState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("f3_display");
    }

    public static ModuleConfigs.F3DisplayConfig cfg() {
        return ComRuntime.getModuleConfigs().f3Display;
    }

    public static float getAnimAlpha(boolean targetOpen) {
        long now = System.currentTimeMillis();
        float dt = lastMs == 0L ? 0.016f : Math.min(0.1f, Math.max(0.0f, (now - lastMs) / 1000.0f));
        lastMs = now;
        ModuleConfigs.F3DisplayConfig c = cfg();
        float dur = targetOpen ? c.enterAnimation : c.exitAnimation;
        if (dur <= 0.005f) {
            openAnim = targetOpen ? 1.0f : 0.0f;
            return openAnim;
        }
        float step = dt / dur;
        if (targetOpen) {
            openAnim = Math.min(1.0f, openAnim + step);
        } else {
            openAnim = Math.max(0.0f, openAnim - step);
        }
        return openAnim;
    }
}