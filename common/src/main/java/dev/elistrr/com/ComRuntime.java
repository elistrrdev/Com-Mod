package dev.elistrr.com;

import dev.elistrr.com.config.ProfileManager;
import dev.elistrr.com.hud.HudLayoutManager;

public final class ComRuntime {
    private static final ProfileManager PROFILES = new ProfileManager();
    private static final HudLayoutManager HUD = new HudLayoutManager();
    private static volatile boolean fullscreenRefreshPending = false;

    private ComRuntime() {
    }

    public static ProfileManager getProfiles() {
        return PROFILES;
    }

    public static HudLayoutManager getHud() {
        return HUD;
    }

    public static boolean isModuleEnabled(String id) {
        Boolean stored = PROFILES.getActiveProfile().moduleEnabled.get(id);
        return stored != null && stored.booleanValue();
    }

    public static void setModuleEnabled(String id, boolean enabled) {
        PROFILES.getActiveProfile().moduleEnabled.put(id, Boolean.valueOf(enabled));
    }

    public static boolean isFavorite(String id) {
        return PROFILES.getActiveProfile().favorites.contains(id);
    }

    public static void toggleFavorite(String id) {
        if (PROFILES.getActiveProfile().favorites.contains(id)) {
            PROFILES.getActiveProfile().favorites.remove(id);
        } else {
            PROFILES.getActiveProfile().favorites.add(id);
        }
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