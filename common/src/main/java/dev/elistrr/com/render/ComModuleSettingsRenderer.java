package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.hud.HudElement;
import dev.elistrr.com.module.ModuleMeta;
import dev.elistrr.com.module.ModuleRegistry;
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
    }

    public static boolean isCapturingInput() {
        return searchFocused || capturingKeyId != null || editingColorId != null || editingTextId != null;
    }

    public static boolean isSupported(String id) {
        return "1_7_visuals".equals(id)
            || "fps".equals(id)
            || "cps".equals(id)
            || "toggle_sneak_sprint".equals(id)
            || "zoom".equals(id);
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
        boolean hasHud = "fps".equals(moduleId) || "cps".equals(moduleId) || "toggle_sneak_sprint".equals(moduleId);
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

    public static boolean mouseClicked(String moduleId, float px, float py, float pw, float ph, int mx, int my) {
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
        boolean hasHud = "fps".equals(moduleId) || "cps".equals(moduleId) || "toggle_sneak_sprint".equals(moduleId);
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
        activeSliderId = null;
        draggingScrollbar = false;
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
    }

    private static void drawRow(Row row, float x, float y, float w, float h, int mx, int my, boolean inClip) {
        if (row.indent > 0) {
            float ix = x + (row.indent - 1) * 8.0f;
            float iw = w - (row.indent - 1) * 8.0f;
            ComGL.drawRect(ix, y - ROW_GAP, iw, h + ROW_GAP, 0x3A101317);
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
                    return true;
                }
            }
            float resetReserve = modified ? 14.0f : 0.0f;
            float hexW = 58.0f;
            float hexX = x + w - resetReserve - hexW;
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

    private static float rowHeight(RowType t) {
        if (t == RowType.SECTION) {
            return ROW_SECTION_H;
        }
        if (t == RowType.NOTE) {
            return ROW_NOTE_H;
        }
        return ROW_ITEM_H;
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
    }
}