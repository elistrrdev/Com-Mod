package dev.elistrr.com.render;

import dev.elistrr.com.animation.RingAnimator;

public final class ComGuiState {
    public enum View {
        NONE,
        HUD_EDITOR,
        MODS,
        SETTINGS,
        WAYPOINTS,
        MODULE_SETTINGS
    }

    private static Object activeScreen = null;
    private static View view = View.NONE;
    private static String selectedModuleId = null;
    private static boolean suppressCrosshair = false;

    public static boolean isSuppressCrosshair() {
        return suppressCrosshair;
    }

    public static void setSuppressCrosshair(boolean value) {
        suppressCrosshair = value;
    }

    private ComGuiState() {
    }

    public static void open(Object screen, View nextView) {
        activeScreen = screen;
        view = nextView;
        dev.elistrr.com.module.runtime.NickHiderState.setInComGui(view != View.NONE);
        selectedModuleId = null;
        ComHudEditorRenderer.resetInteraction();
        ComModGuiRenderer.resetFocus();
        if (nextView == View.HUD_EDITOR) {
            RingAnimator.reset();
        }
    }

    public static void setView(View nextView) {
        ComColorPicker.close();
        if (view == View.MODULE_SETTINGS && nextView != View.MODULE_SETTINGS) {
            dev.elistrr.com.ComRuntime.getModuleConfigs().collapseAllExpanded();
        }
        view = nextView;
        dev.elistrr.com.module.runtime.NickHiderState.setInComGui(view != View.NONE);
        if (nextView != View.MODULE_SETTINGS) {
            selectedModuleId = null;
        }
        ComHudEditorRenderer.resetInteraction();
        ComModGuiRenderer.resetFocus();
        if (nextView == View.HUD_EDITOR) {
            RingAnimator.reset();
        }
    }

    public static void openModuleSettings(String moduleId) {
        ComColorPicker.close();
        dev.elistrr.com.ComRuntime.getModuleConfigs().collapseAllExpanded();
        selectedModuleId = moduleId;
        view = View.MODULE_SETTINGS;
        dev.elistrr.com.module.runtime.NickHiderState.setInComGui(true);
        ComHudEditorRenderer.resetInteraction();
        ComModGuiRenderer.resetFocus();
    }

    public static String getSelectedModuleId() {
        return selectedModuleId;
    }

    public static View getView() {
        return view;
    }

    public static boolean isActive(Object screen) {
        return screen != null && screen == activeScreen && view != View.NONE;
    }

    public static boolean isAnyOpen() {
        return view != View.NONE;
    }

    public static void close() {
        ComCursor.reset();
        ComColorPicker.close();
        dev.elistrr.com.ComRuntime.getModuleConfigs().collapseAllExpanded();
        activeScreen = null;
        view = View.NONE;
        dev.elistrr.com.module.runtime.NickHiderState.setInComGui(false);
        selectedModuleId = null;
        ComHudEditorRenderer.resetInteraction();
        ComModGuiRenderer.resetFocus();
        RingAnimator.reset();
        dev.elistrr.com.ComRuntime.getProfiles().saveDefaultStore();
    }

    public static void render(int scaledW, int scaledH, int displayW, int displayH, int mouseX, int mouseY) {
        if (view == View.HUD_EDITOR) {
            ComCursor.reset();
            ComHudEditorRenderer.render(scaledW, scaledH, mouseX, mouseY);
        } else if (view == View.MODS || view == View.SETTINGS || view == View.WAYPOINTS || view == View.MODULE_SETTINGS) {
            if (dev.elistrr.com.module.runtime.MenuBlurState.shouldBlur(false, true)) {
                ComGL.beginOverlayF(scaledW, scaledH, displayW, displayH);
                try {
                    ComGL.blurCurrentFramebufferF(displayW, displayH, scaledW, scaledH);
                    int bg = dev.elistrr.com.module.runtime.MenuBlurState.getBgColorFor(false, true);
                    if (((bg >>> 24) & 0xFF) > 0) {
                        ComGL.drawRect(0.0f, 0.0f, scaledW, scaledH, bg);
                    }
                } finally {
                    ComGL.endOverlay();
                }
            }
            ComModGuiRenderer.render(scaledW, scaledH, displayW, displayH, mouseX, mouseY);
        }
    }

    public static boolean mouseClicked(int scaledW, int scaledH, int displayW, int displayH, int mouseX, int mouseY, int button) {
        if (view == View.HUD_EDITOR) {
            ComHudEditorRenderer.mouseClicked(scaledW, scaledH, mouseX, mouseY, button);
            return false;
        }
        if (view == View.MODS || view == View.SETTINGS || view == View.WAYPOINTS || view == View.MODULE_SETTINGS) {
            if (button == 0 && ComModGuiRenderer.isCloseButtonHit(scaledW, scaledH, displayW, displayH, mouseX, mouseY)) {
                return true;
            }
            ComModGuiRenderer.mouseClicked(scaledW, scaledH, displayW, displayH, mouseX, mouseY, button);
        }
        return false;
    }

    public static void mouseDragged(int scaledW, int scaledH, int displayW, int displayH, int mouseX, int mouseY, int button) {
        if (view == View.HUD_EDITOR) {
            ComHudEditorRenderer.mouseDragged(scaledW, scaledH, mouseX, mouseY, button);
        }
    }

    public static void mouseReleased(int mouseX, int mouseY, int button) {
        if (view == View.HUD_EDITOR) {
            ComHudEditorRenderer.mouseReleased();
        } else if (view == View.MODS || view == View.SETTINGS || view == View.WAYPOINTS || view == View.MODULE_SETTINGS) {
            ComModGuiRenderer.mouseReleased();
        }
    }

    public static boolean handleKeyTyped(char typedChar, int keyCode) {
        if (view == View.MODS || view == View.SETTINGS || view == View.WAYPOINTS || view == View.MODULE_SETTINGS) {
            return ComModGuiRenderer.handleKeyTyped(typedChar, keyCode);
        }
        return false;
    }

    public static boolean shouldCloseOnKey(int keyCode, int modMenuKeyCode) {
        return keyCode == 1 || (modMenuKeyCode > 0 && keyCode == modMenuKeyCode);
    }
}