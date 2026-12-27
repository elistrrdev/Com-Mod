package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.input.Keyboard;

import java.util.Calendar;

public final class TimeChangerState {
    private static double passageTicks = 0.0;
    private static long lastPassageNanos = 0L;
    private static long lastKeyStepMs = 0L;

    private TimeChangerState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("time_changer");
    }

    public static ModuleConfigs.TimeChangerConfig cfg() {
        return ComRuntime.getModuleConfigs().timeChanger;
    }

    public static long getEffectiveMcTime(long realWorldTime) {
        if (!isEnabled()) {
            lastPassageNanos = 0L;
            return realWorldTime;
        }
        ModuleConfigs.TimeChangerConfig c = cfg();
        if (c.useRealCurrentTime) {
            lastPassageNanos = 0L;
            Calendar cal = Calendar.getInstance();
            long sec = cal.get(Calendar.HOUR_OF_DAY) * 3600L
                + cal.get(Calendar.MINUTE) * 60L
                + cal.get(Calendar.SECOND);
            return (18000L + (sec * 24000L) / 86400L) % 24000L;
        }
        long base = (c.time + 18000L) % 24000L;
        if (c.timePassage && c.timePassageSpeed > 0) {
            long now = System.nanoTime();
            if (lastPassageNanos != 0L) {
                double dt = Math.min(0.25, Math.max(0.0, (now - lastPassageNanos) / 1_000_000_000.0));
                passageTicks = (passageTicks + dt * 20.0 * c.timePassageSpeed) % 24000.0;
            }
            lastPassageNanos = now;
            return (base + (long) passageTicks) % 24000L;
        }
        lastPassageNanos = 0L;
        return base;
    }

    public static double getHorizonY(double vanillaHorizon) {
        if (!isEnabled()) {
            return vanillaHorizon;
        }
        return cfg().horizonYLevel;
    }

    public static String getOverworldSkyMode() {
        if (!isEnabled()) {
            return "DEFAULT";
        }
        return cfg().overworldSky;
    }

    public static void updateKeys(boolean inWorldNoGui) {
        if (!isEnabled() || !inWorldNoGui) {
            return;
        }
        ModuleConfigs.TimeChangerConfig c = cfg();
        if (c.useRealCurrentTime) {
            return;
        }
        int incCode = keyCode(c.increaseTimeKey);
        int decCode = keyCode(c.decreaseTimeKey);
        boolean inc = incCode > 0 && Keyboard.isKeyDown(incCode);
        boolean dec = decCode > 0 && Keyboard.isKeyDown(decCode);
        if (!inc && !dec) {
            lastKeyStepMs = 0L;
            return;
        }
        long now = System.currentTimeMillis();
        if (lastKeyStepMs != 0L && (now - lastKeyStepMs) < 80L) {
            return;
        }
        lastKeyStepMs = now;
        int delta = inc ? 500 : -500;
        c.time = ((c.time + delta) % 24000 + 24000) % 24000;
        passageTicks = 0.0;
    }

    private static int keyCode(String name) {
        if (name == null || name.trim().isEmpty() || "NONE".equalsIgnoreCase(name.trim())) {
            return 0;
        }
        return Keyboard.getKeyIndex(name.trim().toUpperCase());
    }
}