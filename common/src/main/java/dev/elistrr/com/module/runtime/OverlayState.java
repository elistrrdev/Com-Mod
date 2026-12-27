package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class OverlayState {
    private OverlayState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("overlay");
    }

    public static ModuleConfigs.OverlayConfig cfg() {
        return ComRuntime.getModuleConfigs().overlay;
    }

    public static boolean allowGlint(boolean inInventory) {
        if (!isEnabled()) {
            return true;
        }
        String mode = cfg().enchantmentGlint;
        if ("None".equalsIgnoreCase(mode)) {
            return false;
        }
        if ("Inventory Only".equalsIgnoreCase(mode)) {
            return inInventory;
        }
        return true;
    }

    public static boolean minimalViewBobbing() {
        return isEnabled() && cfg().minimalViewBobbing;
    }

    public static boolean noMapBobbing() {
        return isEnabled() && cfg().noMapBobbing;
    }

    public static float fireOverlayHeight() {
        return isEnabled() ? cfg().fireOverlayHeight : 1.0f;
    }

    public static float fireBlockHeight() {
        return isEnabled() ? cfg().fireBlockHeight : 1.0f;
    }

    public static float pumpkinOverlayAlpha() {
        return isEnabled() ? cfg().pumpkinOverlay : 1.0f;
    }

    public static boolean hideArmorSlot(int armorType, boolean isSelf) {
        if (!isEnabled()) {
            return false;
        }
        ModuleConfigs.OverlayConfig c = cfg();
        if (c.onlyHideForSelf && !isSelf) {
            return false;
        }
        if (armorType == 0) return c.hideBoots;
        if (armorType == 1) return c.hideLeggings;
        if (armorType == 2) return c.hideChestplate;
        if (armorType == 3) return c.hideHelmet;
        return false;
    }

    public static boolean hideEntityShadow() {
        return isEnabled() && !cfg().entityShadows;
    }

    public static boolean hideFireOverlay() {
        return isEnabled() && cfg().disableFireOverlay;
    }

    public static boolean hideDamageOverlay() {
        return isEnabled() && cfg().disableDamageOverlay;
    }
}