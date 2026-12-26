package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.input.Keyboard;

public final class TabEditorState {
    public static boolean toggleTabActive = false;
    public static boolean hasLiveTablist = false;
    public static Runnable liveEditorRenderer = null;
    private static boolean tabKeyWasDown = false;

    private TabEditorState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("tab_editor");
    }

    public static ModuleConfigs.TabEditorConfig cfg() {
        return ComRuntime.getModuleConfigs().tabEditor;
    }

    public static boolean updateTabKey(boolean inWorldNoGui, boolean vanillaTabDown) {
        if (!isEnabled()) {
            toggleTabActive = false;
            tabKeyWasDown = false;
            return vanillaTabDown;
        }
        ModuleConfigs.TabEditorConfig c = cfg();
        boolean down = vanillaTabDown;
        if (c.tabKeybind != null && !c.tabKeybind.isEmpty() && !"TAB".equalsIgnoreCase(c.tabKeybind)) {
            int code = Keyboard.getKeyIndex(c.tabKeybind.toUpperCase());
            down = code > 0 && Keyboard.isKeyDown(code);
        }
        if (c.toggleTab) {
            if (inWorldNoGui && down && !tabKeyWasDown) {
                toggleTabActive = !toggleTabActive;
            }
            tabKeyWasDown = down;
            return toggleTabActive;
        }
        toggleTabActive = false;
        tabKeyWasDown = down;
        return inWorldNoGui && down;
    }

    public static int parseArgb(String hex, int fallback) {
        return HudRenderer.parseArgb(hex, fallback);
    }

    public static int getPingColor(int pingMs) {
        ModuleConfigs.TabEditorConfig c = cfg();
        if (!c.dynamicPingNumberColor) {
            return parseArgb(c.staticPingNumberColor, 0xFFFFFF55);
        }
        if (pingMs < 65) return parseArgb(c.lowPingColor, 0xFF55FF55);
        if (pingMs <= 120) return parseArgb(c.mediumPingColor, 0xFFFFFF55);
        if (pingMs <= 250) return parseArgb(c.highPingColor, 0xFFFF5555);
        return parseArgb(c.extremelyHighPingColor, 0xFFAA0000);
    }

    public static int getPingRowTint(int pingMs) {
        int col = 0x55FF55;
        if (pingMs < 0) col = 0x777777;
        else if (pingMs < 150) col = 0x55FF55;
        else if (pingMs < 300) col = 0xFFFF55;
        else if (pingMs < 600) col = 0xFFAA00;
        else col = 0xFF5555;
        return 0x40000000 | col;
    }

    public static boolean isHypixelNpc(String name, String formattedName, java.util.UUID uuid) {
        if (name == null) return false;
        if (name.startsWith("§") || name.startsWith("\u00a7")) return true;
        if (formattedName != null && (formattedName.contains("\u00a7k") || formattedName.contains("[NPC]"))) return true;
        if (uuid != null && uuid.version() == 2) return true;
        return false;
    }
}