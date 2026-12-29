package dev.elistrr.com;

import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.config.ProfileManager;
import dev.elistrr.com.hud.HudLayoutManager;

public final class ComRuntime {
    private static final ProfileManager PROFILES = new ProfileManager();
    private static final HudLayoutManager HUD = new HudLayoutManager();
    private static volatile boolean fullscreenRefreshPending = false;
    private static volatile int currentFps = 0;
    private static volatile String mcVersion = "unknown";
    private static volatile long visualChangeVersion = 0L;

    static {
        HUD.loadPositionsFromProfile();
    }

    private ComRuntime() {
    }

    public static ProfileManager getProfiles() {
        return PROFILES;
    }

    public static HudLayoutManager getHud() {
        return HUD;
    }

    public static ModuleConfigs getModuleConfigs() {
        ModuleConfigs mc = PROFILES.getActiveProfile().moduleConfigs;
        if (mc == null) {
            mc = new ModuleConfigs();
            PROFILES.getActiveProfile().moduleConfigs = mc;
        }
        return mc;
    }

    public static int getCurrentFps() {
        return currentFps;
    }

    public static void setCurrentFps(int fps) {
        currentFps = fps;
    }

    public static String getMcVersion() {
        return mcVersion;
    }

    public static void setMcVersion(String version) {
        if (version != null && !version.isEmpty()) {
            mcVersion = version;
        }
    }

    public static boolean isModuleEnabled(String id) {
        Boolean stored = PROFILES.getActiveProfile().moduleEnabled.get(id);
        return stored != null && stored.booleanValue();
    }

    public static void notifyVisualChange() {
        visualChangeVersion++;
    }

    public static long getVisualChangeVersion() {
        return visualChangeVersion;
    }

    public static void setModuleEnabled(String id, boolean enabled) {
        Boolean prev = PROFILES.getActiveProfile().moduleEnabled.get(id);
        boolean changed = prev == null || prev.booleanValue() != enabled;
        PROFILES.getActiveProfile().moduleEnabled.put(id, Boolean.valueOf(enabled));
        if (changed) {
            visualChangeVersion++;
            ComDebug.log("module " + id + " -> " + (enabled ? "ENABLED" : "DISABLED"));
            dev.elistrr.com.module.runtime.ComNotifications.notifyModuleToggle(id, enabled);
            PROFILES.saveDefaultStore();
        }
    }

    public static boolean isFavorite(String id) {
        return PROFILES.getActiveProfile().favorites.contains(id);
    }

    public static void toggleFavorite(String id) {
        if (PROFILES.getActiveProfile().favorites.contains(id)) {
            PROFILES.getActiveProfile().favorites.remove(id);
            ComDebug.log("favorite removed: " + id);
        } else {
            PROFILES.getActiveProfile().favorites.add(id);
            ComDebug.log("favorite added: " + id);
        }
        dev.elistrr.com.module.ModuleOrder.favoriteChanged(id);
        PROFILES.saveDefaultStore();
    }

    public static void requestFullscreenRefresh() {
        fullscreenRefreshPending = true;
    }

    public static boolean consumeFullscreenRefresh() {
        if (fullscreenRefreshPending) {
            fullscreenRefreshPending = false;
            return true;
        }
        return false;
    }
}