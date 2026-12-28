package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ComSettings;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

public final class ComSettingsRenderer {
    public enum SubTab {
        GENERAL("GENERAL"),
        PERFORMANCE("PERFORMANCE"),
        CONTROLS("CONTROLS");

        final String label;

        SubTab(String label) {
            this.label = label;
        }
    }

    private enum RowType {
        SECTION,
        TOGGLE_PAIR,
        TOGGLE_APPLY,
        SLIDER,
        SELECTOR,
        KEYBIND,
        COLOR
    }

    private interface BoolGetter {
        boolean get();
    }

    private interface BoolSetter {
        void set(boolean value);
    }

    private interface IntGetter {
        int get();
    }

    private interface IntSetter {
        void set(int value);
    }

    private interface FloatGetter {
        float get();
    }

    private interface FloatSetter {
        void set(float value);
    }

    private interface StringGetter {
        String get();
    }

    private interface StringSetter {
        void set(String value);
    }

    private static final String[] GUI_SCALE_OPTIONS = new String[]{"Auto", "1", "2", "3", "4"};
    private static final String[] NOTIF_POS_OPTIONS = new String[]{"Top Right", "Top Left", "Bottom Right", "Bottom Left"};
    private static final String[] LAZY_CHUNK_OPTIONS = new String[]{"Off (Vanilla)", "Low", "Medium", "High", "Ultra"};

    private static final float TOOLBAR_H = 20.0f;
    private static final float PILL_H = 14.0f;
    private static final float TOGGLE_W = 30.0f;
    private static final float TOGGLE_H = 11.0f;
    private static final float APPLY_W = 54.0f;
    private static final float APPLY_H = 11.0f;
    private static final float ROW_SECTION_H = 12.0f;
    private static final float ROW_ITEM_H = 15.0f;
    private static final float ROW_GAP = 1.5f;

    private static SubTab activeSubTab = SubTab.GENERAL;
    private static String searchText = "";
    private static boolean searchFocused = false;
    private static boolean searchSelectedAll = false;
    private static float scrollY = 0.0f;
    private static float scrollVel = 0.0f;
    private static float maxScrollY = 0.0f;
    private static boolean draggingScrollbar = false;
    private static float scrollDragOffsetY = 0.0f;
    private static float lastBarX = 0.0f;
    private static float lastListY = 0.0f;
    private static float lastListH = 0.0f;
    private static float lastThumbY = 0.0f;
    private static float lastThumbH = 0.0f;
    private static String activeSliderId = null;
    private static String capturingKeyId = null;
    private static String editingColorId = null;
    private static String colorBuffer = "";
    private static boolean colorSelectedAll = false;
    private static String appliedFlashId = null;
    private static long appliedFlashUntil = 0L;
    private static long lastFrameMs = 0L;

    private ComSettingsRenderer() {
    }

    public static void drawToggleRow(float x, float y, String label, boolean on, boolean hover) {
        int pillBg = on
            ? (hover ? 0xFF4AD07F : ComConstants.COLOR_ENABLED)
            : (hover ? 0xFFDE4E68 : ComConstants.COLOR_DISABLED);
        ComGL.drawRoundedRect(x, y, 38.0f, 12.0f, 2.5f, 0xFF2B3038);
        float knobX = on ? x : x + 15.0f;
        ComGL.drawRoundedRect(knobX, y, 23.0f, 12.0f, 2.5f, pillBg);
        ComFont.bold().drawCenteredString(on ? "ON" : "OFF", knobX + 11.5f, y + 2.5f, 6.8f, 0xFFFFFFFF);
        ComFont.regular().drawString(label, x + 44.0f, y + 2.2f, 7.5f, 0xFFE5EAF2);
    }

    public static void resetFocus() {
        searchFocused = false;
        searchSelectedAll = false;
        activeSliderId = null;
        draggingScrollbar = false;
        capturingKeyId = null;
        editingColorId = null;
        colorBuffer = "";
        colorSelectedAll = false;
        scrollVel = 0.0f;
    }

    public static boolean isCapturingInput() {
        return searchFocused || capturingKeyId != null || editingColorId != null;
    }

    public static void handleWheel(int wheel) {
        ComSettings s = ComRuntime.getProfiles().getActiveProfile().settings;
        float step = 20.0f * (Math.max(25, s.scrollingSpeed) / 100.0f);
        if (s.momentumScrolling) {
            scrollVel -= Math.signum(wheel) * step * 6.0f;
        } else {
            scrollY = clamp(scrollY - Math.signum(wheel) * step, 0.0f, maxScrollY);
        }
    }

    public static void render(float x, float y, float w, float h, float scaledW, float scaledH, int displayW, int displayH, int mx, int my) {
        ComSettings s = ComRuntime.getProfiles().getActiveProfile().settings;
        updateMomentum(s);
        drawToolbar(x, y, w, mx, my);

        float listY = y + TOOLBAR_H;
        float listH = Math.max(20.0f, h - TOOLBAR_H);
        float innerW = w - 6.0f;
        List<SettingRow> rows = buildFilteredRows(s);
        float totalH = computeTotalHeight(rows);
        maxScrollY = Math.max(0.0f, totalH - listH + 4.0f);
        scrollY = clamp(scrollY, 0.0f, maxScrollY);

        ComGL.enableScissorF(x, listY, w, listH, scaledW, scaledH, displayW, displayH);

        float curY = listY - scrollY;
        boolean inClip = my >= listY && my <= listY + listH;
        long now = System.currentTimeMillis();

        for (SettingRow row : rows) {
            float rh = rowHeight(row.type);
            if (curY + rh >= listY && curY <= listY + listH) {
                drawRow(row, x, curY, innerW, rh, mx, my, inClip, now);
            }
            curY += rh + ROW_GAP;
        }

        ComGL.disableScissor();

        if (maxScrollY > 1.0f) {
            float barX = x + w - 3.0f;
            float thumbH = Math.max(18.0f, listH * (listH / (totalH + 4.0f)));
            float travel = Math.max(1.0f, listH - thumbH);
            if (draggingScrollbar) {
                scrollVel = 0.0f;
                float nextThumb = clamp(my - scrollDragOffsetY, listY, listY + travel);
                scrollY = clamp(((nextThumb - listY) / travel) * maxScrollY, 0.0f, maxScrollY);
            }
            float thumbY = listY + (scrollY / maxScrollY) * travel;
            lastBarX = barX;
            lastListY = listY;
            lastListH = listH;
            lastThumbY = thumbY;
            lastThumbH = thumbH;
            boolean hoverBar = hit(mx, my, barX - 3.0f, thumbY, 8.5f, thumbH);
            ComGL.drawRoundedRect(barX, listY, 2.5f, listH, 1.0f, 0x22FFFFFF);
            ComGL.drawRoundedRect(barX, thumbY, 2.5f, thumbH, 1.0f, (draggingScrollbar || hoverBar) ? 0xCCFFFFFF : 0x88FFFFFF);
        } else {
            draggingScrollbar = false;
            lastListH = 0.0f;
        }
    }

    public static boolean mouseClicked(float x, float y, float w, float h, int mx, int my) {
        ComSettings s = ComRuntime.getProfiles().getActiveProfile().settings;

        float cx = x;
        for (SubTab tab : SubTab.values()) {
            float tw = Math.max(40.0f, ComFont.medium().getWidth(tab.label, 6.8f) + 12.0f);
            if (hit(mx, my, cx, y, tw, PILL_H)) {
                activeSubTab = tab;
                scrollY = 0.0f;
                scrollVel = 0.0f;
                resetFocus();
                return true;
            }
            cx += tw + 3.5f;
        }

        float searchX = Math.max(cx + 6.0f, x + w - 102.0f);
        float searchW = Math.max(48.0f, (x + w) - searchX);
        if (hit(mx, my, searchX, y, searchW, PILL_H)) {
            searchFocused = true;
            searchSelectedAll = false;
            capturingKeyId = null;
            editingColorId = null;
            colorBuffer = "";
            colorSelectedAll = false;
            return true;
        }
        searchFocused = false;
        searchSelectedAll = false;

        if (capturingKeyId != null) {
            capturingKeyId = null;
        }
        if (editingColorId != null) {
            commitColorEdit(s);
        }

        float listY = y + TOOLBAR_H;
        float listH = Math.max(20.0f, h - TOOLBAR_H);
        if (maxScrollY > 1.0f && lastListH > 0.0f && hit(mx, my, lastBarX - 4.0f, lastListY, 10.5f, lastListH)) {
            draggingScrollbar = true;
            scrollVel = 0.0f;
            if (my >= lastThumbY && my <= lastThumbY + lastThumbH) {
                scrollDragOffsetY = my - lastThumbY;
            } else {
                scrollDragOffsetY = lastThumbH * 0.5f;
                float travel = Math.max(1.0f, lastListH - lastThumbH);
                float nextThumb = clamp(my - scrollDragOffsetY, lastListY, lastListY + travel);
                scrollY = clamp(((nextThumb - lastListY) / travel) * maxScrollY, 0.0f, maxScrollY);
            }
            return true;
        }
        if (!hit(mx, my, x, listY, w, listH)) {
            return true;
        }

        float innerW = w - 6.0f;
        List<SettingRow> rows = buildFilteredRows(s);
        float curY = listY - scrollY;
        for (SettingRow row : rows) {
            float rh = rowHeight(row.type);
            if (my >= curY && my <= curY + rh) {
                if (clickRow(row, x, curY, innerW, rh, mx, my)) {
                    ComRuntime.getProfiles().saveDefaultStore();
                    return true;
                }
            }
            curY += rh + ROW_GAP;
        }
        return true;
    }

    public static void mouseReleased() {
        if (activeSliderId != null) {
            ComRuntime.getProfiles().saveDefaultStore();
        }
        activeSliderId = null;
        draggingScrollbar = false;
    }

    public static boolean handleKeyTyped(char typedChar, int keyCode) {
        ComSettings s = ComRuntime.getProfiles().getActiveProfile().settings;
        boolean ctrlDown = Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);

        if (capturingKeyId != null) {
            if (keyCode == 1) {
                capturingKeyId = null;
                return true;
            }
            if (keyCode == 14 || keyCode == 211) {
                setKeybindValue(s, capturingKeyId, "NONE");
                ComRuntime.getProfiles().saveDefaultStore();
                capturingKeyId = null;
                return true;
            }
            String keyName = Keyboard.getKeyName(keyCode);
            if (keyName != null && !keyName.isEmpty() && !keyName.equalsIgnoreCase("UNKNOWN")) {
                setKeybindValue(s, capturingKeyId, keyName.toUpperCase());
                ComRuntime.getProfiles().saveDefaultStore();
                capturingKeyId = null;
                return true;
            }
            return true;
        }

        if (editingColorId != null) {
            if (ctrlDown && keyCode == 30) {
                colorSelectedAll = !colorBuffer.isEmpty();
                return true;
            }
            if (keyCode == 1) {
                editingColorId = null;
                colorBuffer = "";
                colorSelectedAll = false;
                return true;
            }
            if (keyCode == 28 || keyCode == 156) {
                commitColorEdit(s);
                return true;
            }
            if (keyCode == 14 || keyCode == 211) {
                if (colorSelectedAll) {
                    colorBuffer = "";
                    colorSelectedAll = false;
                } else if (!colorBuffer.isEmpty()) {
                    colorBuffer = TextInput.erase(colorBuffer);
                }
                return true;
            }
            if (isHexChar(typedChar) && (colorSelectedAll || colorBuffer.length() < 9)) {
                colorBuffer = colorSelectedAll ? String.valueOf(typedChar) : (colorBuffer + typedChar);
                colorSelectedAll = false;
                return true;
            }
            return true;
        }

        if (searchFocused) {
            if (ctrlDown && keyCode == 30) {
                searchSelectedAll = !searchText.isEmpty();
                return true;
            }
            if (keyCode == 1 || keyCode == 28 || keyCode == 156) {
                searchFocused = false;
                searchSelectedAll = false;
                return true;
            }
            if (keyCode == 14 || keyCode == 211) {
                if (searchSelectedAll) {
                    searchText = "";
                    searchSelectedAll = false;
                } else if (!searchText.isEmpty()) {
                    searchText = TextInput.erase(searchText);
                }
                scrollY = 0.0f;
                return true;
            }
            if (typedChar >= 32 && typedChar <= 126 && (searchSelectedAll || searchText.length() < 24)) {
                searchText = searchSelectedAll ? String.valueOf(typedChar) : (searchText + typedChar);
                searchSelectedAll = false;
                scrollY = 0.0f;
                return true;
            }
            return true;
        }

        return false;
    }

    private static void drawToolbar(float x, float y, float w, int mx, int my) {
        float cx = x;
        for (SubTab tab : SubTab.values()) {
            float tw = Math.max(40.0f, ComFont.medium().getWidth(tab.label, 6.8f) + 12.0f);
            boolean active = activeSubTab == tab;
            boolean hover = hit(mx, my, cx, y, tw, PILL_H);
            int bg = active ? ComConstants.COLOR_ACCENT : (hover ? 0xFF566B8E : 0xFF41516C);
            ComGL.drawRoundedRect(cx, y, tw, PILL_H, 2.5f, bg);
            ComFont.semibold().drawCenteredString(tab.label, cx + tw * 0.5f, y + 3.6f, 6.8f, 0xFFFFFFFF);
            cx += tw + 3.5f;
        }

        float searchX = Math.max(cx + 6.0f, x + w - 102.0f);
        float searchW = Math.max(48.0f, (x + w) - searchX);
        ComCursor.text(mx, my, searchX, y, searchW, PILL_H);
        ComGL.drawRoundedRect(searchX, y, searchW, PILL_H, 3.0f, searchFocused ? 0xFF2B3038 : 0xB820242B);
        ComGL.drawRoundedOutline(searchX, y, searchW, PILL_H, 3.0f, 0.7f, searchFocused ? ComConstants.COLOR_ACCENT : 0x2AFFFFFF);
        ComGL.drawSearchIcon(searchX + 7.0f, y + 6.5f, 2.5f, 0xFFB0B8C5);
        if (searchSelectedAll && !searchText.isEmpty()) {
            float selW = Math.min(searchW - 18.0f, ComFont.medium().getWidth(truncate(searchText, 16), 6.8f) + 2.0f);
            ComGL.drawRoundedRect(searchX + 12.5f, y + 2.2f, selW, 9.6f, 1.5f, 0x70759EE5);
        }
        String shown = searchText.isEmpty() ? (searchFocused ? "_" : "search...") : (searchText + (searchFocused && !searchSelectedAll ? "_" : ""));
        ComFont.medium().drawString(truncate(shown, 16), searchX + 13.5f, y + 3.4f, 6.8f, searchText.isEmpty() ? 0xFF8C95A5 : 0xFFFFFFFF);
    }

    private static void drawRow(SettingRow row, float x, float y, float w, float h, int mx, int my, boolean inClip, long now) {
        if (row.type == RowType.SECTION) {
            ComFont.bold().drawString(row.label, x + 1.0f, y + 2.5f, 6.4f, 0xFFA2AAB8);
            ComGL.drawRect(x + 1.0f, y + h - 1.5f, w - 2.0f, 0.5f, 0x1CFFFFFF);
            return;
        }

        if (row.type == RowType.TOGGLE_PAIR) {
            float colGap = 8.0f;
            float colW = (w - colGap) * 0.5f;
            drawMiniToggle(x + 1.0f, y + 2.0f, row.label, row.boolGet.get(), inClip && hit(mx, my, x + 1.0f, y + 1.0f, colW, h - 1.0f), colW);
            if (row.rightLabel != null) {
                float rx = x + colW + colGap;
                drawMiniToggle(rx, y + 2.0f, row.rightLabel, row.rightBoolGet.get(), inClip && hit(mx, my, rx, y + 1.0f, colW, h - 1.0f), colW);
            }
            return;
        }

        if (row.type == RowType.TOGGLE_APPLY) {
            boolean hoverTog = inClip && hit(mx, my, x + 1.0f, y + 1.0f, w - APPLY_W - 10.0f, h - 1.0f);
            drawMiniToggle(x + 1.0f, y + 2.0f, row.label, row.boolGet.get(), hoverTog, w - APPLY_W - 8.0f);
            drawApplyButton(x + w - APPLY_W, y + 2.0f, row.id, mx, my, inClip, now);
            return;
        }

        if (row.type == RowType.SLIDER) {
            boolean showReset = row.hasReset && isSliderModified(row);
            float rightReserve = row.applyToAll ? (APPLY_W + 6.0f) : (showReset ? 14.0f : 0.0f);
            float labelW = 94.0f;
            float valueW = 26.0f;
            float trackX = x + labelW + valueW;
            float trackW = Math.max(48.0f, w - labelW - valueW - rightReserve - 2.0f);
            float trackY = y + 6.5f;

            float rawVal = row.isFloat ? row.floatGet.get() : row.intGet.get();
            float norm = clamp((rawVal - row.min) / (row.max - row.min), 0.0f, 1.0f);
            if (row.id.equals(activeSliderId)) {
                norm = clamp((mx - trackX) / trackW, 0.0f, 1.0f);
                float next = row.min + norm * (row.max - row.min);
                if (row.isFloat) {
                    float snapped = Math.round(next * 20.0f) / 20.0f;
                    row.floatSet.set(snapped);
                    rawVal = snapped;
                } else {
                    int snapped = Math.round(next);
                    row.intSet.set(snapped);
                    rawVal = snapped;
                }
                norm = clamp((rawVal - row.min) / (row.max - row.min), 0.0f, 1.0f);
            }

            ComFont.medium().drawString(row.label, x + 1.0f, y + 3.2f, 6.9f, 0xFFE3E8F0);
            String valText = row.isFloat ? String.format("%.2f", rawVal) : String.valueOf((int) rawVal);
            ComFont.medium().drawRightString(valText, x + labelW + valueW - 5.0f, y + 3.6f, 6.4f, 0xFFB7C0CE);

            ComGL.drawRoundedRect(trackX, trackY, trackW, 2.2f, 1.1f, 0xFF1A1D22);
            if (norm > 0.0f) {
                ComGL.drawRoundedRect(trackX, trackY, trackW * norm, 2.2f, 1.1f, ComConstants.COLOR_ACCENT);
            }
            float knobX = trackX + trackW * norm;
            ComGL.drawRoundedRect(knobX - 3.0f, trackY - 1.9f, 6.0f, 6.0f, 3.0f, ComConstants.COLOR_ACCENT);

            if (row.applyToAll) {
                drawApplyButton(x + w - APPLY_W, y + 2.0f, row.id, mx, my, inClip, now);
            } else if (showReset) {
                float rx = x + w - 6.0f;
                float ry = y + h * 0.5f;
                boolean hoverReset = inClip && hit(mx, my, rx - 5.5f, ry - 5.5f, 11.0f, 11.0f);
                ComGL.drawResetIcon(rx, ry, 3.6f, hoverReset ? 0xFFFFFFFF : 0xFFB0B8C5);
            }
            return;
        }

        if (row.type == RowType.SELECTOR) {
            boolean showReset = row.hasReset && isSelectorModified(row);
            float rightReserve = showReset ? 14.0f : 0.0f;
            float selW = 104.0f;
            float selX = x + w - selW - rightReserve;
            ComFont.medium().drawString(row.label, x + 1.0f, y + 3.2f, 6.9f, 0xFFE3E8F0);

            boolean hoverLeft = inClip && hit(mx, my, selX, y + 1.5f, 14.0f, 12.0f);
            boolean hoverRight = inClip && hit(mx, my, selX + selW - 14.0f, y + 1.5f, 14.0f, 12.0f);
            ComGL.drawChevron(selX + 6.0f, y + 7.5f, 2.6f, false, hoverLeft ? 0xFFFFFFFF : 0xFFB8C0CE);
            ComGL.drawChevron(selX + selW - 6.0f, y + 7.5f, 2.6f, true, hoverRight ? 0xFFFFFFFF : 0xFFB8C0CE);
            ComFont.medium().drawCenteredString(row.strGet.get(), selX + selW * 0.5f, y + 3.6f, 6.6f, 0xFFFFFFFF);

            if (showReset) {
                float rx = x + w - 6.0f;
                float ry = y + h * 0.5f;
                boolean hoverReset = inClip && hit(mx, my, rx - 5.5f, ry - 5.5f, 11.0f, 11.0f);
                ComGL.drawResetIcon(rx, ry, 3.6f, hoverReset ? 0xFFFFFFFF : 0xFFB0B8C5);
            }
            return;
        }

        if (row.type == RowType.KEYBIND) {
            float btnW = 78.0f;
            float btnX = x + w - btnW;
            boolean capturing = row.id.equals(capturingKeyId);
            boolean hover = !row.disabled && inClip && hit(mx, my, btnX, y + 1.5f, btnW, 12.0f);
            int labelCol = row.disabled ? 0x77B8C0CE : 0xFFE3E8F0;
            String label = row.disabled ? (row.label + " (Soon)") : row.label;
            ComFont.medium().drawString(label, x + 1.0f, y + 3.2f, 6.9f, labelCol);

            int bg = row.disabled ? 0x4522262C : (capturing ? 0xFF3E5273 : (hover ? 0xFF474E5A : 0xCC2C313A));
            int border = capturing ? ComConstants.COLOR_ACCENT : (row.disabled ? 0x18FFFFFF : 0x36FFFFFF);
            int fg = row.disabled ? 0x66A8B0BE : 0xFFFFFFFF;
            ComGL.drawRoundedRect(btnX, y + 1.5f, btnW, 12.0f, 2.5f, bg);
            ComGL.drawRoundedOutline(btnX, y + 1.5f, btnW, 12.0f, 2.5f, 0.7f, border);
            String val = capturing ? "PRESS..." : row.strGet.get();
            ComFont.medium().drawCenteredString(val, btnX + btnW * 0.5f, y + 4.1f, 6.3f, fg);
            return;
        }

        if (row.type == RowType.COLOR) {
            ComFont.medium().drawString(row.label, x + 1.0f, y + 3.2f, 6.9f, 0xFFE3E8F0);
            float hexW = 60.0f;
            float swatchS = 10.0f;
            float applyX = x + w - APPLY_W;
            float hexX = applyX - hexW - 6.0f;
            float swatchX = hexX - swatchS - 4.0f;
            boolean editing = row.id.equals(editingColorId);

            int parsed = parseColorArgb(editing ? colorBuffer : row.strGet.get(), 0xFFFFFFFF);
            ComGL.drawRoundedRect(swatchX, y + 2.5f, swatchS, swatchS, 2.0f, 0xFF1A1D22);
            ComGL.drawRoundedRect(swatchX + 0.5f, y + 3.0f, swatchS - 1.0f, swatchS - 1.0f, 1.5f, parsed);
            ComGL.drawRoundedOutline(swatchX, y + 2.5f, swatchS, swatchS, 2.0f, 0.6f, 0x55FFFFFF);

            boolean hoverHex = inClip && hit(mx, my, hexX, y + 1.5f, hexW, 12.0f);
            ComGL.drawRoundedRect(hexX, y + 1.5f, hexW, 12.0f, 2.5f, editing ? 0xFF282D35 : (hoverHex ? 0xB82D323B : 0x881E2228));
            ComGL.drawRoundedOutline(hexX, y + 1.5f, hexW, 12.0f, 2.5f, 0.7f, editing ? ComConstants.COLOR_ACCENT : 0x26FFFFFF);
            if (colorSelectedAll && editing && !colorBuffer.isEmpty()) {
                float selW = Math.min(hexW - 6.0f, ComFont.medium().getWidth(colorBuffer, 6.3f) + 2.0f);
                ComGL.drawRoundedRect(hexX + 3.0f, y + 2.8f, selW, 9.4f, 1.2f, 0x70759EE5);
            }
            String shown = editing ? (colorBuffer + (colorSelectedAll ? "" : "_")) : row.strGet.get();
            ComFont.medium().drawString(shown, hexX + 4.0f, y + 4.0f, 6.3f, editing ? 0xFFFFFFFF : 0xFFC5CCD8);

            drawApplyButton(applyX, y + 2.0f, row.id, mx, my, inClip, now);
        }
    }

    private static void drawMiniToggle(float x, float y, String label, boolean on, boolean hover, float maxW) {
        int pillBg = on
            ? (hover ? 0xFF4AD07F : ComConstants.COLOR_ENABLED)
            : (hover ? 0xFFDE4E68 : ComConstants.COLOR_DISABLED);
        ComGL.drawRoundedRect(x, y, TOGGLE_W, TOGGLE_H, 2.5f, 0xFF2B3038);
        float knobW = 18.0f;
        float knobX = on ? x : x + (TOGGLE_W - knobW);
        ComGL.drawRoundedRect(knobX, y, knobW, TOGGLE_H, 2.5f, pillBg);
        ComFont.bold().drawCenteredString(on ? "ON" : "OFF", knobX + knobW * 0.5f, y + 2.2f, 5.8f, 0xFFFFFFFF);
        int textMax = Math.max(12, (int) ((maxW - TOGGLE_W - 6.0f) / 3.1f));
        ComFont.medium().drawString(truncate(label, textMax), x + TOGGLE_W + 5.0f, y + 1.6f, 6.8f, hover ? 0xFFFFFFFF : 0xFFE3E8F0);
    }

    private static void drawApplyButton(float x, float y, String id, int mx, int my, boolean inClip, long now) {
        boolean flashed = id.equals(appliedFlashId) && now < appliedFlashUntil;
        boolean hover = inClip && hit(mx, my, x, y, APPLY_W, APPLY_H);
        int bg = flashed ? ComConstants.COLOR_ENABLED : (hover ? 0xFF4F5764 : 0xCC353B44);
        int border = flashed ? 0x60FFFFFF : 0x30FFFFFF;
        ComGL.drawRoundedRect(x, y, APPLY_W, APPLY_H, 2.5f, bg);
        ComGL.drawRoundedOutline(x, y, APPLY_W, APPLY_H, 2.5f, 0.7f, border);
        ComFont.bold().drawCenteredString(flashed ? "APPLIED" : "APPLY TO ALL", x + APPLY_W * 0.5f, y + 2.5f, 5.4f, 0xFFFFFFFF);
    }

    private static boolean clickRow(SettingRow row, float x, float y, float w, float h, int mx, int my) {
        if (row.type == RowType.SECTION) {
            return false;
        }

        if (row.type == RowType.TOGGLE_PAIR) {
            float colGap = 8.0f;
            float colW = (w - colGap) * 0.5f;
            if (hit(mx, my, x + 1.0f, y, colW, h)) {
                row.boolSet.set(!row.boolGet.get());
                return true;
            }
            if (row.rightLabel != null) {
                float rx = x + colW + colGap;
                if (hit(mx, my, rx, y, colW, h)) {
                    row.rightBoolSet.set(!row.rightBoolGet.get());
                    return true;
                }
            }
            return false;
        }

        if (row.type == RowType.TOGGLE_APPLY) {
            if (hit(mx, my, x + w - APPLY_W, y + 1.0f, APPLY_W, APPLY_H + 2.0f)) {
                flashApplied(row.id);
                return true;
            }
            if (hit(mx, my, x + 1.0f, y, w - APPLY_W - 8.0f, h)) {
                row.boolSet.set(!row.boolGet.get());
                return true;
            }
            return false;
        }

        if (row.type == RowType.SLIDER) {
            boolean showReset = row.hasReset && isSliderModified(row);
            if (row.applyToAll && hit(mx, my, x + w - APPLY_W, y + 1.0f, APPLY_W, APPLY_H + 2.0f)) {
                flashApplied(row.id);
                return true;
            }
            if (showReset) {
                float rx = x + w - 6.0f;
                float ry = y + h * 0.5f;
                if (hit(mx, my, rx - 5.5f, ry - 5.5f, 11.0f, 11.0f)) {
                    if (row.isFloat) {
                        row.floatSet.set(row.defaultFloat);
                    } else {
                        row.intSet.set(row.defaultInt);
                    }
                    return true;
                }
            }
            float rightReserve = row.applyToAll ? (APPLY_W + 6.0f) : (showReset ? 14.0f : 0.0f);
            float labelW = 94.0f;
            float valueW = 26.0f;
            float trackX = x + labelW + valueW;
            float trackW = Math.max(48.0f, w - labelW - valueW - rightReserve - 2.0f);
            if (hit(mx, my, trackX - 4.0f, y, trackW + 8.0f, h)) {
                activeSliderId = row.id;
                float norm = clamp((mx - trackX) / trackW, 0.0f, 1.0f);
                float next = row.min + norm * (row.max - row.min);
                if (row.isFloat) {
                    row.floatSet.set(Math.round(next * 20.0f) / 20.0f);
                } else {
                    row.intSet.set(Math.round(next));
                }
                return true;
            }
            return false;
        }

        if (row.type == RowType.SELECTOR) {
            boolean showReset = row.hasReset && isSelectorModified(row);
            if (showReset) {
                float rx = x + w - 6.0f;
                float ry = y + h * 0.5f;
                if (hit(mx, my, rx - 5.5f, ry - 5.5f, 11.0f, 11.0f)) {
                    row.strSet.set(row.defaultStr);
                    return true;
                }
            }
            float rightReserve = showReset ? 14.0f : 0.0f;
            float selW = 104.0f;
            float selX = x + w - selW - rightReserve;
            if (hit(mx, my, selX, y, selW * 0.5f, h)) {
                cycleOption(row.options, row.strGet, row.strSet, -1);
                return true;
            }
            if (hit(mx, my, selX + selW * 0.5f, y, selW * 0.5f, h)) {
                cycleOption(row.options, row.strGet, row.strSet, 1);
                return true;
            }
            return false;
        }

        if (row.type == RowType.KEYBIND) {
            if (row.disabled) {
                return false;
            }
            float btnW = 78.0f;
            float btnX = x + w - btnW;
            if (hit(mx, my, btnX, y, btnW, h)) {
                capturingKeyId = row.id.equals(capturingKeyId) ? null : row.id;
                editingColorId = null;
                searchFocused = false;
                return true;
            }
            return false;
        }

        if (row.type == RowType.COLOR) {
            float hexW = 60.0f;
            float applyX = x + w - APPLY_W;
            float hexX = applyX - hexW - 6.0f;
            if (hit(mx, my, applyX, y + 1.0f, APPLY_W, APPLY_H + 2.0f)) {
                flashApplied(row.id);
                return true;
            }
            if (hit(mx, my, hexX, y, hexW, h)) {
                editingColorId = row.id;
                colorBuffer = row.strGet.get();
                capturingKeyId = null;
                searchFocused = false;
                return true;
            }
            return false;
        }

        return false;
    }

    private static boolean isSliderModified(SettingRow row) {
        if (row.isFloat) {
            return Math.abs(row.floatGet.get() - row.defaultFloat) > 0.001f;
        }
        return row.intGet.get() != row.defaultInt;
    }

    private static boolean isSelectorModified(SettingRow row) {
        String cur = row.strGet.get();
        return row.defaultStr != null && (cur == null || !row.defaultStr.equalsIgnoreCase(cur));
    }

    private static void flashApplied(String id) {
        ComSettings s = ComRuntime.getProfiles().getActiveProfile().settings;
        dev.elistrr.com.config.ModuleConfigs mc = ComRuntime.getModuleConfigs();
        dev.elistrr.com.config.ModuleConfigs.HudStyleConfig[] styles = {
            mc.fps.style,
            mc.cps.style,
            mc.toggleSprintSneak.style,
            mc.armorStatus.style,
            mc.coordinates.style,
            mc.dayCounter.style,
            mc.potionEffects.style,
            mc.directionHud.style,
            mc.ping.style,
            mc.itemCounter.style,
            mc.potionCounter.style,
            mc.clock.style,
            mc.memoryUsage.style,
            mc.comboCounter.style,
            mc.reachDisplay.style,
            mc.serverAddress.style,
            mc.saturation.style
        };
        for (dev.elistrr.com.config.ModuleConfigs.HudStyleConfig st : styles) {
            if ("globalTextColor".equals(id)) {
                st.textColor = s.globalTextColor;
            } else if ("globalBorderColor".equals(id)) {
                st.borderColor = s.globalBorderColor;
            } else if ("globalBracketColor".equals(id)) {
                st.bracketColor = s.globalBracketColor;
            } else if ("globalBackgroundColor".equals(id)) {
                st.bgColor = s.globalBackgroundColor;
            } else if ("globalBackgroundHeight".equals(id)) {
                st.bgHeight = s.globalBackgroundHeight;
            } else if ("globalBackgroundWidth".equals(id)) {
                st.bgWidth = s.globalBackgroundWidth;
            } else if ("globalBorderThickness".equals(id)) {
                st.borderThickness = s.globalBorderThickness;
            } else if ("globalShowBackground".equals(id)) {
                st.showBackground = s.globalShowBackground;
            } else if ("globalShowBrackets".equals(id)) {
                st.showBrackets = s.globalShowBrackets;
            } else if ("globalBorder".equals(id)) {
                st.border = s.globalBorder;
            } else if ("globalRoundedCorners".equals(id)) {
                st.roundedCorners = s.globalRoundedCorners;
            } else if ("globalTextShadow".equals(id)) {
                st.textShadow = s.globalTextShadow;
            }
        }
        if ("globalBackgroundColor".equals(id)) {
            mc.scoreboard.backgroundColor = s.globalBackgroundColor;
            mc.scoreboard.headerColor = s.globalBackgroundColor;
        } else if ("globalBorderColor".equals(id)) {
            mc.scoreboard.borderColor = s.globalBorderColor;
        } else if ("globalBorderThickness".equals(id)) {
            mc.scoreboard.borderThickness = s.globalBorderThickness;
        } else if ("globalBorder".equals(id)) {
            mc.scoreboard.border = s.globalBorder;
        } else if ("globalRoundedCorners".equals(id)) {
            mc.scoreboard.roundedCorners = s.globalRoundedCorners;
        } else if ("globalTextShadow".equals(id)) {
            mc.scoreboard.textShadow = s.globalTextShadow;
        }
        ComRuntime.getProfiles().saveDefaultStore();
        dev.elistrr.com.ComDebug.log("settings APPLY TO ALL -> " + id);
        appliedFlashId = id;
        appliedFlashUntil = System.currentTimeMillis() + 1200L;
    }

    private static void cycleOption(String[] options, StringGetter getter, StringSetter setter, int delta) {
        String current = getter.get();
        int idx = 0;
        for (int i = 0; i < options.length; i++) {
            if (options[i].equalsIgnoreCase(current)) {
                idx = i;
                break;
            }
        }
        int next = (idx + delta + options.length) % options.length;
        setter.set(options[next]);
    }

    private static void commitColorEdit(ComSettings s) {
        if (editingColorId == null) {
            return;
        }
        String trimmed = colorBuffer.trim();
        if (!trimmed.startsWith("#")) {
            trimmed = "#" + trimmed;
        }
        String hex = trimmed.substring(1);
        if (hex.length() == 6 || hex.length() == 8) {
            String normalized = "#" + hex.toLowerCase();
            if ("globalTextColor".equals(editingColorId)) {
                s.globalTextColor = normalized;
            } else if ("globalBorderColor".equals(editingColorId)) {
                s.globalBorderColor = normalized;
            } else if ("globalBracketColor".equals(editingColorId)) {
                s.globalBracketColor = normalized;
            } else if ("globalBackgroundColor".equals(editingColorId)) {
                s.globalBackgroundColor = normalized;
            }
        }
        editingColorId = null;
        colorBuffer = "";
        ComRuntime.getProfiles().saveDefaultStore();
    }

    private static void setKeybindValue(ComSettings s, String id, String keyName) {
        if ("cycleModProfilesKey".equals(id)) {
            s.cycleModProfilesKey = keyName;
        } else if ("keyModMenu".equals(id)) {
            s.keyModMenu = keyName;
        } else if ("keyDropStack".equals(id)) {
            s.keyDropStack = keyName;
        } else if ("keyToggleAllNametags".equals(id)) {
            s.keyToggleAllNametags = keyName;
        } else if ("keyWaypointMenu".equals(id)) {
            ComRuntime.getModuleConfigs().waypoints.keyMenu = keyName;
        } else if ("keyCreateWaypoint".equals(id)) {
            ComRuntime.getModuleConfigs().waypoints.keyCreate = keyName;
        } else if ("keyQuickCreateWaypoint".equals(id)) {
            ComRuntime.getModuleConfigs().waypoints.keyQuickCreate = keyName;
        }
    }

    private static void updateMomentum(ComSettings s) {
        long now = System.currentTimeMillis();
        if (lastFrameMs == 0L) {
            lastFrameMs = now;
            return;
        }
        float dt = Math.min(0.05f, (now - lastFrameMs) / 1000.0f);
        lastFrameMs = now;
        if (!s.momentumScrolling) {
            scrollVel = 0.0f;
            return;
        }
        if (Math.abs(scrollVel) > 0.5f) {
            scrollY = clamp(scrollY + scrollVel * dt, 0.0f, maxScrollY);
            scrollVel *= (float) Math.pow(0.002f, dt);
        } else {
            scrollVel = 0.0f;
        }
    }

    private static List<SettingRow> buildFilteredRows(ComSettings s) {
        List<SettingRow> all = buildRows(s);
        String q = searchText.trim().toLowerCase();
        if (q.isEmpty()) {
            return all;
        }
        List<SettingRow> out = new ArrayList<SettingRow>();
        SettingRow pendingSection = null;
        for (SettingRow row : all) {
            if (row.type == RowType.SECTION) {
                pendingSection = row;
                continue;
            }
            boolean matchLeft = row.label != null && row.label.toLowerCase().contains(q);
            boolean matchRight = row.rightLabel != null && row.rightLabel.toLowerCase().contains(q);
            if (matchLeft || matchRight) {
                if (pendingSection != null) {
                    out.add(pendingSection);
                    pendingSection = null;
                }
                out.add(row);
            }
        }
        return out;
    }

    private static List<SettingRow> buildRows(final ComSettings s) {
        List<SettingRow> r = new ArrayList<SettingRow>();
        if (activeSubTab == SubTab.GENERAL) {
            r.add(SettingRow.section("GENERAL"));
            r.add(SettingRow.togglePair(
                "Borderless Fullscreen", new BoolGetter() { public boolean get() { return s.borderlessFullscreen; } }, new BoolSetter() { public void set(boolean v) { if (s.borderlessFullscreen != v) { s.borderlessFullscreen = v; ComRuntime.requestFullscreenRefresh(); } } },
                "Raw Mouse Input", new BoolGetter() { public boolean get() { return s.rawMouseInput; } }, new BoolSetter() { public void set(boolean v) { s.rawMouseInput = v; } }
            ));
            r.add(SettingRow.togglePair(
                "Smart Disconnect", new BoolGetter() { public boolean get() { return s.smartDisconnect; } }, new BoolSetter() { public void set(boolean v) { s.smartDisconnect = v; } },
                "Auto Reconnect", new BoolGetter() { public boolean get() { return s.autoReconnect; } }, new BoolSetter() { public void set(boolean v) { s.autoReconnect = v; } }
            ));
            r.add(SettingRow.togglePair(
                "Drag to Reorder Servers", new BoolGetter() { public boolean get() { return s.dragToReorderServers; } }, new BoolSetter() { public void set(boolean v) { s.dragToReorderServers = v; } },
                "Modern Keybind Handling", new BoolGetter() { public boolean get() { return s.modernKeybindHandling; } }, new BoolSetter() { public void set(boolean v) { s.modernKeybindHandling = v; } }
            ));
            r.add(SettingRow.togglePair(
                "Keep Inventory Centered", new BoolGetter() { public boolean get() { return s.keepInventoryCentered; } }, new BoolSetter() { public void set(boolean v) { s.keepInventoryCentered = v; } },
                "Disable Hotbar Scrolling", new BoolGetter() { public boolean get() { return s.disableHotbarScrolling; } }, new BoolSetter() { public void set(boolean v) { s.disableHotbarScrolling = v; } }
            ));
            r.add(SettingRow.intSlider("comSoundsVolume", "Com Sounds Volume", 0, 100, false, 100, false,
                new IntGetter() { public int get() { return s.comSoundsVolume; } },
                new IntSetter() { public void set(int v) { s.comSoundsVolume = v; } }
            ));

            r.add(SettingRow.section("HUD OPTIONS"));
            r.add(SettingRow.togglePair(
                "Show HUD in F3", new BoolGetter() { public boolean get() { return s.showHudInF3; } }, new BoolSetter() { public void set(boolean v) { s.showHudInF3 = v; } },
                "Square Connected HUD Corners", new BoolGetter() { public boolean get() { return s.squareConnectedHudCorners; } }, new BoolSetter() { public void set(boolean v) { s.squareConnectedHudCorners = v; } }
            ));
            r.add(SettingRow.toggleSingle(
                "Show Crosshair in Third Person", new BoolGetter() { public boolean get() { return s.showCrosshairInThirdPerson; } }, new BoolSetter() { public void set(boolean v) { s.showCrosshairInThirdPerson = v; } }
            ));
            r.add(SettingRow.selector("guiScaleMode", "Use Minecraft GUI Scale", GUI_SCALE_OPTIONS, false, "Auto",
                new StringGetter() { public String get() { return s.guiScaleMode; } },
                new StringSetter() { public void set(String v) { s.guiScaleMode = v; } }
            ));

            r.add(SettingRow.section("NOTIFICATION OPTIONS"));
            r.add(SettingRow.toggleSingle(
                "Show Achievements", new BoolGetter() { public boolean get() { return s.showAchievements; } }, new BoolSetter() { public void set(boolean v) { s.showAchievements = v; } }
            ));
            r.add(SettingRow.selector("notificationsPosition", "Notifications Position", NOTIF_POS_OPTIONS, false, "Top Right",
                new StringGetter() { public String get() { return s.notificationsPosition; } },
                new StringSetter() { public void set(String v) { s.notificationsPosition = v; } }
            ));

            r.add(SettingRow.section("REMINDERS"));
            r.add(SettingRow.toggleSingle(
                "Mod Toggle Notification", new BoolGetter() { public boolean get() { return s.modToggleNotification; } }, new BoolSetter() { public void set(boolean v) { s.modToggleNotification = v; } }
            ));
            r.add(SettingRow.togglePair(
                "Server Notifications", new BoolGetter() { public boolean get() { return s.serverNotifications; } }, new BoolSetter() { public void set(boolean v) { s.serverNotifications = v; } },
                "High Polling Rate Warning", new BoolGetter() { public boolean get() { return s.highPollingRateWarning; } }, new BoolSetter() { public void set(boolean v) { s.highPollingRateWarning = v; } }
            ));
            if (dev.elistrr.com.module.runtime.Mc.V18) {
                r.add(SettingRow.togglePair(
                    "Reduced Debug Info Warning", new BoolGetter() { public boolean get() { return s.reducedDebugInfoWarning; } }, new BoolSetter() { public void set(boolean v) { s.reducedDebugInfoWarning = v; } },
                    "Fullbright Warning", new BoolGetter() { public boolean get() { return s.fullBrightLightingWarning; } }, new BoolSetter() { public void set(boolean v) { s.fullBrightLightingWarning = v; } }
                ));
            } else {
                r.add(SettingRow.toggleSingle(
                    "Fullbright Warning", new BoolGetter() { public boolean get() { return s.fullBrightLightingWarning; } }, new BoolSetter() { public void set(boolean v) { s.fullBrightLightingWarning = v; } }
                ));
            }
            r.add(SettingRow.toggleSingle(
                "Fullbright Mod Auto-Disable Notice", new BoolGetter() { public boolean get() { return s.lightingModAutoDisableNotice; } }, new BoolSetter() { public void set(boolean v) { s.lightingModAutoDisableNotice = v; } }
            ));

            r.add(SettingRow.section("RESOURCE PACK OPTIONS"));
            r.add(SettingRow.togglePair(
                "Transparent Background", new BoolGetter() { public boolean get() { return s.resourcePackTransparentBg; } }, new BoolSetter() { public void set(boolean v) { s.resourcePackTransparentBg = v; } },
                "Pack Previews", new BoolGetter() { public boolean get() { return s.resourcePackPreviews; } }, new BoolSetter() { public void set(boolean v) { s.resourcePackPreviews = v; } }
            ));

            r.add(SettingRow.section("MOD OPTIONS"));
            r.add(SettingRow.toggleSingle(
                "Search Mods by Options", new BoolGetter() { public boolean get() { return s.searchModsByOptions; } }, new BoolSetter() { public void set(boolean v) { s.searchModsByOptions = v; } }
            ));
            r.add(SettingRow.keybind("cycleModProfilesKey", "Cycle Mod Profiles Key", false,
                new StringGetter() { public String get() { return s.cycleModProfilesKey; } }
            ));

            r.add(SettingRow.section("INTERFACE"));
            r.add(SettingRow.toggleSingle(
                "UI Transparency", new BoolGetter() { public boolean get() { return s.uiTransparency; } }, new BoolSetter() { public void set(boolean v) { s.uiTransparency = v; } }
            ));
            r.add(SettingRow.intSlider("scrollingSpeed", "Scrolling speed", 25, 300, false, 100, false,
                new IntGetter() { public int get() { return s.scrollingSpeed; } },
                new IntSetter() { public void set(int v) { s.scrollingSpeed = v; } }
            ));
            r.add(SettingRow.togglePair(
                "Momentum scrolling", new BoolGetter() { public boolean get() { return s.momentumScrolling; } }, new BoolSetter() { public void set(boolean v) { s.momentumScrolling = v; } },
                "Show Accessibility Cursors", new BoolGetter() { public boolean get() { return s.showAccessibilityCursors; } }, new BoolSetter() { public void set(boolean v) { s.showAccessibilityCursors = v; } }
            ));

            r.add(SettingRow.section("GLOBAL COLOR"));
            r.add(SettingRow.color("globalTextColor", "Text Color", new StringGetter() { public String get() { return s.globalTextColor; } }));
            r.add(SettingRow.color("globalBorderColor", "Border Color", new StringGetter() { public String get() { return s.globalBorderColor; } }));
            r.add(SettingRow.color("globalBracketColor", "Bracket Color", new StringGetter() { public String get() { return s.globalBracketColor; } }));
            r.add(SettingRow.color("globalBackgroundColor", "Background Color", new StringGetter() { public String get() { return s.globalBackgroundColor; } }));

            r.add(SettingRow.section("GLOBAL BACKGROUND"));
            r.add(SettingRow.intSlider("globalBackgroundHeight", "Background Height", 8, 40, false, 18, true,
                new IntGetter() { public int get() { return s.globalBackgroundHeight; } },
                new IntSetter() { public void set(int v) { s.globalBackgroundHeight = v; } }
            ));
            r.add(SettingRow.intSlider("globalBackgroundWidth", "Background Width", 20, 120, false, 56, true,
                new IntGetter() { public int get() { return s.globalBackgroundWidth; } },
                new IntSetter() { public void set(int v) { s.globalBackgroundWidth = v; } }
            ));
            r.add(SettingRow.floatSlider("globalBorderThickness", "Border Thickness", 0.0f, 3.0f, false, 0.5f, true,
                new FloatGetter() { public float get() { return s.globalBorderThickness; } },
                new FloatSetter() { public void set(float v) { s.globalBorderThickness = v; } }
            ));

            r.add(SettingRow.section("GLOBAL TOGGLE"));
            r.add(SettingRow.toggleApply("globalShowBackground", "Show Background",
                new BoolGetter() { public boolean get() { return s.globalShowBackground; } },
                new BoolSetter() { public void set(boolean v) { s.globalShowBackground = v; } }
            ));
            r.add(SettingRow.toggleApply("globalShowBrackets", "Show Brackets",
                new BoolGetter() { public boolean get() { return s.globalShowBrackets; } },
                new BoolSetter() { public void set(boolean v) { s.globalShowBrackets = v; } }
            ));
            r.add(SettingRow.toggleApply("globalBorder", "Border",
                new BoolGetter() { public boolean get() { return s.globalBorder; } },
                new BoolSetter() { public void set(boolean v) { s.globalBorder = v; } }
            ));
            r.add(SettingRow.toggleApply("globalRoundedCorners", "Rounded Corners",
                new BoolGetter() { public boolean get() { return s.globalRoundedCorners; } },
                new BoolSetter() { public void set(boolean v) { s.globalRoundedCorners = v; } }
            ));
            r.add(SettingRow.toggleApply("globalTextShadow", "Text Shadow",
                new BoolGetter() { public boolean get() { return s.globalTextShadow; } },
                new BoolSetter() { public void set(boolean v) { s.globalTextShadow = v; } }
            ));

            r.add(SettingRow.section("SERVER SAFETY SETTINGS"));
            r.add(SettingRow.toggleSingle(
                "Verify Transfer Requests", new BoolGetter() { public boolean get() { return s.verifyTransferRequests; } }, new BoolSetter() { public void set(boolean v) { s.verifyTransferRequests = v; } }
            ));
        } else if (activeSubTab == SubTab.PERFORMANCE) {
            r.add(SettingRow.section("ENGINE"));
            if (dev.elistrr.com.module.runtime.Mc.V18) {
                r.add(SettingRow.toggleSingle(
                    "Render Regions", new BoolGetter() { public boolean get() { return s.renderRegions; } }, new BoolSetter() { public void set(boolean v) { s.renderRegions = v; } }
                ));
            }
            r.add(SettingRow.selector("lazyChunkLoading", "Lazy Chunk Loading", LAZY_CHUNK_OPTIONS, true, "Off (Vanilla)",
                new StringGetter() { public String get() { return s.lazyChunkLoading; } },
                new StringSetter() { public void set(String v) { s.lazyChunkLoading = v; } }
            ));
            r.add(SettingRow.togglePair(
                "HUD Caching", new BoolGetter() { public boolean get() { return s.hudCaching; } }, new BoolSetter() { public void set(boolean v) { s.hudCaching = v; } },
                "Limit Unfocused FPS", new BoolGetter() { public boolean get() { return s.limitUnfocusedFps; } }, new BoolSetter() { public void set(boolean v) { s.limitUnfocusedFps = v; } }
            ));
            r.add(SettingRow.intSlider("maxUnfocusedFps", "Max Unfocused FPS", 5, 120, true, 25, false,
                new IntGetter() { public int get() { return s.maxUnfocusedFps; } },
                new IntSetter() { public void set(int v) { s.maxUnfocusedFps = v; } }
            ));
            r.add(SettingRow.toggleSingle(
                "Limit Menu FPS", new BoolGetter() { public boolean get() { return s.limitMenuFps; } }, new BoolSetter() { public void set(boolean v) { s.limitMenuFps = v; } }
            ));
            r.add(SettingRow.intSlider("maxMenuFps", "Max Menu FPS", 15, 240, false, 120, false,
                new IntGetter() { public int get() { return s.maxMenuFps; } },
                new IntSetter() { public void set(int v) { s.maxMenuFps = v; } }
            ));
            r.add(SettingRow.togglePair(
                "Use Particle Physics", new BoolGetter() { public boolean get() { return s.useParticlePhysics; } }, new BoolSetter() { public void set(boolean v) { s.useParticlePhysics = v; } },
                "Fix F3 Allocation Rate Tracker", new BoolGetter() { public boolean get() { return s.fixF3AllocationRateTracker; } }, new BoolSetter() { public void set(boolean v) { s.fixF3AllocationRateTracker = v; } }
            ));

            r.add(SettingRow.section("ENTITY RENDER OPTIONS"));
            r.add(SettingRow.intSlider("entityDistance", "Entity Distance", 8, 128, false, 48, false,
                new IntGetter() { public int get() { return s.entityDistance; } },
                new IntSetter() { public void set(int v) { s.entityDistance = v; } }
            ));
            r.add(SettingRow.intSlider("tileEntityDistance", "Tile Entity Distance", 8, 128, false, 48, false,
                new IntGetter() { public int get() { return s.tileEntityDistance; } },
                new IntSetter() { public void set(int v) { s.tileEntityDistance = v; } }
            ));
        } else if (activeSubTab == SubTab.CONTROLS) {
            r.add(SettingRow.section("CLIENT KEYS"));
            r.add(SettingRow.keybind("keyModMenu", "Mod Menu", false, new StringGetter() { public String get() { return s.keyModMenu; } }));
            r.add(SettingRow.keybind("keyDropStack", "Drop Stack", false, new StringGetter() { public String get() { return s.keyDropStack; } }));
            r.add(SettingRow.keybind("keyToggleAllNametags", "Toggle All Nametags", false, new StringGetter() { public String get() { return s.keyToggleAllNametags; } }));
            r.add(SettingRow.keybind("keyWaypointMenu", "Waypoint Menu", false, new StringGetter() { public String get() { return ComRuntime.getModuleConfigs().waypoints.keyMenu; } }));
            r.add(SettingRow.keybind("keyCreateWaypoint", "Create Waypoint", false, new StringGetter() { public String get() { return ComRuntime.getModuleConfigs().waypoints.keyCreate; } }));
            r.add(SettingRow.keybind("keyQuickCreateWaypoint", "Quick-Create Waypoint", false, new StringGetter() { public String get() { return ComRuntime.getModuleConfigs().waypoints.keyQuickCreate; } }));
        }
        return r;
    }

    private static float rowHeight(RowType type) {
        return type == RowType.SECTION ? ROW_SECTION_H : ROW_ITEM_H;
    }

    private static float computeTotalHeight(List<SettingRow> rows) {
        float total = 0.0f;
        for (SettingRow row : rows) {
            total += rowHeight(row.type) + ROW_GAP;
        }
        return total;
    }

    static int parseColorArgb(String raw, int fallback) {
        if (raw == null) {
            return fallback;
        }
        String s = raw.trim();
        if (s.startsWith("#")) {
            s = s.substring(1);
        }
        try {
            if (s.length() == 6) {
                return (int) (0xFF000000L | Long.parseLong(s, 16));
            }
            if (s.length() == 8) {
                return (int) Long.parseLong(s, 16);
            }
        } catch (NumberFormatException ignored) {
        }
        return fallback;
    }

    private static boolean isHexChar(char c) {
        return c == '#' || (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
    }

    private static String truncate(String s, int max) {
        if (s == null || s.length() <= max) {
            return s == null ? "" : s;
        }
        return s.substring(0, Math.max(0, max - 2)) + "..";
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static boolean hit(int mx, int my, float x, float y, float w, float h) {
        return ComCursor.hover(mx >= x && mx <= x + w && my >= y && my <= y + h);
    }

    private static final class SettingRow {
        RowType type;
        String id;
        String label;
        String rightLabel;
        BoolGetter boolGet;
        BoolSetter boolSet;
        BoolGetter rightBoolGet;
        BoolSetter rightBoolSet;
        IntGetter intGet;
        IntSetter intSet;
        FloatGetter floatGet;
        FloatSetter floatSet;
        StringGetter strGet;
        StringSetter strSet;
        String[] options;
        float min;
        float max;
        boolean isFloat;
        boolean hasReset;
        boolean applyToAll;
        boolean disabled;
        int defaultInt;
        float defaultFloat;
        String defaultStr;

        static SettingRow section(String title) {
            SettingRow row = new SettingRow();
            row.type = RowType.SECTION;
            row.label = title;
            return row;
        }

        static SettingRow toggleSingle(String label, BoolGetter get, BoolSetter set) {
            SettingRow row = new SettingRow();
            row.type = RowType.TOGGLE_PAIR;
            row.label = label;
            row.boolGet = get;
            row.boolSet = set;
            return row;
        }

        static SettingRow togglePair(String lLabel, BoolGetter lGet, BoolSetter lSet, String rLabel, BoolGetter rGet, BoolSetter rSet) {
            SettingRow row = new SettingRow();
            row.type = RowType.TOGGLE_PAIR;
            row.label = lLabel;
            row.boolGet = lGet;
            row.boolSet = lSet;
            row.rightLabel = rLabel;
            row.rightBoolGet = rGet;
            row.rightBoolSet = rSet;
            return row;
        }

        static SettingRow toggleApply(String id, String label, BoolGetter get, BoolSetter set) {
            SettingRow row = new SettingRow();
            row.type = RowType.TOGGLE_APPLY;
            row.id = id;
            row.label = label;
            row.boolGet = get;
            row.boolSet = set;
            return row;
        }

        static SettingRow intSlider(String id, String label, int min, int max, boolean hasReset, int def, boolean applyToAll, IntGetter get, IntSetter set) {
            SettingRow row = new SettingRow();
            row.type = RowType.SLIDER;
            row.id = id;
            row.label = label;
            row.min = min;
            row.max = max;
            row.isFloat = false;
            row.hasReset = hasReset;
            row.defaultInt = def;
            row.applyToAll = applyToAll;
            row.intGet = get;
            row.intSet = set;
            return row;
        }

        static SettingRow floatSlider(String id, String label, float min, float max, boolean hasReset, float def, boolean applyToAll, FloatGetter get, FloatSetter set) {
            SettingRow row = new SettingRow();
            row.type = RowType.SLIDER;
            row.id = id;
            row.label = label;
            row.min = min;
            row.max = max;
            row.isFloat = true;
            row.hasReset = hasReset;
            row.defaultFloat = def;
            row.applyToAll = applyToAll;
            row.floatGet = get;
            row.floatSet = set;
            return row;
        }

        static SettingRow selector(String id, String label, String[] options, boolean hasReset, String def, StringGetter get, StringSetter set) {
            SettingRow row = new SettingRow();
            row.type = RowType.SELECTOR;
            row.id = id;
            row.label = label;
            row.options = options;
            row.hasReset = hasReset;
            row.defaultStr = def;
            row.strGet = get;
            row.strSet = set;
            return row;
        }

        static SettingRow keybind(String id, String label, boolean disabled, StringGetter get) {
            SettingRow row = new SettingRow();
            row.type = RowType.KEYBIND;
            row.id = id;
            row.label = label;
            row.disabled = disabled;
            row.strGet = get;
            return row;
        }

        static SettingRow color(String id, String label, StringGetter get) {
            SettingRow row = new SettingRow();
            row.type = RowType.COLOR;
            row.id = id;
            row.label = label;
            row.strGet = get;
            return row;
        }
    }
}