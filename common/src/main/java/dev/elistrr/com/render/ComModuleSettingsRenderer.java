package dev.elistrr.com.render;

import dev.elistrr.com.module.runtime.KeyHandling;
import dev.elistrr.com.ComConstants;
import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.module.ModuleMeta;
import dev.elistrr.com.module.ModuleRegistry;
import dev.elistrr.com.module.runtime.CrosshairRenderer;
import dev.elistrr.com.module.runtime.HudRenderer;
import dev.elistrr.com.render.SettingRows.Row;
import dev.elistrr.com.render.SettingRows.RowType;
import dev.elistrr.com.render.SettingRows.StrGet;
import dev.elistrr.com.render.SettingRows.StrSet;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

import static dev.elistrr.com.render.CrosshairEditor.clickCrosshairGrid;
import static dev.elistrr.com.render.CrosshairEditor.crosshairDragButton;
import static dev.elistrr.com.render.CrosshairEditor.drawCrosshairGrid;
import static dev.elistrr.com.render.CrosshairEditor.drawCrosshairPreview;
import static dev.elistrr.com.render.CrosshairEditor.lastGridCol;
import static dev.elistrr.com.render.CrosshairEditor.lastGridRow;
import static dev.elistrr.com.render.ModuleRows.buildRows;
import static dev.elistrr.com.render.ModuleRows.isSupported;
import static dev.elistrr.com.render.ModuleRows.resetModuleDefaults;
import static dev.elistrr.com.render.SettingRows.hit;

public final class ComModuleSettingsRenderer {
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
    private static final SmoothScroll SCROLL = new SmoothScroll();
    private static final java.util.Map<String, String> OPTION_NAMES = new java.util.HashMap<String, String>();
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

    private static String rowKey = "";

    private ComModuleSettingsRenderer() {
    }

    public static void resetFocus() {
        SCROLL.stop();
        searchFocused = false;
        searchSelectedAll = false;
        itemPickerFocused = false;
        itemPickerSelectedAll = false;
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
        return searchFocused || itemPickerFocused || capturingKeyId != null || editingColorId != null || editingTextId != null;
    }

    private static boolean itemPickerFocused = false;
    private static String itemPickerQuery = "";
    private static boolean itemPickerSelectedAll = false;
    private static int itemPickerScroll = 0;

    public static void handleWheel(int wheel) {
        if ("item_counter".equals(lastModuleId) && ComRuntime.getModuleConfigs().itemCounter.itemsDropdownExpanded) {
            itemPickerScroll = Math.max(0, itemPickerScroll - (int) Math.signum(wheel) * 2);
            return;
        }
        scrollY = SCROLL.wheel(scrollY, wheel, 20.0f, maxScrollY);
    }

    public static void render(String moduleId, float px, float py, float pw, float ph, float scaledW, float scaledH, int displayW, int displayH, int mx, int my) {
        if (!moduleId.equals(lastModuleId)) {
            lastModuleId = moduleId;
            scrollY = 0.0f;
            searchText = "";
            resetFocus();
        }
        scrollY = SCROLL.update(scrollY, maxScrollY);
        ModuleMeta meta = ModuleRegistry.findById(moduleId);
        if (meta == null) {
            return;
        }

        boolean hoverBack = hit(mx, my, px, py, 16.0f, 16.0f);
        ComGL.drawRoundedRect(px, py, 16.0f, 16.0f, 8.0f, hoverBack ? ComUi.BUTTON_HOVER : ComUi.BUTTON);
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
            || "ping".equals(moduleId) || "item_counter".equals(moduleId) || "potion_counter".equals(moduleId) || "tab_editor".equals(moduleId)
            || "clock".equals(moduleId) || "memory_usage".equals(moduleId)
            || "combo_counter".equals(moduleId) || "reach_display".equals(moduleId)
            || "server_address".equals(moduleId) || "saturation".equals(moduleId) || "boss_bar".equals(moduleId)
            || "action_bar".equals(moduleId) || "f3_display".equals(moduleId);
        if (hasHud) {
            hudBtnX = resetBtnX - 16.0f;
            boolean hoverMove = hit(mx, my, hudBtnX, py + 1.0f, 14.0f, 14.0f);
            ComGL.drawRoundedRect(hudBtnX, py + 1.0f, 14.0f, 14.0f, 2.5f, hoverMove ? 0x55474E5A : 0x00000000);
            ComGL.drawMoveIcon(hudBtnX + 7.0f, py + 8.0f, 9.5f, hoverMove ? 0xFFFFFFFF : 0xFFD0D6E0);
        }

        float searchW = 84.0f;
        float searchX = hudBtnX - searchW - 4.0f;
        ComUi.searchField(mx, my, searchX, py + 1.0f, searchW, 14.0f, searchText, searchFocused, searchSelectedAll, "search...", 6.6f);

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
                rowKey = moduleId + i;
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
            ComUi.scrollbar(barX, listY, listH, thumbY, thumbH, draggingScrollbar || hoverBar);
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
            || "ping".equals(moduleId) || "item_counter".equals(moduleId) || "potion_counter".equals(moduleId) || "tab_editor".equals(moduleId)
            || "clock".equals(moduleId) || "memory_usage".equals(moduleId)
            || "combo_counter".equals(moduleId) || "reach_display".equals(moduleId)
            || "server_address".equals(moduleId) || "saturation".equals(moduleId) || "boss_bar".equals(moduleId)
            || "action_bar".equals(moduleId) || "f3_display".equals(moduleId);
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

    static boolean captureMouseKey(int button) {
        if (capturingKeyId == null) {
            return false;
        }
        if (capturingKeySetter != null) {
            capturingKeySetter.set(KeyHandling.mouseName(button));
        }
        ComRuntime.getProfiles().saveDefaultStore();
        capturingKeyId = null;
        capturingKeySetter = null;
        return true;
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
                    textBuffer = TextInput.erase(textBuffer);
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

        if (itemPickerFocused) {
            if (TextInput.isSelectAll(keyCode)) {
                itemPickerSelectedAll = !itemPickerQuery.isEmpty();
                return true;
            }
            if (keyCode == 1) {
                itemPickerFocused = false;
                ComRuntime.getModuleConfigs().itemCounter.itemsDropdownExpanded = false;
                return true;
            }
            if (keyCode == 14 || keyCode == 211) {
                if (!itemPickerQuery.isEmpty()) {
                    itemPickerQuery = itemPickerSelectedAll ? "" : TextInput.erase(itemPickerQuery);
                    itemPickerSelectedAll = false;
                    itemPickerScroll = 0;
                }
                return true;
            }
            if (typedChar >= 32 && typedChar <= 126 && (itemPickerSelectedAll || itemPickerQuery.length() < 24)) {
                itemPickerQuery = itemPickerSelectedAll ? String.valueOf(typedChar) : (itemPickerQuery + typedChar);
                itemPickerSelectedAll = false;
                itemPickerScroll = 0;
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
            ComFont.bold().drawString(row.label, x + 1.0f, y + 2.5f, 6.4f, ComUi.SECTION_TEXT);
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
            ComUi.slider(trackX, trackY, trackW, norm);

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
            float swatchS = 12.0f;
            float hexX = x + w - resetReserve - hexW;
            float swatchX = hexX - swatchS - 4.0f;
            boolean editing = row.id.equals(editingColorId);

            int parsed = HudRenderer.parseArgb((editing ? colorBuffer : row.strGet.get()).toUpperCase(), 0xFFFFFFFF);
            ComUi.swatch(swatchX, y + 1.5f, swatchS, swatchS, parsed);
            ComUi.input(inClip ? mx : -1, my, hexX, y + 1.5f, hexW, 12.0f, (editing ? colorBuffer : row.strGet.get()).toUpperCase(), editing, colorSelectedAll, "", 6.2f);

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
            ComUi.pill(btnX, y + 1.5f, btnW, 12.0f, capturing ? "PRESS..." : KeyHandling.label(row.strGet.get()), 6.2f, capturing, hover);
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
            ComGL.drawChevron(selX + 6.0f, y + 7.5f, 2.5f, false, hoverL ? 0xFFFFFFFF : 0xFFB8C0CE);
            ComGL.drawChevron(selX + selW - 6.0f, y + 7.5f, 2.5f, true, hoverR ? 0xFFFFFFFF : 0xFFB8C0CE);
            ComFont.medium().drawCenteredString(ComUi.fit(row.strGet.get(), selW - 24.0f, 6.4f), selX + selW * 0.5f, y + 3.7f, 6.4f, 0xFFFFFFFF);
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
            ComUi.pills("crosshair " + rowKey, x, y + 1.0f, h - 2.0f, gap, new float[]{tw, tw, tw}, tabs, 6.2f, row.crossStyle.tab, mx, inClip ? my : -1);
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
                ComGL.drawRoundedRect(tx, y + 1.0f, tileS, tileS, ComUi.RADIUS, active ? ComConstants.COLOR_ACCENT : (hov ? ComUi.BUTTON_HOVER : ComUi.BUTTON));
                CrosshairRenderer.renderPreset(i, tx + tileS * 0.5f, y + 1.0f + tileS * 0.5f, 1.0f, active ? ComUi.TEXT_ON_ACCENT : 0xFFFFFFFF, false, 0.0f, 0);
            }
            return;
        }

        if (row.type == RowType.CROSSHAIR_GRID) {
            drawCrosshairGrid(row.crossStyle, x, y, w, h, mx, my, inClip);
            return;
        }

        if (row.type == RowType.ITEM_PICKER) {
            drawItemPicker(x, y, w, h, mx, my, inClip);
            return;
        }

        if (row.type == RowType.TEXT_INPUT) {
            float boxW = 92.0f;
            float boxX = x + w - boxW;
            boolean editing = row.id.equals(editingTextId);
            ComFont.medium().drawString(row.label, x + 1.0f, y + 3.2f, 6.8f, 0xFFE3E8F0);
            ComUi.input(inClip ? mx : -1, my, boxX, y + 1.5f, boxW, 12.0f, editing ? textBuffer : row.strGet.get(), editing, textSelectedAll, row.placeholder, 6.2f);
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
            float swatchS = 12.0f;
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
        if (row.type == RowType.ITEM_PICKER) {
            return clickItemPicker(x, y, w, h, mx, my);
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
        String pillText = badge17 ? (on ? "1.7" : "1.8") : (on ? "ON" : "OFF");
        ComUi.toggle("option " + rowKey + label, x, y, TOGGLE_W, TOGGLE_H, 18.0f, pillText, 5.8f, on, hover);
        ComFont.medium().drawString(ComUi.fit(label, Math.max(24.0f, maxW - TOGGLE_W - 6.0f), 6.7f), x + TOGGLE_W + 5.0f, y + 1.6f, 6.7f, hover ? 0xFFFFFFFF : 0xFFE3E8F0);
    }

    private static void drawExpandChevron(float cx, float cy, boolean expanded, int argb) {
        if (expanded) {
            ComGL.drawChevronDown(cx, cy, 2.8f, argb);
        } else {
            ComGL.drawChevron(cx, cy, 2.8f, true, argb);
        }
    }

    private static boolean isSliderModified(Row row) {
        if (row.isFloat) {
            return Math.abs(row.floatGet.get() - row.defaultFloat) > 0.001f;
        }
        return row.intGet.get() != row.defaultInt;
    }

    static boolean hasOption(String moduleId, String query) {
        if (!isSupported(moduleId)) {
            return false;
        }
        String names = OPTION_NAMES.get(moduleId);
        if (names == null) {
            StringBuilder sb = new StringBuilder();
            for (Row row : buildRows(moduleId)) {
                if (row.type == RowType.NOTE || row.type == RowType.SECTION) {
                    continue;
                }
                if (row.label != null) sb.append(row.label).append('\n');
                if (row.rightLabel != null) sb.append(row.rightLabel).append('\n');
            }
            names = sb.toString().toLowerCase();
            OPTION_NAMES.put(moduleId, names);
        }
        return names.contains(query);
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

    private static float rowHeight(RowType t) {
        if (t == RowType.SECTION) return ROW_SECTION_H;
        if (t == RowType.NOTE) return ROW_NOTE_H;
        if (t == RowType.CROSSHAIR_PREVIEW) return 56.0f;
        if (t == RowType.CROSSHAIR_PRESETS) return 23.0f;
        if (t == RowType.CROSSHAIR_GRID) return 96.0f;
        if (t == RowType.ITEM_PICKER) {
            boolean exp = ComRuntime.getModuleConfigs().itemCounter.itemsDropdownExpanded;
            int selCount = ComRuntime.getModuleConfigs().itemCounter.selectedItems.size();
            return exp ? 118.0f : (selCount == 0 ? 18.0f : Math.min(84.0f, 18.0f + selCount * 11.0f));
        }
        return ROW_ITEM_H;
    }

    private static void drawItemPicker(float x, float y, float w, float h, int mx, int my, boolean inClip) {
        ModuleConfigs.ItemCounterConfig c = ComRuntime.getModuleConfigs().itemCounter;
        float boxW = Math.min(180.0f, w * 0.58f);
        float hdrH = 14.0f;
        ComUi.input(inClip ? mx : -1, my, x, y + 1.0f, boxW, hdrH, itemPickerQuery, itemPickerFocused, itemPickerSelectedAll, "+ Add or remove items...", 6.3f);

        float curY = y + hdrH + 2.5f;
        if (c.itemsDropdownExpanded) {
            float dropH = h - hdrH - 3.5f;
            ComUi.popup(x, curY, boxW, dropH);
            String q = itemPickerQuery.trim().toLowerCase();
            List<dev.elistrr.com.module.runtime.ItemCatalog.Entry> list = dev.elistrr.com.module.runtime.ItemCatalog.CATALOG;
            List<dev.elistrr.com.module.runtime.ItemCatalog.Entry> filtered = new ArrayList<dev.elistrr.com.module.runtime.ItemCatalog.Entry>();
            for (int i = 0; i < list.size(); i++) {
                dev.elistrr.com.module.runtime.ItemCatalog.Entry e = list.get(i);
                if (q.isEmpty() || e.displayName.toLowerCase().contains(q) || e.id.contains(q)) {
                    filtered.add(e);
                }
            }
            if (filtered.isEmpty()) {
                ComFont.regular().drawString(list.isEmpty() ? "Enter a world to load items" : "No matching items", x + 5.0f, curY + 5.0f, 6.1f, 0xFF8C95A5);
                return;
            }
            int rowPx = 11;
            int vis = Math.max(1, (int) (dropH / rowPx));
            itemPickerScroll = Math.max(0, Math.min(Math.max(0, filtered.size() - vis), itemPickerScroll));
            for (int i = 0; i < vis && (i + itemPickerScroll) < filtered.size(); i++) {
                dev.elistrr.com.module.runtime.ItemCatalog.Entry e = filtered.get(i + itemPickerScroll);
                float ry = curY + i * rowPx;
                boolean selected = c.selectedItems.contains(e.id);
                boolean hov = inClip && hit(mx, my, x, ry, boxW, rowPx);
                if (hov) {
                    ComGL.drawRect(x + 1.0f, ry, boxW - 2.0f, rowPx, 0x22FFFFFF);
                }
                ComFont.medium().drawString(selected ? "x" : "+", x + 5.0f, ry + 1.8f, 6.3f, selected ? 0xFFE34D4D : 0xFF4AD07F);
                ComFont.regular().drawString(ComUi.fit(ComFont.regular(), e.displayName, boxW - 18.0f, 6.1f), x + 13.0f, ry + 2.0f, 6.1f, selected ? 0xFFFFFFFF : 0xFFCFD6E2);
            }
        } else {
            for (int i = 0; i < c.selectedItems.size() && curY + 10.0f <= y + h; i++) {
                String id = c.selectedItems.get(i);
                String name = dev.elistrr.com.module.runtime.ItemCatalog.getDisplayName(id);
                ComFont.medium().drawString("x", x + 5.0f, curY + 1.0f, 6.3f, 0xFFE34D4D);
                ComFont.regular().drawString(ComUi.fit(ComFont.regular(), name, boxW - 18.0f, 6.1f), x + 13.0f, curY + 1.2f, 6.1f, 0xFFE3E8F0);
                curY += 11.0f;
            }
        }
    }

    private static boolean clickItemPicker(float x, float y, float w, float h, int mx, int my) {
        ModuleConfigs.ItemCounterConfig c = ComRuntime.getModuleConfigs().itemCounter;
        float boxW = Math.min(180.0f, w * 0.58f);
        float hdrH = 14.0f;
        if (hit(mx, my, x, y + 1.0f, boxW, hdrH)) {
            c.itemsDropdownExpanded = !c.itemsDropdownExpanded;
            itemPickerFocused = c.itemsDropdownExpanded;
            itemPickerSelectedAll = false;
            itemPickerScroll = 0;
            return true;
        }
        float curY = y + hdrH + 2.5f;
        if (c.itemsDropdownExpanded) {
            float dropH = h - hdrH - 3.5f;
            if (!hit(mx, my, x, curY, boxW, dropH)) return false;
            String q = itemPickerQuery.trim().toLowerCase();
            List<dev.elistrr.com.module.runtime.ItemCatalog.Entry> list = dev.elistrr.com.module.runtime.ItemCatalog.CATALOG;
            List<dev.elistrr.com.module.runtime.ItemCatalog.Entry> filtered = new ArrayList<dev.elistrr.com.module.runtime.ItemCatalog.Entry>();
            for (int i = 0; i < list.size(); i++) {
                dev.elistrr.com.module.runtime.ItemCatalog.Entry e = list.get(i);
                if (q.isEmpty() || e.displayName.toLowerCase().contains(q) || e.id.contains(q)) {
                    filtered.add(e);
                }
            }
            int rowPx = 11;
            int idx = (int) ((my - curY) / rowPx) + itemPickerScroll;
            if (idx >= 0 && idx < filtered.size()) {
                String id = filtered.get(idx).id;
                if (c.selectedItems.contains(id)) {
                    c.selectedItems.remove(id);
                    ComDebug.log("item_counter removed item=" + id + " totalSelected=" + c.selectedItems.size());
                } else {
                    c.selectedItems.add(id);
                    ComDebug.log("item_counter added item=" + id + " totalSelected=" + c.selectedItems.size());
                }
                return true;
            }
            return true;
        } else {
            for (int i = 0; i < c.selectedItems.size() && curY + 10.0f <= y + h; i++) {
                if (hit(mx, my, x, curY, 16.0f, 11.0f)) {
                    c.selectedItems.remove(i);
                    return true;
                }
                curY += 11.0f;
            }
        }
        return false;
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

    private static float computeTotalHeight(List<Row> rows) {
        float h = 0.0f;
        for (int i = 0; i < rows.size(); i++) {
            h += rowHeight(rows.get(i).type) + ROW_GAP;
        }
        return h;
    }

    private static boolean isHexChar(char c) {
        return c == '#' || (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}