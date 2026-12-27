package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class WeatherChangerState {
    private static long lastLightningMs = 0L;

    private WeatherChangerState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("weather_changer");
    }

    public static ModuleConfigs.WeatherChangerConfig cfg() {
        return ComRuntime.getModuleConfigs().weatherChanger;
    }

    public static float getRainStrength(float vanilla) {
        if (!isEnabled()) {
            return vanilla;
        }
        ModuleConfigs.WeatherChangerConfig c = cfg();
        if ("Clear".equalsIgnoreCase(c.weatherMode)) {
            return 0.0f;
        }
        if ("Rain".equalsIgnoreCase(c.weatherMode) || "Snow".equalsIgnoreCase(c.weatherMode)) {
            return Math.max(0.0f, Math.min(2.0f, c.rainSnowStrength));
        }
        return vanilla * Math.max(0.0f, Math.min(2.0f, c.rainSnowStrength));
    }

    public static float getThunderStrength(float vanilla) {
        if (!isEnabled()) {
            return vanilla;
        }
        ModuleConfigs.WeatherChangerConfig c = cfg();
        if (c.thunder) {
            return 1.0f;
        }
        if ("Natural".equalsIgnoreCase(c.weatherMode)) {
            return vanilla;
        }
        return 0.0f;
    }

    public static boolean shouldSpawnClientLightning() {
        if (!isEnabled() || !cfg().thunder) {
            return false;
        }
        long now = System.currentTimeMillis();
        long intervalMs = (long) Math.max(800.0f, 6000.0f / Math.max(0.1f, cfg().lightningFrequency));
        if (now - lastLightningMs >= intervalMs) {
            lastLightningMs = now;
            return true;
        }
        return false;
    }
}