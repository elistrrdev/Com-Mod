package dev.elistrr.com.render;

public final class ComGuiState {
    public enum View {
        NONE,
        HUD_EDITOR,
        MODS,
        SETTINGS,
        MODULE_SETTINGS
    }

    private static Object activeScreen = null;
    private static View view = View.NONE;
    private static String selectedModuleId = null;

    private ComGuiState() {
    }

    public static void open(Object screen, View nextView) {
        activeScreen = screen;
        view = nextView;
        selectedModuleId = null;
        ComHudEditorRenderer.resetInteraction();
    }

    public static void setView(View nextView) {
        view = nextView;
        if (nextView != View.MODULE_SETTINGS) {
            selectedModuleId = null;
        }
        ComHudEditorRenderer.resetInteraction();
    }

    public static void openModuleSettings(String moduleId) {
        selectedModuleId = moduleId;
        view = View.MODULE_SETTINGS;
        ComHudEditorRenderer.resetInteraction();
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

    public static void close() {
        activeScreen = null;
        view = View.NONE;
        selectedModuleId = null;
        ComHudEditorRenderer.resetInteraction();
    }

    public static void render(int scaledW, int scaledH, int mouseX, int mouseY) {
        if (view == View.HUD_EDITOR) {
            ComHudEditorRenderer.render(scaledW, scaledH, mouseX, mouseY);
        } else if (view == View.MODS || view == View.SETTINGS || view == View.MODULE_SETTINGS) {
            ComGL.beginOverlay(scaledW, scaledH);
            ComGL.drawRect(0.0f, 0.0f, scaledW, scaledH, 0x450E1014);
            ComFont.semibold().drawCenteredString("COM CLIENT - " + view.name(), scaledW * 0.5f, scaledH * 0.5f - 6.0f, 11.0f, 0xFFFFFFFF);
            ComGL.endOverlay();
        }
    }

    public static boolean mouseClicked(int scaledW, int scaledH, int mouseX, int mouseY, int button) {
        if (view == View.HUD_EDITOR) {
            return ComHudEditorRenderer.mouseClicked(scaledW, scaledH, mouseX, mouseY, button);
        }
        return false;
    }

    public static void mouseDragged(int scaledW, int scaledH, int mouseX, int mouseY, int button) {
        if (view == View.HUD_EDITOR) {
            ComHudEditorRenderer.mouseDragged(scaledW, scaledH, mouseX, mouseY, button);
        }
    }

    public static void mouseReleased(int mouseX, int mouseY, int button) {
        if (view == View.HUD_EDITOR) {
            ComHudEditorRenderer.mouseReleased();
        }
    }

    public static boolean shouldCloseOnKey(int keyCode, int modMenuKeyCode) {
        return keyCode == 1 || (modMenuKeyCode > 0 && keyCode == modMenuKeyCode);
    }
}