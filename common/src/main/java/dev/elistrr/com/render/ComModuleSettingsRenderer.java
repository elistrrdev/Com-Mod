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
        ITEM_PICKER,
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
            || "ping".equals(id)
            || "item_counter".equals(id)
            || "potion_counter".equals(id)
            || "pack_organizer".equals(id)
            || "chat".equals(id)
            || "tab_editor".equals(id)
            || "nametags".equals(id)
            || "particle_changer".equals(id)
            || "nick_hider".equals(id)
            || "clock".equals(id)
            || "memory_usage".equals(id)
            || "combo_counter".equals(id)
            || "reach_display".equals(id)
            || "time_changer".equals(id)
            || "server_address".equals(id)
            || "saturation".equals(id)
            || "tnt_countdown".equals(id)
            || "shiny_pots".equals(id)
            || "block_outline".equals(id)
            || "boss_bar".equals(id)
            || "freelook".equals(id)
            || "menu_blur".equals(id)
            || "hitbox".equals(id)
            || "lighting".equals(id)
            || "weather_changer".equals(id)
            || "chunk_borders".equals(id)
            || "hurt_cam".equals(id)
            || "damage_tint".equals(id)
            || "overlay".equals(id)
            || "action_bar".equals(id)
            || "f3_display".equals(id);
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
            || "ping".equals(moduleId) || "item_counter".equals(moduleId) || "potion_counter".equals(moduleId) || "tab_editor".equals(moduleId)
            || "clock".equals(moduleId) || "memory_usage".equals(moduleId)
            || "combo_counter".equals(moduleId) || "reach_display".equals(moduleId)
            || "server_address".equals(moduleId) || "saturation".equals(moduleId) || "boss_bar".equals(moduleId)
            || "action_bar".equals(moduleId) || "f3_display".equals(moduleId);
        if (hasHud) {
            hudBtnX = resetBtnX - 16.0f;
            boolean hoverMove = hit(mx, my, hudBtnX, py + 1.0f, 14.0f, 14.0f);
            ComGL.drawRoundedRect(hudBtnX, py + 1.0f, 14.0f, 14.0f, 2.5f, hoverMove ? 0x55474E5A : 0x00000000);
            drawMoveCrossIcon(hudBtnX + 7.0f, py + 8.0f, 3.8f, hoverMove ? 0xFFFFFFFF : 0xFFD0D6E0);
        }

        float searchW = 84.0f;
        float searchX = hudBtnX - searchW - 4.0f;
        ComCursor.text(mx, my, searchX, py + 1.0f, searchW, 14.0f);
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

        if (row.type == RowType.ITEM_PICKER) {
            drawItemPicker(x, y, w, h, mx, my, inClip);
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
        if (expanded) {
            ComGL.drawChevronDown(cx, cy, 2.8f, argb);
        } else {
            ComGL.drawChevron(cx, cy, 2.8f, true, argb);
        }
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
        } else if ("item_counter".equals(moduleId)) {
            mc.itemCounter = new ModuleConfigs.ItemCounterConfig();
            syncScaleToHud("item_counter", mc.itemCounter.scale);
        } else if ("potion_counter".equals(moduleId)) {
            mc.potionCounter = new ModuleConfigs.PotionCounterConfig();
            syncScaleToHud("potion_counter", mc.potionCounter.scale);
        } else if ("pack_organizer".equals(moduleId)) {
            mc.packOrganizer = new ModuleConfigs.PackOrganizerConfig();
        } else if ("chat".equals(moduleId)) {
            mc.chat = new ModuleConfigs.ChatConfig();
        } else if ("tab_editor".equals(moduleId)) {
            mc.tabEditor = new ModuleConfigs.TabEditorConfig();
            syncScaleToHud("tab_editor", mc.tabEditor.scale);
        } else if ("nametags".equals(moduleId)) {
            mc.nametags = new ModuleConfigs.NametagsConfig();
        } else if ("particle_changer".equals(moduleId)) {
            mc.particleChanger = new ModuleConfigs.ParticleChangerConfig();
        } else if ("nick_hider".equals(moduleId)) {
            mc.nickHider = new ModuleConfigs.NickHiderConfig();
        } else if ("clock".equals(moduleId)) {
            mc.clock = new ModuleConfigs.ClockConfig();
            syncScaleToHud("clock", mc.clock.style.scale);
        } else if ("memory_usage".equals(moduleId)) {
            mc.memoryUsage = new ModuleConfigs.MemoryUsageConfig();
            syncScaleToHud("memory_usage", mc.memoryUsage.style.scale);
        } else if ("combo_counter".equals(moduleId)) {
            mc.comboCounter = new ModuleConfigs.ComboCounterConfig();
            syncScaleToHud("combo_counter", mc.comboCounter.style.scale);
        } else if ("reach_display".equals(moduleId)) {
            mc.reachDisplay = new ModuleConfigs.ReachDisplayConfig();
            syncScaleToHud("reach_display", mc.reachDisplay.style.scale);
        } else if ("time_changer".equals(moduleId)) {
            mc.timeChanger = new ModuleConfigs.TimeChangerConfig();
        } else if ("server_address".equals(moduleId)) {
            mc.serverAddress = new ModuleConfigs.ServerAddressConfig();
            syncScaleToHud("server_address", mc.serverAddress.style.scale);
        } else if ("saturation".equals(moduleId)) {
            mc.saturation = new ModuleConfigs.SaturationConfig();
            syncScaleToHud("saturation", mc.saturation.style.scale);
        } else if ("tnt_countdown".equals(moduleId)) {
            mc.tntCountdown = new ModuleConfigs.TntCountdownConfig();
        } else if ("shiny_pots".equals(moduleId)) {
            mc.shinyPots = new ModuleConfigs.ShinyPotsConfig();
        } else if ("block_outline".equals(moduleId)) {
            mc.blockOutline = new ModuleConfigs.BlockOutlineConfig();
        } else if ("boss_bar".equals(moduleId)) {
            mc.bossBar = new ModuleConfigs.BossBarConfig();
            syncScaleToHud("boss_bar", mc.bossBar.scale);
        } else if ("freelook".equals(moduleId)) {
            mc.freelook = new ModuleConfigs.FreelookConfig();
        } else if ("menu_blur".equals(moduleId)) {
            mc.menuBlur = new ModuleConfigs.MenuBlurConfig();
        } else if ("hitbox".equals(moduleId)) {
            mc.hitbox = new ModuleConfigs.HitboxConfig();
        } else if ("lighting".equals(moduleId)) {
            mc.fullbright = new ModuleConfigs.FullbrightConfig();
        } else if ("weather_changer".equals(moduleId)) {
            mc.weatherChanger = new ModuleConfigs.WeatherChangerConfig();
        } else if ("chunk_borders".equals(moduleId)) {
            mc.chunkBorders = new ModuleConfigs.ChunkBordersConfig();
        } else if ("hurt_cam".equals(moduleId)) {
            mc.hurtCam = new ModuleConfigs.HurtCamConfig();
        } else if ("damage_tint".equals(moduleId)) {
            mc.damageTint = new ModuleConfigs.DamageTintConfig();
        } else if ("overlay".equals(moduleId)) {
            mc.overlay = new ModuleConfigs.OverlayConfig();
        } else if ("action_bar".equals(moduleId)) {
            mc.actionBar = new ModuleConfigs.ActionBarConfig();
        } else if ("f3_display".equals(moduleId)) {
            mc.f3Display = new ModuleConfigs.F3DisplayConfig();
        }
    }

    private static void syncScaleToHud(String id, float scale) {
        HudElement el = HudRenderer.findElement(id);
        if (el != null) {
            el.setScale(scale);
        }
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
        } else if ("item_counter".equals(moduleId)) {
            buildItemCounterRows(r, mc.itemCounter);
        } else if ("potion_counter".equals(moduleId)) {
            buildPotionCounterRows(r, mc.potionCounter);
        } else if ("pack_organizer".equals(moduleId)) {
            buildPackOrganizerRows(r, mc.packOrganizer);
        } else if ("chat".equals(moduleId)) {
            buildChatRows(r, mc.chat);
        } else if ("tab_editor".equals(moduleId)) {
            buildTabEditorRows(r, mc.tabEditor);
        } else if ("nametags".equals(moduleId)) {
            buildNametagsRows(r, mc.nametags);
        } else if ("particle_changer".equals(moduleId)) {
            buildParticleChangerRows(r, mc.particleChanger);
        } else if ("nick_hider".equals(moduleId)) {
            buildNickHiderRows(r, mc.nickHider);
        } else if ("clock".equals(moduleId)) {
            buildClockRows(r, mc.clock);
        } else if ("memory_usage".equals(moduleId)) {
            buildMemoryUsageRows(r, mc.memoryUsage);
        } else if ("combo_counter".equals(moduleId)) {
            buildComboCounterRows(r, mc.comboCounter);
        } else if ("reach_display".equals(moduleId)) {
            buildReachDisplayRows(r, mc.reachDisplay);
        } else if ("time_changer".equals(moduleId)) {
            buildTimeChangerRows(r, mc.timeChanger);
        } else if ("server_address".equals(moduleId)) {
            buildServerAddressRows(r, mc.serverAddress);
        } else if ("saturation".equals(moduleId)) {
            buildSaturationRows(r, mc.saturation);
        } else if ("tnt_countdown".equals(moduleId)) {
            buildTntCountdownRows(r, mc.tntCountdown);
        } else if ("shiny_pots".equals(moduleId)) {
            buildShinyPotsRows(r, mc.shinyPots);
        } else if ("block_outline".equals(moduleId)) {
            buildBlockOutlineRows(r, mc.blockOutline);
        } else if ("boss_bar".equals(moduleId)) {
            buildBossBarRows(r, mc.bossBar);
        } else if ("freelook".equals(moduleId)) {
            buildFreelookRows(r, mc.freelook);
        } else if ("menu_blur".equals(moduleId)) {
            buildMenuBlurRows(r, mc.menuBlur);
        } else if ("hitbox".equals(moduleId)) {
            buildHitboxRows(r, mc.hitbox);
        } else if ("lighting".equals(moduleId)) {
            buildFullbrightRows(r, mc.fullbright);
        } else if ("weather_changer".equals(moduleId)) {
            buildWeatherChangerRows(r, mc.weatherChanger);
        } else if ("chunk_borders".equals(moduleId)) {
            buildChunkBordersRows(r, mc.chunkBorders);
        } else if ("hurt_cam".equals(moduleId)) {
            buildHurtCamRows(r, mc.hurtCam);
        } else if ("damage_tint".equals(moduleId)) {
            buildDamageTintRows(r, mc.damageTint);
        } else if ("overlay".equals(moduleId)) {
            buildOverlayRows(r, mc.overlay);
        } else if ("action_bar".equals(moduleId)) {
            buildActionBarRows(r, mc.actionBar);
        } else if ("f3_display".equals(moduleId)) {
            buildF3DisplayRows(r, mc.f3Display);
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
        if (t == RowType.ITEM_PICKER) {
            boolean exp = ComRuntime.getModuleConfigs().itemCounter.itemsDropdownExpanded;
            int selCount = ComRuntime.getModuleConfigs().itemCounter.selectedItems.size();
            return exp ? 118.0f : (selCount == 0 ? 18.0f : Math.min(84.0f, 18.0f + selCount * 11.0f));
        }
        return ROW_ITEM_H;
    }

    private static void buildItemCounterRows(List<Row> r, final ModuleConfigs.ItemCounterConfig c) {
        r.add(Row.floatSlider("ic_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } },
            new FloatSet() { public void set(float v) { c.scale = v; c.style.scale = v; syncScaleToHud("item_counter", v); } }, 0));
        r.add(Row.toggleSingle("Grouped", false,
            new BoolGet() { public boolean get() { return c.grouped; } },
            new BoolSet() { public void set(boolean v) { c.grouped = v; } }, 0));
        Row picker = new Row();
        picker.type = RowType.ITEM_PICKER;
        picker.id = "ic_picker";
        picker.label = "Add or remove items";
        r.add(picker);
        if (c.selectedItems.isEmpty()) {
            r.add(Row.note("Click '+ Add or remove items...' above to choose items to count."));
        }
        r.add(Row.togglePairExp(
            "Show Background", false, new BoolGet() { public boolean get() { return c.style.showBackground; } }, new BoolSet() { public void set(boolean v) { c.style.showBackground = v; } },
            false, null, null,
            "Border", false, new BoolGet() { public boolean get() { return c.style.border; } }, new BoolSet() { public void set(boolean v) { c.style.border = v; } },
            false, null, null, 0
        ));
        r.add(Row.color("ic_bg", "Background Color", "#6f000000", new StrGet() { public String get() { return c.style.bgColor; } }, new StrSet() { public void set(String v) { c.style.bgColor = v; } }, 0));
        r.add(Row.color("ic_bcol", "Border Color", "#6f000000", new StrGet() { public String get() { return c.style.borderColor; } }, new StrSet() { public void set(String v) { c.style.borderColor = v; } }, 0));
        r.add(Row.floatSlider("ic_bth", "Border Thickness", 0.0f, 3.0f, 0.5f, new FloatGet() { public float get() { return c.style.borderThickness; } }, new FloatSet() { public void set(float v) { c.style.borderThickness = v; } }, 0));
        r.add(Row.toggleSingle("Rounded Corners", false, new BoolGet() { public boolean get() { return c.style.roundedCorners; } }, new BoolSet() { public void set(boolean v) { c.style.roundedCorners = v; } }, 0));
    }

    private static void drawItemPicker(float x, float y, float w, float h, int mx, int my, boolean inClip) {
        ModuleConfigs.ItemCounterConfig c = ComRuntime.getModuleConfigs().itemCounter;
        float boxW = Math.min(180.0f, w * 0.58f);
        float hdrH = 14.0f;
        boolean hoverHdr = inClip && hit(mx, my, x, y + 1.0f, boxW, hdrH);
        ComGL.drawRoundedRect(x, y + 1.0f, boxW, hdrH, 2.5f, itemPickerFocused ? 0xFF282D35 : (hoverHdr ? 0xB82D323B : 0x881E2228));
        ComGL.drawRoundedOutline(x, y + 1.0f, boxW, hdrH, 2.5f, 0.7f, itemPickerFocused ? ComConstants.COLOR_ACCENT : 0x2AFFFFFF);
        String shown = itemPickerQuery.isEmpty() ? (itemPickerFocused ? "_" : "+ Add or remove items...") : (itemPickerQuery + (itemPickerFocused && !itemPickerSelectedAll ? "_" : ""));
        if (itemPickerSelectedAll && !itemPickerQuery.isEmpty()) {
            ComGL.drawRoundedRect(x + 4.0f, y + 3.0f, Math.min(boxW - 9.0f, ComFont.medium().getWidth(itemPickerQuery, 6.3f) + 2.0f), 9.0f, 1.5f, 0x70759EE5);
        }
        ComFont.medium().drawString(truncateByPx(shown, boxW - 10.0f, 6.3f), x + 5.0f, y + 4.0f, 6.3f, itemPickerQuery.isEmpty() ? 0xFF8C95A5 : 0xFFFFFFFF);

        float curY = y + hdrH + 2.5f;
        if (c.itemsDropdownExpanded) {
            float dropH = h - hdrH - 3.5f;
            ComGL.drawRoundedRect(x, curY, boxW, dropH, 2.0f, 0xEE181B20);
            ComGL.drawRoundedOutline(x, curY, boxW, dropH, 2.0f, 0.7f, 0x40FFFFFF);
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
                ComFont.regular().drawString(truncateByPx(e.displayName, boxW - 18.0f, 6.1f), x + 13.0f, ry + 2.0f, 6.1f, selected ? 0xFFFFFFFF : 0xFFCFD6E2);
            }
        } else {
            for (int i = 0; i < c.selectedItems.size() && curY + 10.0f <= y + h; i++) {
                String id = c.selectedItems.get(i);
                String name = dev.elistrr.com.module.runtime.ItemCatalog.getDisplayName(id);
                ComFont.medium().drawString("x", x + 5.0f, curY + 1.0f, 6.3f, 0xFFE34D4D);
                ComFont.regular().drawString(truncateByPx(name, boxW - 18.0f, 6.1f), x + 13.0f, curY + 1.2f, 6.1f, 0xFFE3E8F0);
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

    private static void buildPotionCounterRows(List<Row> r, final ModuleConfigs.PotionCounterConfig c) {
        r.add(Row.floatSlider("pc_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } },
            new FloatSet() { public void set(float v) { c.scale = v; c.style.scale = v; syncScaleToHud("potion_counter", v); } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.selector("pc_type", "Healing Type", new String[]{"Potion", "Soup"}, "Potion",
            new StrGet() { public String get() { return c.healingType; } },
            new StrSet() { public void set(String v) { c.healingType = v; } }, 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return c.style.textShadow; } }, new BoolSet() { public void set(boolean v) { c.style.textShadow = v; } },
            false, null, null,
            "Show Background", false, new BoolGet() { public boolean get() { return c.style.showBackground; } }, new BoolSet() { public void set(boolean v) { c.style.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return c.style.bgExpanded; } }, new BoolSet() { public void set(boolean v) { c.style.bgExpanded = v; } }, 0
        ));
        if (c.style.bgExpanded) {
            r.add(Row.color("pc_bg", "Background Color", "#6f000000", new StrGet() { public String get() { return c.style.bgColor; } }, new StrSet() { public void set(String v) { c.style.bgColor = v; } }, 1));
            r.add(Row.toggleSingle("Border", false, new BoolGet() { public boolean get() { return c.style.border; } }, new BoolSet() { public void set(boolean v) { c.style.border = v; } }, 1));
            r.add(Row.floatSlider("pc_bth", "Border Thickness", 0.0f, 3.0f, 0.5f, new FloatGet() { public float get() { return c.style.borderThickness; } }, new FloatSet() { public void set(float v) { c.style.borderThickness = v; } }, 1));
            r.add(Row.color("pc_bcol", "Border Color", "#9f000000", new StrGet() { public String get() { return c.style.borderColor; } }, new StrSet() { public void set(String v) { c.style.borderColor = v; } }, 1));
            r.add(Row.toggleSingle("Rounded Corners", false, new BoolGet() { public boolean get() { return c.style.roundedCorners; } }, new BoolSet() { public void set(boolean v) { c.style.roundedCorners = v; } }, 1));
        }
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("pc_txt", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.style.textColor; } }, new StrSet() { public void set(String v) { c.style.textColor = v; } }, 0));
    }

    private static void buildPackOrganizerRows(List<Row> r, final ModuleConfigs.PackOrganizerConfig c) {
        r.add(Row.toggleSingle("Show Incompatible Packs", false,
            new BoolGet() { public boolean get() { return c.showIncompatiblePacks; } },
            new BoolSet() { public void set(boolean v) { c.showIncompatiblePacks = v; } }, 0));
        r.add(Row.note("Folders, search, and pack toggles appear in Minecraft's Resource Packs menu."));
    }

    private static void buildChatRows(List<Row> r, final ModuleConfigs.ChatConfig c) {
        String[] mcColors = {"Gray", "Dark Gray", "White", "Aqua", "Blue", "Green", "Yellow", "Gold", "Red", "Light Purple", "Dark Aqua", "Dark Green", "Dark Blue", "Dark Red", "Dark Purple", "Black"};
        String[] nameColors = {"Off", "White", "Gray", "Dark Gray", "Aqua", "Blue", "Green", "Yellow", "Gold", "Red", "Light Purple", "Dark Aqua", "Dark Green", "Dark Blue", "Dark Red", "Dark Purple", "Black"};
        String[] sounds = {"None", "minecraft:random.orb", "minecraft:note.pling", "minecraft:note.bass", "minecraft:random.pop", "minecraft:random.levelup", "minecraft:mob.endermen.portal", "minecraft:gui.button.press", "minecraft:ambient.cave.cave", "minecraft:creeper.primed"};

        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Unlimited Chat", false, new BoolGet() { public boolean get() { return c.unlimitedChat; } }, new BoolSet() { public void set(boolean v) { c.unlimitedChat = v; } },
            "Modern Chat Length (Hypixel)", false, new BoolGet() { public boolean get() { return c.modernChatLength; } }, new BoolSet() { public void set(boolean v) { c.modernChatLength = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Super Long Chat (SinglePlayer)", false, new BoolGet() { public boolean get() { return c.superLongChat; } }, new BoolSet() { public void set(boolean v) { c.superLongChat = v; } },
            "Chat Height Fix", false, new BoolGet() { public boolean get() { return c.chatHeightFix; } }, new BoolSet() { public void set(boolean v) { c.chatHeightFix = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Text Shadow in Chat", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } },
            "Hide Incoming Messages", false, new BoolGet() { public boolean get() { return c.hideIncomingMessages; } }, new BoolSet() { public void set(boolean v) { c.hideIncomingMessages = v; } }, 0
        ));
        r.add(Row.toggleSingle("Keep Chat History", false, new BoolGet() { public boolean get() { return c.keepChatHistory; } }, new BoolSet() { public void set(boolean v) { c.keepChatHistory = v; } }, 0));

        r.add(Row.togglePairExp(
            "Stack Spam Messages", false, new BoolGet() { public boolean get() { return c.stackSpamMessages; } }, new BoolSet() { public void set(boolean v) { c.stackSpamMessages = v; } },
            false, new BoolGet() { public boolean get() { return c.stackExpanded; } }, new BoolSet() { public void set(boolean v) { c.stackExpanded = v; } },
            "Mention Ping", false, new BoolGet() { public boolean get() { return c.mentionPing; } }, new BoolSet() { public void set(boolean v) { c.mentionPing = v; } },
            false, new BoolGet() { public boolean get() { return c.mentionExpanded; } }, new BoolSet() { public void set(boolean v) { c.mentionExpanded = v; } }, 0
        ));
        if (c.stackExpanded) {
            r.add(Row.togglePair(
                "Ignore Blank Messages", false, new BoolGet() { public boolean get() { return c.ignoreBlankMessages; } }, new BoolSet() { public void set(boolean v) { c.ignoreBlankMessages = v; } },
                "Ignore Line Breaks", false, new BoolGet() { public boolean get() { return c.ignoreLineBreaks; } }, new BoolSet() { public void set(boolean v) { c.ignoreLineBreaks = v; } }, 1
            ));
            r.add(Row.toggleSingle("Time Based Message Stacking", false, new BoolGet() { public boolean get() { return c.timeBasedStacking; } }, new BoolSet() { public void set(boolean v) { c.timeBasedStacking = v; } }, 1));
            r.add(Row.intSlider("ch_stTf", "Stack Timeframe", 1, 60, 10, new IntGet() { public int get() { return c.stackTimeframeSec; } }, new IntSet() { public void set(int v) { c.stackTimeframeSec = v; } }, 1));
        }
        if (c.mentionExpanded) {
            r.add(Row.selector("ch_msnd", "Mention Sound", sounds, "minecraft:random.orb", new StrGet() { public String get() { return c.mentionSound; } }, new StrSet() { public void set(String v) { c.mentionSound = v; } }, 1));
            r.add(Row.intSlider("ch_mvol", "Volume", 0, 100, 25, new IntGet() { public int get() { return c.mentionVolume; } }, new IntSet() { public void set(int v) { c.mentionVolume = v; } }, 1));
            r.add(Row.toggleSingle("Ping Exact Match", false, new BoolGet() { public boolean get() { return c.pingExactMatch; } }, new BoolSet() { public void set(boolean v) { c.pingExactMatch = v; } }, 1));
        }

        r.add(Row.togglePairExp(
            "Show Chat Heads", false, new BoolGet() { public boolean get() { return c.showChatHeads; } }, new BoolSet() { public void set(boolean v) { c.showChatHeads = v; } },
            false, null, null,
            "Copy Chat", false, new BoolGet() { public boolean get() { return c.copyChat; } }, new BoolSet() { public void set(boolean v) { c.copyChat = v; } },
            false, new BoolGet() { public boolean get() { return c.copyExpanded; } }, new BoolSet() { public void set(boolean v) { c.copyExpanded = v; } }, 0
        ));
        if (c.copyExpanded) {
            r.add(Row.toggleSingle("Right Click to Copy", false, new BoolGet() { public boolean get() { return c.rightClickToCopy; } }, new BoolSet() { public void set(boolean v) { c.rightClickToCopy = v; } }, 1));
            r.add(Row.keybind("ch_cpKey", "Copy Chat Key", new StrGet() { public String get() { return c.copyChatKey; } }, new StrSet() { public void set(String v) { c.copyChatKey = v; } }, 1));
        }

        r.add(Row.togglePairExp(
            "Hover Image Preview", false, new BoolGet() { public boolean get() { return c.hoverImagePreview; } }, new BoolSet() { public void set(boolean v) { c.hoverImagePreview = v; } },
            false, new BoolGet() { public boolean get() { return c.hoverImageExpanded; } }, new BoolSet() { public void set(boolean v) { c.hoverImageExpanded = v; } },
            "Smooth Chat", false, new BoolGet() { public boolean get() { return c.smoothChat; } }, new BoolSet() { public void set(boolean v) { c.smoothChat = v; } },
            false, new BoolGet() { public boolean get() { return c.smoothExpanded; } }, new BoolSet() { public void set(boolean v) { c.smoothExpanded = v; } }, 0
        ));
        if (c.hoverImageExpanded) {
            r.add(Row.textInput("ch_imgDom", "Custom Domain Whitelist", "example.com", new StrGet() { public String get() { return c.customDomainWhitelist; } }, new StrSet() { public void set(String v) { c.customDomainWhitelist = v; } }, 1));
            r.add(Row.intSlider("ch_imgMin", "Minimum Image Size", 0, 100, 0, new IntGet() { public int get() { return c.minImageSize; } }, new IntSet() { public void set(int v) { c.minImageSize = v; } }, 1));
            r.add(Row.intSlider("ch_imgMax", "Maximum Image Size", 10, 100, 30, new IntGet() { public int get() { return c.maxImageSize; } }, new IntSet() { public void set(int v) { c.maxImageSize = v; } }, 1));
            r.add(Row.toggleSingle("Fullscreen (Press Shift)", false, new BoolGet() { public boolean get() { return c.fullscreenPreviewShift; } }, new BoolSet() { public void set(boolean v) { c.fullscreenPreviewShift = v; } }, 1));
        }
        if (c.smoothExpanded) {
            r.add(Row.intSlider("ch_smSpd", "Smooth Chat Speed", 1, 10, 3, new IntGet() { public int get() { return c.smoothChatSpeed; } }, new IntSet() { public void set(int v) { c.smoothChatSpeed = v; } }, 1));
        }

        r.add(Row.togglePairExp(
            "Timestamps", false, new BoolGet() { public boolean get() { return c.timestamps; } }, new BoolSet() { public void set(boolean v) { c.timestamps = v; } },
            false, new BoolGet() { public boolean get() { return c.timestampsExpanded; } }, new BoolSet() { public void set(boolean v) { c.timestampsExpanded = v; } },
            "Chat Search", false, new BoolGet() { public boolean get() { return c.chatSearch; } }, new BoolSet() { public void set(boolean v) { c.chatSearch = v; } },
            false, new BoolGet() { public boolean get() { return c.searchExpanded; } }, new BoolSet() { public void set(boolean v) { c.searchExpanded = v; } }, 0
        ));
        if (c.timestampsExpanded) {
            r.add(Row.togglePairExp(
                "On Hover", false, new BoolGet() { public boolean get() { return c.timestampsOnHover; } }, new BoolSet() { public void set(boolean v) { c.timestampsOnHover = v; } },
                false, null, null,
                "On Messages", false, new BoolGet() { public boolean get() { return c.timestampsOnMessages; } }, new BoolSet() { public void set(boolean v) { c.timestampsOnMessages = v; } },
                false, new BoolGet() { public boolean get() { return c.timestampsOnMessagesExpanded; } }, new BoolSet() { public void set(boolean v) { c.timestampsOnMessagesExpanded = v; } }, 1
            ));
            if (c.timestampsOnMessagesExpanded) {
                r.add(Row.selector("ch_tsCol", "Timestamp Color", mcColors, "Gray", new StrGet() { public String get() { return c.timestampColor; } }, new StrSet() { public void set(String v) { c.timestampColor = v; } }, 2));
                r.add(Row.togglePair(
                    "Italics", false, new BoolGet() { public boolean get() { return c.timestampItalics; } }, new BoolSet() { public void set(boolean v) { c.timestampItalics = v; } },
                    "Bold", false, new BoolGet() { public boolean get() { return c.timestampBold; } }, new BoolSet() { public void set(boolean v) { c.timestampBold = v; } }, 2
                ));
                r.add(Row.toggleSingle("Show Brackets", false, new BoolGet() { public boolean get() { return c.timestampBrackets; } }, new BoolSet() { public void set(boolean v) { c.timestampBrackets = v; } }, 2));
            }
            r.add(Row.togglePair(
                "Twelve Hour Clock", false, new BoolGet() { public boolean get() { return c.twelveHourClock; } }, new BoolSet() { public void set(boolean v) { c.twelveHourClock = v; } },
                "Show AM/PM", false, new BoolGet() { public boolean get() { return c.showAmPm; } }, new BoolSet() { public void set(boolean v) { c.showAmPm = v; } }, 1
            ));
            r.add(Row.toggleSingle("Show Seconds", false, new BoolGet() { public boolean get() { return c.showSeconds; } }, new BoolSet() { public void set(boolean v) { c.showSeconds = v; } }, 1));
        }
        if (c.searchExpanded) {
            r.add(Row.keybind("ch_srKey", "Chat Search Key (with Ctrl)", new StrGet() { public String get() { return c.chatSearchKey; } }, new StrSet() { public void set(String v) { c.chatSearchKey = v; } }, 1));
            r.add(Row.togglePair(
                "Search Keybind Outside Chat", false, new BoolGet() { public boolean get() { return c.searchOutsideChat; } }, new BoolSet() { public void set(boolean v) { c.searchOutsideChat = v; } },
                "Only Show Matches", false, new BoolGet() { public boolean get() { return c.onlyShowMatches; } }, new BoolSet() { public void set(boolean v) { c.onlyShowMatches = v; } }, 1
            ));
            r.add(Row.togglePair(
                "Dim Other Messages", false, new BoolGet() { public boolean get() { return c.dimOtherMessages; } }, new BoolSet() { public void set(boolean v) { c.dimOtherMessages = v; } },
                "Case Sensitive Search", false, new BoolGet() { public boolean get() { return c.caseSensitiveSearch; } }, new BoolSet() { public void set(boolean v) { c.caseSensitiveSearch = v; } }, 1
            ));
            r.add(Row.toggleSingle("Search Operators", false, new BoolGet() { public boolean get() { return c.searchOperators; } }, new BoolSet() { public void set(boolean v) { c.searchOperators = v; } }, 1));
            r.add(Row.selector("ch_hlSt", "Highlight Style", new String[]{"Background", "Underline", "Off"}, "Background", new StrGet() { public String get() { return c.highlightStyle; } }, new StrSet() { public void set(String v) { c.highlightStyle = v; } }, 1));
            r.add(Row.color("ch_hlBg", "Background Color", "#66ffff55", new StrGet() { public String get() { return c.highlightBgColor; } }, new StrSet() { public void set(String v) { c.highlightBgColor = v; } }, 1));
            r.add(Row.toggleSingleExp("Override Button Color", false, new BoolGet() { public boolean get() { return c.overrideButtonColor; } }, new BoolSet() { public void set(boolean v) { c.overrideButtonColor = v; } },
                false, new BoolGet() { public boolean get() { return c.searchOverrideBtnExpanded; } }, new BoolSet() { public void set(boolean v) { c.searchOverrideBtnExpanded = v; } }, 1));
            if (c.searchOverrideBtnExpanded) {
                r.add(Row.color("ch_btnC", "Button Color", "#80000000", new StrGet() { public String get() { return c.searchButtonColor; } }, new StrSet() { public void set(String v) { c.searchButtonColor = v; } }, 2));
            }
        }

        r.add(Row.togglePairExp(
            "Command Aliases", false, new BoolGet() { public boolean get() { return c.commandAliases; } }, new BoolSet() { public void set(boolean v) { c.commandAliases = v; } },
            false, new BoolGet() { public boolean get() { return c.aliasesExpanded; } }, new BoolSet() { public void set(boolean v) { c.aliasesExpanded = v; } },
            "Chat Tabs", false, new BoolGet() { public boolean get() { return c.chatTabs; } }, new BoolSet() { public void set(boolean v) { c.chatTabs = v; } },
            false, new BoolGet() { public boolean get() { return c.tabsExpanded; } }, new BoolSet() { public void set(boolean v) { c.tabsExpanded = v; } }, 0
        ));
        if (c.tabsExpanded) {
            r.add(Row.toggleSingle("Remember Last Open Tab", false, new BoolGet() { public boolean get() { return c.rememberLastTab; } }, new BoolSet() { public void set(boolean v) { c.rememberLastTab = v; } }, 1));
            r.add(Row.toggleSingleExp("Show Current Tab Outside Chat", false, new BoolGet() { public boolean get() { return c.showCurrentTabOutsideChat; } }, new BoolSet() { public void set(boolean v) { c.showCurrentTabOutsideChat = v; } },
                false, new BoolGet() { public boolean get() { return c.tabsShowOutsideExpanded; } }, new BoolSet() { public void set(boolean v) { c.tabsShowOutsideExpanded = v; } }, 1));
            if (c.tabsShowOutsideExpanded) {
                r.add(Row.toggleSingle("Show Without Messages", false, new BoolGet() { public boolean get() { return c.showTabWithoutMessages; } }, new BoolSet() { public void set(boolean v) { c.showTabWithoutMessages = v; } }, 2));
            }
            r.add(Row.toggleSingle("Switch Tab On Chat Command", false, new BoolGet() { public boolean get() { return c.switchTabOnCommand; } }, new BoolSet() { public void set(boolean v) { c.switchTabOnCommand = v; } }, 1));
            r.add(Row.keybind("ch_swTab", "Switch Tab Key (with Ctrl)", new StrGet() { public String get() { return c.switchTabKey; } }, new StrSet() { public void set(String v) { c.switchTabKey = v; } }, 1));
            r.add(Row.toggleSingle("Switch Key Outside Chat", false, new BoolGet() { public boolean get() { return c.switchTabOutsideChat; } }, new BoolSet() { public void set(boolean v) { c.switchTabOutsideChat = v; } }, 1));
            r.add(Row.togglePair(
                "PM Tab", false, new BoolGet() { public boolean get() { return c.pmTab; } }, new BoolSet() { public void set(boolean v) { c.pmTab = v; } },
                "Player PM Tabs", false, new BoolGet() { public boolean get() { return c.playerPmTabs; } }, new BoolSet() { public void set(boolean v) { c.playerPmTabs = v; } }, 1
            ));
            r.add(Row.toggleSingle("Custom Tabs", false, new BoolGet() { public boolean get() { return c.customTabs; } }, new BoolSet() { public void set(boolean v) { c.customTabs = v; } }, 1));
        }

        r.add(Row.toggleSingleExp("Chat Popups", false, new BoolGet() { public boolean get() { return c.chatPopups; } }, new BoolSet() { public void set(boolean v) { c.chatPopups = v; } },
            false, new BoolGet() { public boolean get() { return c.popupsExpanded; } }, new BoolSet() { public void set(boolean v) { c.popupsExpanded = v; } }, 0));
        if (c.popupsExpanded) {
            r.add(Row.selector("ch_popPos", "Popup Position", new String[]{"Top Center", "Top Left", "Top Right", "Bottom Left", "Bottom Right"}, "Top Center", new StrGet() { public String get() { return c.popupPosition; } }, new StrSet() { public void set(String v) { c.popupPosition = v; } }, 1));
            r.add(Row.intSlider("ch_popMax", "Max Shown Popups", 1, 10, 5, new IntGet() { public int get() { return c.maxShownPopups; } }, new IntSet() { public void set(int v) { c.maxShownPopups = v; } }, 1));
            r.add(Row.selector("ch_popSnd", "Popup Sound", sounds, "minecraft:random.orb", new StrGet() { public String get() { return c.popupSound; } }, new StrSet() { public void set(String v) { c.popupSound = v; } }, 1));
            r.add(Row.toggleSingleExp("Override Duration", false, new BoolGet() { public boolean get() { return c.overridePopupDuration; } }, new BoolSet() { public void set(boolean v) { c.overridePopupDuration = v; } },
                false, new BoolGet() { public boolean get() { return c.popupsOverrideDurationExpanded; } }, new BoolSet() { public void set(boolean v) { c.popupsOverrideDurationExpanded = v; } }, 1));
            if (c.popupsOverrideDurationExpanded) {
                r.add(Row.intSlider("ch_popSec", "Seconds Shown", 3, 30, 15, new IntGet() { public int get() { return c.popupSecondsShown; } }, new IntSet() { public void set(int v) { c.popupSecondsShown = v; } }, 2));
            }
            r.add(Row.keybind("ch_p1", "First Button Key", new StrGet() { public String get() { return c.popupFirstKey; } }, new StrSet() { public void set(String v) { c.popupFirstKey = v; } }, 1));
            r.add(Row.keybind("ch_p2", "Second Button Key", new StrGet() { public String get() { return c.popupSecondKey; } }, new StrSet() { public void set(String v) { c.popupSecondKey = v; } }, 1));
            r.add(Row.keybind("ch_p3", "Third Button Key", new StrGet() { public String get() { return c.popupThirdKey; } }, new StrSet() { public void set(String v) { c.popupThirdKey = v; } }, 1));
            r.add(Row.keybind("ch_pd", "Dismiss Key", new StrGet() { public String get() { return c.popupDismissKey; } }, new StrSet() { public void set(String v) { c.popupDismissKey = v; } }, 1));
            r.add(Row.toggleSingle("Hide Request Messages", false, new BoolGet() { public boolean get() { return c.hideRequestMessages; } }, new BoolSet() { public void set(boolean v) { c.hideRequestMessages = v; } }, 1));
            r.add(Row.togglePair(
                "Hypixel Friend Requests", false, new BoolGet() { public boolean get() { return c.hypixelFriendRequests; } }, new BoolSet() { public void set(boolean v) { c.hypixelFriendRequests = v; } },
                "Hypixel Party Invites", false, new BoolGet() { public boolean get() { return c.hypixelPartyInvites; } }, new BoolSet() { public void set(boolean v) { c.hypixelPartyInvites = v; } }, 1
            ));
            r.add(Row.togglePair(
                "Hypixel Duel Requests", false, new BoolGet() { public boolean get() { return c.hypixelDuelRequests; } }, new BoolSet() { public void set(boolean v) { c.hypixelDuelRequests = v; } },
                "Hypixel Guild Invites", false, new BoolGet() { public boolean get() { return c.hypixelGuildInvites; } }, new BoolSet() { public void set(boolean v) { c.hypixelGuildInvites = v; } }, 1
            ));
            r.add(Row.toggleSingle("Teleport Requests", false, new BoolGet() { public boolean get() { return c.teleportRequests; } }, new BoolSet() { public void set(boolean v) { c.teleportRequests = v; } }, 1));
        }

        r.add(Row.section("VISIBILITY", 0));
        r.add(Row.note("CHAT VISIBILITY: " + (c.chatVisible ? "ON" : "OFF")));
        r.add(Row.keybind("ch_visKey", "Toggle Chat Visibility", new StrGet() { public String get() { return c.toggleChatVisibilityKey; } }, new StrSet() { public void set(String v) { c.toggleChatVisibilityKey = v; } }, 0));
        r.add(Row.keybind("ch_peekKey", "Chat Peek Key", new StrGet() { public String get() { return c.chatPeekKey; } }, new StrSet() { public void set(String v) { c.chatPeekKey = v; } }, 0));
        r.add(Row.toggleSingle("Scroll While Peeking", false, new BoolGet() { public boolean get() { return c.scrollWhilePeeking; } }, new BoolSet() { public void set(boolean v) { c.scrollWhilePeeking = v; } }, 0));
        r.add(Row.floatSlider("ch_bgOp", "Background Opacity", 0.0f, 1.0f, 1.0f, new FloatGet() { public float get() { return c.backgroundOpacity; } }, new FloatSet() { public void set(float v) { c.backgroundOpacity = v; } }, 0));
        r.add(Row.floatSlider("ch_inOp", "Input Field Opacity", 0.0f, 1.0f, 1.0f, new FloatGet() { public float get() { return c.inputFieldOpacity; } }, new FloatSet() { public void set(float v) { c.inputFieldOpacity = v; } }, 0));

        r.add(Row.section("NAME HIGHLIGHTING", 0));
        r.add(Row.selector("ch_nmCol", "Highlighted Name Color", nameColors, "Off", new StrGet() { public String get() { return c.highlightedNameColor; } }, new StrSet() { public void set(String v) { c.highlightedNameColor = v; } }, 0));
        r.add(Row.togglePair(
            "Highlight Name Bold", false, new BoolGet() { public boolean get() { return c.highlightNameBold; } }, new BoolSet() { public void set(boolean v) { c.highlightNameBold = v; } },
            "Highlight Name Italic", false, new BoolGet() { public boolean get() { return c.highlightNameItalic; } }, new BoolSet() { public void set(boolean v) { c.highlightNameItalic = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Highlight Name Underline", false, new BoolGet() { public boolean get() { return c.highlightNameUnderline; } }, new BoolSet() { public void set(boolean v) { c.highlightNameUnderline = v; } },
            "Highlight Name Strikethrough", false, new BoolGet() { public boolean get() { return c.highlightNameStrikethrough; } }, new BoolSet() { public void set(boolean v) { c.highlightNameStrikethrough = v; } }, 0
        ));
        r.add(Row.toggleSingle("Highlight Name Obfuscated", false, new BoolGet() { public boolean get() { return c.highlightNameObfuscated; } }, new BoolSet() { public void set(boolean v) { c.highlightNameObfuscated = v; } }, 0));

        r.add(Row.section("FILTER", 0));
        r.add(Row.selector("ch_fltLvl", "Profanity Filter Level", new String[]{"OFF", "LOW", "MEDIUM", "HIGH"}, "OFF", new StrGet() { public String get() { return c.profanityFilterLevel; } }, new StrSet() { public void set(String v) { c.profanityFilterLevel = v; } }, 0));
        r.add(Row.toggleSingle("Hide Filtered Messages", false, new BoolGet() { public boolean get() { return c.hideFilteredMessages; } }, new BoolSet() { public void set(boolean v) { c.hideFilteredMessages = v; } }, 0));
    }

    private static void buildTabEditorRows(List<Row> r, final ModuleConfigs.TabEditorConfig c) {
        r.add(Row.toggleSingle("Use 1.7.10 Tablist Design", false,
            new BoolGet() { public boolean get() { return c.use1710Design; } },
            new BoolSet() { public void set(boolean v) { c.use1710Design = v; } }, 0));
        r.add(Row.keybind("tb_key", "Tab Keybind", new StrGet() { public String get() { return c.tabKeybind; } }, new StrSet() { public void set(String v) { c.tabKeybind = v; } }, 0));
        r.add(Row.floatSlider("tb_scale", "Scale", 0.5f, 2.5f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } },
            new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("tab_editor", v); } }, 0));
        r.add(Row.toggleSingle("Lock to Vanilla Position", false,
            new BoolGet() { public boolean get() { return c.lockToVanillaPosition; } },
            new BoolSet() { public void set(boolean v) { c.lockToVanillaPosition = v; } }, 0));

        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Toggle Tab", false, new BoolGet() { public boolean get() { return c.toggleTab; } }, new BoolSet() { public void set(boolean v) { c.toggleTab = v; } },
            "Disable Header", false, new BoolGet() { public boolean get() { return c.disableHeader; } }, new BoolSet() { public void set(boolean v) { c.disableHeader = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Display Player Head", false, new BoolGet() { public boolean get() { return c.displayPlayerHead; } }, new BoolSet() { public void set(boolean v) { c.displayPlayerHead = v; } },
            "Disable Footer", false, new BoolGet() { public boolean get() { return c.disableFooter; } }, new BoolSet() { public void set(boolean v) { c.disableFooter = v; } }, 0
        ));
        r.add(Row.toggleSingle("Hide Hypixel NPC", false, new BoolGet() { public boolean get() { return c.hideHypixelNpc; } }, new BoolSet() { public void set(boolean v) { c.hideHypixelNpc = v; } }, 0));

        r.add(Row.section("COLOR", 0));
        r.add(Row.color("tb_hCol", "Header Color", "#80000000", new StrGet() { public String get() { return c.headerColor; } }, new StrSet() { public void set(String v) { c.headerColor = v; } }, 0));
        r.add(Row.color("tb_fCol", "Footer Color", "#80000000", new StrGet() { public String get() { return c.footerColor; } }, new StrSet() { public void set(String v) { c.footerColor = v; } }, 0));
        r.add(Row.color("tb_bCol", "Background Color", "#80000000", new StrGet() { public String get() { return c.backgroundColor; } }, new StrSet() { public void set(String v) { c.backgroundColor = v; } }, 0));
        r.add(Row.toggleSingle("Use Ping Color for Row", false, new BoolGet() { public boolean get() { return c.usePingColorForRow; } }, new BoolSet() { public void set(boolean v) { c.usePingColorForRow = v; } }, 0));
        r.add(Row.color("tb_rCol", "Row Color", "#20ffffff", new StrGet() { public String get() { return c.rowColor; } }, new StrSet() { public void set(String v) { c.rowColor = v; } }, 0));

        r.add(Row.section("NAME", 0));
        r.add(Row.togglePairExp(
            "Highlight Own Name on Tab", false, new BoolGet() { public boolean get() { return c.highlightOwnName; } }, new BoolSet() { public void set(boolean v) { c.highlightOwnName = v; } },
            false, new BoolGet() { public boolean get() { return c.highlightOwnExpanded; } }, new BoolSet() { public void set(boolean v) { c.highlightOwnExpanded = v; } },
            "Add Shadow for Name", false, new BoolGet() { public boolean get() { return c.addShadowForName; } }, new BoolSet() { public void set(boolean v) { c.addShadowForName = v; } },
            false, null, null, 0
        ));
        if (c.highlightOwnExpanded) {
            r.add(Row.color("tb_ownCol", "Tab Name Color", "#ffff0000", new StrGet() { public String get() { return c.ownNameColor; } }, new StrSet() { public void set(String v) { c.ownNameColor = v; } }, 1));
        }
        r.add(Row.toggleSingle("Move Self To Top", false, new BoolGet() { public boolean get() { return c.moveSelfToTop; } }, new BoolSet() { public void set(boolean v) { c.moveSelfToTop = v; } }, 0));

        r.add(Row.section("PING OPTIONS", 0));
        r.add(Row.togglePair(
            "Hide Ping", false, new BoolGet() { public boolean get() { return c.hidePing; } }, new BoolSet() { public void set(boolean v) { c.hidePing = v; } },
            "Hide Ping If Over 500", false, new BoolGet() { public boolean get() { return c.hidePingIfOver500; } }, new BoolSet() { public void set(boolean v) { c.hidePingIfOver500 = v; } }, 0
        ));
        r.add(Row.toggleSingleExp("Display Ping as a Number", false,
            new BoolGet() { public boolean get() { return c.displayPingAsNumber; } },
            new BoolSet() { public void set(boolean v) { c.displayPingAsNumber = v; } },
            false,
            new BoolGet() { public boolean get() { return c.pingNumberExpanded; } },
            new BoolSet() { public void set(boolean v) { c.pingNumberExpanded = v; } }, 0));
        if (c.pingNumberExpanded) {
            r.add(Row.toggleSingle("Ping Number Shadow", false, new BoolGet() { public boolean get() { return c.pingNumberShadow; } }, new BoolSet() { public void set(boolean v) { c.pingNumberShadow = v; } }, 1));
            r.add(Row.toggleSingleExp("Dynamic Ping Number Color", false,
                new BoolGet() { public boolean get() { return c.dynamicPingNumberColor; } },
                new BoolSet() { public void set(boolean v) { c.dynamicPingNumberColor = v; } },
                false,
                new BoolGet() { public boolean get() { return c.dynamicPingExpanded; } },
                new BoolSet() { public void set(boolean v) { c.dynamicPingExpanded = v; } }, 1));
            if (c.dynamicPingExpanded) {
                r.add(Row.color("tb_pLow", "Low Ping Color (< 65)", "#ff55ff55", new StrGet() { public String get() { return c.lowPingColor; } }, new StrSet() { public void set(String v) { c.lowPingColor = v; } }, 2));
                r.add(Row.color("tb_pMed", "Medium Ping Color (> 65)", "#ffffff55", new StrGet() { public String get() { return c.mediumPingColor; } }, new StrSet() { public void set(String v) { c.mediumPingColor = v; } }, 2));
                r.add(Row.color("tb_pHi", "High Ping Color (> 120)", "#ffff5555", new StrGet() { public String get() { return c.highPingColor; } }, new StrSet() { public void set(String v) { c.highPingColor = v; } }, 2));
                r.add(Row.color("tb_pEx", "Extremely High Ping Color (> 250)", "#ffaa0000", new StrGet() { public String get() { return c.extremelyHighPingColor; } }, new StrSet() { public void set(String v) { c.extremelyHighPingColor = v; } }, 2));
            }
            r.add(Row.color("tb_pSt", "Static Ping Number Color", "#ffffff55", new StrGet() { public String get() { return c.staticPingNumberColor; } }, new StrSet() { public void set(String v) { c.staticPingNumberColor = v; } }, 1));
        }
    }

    private static void buildNametagsRows(List<Row> r, final ModuleConfigs.NametagsConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Show Own Nametag", true, new BoolGet() { public boolean get() { return c.showOwnNametag; } }, new BoolSet() { public void set(boolean v) { c.showOwnNametag = v; } },
            "Nametag Shadow", false, new BoolGet() { public boolean get() { return c.nametagShadow; } }, new BoolSet() { public void set(boolean v) { c.nametagShadow = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Hide Nametags in F1", true, new BoolGet() { public boolean get() { return c.hideNametagsInF1; } }, new BoolSet() { public void set(boolean v) { c.hideNametagsInF1 = v; } },
            "Hide F5 With Passengers", false, new BoolGet() { public boolean get() { return c.hideF5WithPassengers; } }, new BoolSet() { public void set(boolean v) { c.hideF5WithPassengers = v; } }, 0
        ));
        r.add(Row.floatSlider("nt_bg", "Background Opacity", 0.0f, 1.0f, 0.25f,
            new FloatGet() { public float get() { return c.backgroundOpacity; } },
            new FloatSet() { public void set(float v) { c.backgroundOpacity = v; } }, 0));
        r.add(Row.toggleSingleExp("Replace Own Nametag Color", false,
            new BoolGet() { public boolean get() { return c.replaceOwnNametagColor; } },
            new BoolSet() { public void set(boolean v) { c.replaceOwnNametagColor = v; } },
            false,
            new BoolGet() { public boolean get() { return c.replaceOwnColorExpanded; } },
            new BoolSet() { public void set(boolean v) { c.replaceOwnColorExpanded = v; } }, 0));
        if (c.replaceOwnColorExpanded) {
            r.add(Row.color("nt_ownCol", "Own Nametag Color", "#ffffffff",
                new StrGet() { public String get() { return c.ownNametagColor; } },
                new StrSet() { public void set(String v) { c.ownNametagColor = v; } }, 1));
        }
    }

    private static void buildParticleChangerRows(List<Row> r, final ModuleConfigs.ParticleChangerConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Hide All Particles", false, new BoolGet() { public boolean get() { return c.hideAllParticles; } }, new BoolSet() { public void set(boolean v) { c.hideAllParticles = v; } },
            "Hide First Person Particles", false, new BoolGet() { public boolean get() { return c.hideFirstPersonParticles; } }, new BoolSet() { public void set(boolean v) { c.hideFirstPersonParticles = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Hide Block Break Particles", false, new BoolGet() { public boolean get() { return c.hideBlockBreakParticles; } }, new BoolSet() { public void set(boolean v) { c.hideBlockBreakParticles = v; } },
            "Always Enchant Strikes", false, new BoolGet() { public boolean get() { return c.alwaysEnchantStrikes; } }, new BoolSet() { public void set(boolean v) { c.alwaysEnchantStrikes = v; } }, 0
        ));
        r.add(Row.section("PARTICLES", 0));
        appendParticleRow(r, "pc_crit", "Crit", c.crit);
        appendParticleRow(r, "pc_sharp", "Sharpness", c.sharpness);
        appendParticleRow(r, "pc_pot", "Potion", c.potion);
        appendParticleRow(r, "pc_flame", "Flame", c.flame);
        appendParticleRow(r, "pc_smoke", "Smoke", c.smoke);
        appendParticleRow(r, "pc_exp", "Explosion", c.explosion);
        appendParticleRow(r, "pc_heart", "Heart", c.heart);
        appendParticleRow(r, "pc_blk", "Block Break", c.blockBreak);
    }

    private static void appendParticleRow(List<Row> r, String prefix, String label, final ModuleConfigs.ParticleEntry e) {
        r.add(Row.toggleSingleExp(label, true,
            new BoolGet() { public boolean get() { return !e.hidden; } },
            new BoolSet() { public void set(boolean v) { e.hidden = !v; } },
            false,
            new BoolGet() { public boolean get() { return e.expanded; } },
            new BoolSet() { public void set(boolean v) { e.expanded = v; } }, 0));
        if (e.expanded) {
            r.add(Row.floatSlider(prefix + "_mul", "Particle Multiplier", 0.25f, 10.0f, 1.0f,
                new FloatGet() { public float get() { return e.multiplier; } },
                new FloatSet() { public void set(float v) { e.multiplier = v; } }, 1));
            r.add(Row.floatSlider(prefix + "_sc", "Scale", 0.25f, 2.0f, 1.0f,
                new FloatGet() { public float get() { return e.scale; } },
                new FloatSet() { public void set(float v) { e.scale = v; } }, 1));
            r.add(Row.toggleSingle("Custom Color", false,
                new BoolGet() { public boolean get() { return e.customColor; } },
                new BoolSet() { public void set(boolean v) { e.customColor = v; } }, 1));
            if (e.customColor) {
                r.add(Row.color(prefix + "_col", "Color", "#ffffffff",
                    new StrGet() { public String get() { return e.color; } },
                    new StrSet() { public void set(String v) { e.color = v; } }, 1));
            }
        }
    }

    private static void buildNickHiderRows(List<Row> r, final ModuleConfigs.NickHiderConfig c) {
        r.add(Row.section("SELF", 0));
        r.add(Row.togglePair(
            "Hide Name", true, new BoolGet() { public boolean get() { return c.hideName; } }, new BoolSet() { public void set(boolean v) { c.hideName = v; } },
            "Hide Own Skin", false, new BoolGet() { public boolean get() { return c.hideOwnSkin; } }, new BoolSet() { public void set(boolean v) { c.hideOwnSkin = v; } }, 0
        ));
        r.add(Row.textInput("nh_nick", "Nickname", "You",
            new StrGet() { public String get() { return c.nickname; } },
            new StrSet() { public void set(String v) { c.nickname = v; } }, 0));
        r.add(Row.section("OTHERS", 0));
        r.add(Row.togglePair(
            "Hide Others Names", false, new BoolGet() { public boolean get() { return c.hideOthersNames; } }, new BoolSet() { public void set(boolean v) { c.hideOthersNames = v; } },
            "Hide Others Skins", false, new BoolGet() { public boolean get() { return c.hideOthersSkins; } }, new BoolSet() { public void set(boolean v) { c.hideOthersSkins = v; } }, 0
        ));
        r.add(Row.textInput("nh_suf", "Custom Suffix", "Player",
            new StrGet() { public String get() { return c.customSuffix; } },
            new StrSet() { public void set(String v) { c.customSuffix = v; } }, 0));
    }

    private static void buildClockRows(List<Row> r, final ModuleConfigs.ClockConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("clk_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("clock", v); } }, 0));
        r.add(Row.section("FORMAT", 0));
        r.add(Row.togglePair(
            "Military Time", false, new BoolGet() { public boolean get() { return c.militaryTime; } }, new BoolSet() { public void set(boolean v) { c.militaryTime = v; } },
            "Show AM/PM", true, new BoolGet() { public boolean get() { return c.showAmPm; } }, new BoolSet() { public void set(boolean v) { c.showAmPm = v; } }, 0
        ));
        r.add(Row.toggleSingle("Show Seconds", false,
            new BoolGet() { public boolean get() { return c.showSeconds; } },
            new BoolSet() { public void set(boolean v) { c.showSeconds = v; } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Text Shadow", true, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Brackets", false, new BoolGet() { public boolean get() { return st.showBrackets; } }, new BoolSet() { public void set(boolean v) { st.showBrackets = v; } },
            false, new BoolGet() { public boolean get() { return st.bracketsExpanded; } }, new BoolSet() { public void set(boolean v) { st.bracketsExpanded = v; } }, 0
        ));
        if (st.bracketsExpanded) {
            r.add(Row.color("clk_brCol", "Bracket Color", "#ffffffff", new StrGet() { public String get() { return st.bracketColor; } }, new StrSet() { public void set(String v) { st.bracketColor = v; } }, 1));
        }
        r.add(Row.toggleSingleExp("Show Background", true,
            new BoolGet() { public boolean get() { return st.showBackground; } },
            new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false,
            new BoolGet() { public boolean get() { return st.bgExpanded; } },
            new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 0));
        if (st.bgExpanded) appendBackgroundRows(r, "clk", st, 1);
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("clk_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 0));
    }

    private static void buildMemoryUsageRows(List<Row> r, final ModuleConfigs.MemoryUsageConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("mem_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("memory_usage", v); } }, 0));
        r.add(Row.section("COLOR", 0));
        r.add(Row.toggleSingle("Color Based on Usage", true,
            new BoolGet() { public boolean get() { return c.colorBasedOnUsage; } },
            new BoolSet() { public void set(boolean v) { c.colorBasedOnUsage = v; } }, 0));
        if (c.colorBasedOnUsage) {
            r.add(Row.color("mem_low", "Low Mem Color", "#ff55ff55", new StrGet() { public String get() { return c.lowMemColor; } }, new StrSet() { public void set(String v) { c.lowMemColor = v; } }, 0));
            r.add(Row.color("mem_med", "Med Mem Color", "#ffffff55", new StrGet() { public String get() { return c.medMemColor; } }, new StrSet() { public void set(String v) { c.medMemColor = v; } }, 0));
            r.add(Row.color("mem_high", "High Mem Color", "#ffff5555", new StrGet() { public String get() { return c.highMemColor; } }, new StrSet() { public void set(String v) { c.highMemColor = v; } }, 0));
        } else {
            r.add(Row.color("mem_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 0));
        }
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Text Shadow", true, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Brackets", false, new BoolGet() { public boolean get() { return st.showBrackets; } }, new BoolSet() { public void set(boolean v) { st.showBrackets = v; } },
            false, new BoolGet() { public boolean get() { return st.bracketsExpanded; } }, new BoolSet() { public void set(boolean v) { st.bracketsExpanded = v; } }, 0
        ));
        if (st.bracketsExpanded) {
            r.add(Row.color("mem_brCol", "Bracket Color", "#ffffffff", new StrGet() { public String get() { return st.bracketColor; } }, new StrSet() { public void set(String v) { st.bracketColor = v; } }, 1));
        }
        r.add(Row.toggleSingleExp("Show Background", true,
            new BoolGet() { public boolean get() { return st.showBackground; } },
            new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false,
            new BoolGet() { public boolean get() { return st.bgExpanded; } },
            new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 0));
        if (st.bgExpanded) appendBackgroundRows(r, "mem", st, 1);
    }

    private static void buildComboCounterRows(List<Row> r, final ModuleConfigs.ComboCounterConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("cmb_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("combo_counter", v); } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Background", false, new BoolGet() { public boolean get() { return st.showBackground; } }, new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return st.bgExpanded; } }, new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 0
        ));
        if (st.bgExpanded) appendBackgroundRows(r, "cmb", st, 1);
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("cmb_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 0));
    }

    private static void buildReachDisplayRows(List<Row> r, final ModuleConfigs.ReachDisplayConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("rch_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("reach_display", v); } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Reverse Order", false, new BoolGet() { public boolean get() { return c.reverseOrder; } }, new BoolSet() { public void set(boolean v) { c.reverseOrder = v; } },
            "Hide 0 Blocks", false, new BoolGet() { public boolean get() { return c.hideZeroBlocks; } }, new BoolSet() { public void set(boolean v) { c.hideZeroBlocks = v; } }, 0
        ));
        r.add(Row.togglePairExp(
            "Highlight Players in Range", false, new BoolGet() { public boolean get() { return c.highlightPlayersInRange; } }, new BoolSet() { public void set(boolean v) { c.highlightPlayersInRange = v; } },
            false, new BoolGet() { public boolean get() { return c.highlightExpanded; } }, new BoolSet() { public void set(boolean v) { c.highlightExpanded = v; } },
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null, 0
        ));
        if (c.highlightExpanded) {
            r.add(Row.color("rch_hlCol", "Highlight Color", "#4d00ff00", new StrGet() { public String get() { return c.highlightColor; } }, new StrSet() { public void set(String v) { c.highlightColor = v; } }, 1));
        }
        r.add(Row.toggleSingleExp("Show Background", false,
            new BoolGet() { public boolean get() { return st.showBackground; } },
            new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false,
            new BoolGet() { public boolean get() { return st.bgExpanded; } },
            new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 0));
        if (st.bgExpanded) appendBackgroundRows(r, "rch", st, 1);
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("rch_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 0));
    }

    private static void buildTimeChangerRows(List<Row> r, final ModuleConfigs.TimeChangerConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.intSlider("tc_time", "Time", 0, 24000, 12000,
            new IntGet() { public int get() { return c.time; } },
            new IntSet() { public void set(int v) { c.time = v; } }, 0));
        r.add(Row.selector("tc_sky", "Overworld Sky", new String[]{"DEFAULT", "NETHER", "END"}, "DEFAULT",
            new StrGet() { public String get() { return c.overworldSky; } },
            new StrSet() { public void set(String v) { c.overworldSky = v; } }, 0));
        r.add(Row.intSlider("tc_horizon", "Horizon Y Level", 0, 63, 63,
            new IntGet() { public int get() { return c.horizonYLevel; } },
            new IntSet() { public void set(int v) { c.horizonYLevel = v; } }, 0));
        r.add(Row.toggleSingle("Use Real Current Time", false,
            new BoolGet() { public boolean get() { return c.useRealCurrentTime; } },
            new BoolSet() { public void set(boolean v) { c.useRealCurrentTime = v; } }, 0));
        r.add(Row.keybind("tc_inc", "Increase Time Keybind",
            new StrGet() { public String get() { return c.increaseTimeKey; } },
            new StrSet() { public void set(String v) { c.increaseTimeKey = v; } }, 0));
        r.add(Row.keybind("tc_dec", "Decrease Time Keybind",
            new StrGet() { public String get() { return c.decreaseTimeKey; } },
            new StrSet() { public void set(String v) { c.decreaseTimeKey = v; } }, 0));
        r.add(Row.toggleSingleExp("Time Passage", false,
            new BoolGet() { public boolean get() { return c.timePassage; } },
            new BoolSet() { public void set(boolean v) { c.timePassage = v; } },
            false,
            new BoolGet() { public boolean get() { return c.timePassageExpanded; } },
            new BoolSet() { public void set(boolean v) { c.timePassageExpanded = v; } }, 0));
        if (c.timePassageExpanded) {
            r.add(Row.intSlider("tc_speed", "Speed", 0, 20, 1,
                new IntGet() { public int get() { return c.timePassageSpeed; } },
                new IntSet() { public void set(int v) { c.timePassageSpeed = v; } }, 1));
        }
    }

    private static void buildServerAddressRows(List<Row> r, final ModuleConfigs.ServerAddressConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("srv_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("server_address", v); } }, 0));
        r.add(Row.section("SETTINGS", 0));
        r.add(Row.toggleSingle("Display Server Icon", false,
            new BoolGet() { public boolean get() { return c.displayServerIcon; } },
            new BoolSet() { public void set(boolean v) { c.displayServerIcon = v; } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Background", false, new BoolGet() { public boolean get() { return st.showBackground; } }, new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return st.bgExpanded; } }, new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 0
        ));
        if (st.bgExpanded) appendBackgroundRows(r, "srv", st, 1);
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("srv_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 0));
    }

    private static void buildSaturationRows(List<Row> r, final ModuleConfigs.SaturationConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.toggleSingleExp("Saturation HUD", false,
            new BoolGet() { public boolean get() { return c.saturationHud; } },
            new BoolSet() { public void set(boolean v) { c.saturationHud = v; } },
            true,
            new BoolGet() { public boolean get() { return c.saturationHudExpanded; } },
            new BoolSet() { public void set(boolean v) { c.saturationHudExpanded = v; } }, 0));
        if (c.saturationHudExpanded) {
            r.add(Row.floatSlider("sat_scale", "Scale", 0.5f, 3.0f, 1.0f,
                new FloatGet() { public float get() { return st.scale; } },
                new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("saturation", v); } }, 1));
            r.add(Row.section("GENERAL", 1));
            r.add(Row.togglePairExp(
                "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
                false, null, null,
                "Show Background", false, new BoolGet() { public boolean get() { return st.showBackground; } }, new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
                false, new BoolGet() { public boolean get() { return st.bgExpanded; } }, new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 1
            ));
            if (st.bgExpanded) appendBackgroundRows(r, "sat", st, 2);
            r.add(Row.section("COLOR", 1));
            r.add(Row.color("sat_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 1));
        }
        r.add(Row.section("OVERLAY", 0));
        r.add(Row.togglePair(
            "Show Saturation Overlay", false, new BoolGet() { public boolean get() { return c.showSaturationOverlay; } }, new BoolSet() { public void set(boolean v) { c.showSaturationOverlay = v; } },
            "Show Potential Hunger", false, new BoolGet() { public boolean get() { return c.showPotentialHunger; } }, new BoolSet() { public void set(boolean v) { c.showPotentialHunger = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Show Potential Saturation", false, new BoolGet() { public boolean get() { return c.showPotentialSaturation; } }, new BoolSet() { public void set(boolean v) { c.showPotentialSaturation = v; } },
            "Show Tooltip Info", false, new BoolGet() { public boolean get() { return c.showTooltipInfo; } }, new BoolSet() { public void set(boolean v) { c.showTooltipInfo = v; } }, 0
        ));
        r.add(Row.toggleSingle("Use Inverse Color", false,
            new BoolGet() { public boolean get() { return c.useInverseColor; } },
            new BoolSet() { public void set(boolean v) { c.useInverseColor = v; } }, 0));
        r.add(Row.color("sat_col", "Saturation Color", "#ffffc600",
            new StrGet() { public String get() { return c.saturationColor; } },
            new StrSet() { public void set(String v) { c.saturationColor = v; } }, 0));
    }

    private static void buildTntCountdownRows(List<Row> r, final ModuleConfigs.TntCountdownConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.intSlider("tnt_adj", "Adjust Tnt Fuse Time", -40, 40, 0,
            new IntGet() { public int get() { return c.adjustFuseTime; } },
            new IntSet() { public void set(int v) { c.adjustFuseTime = v; } }, 0));
        r.add(Row.section("EXTRA RENDER OPTIONS", 0));
        r.add(Row.toggleSingle("Show Background", false,
            new BoolGet() { public boolean get() { return c.showBackground; } },
            new BoolSet() { public void set(boolean v) { c.showBackground = v; } }, 0));
        r.add(Row.textInput("tnt_pref", "Text Prefix", "",
            new StrGet() { public String get() { return c.textPrefix; } },
            new StrSet() { public void set(String v) { c.textPrefix = v; } }, 0));
        r.add(Row.toggleSingle("Text Shadow", false,
            new BoolGet() { public boolean get() { return c.textShadow; } },
            new BoolSet() { public void set(boolean v) { c.textShadow = v; } }, 0));
        r.add(Row.section("COLOR", 0));
        r.add(Row.toggleSingleExp("Static Color", false,
            new BoolGet() { public boolean get() { return c.staticColor; } },
            new BoolSet() { public void set(boolean v) { c.staticColor = v; } },
            false,
            new BoolGet() { public boolean get() { return c.staticColorExpanded; } },
            new BoolSet() { public void set(boolean v) { c.staticColorExpanded = v; } }, 0));
        if (c.staticColorExpanded) {
            r.add(Row.color("tnt_col", "Color", "#ff00ff00",
                new StrGet() { public String get() { return c.color; } },
                new StrSet() { public void set(String v) { c.color = v; } }, 1));
        }
        r.add(Row.color("tnt_prefCol", "Prefix Color", "#ffffffff",
            new StrGet() { public String get() { return c.prefixColor; } },
            new StrSet() { public void set(String v) { c.prefixColor = v; } }, 0));
    }

    private static void buildShinyPotsRows(List<Row> r, final ModuleConfigs.ShinyPotsConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Show Potion Color", false, new BoolGet() { public boolean get() { return c.showPotionColor; } }, new BoolSet() { public void set(boolean v) { c.showPotionColor = v; } },
            "Render Glint Behind Potion", false, new BoolGet() { public boolean get() { return c.renderGlintBehindPotion; } }, new BoolSet() { public void set(boolean v) { c.renderGlintBehindPotion = v; } }, 0
        ));
        r.add(Row.toggleSingle("Render Glint Over Entire Slot", false,
            new BoolGet() { public boolean get() { return c.renderGlintOverEntireSlot; } },
            new BoolSet() { public void set(boolean v) { c.renderGlintOverEntireSlot = v; } }, 0));
    }

    private static void buildBlockOutlineRows(List<Row> r, final ModuleConfigs.BlockOutlineConfig c) {
        r.add(Row.section("OUTLINE", 0));
        r.add(Row.toggleSingleExp("Block Outline", false,
            new BoolGet() { public boolean get() { return c.blockOutline; } },
            new BoolSet() { public void set(boolean v) { c.blockOutline = v; } },
            false,
            new BoolGet() { public boolean get() { return c.outlineExpanded; } },
            new BoolSet() { public void set(boolean v) { c.outlineExpanded = v; } }, 0));
        if (c.outlineExpanded) {
            r.add(Row.floatSlider("bo_w", "Block Outline Width", 0.5f, 10.0f, 2.0f,
                new FloatGet() { public float get() { return c.outlineWidth; } },
                new FloatSet() { public void set(float v) { c.outlineWidth = v; } }, 1));
            r.add(Row.selector("bo_mode", "Block Outline Mode", new String[]{"Static", "Rainbow", "Blend"}, "Static",
                new StrGet() { public String get() { return c.outlineMode; } },
                new StrSet() { public void set(String v) { c.outlineMode = v; } }, 1));
            r.add(Row.color("bo_col", "Block Outline Color", "#66000000",
                new StrGet() { public String get() { return c.outlineColor; } },
                new StrSet() { public void set(String v) { c.outlineColor = v; } }, 1));
            if ("Blend".equalsIgnoreCase(c.outlineMode)) {
                r.add(Row.color("bo_col2", "Block Outline Color End", "#66000000",
                    new StrGet() { public String get() { return c.outlineColorEnd; } },
                    new StrSet() { public void set(String v) { c.outlineColorEnd = v; } }, 1));
            }
            boolean showOutTrav = "Rainbow".equalsIgnoreCase(c.outlineMode) || "Blend".equalsIgnoreCase(c.outlineMode);
            if (showOutTrav) {
                r.add(Row.togglePairExp(
                    "Interpolate Alpha", false, new BoolGet() { public boolean get() { return c.outlineInterpolateAlpha; } }, new BoolSet() { public void set(boolean v) { c.outlineInterpolateAlpha = v; } },
                    false, null, null,
                    "Traversal", false, new BoolGet() { public boolean get() { return c.outlineTraversal; } }, new BoolSet() { public void set(boolean v) { c.outlineTraversal = v; } },
                    false, new BoolGet() { public boolean get() { return c.outlineTraversalExpanded; } }, new BoolSet() { public void set(boolean v) { c.outlineTraversalExpanded = v; } }, 1
                ));
                if (c.outlineTraversalExpanded) {
                    r.add(Row.intSlider("bo_tspd", "Traversal Speed", 1, 10, 3,
                        new IntGet() { public int get() { return c.outlineTraversalSpeed; } },
                        new IntSet() { public void set(int v) { c.outlineTraversalSpeed = v; } }, 2));
                }
            } else {
                r.add(Row.toggleSingle("Interpolate Alpha", false,
                    new BoolGet() { public boolean get() { return c.outlineInterpolateAlpha; } },
                    new BoolSet() { public void set(boolean v) { c.outlineInterpolateAlpha = v; } }, 1));
            }
        }
        r.add(Row.section("OVERLAY", 0));
        r.add(Row.toggleSingleExp("Block Overlay", false,
            new BoolGet() { public boolean get() { return c.blockOverlay; } },
            new BoolSet() { public void set(boolean v) { c.blockOverlay = v; } },
            false,
            new BoolGet() { public boolean get() { return c.overlayExpanded; } },
            new BoolSet() { public void set(boolean v) { c.overlayExpanded = v; } }, 0));
        if (c.overlayExpanded) {
            r.add(Row.selector("bov_mode", "Block Overlay Mode", new String[]{"Static", "Rainbow", "Blend", "Inverted", "Darken"}, "Static",
                new StrGet() { public String get() { return c.overlayMode; } },
                new StrSet() { public void set(String v) { c.overlayMode = v; } }, 1));
            boolean isSpecial = "Inverted".equalsIgnoreCase(c.overlayMode) || "Darken".equalsIgnoreCase(c.overlayMode);
            if (!isSpecial) {
                r.add(Row.color("bov_col", "Block Overlay Color", "#1a000000",
                    new StrGet() { public String get() { return c.overlayColor; } },
                    new StrSet() { public void set(String v) { c.overlayColor = v; } }, 1));
                if ("Blend".equalsIgnoreCase(c.overlayMode)) {
                    r.add(Row.color("bov_col2", "Block Overlay Color End", "#1a000000",
                        new StrGet() { public String get() { return c.overlayColorEnd; } },
                        new StrSet() { public void set(String v) { c.overlayColorEnd = v; } }, 1));
                }
                boolean showOvTrav = "Rainbow".equalsIgnoreCase(c.overlayMode) || "Blend".equalsIgnoreCase(c.overlayMode);
                if (showOvTrav && "Blend".equalsIgnoreCase(c.overlayMode)) {
                    r.add(Row.togglePairExp(
                        "Interpolate Alpha", false, new BoolGet() { public boolean get() { return c.overlayInterpolateAlpha; } }, new BoolSet() { public void set(boolean v) { c.overlayInterpolateAlpha = v; } },
                        false, null, null,
                        "Traversal", false, new BoolGet() { public boolean get() { return c.overlayTraversal; } }, new BoolSet() { public void set(boolean v) { c.overlayTraversal = v; } },
                        false, new BoolGet() { public boolean get() { return c.overlayTraversalExpanded; } }, new BoolSet() { public void set(boolean v) { c.overlayTraversalExpanded = v; } }, 1
                    ));
                    if (c.overlayTraversalExpanded) {
                        r.add(Row.intSlider("bov_tspd", "Traversal Speed", 1, 10, 3,
                            new IntGet() { public int get() { return c.overlayTraversalSpeed; } },
                            new IntSet() { public void set(int v) { c.overlayTraversalSpeed = v; } }, 2));
                    }
                } else if (showOvTrav) {
                    r.add(Row.toggleSingleExp("Traversal", false,
                        new BoolGet() { public boolean get() { return c.overlayTraversal; } },
                        new BoolSet() { public void set(boolean v) { c.overlayTraversal = v; } },
                        false,
                        new BoolGet() { public boolean get() { return c.overlayTraversalExpanded; } },
                        new BoolSet() { public void set(boolean v) { c.overlayTraversalExpanded = v; } }, 1));
                    if (c.overlayTraversalExpanded) {
                        r.add(Row.intSlider("bov_tspd", "Traversal Speed", 1, 10, 3,
                            new IntGet() { public int get() { return c.overlayTraversalSpeed; } },
                            new IntSet() { public void set(int v) { c.overlayTraversalSpeed = v; } }, 2));
                    }
                }
            }
        }
        r.add(Row.section("EXTRA RENDER OPTIONS", 0));
        r.add(Row.togglePair(
            "Side", false, new BoolGet() { public boolean get() { return c.side; } }, new BoolSet() { public void set(boolean v) { c.side = v; } },
            "Show Hidden Foliage", false, new BoolGet() { public boolean get() { return c.showHiddenFoliage; } }, new BoolSet() { public void set(boolean v) { c.showHiddenFoliage = v; } }, 0
        ));
    }

    private static void buildBossBarRows(List<Row> r, final ModuleConfigs.BossBarConfig c) {
        r.add(Row.floatSlider("bb_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } },
            new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("boss_bar", v); } }, 0));
        r.add(Row.togglePair(
            "Render Health", false, new BoolGet() { public boolean get() { return c.renderHealth; } }, new BoolSet() { public void set(boolean v) { c.renderHealth = v; } },
            "Render Text", false, new BoolGet() { public boolean get() { return c.renderText; } }, new BoolSet() { public void set(boolean v) { c.renderText = v; } }, 0
        ));
        r.add(Row.togglePairExp(
            "Use Custom Boss Bar", false, new BoolGet() { public boolean get() { return c.useCustomBossBar; } }, new BoolSet() { public void set(boolean v) { c.useCustomBossBar = v; } },
            false, new BoolGet() { public boolean get() { return c.customBarExpanded; } }, new BoolSet() { public void set(boolean v) { c.customBarExpanded = v; } },
            "Lock to Vanilla Position", false, new BoolGet() { public boolean get() { return c.lockToVanillaPosition; } }, new BoolSet() { public void set(boolean v) { c.lockToVanillaPosition = v; } },
            false, null, null, 0
        ));
        if (c.customBarExpanded) {
            r.add(Row.color("bb_col", "Boss Bar Color", "#fff249f2",
                new StrGet() { public String get() { return c.bossBarColor; } },
                new StrSet() { public void set(String v) { c.bossBarColor = v; } }, 1));
        }
        r.add(Row.toggleSingle("Use Minecraft GUI Scale", false,
            new BoolGet() { public boolean get() { return c.useMcGuiScale; } },
            new BoolSet() { public void set(boolean v) { c.useMcGuiScale = v; } }, 0));
    }

    private static void buildFreelookRows(List<Row> r, final ModuleConfigs.FreelookConfig c) {
        r.add(Row.selector("fl_mode", "List Mode", new String[]{"THIRD", "FORWARD", "FIRST"}, "THIRD",
            new StrGet() { public String get() { return c.listMode; } },
            new StrSet() { public void set(String v) { c.listMode = v; } }, 0));
        r.add(Row.togglePair(
            "Invert Pitch (Up and Down)", false, new BoolGet() { public boolean get() { return c.invertPitch; } }, new BoolSet() { public void set(boolean v) { c.invertPitch = v; } },
            "Invert Yaw (Left and Right)", false, new BoolGet() { public boolean get() { return c.invertYaw; } }, new BoolSet() { public void set(boolean v) { c.invertYaw = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Toggle Freelook", false, new BoolGet() { public boolean get() { return c.toggleFreelook; } }, new BoolSet() { public void set(boolean v) { c.toggleFreelook = v; } },
            "Smooth Camera Movement", false, new BoolGet() { public boolean get() { return c.smoothCameraMovement; } }, new BoolSet() { public void set(boolean v) { c.smoothCameraMovement = v; } }, 0
        ));
        r.add(Row.keybind("fl_key", "Freelook",
            new StrGet() { public String get() { return c.freelookKey; } },
            new StrSet() { public void set(String v) { c.freelookKey = v; } }, 0));
    }

    private static void buildMenuBlurRows(List<Row> r, final ModuleConfigs.MenuBlurConfig c) {
        r.add(Row.intSlider("mb_str", "Blur Strength", 1, 10, 4,
            new IntGet() { public int get() { return c.blurStrength; } },
            new IntSet() { public void set(int v) { c.blurStrength = v; } }, 0));
        r.add(Row.toggleSingle("Show Com UI Blur", false,
            new BoolGet() { public boolean get() { return c.showComUiBlur; } },
            new BoolSet() { public void set(boolean v) { c.showComUiBlur = v; } }, 0));
        r.add(Row.color("mb_comBg", "Com UI Background Color", "#00000000",
            new StrGet() { public String get() { return c.comUiBgColor; } },
            new StrSet() { public void set(String v) { c.comUiBgColor = v; } }, 0));
        r.add(Row.toggleSingle("Show Inventory Blur", false,
            new BoolGet() { public boolean get() { return c.showInventoryBlur; } },
            new BoolSet() { public void set(boolean v) { c.showInventoryBlur = v; } }, 0));
        r.add(Row.color("mb_invBg", "Inventory Background Color", "#6f000000",
            new StrGet() { public String get() { return c.inventoryBgColor; } },
            new StrSet() { public void set(String v) { c.inventoryBgColor = v; } }, 0));
        r.add(Row.toggleSingle("Show Pause Screen Blur", false,
            new BoolGet() { public boolean get() { return c.showPauseScreenBlur; } },
            new BoolSet() { public void set(boolean v) { c.showPauseScreenBlur = v; } }, 0));
        r.add(Row.color("mb_psBg", "Pause Screen Background Color", "#6f000000",
            new StrGet() { public String get() { return c.pauseScreenBgColor; } },
            new StrSet() { public void set(String v) { c.pauseScreenBgColor = v; } }, 0));
    }

    private static void buildHitboxRows(List<Row> r, final ModuleConfigs.HitboxConfig c) {
        r.add(Row.selector("hb_pat", "Line Pattern", new String[]{"SOLID", "DASHED", "DOTTED"}, "SOLID",
            new StrGet() { public String get() { return c.linePattern; } },
            new StrSet() { public void set(String v) { c.linePattern = v; } }, 0));
        r.add(Row.toggleSingleExp("Max Showable Distance", false,
            new BoolGet() { public boolean get() { return c.maxDistanceEnabled; } },
            new BoolSet() { public void set(boolean v) { c.maxDistanceEnabled = v; } },
            false,
            new BoolGet() { public boolean get() { return c.maxDistanceExpanded; } },
            new BoolSet() { public void set(boolean v) { c.maxDistanceExpanded = v; } }, 0));
        if (c.maxDistanceExpanded) {
            r.add(Row.intSlider("hb_dist", "Distance", 8, 128, 64,
                new IntGet() { public int get() { return c.maxDistance; } },
                new IntSet() { public void set(int v) { c.maxDistance = v; } }, 1));
        }
        appendHitboxCat(r, "hb_pl", "Players", c.players, true);
        appendHitboxCat(r, "hb_it", "Items", c.items, false);
        appendHitboxCat(r, "hb_xp", "Exp Orbs", c.expOrbs, false);
        appendHitboxCat(r, "hb_if", "Item Frames", c.itemFrames, false);
        appendHitboxCat(r, "hb_fw", "Fireworks", c.fireworks, false);
        appendHitboxCat(r, "hb_ws", "Wither Skulls", c.witherSkulls, false);
        appendHitboxCat(r, "hb_sb", "Snowballs", c.snowballs, false);
        appendHitboxCat(r, "hb_fb", "Fireballs", c.fireballs, false);
        appendHitboxCat(r, "hb_ar", "Arrows", c.arrows, false);
        appendHitboxCat(r, "hb_pr", "Projectiles", c.projectiles, false);
        appendHitboxCat(r, "hb_mn", "Monsters", c.monsters, true);
        appendHitboxCat(r, "hb_ps", "Passive", c.passive, true);
        appendHitboxCat(r, "hb_ot", "Other Entities", c.other, false);
    }

    private static void appendHitboxCat(List<Row> r, String p, String label, final ModuleConfigs.HitboxEntry e, boolean living) {
        r.add(Row.toggleSingleExp(label, false,
            new BoolGet() { public boolean get() { return e.enabled; } },
            new BoolSet() { public void set(boolean v) { e.enabled = v; } },
            false,
            new BoolGet() { public boolean get() { return e.expanded; } },
            new BoolSet() { public void set(boolean v) { e.expanded = v; } }, 0));
        if (!e.expanded) return;
        r.add(Row.floatSlider(p + "_w", "Line Width", 0.5f, 6.0f, 1.0f,
            new FloatGet() { public float get() { return e.lineWidth; } },
            new FloatSet() { public void set(float v) { e.lineWidth = v; } }, 1));
        r.add(Row.color(p + "_col", "Line Color", "#ffffffff",
            new StrGet() { public String get() { return e.lineColor; } },
            new StrSet() { public void set(String v) { e.lineColor = v; } }, 1));
        if (living) {
            r.add(Row.togglePairExp(
                "Show Hittable Color", false, new BoolGet() { public boolean get() { return e.showHittableColor; } }, new BoolSet() { public void set(boolean v) { e.showHittableColor = v; } },
                false, new BoolGet() { public boolean get() { return e.hittableExpanded; } }, new BoolSet() { public void set(boolean v) { e.hittableExpanded = v; } },
                "Only Show When Hittable", false, new BoolGet() { public boolean get() { return e.onlyShowWhenHittable; } }, new BoolSet() { public void set(boolean v) { e.onlyShowWhenHittable = v; } },
                false, null, null, 1
            ));
            if (e.hittableExpanded) {
                r.add(Row.color(p + "_hcol", "Hittable Color", "#ff00ff00",
                    new StrGet() { public String get() { return e.hittableColor; } },
                    new StrSet() { public void set(String v) { e.hittableColor = v; } }, 2));
            }
            r.add(Row.togglePairExp(
                "Show Damaged Color", false, new BoolGet() { public boolean get() { return e.showDamagedColor; } }, new BoolSet() { public void set(boolean v) { e.showDamagedColor = v; } },
                false, new BoolGet() { public boolean get() { return e.damagedExpanded; } }, new BoolSet() { public void set(boolean v) { e.damagedExpanded = v; } },
                "Show Look Vector", false, new BoolGet() { public boolean get() { return e.showLookVector; } }, new BoolSet() { public void set(boolean v) { e.showLookVector = v; } },
                false, null, null, 1
            ));
            if (e.damagedExpanded) {
                r.add(Row.color(p + "_dcol", "Damaged Color", "#ffff0000",
                    new StrGet() { public String get() { return e.damagedColor; } },
                    new StrSet() { public void set(String v) { e.damagedColor = v; } }, 2));
            }
        } else {
            r.add(Row.toggleSingle("Show Look Vector", false,
                new BoolGet() { public boolean get() { return e.showLookVector; } },
                new BoolSet() { public void set(boolean v) { e.showLookVector = v; } }, 1));
        }
    }

    private static void buildFullbrightRows(List<Row> r, final ModuleConfigs.FullbrightConfig c) {
        r.add(Row.section("PERFORMANCE", 0));
        r.add(Row.keybind("fb_key", "Full Bright Toggle",
            new StrGet() { public String get() { return c.toggleKey; } },
            new StrSet() { public void set(String v) { c.toggleKey = v; } }, 0));
        r.add(Row.section("BRIGHTNESS BOOST (1.0 = VANILLA BRIGHT, 10.0 = 10X BRIGHT)", 0));
        r.add(Row.floatSlider("fb_boost", "Boost Factor", 1.0f, 10.0f, 10.0f,
            new FloatGet() { public float get() { return c.boostFactor; } },
            new FloatSet() { public void set(float v) { c.boostFactor = v; } }, 0));
        r.add(Row.section("SERVERS", 0));
        r.add(Row.toggleSingle("Auto-Disable on Servers", false,
            new BoolGet() { public boolean get() { return c.autoDisableOnServers; } },
            new BoolSet() { public void set(boolean v) { c.autoDisableOnServers = v; } }, 0));
    }

    private static void buildWeatherChangerRows(List<Row> r, final ModuleConfigs.WeatherChangerConfig c) {
        r.add(Row.selector("wc_mode", "Weather Mode", new String[]{"Clear", "Rain", "Snow", "Natural"}, "Clear",
            new StrGet() { public String get() { return c.weatherMode; } },
            new StrSet() { public void set(String v) { c.weatherMode = v; } }, 0));
        if (!"Clear".equalsIgnoreCase(c.weatherMode)) {
            r.add(Row.floatSlider("wc_str", "Rain/Snow Strength", 0.0f, 2.0f, 1.0f,
                new FloatGet() { public float get() { return c.rainSnowStrength; } },
                new FloatSet() { public void set(float v) { c.rainSnowStrength = v; } }, 0));
            r.add(Row.color("wc_col", "Rain/Snow Color", "#ffffffff",
                new StrGet() { public String get() { return c.rainSnowColor; } },
                new StrSet() { public void set(String v) { c.rainSnowColor = v; } }, 0));
        }
        r.add(Row.toggleSingleExp("Thunder", false,
            new BoolGet() { public boolean get() { return c.thunder; } },
            new BoolSet() { public void set(boolean v) { c.thunder = v; } },
            false,
            new BoolGet() { public boolean get() { return c.thunderExpanded; } },
            new BoolSet() { public void set(boolean v) { c.thunderExpanded = v; } }, 0));
        if (c.thunderExpanded) {
            r.add(Row.toggleSingle("Play Thunder Sounds", false,
                new BoolGet() { public boolean get() { return c.playThunderSounds; } },
                new BoolSet() { public void set(boolean v) { c.playThunderSounds = v; } }, 1));
            r.add(Row.floatSlider("wc_lfreq", "Lightning Frequency", 0.1f, 5.0f, 1.0f,
                new FloatGet() { public float get() { return c.lightningFrequency; } },
                new FloatSet() { public void set(float v) { c.lightningFrequency = v; } }, 1));
            r.add(Row.floatSlider("wc_lrad", "Lightning Radius", 16.0f, 256.0f, 128.0f,
                new FloatGet() { public float get() { return c.lightningRadius; } },
                new FloatSet() { public void set(float v) { c.lightningRadius = v; } }, 1));
            r.add(Row.floatSlider("wc_ly", "Lightning Y Offset", -64.0f, 64.0f, 0.0f,
                new FloatGet() { public float get() { return c.lightningYOffset; } },
                new FloatSet() { public void set(float v) { c.lightningYOffset = v; } }, 1));
        }
    }

    private static void buildChunkBordersRows(List<Row> r, final ModuleConfigs.ChunkBordersConfig c) {
        r.add(Row.keybind("cb_key", "Toggle Chunk Borders",
            new StrGet() { public String get() { return c.toggleKey; } },
            new StrSet() { public void set(String v) { c.toggleKey = v; } }, 0));
        r.add(Row.togglePairExp(
            "Grid", false, new BoolGet() { public boolean get() { return c.grid; } }, new BoolSet() { public void set(boolean v) { c.grid = v; } },
            false, new BoolGet() { public boolean get() { return c.gridExpanded; } }, new BoolSet() { public void set(boolean v) { c.gridExpanded = v; } },
            "Inner Corners", false, new BoolGet() { public boolean get() { return c.innerCorners; } }, new BoolSet() { public void set(boolean v) { c.innerCorners = v; } },
            false, new BoolGet() { public boolean get() { return c.innerExpanded; } }, new BoolSet() { public void set(boolean v) { c.innerExpanded = v; } }, 0
        ));
        if (c.gridExpanded) {
            r.add(Row.intSlider("cb_gsz", "Grid Size", 1, 8, 1,
                new IntGet() { public int get() { return c.gridSize; } },
                new IntSet() { public void set(int v) { c.gridSize = v; } }, 1));
            r.add(Row.intSlider("cb_gth", "Line Thickness", 1, 5, 1,
                new IntGet() { public int get() { return c.gridThickness; } },
                new IntSet() { public void set(int v) { c.gridThickness = v; } }, 1));
            r.add(Row.color("cb_gcol", "Grid Color", "#ffffff00",
                new StrGet() { public String get() { return c.gridColor; } },
                new StrSet() { public void set(String v) { c.gridColor = v; } }, 1));
        }
        if (c.innerExpanded) {
            r.add(Row.intSlider("cb_ith", "Line Thickness", 1, 5, 1,
                new IntGet() { public int get() { return c.innerThickness; } },
                new IntSet() { public void set(int v) { c.innerThickness = v; } }, 1));
            r.add(Row.color("cb_icol", "Inner Chunk Corner Color", "#ff0000ff",
                new StrGet() { public String get() { return c.innerColor; } },
                new StrSet() { public void set(String v) { c.innerColor = v; } }, 1));
        }
        r.add(Row.toggleSingleExp("Outer Corners", false,
            new BoolGet() { public boolean get() { return c.outerCorners; } },
            new BoolSet() { public void set(boolean v) { c.outerCorners = v; } },
            false,
            new BoolGet() { public boolean get() { return c.outerExpanded; } },
            new BoolSet() { public void set(boolean v) { c.outerExpanded = v; } }, 0));
        if (c.outerExpanded) {
            r.add(Row.intSlider("cb_oth", "Line Thickness", 1, 5, 1,
                new IntGet() { public int get() { return c.outerThickness; } },
                new IntSet() { public void set(int v) { c.outerThickness = v; } }, 1));
            r.add(Row.color("cb_ocol", "Outer Chunk Corner Color", "#ffff0000",
                new StrGet() { public String get() { return c.outerColor; } },
                new StrSet() { public void set(String v) { c.outerColor = v; } }, 1));
        }
    }

    private static void buildHurtCamRows(List<Row> r, final ModuleConfigs.HurtCamConfig c) {
        r.add(Row.toggleSingle("Disable Hurt Shake", false,
            new BoolGet() { public boolean get() { return c.disableHurtShake; } },
            new BoolSet() { public void set(boolean v) { c.disableHurtShake = v; } }, 0));
    }

    private static void buildDamageTintRows(List<Row> r, final ModuleConfigs.DamageTintConfig c) {
        r.add(Row.color("dt_col", "Tint Color", "#ffff0000",
            new StrGet() { public String get() { return c.tintColor; } },
            new StrSet() { public void set(String v) { c.tintColor = v; } }, 0));
        r.add(Row.floatSlider("dt_int", "Intensity", 0.0f, 1.0f, 1.0f,
            new FloatGet() { public float get() { return c.intensity; } },
            new FloatSet() { public void set(float v) { c.intensity = v; } }, 0));
        r.add(Row.intSlider("dt_hp", "Show Below % Health", 0, 100, 100,
            new IntGet() { public int get() { return c.showBelowHealthPct; } },
            new IntSet() { public void set(int v) { c.showBelowHealthPct = v; } }, 0));
    }

    private static void buildOverlayRows(List<Row> r, final ModuleConfigs.OverlayConfig c) {
        r.add(Row.section("FIRST PERSON OPTIONS", 0));
        r.add(Row.selector("ov_glint", "Show Enchantment Glint", new String[]{"All", "Inventory Only", "None"}, "All",
            new StrGet() { public String get() { return c.enchantmentGlint; } },
            new StrSet() { public void set(String v) { c.enchantmentGlint = v; } }, 0));
        r.add(Row.togglePair(
            "Minimal View Bobbing", false, new BoolGet() { public boolean get() { return c.minimalViewBobbing; } }, new BoolSet() { public void set(boolean v) { c.minimalViewBobbing = v; } },
            "No Map Bobbing", false, new BoolGet() { public boolean get() { return c.noMapBobbing; } }, new BoolSet() { public void set(boolean v) { c.noMapBobbing = v; } }, 0
        ));
        r.add(Row.floatSlider("ov_fo", "Fire Height (Overlay)", 0.0f, 1.0f, 0.50f,
            new FloatGet() { public float get() { return c.fireOverlayHeight; } },
            new FloatSet() { public void set(float v) { c.fireOverlayHeight = v; } }, 0));
        r.add(Row.floatSlider("ov_fb", "Fire Height (Block)", 0.0f, 1.5f, 1.00f,
            new FloatGet() { public float get() { return c.fireBlockHeight; } },
            new FloatSet() { public void set(float v) { c.fireBlockHeight = v; } }, 0));
        r.add(Row.floatSlider("ov_pmk", "Pumpkin Overlay", 0.0f, 1.0f, 0.05f,
            new FloatGet() { public float get() { return c.pumpkinOverlay; } },
            new FloatSet() { public void set(float v) { c.pumpkinOverlay = v; } }, 0));

        r.add(Row.section("WORLD OPTIONS", 0));
        r.add(Row.togglePair(
            "Hide Foliage", false, new BoolGet() { public boolean get() { return c.hideFoliage; } }, new BoolSet() { public void set(boolean v) { c.hideFoliage = v; } },
            "Entity Shadows", false, new BoolGet() { public boolean get() { return c.entityShadows; } }, new BoolSet() { public void set(boolean v) { c.entityShadows = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Show Ground Arrows", false, new BoolGet() { public boolean get() { return c.showGroundArrows; } }, new BoolSet() { public void set(boolean v) { c.showGroundArrows = v; } },
            "Show Stuck Arrows", false, new BoolGet() { public boolean get() { return c.showStuckArrows; } }, new BoolSet() { public void set(boolean v) { c.showStuckArrows = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Hide Placed Skulls", false, new BoolGet() { public boolean get() { return c.hidePlacedSkulls; } }, new BoolSet() { public void set(boolean v) { c.hidePlacedSkulls = v; } },
            "Hide Spawner Mobs", false, new BoolGet() { public boolean get() { return c.hideSpawnerMobs; } }, new BoolSet() { public void set(boolean v) { c.hideSpawnerMobs = v; } }, 0
        ));
        r.add(Row.selector("ov_ep", "Hide Endportals", new String[]{"Never", "Always"}, "Never",
            new StrGet() { public String get() { return c.hideEndportals; } },
            new StrSet() { public void set(String v) { c.hideEndportals = v; } }, 0));

        r.add(Row.section("TEXTURE OPTIONS", 0));
        r.add(Row.togglePairExp(
            "Clear Glass", false, new BoolGet() { public boolean get() { return c.clearGlass; } }, new BoolSet() { public void set(boolean v) { c.clearGlass = v; } },
            false, new BoolGet() { public boolean get() { return c.clearGlassExpanded; } }, new BoolSet() { public void set(boolean v) { c.clearGlassExpanded = v; } },
            "Ore Outlines", false, new BoolGet() { public boolean get() { return c.oreOutlines; } }, new BoolSet() { public void set(boolean v) { c.oreOutlines = v; } },
            false, new BoolGet() { public boolean get() { return false; } }, new BoolSet() { public void set(boolean v) {} }, 0
        ));
        if (c.clearGlassExpanded) {
            r.add(Row.floatSlider("ov_cgt", "Glass Visibility", 0.0f, 1.0f, 0.0f,
                new FloatGet() { public float get() { return c.clearGlassTransparency; } },
                new FloatSet() { public void set(float v) { c.clearGlassTransparency = v; } }, 1));
            r.add(Row.togglePair(
                "Clear Colored Glass", false, new BoolGet() { public boolean get() { return c.clearColoredGlass; } }, new BoolSet() { public void set(boolean v) { c.clearColoredGlass = v; } },
                "Hide Glass Outlines", false, new BoolGet() { public boolean get() { return c.clearGlassOutlines; } }, new BoolSet() { public void set(boolean v) { c.clearGlassOutlines = v; } }, 1
            ));
        }
        r.add(Row.togglePairExp(
            "Water Source Outline", false, new BoolGet() { public boolean get() { return c.waterSourceOutline; } }, new BoolSet() { public void set(boolean v) { c.waterSourceOutline = v; } },
            false, new BoolGet() { public boolean get() { return c.waterOutlineExpanded; } }, new BoolSet() { public void set(boolean v) { c.waterOutlineExpanded = v; } },
            "Lava Source Outline", false, new BoolGet() { public boolean get() { return c.lavaSourceOutline; } }, new BoolSet() { public void set(boolean v) { c.lavaSourceOutline = v; } },
            false, new BoolGet() { public boolean get() { return c.lavaOutlineExpanded; } }, new BoolSet() { public void set(boolean v) { c.lavaOutlineExpanded = v; } }, 0
        ));
        if (c.waterOutlineExpanded) {
            r.add(Row.intSlider("ov_wt", "Outline Thickness", 1, 5, 1,
                new IntGet() { public int get() { return c.waterOutlineThickness; } },
                new IntSet() { public void set(int v) { c.waterOutlineThickness = v; } }, 1));
            r.add(Row.color("ov_wc", "Color", "#ff0000ff",
                new StrGet() { public String get() { return c.waterOutlineColor; } },
                new StrSet() { public void set(String v) { c.waterOutlineColor = v; } }, 1));
        }
        if (c.lavaOutlineExpanded) {
            r.add(Row.intSlider("ov_lt", "Outline Thickness", 1, 5, 1,
                new IntGet() { public int get() { return c.lavaOutlineThickness; } },
                new IntSet() { public void set(int v) { c.lavaOutlineThickness = v; } }, 1));
            r.add(Row.color("ov_lc", "Color", "#ffff5500",
                new StrGet() { public String get() { return c.lavaOutlineColor; } },
                new StrSet() { public void set(String v) { c.lavaOutlineColor = v; } }, 1));
        }
        if (dev.elistrr.com.module.runtime.Mc.V18) {
            r.add(Row.togglePair(
                "Cobweb Outline", false, new BoolGet() { public boolean get() { return c.cobwebOutline; } }, new BoolSet() { public void set(boolean v) { c.cobwebOutline = v; } },
                "Barrier Outlines", false, new BoolGet() { public boolean get() { return c.barrierOutlines; } }, new BoolSet() { public void set(boolean v) { c.barrierOutlines = v; } }, 0
            ));
        } else {
            r.add(Row.toggleSingle("Cobweb Outline", false,
                new BoolGet() { public boolean get() { return c.cobwebOutline; } },
                new BoolSet() { public void set(boolean v) { c.cobwebOutline = v; } }, 0));
        }
        r.add(Row.togglePairExp(
            "Colored String", false, new BoolGet() { public boolean get() { return c.coloredString; } }, new BoolSet() { public void set(boolean v) { c.coloredString = v; } },
            false, new BoolGet() { public boolean get() { return c.coloredStringExpanded; } }, new BoolSet() { public void set(boolean v) { c.coloredStringExpanded = v; } },
            "Custom XP Color", false, new BoolGet() { public boolean get() { return c.customXpColor; } }, new BoolSet() { public void set(boolean v) { c.customXpColor = v; } },
            false, new BoolGet() { public boolean get() { return c.customXpExpanded; } }, new BoolSet() { public void set(boolean v) { c.customXpExpanded = v; } }, 0
        ));
        if (c.coloredStringExpanded) {
            r.add(Row.toggleSingle("Bold String", false,
                new BoolGet() { public boolean get() { return c.boldString; } },
                new BoolSet() { public void set(boolean v) { c.boldString = v; } }, 1));
            r.add(Row.color("ov_sc", "Color", "#ffff0000",
                new StrGet() { public String get() { return c.stringColor; } },
                new StrSet() { public void set(String v) { c.stringColor = v; } }, 1));
        }
        if (c.customXpExpanded) {
            r.add(Row.color("ov_xo", "Orb Color", "#8080ff20",
                new StrGet() { public String get() { return c.xpOrbColor; } },
                new StrSet() { public void set(String v) { c.xpOrbColor = v; } }, 1));
            r.add(Row.color("ov_xt", "Hotbar Text Color", "#ff80ff20",
                new StrGet() { public String get() { return c.xpTextColor; } },
                new StrSet() { public void set(String v) { c.xpTextColor = v; } }, 1));
        }
        r.add(Row.togglePairExp(
            "Custom Fishing Line", false, new BoolGet() { public boolean get() { return c.customFishingLine; } }, new BoolSet() { public void set(boolean v) { c.customFishingLine = v; } },
            false, new BoolGet() { public boolean get() { return c.customFishingLineExpanded; } }, new BoolSet() { public void set(boolean v) { c.customFishingLineExpanded = v; } },
            "Custom GUI Colors", false, new BoolGet() { public boolean get() { return c.customGuiColors; } }, new BoolSet() { public void set(boolean v) { c.customGuiColors = v; } },
            false, new BoolGet() { public boolean get() { return c.customGuiColorsExpanded; } }, new BoolSet() { public void set(boolean v) { c.customGuiColorsExpanded = v; } }, 0
        ));
        if (c.customFishingLineExpanded) {
            r.add(Row.color("ov_fl", "Fishing Line Color", "#ff000000",
                new StrGet() { public String get() { return c.fishingLineColor; } },
                new StrSet() { public void set(String v) { c.fishingLineColor = v; } }, 1));
        }
        if (c.customGuiColorsExpanded) {
            r.add(Row.color("ov_gc", "GUI Color", "#ff9bb4e8",
                new StrGet() { public String get() { return c.guiColor; } },
                new StrSet() { public void set(String v) { c.guiColor = v; } }, 1));
        }
        r.add(Row.togglePairExp(
            "Custom Health Color", false, new BoolGet() { public boolean get() { return c.customHealthColor; } }, new BoolSet() { public void set(boolean v) { c.customHealthColor = v; } },
            false, new BoolGet() { public boolean get() { return c.customHealthExpanded; } }, new BoolSet() { public void set(boolean v) { c.customHealthExpanded = v; } },
            "Custom Hunger Color", false, new BoolGet() { public boolean get() { return c.customHungerColor; } }, new BoolSet() { public void set(boolean v) { c.customHungerColor = v; } },
            false, new BoolGet() { public boolean get() { return c.customHungerExpanded; } }, new BoolSet() { public void set(boolean v) { c.customHungerExpanded = v; } }, 0
        ));
        if (c.customHealthExpanded) {
            r.add(Row.color("ov_hc", "Health Color", "#ff3e3e3e",
                new StrGet() { public String get() { return c.healthColor; } },
                new StrSet() { public void set(String v) { c.healthColor = v; } }, 1));
            r.add(Row.selector("ov_hm", "Color Mode", new String[]{"Recolor", "Replace"}, "Recolor",
                new StrGet() { public String get() { return c.healthColorMode; } },
                new StrSet() { public void set(String v) { c.healthColorMode = v; } }, 1));
        }
        if (c.customHungerExpanded) {
            r.add(Row.color("ov_hu", "Hunger Color", "#ffb88458",
                new StrGet() { public String get() { return c.hungerColor; } },
                new StrSet() { public void set(String v) { c.hungerColor = v; } }, 1));
        }

        r.add(Row.section("ENTITY RENDER OPTIONS", 0));
        r.add(Row.togglePair(
            "Headless Horse", false, new BoolGet() { public boolean get() { return c.headlessHorse; } }, new BoolSet() { public void set(boolean v) { c.headlessHorse = v; } },
            "Disable Death Animation", false, new BoolGet() { public boolean get() { return c.disableDeathAnimation; } }, new BoolSet() { public void set(boolean v) { c.disableDeathAnimation = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Disable Damage Overlay", false, new BoolGet() { public boolean get() { return c.disableDamageOverlay; } }, new BoolSet() { public void set(boolean v) { c.disableDamageOverlay = v; } },
            "Disable Fire Overlay", false, new BoolGet() { public boolean get() { return c.disableFireOverlay; } }, new BoolSet() { public void set(boolean v) { c.disableFireOverlay = v; } }, 0
        ));

        r.add(Row.section("ARMOR OPTIONS", 0));
        r.add(Row.togglePair(
            "Hide Helmet", false, new BoolGet() { public boolean get() { return c.hideHelmet; } }, new BoolSet() { public void set(boolean v) { c.hideHelmet = v; } },
            "Hide Chestplate", false, new BoolGet() { public boolean get() { return c.hideChestplate; } }, new BoolSet() { public void set(boolean v) { c.hideChestplate = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Hide Leggings", false, new BoolGet() { public boolean get() { return c.hideLeggings; } }, new BoolSet() { public void set(boolean v) { c.hideLeggings = v; } },
            "Hide Boots", false, new BoolGet() { public boolean get() { return c.hideBoots; } }, new BoolSet() { public void set(boolean v) { c.hideBoots = v; } }, 0
        ));
        r.add(Row.toggleSingle("Only Hide for Self", false,
            new BoolGet() { public boolean get() { return c.onlyHideForSelf; } },
            new BoolSet() { public void set(boolean v) { c.onlyHideForSelf = v; } }, 0));
    }

    private static void buildActionBarRows(List<Row> r, final ModuleConfigs.ActionBarConfig c) {
        r.add(Row.floatSlider("ab_scale", "Scale", 0.50f, 3.00f, 1.00f,
            new FloatGet() { public float get() { return c.scale; } },
            new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("action_bar", v); } }, 0));
        r.add(Row.togglePair(
            "Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } },
            "Lock to Vanilla Position", false, new BoolGet() { public boolean get() { return c.lockToVanillaPosition; } }, new BoolSet() { public void set(boolean v) { c.lockToVanillaPosition = v; } }, 0
        ));
        if (!c.lockToVanillaPosition) {
            r.add(Row.toggleSingle("Use Minecraft GUI Scale", false,
                new BoolGet() { public boolean get() { return c.useMinecraftGuiScale; } },
                new BoolSet() { public void set(boolean v) { c.useMinecraftGuiScale = v; } }, 0));
        }
    }

    private static void buildF3DisplayRows(List<Row> r, final ModuleConfigs.F3DisplayConfig c) {
        r.add(Row.floatSlider("f3_in", "Enter Animation", 0.0f, 1.0f, 0.25f,
            new FloatGet() { public float get() { return c.enterAnimation; } },
            new FloatSet() { public void set(float v) { c.enterAnimation = v; } }, 0));
        r.add(Row.floatSlider("f3_out", "Exit Animation", 0.0f, 1.0f, 0.05f,
            new FloatGet() { public float get() { return c.exitAnimation; } },
            new FloatSet() { public void set(float v) { c.exitAnimation = v; } }, 0));
        r.add(Row.toggleSingle("Only Show in HUD Editor While F3 Is Open", false,
            new BoolGet() { public boolean get() { return c.f3OnlyHudConfig; } },
            new BoolSet() { public void set(boolean v) { c.f3OnlyHudConfig = v; } }, 0));
        r.add(Row.section("GLOBAL DISPLAY OPTIONS", 0));
        r.add(Row.floatSlider("f3_scale", "Scale", 0.50f, 2.00f, 1.00f,
            new FloatGet() { public float get() { return c.scale; } },
            new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("f3_display", v); } }, 0));
        r.add(Row.togglePair(
            "Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } },
            "Show Background", false, new BoolGet() { public boolean get() { return c.showBackground; } }, new BoolSet() { public void set(boolean v) { c.showBackground = v; } }, 0
        ));
        r.add(Row.color("f3_lc", "Label Color", "#ffffffff",
            new StrGet() { public String get() { return c.labelColor; } },
            new StrSet() { public void set(String v) { c.labelColor = v; } }, 0));
        r.add(Row.color("f3_vc", "Value Color", "#ffffffff",
            new StrGet() { public String get() { return c.valueColor; } },
            new StrSet() { public void set(String v) { c.valueColor = v; } }, 0));
        r.add(Row.section("MODULES", 0));
        r.add(Row.togglePairExp(
            "Game Info", false, new BoolGet() { public boolean get() { return c.gameInfo; } }, new BoolSet() { public void set(boolean v) { c.gameInfo = v; } },
            false, new BoolGet() { public boolean get() { return c.gameInfoExpanded; } }, new BoolSet() { public void set(boolean v) { c.gameInfoExpanded = v; } },
            "Player Info", false, new BoolGet() { public boolean get() { return c.playerInfo; } }, new BoolSet() { public void set(boolean v) { c.playerInfo = v; } },
            false, new BoolGet() { public boolean get() { return c.playerInfoExpanded; } }, new BoolSet() { public void set(boolean v) { c.playerInfoExpanded = v; } }, 0
        ));
        if (c.gameInfoExpanded) {
            r.add(Row.togglePair(
                "FPS", false, new BoolGet() { public boolean get() { return c.showFps; } }, new BoolSet() { public void set(boolean v) { c.showFps = v; } },
                "Minecraft Version", false, new BoolGet() { public boolean get() { return c.showMcVersion; } }, new BoolSet() { public void set(boolean v) { c.showMcVersion = v; } }, 1
            ));
            r.add(Row.togglePair(
                "Show Client Brand", false, new BoolGet() { public boolean get() { return c.showClientBrand; } }, new BoolSet() { public void set(boolean v) { c.showClientBrand = v; } },
                "Server Info", false, new BoolGet() { public boolean get() { return c.showServerInfo; } }, new BoolSet() { public void set(boolean v) { c.showServerInfo = v; } }, 1
            ));
        }
        if (c.playerInfoExpanded) {
            r.add(Row.togglePair(
                "Coordinates", false, new BoolGet() { public boolean get() { return c.showCoords; } }, new BoolSet() { public void set(boolean v) { c.showCoords = v; } },
                "Facing", false, new BoolGet() { public boolean get() { return c.showFacing; } }, new BoolSet() { public void set(boolean v) { c.showFacing = v; } }, 1
            ));
            r.add(Row.toggleSingle("Light Level", false,
                new BoolGet() { public boolean get() { return c.showLight; } },
                new BoolSet() { public void set(boolean v) { c.showLight = v; } }, 1));
        }
        r.add(Row.togglePairExp(
            "World Info", false, new BoolGet() { public boolean get() { return c.worldInfo; } }, new BoolSet() { public void set(boolean v) { c.worldInfo = v; } },
            false, new BoolGet() { public boolean get() { return c.worldInfoExpanded; } }, new BoolSet() { public void set(boolean v) { c.worldInfoExpanded = v; } },
            "System Specs", false, new BoolGet() { public boolean get() { return c.systemSpecs; } }, new BoolSet() { public void set(boolean v) { c.systemSpecs = v; } },
            false, new BoolGet() { public boolean get() { return c.systemSpecsExpanded; } }, new BoolSet() { public void set(boolean v) { c.systemSpecsExpanded = v; } }, 0
        ));
        if (c.worldInfoExpanded) {
            r.add(Row.togglePair(
                "Chunk", false, new BoolGet() { public boolean get() { return c.showChunk; } }, new BoolSet() { public void set(boolean v) { c.showChunk = v; } },
                "Biome", false, new BoolGet() { public boolean get() { return c.showBiome; } }, new BoolSet() { public void set(boolean v) { c.showBiome = v; } }, 1
            ));
            r.add(Row.togglePair(
                "Day", false, new BoolGet() { public boolean get() { return c.showDay; } }, new BoolSet() { public void set(boolean v) { c.showDay = v; } },
                "Entities", false, new BoolGet() { public boolean get() { return c.showEntities; } }, new BoolSet() { public void set(boolean v) { c.showEntities = v; } }, 1
            ));
        }
        if (c.systemSpecsExpanded) {
            r.add(Row.togglePair(
                "Java", false, new BoolGet() { public boolean get() { return c.showJava; } }, new BoolSet() { public void set(boolean v) { c.showJava = v; } },
                "Memory", false, new BoolGet() { public boolean get() { return c.showMemory; } }, new BoolSet() { public void set(boolean v) { c.showMemory = v; } }, 1
            ));
            r.add(Row.toggleSingle("Display", false,
                new BoolGet() { public boolean get() { return c.showDisplay; } },
                new BoolSet() { public void set(boolean v) { c.showDisplay = v; } }, 1));
        }
        r.add(Row.togglePairExp(
            "Target Info", false, new BoolGet() { public boolean get() { return c.targetInfo; } }, new BoolSet() { public void set(boolean v) { c.targetInfo = v; } },
            false, new BoolGet() { public boolean get() { return c.targetInfoExpanded; } }, new BoolSet() { public void set(boolean v) { c.targetInfoExpanded = v; } },
            "Pie Chart", false, new BoolGet() { public boolean get() { return c.pieChart; } }, new BoolSet() { public void set(boolean v) { c.pieChart = v; } },
            false, new BoolGet() { public boolean get() { return c.pieChartExpanded; } }, new BoolSet() { public void set(boolean v) { c.pieChartExpanded = v; } }, 0
        ));
        if (c.pieChartExpanded) {
            r.add(Row.floatSlider("f3_ps", "Scale", 0.25f, 1.50f, 0.50f,
                new FloatGet() { public float get() { return c.pieChartScale; } },
                new FloatSet() { public void set(float v) { c.pieChartScale = v; } }, 1));
            r.add(Row.togglePair(
                "Show Global %", false, new BoolGet() { public boolean get() { return c.showGlobalPct; } }, new BoolSet() { public void set(boolean v) { c.showGlobalPct = v; } },
                "Use Label Color", false, new BoolGet() { public boolean get() { return c.pieUseLabelColor; } }, new BoolSet() { public void set(boolean v) { c.pieUseLabelColor = v; } }, 1
            ));
        }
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
        return ComCursor.hover(mx >= x && mx <= x + w && my >= y && my <= y + h);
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