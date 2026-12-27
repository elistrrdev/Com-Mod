package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class MenuBlurState {
    private MenuBlurState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("menu_blur");
    }

    public static ModuleConfigs.MenuBlurConfig cfg() {
        return ComRuntime.getModuleConfigs().menuBlur;
    }

    public static int getBgColorFor(boolean isPause, boolean isComUi) {
        ModuleConfigs.MenuBlurConfig c = cfg();
        String hex = isComUi ? c.comUiBgColor : (isPause ? c.pauseScreenBgColor : c.inventoryBgColor);
        return HudRenderer.parseArgb(hex, isComUi ? 0x00000000 : 0x6F000000);
    }

    public static boolean shouldBlur(boolean isPause, boolean isComUi) {
        if (!isEnabled()) {
            return false;
        }
        ModuleConfigs.MenuBlurConfig c = cfg();
        return isComUi ? c.showComUiBlur : (isPause ? c.showPauseScreenBlur : c.showInventoryBlur);
    }
}