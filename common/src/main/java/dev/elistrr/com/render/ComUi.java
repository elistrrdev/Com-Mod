package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;

final class ComUi {
    static final int TEXT_ON_ACCENT = 0xFF0B1220;
    static final int ACCENT_HOVER = 0xFF8FB2EE;
    static final int ENABLED_HOVER = 0xFF4AD07F;
    static final int DISABLED_HOVER = 0xFFDE4E68;
    static final int BUTTON = 0xFF343A45;
    static final int BUTTON_HOVER = 0xFF454D5B;
    static final int BUTTON_TEXT = 0xFFCDD4E0;
    static final int CARD = 0xF02A2F37;
    static final int CARD_HOVER = 0xF0353B45;
    static final int INPUT = 0xFF15181D;
    static final int INPUT_BORDER = 0x2EFFFFFF;
    static final int SELECTION = 0x70759EE5;
    static final int PLACEHOLDER = 0xFF8C95A5;
    static final int SECTION_TEXT = 0xFF8F98A8;
    static final int POPUP = 0xFF1B1F26;
    static final int POPUP_BORDER = 0x40FFFFFF;
    static final float RADIUS = 2.5f;

    private ComUi() {
    }

    static void accentButton(float x, float y, float w, float h, String label, float size, boolean hover) {
        solidButton(x, y, w, h, label, size, hover ? ACCENT_HOVER : ComConstants.COLOR_ACCENT, TEXT_ON_ACCENT);
    }

    static void button(float x, float y, float w, float h, String label, float size, boolean hover) {
        solidButton(x, y, w, h, label, size, hover ? BUTTON_HOVER : BUTTON, hover ? 0xFFFFFFFF : BUTTON_TEXT);
    }

    static void pill(float x, float y, float w, float h, String label, float size, boolean active, boolean hover) {
        if (active) {
            solidButton(x, y, w, h, label, size, ComConstants.COLOR_ACCENT, TEXT_ON_ACCENT);
        } else {
            button(x, y, w, h, label, size, hover);
        }
    }

    static void enabledButton(float x, float y, float w, float h, String label, float size, boolean hover) {
        solidButton(x, y, w, h, label, size, hover ? ENABLED_HOVER : ComConstants.COLOR_ENABLED, 0xFFFFFFFF);
    }

    static void disabledButton(float x, float y, float w, float h, String label, float size, boolean hover) {
        solidButton(x, y, w, h, label, size, hover ? DISABLED_HOVER : ComConstants.COLOR_DISABLED, 0xFFFFFFFF);
    }

    private static void solidButton(float x, float y, float w, float h, String label, float size, int bg, int fg) {
        ComGL.drawRoundedRect(x, y, w, h, RADIUS, bg);
        ComFont.semibold().drawCenteredString(label, x + w * 0.5f, y + (h - size) * 0.5f, size, fg);
    }

    static void toggle(float x, float y, float w, float h, float knobW, String label, float size, boolean on, boolean hover) {
        ComGL.drawRoundedRect(x, y, w, h, RADIUS, INPUT);
        float knobX = on ? x + w - knobW : x;
        int knob = on ? (hover ? ENABLED_HOVER : ComConstants.COLOR_ENABLED) : (hover ? DISABLED_HOVER : ComConstants.COLOR_DISABLED);
        ComGL.drawRoundedRect(knobX, y, knobW, h, RADIUS, knob);
        ComFont.bold().drawCenteredString(label, knobX + knobW * 0.5f, y + (h - size) * 0.5f, size, 0xFFFFFFFF);
    }

    static void slider(float x, float y, float w, float norm) {
        ComGL.drawRoundedRect(x, y, w, 2.2f, 1.1f, INPUT);
        if (norm > 0.0f) {
            ComGL.drawRoundedRect(x, y, w * norm, 2.2f, 1.1f, ComConstants.COLOR_ACCENT);
        }
        ComGL.drawRoundedRect(x + w * norm - 3.0f, y - 1.9f, 6.0f, 6.0f, 3.0f, ComConstants.COLOR_ACCENT);
    }

    static void checkbox(float x, float y, float size, boolean on, boolean hover) {
        int bg = on ? (hover ? ACCENT_HOVER : ComConstants.COLOR_ACCENT) : (hover ? 0xFF4C5461 : 0xFF3D4450);
        ComGL.drawRoundedRect(x, y, size, size, 2.0f, bg);
        if (on) {
            ComGL.drawCheckIcon(x + size * 0.5f, y + size * 0.5f, size * 0.8f, TEXT_ON_ACCENT);
        }
    }

    static void swatch(float x, float y, float w, float h, int argb) {
        ComGL.drawRoundedRect(x, y, w, h, RADIUS, 0xFF1A1D22);
        ComGL.drawRoundedRect(x, y, w, h, RADIUS, argb);
    }

    static void popup(float x, float y, float w, float h) {
        ComGL.drawRoundedRect(x, y, w, h, 4.0f, POPUP);
        ComGL.drawBorder(x, y, w, h, 4.0f, POPUP_BORDER);
    }

    static void scrollbar(float x, float y, float h, float thumbY, float thumbH, boolean active) {
        ComGL.drawRoundedRect(x, y, 2.5f, h, 1.0f, 0x18FFFFFF);
        ComGL.drawRoundedRect(x, thumbY, 2.5f, thumbH, 1.0f, active ? 0xCCFFFFFF : 0x80FFFFFF);
    }

    static void searchField(int mx, int my, float x, float y, float w, float h, String text, boolean focused, boolean selected, String placeholder, float size) {
        inputBox(mx, my, x, y, w, h, 3.0f, focused);
        ComGL.drawSearchIcon(x + 9.0f, y + h * 0.5f, 2.1f, 0xFF9AA2B0);
        inputText(x + 16.0f, y, w - 20.0f, h, text, focused, selected, placeholder, size);
    }

    static void input(int mx, int my, float x, float y, float w, float h, String text, boolean focused, boolean selected, String placeholder, float size) {
        inputBox(mx, my, x, y, w, h, RADIUS, focused);
        inputText(x + 5.0f, y, w - 9.0f, h, text, focused, selected, placeholder, size);
    }

    private static void inputBox(int mx, int my, float x, float y, float w, float h, float radius, boolean focused) {
        ComCursor.text(mx, my, x, y, w, h);
        ComGL.drawRoundedRect(x, y, w, h, radius, INPUT);
        ComGL.drawBorder(x, y, w, h, radius, focused ? ComConstants.COLOR_ACCENT : INPUT_BORDER);
    }

    private static void inputText(float x, float y, float w, float h, String text, boolean focused, boolean selected, String placeholder, float size) {
        float ty = y + (h - size) * 0.5f;
        String value = text == null ? "" : text;
        if (value.isEmpty() && !focused) {
            ComFont.medium().drawString(fit(placeholder, w, size), x, ty, size, PLACEHOLDER);
            return;
        }
        String shown = focused ? tail(value, w, size) : fit(value, w, size);
        float shownW = ComFont.medium().getWidth(shown, size);
        if (focused && selected && !shown.isEmpty()) {
            ComGL.drawRect(x - 0.5f, ty - 1.0f, shownW + 1.0f, size + 2.0f, SELECTION);
        }
        ComFont.medium().drawString(shown, x, ty, size, focused ? 0xFFFFFFFF : 0xFFDFE4EC);
        if (focused && !selected) {
            ComGL.drawLine(x + shownW + 0.8f, ty - 0.6f, size + 1.2f, true, 0xFFFFFFFF);
        }
    }

    static String fit(String text, float maxW, float size) {
        return fit(ComFont.medium(), text, maxW, size);
    }

    static String fit(ComFont font, String text, float maxW, float size) {
        if (text == null || font.getWidth(text, size) <= maxW) {
            return text == null ? "" : text;
        }
        String out = text;
        while (out.length() > 1 && font.getWidth(out + "...", size) > maxW) {
            out = out.substring(0, out.length() - 1);
        }
        return out.trim() + "...";
    }

    private static String tail(String text, float maxW, float size) {
        String out = text;
        while (out.length() > 1 && ComFont.medium().getWidth(out, size) > maxW) {
            out = out.substring(1);
        }
        return out;
    }
}