package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.hud.HudElement;
import dev.elistrr.com.module.ModuleMeta;
import dev.elistrr.com.module.ModuleRegistry;
import dev.elistrr.com.module.runtime.CrosshairRenderer;
import dev.elistrr.com.module.runtime.HudRenderer;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

public final class ComModuleSettingsRenderer {
    private enum RowType {
        SECTION,
        TOGGLE_SINGLE,
        TOGGLE_PAIR,
        SLIDER,
        COLOR,
        KEYBIND,
        TEXT_INPUT,
        SELECTOR,
        CROSSHAIR_PREVIEW,
        CROSSHAIR_TABS,
        CROSSHAIR_PRESETS,
        CROSSHAIR_GRID,
        NOTE
    }

    private interface BoolGet {
        boolean get();
    }

    private interface BoolSet {
        void set(boolean v);
    }

    private interface IntGet {
        int get();
    }

    private interface IntSet {
        void set(int v);
    }

    private interface FloatGet {
        float get();
    }

    private interface FloatSet {
        void set(float v);
    }

    private interface StrGet {
        String get();
    }

    private interface StrSet {
        void set(String v);
    }

    private static final float TOGGLE_W = 30.0f;
    private static final float TOGGLE_H = 11.0f;
    private static final float ROW_SECTION_H = 12.0f;
    private static final float ROW_ITEM_H = 15.0f;
    private static final float ROW_NOTE_H = 12.0f;
    private static final float ROW_GAP = 1.5f;

    private static String lastModuleId = null;
    private static String searchText = "";
    private static boolean searchFocused = false;
    private static boolean searchSelectedAll = false;

    private static float scrollY = 0.0f;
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
    private static StrSet capturingKeySetter = null;
    private static String editingColorId = null;
    private static String colorBuffer = "";
    private static boolean colorSelectedAll = false;
    private static StrSet editingColorSetter = null;
    private static String editingTextId = null;
    private static String textBuffer = "";
    private static boolean textSelectedAll = false;
    private static StrSet editingTextSetter = null;

    private ComModuleSettingsRenderer() {
    }

    public static void resetFocus() {
        searchFocused = false;
        searchSelectedAll = false;
        activeSliderId = null;
        draggingScrollbar = false;
        capturingKeyId = null;
        capturingKeySetter = null;
        editingColorId = null;
        editingColorSetter = null;
        colorBuffer = "";
        colorSelectedAll = false;
        editingTextId = null;
        editingTextSetter = null;
        textBuffer = "";
        textSelectedAll = false;
        ComColorPicker.close();
    }

    public static boolean isCapturingInput() {
        return searchFocused || capturingKeyId != null || editingColorId != null || editingTextId != null;
    }

    public static boolean isSupported(String id) {
        return "1_7_visuals".equals(id)
            || "fps".equals(id)
            || "cps".equals(id)
            || "toggle_sneak_sprint".equals(id)
            || "zoom".equals(id)
            || "armor_status".equals(id)
            || "key_strokes".equals(id)
            || "coordinates".equals(id)
            || "day_counter".equals(id)
            || "crosshair".equals(id)
            || "potion_effects".equals(id)
            || "direction_hud".equals(id)
            || "hit_color".equals(id)
            || "scoreboard".equals(id)
            || "titles".equals(id)
            || "waypoints".equals(id)
            || "ping".equals(id);
    }

    public static void handleWheel(int wheel) {
        int speed = ComRuntime.getProfiles().getActiveProfile().settings.scrollingSpeed;
        float step = 20.0f * (Math.max(25, speed) / 100.0f);
        scrollY = clamp(scrollY - Math.signum(wheel) * step, 0.0f, maxScrollY);
    }

    public static void render(String moduleId, float px, float py, float pw, float ph, float scaledW, float scaledH, int displayW, int displayH, int mx, int my) {
        if (!moduleId.equals(lastModuleId)) {
            lastModuleId = moduleId;
            scrollY = 0.0f;
            searchText = "";
            resetFocus();
        }
        ModuleMeta meta = ModuleRegistry.findById(moduleId);
        if (meta == null) {
            return;
        }

        boolean hoverBack = hit(mx, my, px, py, 16.0f, 16.0f);
        ComGL.drawRoundedRect(px, py, 16.0f, 16.0f, 8.0f, hoverBack ? 0xFF474E5A : 0x8023272E);
        ComGL.drawBackArrow(px + 8.0f, py + 8.0f, 3.8f, 0xFFFFFFFF);

        String title = meta.getName().toUpperCase();
        ComFont.bold().drawString(title, px + 22.0f, py + 3.0f, 9.2f, 0xFFFFFFFF);

        float rightX = px + pw;
        float resetBtnX = rightX - 14.0f;
        boolean hoverResetMod = hit(mx, my, resetBtnX, py + 1.0f, 14.0f, 14.0f);
        ComGL.drawResetIcon(resetBtnX + 7.0f, py + 8.0f, 3.8f, hoverResetMod ? 0xFFFFFFFF : 0xFFB8C0CE);

        float hudBtnX = resetBtnX;
        boolean hasHud = "fps".equals(moduleId) || "cps".equals(moduleId) || "toggle_sneak_sprint".equals(moduleId)
            || "armor_status".equals(moduleId) || "key_strokes".equals(moduleId) || "coordinates".equals(moduleId) || "day_counter".equals(moduleId)
            || "potion_effects".equals(moduleId) || "direction_hud".equals(moduleId) || "scoreboard".equals(moduleId) || "titles".equals(moduleId)
            || "ping".equals(moduleId);
        if (hasHud) {
            hudBtnX = resetBtnX - 16.0f;
            boolean hoverMove = hit(mx, my, hudBtnX, py + 1.0f, 14.0f, 14.0f);
            ComGL.drawRoundedRect(hudBtnX, py + 1.0f, 14.0f, 14.0f, 2.5f, hoverMove ? 0x55474E5A : 0x00000000);
            drawMoveCrossIcon(hudBtnX + 7.0f, py + 8.0f, 3.8f, hoverMove ? 0xFFFFFFFF : 0xFFD0D6E0);
        }

        float searchW = 84.0f;
        float searchX = hudBtnX - searchW - 4.0f;
        ComGL.drawRoundedRect(searchX, py + 1.0f, searchW, 14.0f, 3.0f, searchFocused ? 0xFF2B3038 : 0xB820242B);
        ComGL.drawRoundedOutline(searchX, py + 1.0f, searchW, 14.0f, 3.0f, 0.7f, searchFocused ? ComConstants.COLOR_ACCENT : 0x2AFFFFFF);
        ComGL.drawSearchIcon(searchX + 7.0f, py + 7.5f, 2.4f, 0xFFB0B8C5);
        if (searchSelectedAll && !searchText.isEmpty()) {
            float selW = Math.min(searchW - 18.0f, ComFont.medium().getWidth(truncate(searchText, 14), 6.6f) + 2.0f);
            ComGL.drawRoundedRect(searchX + 12.5f, py + 3.0f, selW, 9.6f, 1.5f, 0x70759EE5);
        }
        String shown = searchText.isEmpty() ? (searchFocused ? "_" : "search...") : (searchText + (searchFocused && !searchSelectedAll ? "_" : ""));
        ComFont.medium().drawString(truncate(shown, 14), searchX + 13.5f, py + 4.3f, 6.6f, searchText.isEmpty() ? 0xFF8C95A5 : 0xFFFFFFFF);

        float descY = py + 19.0f;
        ComFont.regular().drawString(meta.getDescription(), px + 2.0f, descY, 6.6f, 0xFFAAB3C2);

        float listY = descY + 12.0f;
        float listH = Math.max(20.0f, ph - (listY - py));
        float innerW = pw - 6.0f;

        List<Row> rows = buildFilteredRows(moduleId);
        float totalH = computeTotalHeight(rows);
        maxScrollY = Math.max(0.0f, totalH - listH + 6.0f);
        scrollY = clamp(scrollY, 0.0f, maxScrollY);

        ComGL.enableScissorF(px, listY, pw, listH, scaledW, scaledH, displayW, displayH);

        float curY = listY - scrollY;
        boolean inClip = my >= listY && my <= listY + listH;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            float rh = rowHeight(row.type);
            if (curY + rh >= listY && curY <= listY + listH) {
                drawRow(row, px, curY, innerW, rh, mx, my, inClip);
            }
            curY += rh + ROW_GAP;
        }

        ComGL.disableScissor();

        if (maxScrollY > 1.0f) {
            float barX = px + pw - 3.0f;
            float thumbH = Math.max(18.0f, listH * (listH / (totalH + 6.0f)));
            float travel = Math.max(1.0f, listH - thumbH);
            if (draggingScrollbar) {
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

    public static boolean mouseClicked(String moduleId, float px, float py, float pw, float ph, int mx, int my, int button) {
        if (button == 1) {
            float listY = py + 31.0f;
            float listH = Math.max(20.0f, ph - 31.0f);
            if (!hit(mx, my, px, listY, pw, listH)) return false;
            float innerW = pw - 6.0f;
            List<Row> rows = buildFilteredRows(moduleId);
            float curY = listY - scrollY;
            for (int i = 0; i < rows.size(); i++) {
                Row row = rows.get(i);
                float rh = rowHeight(row.type);
                if (my >= curY && my <= curY + rh && row.type == RowType.CROSSHAIR_GRID) {
                    if (clickCrosshairGrid(row, px, curY, innerW, mx, my, true)) {
                        ComRuntime.getProfiles().saveDefaultStore();
                        return true;
                    }
                }
                curY += rh + ROW_GAP;
            }
            return false;
        }
        if (hit(mx, my, px, py, 16.0f, 16.0f)) {
            commitPendingEdits();
            resetFocus();
            ComGuiState.setView(ComGuiState.View.MODS);
            return true;
        }

        float rightX = px + pw;
        float resetBtnX = rightX - 14.0f;
        if (hit(mx, my, resetBtnX, py + 1.0f, 14.0f, 14.0f)) {
            commitPendingEdits();
            resetModuleDefaults(moduleId);
            ComRuntime.getProfiles().saveDefaultStore();
            ComDebug.log("module " + moduleId + " reset to defaults");
            return true;
        }

        float hudBtnX = resetBtnX;
        boolean hasHud = "fps".equals(moduleId) || "cps".equals(moduleId) || "toggle_sneak_sprint".equals(moduleId)
            || "armor_status".equals(moduleId) || "key_strokes".equals(moduleId) || "coordinates".equals(moduleId) || "day_counter".equals(moduleId)
            || "potion_effects".equals(moduleId) || "direction_hud".equals(moduleId) || "scoreboard".equals(moduleId) || "titles".equals(moduleId)
            || "ping".equals(moduleId);
        if (hasHud) {
            hudBtnX = resetBtnX - 16.0f;
            if (hit(mx, my, hudBtnX, py + 1.0f, 14.0f, 14.0f)) {
                commitPendingEdits();
                resetFocus();
                ComGuiState.setView(ComGuiState.View.HUD_EDITOR);
                return true;
            }
        }

        float searchW = 84.0f;
        float searchX = hudBtnX - searchW - 4.0f;
        if (hit(mx, my, searchX, py + 1.0f, searchW, 14.0f)) {
            commitPendingEdits();
            searchFocused = true;
            searchSelectedAll = false;
            capturingKeyId = null;
            return true;
        }
        searchFocused = false;
        searchSelectedAll = false;

        if (capturingKeyId != null) {
            capturingKeyId = null;
            capturingKeySetter = null;
        }
        commitPendingEdits();

        float listY = py + 31.0f;
        float listH = Math.max(20.0f, ph - 31.0f);
        if (maxScrollY > 1.0f && lastListH > 0.0f && hit(mx, my, lastBarX - 4.0f, lastListY, 10.5f, lastListH)) {
            draggingScrollbar = true;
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
        if (!hit(mx, my, px, listY, pw, listH)) {
            return true;
        }

        float innerW = pw - 6.0f;
        List<Row> rows = buildFilteredRows(moduleId);
        float curY = listY - scrollY;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            float rh = rowHeight(row.type);
            if (my >= curY && my <= curY + rh) {
                if (clickRow(moduleId, row, px, curY, innerW, rh, mx, my)) {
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
        if (crosshairDragButton >= 0) {
            ComRuntime.getProfiles().saveDefaultStore();
        }
        activeSliderId = null;
        draggingScrollbar = false;
        crosshairDragButton = -1;
        lastGridCol = -1;
        lastGridRow = -1;
    }

    public static boolean handleKeyTyped(char typedChar, int keyCode) {
        boolean ctrlDown = Keyboard.isKeyDown(29) || Keyboard.isKeyDown(157);

        if (capturingKeyId != null) {
            if (keyCode == 1) {
                capturingKeyId = null;
                capturingKeySetter = null;
                return true;
            }
            if (keyCode == 14 || keyCode == 211) {
                if (capturingKeySetter != null) {
                    capturingKeySetter.set("NONE");
                    ComDebug.log("module keybind " + capturingKeyId + " -> NONE");
                }
                ComRuntime.getProfiles().saveDefaultStore();
                capturingKeyId = null;
                capturingKeySetter = null;
                return true;
            }
            String keyName = Keyboard.getKeyName(keyCode);
            if (keyName != null && !keyName.isEmpty() && !keyName.equalsIgnoreCase("UNKNOWN")) {
                String upper = keyName.toUpperCase();
                if (capturingKeySetter != null) {
                    capturingKeySetter.set(upper);
                    ComDebug.log("module keybind " + capturingKeyId + " -> " + upper);
                }
                ComRuntime.getProfiles().saveDefaultStore();
                capturingKeyId = null;
                capturingKeySetter = null;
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
                editingColorSetter = null;
                colorBuffer = "";
                colorSelectedAll = false;
                return true;
            }
            if (keyCode == 28 || keyCode == 156) {
                commitPendingEdits();
                return true;
            }
            if (keyCode == 14 || keyCode == 211) {
                if (colorSelectedAll) {
                    colorBuffer = "";
                    colorSelectedAll = false;
                } else if (!colorBuffer.isEmpty()) {
                    colorBuffer = colorBuffer.substring(0, colorBuffer.length() - 1);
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

        if (editingTextId != null) {
            if (ctrlDown && keyCode == 30) {
                textSelectedAll = !textBuffer.isEmpty();
                return true;
            }
            if (keyCode == 1) {
                editingTextId = null;
                editingTextSetter = null;
                textBuffer = "";
                textSelectedAll = false;
                return true;
            }
            if (keyCode == 28 || keyCode == 156) {
                commitPendingEdits();
                return true;
            }
            if (keyCode == 14 || keyCode == 211) {
                if (textSelectedAll) {
                    textBuffer = "";
                    textSelectedAll = false;
                } else if (!textBuffer.isEmpty()) {
                    textBuffer = textBuffer.substring(0, textBuffer.length() - 1);
                }
                return true;
            }
            if (typedChar >= 32 && typedChar <= 126 && (textSelectedAll || textBuffer.length() < 24)) {
                textBuffer = textSelectedAll ? String.valueOf(typedChar) : (textBuffer + typedChar);
                textSelectedAll = false;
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
                    searchText = searchText.substring(0, searchText.length() - 1);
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

    private static void commitPendingEdits() {
        if (editingColorId != null && editingColorSetter != null) {
            String trimmed = colorBuffer.trim();
            if (!trimmed.startsWith("#")) {
                trimmed = "#" + trimmed;
            }
            String hex = trimmed.substring(1);
            if (hex.length() == 6 || hex.length() == 8) {
                editingColorSetter.set("#" + hex.toLowerCase());
                ComDebug.log("module color " + editingColorId + " -> #" + hex.toLowerCase());
                ComRuntime.getProfiles().saveDefaultStore();
            }
        }
        editingColorId = null;
        editingColorSetter = null;
        colorBuffer = "";
        colorSelectedAll = false;

        if (editingTextId != null && editingTextSetter != null) {
            editingTextSetter.set(textBuffer);
            ComDebug.log("module text " + editingTextId + " -> '" + textBuffer + "'");
            ComRuntime.getProfiles().saveDefaultStore();
        }
        editingTextId = null;
        editingTextSetter = null;
        textBuffer = "";
        textSelectedAll = false;
        ComColorPicker.close();
    }

    private static void drawRow(Row row, float x, float y, float w, float h, int mx, int my, boolean inClip) {
        if (row.indent > 0) {
            ComGL.drawRect(x, y - ROW_GAP, w, h + ROW_GAP, 0x3A101317);
            x = x + row.indent * 8.0f;
            w = w - row.indent * 8.0f - 4.0f;
        }

        if (row.type == RowType.NOTE) {
            ComFont.regular().drawString(row.label, x + 2.0f, y + 1.5f, 6.0f, 0xFF96A0B2);
            return;
        }

        if (row.type == RowType.SECTION) {
            ComFont.bold().drawString(row.label, x + 1.0f, y + 2.5f, 6.1f, 0xFFA2AAB8);
            ComGL.drawRect(x + 1.0f, y + h - 1.5f, w - 2.0f, 0.5f, 0x1CFFFFFF);
            return;
        }

        if (row.type == RowType.TOGGLE_SINGLE) {
            boolean hasExp = row.expandGet != null;
            float expReserve = hasExp ? 16.0f : 0.0f;
            boolean hoverTog = inClip && hit(mx, my, x + 1.0f, y + 1.0f, w - expReserve - 2.0f, h - 1.0f);
            drawPillToggle(x + 1.0f, y + 2.0f, row.label, row.boolGet.get(), row.badge17, hoverTog, w - expReserve - 2.0f);
            if (hasExp) {
                boolean expanded = row.expandGet.get();
                float ex = x + w - 12.0f;
                float ey = y + h * 0.5f;
                boolean hoverExp = inClip && hit(mx, my, ex - 6.0f, y, 14.0f, h);
                if (row.expandGear) {
                    ComGL.drawGearIcon(ex, ey, 3.6f, expanded || hoverExp ? ComConstants.COLOR_ACCENT_LIGHT : 0xFFB8C0CE);
                } else {
                    drawExpandChevron(ex, ey, expanded, hoverExp ? 0xFFFFFFFF : ComConstants.COLOR_ACCENT_LIGHT);
                }
            }
            return;
        }

        if (row.type == RowType.TOGGLE_PAIR) {
            float colGap = 8.0f;
            float colW = (w - colGap) * 0.5f;
            float lExpRes = row.expandGet != null ? 14.0f : 0.0f;
            boolean hoverL = inClip && hit(mx, my, x + 1.0f, y + 1.0f, colW - lExpRes, h - 1.0f);
            drawPillToggle(x + 1.0f, y + 2.0f, row.label, row.boolGet.get(), row.badge17, hoverL, colW - lExpRes);
            if (row.expandGet != null) {
                boolean exp = row.expandGet.get();
                float ex = x + colW - 8.0f;
                float ey = y + h * 0.5f;
                boolean hExp = inClip && hit(mx, my, ex - 6.0f, y, 12.0f, h);
                if (row.expandGear) {
                    ComGL.drawGearIcon(ex, ey, 3.4f, exp || hExp ? ComConstants.COLOR_ACCENT_LIGHT : 0xFFB8C0CE);
                } else {
                    drawExpandChevron(ex, ey, exp, hExp ? 0xFFFFFFFF : ComConstants.COLOR_ACCENT_LIGHT);
                }
            }
            if (row.rightLabel != null) {
                float rx = x + colW + colGap;
                float rExpRes = row.rightExpandGet != null ? 14.0f : 0.0f;
                boolean hoverR = inClip && hit(mx, my, rx, y + 1.0f, colW - rExpRes, h - 1.0f);
                drawPillToggle(rx, y + 2.0f, row.rightLabel, row.rightBoolGet.get(), row.rightBadge17, hoverR, colW - rExpRes);
                if (row.rightExpandGet != null) {
                    boolean exp = row.rightExpandGet.get();
                    float ex = rx + colW - 8.0f;
                    float ey = y + h * 0.5f;
                    boolean hExp = inClip && hit(mx, my, ex - 6.0f, y, 12.0f, h);
                    if (row.rightExpandGear) {
                        ComGL.drawGearIcon(ex, ey, 3.4f, exp || hExp ? ComConstants.COLOR_ACCENT_LIGHT : 0xFFB8C0CE);
                    } else {
                        drawExpandChevron(ex, ey, exp, hExp ? 0xFFFFFFFF : ComConstants.COLOR_ACCENT_LIGHT);
                    }
                }
            }
            return;
        }

        if (row.type == RowType.SLIDER) {
            boolean modified = isSliderModified(row);
            float rightReserve = modified ? 14.0f : 0.0f;
            float labelW = 92.0f;
            float valueW = 26.0f;
            float trackX = x + labelW + valueW;
            float trackW = Math.max(40.0f, w - labelW - valueW - rightReserve - 2.0f);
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

            ComFont.medium().drawString(row.label, x + 1.0f, y + 3.2f, 6.8f, 0xFFE3E8F0);
            String valText = row.isFloat ? String.format("%.2f", Float.valueOf(rawVal)) : String.valueOf((int) rawVal);
            ComFont.medium().drawRightString(valText, x + labelW + valueW - 5.0f, y + 3.6f, 6.3f, 0xFFB7C0CE);
            ComGL.drawRoundedRect(trackX, trackY, trackW, 2.2f, 1.1f, 0xFF1A1D22);
            if (norm > 0.0f) {
                ComGL.drawRoundedRect(trackX, trackY, trackW * norm, 2.2f, 1.1f, ComConstants.COLOR_ACCENT);
            }
            ComGL.drawRoundedRect(trackX + trackW * norm - 3.0f, trackY - 1.9f, 6.0f, 6.0f, 3.0f, ComConstants.COLOR_ACCENT);

            if (modified) {
                float rx = x + w - 6.0f;
                float ry = y + h * 0.5f;
                boolean hoverReset = inClip && hit(mx, my, rx - 5.5f, ry - 5.5f, 11.0f, 11.0f);
                ComGL.drawResetIcon(rx, ry, 3.4f, hoverReset ? 0xFFFFFFFF : 0xFFB0B8C5);
            }
            return;
        }

        if (row.type == RowType.COLOR) {
            boolean modified = row.defaultStr != null && !row.defaultStr.equalsIgnoreCase(row.strGet.get());
            float resetReserve = modified ? 14.0f : 0.0f;
            ComFont.medium().drawString(row.label, x + 1.0f, y + 3.2f, 6.8f, 0xFFE3E8F0);
            float hexW = 58.0f;
            float swatchS = 10.0f;
            float hexX = x + w - resetReserve - hexW;
            float swatchX = hexX - swatchS - 4.0f;
            boolean editing = row.id.equals(editingColorId);

            int parsed = HudRenderer.parseArgb(editing ? colorBuffer : row.strGet.get(), 0xFFFFFFFF);
            ComGL.drawRoundedRect(swatchX, y + 2.5f, swatchS, swatchS, 2.0f, 0xFF1A1D22);
            ComGL.drawRoundedRect(swatchX + 0.5f, y + 3.0f, swatchS - 1.0f, swatchS - 1.0f, 1.5f, parsed);
            ComGL.drawRoundedOutline(swatchX, y + 2.5f, swatchS, swatchS, 2.0f, 0.6f, 0x55FFFFFF);

            boolean hoverHex = inClip && hit(mx, my, hexX, y + 1.5f, hexW, 12.0f);
            ComGL.drawRoundedRect(hexX, y + 1.5f, hexW, 12.0f, 2.5f, editing ? 0xFF282D35 : (hoverHex ? 0xB82D323B : 0x881E2228));
            ComGL.drawRoundedOutline(hexX, y + 1.5f, hexW, 12.0f, 2.5f, 0.7f, editing ? ComConstants.COLOR_ACCENT : 0x26FFFFFF);
            if (colorSelectedAll && editing && !colorBuffer.isEmpty()) {
                float selW = Math.min(hexW - 6.0f, ComFont.medium().getWidth(colorBuffer, 6.2f) + 2.0f);
                ComGL.drawRoundedRect(hexX + 3.0f, y + 2.8f, selW, 9.4f, 1.2f, 0x70759EE5);
            }
            String shown = editing ? (colorBuffer + (colorSelectedAll ? "" : "_")) : row.strGet.get();
            ComFont.medium().drawString(shown, hexX + 4.0f, y + 4.1f, 6.2f, editing ? 0xFFFFFFFF : 0xFFC5CCD8);

            if (modified) {
                float rx = x + w - 6.0f;
                float ry = y + h * 0.5f;
                boolean hoverReset = inClip && hit(mx, my, rx - 5.5f, ry - 5.5f, 11.0f, 11.0f);
                ComGL.drawResetIcon(rx, ry, 3.4f, hoverReset ? 0xFFFFFFFF : 0xFFB0B8C5);
            }
            return;
        }

        if (row.type == RowType.KEYBIND) {
            float btnW = 74.0f;
            float btnX = x + w - btnW;
            boolean capturing = row.id.equals(capturingKeyId);
            boolean hover = inClip && hit(mx, my, btnX, y + 1.5f, btnW, 12.0f);
            ComFont.medium().drawString(row.label, x + 1.0f, y + 3.2f, 6.8f, 0xFFE3E8F0);
            int bg = capturing ? 0xFF3E5273 : (hover ? 0xFF474E5A : 0xCC2C313A);
            int border = capturing ? ComConstants.COLOR_ACCENT : 0x36FFFFFF;
            ComGL.drawRoundedRect(btnX, y + 1.5f, btnW, 12.0f, 2.5f, bg);
            ComGL.drawRoundedOutline(btnX, y + 1.5f, btnW, 12.0f, 2.5f, 0.7f, border);
            ComFont.medium().drawCenteredString(capturing ? "PRESS..." : row.strGet.get(), btnX + btnW * 0.5f, y + 4.1f, 6.2f, 0xFFFFFFFF);
            return;
        }

        if (row.type == RowType.SELECTOR) {
            boolean modified = row.defaultStr != null && !row.defaultStr.equalsIgnoreCase(row.strGet.get());
            float rightReserve = modified ? 14.0f : 0.0f;
            float selW = 104.0f;
            float selX = x + w - selW - rightReserve;
            ComFont.medium().drawString(row.label, x + 1.0f, y + 3.2f, 6.8f, 0xFFE3E8F0);
            boolean hoverL = inClip && hit(mx, my, selX, y + 1.5f, 14.0f, 12.0f);
            boolean hoverR = inClip && hit(mx, my, selX + selW - 14.0f, y + 1.5f, 14.0f, 12.0f);
            ComGL.drawChevron(selX + 6.0f, y + 7.5f, 2.5f, false, hoverL ? 0xFFFFFFFF : ComConstants.COLOR_ACCENT_LIGHT);
            ComGL.drawChevron(selX + selW - 6.0f, y + 7.5f, 2.5f, true, hoverR ? 0xFFFFFFFF : ComConstants.COLOR_ACCENT_LIGHT);
            ComFont.medium().drawCenteredString(truncateByPx(row.strGet.get(), selW - 24.0f, 6.4f), selX + selW * 0.5f, y + 3.7f, 6.4f, 0xFFFFFFFF);
            if (modified) {
                float rx = x + w - 6.0f;
                float ry = y + h * 0.5f;
                boolean hoverReset = inClip && hit(mx, my, rx - 5.5f, ry - 5.5f, 11.0f, 11.0f);
                ComGL.drawResetIcon(rx, ry, 3.4f, hoverReset ? 0xFFFFFFFF : 0xFFB0B8C5);
            }
            return;
        }

        if (row.type == RowType.CROSSHAIR_PREVIEW) {
            drawCrosshairPreview(row.crossStyle, x, y, w, h, mx, my, inClip);
            return;
        }

        if (row.type == RowType.CROSSHAIR_TABS) {
            String[] tabs = {"SIMPLE", "PRESETS", "CUSTOM"};
            float gap = 4.0f;
            float tw = (w - gap * 2.0f) / 3.0f;
            for (int i = 0; i < 3; i++) {
                float tx = x + i * (tw + gap);
                boolean active = row.crossStyle.tab == i;
                boolean hov = inClip && hit(mx, my, tx, y + 1.0f, tw, h - 2.0f);
                ComGL.drawRoundedRect(tx, y + 1.0f, tw, h - 2.0f, 2.5f, active ? 0xFF474E5A : (hov ? 0xCC353B45 : 0x8020242B));
                ComGL.drawRoundedOutline(tx, y + 1.0f, tw, h - 2.0f, 2.5f, 0.7f, active ? 0xAAFFFFFF : 0x26FFFFFF);
                ComFont.semibold().drawCenteredString(tabs[i], tx + tw * 0.5f, y + 4.0f, 6.2f, active ? 0xFFFFFFFF : 0xFFB8C0CE);
            }
            return;
        }

        if (row.type == RowType.CROSSHAIR_PRESETS) {
            int count = CrosshairRenderer.getPresetCount();
            float gap = 3.0f;
            float tileS = Math.min(20.0f, (w - gap * (count - 1)) / count);
            float startX = x + (w - (count * tileS + (count - 1) * gap)) * 0.5f;
            for (int i = 0; i < count; i++) {
                float tx = startX + i * (tileS + gap);
                boolean active = row.crossStyle.presetIndex == i;
                boolean hov = inClip && hit(mx, my, tx, y + 1.0f, tileS, tileS);
                ComGL.drawRoundedRect(tx, y + 1.0f, tileS, tileS, 2.0f, active ? 0xCC3A475E : (hov ? 0xAA2F343D : 0x801C2026));
                ComGL.drawRoundedOutline(tx, y + 1.0f, tileS, tileS, 2.0f, 0.7f, active ? ComConstants.COLOR_ACCENT : 0x2AFFFFFF);
                CrosshairRenderer.renderPreset(i, tx + tileS * 0.5f, y + 1.0f + tileS * 0.5f, 1.0f, 0xFFFFFFFF, false, 0.0f, 0);
            }
            return;
        }

        if (row.type == RowType.CROSSHAIR_GRID) {
            drawCrosshairGrid(row.crossStyle, x, y, w, h, mx, my, inClip);
            return;
        }

        if (row.type == RowType.TEXT_INPUT) {
            float boxW = 92.0f;
            float boxX = x + w - boxW;
            boolean editing = row.id.equals(editingTextId);
            boolean hover = inClip && hit(mx, my, boxX, y + 1.5f, boxW, 12.0f);
            ComFont.medium().drawString(row.label, x + 1.0f, y + 3.2f, 6.8f, 0xFFE3E8F0);
            ComGL.drawRoundedRect(boxX, y + 1.5f, boxW, 12.0f, 2.5f, editing ? 0xFF282D35 : (hover ? 0xB82D323B : 0x881E2228));
            ComGL.drawRoundedOutline(boxX, y + 1.5f, boxW, 12.0f, 2.5f, 0.7f, editing ? ComConstants.COLOR_ACCENT : 0x26FFFFFF);
            String val = row.strGet.get();
            if (textSelectedAll && editing && !textBuffer.isEmpty()) {
                float selW = Math.min(boxW - 6.0f, ComFont.medium().getWidth(textBuffer, 6.2f) + 2.0f);
                ComGL.drawRoundedRect(boxX + 3.0f, y + 2.8f, selW, 9.4f, 1.2f, 0x70759EE5);
            }
            String shown = editing ? (textBuffer + (textSelectedAll ? "" : "_")) : (val.isEmpty() ? row.placeholder : val);
            ComFont.medium().drawString(truncate(shown, 18), boxX + 4.0f, y + 4.1f, 6.2f, editing || !val.isEmpty() ? 0xFFFFFFFF : 0xFF7E8796);
        }
    }

    private static boolean clickRow(String moduleId, Row row, float x, float y, float w, float h, int mx, int my) {
        if (row.indent > 0) {
            x = x + row.indent * 8.0f;
            w = w - row.indent * 8.0f - 4.0f;
        }
        if (row.type == RowType.SECTION || row.type == RowType.NOTE) {
            return false;
        }
        if (row.type == RowType.TOGGLE_SINGLE) {
            boolean hasExp = row.expandGet != null;
            if (hasExp) {
                float ex = x + w - 12.0f;
                if (hit(mx, my, ex - 6.0f, y, 16.0f, h)) {
                    row.expandSet.set(!row.expandGet.get());
                    return true;
                }
            }
            float expReserve = hasExp ? 16.0f : 0.0f;
            if (hit(mx, my, x + 1.0f, y, w - expReserve - 2.0f, h)) {
                boolean next = !row.boolGet.get();
                row.boolSet.set(next);
                ComRuntime.getProfiles().saveDefaultStore();
                ComDebug.log("module " + moduleId + " option '" + row.label + "' -> " + next);
                return true;
            }
            return false;
        }
        if (row.type == RowType.TOGGLE_PAIR) {
            float colGap = 8.0f;
            float colW = (w - colGap) * 0.5f;
            if (row.expandGet != null) {
                float ex = x + colW - 8.0f;
                if (hit(mx, my, ex - 6.0f, y, 14.0f, h)) {
                    row.expandSet.set(!row.expandGet.get());
                    return true;
                }
            }
            float lExpRes = row.expandGet != null ? 14.0f : 0.0f;
            if (hit(mx, my, x + 1.0f, y, colW - lExpRes, h)) {
                boolean next = !row.boolGet.get();
                row.boolSet.set(next);
                ComRuntime.getProfiles().saveDefaultStore();
                ComDebug.log("module " + moduleId + " option '" + row.label + "' -> " + next);
                return true;
            }
            if (row.rightLabel != null) {
                float rx = x + colW + colGap;
                if (row.rightExpandGet != null) {
                    float ex = rx + colW - 8.0f;
                    if (hit(mx, my, ex - 6.0f, y, 14.0f, h)) {
                        row.rightExpandSet.set(!row.rightExpandGet.get());
                        return true;
                    }
                }
                float rExpRes = row.rightExpandGet != null ? 14.0f : 0.0f;
                if (hit(mx, my, rx, y, colW - rExpRes, h)) {
                    boolean next = !row.rightBoolGet.get();
                    row.rightBoolSet.set(next);
                    ComRuntime.getProfiles().saveDefaultStore();
                    ComDebug.log("module " + moduleId + " option '" + row.rightLabel + "' -> " + next);
                    return true;
                }
            }
            return false;
        }
        if (row.type == RowType.SLIDER) {
            boolean modified = isSliderModified(row);
            if (modified) {
                float rx = x + w - 6.0f;
                float ry = y + h * 0.5f;
                if (hit(mx, my, rx - 5.5f, ry - 5.5f, 11.0f, 11.0f)) {
                    if (row.isFloat) {
                        row.floatSet.set(row.defaultFloat);
                    } else {
                        row.intSet.set(row.defaultInt);
                    }
                    ComRuntime.getProfiles().saveDefaultStore();
                    return true;
                }
            }
            float rightReserve = modified ? 14.0f : 0.0f;
            float labelW = 92.0f;
            float valueW = 26.0f;
            float trackX = x + labelW + valueW;
            float trackW = Math.max(40.0f, w - labelW - valueW - rightReserve - 2.0f);
            if (hit(mx, my, trackX - 4.0f, y, trackW + 8.0f, h)) {
                activeSliderId = row.id;
                float norm = clamp((mx - trackX) / trackW, 0.0f, 1.0f);
                float next = row.min + norm * (row.max - row.min);
                if (row.isFloat) {
                    row.floatSet.set(Math.round(next * 20.0f) / 20.0f);
                } else {
                    row.intSet.set(Math.round(next));
                }
                ComRuntime.getProfiles().saveDefaultStore();
                return true;
            }
            return false;
        }
        if (row.type == RowType.COLOR) {
            boolean modified = row.defaultStr != null && !row.defaultStr.equalsIgnoreCase(row.strGet.get());
            if (modified) {
                float rx = x + w - 6.0f;
                float ry = y + h * 0.5f;
                if (hit(mx, my, rx - 5.5f, ry - 5.5f, 11.0f, 11.0f)) {
                    row.strSet.set(row.defaultStr);
                    ComRuntime.getProfiles().saveDefaultStore();
                    return true;
                }
            }
            float resetReserve = modified ? 14.0f : 0.0f;
            float hexW = 58.0f;
            float swatchS = 10.0f;
            float hexX = x + w - resetReserve - hexW;
            float swatchX = hexX - swatchS - 4.0f;
            if (hit(mx, my, swatchX - 1.5f, y, swatchS + 3.0f, h)) {
                final StrSet setter = row.strSet;
                ComColorPicker.open(row.id, row.strGet.get(), swatchX - 60.0f, y + h + 2.0f, new ComColorPicker.Callback() {
                    @Override
                    public void onColorChanged(String hexArgb) {
                        setter.set(hexArgb);
                        ComRuntime.getProfiles().saveDefaultStore();
                    }
                });
                return true;
            }
            if (hit(mx, my, hexX, y, hexW, h)) {
                editingColorId = row.id;
                editingColorSetter = row.strSet;
                colorBuffer = row.strGet.get();
                colorSelectedAll = false;
                return true;
            }
            return false;
        }
        if (row.type == RowType.KEYBIND) {
            float btnW = 74.0f;
            float btnX = x + w - btnW;
            if (hit(mx, my, btnX, y, btnW, h)) {
                capturingKeyId = row.id;
                capturingKeySetter = row.strSet;
                return true;
            }
            return false;
        }
        if (row.type == RowType.SELECTOR) {
            boolean modified = row.defaultStr != null && !row.defaultStr.equalsIgnoreCase(row.strGet.get());
            if (modified) {
                float rx = x + w - 6.0f;
                float ry = y + h * 0.5f;
                if (hit(mx, my, rx - 5.5f, ry - 5.5f, 11.0f, 11.0f)) {
                    row.strSet.set(row.defaultStr);
                    ComRuntime.getProfiles().saveDefaultStore();
                    ComDebug.log("module " + moduleId + " option '" + row.label + "' reset -> " + row.defaultStr);
                    return true;
                }
            }
            float rightReserve = modified ? 14.0f : 0.0f;
            float selW = 104.0f;
            float selX = x + w - selW - rightReserve;
            if (hit(mx, my, selX, y, selW * 0.5f, h)) {
                cycleSelector(row.options, row.strGet, row.strSet, -1, moduleId, row.label);
                return true;
            }
            if (hit(mx, my, selX + selW * 0.5f, y, selW * 0.5f, h)) {
                cycleSelector(row.options, row.strGet, row.strSet, 1, moduleId, row.label);
                return true;
            }
            return false;
        }
        if (row.type == RowType.CROSSHAIR_PREVIEW) {
            float mainW = w * 0.72f;
            float thumbX = x + mainW + 3.0f;
            float thumbW = w - mainW - 3.0f;
            float thumbH = (h - 3.0f) / 4.0f;
            for (int i = 0; i < 4; i++) {
                if (hit(mx, my, thumbX, y + 1.5f + i * thumbH, thumbW, thumbH)) {
                    row.crossStyle.previewScene = i;
                    return true;
                }
            }
            return false;
        }
        if (row.type == RowType.CROSSHAIR_TABS) {
            float gap = 4.0f;
            float tw = (w - gap * 2.0f) / 3.0f;
            for (int i = 0; i < 3; i++) {
                if (hit(mx, my, x + i * (tw + gap), y, tw, h)) {
                    row.crossStyle.tab = i;
                    ComDebug.log("crosshair tab -> " + i);
                    return true;
                }
            }
            return false;
        }
        if (row.type == RowType.CROSSHAIR_PRESETS) {
            int count = CrosshairRenderer.getPresetCount();
            float gap = 3.0f;
            float tileS = Math.min(20.0f, (w - gap * (count - 1)) / count);
            float startX = x + (w - (count * tileS + (count - 1) * gap)) * 0.5f;
            for (int i = 0; i < count; i++) {
                if (hit(mx, my, startX + i * (tileS + gap), y + 1.0f, tileS, tileS)) {
                    row.crossStyle.presetIndex = i;
                    ComDebug.log("crosshair preset -> " + i);
                    return true;
                }
            }
            return false;
        }
        if (row.type == RowType.CROSSHAIR_GRID) {
            return clickCrosshairGrid(row, x, y, w, mx, my, false);
        }
        if (row.type == RowType.TEXT_INPUT) {
            float boxW = 92.0f;
            float boxX = x + w - boxW;
            if (hit(mx, my, boxX, y, boxW, h)) {
                editingTextId = row.id;
                editingTextSetter = row.strSet;
                textBuffer = row.strGet.get();
                textSelectedAll = false;
                return true;
            }
            return false;
        }
        return false;
    }

    private static void drawPillToggle(float x, float y, String label, boolean on, boolean badge17, boolean hover, float maxW) {
        int pillBg = on
            ? (hover ? 0xFF4AD07F : ComConstants.COLOR_ENABLED)
            : (hover ? 0xFFDE4E68 : ComConstants.COLOR_DISABLED);
        ComGL.drawRoundedRect(x, y, TOGGLE_W, TOGGLE_H, 2.5f, 0xFF2B3038);
        float knobW = 18.0f;
        float knobX = badge17
            ? (on ? (x + (TOGGLE_W - knobW)) : x)
            : (on ? x : (x + (TOGGLE_W - knobW)));
        ComGL.drawRoundedRect(knobX, y, knobW, TOGGLE_H, 2.5f, pillBg);
        String pillText = badge17 ? (on ? "1.7" : "1.8") : (on ? "ON" : "OFF");
        ComFont.bold().drawCenteredString(pillText, knobX + knobW * 0.5f, y + 2.2f, 5.7f, 0xFFFFFFFF);
        ComFont.medium().drawString(truncateByPx(label, Math.max(24.0f, maxW - TOGGLE_W - 6.0f), 6.7f), x + TOGGLE_W + 5.0f, y + 1.6f, 6.7f, hover ? 0xFFFFFFFF : 0xFFE3E8F0);
    }

    private static void drawExpandChevron(float cx, float cy, boolean expanded, int argb) {
        if (!expanded) {
            ComGL.drawChevron(cx, cy, 2.6f, true, argb);
            return;
        }
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
        org.lwjgl.opengl.GL11.glLineWidth(1.2f);
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_LINE_SMOOTH);
        ComGL.color(argb);
        org.lwjgl.opengl.GL11.glBegin(org.lwjgl.opengl.GL11.GL_LINE_STRIP);
        org.lwjgl.opengl.GL11.glVertex2f(cx - 2.6f, cy - 1.2f);
        org.lwjgl.opengl.GL11.glVertex2f(cx, cy + 1.5f);
        org.lwjgl.opengl.GL11.glVertex2f(cx + 2.6f, cy - 1.2f);
        org.lwjgl.opengl.GL11.glEnd();
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_LINE_SMOOTH);
    }

    private static void drawMoveCrossIcon(float cx, float cy, float half, int argb) {
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
        org.lwjgl.opengl.GL11.glLineWidth(1.1f);
        ComGL.color(argb);
        org.lwjgl.opengl.GL11.glBegin(org.lwjgl.opengl.GL11.GL_LINES);
        org.lwjgl.opengl.GL11.glVertex2f(cx - half, cy);
        org.lwjgl.opengl.GL11.glVertex2f(cx + half, cy);
        org.lwjgl.opengl.GL11.glVertex2f(cx, cy - half);
        org.lwjgl.opengl.GL11.glVertex2f(cx, cy + half);
        org.lwjgl.opengl.GL11.glEnd();
    }

    private static boolean isSliderModified(Row row) {
        if (row.isFloat) {
            return Math.abs(row.floatGet.get() - row.defaultFloat) > 0.001f;
        }
        return row.intGet.get() != row.defaultInt;
    }

    private static void resetModuleDefaults(String moduleId) {
        ModuleConfigs mc = ComRuntime.getModuleConfigs();
        if ("1_7_visuals".equals(moduleId)) {
            mc.visuals17 = new ModuleConfigs.Visuals17Config();
        } else if ("fps".equals(moduleId)) {
            mc.fps = new ModuleConfigs.FpsConfig();
            syncScaleToHud("fps", mc.fps.style.scale);
        } else if ("cps".equals(moduleId)) {
            mc.cps = new ModuleConfigs.CpsConfig();
            syncScaleToHud("cps", mc.cps.style.scale);
        } else if ("toggle_sneak_sprint".equals(moduleId)) {
            mc.toggleSprintSneak = new ModuleConfigs.ToggleSprintSneakConfig();
            syncScaleToHud("toggle_sneak_sprint", mc.toggleSprintSneak.style.scale);
        } else if ("zoom".equals(moduleId)) {
            mc.zoom = new ModuleConfigs.ZoomConfig();
        } else if ("armor_status".equals(moduleId)) {
            mc.armorStatus = new ModuleConfigs.ArmorStatusConfig();
            syncScaleToHud("armor_status", mc.armorStatus.scale);
        } else if ("key_strokes".equals(moduleId)) {
            mc.keyStrokes = new ModuleConfigs.KeyStrokesConfig();
            syncScaleToHud("key_strokes", mc.keyStrokes.scale);
        } else if ("coordinates".equals(moduleId)) {
            mc.coordinates = new ModuleConfigs.CoordinatesConfig();
            syncScaleToHud("coordinates", mc.coordinates.scale);
        } else if ("day_counter".equals(moduleId)) {
            mc.dayCounter = new ModuleConfigs.DayCounterConfig();
            syncScaleToHud("day_counter", mc.dayCounter.style.scale);
        } else if ("crosshair".equals(moduleId)) {
            mc.crosshair = new ModuleConfigs.CrosshairConfig();
        } else if ("potion_effects".equals(moduleId)) {
            mc.potionEffects = new ModuleConfigs.PotionEffectsConfig();
            syncScaleToHud("potion_effects", mc.potionEffects.style.scale);
        } else if ("direction_hud".equals(moduleId)) {
            mc.directionHud = new ModuleConfigs.DirectionHudConfig();
            syncScaleToHud("direction_hud", mc.directionHud.scale);
        } else if ("hit_color".equals(moduleId)) {
            mc.hitColor = new ModuleConfigs.HitColorConfig();
        } else if ("scoreboard".equals(moduleId)) {
            mc.scoreboard = new ModuleConfigs.ScoreboardConfig();
            syncScaleToHud("scoreboard", mc.scoreboard.scale);
        } else if ("titles".equals(moduleId)) {
            mc.titles = new ModuleConfigs.TitlesConfig();
            syncScaleToHud("titles", mc.titles.scale);
        } else if ("waypoints".equals(moduleId)) {
            mc.waypoints = new ModuleConfigs.WaypointsConfig();
        } else if ("ping".equals(moduleId)) {
            mc.ping = new ModuleConfigs.PingConfig();
            syncScaleToHud("ping", mc.ping.scale);
        }
    }

    private static void syncScaleToHud(String id, float scale) {
        HudElement el = HudRenderer.findElement(id);
        if (el != null) {
            el.setScale(scale);
        }
    }

    private static List<Row> buildFilteredRows(String moduleId) {
        List<Row> all = buildRows(moduleId);
        String q = searchText.trim().toLowerCase();
        if (q.isEmpty()) {
            return all;
        }
        List<Row> out = new ArrayList<Row>();
        Row pendingSection = null;
        for (Row row : all) {
            if (row.type == RowType.SECTION) {
                pendingSection = row;
                continue;
            }
            if (row.type == RowType.NOTE) {
                continue;
            }
            boolean matchL = row.label != null && row.label.toLowerCase().contains(q);
            boolean matchR = row.rightLabel != null && row.rightLabel.toLowerCase().contains(q);
            if (matchL || matchR) {
                if (pendingSection != null) {
                    out.add(pendingSection);
                    pendingSection = null;
                }
                out.add(row);
            }
        }
        return out;
    }

    private static List<Row> buildRows(String moduleId) {
        List<Row> r = new ArrayList<Row>();
        ModuleConfigs mc = ComRuntime.getModuleConfigs();
        if ("1_7_visuals".equals(moduleId)) {
            build17VisualsRows(r, mc.visuals17);
        } else if ("fps".equals(moduleId)) {
            buildFpsRows(r, mc.fps);
        } else if ("cps".equals(moduleId)) {
            buildCpsRows(r, mc.cps);
        } else if ("toggle_sneak_sprint".equals(moduleId)) {
            buildToggleSprintSneakRows(r, mc.toggleSprintSneak);
        } else if ("zoom".equals(moduleId)) {
            buildZoomRows(r, mc.zoom);
        } else if ("armor_status".equals(moduleId)) {
            buildArmorStatusRows(r, mc.armorStatus);
        } else if ("key_strokes".equals(moduleId)) {
            buildKeyStrokesRows(r, mc.keyStrokes);
        } else if ("coordinates".equals(moduleId)) {
            buildCoordinatesRows(r, mc.coordinates);
        } else if ("day_counter".equals(moduleId)) {
            buildDayCounterRows(r, mc.dayCounter);
        } else if ("crosshair".equals(moduleId)) {
            buildCrosshairRows(r, mc.crosshair);
        } else if ("potion_effects".equals(moduleId)) {
            buildPotionEffectsRows(r, mc.potionEffects);
        } else if ("direction_hud".equals(moduleId)) {
            buildDirectionHudRows(r, mc.directionHud);
        } else if ("hit_color".equals(moduleId)) {
            buildHitColorRows(r, mc.hitColor);
        } else if ("scoreboard".equals(moduleId)) {
            buildScoreboardRows(r, mc.scoreboard);
        } else if ("titles".equals(moduleId)) {
            buildTitlesRows(r, mc.titles);
        } else if ("waypoints".equals(moduleId)) {
            buildWaypointsRows(r, mc.waypoints);
        } else if ("ping".equals(moduleId)) {
            buildPingRows(r, mc.ping);
        }
        return r;
    }

    private static void build17VisualsRows(List<Row> r, final ModuleConfigs.Visuals17Config c) {
        r.add(Row.note("Note: these settings apply primarily on 1.8.9, while 1.7.10 already uses 1.7 visuals."));
        r.add(Row.togglePairExp(
            "Animations", false, new BoolGet() { public boolean get() { return c.animations; } }, new BoolSet() { public void set(boolean v) { c.animations = v; } },
            true, new BoolGet() { public boolean get() { return c.animExpanded; } }, new BoolSet() { public void set(boolean v) { c.animExpanded = v; } },
            "Items", false, new BoolGet() { public boolean get() { return c.items; } }, new BoolSet() { public void set(boolean v) { c.items = v; } },
            true, new BoolGet() { public boolean get() { return c.itemsExpanded; } }, new BoolSet() { public void set(boolean v) { c.itemsExpanded = v; } },
            0
        ));
        if (c.animExpanded) {
            r.add(Row.togglePair(
                "Glint Rendering", true, new BoolGet() { public boolean get() { return c.glintRendering; } }, new BoolSet() { public void set(boolean v) { c.glintRendering = v; } },
                "Health Flashing", true, new BoolGet() { public boolean get() { return c.healthFlashing; } }, new BoolSet() { public void set(boolean v) { c.healthFlashing = v; } },
                1
            ));
            r.add(Row.toggleSingle("Hurt Camera Shake", true, new BoolGet() { public boolean get() { return c.hurtCameraShake; } }, new BoolSet() { public void set(boolean v) { c.hurtCameraShake = v; } }, 1));
            r.add(Row.section("SNEAKING", 1));
            r.add(Row.toggleSingle("Sneaking", true, new BoolGet() { public boolean get() { return c.sneaking; } }, new BoolSet() { public void set(boolean v) { c.sneaking = v; } }, 1));
            r.add(Row.floatSlider("17_sneakSpeed", "Sneak Speed", 0.1f, 2.0f, 1.0f, new FloatGet() { public float get() { return c.sneakSpeed; } }, new FloatSet() { public void set(float v) { c.sneakSpeed = v; } }, 1));
        }
        if (c.itemsExpanded) {
            r.add(Row.section("GENERAL", 1));
            r.add(Row.togglePair(
                "Block Hitting", true, new BoolGet() { public boolean get() { return c.blockHitting; } }, new BoolSet() { public void set(boolean v) { c.blockHitting = v; } },
                "Item Transforms", true, new BoolGet() { public boolean get() { return c.itemTransforms; } }, new BoolSet() { public void set(boolean v) { c.itemTransforms = v; } },
                1
            ));
            r.add(Row.toggleSingle("Third Person Held Items", true, new BoolGet() { public boolean get() { return c.thirdPersonHeldItems; } }, new BoolSet() { public void set(boolean v) { c.thirdPersonHeldItems = v; } }, 1));
            r.add(Row.section("ITEM SPECIFIC TOGGLES", 1));
            r.add(Row.togglePair(
                "Swords", true, new BoolGet() { public boolean get() { return c.swords; } }, new BoolSet() { public void set(boolean v) { c.swords = v; } },
                "Bows", true, new BoolGet() { public boolean get() { return c.bows; } }, new BoolSet() { public void set(boolean v) { c.bows = v; } },
                1
            ));
            r.add(Row.togglePair(
                "Fishing Rods", true, new BoolGet() { public boolean get() { return c.fishingRods; } }, new BoolSet() { public void set(boolean v) { c.fishingRods = v; } },
                "Carpets", true, new BoolGet() { public boolean get() { return c.carpets; } }, new BoolSet() { public void set(boolean v) { c.carpets = v; } },
                1
            ));
            r.add(Row.togglePair(
                "Potions", true, new BoolGet() { public boolean get() { return c.potions; } }, new BoolSet() { public void set(boolean v) { c.potions = v; } },
                "Food", true, new BoolGet() { public boolean get() { return c.food; } }, new BoolSet() { public void set(boolean v) { c.food = v; } },
                1
            ));
        }
        r.add(Row.togglePair(
            "Use Item While Digging", true, new BoolGet() { public boolean get() { return c.useItemWhileDigging; } }, new BoolSet() { public void set(boolean v) { c.useItemWhileDigging = v; } },
            "Always Swing", false, new BoolGet() { public boolean get() { return c.alwaysSwing; } }, new BoolSet() { public void set(boolean v) { c.alwaysSwing = v; } },
            0
        ));
    }

    private static void buildFpsRows(List<Row> r, final ModuleConfigs.FpsConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("fps_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("fps", v); } },
            0
        ));
        r.add(Row.togglePair(
            "Show FPS Text", false, new BoolGet() { public boolean get() { return c.showFpsText; } }, new BoolSet() { public void set(boolean v) { c.showFpsText = v; } },
            "Reverse Order", false, new BoolGet() { public boolean get() { return c.reverseOrder; } }, new BoolSet() { public void set(boolean v) { c.reverseOrder = v; } },
            0
        ));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Background", false, new BoolGet() { public boolean get() { return st.showBackground; } }, new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return st.bgExpanded; } }, new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } },
            0
        ));
        if (st.bgExpanded) {
            appendBackgroundRows(r, "fps", st, 1);
        }
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("fps_textCol", "Text Color", "#ffffffff",
            new StrGet() { public String get() { return st.textColor; } },
            new StrSet() { public void set(String v) { st.textColor = v; } },
            0
        ));
    }

    private static void buildCpsRows(List<Row> r, final ModuleConfigs.CpsConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("cps_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("cps", v); } },
            0
        ));
        r.add(Row.section("SETTINGS", 0));
        r.add(Row.togglePairExp(
            "Right Click CPS", false, new BoolGet() { public boolean get() { return c.rightClickCps; } }, new BoolSet() { public void set(boolean v) { c.rightClickCps = v; } },
            false, new BoolGet() { public boolean get() { return c.rightClickExpanded; } }, new BoolSet() { public void set(boolean v) { c.rightClickExpanded = v; } },
            "Show CPS Text", false, new BoolGet() { public boolean get() { return c.showCpsText; } }, new BoolSet() { public void set(boolean v) { c.showCpsText = v; } },
            false, null, null,
            0
        ));
        if (c.rightClickExpanded) {
            r.add(Row.color("cps_lineCol", "Line Color", "#ffffffff",
                new StrGet() { public String get() { return c.lineColor; } },
                new StrSet() { public void set(String v) { c.lineColor = v; } },
                1
            ));
        }
        r.add(Row.togglePair(
            "Reverse Text", false, new BoolGet() { public boolean get() { return c.reverseText; } }, new BoolSet() { public void set(boolean v) { c.reverseText = v; } },
            "Ignore Cancelled Clicks", false, new BoolGet() { public boolean get() { return c.ignoreCancelledClicks; } }, new BoolSet() { public void set(boolean v) { c.ignoreCancelledClicks = v; } },
            0
        ));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Brackets", false, new BoolGet() { public boolean get() { return st.showBrackets; } }, new BoolSet() { public void set(boolean v) { st.showBrackets = v; } },
            false, new BoolGet() { public boolean get() { return st.bracketsExpanded; } }, new BoolSet() { public void set(boolean v) { st.bracketsExpanded = v; } },
            0
        ));
        if (st.bracketsExpanded) {
            r.add(Row.color("cps_bracketCol", "Bracket Color", "#ffffffff",
                new StrGet() { public String get() { return st.bracketColor; } },
                new StrSet() { public void set(String v) { st.bracketColor = v; } },
                1
            ));
        }
        r.add(Row.toggleSingleExp("Show Background", false,
            new BoolGet() { public boolean get() { return st.showBackground; } },
            new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return st.bgExpanded; } },
            new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } },
            0
        ));
        if (st.bgExpanded) {
            appendBackgroundRows(r, "cps", st, 1);
        }
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("cps_textCol", "Text Color", "#ffffffff",
            new StrGet() { public String get() { return st.textColor; } },
            new StrSet() { public void set(String v) { st.textColor = v; } },
            0
        ));
    }

    private static void buildToggleSprintSneakRows(List<Row> r, final ModuleConfigs.ToggleSprintSneakConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Toggle Sprint/Sneak HUD", false, new BoolGet() { public boolean get() { return c.hudEnabled; } }, new BoolSet() { public void set(boolean v) { c.hudEnabled = v; } },
            true, new BoolGet() { public boolean get() { return c.hudExpanded; } }, new BoolSet() { public void set(boolean v) { c.hudExpanded = v; } },
            "Toggle Sprint", false, new BoolGet() { public boolean get() { return c.toggleSprint; } }, new BoolSet() { public void set(boolean v) { c.toggleSprint = v; } },
            false, new BoolGet() { public boolean get() { return c.toggleSprintExpanded; } }, new BoolSet() { public void set(boolean v) { c.toggleSprintExpanded = v; } },
            0
        ));
        if (c.hudExpanded) {
            r.add(Row.floatSlider("tss_scale", "Scale", 0.5f, 3.0f, 1.0f,
                new FloatGet() { public float get() { return st.scale; } },
                new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("toggle_sneak_sprint", v); } },
                1
            ));
            r.add(Row.section("GENERAL", 1));
            r.add(Row.toggleSingle("Icon Mode", false, new BoolGet() { public boolean get() { return c.iconMode; } }, new BoolSet() { public void set(boolean v) { c.iconMode = v; } }, 1));
            r.add(Row.textInput("tss_sprintTxt", "Sprinting Text Override", "Sprinting",
                new StrGet() { public String get() { return c.sprintingText; } },
                new StrSet() { public void set(String v) { c.sprintingText = v; } },
                1
            ));
            r.add(Row.textInput("tss_sneakTxt", "Sneaking Text Override", "Sneaking",
                new StrGet() { public String get() { return c.sneakingText; } },
                new StrSet() { public void set(String v) { c.sneakingText = v; } },
                1
            ));
            r.add(Row.textInput("tss_flyTxt", "Flying Text Override", "Flying",
                new StrGet() { public String get() { return c.flyingText; } },
                new StrSet() { public void set(String v) { c.flyingText = v; } },
                1
            ));
            r.add(Row.togglePair(
                "Show Riding Text", false, new BoolGet() { public boolean get() { return c.showRidingText; } }, new BoolSet() { public void set(boolean v) { c.showRidingText = v; } },
                "Show Descending Text", false, new BoolGet() { public boolean get() { return c.showDescendingText; } }, new BoolSet() { public void set(boolean v) { c.showDescendingText = v; } },
                1
            ));
            r.add(Row.togglePairExp(
                "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
                false, null, null,
                "Show Brackets", false, new BoolGet() { public boolean get() { return st.showBrackets; } }, new BoolSet() { public void set(boolean v) { st.showBrackets = v; } },
                false, new BoolGet() { public boolean get() { return st.bracketsExpanded; } }, new BoolSet() { public void set(boolean v) { st.bracketsExpanded = v; } },
                1
            ));
            if (st.bracketsExpanded) {
                r.add(Row.color("tss_bracketCol", "Bracket Color", "#ffffffff",
                    new StrGet() { public String get() { return st.bracketColor; } },
                    new StrSet() { public void set(String v) { st.bracketColor = v; } },
                    2
                ));
            }
            r.add(Row.toggleSingleExp("Show Background", false,
                new BoolGet() { public boolean get() { return st.showBackground; } },
                new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
                false, new BoolGet() { public boolean get() { return st.bgExpanded; } },
                new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } },
                1
            ));
            if (st.bgExpanded) {
                appendBackgroundRows(r, "tss", st, 2);
            }
            r.add(Row.section("COLOR", 1));
            r.add(Row.color("tss_textCol", "Text Color", "#ffffffff",
                new StrGet() { public String get() { return st.textColor; } },
                new StrSet() { public void set(String v) { st.textColor = v; } },
                1
            ));
        }
        if (c.toggleSprintExpanded) {
            r.add(Row.togglePairExp(
                "Always Sprint", false, new BoolGet() { public boolean get() { return c.alwaysSprint; } }, new BoolSet() { public void set(boolean v) { c.alwaysSprint = v; } },
                false, null, null,
                "Override Sprint Keybind", false, new BoolGet() { public boolean get() { return c.overrideSprintKey; } }, new BoolSet() { public void set(boolean v) { c.overrideSprintKey = v; } },
                false, new BoolGet() { public boolean get() { return c.overrideSprintKeyExpanded; } }, new BoolSet() { public void set(boolean v) { c.overrideSprintKeyExpanded = v; } },
                1
            ));
            if (c.overrideSprintKeyExpanded) {
                r.add(Row.keybind("tss_sprintKey", "Sprint Keybind",
                    new StrGet() { public String get() { return c.sprintKey; } },
                    new StrSet() { public void set(String v) { c.sprintKey = v; } },
                    2
                ));
            }
        }
        r.add(Row.togglePairExp(
            "Toggle Sneak", false, new BoolGet() { public boolean get() { return c.toggleSneak; } }, new BoolSet() { public void set(boolean v) { c.toggleSneak = v; } },
            false, new BoolGet() { public boolean get() { return c.toggleSneakExpanded; } }, new BoolSet() { public void set(boolean v) { c.toggleSneakExpanded = v; } },
            "Double Tap", false, new BoolGet() { public boolean get() { return c.doubleTap; } }, new BoolSet() { public void set(boolean v) { c.doubleTap = v; } },
            false, null, null,
            0
        ));
        if (c.toggleSneakExpanded) {
            r.add(Row.togglePairExp(
                "Override Sneak Keybind", false, new BoolGet() { public boolean get() { return c.overrideSneakKey; } }, new BoolSet() { public void set(boolean v) { c.overrideSneakKey = v; } },
                false, new BoolGet() { public boolean get() { return c.overrideSneakKeyExpanded; } }, new BoolSet() { public void set(boolean v) { c.overrideSneakKeyExpanded = v; } },
                "Toggle Sneak In Container", false, new BoolGet() { public boolean get() { return c.toggleSneakInContainer; } }, new BoolSet() { public void set(boolean v) { c.toggleSneakInContainer = v; } },
                false, null, null,
                1
            ));
            if (c.overrideSneakKeyExpanded) {
                r.add(Row.keybind("tss_sneakKey", "Sneak Keybind",
                    new StrGet() { public String get() { return c.sneakKey; } },
                    new StrSet() { public void set(String v) { c.sneakKey = v; } },
                    2
                ));
            }
        }
        r.add(Row.section("FLY BOOST OPTIONS", 0));
        r.add(Row.togglePairExp(
            "Fly Boost", false, new BoolGet() { public boolean get() { return c.flyBoost; } }, new BoolSet() { public void set(boolean v) { c.flyBoost = v; } },
            false, null, null,
            "Fly Boost Keybind", false, new BoolGet() { public boolean get() { return c.flyBoostKeyEnabled; } }, new BoolSet() { public void set(boolean v) { c.flyBoostKeyEnabled = v; } },
            false, new BoolGet() { public boolean get() { return c.flyBoostKeyExpanded; } }, new BoolSet() { public void set(boolean v) { c.flyBoostKeyExpanded = v; } },
            0
        ));
        if (c.flyBoostKeyExpanded) {
            r.add(Row.keybind("tss_flyKey", "Fly Boost",
                new StrGet() { public String get() { return c.flyBoostKey; } },
                new StrSet() { public void set(String v) { c.flyBoostKey = v; } },
                1
            ));
        }
        r.add(Row.toggleSingle("Toggle Fly Boost", false, new BoolGet() { public boolean get() { return c.toggleFlyBoost; } }, new BoolSet() { public void set(boolean v) { c.toggleFlyBoost = v; } }, 0));
        r.add(Row.intSlider("tss_flyAmt", "Fly Boost Amount", 1, 8, 8,
            new IntGet() { public int get() { return c.flyBoostAmount; } },
            new IntSet() { public void set(int v) { c.flyBoostAmount = v; } },
            0
        ));
    }

    private static void buildZoomRows(List<Row> r, final ModuleConfigs.ZoomConfig c) {
        r.add(Row.keybind("zoom_key", "Zoom Key",
            new StrGet() { public String get() { return c.zoomKey; } },
            new StrSet() { public void set(String v) { c.zoomKey = v; } },
            0
        ));
        r.add(Row.togglePair(
            "Toggle Zoom", false, new BoolGet() { public boolean get() { return c.toggleZoom; } }, new BoolSet() { public void set(boolean v) { c.toggleZoom = v; } },
            "Smooth Camera Movement", false, new BoolGet() { public boolean get() { return c.smoothCameraMovement; } }, new BoolSet() { public void set(boolean v) { c.smoothCameraMovement = v; } },
            0
        ));
        r.add(Row.togglePair(
            "Smooth Zoom In/Out", false, new BoolGet() { public boolean get() { return c.smoothZoomInOut; } }, new BoolSet() { public void set(boolean v) { c.smoothZoomInOut = v; } },
            "Scroll to Zoom", false, new BoolGet() { public boolean get() { return c.scrollToZoom; } }, new BoolSet() { public void set(boolean v) { c.scrollToZoom = v; } },
            0
        ));
        r.add(Row.floatSlider("zoom_scrollSpd", "Scroll Zoom Speed", 0.25f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scrollZoomSpeed; } },
            new FloatSet() { public void set(float v) { c.scrollZoomSpeed = v; } },
            0
        ));
        r.add(Row.intSlider("zoom_level", "Zoom Level", 2, 10, 4,
            new IntGet() { public int get() { return c.zoomLevel; } },
            new IntSet() { public void set(int v) { c.zoomLevel = v; } },
            0
        ));
        r.add(Row.floatSlider("zoom_sens", "Zoomed Sensitivity", 0.1f, 2.0f, 1.0f,
            new FloatGet() { public float get() { return c.zoomedSensitivity; } },
            new FloatSet() { public void set(float v) { c.zoomedSensitivity = v; } },
            0
        ));
    }

    private static void appendBackgroundRows(List<Row> r, String prefix, final ModuleConfigs.HudStyleConfig st, int indent) {
        r.add(Row.togglePair(
            "Static Background Width", false, new BoolGet() { public boolean get() { return st.staticWidth; } }, new BoolSet() { public void set(boolean v) { st.staticWidth = v; } },
            "Static Background Height", false, new BoolGet() { public boolean get() { return st.staticHeight; } }, new BoolSet() { public void set(boolean v) { st.staticHeight = v; } },
            indent
        ));
        r.add(Row.intSlider(prefix + "_bgW", "Background Width", 20, 120, 56,
            new IntGet() { public int get() { return st.bgWidth; } },
            new IntSet() { public void set(int v) { st.bgWidth = v; } },
            indent
        ));
        r.add(Row.intSlider(prefix + "_bgH", "Background Height", 8, 40, 18,
            new IntGet() { public int get() { return st.bgHeight; } },
            new IntSet() { public void set(int v) { st.bgHeight = v; } },
            indent
        ));
        r.add(Row.togglePairExp(
            "Border", false, new BoolGet() { public boolean get() { return st.border; } }, new BoolSet() { public void set(boolean v) { st.border = v; } },
            false, new BoolGet() { public boolean get() { return st.borderExpanded; } }, new BoolSet() { public void set(boolean v) { st.borderExpanded = v; } },
            "Rounded Corners", false, new BoolGet() { public boolean get() { return st.roundedCorners; } }, new BoolSet() { public void set(boolean v) { st.roundedCorners = v; } },
            false, null, null,
            indent
        ));
        if (st.borderExpanded) {
            r.add(Row.floatSlider(prefix + "_bThick", "Border Thickness", 0.0f, 3.0f, 0.5f,
                new FloatGet() { public float get() { return st.borderThickness; } },
                new FloatSet() { public void set(float v) { st.borderThickness = v; } },
                indent + 1
            ));
            r.add(Row.color(prefix + "_bCol", "Border Color", "#9f000000",
                new StrGet() { public String get() { return st.borderColor; } },
                new StrSet() { public void set(String v) { st.borderColor = v; } },
                indent + 1
            ));
        }
        r.add(Row.color(prefix + "_bgCol", "Background Color", "#6f000000",
            new StrGet() { public String get() { return st.bgColor; } },
            new StrSet() { public void set(String v) { st.bgColor = v; } },
            indent
        ));
    }

    private static void buildPotionEffectsRows(List<Row> r, final ModuleConfigs.PotionEffectsConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.selector("pe_mode", "Mode", new String[]{"Normal", "Minimal", "Vanilla"}, "Normal",
            new StrGet() { public String get() { return c.mode; } },
            new StrSet() { public void set(String v) { c.mode = v; } },
            0
        ));
        if ("Normal".equalsIgnoreCase(c.mode)) {
            r.add(Row.togglePair(
                "Show Effect Name", true, new BoolGet() { public boolean get() { return c.showEffectName; } }, new BoolSet() { public void set(boolean v) { c.showEffectName = v; } },
                "Show Effect Duration", true, new BoolGet() { public boolean get() { return c.showEffectDuration; } }, new BoolSet() { public void set(boolean v) { c.showEffectDuration = v; } },
                0
            ));
            r.add(Row.togglePair(
                "Show Effect Amplifier", true, new BoolGet() { public boolean get() { return c.showEffectAmplifier; } }, new BoolSet() { public void set(boolean v) { c.showEffectAmplifier = v; } },
                "Formatted Durations", false, new BoolGet() { public boolean get() { return c.formattedDurations; } }, new BoolSet() { public void set(boolean v) { c.formattedDurations = v; } },
                0
            ));
            r.add(Row.togglePair(
                "Uppercase Potion Names", false, new BoolGet() { public boolean get() { return c.uppercaseNames; } }, new BoolSet() { public void set(boolean v) { c.uppercaseNames = v; } },
                "Reversed Text", false, new BoolGet() { public boolean get() { return c.reversedText; } }, new BoolSet() { public void set(boolean v) { c.reversedText = v; } },
                0
            ));
            r.add(Row.togglePairExp(
                "Show While Typing", true, new BoolGet() { public boolean get() { return c.showWhileTyping; } }, new BoolSet() { public void set(boolean v) { c.showWhileTyping = v; } },
                false, null, null,
                "Blink", true, new BoolGet() { public boolean get() { return c.blink; } }, new BoolSet() { public void set(boolean v) { c.blink = v; } },
                false, new BoolGet() { public boolean get() { return c.blinkExpanded; } }, new BoolSet() { public void set(boolean v) { c.blinkExpanded = v; } },
                0
            ));
        } else if ("Minimal".equalsIgnoreCase(c.mode)) {
            r.add(Row.toggleSingle("Horizontal", false, new BoolGet() { public boolean get() { return c.horizontal; } }, new BoolSet() { public void set(boolean v) { c.horizontal = v; } }, 0));
            r.add(Row.intSlider("pe_tpl", "Tiles Per Line", 1, 10, 4, new IntGet() { public int get() { return c.tilesPerLine; } }, new IntSet() { public void set(int v) { c.tilesPerLine = v; } }, 0));
            r.add(Row.togglePair(
                "Show Effect Duration", true, new BoolGet() { public boolean get() { return c.showEffectDuration; } }, new BoolSet() { public void set(boolean v) { c.showEffectDuration = v; } },
                "Formatted Durations", false, new BoolGet() { public boolean get() { return c.formattedDurations; } }, new BoolSet() { public void set(boolean v) { c.formattedDurations = v; } },
                0
            ));
            r.add(Row.togglePairExp(
                "Show While Typing", true, new BoolGet() { public boolean get() { return c.showWhileTyping; } }, new BoolSet() { public void set(boolean v) { c.showWhileTyping = v; } },
                false, null, null,
                "Blink", true, new BoolGet() { public boolean get() { return c.blink; } }, new BoolSet() { public void set(boolean v) { c.blink = v; } },
                false, new BoolGet() { public boolean get() { return c.blinkExpanded; } }, new BoolSet() { public void set(boolean v) { c.blinkExpanded = v; } },
                0
            ));
        } else {
            r.add(Row.togglePair(
                "Group Good and Bad Effects", true, new BoolGet() { public boolean get() { return c.groupGoodAndBad; } }, new BoolSet() { public void set(boolean v) { c.groupGoodAndBad = v; } },
                "Horizontal", true, new BoolGet() { public boolean get() { return c.horizontal; } }, new BoolSet() { public void set(boolean v) { c.horizontal = v; } },
                0
            ));
            r.add(Row.intSlider("pe_tpl", "Tiles Per Line", 1, 10, 10, new IntGet() { public int get() { return c.tilesPerLine; } }, new IntSet() { public void set(int v) { c.tilesPerLine = v; } }, 0));
            r.add(Row.toggleSingle("Use Vanilla Spacing", false, new BoolGet() { public boolean get() { return c.useVanillaSpacing; } }, new BoolSet() { public void set(boolean v) { c.useVanillaSpacing = v; } }, 0));
            r.add(Row.togglePair(
                "Show Effect Duration", true, new BoolGet() { public boolean get() { return c.showEffectDuration; } }, new BoolSet() { public void set(boolean v) { c.showEffectDuration = v; } },
                "Show Effect Amplifier", true, new BoolGet() { public boolean get() { return c.showEffectAmplifier; } }, new BoolSet() { public void set(boolean v) { c.showEffectAmplifier = v; } },
                0
            ));
            r.add(Row.togglePairExp(
                "Show While Typing", true, new BoolGet() { public boolean get() { return c.showWhileTyping; } }, new BoolSet() { public void set(boolean v) { c.showWhileTyping = v; } },
                false, null, null,
                "Blink", true, new BoolGet() { public boolean get() { return c.blink; } }, new BoolSet() { public void set(boolean v) { c.blink = v; } },
                false, new BoolGet() { public boolean get() { return c.blinkExpanded; } }, new BoolSet() { public void set(boolean v) { c.blinkExpanded = v; } },
                0
            ));
        }
        if (c.blinkExpanded) {
            r.add(Row.intSlider("pe_blinkDur", "Blink Duration (s)", 1, 30, 10, new IntGet() { public int get() { return c.blinkDuration; } }, new IntSet() { public void set(int v) { c.blinkDuration = v; } }, 1));
        }
        r.add(Row.toggleSingle("Show In Inventory", true, new BoolGet() { public boolean get() { return c.showInInventory; } }, new BoolSet() { public void set(boolean v) { c.showInInventory = v; } }, 0));
        r.add(Row.toggleSingle("Hide Potion Status", false, new BoolGet() { public boolean get() { return c.hidePotionStatus; } }, new BoolSet() { public void set(boolean v) { c.hidePotionStatus = v; } }, 0));
        r.add(Row.toggleSingleExp("Effect Duration Bars", false, new BoolGet() { public boolean get() { return c.durationBars; } }, new BoolSet() { public void set(boolean v) { c.durationBars = v; } }, false, new BoolGet() { public boolean get() { return c.durationBarsExpanded; } }, new BoolSet() { public void set(boolean v) { c.durationBarsExpanded = v; } }, 0));
        if (c.durationBarsExpanded) {
            r.add(Row.selector("pe_barPos", "Position", new String[]{"Bottom", "Top", "Left", "Right"}, "Bottom",
                new StrGet() { public String get() { return c.barPosition; } },
                new StrSet() { public void set(String v) { c.barPosition = v; } },
                1
            ));
            r.add(Row.togglePair(
                "Show on HUD Potion Icons", true, new BoolGet() { public boolean get() { return c.barShowOnHudIcons; } }, new BoolSet() { public void set(boolean v) { c.barShowOnHudIcons = v; } },
                "Show in Inventory", true, new BoolGet() { public boolean get() { return c.barShowInInventory; } }, new BoolSet() { public void set(boolean v) { c.barShowInInventory = v; } },
                1
            ));
            r.add(Row.togglePair(
                "Show on Com Hud", false, new BoolGet() { public boolean get() { return c.barShowOnComHud; } }, new BoolSet() { public void set(boolean v) { c.barShowOnComHud = v; } },
                "Gradient", true, new BoolGet() { public boolean get() { return c.barGradient; } }, new BoolSet() { public void set(boolean v) { c.barGradient = v; } },
                1
            ));
            r.add(Row.toggleSingleExp("Custom Color", false, new BoolGet() { public boolean get() { return c.barCustomColor; } }, new BoolSet() { public void set(boolean v) { c.barCustomColor = v; } }, false, new BoolGet() { public boolean get() { return c.barCustomColorExpanded; } }, new BoolSet() { public void set(boolean v) { c.barCustomColorExpanded = v; } }, 1));
            if (c.barCustomColorExpanded) {
                r.add(Row.color("pe_barCol", "Bar Color", "#ff759ee5", new StrGet() { public String get() { return c.barColor; } }, new StrSet() { public void set(String v) { c.barColor = v; } }, 2));
            }
        }
        r.add(Row.section("HUD OPTIONS", 0));
        if ("Vanilla".equalsIgnoreCase(c.mode)) {
            r.add(Row.selector("pe_durPos", "Duration Position", new String[]{"Bottom Left", "Bottom Right", "Top Left", "Top Right", "Bottom", "Top"}, "Bottom Left",
                new StrGet() { public String get() { return c.durationPosition; } },
                new StrSet() { public void set(String v) { c.durationPosition = v; } },
                0
            ));
            r.add(Row.selector("pe_ampPos", "Amplifier Position", new String[]{"Top Right", "Top Left", "Bottom Right", "Bottom Left"}, "Top Right",
                new StrGet() { public String get() { return c.amplifierPosition; } },
                new StrSet() { public void set(String v) { c.amplifierPosition = v; } },
                0
            ));
        }
        r.add(Row.togglePairExp(
            "Show Background", false, new BoolGet() { public boolean get() { return c.style.showBackground; } }, new BoolSet() { public void set(boolean v) { c.style.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return c.style.bgExpanded; } }, new BoolSet() { public void set(boolean v) { c.style.bgExpanded = v; } },
            "Border", false, new BoolGet() { public boolean get() { return c.style.border; } }, new BoolSet() { public void set(boolean v) { c.style.border = v; } },
            false, new BoolGet() { public boolean get() { return c.style.borderExpanded; } }, new BoolSet() { public void set(boolean v) { c.style.borderExpanded = v; } },
            0
        ));
        if (c.style.bgExpanded) {
            appendBackgroundRows(r, "pe", c.style, 1);
        } else if (c.style.borderExpanded) {
            r.add(Row.floatSlider("pe_bThick", "Border Thickness", 0.0f, 3.0f, 0.5f, new FloatGet() { public float get() { return c.style.borderThickness; } }, new FloatSet() { public void set(float v) { c.style.borderThickness = v; } }, 1));
            r.add(Row.color("pe_bCol", "Border Color", "#9f000000", new StrGet() { public String get() { return c.style.borderColor; } }, new StrSet() { public void set(String v) { c.style.borderColor = v; } }, 1));
        }
        r.add(Row.togglePair(
            "Rounded Corners", false, new BoolGet() { public boolean get() { return c.style.roundedCorners; } }, new BoolSet() { public void set(boolean v) { c.style.roundedCorners = v; } },
            "Text Shadow", true, new BoolGet() { public boolean get() { return c.style.textShadow; } }, new BoolSet() { public void set(boolean v) { c.style.textShadow = v; } },
            0
        ));
        if ("Normal".equalsIgnoreCase(c.mode)) {
            r.add(Row.togglePair(
                "Color Name Based on Effect", false, new BoolGet() { public boolean get() { return c.colorNameBasedOnEffect; } }, new BoolSet() { public void set(boolean v) { c.colorNameBasedOnEffect = v; } },
                "Color Info Based on Effect", false, new BoolGet() { public boolean get() { return c.colorInfoBasedOnEffect; } }, new BoolSet() { public void set(boolean v) { c.colorInfoBasedOnEffect = v; } },
                0
            ));
            r.add(Row.color("pe_txtCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.style.textColor; } }, new StrSet() { public void set(String v) { c.style.textColor = v; } }, 0));
        } else {
            r.add(Row.toggleSingle("Color Info Based on Effect", false, new BoolGet() { public boolean get() { return c.colorInfoBasedOnEffect; } }, new BoolSet() { public void set(boolean v) { c.colorInfoBasedOnEffect = v; } }, 0));
        }
        r.add(Row.color("pe_infoCol", "Info Color", "#ffffffff", new StrGet() { public String get() { return c.infoColor; } }, new StrSet() { public void set(String v) { c.infoColor = v; } }, 0));
        r.add(Row.floatSlider("pe_scale", "Scale", 0.5f, 2.0f, 1.0f, new FloatGet() { public float get() { return c.style.scale; } }, new FloatSet() { public void set(float v) { c.style.scale = v; syncScaleToHud("potion_effects", v); } }, 0));

        r.add(Row.section("EXCLUDE POTION EFFECTS", 0));
        r.add(Row.toggleSingle("Permanent Effects", false, new BoolGet() { public boolean get() { return c.excludePermanent; } }, new BoolSet() { public void set(boolean v) { c.excludePermanent = v; } }, 0));
        String[] exNames = {
            "Absorption", "Blindness", "Fire Resistance", "Haste",
            "Health Boost", "Hunger", "Instant Damage", "Instant Health",
            "Invisibility", "Jump Boost", "Mining Fatigue", "Nausea",
            "Night Vision", "Poison", "Regeneration", "Resistance",
            "Saturation", "Slowness", "Speed", "Strength",
            "Water Breathing", "Weakness", "Wither"
        };
        int[] exIds = {22, 15, 12, 3, 21, 17, 7, 6, 14, 8, 4, 9, 16, 19, 10, 11, 23, 2, 1, 5, 13, 18, 20};
        for (int i = 0; i < exIds.length; i += 2) {
            final int idL = exIds[i];
            if (i + 1 < exIds.length) {
                final int idR = exIds[i + 1];
                r.add(Row.togglePair(
                    exNames[i], false, new BoolGet() { public boolean get() { return c.isExcluded(idL); } }, new BoolSet() { public void set(boolean v) { c.setExcluded(idL, v); } },
                    exNames[i + 1], false, new BoolGet() { public boolean get() { return c.isExcluded(idR); } }, new BoolSet() { public void set(boolean v) { c.setExcluded(idR, v); } },
                    0
                ));
            } else {
                r.add(Row.toggleSingle(exNames[i], false, new BoolGet() { public boolean get() { return c.isExcluded(idL); } }, new BoolSet() { public void set(boolean v) { c.setExcluded(idL, v); } }, 0));
            }
        }
    }

    private static void buildDirectionHudRows(List<Row> r, final ModuleConfigs.DirectionHudConfig c) {
        r.add(Row.floatSlider("dh_scale", "Scale", 0.5f, 2.0f, 1.0f, new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; c.style.scale = v; syncScaleToHud("direction_hud", v); } }, 0));
        r.add(Row.section("GENERAL", 0));
        if ("Normal".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.intSlider("dh_width", "Width", 120, 400, 280, new IntGet() { public int get() { return c.width; } }, new IntSet() { public void set(int v) { c.width = v; } }, 0));
            r.add(Row.togglePair(
                "Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; c.style.textShadow = v; } },
                "Bold", false, new BoolGet() { public boolean get() { return c.bold; } }, new BoolSet() { public void set(boolean v) { c.bold = v; } },
                0
            ));
        } else if ("Simple".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.toggleSingle("Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; c.style.textShadow = v; } }, 0));
        }
        if (!"Legacy".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.toggleSingleExp("Show Background", false, new BoolGet() { public boolean get() { return c.style.showBackground; } }, new BoolSet() { public void set(boolean v) { c.style.showBackground = v; } }, false, new BoolGet() { public boolean get() { return c.style.bgExpanded; } }, new BoolSet() { public void set(boolean v) { c.style.bgExpanded = v; } }, 0));
            if (c.style.bgExpanded) {
                appendBackgroundRows(r, "dh", c.style, 1);
            }
        }
        r.add(Row.section("RENDER", 0));
        r.add(Row.selector("dh_style", "HUD Style", new String[]{"Normal", "Legacy", "Simple", "Real Compass"}, "Normal",
            new StrGet() { public String get() { return c.hudStyle; } },
            new StrSet() { public void set(String v) { c.hudStyle = v; } },
            0
        ));
        if ("Normal".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.togglePair(
                "Show With Tab", false, new BoolGet() { public boolean get() { return c.showWithTab; } }, new BoolSet() { public void set(boolean v) { c.showWithTab = v; } },
                "Show Marker", true, new BoolGet() { public boolean get() { return c.showMarker; } }, new BoolSet() { public void set(boolean v) { c.showMarker = v; } },
                0
            ));
            r.add(Row.toggleSingle("Show Marker Value", true, new BoolGet() { public boolean get() { return c.showMarkerValue; } }, new BoolSet() { public void set(boolean v) { c.showMarkerValue = v; } }, 0));
            r.add(Row.selector("dh_wp", "Waypoints", new String[]{"ABOVE", "BELOW", "OFF"}, "ABOVE", new StrGet() { public String get() { return c.waypointsMode; } }, new StrSet() { public void set(String v) { c.waypointsMode = v; } }, 0));
            r.add(Row.selector("dh_tm", "Teammates", new String[]{"ABOVE", "BELOW", "OFF"}, "ABOVE", new StrGet() { public String get() { return c.teammatesMode; } }, new StrSet() { public void set(String v) { c.teammatesMode = v; } }, 0));
            r.add(Row.selector("dh_em", "External Player Markers", new String[]{"ABOVE", "BELOW", "OFF"}, "BELOW", new StrGet() { public String get() { return c.externalMarkersMode; } }, new StrSet() { public void set(String v) { c.externalMarkersMode = v; } }, 0));
        } else if ("Legacy".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.togglePair(
                "Show With Tab", false, new BoolGet() { public boolean get() { return c.showWithTab; } }, new BoolSet() { public void set(boolean v) { c.showWithTab = v; } },
                "Show Marker", true, new BoolGet() { public boolean get() { return c.showMarker; } }, new BoolSet() { public void set(boolean v) { c.showMarker = v; } },
                0
            ));
        } else if ("Simple".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.toggleSingle("Show With Tab", false, new BoolGet() { public boolean get() { return c.showWithTab; } }, new BoolSet() { public void set(boolean v) { c.showWithTab = v; } }, 0));
        } else {
            r.add(Row.toggleSingle("Show With Tab", false, new BoolGet() { public boolean get() { return c.showWithTab; } }, new BoolSet() { public void set(boolean v) { c.showWithTab = v; } }, 0));
            r.add(Row.selector("dh_wp", "Waypoints", new String[]{"ABOVE", "BELOW", "OFF"}, "ABOVE", new StrGet() { public String get() { return c.waypointsMode; } }, new StrSet() { public void set(String v) { c.waypointsMode = v; } }, 0));
            r.add(Row.selector("dh_tm", "Teammates", new String[]{"ABOVE", "BELOW", "OFF"}, "ABOVE", new StrGet() { public String get() { return c.teammatesMode; } }, new StrSet() { public void set(String v) { c.teammatesMode = v; } }, 0));
            r.add(Row.selector("dh_em", "External Player Markers", new String[]{"ABOVE", "BELOW", "OFF"}, "BELOW", new StrGet() { public String get() { return c.externalMarkersMode; } }, new StrSet() { public void set(String v) { c.externalMarkersMode = v; } }, 0));
        }
        r.add(Row.section("COLOR", 0));
        if (!"Legacy".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.color("dh_bgCol", "Background Color", "#6f000000", new StrGet() { public String get() { return c.style.bgColor; } }, new StrSet() { public void set(String v) { c.style.bgColor = v; } }, 0));
            r.add(Row.color("dh_bCol", "Border Color", "#9f000000", new StrGet() { public String get() { return c.style.borderColor; } }, new StrSet() { public void set(String v) { c.style.borderColor = v; } }, 0));
        }
        if ("Normal".equalsIgnoreCase(c.hudStyle) || "Legacy".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.color("dh_mCol", "Marker Color", "#ffffffff", new StrGet() { public String get() { return c.markerColor; } }, new StrSet() { public void set(String v) { c.markerColor = v; } }, 0));
        }
        if ("Legacy".equalsIgnoreCase(c.hudStyle) || "Simple".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.color("dh_dCol", "Direction Color", "#ffffffff", new StrGet() { public String get() { return c.directionColor; } }, new StrSet() { public void set(String v) { c.directionColor = v; } }, 0));
        }
    }

    private static void buildHitColorRows(List<Row> r, final ModuleConfigs.HitColorConfig c) {
        r.add(Row.color("hc_hitCol", "Hit Color", "#66ff0000", new StrGet() { public String get() { return c.hitColor; } }, new StrSet() { public void set(String v) { c.hitColor = v; } }, 0));
        r.add(Row.togglePairExp(
            "Should Color Armor", true, new BoolGet() { public boolean get() { return c.shouldColorArmor; } }, new BoolSet() { public void set(boolean v) { c.shouldColorArmor = v; } },
            false, new BoolGet() { public boolean get() { return c.armorExpanded; } }, new BoolSet() { public void set(boolean v) { c.armorExpanded = v; } },
            "Should Color Held Item", false, new BoolGet() { public boolean get() { return c.shouldColorHeldItem; } }, new BoolSet() { public void set(boolean v) { c.shouldColorHeldItem = v; } },
            false, new BoolGet() { public boolean get() { return c.heldItemExpanded; } }, new BoolSet() { public void set(boolean v) { c.heldItemExpanded = v; } },
            0
        ));
        if (c.armorExpanded) {
            r.add(Row.color("hc_armorCol", "Hit Armor Color", "#66990000", new StrGet() { public String get() { return c.armorColor; } }, new StrSet() { public void set(String v) { c.armorColor = v; } }, 1));
        }
        if (c.heldItemExpanded) {
            r.add(Row.color("hc_heldCol", "Held Item Hit Color", "#66990000", new StrGet() { public String get() { return c.heldItemColor; } }, new StrSet() { public void set(String v) { c.heldItemColor = v; } }, 1));
        }
    }

    private static void buildScoreboardRows(List<Row> r, final ModuleConfigs.ScoreboardConfig c) {
        r.add(Row.floatSlider("sb_scale", "Scale", 0.5f, 2.0f, 1.0f, new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("scoreboard", v); } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Hide Numbers", false, new BoolGet() { public boolean get() { return c.hideNumbers; } }, new BoolSet() { public void set(boolean v) { c.hideNumbers = v; } },
            "Hide Scoreboard", false, new BoolGet() { public boolean get() { return c.hideScoreboard; } }, new BoolSet() { public void set(boolean v) { c.hideScoreboard = v; } },
            0
        ));
        r.add(Row.toggleSingle("Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } }, 0));
        r.add(Row.floatSlider("sb_bThick", "Border Thickness", 0.1f, 4.0f, 0.5f, new FloatGet() { public float get() { return c.borderThickness; } }, new FloatSet() { public void set(float v) { c.borderThickness = v; } }, 0));
        r.add(Row.togglePair(
            "Border", false, new BoolGet() { public boolean get() { return c.border; } }, new BoolSet() { public void set(boolean v) { c.border = v; } },
            "Rounded Corners", false, new BoolGet() { public boolean get() { return c.roundedCorners; } }, new BoolSet() { public void set(boolean v) { c.roundedCorners = v; } },
            0
        ));
        r.add(Row.togglePair(
            "Lock to Vanilla Position", false, new BoolGet() { public boolean get() { return c.lockToVanillaPosition; } }, new BoolSet() { public void set(boolean v) { c.lockToVanillaPosition = v; } },
            "Use Minecraft GUI Scale", false, new BoolGet() { public boolean get() { return c.useMcGuiScale; } }, new BoolSet() { public void set(boolean v) { c.useMcGuiScale = v; } },
            0
        ));
        r.add(Row.section("TOGGLE", 0));
        r.add(Row.keybind("sb_toggleKey", "Toggle Scoreboard", new StrGet() { public String get() { return c.toggleKey; } }, new StrSet() { public void set(String v) { c.toggleKey = v; } }, 0));
        r.add(Row.toggleSingle("Display Toggle Message", true, new BoolGet() { public boolean get() { return c.displayToggleMessage; } }, new BoolSet() { public void set(boolean v) { c.displayToggleMessage = v; } }, 0));
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("sb_bgCol", "Background Color", "#50000000", new StrGet() { public String get() { return c.backgroundColor; } }, new StrSet() { public void set(String v) { c.backgroundColor = v; } }, 0));
        r.add(Row.color("sb_hdrCol", "Header Color", "#50000000", new StrGet() { public String get() { return c.headerColor; } }, new StrSet() { public void set(String v) { c.headerColor = v; } }, 0));
        r.add(Row.color("sb_bCol", "Border Color", "#9f000000", new StrGet() { public String get() { return c.borderColor; } }, new StrSet() { public void set(String v) { c.borderColor = v; } }, 0));
    }

    private static void buildTitlesRows(List<Row> r, final ModuleConfigs.TitlesConfig c) {
        r.add(Row.floatSlider("ti_scale", "Scale", 0.5f, 2.0f, 1.0f, new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("titles", v); } }, 0));
        r.add(Row.togglePairExp(
            "Show in Hud Editor", false, new BoolGet() { public boolean get() { return c.showInHudEditor; } }, new BoolSet() { public void set(boolean v) { c.showInHudEditor = v; } },
            false, new BoolGet() { public boolean get() { return c.previewExpanded; } }, new BoolSet() { public void set(boolean v) { c.previewExpanded = v; } },
            "Keep Title Centered", true, new BoolGet() { public boolean get() { return c.keepTitleCentered; } }, new BoolSet() { public void set(boolean v) { c.keepTitleCentered = v; } },
            false, null, null,
            0
        ));
        if (c.previewExpanded) {
            r.add(Row.textInput("ti_title", "Title", "BED DESTROYED!", new StrGet() { public String get() { return c.previewTitle; } }, new StrSet() { public void set(String v) { c.previewTitle = v; } }, 1));
            r.add(Row.color("ti_titleCol", "Title Color", "#ffff5555", new StrGet() { public String get() { return c.previewTitleColor; } }, new StrSet() { public void set(String v) { c.previewTitleColor = v; } }, 1));
            r.add(Row.textInput("ti_sub", "Subtitle", "You will no longer respawn", new StrGet() { public String get() { return c.previewSubtitle; } }, new StrSet() { public void set(String v) { c.previewSubtitle = v; } }, 1));
            r.add(Row.color("ti_subCol", "Subtitle Color", "#ffffffff", new StrGet() { public String get() { return c.previewSubtitleColor; } }, new StrSet() { public void set(String v) { c.previewSubtitleColor = v; } }, 1));
        }
        r.add(Row.togglePair(
            "Show Title", true, new BoolGet() { public boolean get() { return c.showTitle; } }, new BoolSet() { public void set(boolean v) { c.showTitle = v; } },
            "Show Subtitle", true, new BoolGet() { public boolean get() { return c.showSubtitle; } }, new BoolSet() { public void set(boolean v) { c.showSubtitle = v; } },
            0
        ));
        r.add(Row.togglePair(
            "Lock to Vanilla Position", false, new BoolGet() { public boolean get() { return c.lockToVanillaPosition; } }, new BoolSet() { public void set(boolean v) { c.lockToVanillaPosition = v; } },
            "Use Minecraft GUI Scale", true, new BoolGet() { public boolean get() { return c.useMcGuiScale; } }, new BoolSet() { public void set(boolean v) { c.useMcGuiScale = v; } },
            0
        ));
    }

    private static void buildWaypointsRows(List<Row> r, final ModuleConfigs.WaypointsConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Add from chat", false, new BoolGet() { public boolean get() { return c.addFromChat; } }, new BoolSet() { public void set(boolean v) { c.addFromChat = v; } },
            "Confirm Waypoint Deletion", false, new BoolGet() { public boolean get() { return c.confirmDeletion; } }, new BoolSet() { public void set(boolean v) { c.confirmDeletion = v; } },
            0
        ));
        r.add(Row.textInput("wp_fmt", "Quick Waypoints Name Format", "Waypoint ($X, $Y, $Z)", new StrGet() { public String get() { return c.quickNameFormat; } }, new StrSet() { public void set(String v) { c.quickNameFormat = v; } }, 0));
        r.add(Row.toggleSingleExp(
            "Death Waypoints", false, new BoolGet() { public boolean get() { return c.deathWaypoints; } }, new BoolSet() { public void set(boolean v) { c.deathWaypoints = v; } },
            false, new BoolGet() { public boolean get() { return c.deathWaypointsExpanded; } }, new BoolSet() { public void set(boolean v) { c.deathWaypointsExpanded = v; } },
            0
        ));
        if (c.deathWaypointsExpanded) {
            r.add(Row.toggleSingle("Limit Death Waypoints", false, new BoolGet() { public boolean get() { return c.limitDeathWaypoints; } }, new BoolSet() { public void set(boolean v) { c.limitDeathWaypoints = v; } }, 1));
            r.add(Row.intSlider("wp_maxDeath", "Maximum Death Waypoints", 1, 20, 3, new IntGet() { public int get() { return c.maxDeathWaypoints; } }, new IntSet() { public void set(int v) { c.maxDeathWaypoints = v; } }, 1));
        }

        r.add(Row.section("RENDER", 0));
        r.add(Row.togglePair(
            "Beams", false, new BoolGet() { public boolean get() { return c.beams; } }, new BoolSet() { public void set(boolean v) { c.beams = v; } },
            "Box Borders", false, new BoolGet() { public boolean get() { return c.boxBorders; } }, new BoolSet() { public void set(boolean v) { c.boxBorders = v; } },
            0
        ));
        r.add(Row.toggleSingle("Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } }, 0));
        r.add(Row.floatSlider("wp_pad", "Box Padding", 0.0f, 10.0f, 4.0f, new FloatGet() { public float get() { return c.boxPadding; } }, new FloatSet() { public void set(float v) { c.boxPadding = v; } }, 0));
        r.add(Row.toggleSingle("Show Icons", false, new BoolGet() { public boolean get() { return c.showIcons; } }, new BoolSet() { public void set(boolean v) { c.showIcons = v; } }, 0));
        r.add(Row.floatSlider("wp_lScale", "Label Scale", 0.5f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.labelScale; } }, new FloatSet() { public void set(float v) { c.labelScale = v; } }, 0));
        r.add(Row.floatSlider("wp_iScale", "Text Icon Scale", 0.5f, 3.0f, 1.5f, new FloatGet() { public float get() { return c.textIconScale; } }, new FloatSet() { public void set(float v) { c.textIconScale = v; } }, 0));
        r.add(Row.toggleSingle("Highlight Block", false, new BoolGet() { public boolean get() { return c.highlightBlock; } }, new BoolSet() { public void set(boolean v) { c.highlightBlock = v; } }, 0));
        r.add(Row.floatSlider("wp_lineW", "Block Highlight Line Width", 1.0f, 8.0f, 4.0f, new FloatGet() { public float get() { return c.blockHighlightLineWidth; } }, new FloatSet() { public void set(float v) { c.blockHighlightLineWidth = v; } }, 0));
        r.add(Row.togglePair(
            "Show Distance", false, new BoolGet() { public boolean get() { return c.showDistance; } }, new BoolSet() { public void set(boolean v) { c.showDistance = v; } },
            "Only Show When Looking Near", false, new BoolGet() { public boolean get() { return c.onlyShowWhenLookingNear; } }, new BoolSet() { public void set(boolean v) { c.onlyShowWhenLookingNear = v; } },
            0
        ));

        r.add(Row.section("CONTROLS", 0));
        r.add(Row.keybind("wp_kMenu", "Waypoint Menu", new StrGet() { public String get() { return c.keyMenu; } }, new StrSet() { public void set(String v) { c.keyMenu = v; } }, 0));
        r.add(Row.keybind("wp_kToggle", "Toggle Display of Waypoints", new StrGet() { public String get() { return c.keyToggleDisplay; } }, new StrSet() { public void set(String v) { c.keyToggleDisplay = v; } }, 0));
        r.add(Row.keybind("wp_kCreate", "Create Waypoint", new StrGet() { public String get() { return c.keyCreate; } }, new StrSet() { public void set(String v) { c.keyCreate = v; } }, 0));
        r.add(Row.keybind("wp_kQuick", "Quick-Create Waypoint", new StrGet() { public String get() { return c.keyQuickCreate; } }, new StrSet() { public void set(String v) { c.keyQuickCreate = v; } }, 0));
    }

    private static void buildPingRows(List<Row> r, final ModuleConfigs.PingConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Ping Hud", false, new BoolGet() { public boolean get() { return c.pingHud; } }, new BoolSet() { public void set(boolean v) { c.pingHud = v; } },
            true, new BoolGet() { public boolean get() { return c.pingHudExpanded; } }, new BoolSet() { public void set(boolean v) { c.pingHudExpanded = v; } },
            "Ping Nametag", false, new BoolGet() { public boolean get() { return c.pingNametag; } }, new BoolSet() { public void set(boolean v) { c.pingNametag = v; } },
            true, new BoolGet() { public boolean get() { return c.pingNametagExpanded; } }, new BoolSet() { public void set(boolean v) { c.pingNametagExpanded = v; } },
            0
        ));
        if (c.pingHudExpanded) {
            r.add(Row.floatSlider("pg_scale", "Scale", 0.5f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; c.style.scale = v; syncScaleToHud("ping", v); } }, 1));
            r.add(Row.toggleSingleExp(
                "Icon Mode", false, new BoolGet() { public boolean get() { return c.iconMode; } }, new BoolSet() { public void set(boolean v) { c.iconMode = v; } },
                false, new BoolGet() { public boolean get() { return c.iconModeExpanded; } }, new BoolSet() { public void set(boolean v) { c.iconModeExpanded = v; } },
                1
            ));
            if (c.iconModeExpanded) {
                r.add(Row.toggleSingle("Icon Shadow", false, new BoolGet() { public boolean get() { return c.iconShadow; } }, new BoolSet() { public void set(boolean v) { c.iconShadow = v; } }, 2));
                r.add(Row.color("pg_icCol", "Icon Color", "#ff00ff1b", new StrGet() { public String get() { return c.iconColor; } }, new StrSet() { public void set(String v) { c.iconColor = v; } }, 2));
                r.add(Row.color("pg_icBg", "Icon Background Color", "#ff606060", new StrGet() { public String get() { return c.iconBackgroundColor; } }, new StrSet() { public void set(String v) { c.iconBackgroundColor = v; } }, 2));
                r.add(Row.toggleSingle("Dynamic Icon Color", false, new BoolGet() { public boolean get() { return c.dynamicIconColor; } }, new BoolSet() { public void set(boolean v) { c.dynamicIconColor = v; } }, 2));
            }
            r.add(Row.togglePairExp(
                "Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } },
                false, null, null,
                "Show Background", false, new BoolGet() { public boolean get() { return c.showBackground; } }, new BoolSet() { public void set(boolean v) { c.showBackground = v; } },
                false, new BoolGet() { public boolean get() { return c.bgExpanded; } }, new BoolSet() { public void set(boolean v) { c.bgExpanded = v; } },
                1
            ));
            if (c.bgExpanded) {
                appendBackgroundRows(r, "pg", c.style, 2);
            }
            r.add(Row.toggleSingleExp(
                "Override Ping Text Color", false, new BoolGet() { public boolean get() { return c.overridePingTextColor; } }, new BoolSet() { public void set(boolean v) { c.overridePingTextColor = v; } },
                false, new BoolGet() { public boolean get() { return c.overrideExpanded; } }, new BoolSet() { public void set(boolean v) { c.overrideExpanded = v; } },
                1
            ));
            if (c.overrideExpanded) {
                r.add(Row.color("pg_txCol", "Ping Text Color", "#ffffffff", new StrGet() { public String get() { return c.pingTextColor; } }, new StrSet() { public void set(String v) { c.pingTextColor = v; } }, 2));
                r.add(Row.color("pg_prCol", "Ping Prefix Color", "#ffffffff", new StrGet() { public String get() { return c.pingPrefixColor; } }, new StrSet() { public void set(String v) { c.pingPrefixColor = v; } }, 2));
            }
        }
        if (c.pingNametagExpanded) {
            r.add(Row.toggleSingle("Render Ping Above Names", false, new BoolGet() { public boolean get() { return c.renderPingAboveNames; } }, new BoolSet() { public void set(boolean v) { c.renderPingAboveNames = v; } }, 1));
        }

        r.add(Row.intSlider("pg_int", "Update Interval (sec)", 1, 30, 5, new IntGet() { public int get() { return c.updateIntervalSec; } }, new IntSet() { public void set(int v) { c.updateIntervalSec = v; } }, 0));
        r.add(Row.selector("pg_mode", "Ping Mode", new String[]{"Latest", "Averaged"}, "Latest", new StrGet() { public String get() { return c.pingMode; } }, new StrSet() { public void set(String v) { c.pingMode = v; } }, 0));
        if ("Averaged".equalsIgnoreCase(c.pingMode)) {
            r.add(Row.intSlider("pg_avg", "Averaging Updates", 2, 10, 3, new IntGet() { public int get() { return c.averagingUpdates; } }, new IntSet() { public void set(int v) { c.averagingUpdates = v; } }, 1));
        }
        r.add(Row.toggleSingleExp(
            "Detect Ping Spikes", false, new BoolGet() { public boolean get() { return c.detectPingSpikes; } }, new BoolSet() { public void set(boolean v) { c.detectPingSpikes = v; } },
            false, new BoolGet() { public boolean get() { return c.spikesExpanded; } }, new BoolSet() { public void set(boolean v) { c.spikesExpanded = v; } },
            0
        ));
        if (c.spikesExpanded) {
            r.add(Row.intSlider("pg_mThr", "Medium Threshold (%)", 5, 200, 20, new IntGet() { public int get() { return c.mediumThresholdPct; } }, new IntSet() { public void set(int v) { c.mediumThresholdPct = v; } }, 1));
            r.add(Row.color("pg_mSpk", "Medium Spike Color", "#ffff9100", new StrGet() { public String get() { return c.mediumSpikeColor; } }, new StrSet() { public void set(String v) { c.mediumSpikeColor = v; } }, 1));
            r.add(Row.intSlider("pg_lThr", "Large Threshold (%)", 10, 300, 50, new IntGet() { public int get() { return c.largeThresholdPct; } }, new IntSet() { public void set(int v) { c.largeThresholdPct = v; } }, 1));
            r.add(Row.color("pg_lSpk", "Large Spike Color", "#ffff0000", new StrGet() { public String get() { return c.largeSpikeColor; } }, new StrSet() { public void set(String v) { c.largeSpikeColor = v; } }, 1));
        }

        r.add(Row.section("DISPLAY", 0));
        r.add(Row.togglePairExp(
            "Show Ms", false, new BoolGet() { public boolean get() { return c.showMs; } }, new BoolSet() { public void set(boolean v) { c.showMs = v; } },
            false, null, null,
            "Show Ping Prefix", false, new BoolGet() { public boolean get() { return c.showPingPrefix; } }, new BoolSet() { public void set(boolean v) { c.showPingPrefix = v; } },
            false, new BoolGet() { public boolean get() { return c.prefixExpanded; } }, new BoolSet() { public void set(boolean v) { c.prefixExpanded = v; } },
            0
        ));
        if (c.prefixExpanded) {
            r.add(Row.textInput("pg_pref", "Ping Prefix", "Ping:", new StrGet() { public String get() { return c.pingPrefix; } }, new StrSet() { public void set(String v) { c.pingPrefix = v; } }, 1));
            r.add(Row.color("pg_prefCol", "Ping Prefix Color", "#ffffffff", new StrGet() { public String get() { return c.pingPrefixColor; } }, new StrSet() { public void set(String v) { c.pingPrefixColor = v; } }, 1));
        }
        r.add(Row.toggleSingle("Dynamic Ping Number Color", false, new BoolGet() { public boolean get() { return c.dynamicPingNumberColor; } }, new BoolSet() { public void set(boolean v) { c.dynamicPingNumberColor = v; } }, 0));
        r.add(Row.color("pg_low", "Low Ping Color (< 65)", "#ff55ff55", new StrGet() { public String get() { return c.lowPingColor; } }, new StrSet() { public void set(String v) { c.lowPingColor = v; } }, 0));
        r.add(Row.color("pg_med", "Medium Ping Color (> 65)", "#ffffff55", new StrGet() { public String get() { return c.mediumPingColor; } }, new StrSet() { public void set(String v) { c.mediumPingColor = v; } }, 0));
        r.add(Row.color("pg_hi", "High Ping Color (> 120)", "#ffff5555", new StrGet() { public String get() { return c.highPingColor; } }, new StrSet() { public void set(String v) { c.highPingColor = v; } }, 0));
        r.add(Row.color("pg_ex", "Extremely High Ping Color (> 250)", "#ffaa0000", new StrGet() { public String get() { return c.extremelyHighPingColor; } }, new StrSet() { public void set(String v) { c.extremelyHighPingColor = v; } }, 0));
    }

    private static float rowHeight(RowType t) {
        if (t == RowType.SECTION) return ROW_SECTION_H;
        if (t == RowType.NOTE) return ROW_NOTE_H;
        if (t == RowType.CROSSHAIR_PREVIEW) return 56.0f;
        if (t == RowType.CROSSHAIR_PRESETS) return 23.0f;
        if (t == RowType.CROSSHAIR_GRID) return 96.0f;
        return ROW_ITEM_H;
    }

    private static void cycleSelector(String[] options, StrGet get, StrSet set, int delta, String moduleId, String label) {
        String cur = get.get();
        int idx = 0;
        for (int i = 0; i < options.length; i++) {
            if (options[i].equalsIgnoreCase(cur)) {
                idx = i;
                break;
            }
        }
        String next = options[(idx + delta + options.length) % options.length];
        set.set(next);
        ComRuntime.getProfiles().saveDefaultStore();
        ComDebug.log("module " + moduleId + " option '" + label + "' -> " + next);
    }

    private static void drawCrosshairPreview(ModuleConfigs.CrosshairStyle st, float x, float y, float w, float h, int mx, int my, boolean inClip) {
        int[] sceneColors = {0xFF5D7A42, 0xFF3A2B20, 0xFF472022, 0xFFD9D6A5};
        float mainW = w * 0.72f;
        ComGL.drawRoundedRect(x, y + 1.5f, mainW, h - 3.0f, 2.5f, sceneColors[Math.max(0, Math.min(3, st.previewScene))]);
        ComGL.drawRoundedOutline(x, y + 1.5f, mainW, h - 3.0f, 2.5f, 0.7f, 0x40FFFFFF);
        CrosshairRenderer.renderStyle(st, x + mainW * 0.5f, y + h * 0.5f, 1.35f, false);

        float thumbX = x + mainW + 3.0f;
        float thumbW = w - mainW - 3.0f;
        float thumbH = (h - 3.0f) / 4.0f;
        for (int i = 0; i < 4; i++) {
            float ty = y + 1.5f + i * thumbH;
            ComGL.drawRect(thumbX, ty, thumbW, thumbH - 1.0f, sceneColors[i]);
            if (st.previewScene == i) {
                ComGL.drawRoundedOutline(thumbX, ty, thumbW, thumbH - 1.0f, 0.0f, 1.1f, 0xFFF5C542);
            }
        }
    }

    private static int crosshairDragButton = -1;
    private static int lastGridCol = -1;
    private static int lastGridRow = -1;

    private static void drawCrosshairGrid(ModuleConfigs.CrosshairStyle st, float x, float y, float w, float h, int mx, int my, boolean inClip) {
        float gridS = 84.0f;
        float gx = x + w - gridS - 4.0f;
        float gy = y + (h - gridS) * 0.5f;
        float cell = gridS / 15.0f;

        if (crosshairDragButton >= 0) {
            if (!org.lwjgl.input.Mouse.isButtonDown(crosshairDragButton)) {
                crosshairDragButton = -1;
                lastGridCol = -1;
                lastGridRow = -1;
                ComRuntime.getProfiles().saveDefaultStore();
            } else if (inClip && hit(mx, my, gx, gy, gridS, gridS)) {
                int col = Math.max(0, Math.min(14, (int) (((mx - gx) / gridS) * 15.0f)));
                int rw = Math.max(0, Math.min(14, (int) (((my - gy) / gridS) * 15.0f)));
                char ch = crosshairDragButton == 1 ? '0' : '1';
                paintCrosshairLine(st, lastGridCol < 0 ? col : lastGridCol, lastGridRow < 0 ? rw : lastGridRow, col, rw, ch);
                lastGridCol = col;
                lastGridRow = rw;
            }
        }

        ComFont.bold().drawString("CUSTOM EDITOR", x + 2.0f, y + 6.0f, 6.2f, 0xFFD0D6E0);
        ComFont.regular().drawString("LMB: Draw pixel", x + 2.0f, y + 18.0f, 5.9f, 0xFF9EA6B5);
        ComFont.regular().drawString("RMB: Erase pixel", x + 2.0f, y + 28.0f, 5.9f, 0xFF9EA6B5);

        float btnX = x + 2.0f;
        float btnY = y + 44.0f;
        float btnW = 54.0f;
        float btnH = 13.0f;
        boolean hovClr = inClip && hit(mx, my, btnX, btnY, btnW, btnH);
        ComGL.drawRoundedRect(btnX, btnY, btnW, btnH, 2.5f, hovClr ? 0xCC4A5260 : 0x902C313A);
        ComGL.drawRoundedOutline(btnX, btnY, btnW, btnH, 2.5f, 0.7f, 0x36FFFFFF);
        ComFont.semibold().drawCenteredString("CLEAR", btnX + btnW * 0.5f, btnY + 3.2f, 6.0f, 0xFFFFFFFF);

        float rstY = btnY + 17.0f;
        boolean hovRst = inClip && hit(mx, my, btnX, rstY, btnW, btnH);
        ComGL.drawRoundedRect(btnX, rstY, btnW, btnH, 2.5f, hovRst ? 0xCC4A5260 : 0x902C313A);
        ComGL.drawRoundedOutline(btnX, rstY, btnW, btnH, 2.5f, 0.7f, 0x36FFFFFF);
        ComFont.semibold().drawCenteredString("DEFAULT +", btnX + btnW * 0.5f, rstY + 3.2f, 6.0f, 0xFFFFFFFF);

        ComGL.drawRect(gx, gy, gridS, gridS, 0xFF1A1E24);
        String g = st.customGrid;
        int col = HudRenderer.parseArgb(st.color, 0xFFFFFFFF);
        int hovCol = (inClip && hit(mx, my, gx, gy, gridS, gridS)) ? Math.max(0, Math.min(14, (int) (((mx - gx) / gridS) * 15.0f))) : -1;
        int hovRow = (inClip && hit(mx, my, gx, gy, gridS, gridS)) ? Math.max(0, Math.min(14, (int) (((my - gy) / gridS) * 15.0f))) : -1;
        for (int r = 0; r < 15; r++) {
            for (int c = 0; c < 15; c++) {
                float cx = gx + c * cell;
                float cy = gy + r * cell;
                if (g.charAt(r * 15 + c) == '1') {
                    ComGL.drawRect(cx + 0.35f, cy + 0.35f, cell - 0.7f, cell - 0.7f, col);
                } else {
                    ComGL.drawRect(cx + 0.35f, cy + 0.35f, cell - 0.7f, cell - 0.7f, (r == 7 || c == 7) ? 0x354B5566 : 0x202D3440);
                }
                if (r == hovRow && c == hovCol) {
                    ComGL.drawRoundedOutline(cx + 0.2f, cy + 0.2f, cell - 0.4f, cell - 0.4f, 0.0f, 0.7f, 0xCCFFFFFF);
                }
            }
        }
        ComGL.drawRoundedOutline(gx, gy, gridS, gridS, 0.0f, 0.7f, 0x44FFFFFF);
    }

    private static void paintCrosshairLine(ModuleConfigs.CrosshairStyle st, int x0, int y0, int x1, int y1, char ch) {
        char[] arr = st.customGrid.toCharArray();
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        while (true) {
            if (x0 >= 0 && x0 < 15 && y0 >= 0 && y0 < 15) {
                arr[y0 * 15 + x0] = ch;
            }
            if (x0 == x1 && y0 == y1) break;
            int e2 = err * 2;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
        st.customGrid = new String(arr);
    }

    private static boolean clickCrosshairGrid(Row row, float x, float y, float w, int mx, int my, boolean erase) {
        ModuleConfigs.CrosshairStyle st = row.crossStyle;
        if (!erase) {
            float btnX = x + 2.0f;
            float btnY = y + 44.0f;
            if (hit(mx, my, btnX, btnY, 54.0f, 13.0f)) {
                char[] empty = new char[225];
                for (int i = 0; i < 225; i++) empty[i] = '0';
                st.customGrid = new String(empty);
                ComDebug.log("crosshair custom grid cleared");
                return true;
            }
            if (hit(mx, my, btnX, btnY + 17.0f, 54.0f, 13.0f)) {
                st.customGrid = ModuleConfigs.CrosshairStyle.defaultCrossGrid();
                ComDebug.log("crosshair custom grid reset to default +");
                return true;
            }
        }
        float gridS = 84.0f;
        float gx = x + w - gridS - 4.0f;
        float gy = y + (96.0f - gridS) * 0.5f;
        if (!hit(mx, my, gx, gy, gridS, gridS)) return false;
        int col = Math.max(0, Math.min(14, (int) (((mx - gx) / gridS) * 15.0f)));
        int rw = Math.max(0, Math.min(14, (int) (((my - gy) / gridS) * 15.0f)));
        crosshairDragButton = erase ? 1 : 0;
        lastGridCol = col;
        lastGridRow = rw;
        paintCrosshairLine(st, col, rw, col, rw, erase ? '0' : '1');
        return true;
    }

    private static void buildArmorStatusRows(List<Row> r, final ModuleConfigs.ArmorStatusConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Protection", false, new BoolGet() { public boolean get() { return c.protection; } }, new BoolSet() { public void set(boolean v) { c.protection = v; } },
            true, new BoolGet() { public boolean get() { return c.protectionExpanded; } }, new BoolSet() { public void set(boolean v) { c.protectionExpanded = v; } },
            "Armor Bars", false, new BoolGet() { public boolean get() { return c.armorBars; } }, new BoolSet() { public void set(boolean v) { c.armorBars = v; } },
            true, new BoolGet() { public boolean get() { return c.armorBarsExpanded; } }, new BoolSet() { public void set(boolean v) { c.armorBarsExpanded = v; } },
            0
        ));
        if (c.protectionExpanded) {
            r.add(Row.floatSlider("as_pScale", "Scale", 0.5f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.protectionScale; } }, new FloatSet() { public void set(float v) { c.protectionScale = v; } }, 1));
            r.add(Row.toggleSingle("Only Show In Inventory", false, new BoolGet() { public boolean get() { return c.onlyShowInInventory; } }, new BoolSet() { public void set(boolean v) { c.onlyShowInInventory = v; } }, 1));
            r.add(Row.togglePair("Text Shadow", false, new BoolGet() { public boolean get() { return c.protectionShadow; } }, new BoolSet() { public void set(boolean v) { c.protectionShadow = v; } },
                "Show Background", false, new BoolGet() { public boolean get() { return c.protectionBg; } }, new BoolSet() { public void set(boolean v) { c.protectionBg = v; } }, 1));
            r.add(Row.color("as_pCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.protectionTextColor; } }, new StrSet() { public void set(String v) { c.protectionTextColor = v; } }, 1));
        }
        if (c.armorBarsExpanded) {
            r.add(Row.togglePair("Smart Armor Colors", false, new BoolGet() { public boolean get() { return c.smartArmorColors; } }, new BoolSet() { public void set(boolean v) { c.smartArmorColors = v; } },
                "Show Glint", false, new BoolGet() { public boolean get() { return c.showGlint; } }, new BoolSet() { public void set(boolean v) { c.showGlint = v; } }, 1));
            r.add(Row.toggleSingle("Low Durability Indicator", false, new BoolGet() { public boolean get() { return c.lowDurabilityIndicator; } }, new BoolSet() { public void set(boolean v) { c.lowDurabilityIndicator = v; } }, 1));
        }
        r.add(Row.section("HUD OPTIONS", 0));
        r.add(Row.togglePair("Show Held Item", false, new BoolGet() { public boolean get() { return c.showHeldItem; } }, new BoolSet() { public void set(boolean v) { c.showHeldItem = v; } },
            "Show Helmet", false, new BoolGet() { public boolean get() { return c.showHelmet; } }, new BoolSet() { public void set(boolean v) { c.showHelmet = v; } }, 0));
        r.add(Row.togglePair("Show Chestplate", false, new BoolGet() { public boolean get() { return c.showChestplate; } }, new BoolSet() { public void set(boolean v) { c.showChestplate = v; } },
            "Show Leggings", false, new BoolGet() { public boolean get() { return c.showLeggings; } }, new BoolSet() { public void set(boolean v) { c.showLeggings = v; } }, 0));
        r.add(Row.toggleSingle("Show Boots", false, new BoolGet() { public boolean get() { return c.showBoots; } }, new BoolSet() { public void set(boolean v) { c.showBoots = v; } }, 0));
        r.add(Row.toggleSingle("Move Armor Pieces Individually", false, new BoolGet() { public boolean get() { return c.movePiecesIndividually; } }, new BoolSet() { public void set(boolean v) { c.movePiecesIndividually = v; } }, 0));
        r.add(Row.toggleSingle("Vanilla Mode", false, new BoolGet() { public boolean get() { return c.vanillaMode; } }, new BoolSet() { public void set(boolean v) { c.vanillaMode = v; } }, 0));
        r.add(Row.selector("as_listMode", "List Mode", new String[]{"Vertical", "Horizontal"}, "Vertical",
            new StrGet() { public String get() { return c.listMode; } }, new StrSet() { public void set(String v) { c.listMode = v; } }, 0));
        r.add(Row.togglePair("Item Name", false, new BoolGet() { public boolean get() { return c.itemName; } }, new BoolSet() { public void set(boolean v) { c.itemName = v; } },
            "Item Count", false, new BoolGet() { public boolean get() { return c.itemCount; } }, new BoolSet() { public void set(boolean v) { c.itemCount = v; } }, 0));
        r.add(Row.togglePair("Show While Typing", false, new BoolGet() { public boolean get() { return c.showWhileTyping; } }, new BoolSet() { public void set(boolean v) { c.showWhileTyping = v; } },
            "Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } }, 0));
        r.add(Row.toggleSingleExp("Show Background", false, new BoolGet() { public boolean get() { return c.style.showBackground; } }, new BoolSet() { public void set(boolean v) { c.style.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return c.style.bgExpanded; } }, new BoolSet() { public void set(boolean v) { c.style.bgExpanded = v; } }, 0));
        if (c.style.bgExpanded) appendBackgroundRows(r, "as", c.style, 1);
        r.add(Row.floatSlider("as_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("armor_status", v); } }, 0));

        r.add(Row.section("DAMAGE OPTIONS", 0));
        r.add(Row.selector("as_dmgType", "Damage Display Type", new String[]{"Value", "Percent", "None"}, "Value",
            new StrGet() { public String get() { return c.damageDisplayType; } }, new StrSet() { public void set(String v) { c.damageDisplayType = v; } }, 0));
        r.add(Row.selector("as_dmgPos", "Damage Position", new String[]{"Auto", "Top", "Bottom", "Right", "Left"}, "Auto",
            new StrGet() { public String get() { return c.damagePosition; } }, new StrSet() { public void set(String v) { c.damagePosition = v; } }, 0));
        r.add(Row.togglePair("Show Durability Bar", false, new BoolGet() { public boolean get() { return c.showDurabilityBar; } }, new BoolSet() { public void set(boolean v) { c.showDurabilityBar = v; } },
            "Show Item Damage", false, new BoolGet() { public boolean get() { return c.showItemDamage; } }, new BoolSet() { public void set(boolean v) { c.showItemDamage = v; } }, 0));
        r.add(Row.togglePair("Show Armor Damage", false, new BoolGet() { public boolean get() { return c.showArmorDamage; } }, new BoolSet() { public void set(boolean v) { c.showArmorDamage = v; } },
            "Show Max Damage", false, new BoolGet() { public boolean get() { return c.showMaxDamage; } }, new BoolSet() { public void set(boolean v) { c.showMaxDamage = v; } }, 0));
        r.add(Row.toggleSingle("Hide Unbreakable Damage", false, new BoolGet() { public boolean get() { return c.hideUnbreakableDamage; } }, new BoolSet() { public void set(boolean v) { c.hideUnbreakableDamage = v; } }, 0));
        r.add(Row.selector("as_alertSound", "Break Alert Sound", new String[]{"None", "random.anvil_break", "random.break", "note.pling", "mob.blaze.hit", "random.orb", "random.pop", "ambient.weather.thunder"}, "None",
            new StrGet() { public String get() { return c.breakAlertSound; } }, new StrSet() { public void set(String v) { c.breakAlertSound = v; } }, 0));
        r.add(Row.intSlider("as_alertVol", "Volume", 0, 100, 80,
            new IntGet() { public int get() { return c.breakAlertVolume; } }, new IntSet() { public void set(int v) { c.breakAlertVolume = v; } }, 0));
        r.add(Row.toggleSingleExp("Break Alert Subtitle", false, new BoolGet() { public boolean get() { return c.breakAlertSubtitle; } }, new BoolSet() { public void set(boolean v) { c.breakAlertSubtitle = v; } },
            false, new BoolGet() { public boolean get() { return c.breakAlertSubtitleExpanded; } }, new BoolSet() { public void set(boolean v) { c.breakAlertSubtitleExpanded = v; } }, 0));
        if (c.breakAlertSubtitleExpanded) {
            r.add(Row.textInput("as_alertTxt", "Break Alert Text", "Armor Low!", new StrGet() { public String get() { return c.breakAlertText; } }, new StrSet() { public void set(String v) { c.breakAlertText = v; } }, 1));
            r.add(Row.floatSlider("as_alertDur", "Break Alert Duration", 0.5f, 5.0f, 2.0f, new FloatGet() { public float get() { return c.breakAlertDuration; } }, new FloatSet() { public void set(float v) { c.breakAlertDuration = v; } }, 1));
            r.add(Row.floatSlider("as_alertScale", "Break Alert Scale", 0.5f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.breakAlertScale; } }, new FloatSet() { public void set(float v) { c.breakAlertScale = v; } }, 1));
            r.add(Row.color("as_alertCol", "Break Alert Color", "#ffffff55", new StrGet() { public String get() { return c.breakAlertColor; } }, new StrSet() { public void set(String v) { c.breakAlertColor = v; } }, 1));
        }
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("as_cDef", "Default Damage Value", "#ffffffff", new StrGet() { public String get() { return c.defaultDamageColor; } }, new StrSet() { public void set(String v) { c.defaultDamageColor = v; } }, 0));
        r.add(Row.color("as_cHi", "High Damage Value", "#ff55ff55", new StrGet() { public String get() { return c.highDamageColor; } }, new StrSet() { public void set(String v) { c.highDamageColor = v; } }, 0));
        r.add(Row.color("as_cMed", "Medium Damage Value", "#ffffff55", new StrGet() { public String get() { return c.mediumDamageColor; } }, new StrSet() { public void set(String v) { c.mediumDamageColor = v; } }, 0));
        r.add(Row.color("as_cMedL", "Medium Low Damage Value", "#ffffaa00", new StrGet() { public String get() { return c.mediumLowDamageColor; } }, new StrSet() { public void set(String v) { c.mediumLowDamageColor = v; } }, 0));
        r.add(Row.color("as_cLo", "Low Damage Value", "#ffff5555", new StrGet() { public String get() { return c.lowDamageColor; } }, new StrSet() { public void set(String v) { c.lowDamageColor = v; } }, 0));
        r.add(Row.color("as_cLowest", "Lowest Damage Value", "#ffaa0000", new StrGet() { public String get() { return c.lowestDamageColor; } }, new StrSet() { public void set(String v) { c.lowestDamageColor = v; } }, 0));
        r.add(Row.toggleSingle("Static Damage Colors", false, new BoolGet() { public boolean get() { return c.staticDamageColors; } }, new BoolSet() { public void set(boolean v) { c.staticDamageColors = v; } }, 0));
    }

    private static void buildKeyStrokesRows(List<Row> r, final ModuleConfigs.KeyStrokesConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.selector("ks_mode", "Mode", new String[]{"Grouped", "Individual"}, "Grouped",
            new StrGet() { public String get() { return c.mode; } }, new StrSet() { public void set(String v) { c.mode = v; } }, 0));
        r.add(Row.floatSlider("ks_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("key_strokes", v); } }, 0));
        r.add(Row.togglePairExp(
            "Show Clicks", false, new BoolGet() { public boolean get() { return c.showClicks; } }, new BoolSet() { public void set(boolean v) { c.showClicks = v; } },
            false, new BoolGet() { public boolean get() { return c.showClicksExpanded; } }, new BoolSet() { public void set(boolean v) { c.showClicksExpanded = v; } },
            "Replace Names With Arrows", false, new BoolGet() { public boolean get() { return c.replaceNamesWithArrows; } }, new BoolSet() { public void set(boolean v) { c.replaceNamesWithArrows = v; } },
            false, null, null, 0
        ));
        if (c.showClicksExpanded) {
            r.add(Row.togglePair("Show LMB CPS", false, new BoolGet() { public boolean get() { return c.showLmbCps; } }, new BoolSet() { public void set(boolean v) { c.showLmbCps = v; } },
                "Show RMB CPS", false, new BoolGet() { public boolean get() { return c.showRmbCps; } }, new BoolSet() { public void set(boolean v) { c.showRmbCps = v; } }, 1));
            r.add(Row.toggleSingle("Show Click Counts Only", false, new BoolGet() { public boolean get() { return c.showClickCountsOnly; } }, new BoolSet() { public void set(boolean v) { c.showClickCountsOnly = v; } }, 1));
        }
        r.add(Row.togglePair("Show Movement Keys", false, new BoolGet() { public boolean get() { return c.showMovementKeys; } }, new BoolSet() { public void set(boolean v) { c.showMovementKeys = v; } },
            "Show Space Bar", false, new BoolGet() { public boolean get() { return c.showSpaceBar; } }, new BoolSet() { public void set(boolean v) { c.showSpaceBar = v; } }, 0));
        r.add(Row.togglePairExp(
            "Show Mouse Tracker", false, new BoolGet() { public boolean get() { return c.showMouseTracker; } }, new BoolSet() { public void set(boolean v) { c.showMouseTracker = v; } },
            false, new BoolGet() { public boolean get() { return c.mouseTrackerExpanded; } }, new BoolSet() { public void set(boolean v) { c.mouseTrackerExpanded = v; } },
            "Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } },
            false, null, null, 0
        ));
        if (c.mouseTrackerExpanded) {
            r.add(Row.selector("ks_mtStyle", "Mouse Tracker Style", new String[]{"Compact", "Half", "Full"}, "Compact",
                new StrGet() { public String get() { return c.mouseTrackerStyle; } }, new StrSet() { public void set(String v) { c.mouseTrackerStyle = v; } }, 1));
            r.add(Row.color("ks_mtCol", "Mouse Tracker Color", "#ffffffff", new StrGet() { public String get() { return c.mouseTrackerColor; } }, new StrSet() { public void set(String v) { c.mouseTrackerColor = v; } }, 1));
            r.add(Row.floatSlider("ks_mtDot", "Mouse Tracker Dot Size", 0.5f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.mouseTrackerDotSize; } }, new FloatSet() { public void set(float v) { c.mouseTrackerDotSize = v; } }, 1));
            r.add(Row.floatSlider("ks_mtSens", "Mouse Tracker Sensitivity", 0.25f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.mouseTrackerSensitivity; } }, new FloatSet() { public void set(float v) { c.mouseTrackerSensitivity = v; } }, 1));
            r.add(Row.toggleSingle("Track in Menus", false, new BoolGet() { public boolean get() { return c.trackInMenus; } }, new BoolSet() { public void set(boolean v) { c.trackInMenus = v; } }, 1));
        }
        r.add(Row.togglePair("Border", false, new BoolGet() { public boolean get() { return c.border; } }, new BoolSet() { public void set(boolean v) { c.border = v; } },
            "Rounded Corners", false, new BoolGet() { public boolean get() { return c.roundedCorners; } }, new BoolSet() { public void set(boolean v) { c.roundedCorners = v; } }, 0));
        r.add(Row.toggleSingleExp("Animate", false, new BoolGet() { public boolean get() { return c.animate; } }, new BoolSet() { public void set(boolean v) { c.animate = v; } },
            false, new BoolGet() { public boolean get() { return c.animateExpanded; } }, new BoolSet() { public void set(boolean v) { c.animateExpanded = v; } }, 0));
        if (c.animateExpanded) {
            r.add(Row.selector("ks_animType", "Animation Type", new String[]{"Stacked", "Replace"}, "Stacked", new StrGet() { public String get() { return c.animationType; } }, new StrSet() { public void set(String v) { c.animationType = v; } }, 1));
            r.add(Row.floatSlider("ks_animDur", "Animation Duration", 0.1f, 2.0f, 0.5f, new FloatGet() { public float get() { return c.animationDuration; } }, new FloatSet() { public void set(float v) { c.animationDuration = v; } }, 1));
        }
        r.add(Row.floatSlider("ks_bThick", "Border Thickness", 0.0f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.borderThickness; } }, new FloatSet() { public void set(float v) { c.borderThickness = v; } }, 0));
        r.add(Row.floatSlider("ks_boxSz", "Box Size", 12.0f, 30.0f, 18.0f, new FloatGet() { public float get() { return c.boxSize; } }, new FloatSet() { public void set(float v) { c.boxSize = v; } }, 0));
        r.add(Row.color("ks_bCol", "Border Color", "#ffffffff", new StrGet() { public String get() { return c.borderColor; } }, new StrSet() { public void set(String v) { c.borderColor = v; } }, 0));
        r.add(Row.color("ks_tCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.textColor; } }, new StrSet() { public void set(String v) { c.textColor = v; } }, 0));
        r.add(Row.color("ks_tpCol", "Text Color (Pressed)", "#ff000000", new StrGet() { public String get() { return c.textColorPressed; } }, new StrSet() { public void set(String v) { c.textColorPressed = v; } }, 0));
        r.add(Row.color("ks_bgCol", "Background Color", "#6f000000", new StrGet() { public String get() { return c.bgColor; } }, new StrSet() { public void set(String v) { c.bgColor = v; } }, 0));
        r.add(Row.color("ks_bgpCol", "Background Color (Pressed)", "#6fffffff", new StrGet() { public String get() { return c.bgColorPressed; } }, new StrSet() { public void set(String v) { c.bgColorPressed = v; } }, 0));
        r.add(Row.intSlider("ks_fade", "Key Fade Delay", 0, 300, 75, new IntGet() { public int get() { return c.keyFadeDelay; } }, new IntSet() { public void set(int v) { c.keyFadeDelay = v; } }, 0));
        r.add(Row.floatSlider("ks_sbThick", "Spacebar Thickness", 0.5f, 2.5f, 1.0f, new FloatGet() { public float get() { return c.spacebarThickness; } }, new FloatSet() { public void set(float v) { c.spacebarThickness = v; } }, 0));
    }

    private static void buildCoordinatesRows(List<Row> r, final ModuleConfigs.CoordinatesConfig c) {
        r.add(Row.floatSlider("co_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; c.style.scale = v; syncScaleToHud("coordinates", v); } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "X Coordinate", false, new BoolGet() { public boolean get() { return c.showX; } }, new BoolSet() { public void set(boolean v) { c.showX = v; } },
            true, new BoolGet() { public boolean get() { return c.xExpanded; } }, new BoolSet() { public void set(boolean v) { c.xExpanded = v; } },
            "Y Coordinate", false, new BoolGet() { public boolean get() { return c.showY; } }, new BoolSet() { public void set(boolean v) { c.showY = v; } },
            true, new BoolGet() { public boolean get() { return c.yExpanded; } }, new BoolSet() { public void set(boolean v) { c.yExpanded = v; } }, 0
        ));
        if (c.xExpanded) {
            r.add(Row.toggleSingle("Show Label", false, new BoolGet() { public boolean get() { return c.xShowLabel; } }, new BoolSet() { public void set(boolean v) { c.xShowLabel = v; } }, 1));
            r.add(Row.color("co_xl", "Label Color", "#ffffffff", new StrGet() { public String get() { return c.xLabelColor; } }, new StrSet() { public void set(String v) { c.xLabelColor = v; } }, 1));
            r.add(Row.color("co_xt", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.xTextColor; } }, new StrSet() { public void set(String v) { c.xTextColor = v; } }, 1));
        }
        if (c.yExpanded) {
            r.add(Row.toggleSingle("Show Label", false, new BoolGet() { public boolean get() { return c.yShowLabel; } }, new BoolSet() { public void set(boolean v) { c.yShowLabel = v; } }, 1));
            r.add(Row.color("co_yl", "Label Color", "#ffffffff", new StrGet() { public String get() { return c.yLabelColor; } }, new StrSet() { public void set(String v) { c.yLabelColor = v; } }, 1));
            r.add(Row.color("co_yt", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.yTextColor; } }, new StrSet() { public void set(String v) { c.yTextColor = v; } }, 1));
        }
        r.add(Row.togglePairExp(
            "Z Coordinate", false, new BoolGet() { public boolean get() { return c.showZ; } }, new BoolSet() { public void set(boolean v) { c.showZ = v; } },
            true, new BoolGet() { public boolean get() { return c.zExpanded; } }, new BoolSet() { public void set(boolean v) { c.zExpanded = v; } },
            "C (Active Renderers)", false, new BoolGet() { public boolean get() { return c.showC; } }, new BoolSet() { public void set(boolean v) { c.showC = v; } },
            true, new BoolGet() { public boolean get() { return c.cExpanded; } }, new BoolSet() { public void set(boolean v) { c.cExpanded = v; } }, 0
        ));
        if (c.zExpanded) {
            r.add(Row.toggleSingle("Show Label", false, new BoolGet() { public boolean get() { return c.zShowLabel; } }, new BoolSet() { public void set(boolean v) { c.zShowLabel = v; } }, 1));
            r.add(Row.color("co_zl", "Label Color", "#ffffffff", new StrGet() { public String get() { return c.zLabelColor; } }, new StrSet() { public void set(String v) { c.zLabelColor = v; } }, 1));
            r.add(Row.color("co_zt", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.zTextColor; } }, new StrSet() { public void set(String v) { c.zTextColor = v; } }, 1));
        }
        if (c.cExpanded) {
            r.add(Row.toggleSingle("Show Label", false, new BoolGet() { public boolean get() { return c.cShowLabel; } }, new BoolSet() { public void set(boolean v) { c.cShowLabel = v; } }, 1));
            r.add(Row.color("co_cl", "Label Color", "#ffffffff", new StrGet() { public String get() { return c.cLabelColor; } }, new StrSet() { public void set(String v) { c.cLabelColor = v; } }, 1));
            r.add(Row.color("co_ct", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.cTextColor; } }, new StrSet() { public void set(String v) { c.cTextColor = v; } }, 1));
        }
        r.add(Row.togglePairExp(
            "Direction", false, new BoolGet() { public boolean get() { return c.showDirection; } }, new BoolSet() { public void set(boolean v) { c.showDirection = v; } },
            true, new BoolGet() { public boolean get() { return c.dirExpanded; } }, new BoolSet() { public void set(boolean v) { c.dirExpanded = v; } },
            "Biome", false, new BoolGet() { public boolean get() { return c.showBiome; } }, new BoolSet() { public void set(boolean v) { c.showBiome = v; } },
            true, new BoolGet() { public boolean get() { return c.biomeExpanded; } }, new BoolSet() { public void set(boolean v) { c.biomeExpanded = v; } }, 0
        ));
        if (c.dirExpanded) {
            r.add(Row.togglePair("Show Label", false, new BoolGet() { public boolean get() { return c.dirShowLabel; } }, new BoolSet() { public void set(boolean v) { c.dirShowLabel = v; } },
                "Show Cardinal Direction", false, new BoolGet() { public boolean get() { return c.dirShowCardinal; } }, new BoolSet() { public void set(boolean v) { c.dirShowCardinal = v; } }, 1));
            r.add(Row.toggleSingle("Show Direction Modification", false, new BoolGet() { public boolean get() { return c.dirShowMod; } }, new BoolSet() { public void set(boolean v) { c.dirShowMod = v; } }, 1));
            r.add(Row.color("co_dl", "Label Color", "#ffffffff", new StrGet() { public String get() { return c.dirLabelColor; } }, new StrSet() { public void set(String v) { c.dirLabelColor = v; } }, 1));
            r.add(Row.color("co_dt", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.dirTextColor; } }, new StrSet() { public void set(String v) { c.dirTextColor = v; } }, 1));
        }
        if (c.biomeExpanded) {
            r.add(Row.togglePair("Show Label", false, new BoolGet() { public boolean get() { return c.biomeShowLabel; } }, new BoolSet() { public void set(boolean v) { c.biomeShowLabel = v; } },
                "Use Preset Biome Colors", false, new BoolGet() { public boolean get() { return c.biomeUsePresetColors; } }, new BoolSet() { public void set(boolean v) { c.biomeUsePresetColors = v; } }, 1));
            r.add(Row.color("co_bl", "Label Color", "#ffffffff", new StrGet() { public String get() { return c.biomeLabelColor; } }, new StrSet() { public void set(String v) { c.biomeLabelColor = v; } }, 1));
            r.add(Row.color("co_bt", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.biomeTextColor; } }, new StrSet() { public void set(String v) { c.biomeTextColor = v; } }, 1));
        }
        r.add(Row.selector("co_listMode", "List Mode", new String[]{"Horizontal", "Vertical"}, "Horizontal",
            new StrGet() { public String get() { return c.listMode; } }, new StrSet() { public void set(String v) { c.listMode = v; } }, 0));
        r.add(Row.togglePair("Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } },
            "Show While Typing", false, new BoolGet() { public boolean get() { return c.showWhileTyping; } }, new BoolSet() { public void set(boolean v) { c.showWhileTyping = v; } }, 0));
        r.add(Row.toggleSingleExp("Show Background", false, new BoolGet() { public boolean get() { return c.style.showBackground; } }, new BoolSet() { public void set(boolean v) { c.style.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return c.style.bgExpanded; } }, new BoolSet() { public void set(boolean v) { c.style.bgExpanded = v; } }, 0));
        if (c.style.bgExpanded) appendBackgroundRows(r, "co", c.style, 1);
        r.add(Row.keybind("co_copyKey", "Copy Coords To Clipboard", new StrGet() { public String get() { return c.copyKey; } }, new StrSet() { public void set(String v) { c.copyKey = v; } }, 0));
        r.add(Row.togglePairExp(
            "Decimal Coordinates", false, new BoolGet() { public boolean get() { return c.decimalCoords; } }, new BoolSet() { public void set(boolean v) { c.decimalCoords = v; } },
            false, new BoolGet() { public boolean get() { return c.decimalExpanded; } }, new BoolSet() { public void set(boolean v) { c.decimalExpanded = v; } },
            "Move each coordinate individually", false, new BoolGet() { public boolean get() { return c.moveIndividually; } }, new BoolSet() { public void set(boolean v) { c.moveIndividually = v; } },
            false, null, null, 0
        ));
        if (c.decimalExpanded) {
            r.add(Row.intSlider("co_decPl", "Decimal Places", 1, 4, 2, new IntGet() { public int get() { return c.decimalPlaces; } }, new IntSet() { public void set(int v) { c.decimalPlaces = v; } }, 1));
        }
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("co_bgCol", "Background Color", "#6f000000", new StrGet() { public String get() { return c.style.bgColor; } }, new StrSet() { public void set(String v) { c.style.bgColor = v; } }, 0));
        r.add(Row.color("co_bdCol", "Border Color", "#9f000000", new StrGet() { public String get() { return c.style.borderColor; } }, new StrSet() { public void set(String v) { c.style.borderColor = v; } }, 0));
    }

    private static void buildDayCounterRows(List<Row> r, final ModuleConfigs.DayCounterConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("dc_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } }, new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("day_counter", v); } }, 0));
        r.add(Row.section("SETTINGS", 0));
        r.add(Row.toggleSingle("Use Day Cycle Time", false, new BoolGet() { public boolean get() { return c.useDayCycleTime; } }, new BoolSet() { public void set(boolean v) { c.useDayCycleTime = v; } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Background", false, new BoolGet() { public boolean get() { return st.showBackground; } }, new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return st.bgExpanded; } }, new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 0
        ));
        if (st.bgExpanded) appendBackgroundRows(r, "dc", st, 1);
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("dc_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 0));
    }

    private static void buildCrosshairRows(List<Row> r, final ModuleConfigs.CrosshairConfig c) {
        r.add(Row.togglePairExp(
            "Normal Crosshair", false, new BoolGet() { public boolean get() { return c.normalEnabled; } }, new BoolSet() { public void set(boolean v) { c.normalEnabled = v; } },
            true, new BoolGet() { public boolean get() { return c.normalExpanded; } }, new BoolSet() { public void set(boolean v) { c.normalExpanded = v; } },
            "Custom Friendly Crosshair", false, new BoolGet() { public boolean get() { return c.friendlyEnabled; } }, new BoolSet() { public void set(boolean v) { c.friendlyEnabled = v; } },
            true, new BoolGet() { public boolean get() { return c.friendlyExpanded; } }, new BoolSet() { public void set(boolean v) { c.friendlyExpanded = v; } }, 0
        ));
        if (c.normalExpanded) {
            appendCrosshairStyleRows(r, "ch_n", c.normal, 1);
        }
        if (c.friendlyExpanded) {
            appendCrosshairStyleRows(r, "ch_f", c.friendly, 1);
        }
        r.add(Row.togglePairExp(
            "Custom Enemy Crosshair", false, new BoolGet() { public boolean get() { return c.enemyEnabled; } }, new BoolSet() { public void set(boolean v) { c.enemyEnabled = v; } },
            true, new BoolGet() { public boolean get() { return c.enemyExpanded; } }, new BoolSet() { public void set(boolean v) { c.enemyExpanded = v; } },
            "Show Crosshair In Third Person", false, new BoolGet() { public boolean get() { return c.showInThirdPerson; } }, new BoolSet() { public void set(boolean v) { c.showInThirdPerson = v; } },
            false, null, null, 0
        ));
        if (c.enemyExpanded) {
            appendCrosshairStyleRows(r, "ch_e", c.enemy, 1);
        }
    }

    private static void appendCrosshairStyleRows(List<Row> r, String p, final ModuleConfigs.CrosshairStyle s, int indent) {
        r.add(Row.section("PREVIEW", indent));
        r.add(Row.crosshair(RowType.CROSSHAIR_PREVIEW, s, indent));
        r.add(Row.section("GENERAL", indent));
        r.add(Row.crosshair(RowType.CROSSHAIR_TABS, s, indent));
        if (s.tab == 1) {
            r.add(Row.crosshair(RowType.CROSSHAIR_PRESETS, s, indent));
        } else if (s.tab == 2) {
            r.add(Row.crosshair(RowType.CROSSHAIR_GRID, s, indent));
        } else {
            r.add(Row.selector(p + "_shape", "Shape", CrosshairRenderer.SHAPES, "Cross",
                new StrGet() { public String get() { return s.shape; } }, new StrSet() { public void set(String v) { s.shape = v; } }, indent));
            r.add(Row.intSlider(p + "_gap", "Gap", 0, 10, 0, new IntGet() { public int get() { return s.gap; } }, new IntSet() { public void set(int v) { s.gap = v; } }, indent));
            r.add(Row.intSlider(p + "_th", "Thickness", 1, 5, 1, new IntGet() { public int get() { return s.thickness; } }, new IntSet() { public void set(int v) { s.thickness = v; } }, indent));
            r.add(Row.intSlider(p + "_w", "Width", 1, 16, 4, new IntGet() { public int get() { return s.width; } }, new IntSet() { public void set(int v) { s.width = v; } }, indent));
            r.add(Row.intSlider(p + "_h", "Height", 1, 16, 4, new IntGet() { public int get() { return s.height; } }, new IntSet() { public void set(int v) { s.height = v; } }, indent));
            r.add(Row.toggleSingleExp("Crosshair Dot", false, new BoolGet() { public boolean get() { return s.crosshairDot; } }, new BoolSet() { public void set(boolean v) { s.crosshairDot = v; } },
                false, new BoolGet() { public boolean get() { return s.dotExpanded; } }, new BoolSet() { public void set(boolean v) { s.dotExpanded = v; } }, indent));
            if (s.dotExpanded) {
                r.add(Row.intSlider(p + "_dotSz", "Dot Size", 1, 4, 1, new IntGet() { public int get() { return s.dotSize; } }, new IntSet() { public void set(int v) { s.dotSize = v; } }, indent + 1));
                r.add(Row.color(p + "_dotCol", "Dot Color", "#ffffffff", new StrGet() { public String get() { return s.dotColor; } }, new StrSet() { public void set(String v) { s.dotColor = v; } }, indent + 1));
            }
        }
        r.add(Row.color(p + "_col", "Crosshair Color", "#ffffffff", new StrGet() { public String get() { return s.color; } }, new StrSet() { public void set(String v) { s.color = v; } }, indent));
        r.add(Row.toggleSingleExp("Outline", false, new BoolGet() { public boolean get() { return s.outline; } }, new BoolSet() { public void set(boolean v) { s.outline = v; } },
            false, new BoolGet() { public boolean get() { return s.outlineExpanded; } }, new BoolSet() { public void set(boolean v) { s.outlineExpanded = v; } }, indent));
        if (s.outlineExpanded) {
            r.add(Row.intSlider(p + "_oTh", "Outline Thickness", 1, 3, 1, new IntGet() { public int get() { return s.outlineThickness; } }, new IntSet() { public void set(int v) { s.outlineThickness = v; } }, indent + 1));
            r.add(Row.color(p + "_oCol", "Outline Color", "#ff000000", new StrGet() { public String get() { return s.outlineColor; } }, new StrSet() { public void set(String v) { s.outlineColor = v; } }, indent + 1));
        }
        r.add(Row.section("EXTRA RENDER OPTIONS", indent));
        r.add(Row.togglePair("Vanilla Blending", false, new BoolGet() { public boolean get() { return s.vanillaBlending; } }, new BoolSet() { public void set(boolean v) { s.vanillaBlending = v; } },
            "Health Color Shift", false, new BoolGet() { public boolean get() { return s.healthColorShift; } }, new BoolSet() { public void set(boolean v) { s.healthColorShift = v; } }, indent));
        r.add(Row.togglePair("Dynamic Bow", false, new BoolGet() { public boolean get() { return s.dynamicBow; } }, new BoolSet() { public void set(boolean v) { s.dynamicBow = v; } },
            "Dynamic Attack", false, new BoolGet() { public boolean get() { return s.dynamicAttack; } }, new BoolSet() { public void set(boolean v) { s.dynamicAttack = v; } }, indent));
        r.add(Row.togglePair("Visible in Spectator", false, new BoolGet() { public boolean get() { return s.visibleInSpectator; } }, new BoolSet() { public void set(boolean v) { s.visibleInSpectator = v; } },
            "Use Custom Scale", false, new BoolGet() { public boolean get() { return s.useCustomScale; } }, new BoolSet() { public void set(boolean v) { s.useCustomScale = v; } }, indent));
        if (s.useCustomScale) {
            r.add(Row.floatSlider(p + "_cSc", "Custom Scale", 0.5f, 3.0f, 1.0f, new FloatGet() { public float get() { return s.customScale; } }, new FloatSet() { public void set(float v) { s.customScale = v; } }, indent + 1));
        }
    }

    private static float computeTotalHeight(List<Row> rows) {
        float h = 0.0f;
        for (int i = 0; i < rows.size(); i++) {
            h += rowHeight(rows.get(i).type) + ROW_GAP;
        }
        return h;
    }

    private static String truncate(String s, int max) {
        if (s == null || s.length() <= max) {
            return s == null ? "" : s;
        }
        return s.substring(0, Math.max(0, max - 2)) + "..";
    }

    private static String truncateByPx(String s, float maxPx, float size) {
        if (s == null || ComFont.medium().getWidth(s, size) <= maxPx) {
            return s == null ? "" : s;
        }
        String out = s;
        while (out.length() > 3 && ComFont.medium().getWidth(out + "..", size) > maxPx) {
            out = out.substring(0, out.length() - 1);
        }
        return out + "..";
    }

    private static boolean isHexChar(char c) {
        return c == '#' || (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static boolean hit(int mx, int my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static final class Row {
        RowType type;
        String id;
        String label;
        String rightLabel;
        String placeholder;
        int indent;
        boolean badge17;
        boolean rightBadge17;
        boolean expandGear;
        boolean rightExpandGear;
        BoolGet boolGet;
        BoolSet boolSet;
        BoolGet rightBoolGet;
        BoolSet rightBoolSet;
        BoolGet expandGet;
        BoolSet expandSet;
        BoolGet rightExpandGet;
        BoolSet rightExpandSet;
        IntGet intGet;
        IntSet intSet;
        FloatGet floatGet;
        FloatSet floatSet;
        StrGet strGet;
        StrSet strSet;
        String[] options;
        ModuleConfigs.CrosshairStyle crossStyle;
        float min;
        float max;
        boolean isFloat;
        int defaultInt;
        float defaultFloat;
        String defaultStr;

        static Row note(String text) {
            Row r = new Row();
            r.type = RowType.NOTE;
            r.label = text;
            return r;
        }

        static Row section(String title, int indent) {
            Row r = new Row();
            r.type = RowType.SECTION;
            r.label = title;
            r.indent = indent;
            return r;
        }

        static Row toggleSingle(String label, boolean badge17, BoolGet get, BoolSet set, int indent) {
            Row r = new Row();
            r.type = RowType.TOGGLE_SINGLE;
            r.label = label;
            r.badge17 = badge17;
            r.boolGet = get;
            r.boolSet = set;
            r.indent = indent;
            return r;
        }

        static Row toggleSingleExp(String label, boolean badge17, BoolGet get, BoolSet set, boolean gear, BoolGet expGet, BoolSet expSet, int indent) {
            Row r = toggleSingle(label, badge17, get, set, indent);
            r.expandGear = gear;
            r.expandGet = expGet;
            r.expandSet = expSet;
            return r;
        }

        static Row togglePair(String lLabel, boolean l17, BoolGet lGet, BoolSet lSet, String rLabel, boolean r17, BoolGet rGet, BoolSet rSet, int indent) {
            Row r = new Row();
            r.type = RowType.TOGGLE_PAIR;
            r.label = lLabel;
            r.badge17 = l17;
            r.boolGet = lGet;
            r.boolSet = lSet;
            r.rightLabel = rLabel;
            r.rightBadge17 = r17;
            r.rightBoolGet = rGet;
            r.rightBoolSet = rSet;
            r.indent = indent;
            return r;
        }

        static Row togglePairExp(
            String lLabel, boolean l17, BoolGet lGet, BoolSet lSet, boolean lGear, BoolGet lExpGet, BoolSet lExpSet,
            String rLabel, boolean r17, BoolGet rGet, BoolSet rSet, boolean rGear, BoolGet rExpGet, BoolSet rExpSet,
            int indent
        ) {
            Row r = togglePair(lLabel, l17, lGet, lSet, rLabel, r17, rGet, rSet, indent);
            r.expandGear = lGear;
            r.expandGet = lExpGet;
            r.expandSet = lExpSet;
            r.rightExpandGear = rGear;
            r.rightExpandGet = rExpGet;
            r.rightExpandSet = rExpSet;
            return r;
        }

        static Row intSlider(String id, String label, int min, int max, int def, IntGet get, IntSet set, int indent) {
            Row r = new Row();
            r.type = RowType.SLIDER;
            r.id = id;
            r.label = label;
            r.min = min;
            r.max = max;
            r.isFloat = false;
            r.defaultInt = def;
            r.intGet = get;
            r.intSet = set;
            r.indent = indent;
            return r;
        }

        static Row floatSlider(String id, String label, float min, float max, float def, FloatGet get, FloatSet set, int indent) {
            Row r = new Row();
            r.type = RowType.SLIDER;
            r.id = id;
            r.label = label;
            r.min = min;
            r.max = max;
            r.isFloat = true;
            r.defaultFloat = def;
            r.floatGet = get;
            r.floatSet = set;
            r.indent = indent;
            return r;
        }

        static Row color(String id, String label, String def, StrGet get, StrSet set, int indent) {
            Row r = new Row();
            r.type = RowType.COLOR;
            r.id = id;
            r.label = label;
            r.defaultStr = def;
            r.strGet = get;
            r.strSet = set;
            r.indent = indent;
            return r;
        }

        static Row keybind(String id, String label, StrGet get, StrSet set, int indent) {
            Row r = new Row();
            r.type = RowType.KEYBIND;
            r.id = id;
            r.label = label;
            r.strGet = get;
            r.strSet = set;
            r.indent = indent;
            return r;
        }

        static Row textInput(String id, String label, String placeholder, StrGet get, StrSet set, int indent) {
            Row r = new Row();
            r.type = RowType.TEXT_INPUT;
            r.id = id;
            r.label = label;
            r.placeholder = placeholder;
            r.strGet = get;
            r.strSet = set;
            r.indent = indent;
            return r;
        }

        static Row selector(String id, String label, String[] options, String def, StrGet get, StrSet set, int indent) {
            Row r = new Row();
            r.type = RowType.SELECTOR;
            r.id = id;
            r.label = label;
            r.options = options;
            r.defaultStr = def;
            r.strGet = get;
            r.strSet = set;
            r.indent = indent;
            return r;
        }

        static Row crosshair(RowType type, ModuleConfigs.CrosshairStyle style, int indent) {
            Row r = new Row();
            r.type = type;
            r.crossStyle = style;
            r.indent = indent;
            return r;
        }
    }
}