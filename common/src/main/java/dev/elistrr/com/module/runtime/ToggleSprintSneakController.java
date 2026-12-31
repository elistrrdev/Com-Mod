package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class ToggleSprintSneakController {
    private static boolean sprintToggled = false;
    private static boolean sneakToggled = false;
    private static boolean flyBoostToggled = false;
    private static boolean stateLoaded = false;

    private static boolean sprintKeyWasDown = false;
    private static boolean sneakKeyWasDown = false;
    private static boolean flyBoostKeyWasDown = false;
    private static boolean forwardWasDown = false;
    private static long lastForwardTapMs = 0L;

    private static boolean lastIsFlying = false;
    private static boolean lastIsRiding = false;
    private static boolean lastIsDescending = false;
    private static boolean lastIsSprinting = false;
    private static boolean lastIsSneaking = false;
    private static boolean lastFlyBoostActive = false;

    private ToggleSprintSneakController() {
    }

    public static boolean isSprintToggled() {
        return sprintToggled;
    }

    public static boolean isSneakToggled() {
        return sneakToggled;
    }

    public static boolean isFlyBoostActive() {
        return lastFlyBoostActive;
    }

    public static void loadFromProfile() {
        ModuleConfigs.ToggleSprintSneakConfig cfg = ComRuntime.getModuleConfigs().toggleSprintSneak;
        sprintToggled = cfg.toggleSprint && cfg.savedSprintToggled;
        sneakToggled = cfg.toggleSneak && cfg.savedSneakToggled;
        flyBoostToggled = cfg.toggleFlyBoost && cfg.savedFlyBoostToggled;
        stateLoaded = true;
    }

    private static void saveStateToProfile() {
        ModuleConfigs.ToggleSprintSneakConfig cfg = ComRuntime.getModuleConfigs().toggleSprintSneak;
        cfg.savedSprintToggled = sprintToggled;
        cfg.savedSneakToggled = sneakToggled;
        cfg.savedFlyBoostToggled = flyBoostToggled;
        ComRuntime.getProfiles().saveDefaultStore();
    }

    public static void updateKeys(
        boolean inWorldNoGui,
        boolean guiOpen,
        boolean vanillaSprintDown,
        boolean vanillaSneakDown,
        boolean forwardDown
    ) {
        if (!stateLoaded) {
            loadFromProfile();
        }
        if (!ComRuntime.isModuleEnabled("toggle_sneak_sprint")) {
            if (sprintToggled || sneakToggled || flyBoostToggled) {
                sprintToggled = false;
                sneakToggled = false;
                flyBoostToggled = false;
                saveStateToProfile();
                ComDebug.log("toggle_sprint_sneak disabled -> reset states");
            }
            sprintKeyWasDown = false;
            sneakKeyWasDown = false;
            flyBoostKeyWasDown = false;
            forwardWasDown = false;
            return;
        }

        ModuleConfigs.ToggleSprintSneakConfig cfg = ComRuntime.getModuleConfigs().toggleSprintSneak;

        boolean sprintKeyDown = cfg.overrideSprintKey && !"NONE".equalsIgnoreCase(cfg.sprintKey)
            ? ZoomController.isKeyDownByName(cfg.sprintKey)
            : vanillaSprintDown;
        boolean sneakKeyDown = cfg.overrideSneakKey && !"NONE".equalsIgnoreCase(cfg.sneakKey)
            ? ZoomController.isKeyDownByName(cfg.sneakKey)
            : vanillaSneakDown;
        boolean flyKeyDown = cfg.flyBoostKeyEnabled && !"NONE".equalsIgnoreCase(cfg.flyBoostKey)
            ? ZoomController.isKeyDownByName(cfg.flyBoostKey)
            : sprintKeyDown;

        boolean stateChanged = false;
        if (cfg.alwaysSprint) {
            sprintToggled = true;
        } else if (cfg.toggleSprint && inWorldNoGui) {
            if (sprintKeyDown && !sprintKeyWasDown) {
                sprintToggled = !sprintToggled;
                stateChanged = true;
                ComDebug.log("toggle_sprint -> " + sprintToggled);
            }
            if (cfg.doubleTap && forwardDown && !forwardWasDown) {
                long now = System.currentTimeMillis();
                if (now - lastForwardTapMs <= 280L) {
                    if (!sprintToggled) {
                        sprintToggled = true;
                        stateChanged = true;
                    }
                    lastForwardTapMs = 0L;
                    ComDebug.log("toggle_sprint double_tap -> true");
                } else {
                    lastForwardTapMs = now;
                }
            }
        } else if (!cfg.toggleSprint && sprintToggled) {
            sprintToggled = false;
            stateChanged = true;
        }

        if (cfg.toggleSneak) {
            if (inWorldNoGui && sneakKeyDown && !sneakKeyWasDown) {
                sneakToggled = !sneakToggled;
                stateChanged = true;
                ComDebug.log("toggle_sneak -> " + sneakToggled);
            }
            if (guiOpen && !cfg.toggleSneakInContainer && sneakToggled) {
                sneakToggled = false;
                stateChanged = true;
                ComDebug.log("toggle_sneak cleared on container open");
            }
        } else if (sneakToggled) {
            sneakToggled = false;
            stateChanged = true;
        }

        if (cfg.flyBoost && cfg.toggleFlyBoost && inWorldNoGui) {
            if (flyKeyDown && !flyBoostKeyWasDown) {
                flyBoostToggled = !flyBoostToggled;
                stateChanged = true;
                ComDebug.log("toggle_fly_boost -> " + flyBoostToggled);
            }
        } else if (!cfg.toggleFlyBoost && flyBoostToggled) {
            flyBoostToggled = false;
            stateChanged = true;
        }

        if (stateChanged) {
            saveStateToProfile();
        }

        sprintKeyWasDown = sprintKeyDown;
        sneakKeyWasDown = sneakKeyDown;
        flyBoostKeyWasDown = flyKeyDown;
        forwardWasDown = forwardDown;
    }

    public static void resumeHeldKeys(boolean sprintDown, boolean sneakDown, boolean forwardDown) {
        sprintKeyWasDown |= sprintDown;
        sneakKeyWasDown |= sneakDown;
        flyBoostKeyWasDown |= sprintDown;
        forwardWasDown |= forwardDown;
    }

    public static boolean shouldSprint(boolean movingForward, boolean sneakActive, boolean inGui, boolean vanillaSprintHeld) {
        if (!ComRuntime.isModuleEnabled("toggle_sneak_sprint")) {
            return vanillaSprintHeld;
        }
        ModuleConfigs.ToggleSprintSneakConfig cfg = ComRuntime.getModuleConfigs().toggleSprintSneak;
        if (inGui) {
            return false;
        }
        if (cfg.alwaysSprint) {
            return movingForward && !sneakActive;
        }
        if (cfg.toggleSprint && sprintToggled) {
            return movingForward && !sneakActive;
        }
        return vanillaSprintHeld;
    }

    public static boolean shouldSneak(boolean inGui, boolean vanillaSneakHeld) {
        if (!ComRuntime.isModuleEnabled("toggle_sneak_sprint")) {
            return vanillaSneakHeld;
        }
        ModuleConfigs.ToggleSprintSneakConfig cfg = ComRuntime.getModuleConfigs().toggleSprintSneak;
        if (inGui) {
            return cfg.toggleSneak && cfg.toggleSneakInContainer && sneakToggled;
        }
        if (cfg.toggleSneak) {
            return sneakToggled || vanillaSneakHeld;
        }
        return vanillaSneakHeld;
    }

    public static float getFlyBoostMultiplier(boolean isFlying, boolean vanillaSprintHeld) {
        if (!ComRuntime.isModuleEnabled("toggle_sneak_sprint") || !isFlying) {
            lastFlyBoostActive = false;
            return 1.0f;
        }
        ModuleConfigs.ToggleSprintSneakConfig cfg = ComRuntime.getModuleConfigs().toggleSprintSneak;
        if (!cfg.flyBoost) {
            lastFlyBoostActive = false;
            return 1.0f;
        }
        boolean boostHeld = cfg.flyBoostKeyEnabled && !"NONE".equalsIgnoreCase(cfg.flyBoostKey)
            ? ZoomController.isKeyDownByName(cfg.flyBoostKey)
            : (vanillaSprintHeld || sprintToggled);
        boolean active = cfg.toggleFlyBoost ? flyBoostToggled : boostHeld;
        if (active != lastFlyBoostActive) {
            lastFlyBoostActive = active;
        }
        return active ? cfg.flyBoostAmount : 1.0f;
    }

    public static void updateHudSnapshot(boolean isFlying, boolean isRiding, boolean isDescending, boolean isSprinting, boolean isSneaking) {
        lastIsFlying = isFlying;
        lastIsRiding = isRiding;
        lastIsDescending = isDescending;
        lastIsSprinting = isSprinting;
        lastIsSneaking = isSneaking;
    }

    public static String getHudText(boolean preview) {
        ModuleConfigs.ToggleSprintSneakConfig cfg = ComRuntime.getModuleConfigs().toggleSprintSneak;
        String inner = "";
        if (preview) {
            inner = cfg.sprintingText.isEmpty() ? "Sprinting (Toggled)" : cfg.sprintingText;
        } else if (lastIsRiding && cfg.showRidingText) {
            inner = "Riding";
        } else if (lastIsFlying) {
            String base = cfg.flyingText.isEmpty() ? "Flying" : cfg.flyingText;
            if (lastFlyBoostActive && cfg.flyBoost) {
                inner = base + " (" + cfg.flyBoostAmount + "x boost)";
            } else {
                inner = base;
            }
        } else if (lastIsDescending && cfg.showDescendingText) {
            inner = "Descending";
        } else if (sneakToggled || lastIsSneaking) {
            if (!cfg.sneakingText.isEmpty()) {
                inner = cfg.sneakingText;
            } else {
                inner = sneakToggled ? "Sneaking (Toggled)" : "Sneaking (Key Held)";
            }
        } else if (cfg.alwaysSprint) {
            inner = cfg.sprintingText.isEmpty() ? "Sprinting (Toggled)" : cfg.sprintingText;
        } else if (sprintToggled || lastIsSprinting) {
            if (!cfg.sprintingText.isEmpty()) {
                inner = cfg.sprintingText;
            } else {
                inner = sprintToggled ? "Sprinting (Toggled)" : "Sprinting (Key Held)";
            }
        }
        return inner;
    }

    public static boolean isIconMode() {
        return ComRuntime.getModuleConfigs().toggleSprintSneak.iconMode;
    }
}