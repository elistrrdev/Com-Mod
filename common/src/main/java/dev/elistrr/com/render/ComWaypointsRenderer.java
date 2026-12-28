package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.module.runtime.HudRenderer;
import dev.elistrr.com.module.runtime.ModuleSnapshots;
import dev.elistrr.com.module.runtime.WaypointManager;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

public final class ComWaypointsRenderer {
    private static String searchText = "";
    private static boolean searchFocused = false;
    private static boolean selectedAll = false;
    private static int dimFilter = 99;
    private static float scrollY = 0.0f;
    private static float maxScrollY = 0.0f;
    private static final SmoothScroll SCROLL = new SmoothScroll();
    private static String pendingDeleteId = null;

    private static boolean modalOpen = false;
    private static String editingId = null;
    private static String formName = "";
    private static String formX = "0";
    private static String formY = "64";
    private static String formZ = "0";
    private static int formDim = 0;
    private static String formColor = "#ff55aaff";
    private static boolean formBeam = true;
    private static boolean formBlock = true;
    private static boolean formText = true;
    private static boolean formDist = true;
    private static int focusedField = -1;

    private ComWaypointsRenderer() {
    }

    public static void resetFocus() {
        SCROLL.stop();
        searchFocused = false;
        focusedField = -1;
        selectedAll = false;
        pendingDeleteId = null;
    }

    public static boolean isCapturingInput() {
        return searchFocused || (modalOpen && focusedField >= 0);
    }

    public static void openCreateModal() {
        modalOpen = true;
        editingId = null;
        formName = "";
        formX = String.valueOf((int) Math.floor(ModuleSnapshots.posX));
        formY = String.valueOf((int) Math.floor(ModuleSnapshots.posY));
        formZ = String.valueOf((int) Math.floor(ModuleSnapshots.posZ));
        formDim = WaypointManager.currentDimension;
        formColor = "#ff55aaff";
        formBeam = true;
        formBlock = true;
        formText = true;
        formDist = true;
        focusedField = 0;
        searchFocused = false;
    }

    private static void openEditModal(WaypointManager.Waypoint wp) {
        modalOpen = true;
        editingId = wp.id;
        formName = wp.name;
        formX = String.valueOf(wp.x);
        formY = String.valueOf(wp.y);
        formZ = String.valueOf(wp.z);
        formDim = wp.dimension;
        formColor = wp.color;
        formBeam = wp.showBeam;
        formBlock = wp.highlightBlock;
        formText = wp.showText;
        formDist = wp.showDistance;
        focusedField = 0;
        searchFocused = false;
        pendingDeleteId = null;
    }

    public static void handleWheel(int wheel) {
        if (modalOpen) return;
        scrollY = SCROLL.wheel(scrollY, wheel, 20.0f, maxScrollY);
    }

    public static void render(float px, float py, float pw, float ph, float vw, float vh, int displayW, int displayH, int mx, int my) {
        if (WaypointManager.requestOpenCreateModal) {
            WaypointManager.requestOpenCreateModal = false;
            openCreateModal();
        }
        if (modalOpen) {
            renderModal(px, py, pw, ph, mx, my);
            return;
        }

        scrollY = SCROLL.update(scrollY, maxScrollY);
        boolean modOn = ComRuntime.isModuleEnabled("waypoints");
        float topY = py;
        float addW = 58.0f;
        float addX = px + pw - addW;
        boolean hovAdd = hit(mx, my, addX, topY, addW, 14.0f);
        ComGL.drawRoundedRect(addX, topY, addW, 14.0f, 2.5f, hovAdd ? 0xFF3DA662 : 0xFF2D8A4E);
        ComFont.semibold().drawCenteredString("+ ADD", addX + addW * 0.5f, topY + 3.4f, 6.8f, 0xFFFFFFFF);

        float eyeW = 52.0f;
        float eyeX = addX - eyeW - 4.0f;
        boolean disp = WaypointManager.isDisplayVisible();
        boolean hovEye = hit(mx, my, eyeX, topY, eyeW, 14.0f);
        ComGL.drawRoundedRect(eyeX, topY, eyeW, 14.0f, 2.5f, disp ? (hovEye ? 0xFF4C5B75 : 0xFF3B475C) : (hovEye ? 0xFF6B323D : 0xFF52252E));
        ComFont.semibold().drawCenteredString(disp ? "VISIBLE" : "HIDDEN", eyeX + eyeW * 0.5f, topY + 3.4f, 6.3f, 0xFFFFFFFF);

        float searchW = Math.max(70.0f, eyeX - px - 4.0f);
        ComCursor.text(mx, my, px, topY, searchW, 14.0f);
        ComGL.drawRoundedRect(px, topY, searchW, 14.0f, 3.0f, searchFocused ? 0xFF2B3038 : 0xB820242B);
        ComGL.drawRoundedOutline(px, topY, searchW, 14.0f, 3.0f, 0.7f, searchFocused ? ComConstants.COLOR_ACCENT : 0x2AFFFFFF);
        ComGL.drawSearchIcon(px + 7.0f, topY + 6.5f, 2.6f, 0xFFB0B8C5);
        if (selectedAll && searchFocused) {
            ComGL.drawRoundedRect(px + 13.0f, topY + 2.2f, Math.min(searchW - 16.0f, ComFont.medium().getWidth(searchText, 7.0f) + 2.0f), 9.6f, 1.5f, 0x70759EE5);
        }
        String shown = searchText.isEmpty() ? (searchFocused ? "_" : "search waypoints...") : (searchText + (searchFocused && !selectedAll ? "_" : ""));
        ComFont.medium().drawString(shown, px + 14.0f, topY + 3.2f, 7.0f, searchText.isEmpty() ? 0xFF8C95A5 : 0xFFFFFFFF);

        float filterY = topY + 18.0f;
        int[] dims = {99, 0, -1, 1};
        String[] labels = {"ALL", "OVERWORLD", "NETHER", "END"};
        float fx = px;
        for (int i = 0; i < dims.length; i++) {
            float fw = Math.max(30.0f, ComFont.semibold().getWidth(labels[i], 6.4f) + 12.0f);
            boolean active = dimFilter == dims[i];
            boolean hov = hit(mx, my, fx, filterY, fw, 12.5f);
            ComGL.drawRoundedRect(fx, filterY, fw, 12.5f, 2.5f, active ? ComConstants.COLOR_ACCENT : (hov ? 0xFF47505E : 0xFF2C313A));
            ComFont.semibold().drawCenteredString(labels[i], fx + fw * 0.5f, filterY + 3.0f, 6.4f, 0xFFFFFFFF);
            fx += fw + 3.5f;
        }
        String worldTag = modOn ? WaypointManager.currentWorldKey : "Module Disabled";
        ComFont.regular().drawString(truncate(worldTag, 22), px + pw - ComFont.regular().getWidth(truncate(worldTag, 22), 6.2f), filterY + 3.0f, 6.2f, modOn ? 0xFF9EA6B5 : 0xFFFF8888);

        float listY = filterY + 17.0f;
        float listH = Math.max(20.0f, py + ph - listY);
        List<WaypointManager.Waypoint> list = getFilteredWaypoints();

        ComGL.enableScissorF(px, listY, pw, listH, vw, vh, displayW, displayH);
        float rowH = 26.0f;
        float gap = 3.5f;
        float totalH = list.size() * (rowH + gap);
        maxScrollY = Math.max(0.0f, totalH - listH + 4.0f);
        scrollY = clamp(scrollY, 0.0f, maxScrollY);

        if (list.isEmpty()) {
            ComFont.regular().drawCenteredString("No waypoints in this world yet.", px + pw * 0.5f, listY + listH * 0.4f, 7.2f, 0xFF9CA6B8);
            ComFont.regular().drawCenteredString("Click + ADD to create one.", px + pw * 0.5f, listY + listH * 0.4f + 12.0f, 6.5f, 0xFF7D8799);
        }

        for (int i = 0; i < list.size(); i++) {
            WaypointManager.Waypoint wp = list.get(i);
            float ry = listY + i * (rowH + gap) - scrollY;
            if (ry + rowH < listY || ry > listY + listH) continue;
            ComGL.drawRoundedRect(px, ry, pw - 2.0f, rowH, 3.0f, 0xB8252A32);
            ComGL.drawRoundedOutline(px, ry, pw - 2.0f, rowH, 3.0f, 0.6f, 0x22FFFFFF);

            int col = HudRenderer.parseArgb(wp.color, 0xFF55AAFF);
            ComGL.drawRoundedRect(px + 6.0f, ry + 8.0f, 10.0f, 10.0f, 5.0f, wp.visible ? col : (0x55000000 | (col & 0x00FFFFFF)));

            ComFont.semibold().drawString(truncate(wp.name, 26), px + 21.0f, ry + 4.0f, 7.4f, wp.visible ? 0xFFFFFFFF : 0xFF8C95A5);
            double dist = Math.sqrt(Math.pow(wp.x + 0.5 - ModuleSnapshots.posX, 2) + Math.pow(wp.y - ModuleSnapshots.posY, 2) + Math.pow(wp.z + 0.5 - ModuleSnapshots.posZ, 2));
            String meta = wp.x + ", " + wp.y + ", " + wp.z + "  |  " + WaypointManager.dimensionLabel(wp.dimension) + "  |  " + Math.round(dist) + "m";
            ComFont.regular().drawString(meta, px + 21.0f, ry + 14.5f, 6.0f, 0xFF9EA6B5);

            float right = px + pw - 6.0f;
            boolean confirming = wp.id.equals(pendingDeleteId);
            float delW = confirming ? 38.0f : 14.0f;
            float delX = right - delW;
            boolean hovDel = hit(mx, my, delX, ry + 6.0f, delW, 14.0f);
            ComGL.drawRoundedRect(delX, ry + 6.0f, delW, 14.0f, 2.5f, confirming ? 0xFFD93B4B : (hovDel ? 0x998C2B36 : 0x6020242B));
            ComFont.semibold().drawCenteredString(confirming ? "DELETE?" : "X", delX + delW * 0.5f, ry + 9.6f, 6.0f, 0xFFFFFFFF);

            float editX = delX - 28.0f;
            boolean hovEdit = hit(mx, my, editX, ry + 6.0f, 25.0f, 14.0f);
            ComGL.drawRoundedRect(editX, ry + 6.0f, 25.0f, 14.0f, 2.5f, hovEdit ? 0xCC4A5260 : 0x702C313A);
            ComFont.semibold().drawCenteredString("EDIT", editX + 12.5f, ry + 9.6f, 5.8f, 0xFFFFFFFF);

            float togX = editX - 26.0f;
            boolean hovTog = hit(mx, my, togX, ry + 6.0f, 23.0f, 14.0f);
            ComGL.drawRoundedRect(togX, ry + 6.0f, 23.0f, 14.0f, 2.5f, wp.visible ? (hovTog ? 0xFF3CB371 : 0xFF2E8B57) : (hovTog ? 0xFF555E6B : 0xFF3A414B));
            ComFont.semibold().drawCenteredString(wp.visible ? "ON" : "OFF", togX + 11.5f, ry + 9.6f, 5.8f, 0xFFFFFFFF);
        }
        ComGL.disableScissor();
    }

    private static void renderModal(float px, float py, float pw, float ph, int mx, int my) {
        ComGL.drawRoundedRect(px, py, pw, ph, 4.0f, 0xCC1E2228);
        ComGL.drawRoundedOutline(px, py, pw, ph, 4.0f, 0.7f, 0x33FFFFFF);
        ComFont.bold().drawString(editingId == null ? "CREATE WAYPOINT" : "EDIT WAYPOINT", px + 10.0f, py + 8.0f, 8.2f, 0xFFFFFFFF);

        float fx = px + 10.0f;
        float fw = pw - 20.0f;
        float y = py + 24.0f;

        ComFont.semibold().drawString("NAME", fx, y, 6.2f, 0xFF9EA6B5);
        drawInputBox(mx, my, fx, y + 9.0f, fw, 14.0f, formName, focusedField == 0, "Enter waypoint name...");
        y += 29.0f;

        ComFont.semibold().drawString("COORDINATES", fx, y, 6.2f, 0xFF9EA6B5);
        boolean hovCur = hit(mx, my, fx + fw - 66.0f, y - 1.5f, 66.0f, 10.0f);
        ComFont.semibold().drawCenteredString("SET CURRENT", fx + fw - 33.0f, y, 5.9f, hovCur ? ComConstants.COLOR_ACCENT_LIGHT : ComConstants.COLOR_ACCENT);
        float coordW = (fw - 8.0f) / 3.0f;
        drawInputBox(mx, my, fx, y + 9.0f, coordW, 14.0f, "X: " + formX, focusedField == 1, "");
        drawInputBox(mx, my, fx + coordW + 4.0f, y + 9.0f, coordW, 14.0f, "Y: " + formY, focusedField == 2, "");
        drawInputBox(mx, my, fx + (coordW + 4.0f) * 2.0f, y + 9.0f, coordW, 14.0f, "Z: " + formZ, focusedField == 3, "");
        y += 29.0f;

        ComFont.semibold().drawString("DIMENSION", fx, y, 6.2f, 0xFF9EA6B5);
        int[] dims = {0, -1, 1};
        String[] dLabels = {"OVERWORLD", "NETHER", "END"};
        float dx = fx;
        for (int i = 0; i < 3; i++) {
            float dw = (fw - 8.0f) / 3.0f;
            boolean active = formDim == dims[i];
            ComGL.drawRoundedRect(dx, y + 9.0f, dw, 14.0f, 2.5f, active ? ComConstants.COLOR_ACCENT : 0xFF2B3038);
            ComFont.semibold().drawCenteredString(dLabels[i], dx + dw * 0.5f, y + 12.6f, 6.3f, 0xFFFFFFFF);
            dx += dw + 4.0f;
        }
        y += 29.0f;

        ComFont.semibold().drawString("COLOR & DISPLAY", fx, y, 6.2f, 0xFF9EA6B5);
        int col = HudRenderer.parseArgb(formColor, 0xFF55AAFF);
        ComGL.drawRoundedRect(fx, y + 9.0f, 18.0f, 14.0f, 2.5f, col);
        ComGL.drawRoundedOutline(fx, y + 9.0f, 18.0f, 14.0f, 2.5f, 0.7f, 0x66FFFFFF);
        ComGL.drawRoundedRect(fx + 22.0f, y + 9.0f, 44.0f, 14.0f, 2.5f, hit(mx, my, fx + 22.0f, y + 9.0f, 44.0f, 14.0f) ? 0xFF424A56 : 0xFF2D333C);
        ComFont.semibold().drawCenteredString("PICK COLOR", fx + 44.0f, y + 12.6f, 5.7f, 0xFFFFFFFF);

        float cx = fx + 78.0f;
        drawCheck(cx, y + 9.0f, "Beam", formBeam);
        drawCheck(cx + 52.0f, y + 9.0f, "Block", formBlock);
        drawCheck(cx + 104.0f, y + 9.0f, "Text", formText);
        drawCheck(cx + 150.0f, y + 9.0f, "Dist", formDist);

        if (WaypointManager.lastErrorUntilMs > System.currentTimeMillis() && !WaypointManager.lastError.isEmpty()) {
            ComFont.semibold().drawString(truncate(WaypointManager.lastError, 56), fx, py + ph - 34.0f, 6.2f, 0xFFFF6666);
        }

        float by = py + ph - 22.0f;
        boolean hovSave = hit(mx, my, fx + fw - 56.0f, by, 56.0f, 15.0f);
        ComGL.drawRoundedRect(fx + fw - 56.0f, by, 56.0f, 15.0f, 2.5f, hovSave ? 0xFF3DA662 : 0xFF2D8A4E);
        ComFont.semibold().drawCenteredString(editingId == null ? "CREATE" : "SAVE", fx + fw - 28.0f, by + 4.0f, 6.8f, 0xFFFFFFFF);

        boolean hovCan = hit(mx, my, fx + fw - 116.0f, by, 56.0f, 15.0f);
        ComGL.drawRoundedRect(fx + fw - 116.0f, by, 56.0f, 15.0f, 2.5f, hovCan ? 0xFF4A5260 : 0xFF323740);
        ComFont.semibold().drawCenteredString("CANCEL", fx + fw - 88.0f, by + 4.0f, 6.8f, 0xFFFFFFFF);
    }

    private static void drawInputBox(int mx, int my, float x, float y, float w, float h, String val, boolean focused, String placeholder) {
        ComCursor.text(mx, my, x, y, w, h);
        ComGL.drawRoundedRect(x, y, w, h, 2.5f, focused ? 0xFF2E343D : 0xFF1F2329);
        ComGL.drawRoundedOutline(x, y, w, h, 2.5f, 0.7f, focused ? ComConstants.COLOR_ACCENT : 0x2EFFFFFF);
        if (focused && selectedAll) {
            ComGL.drawRoundedRect(x + 4.0f, y + 2.6f, Math.min(w - 8.0f, ComFont.medium().getWidth(val, 6.6f) + 2.0f), 9.0f, 1.5f, 0x70759EE5);
        }
        String text = (val.isEmpty() && !focused) ? placeholder : (val + (focused && !selectedAll ? "_" : ""));
        ComFont.medium().drawString(truncate(text, 30), x + 5.0f, y + 3.5f, 6.6f, (val.isEmpty() && !focused) ? 0xFF7D8799 : 0xFFFFFFFF);
    }

    private static void drawCheck(float x, float y, String label, boolean on) {
        ComGL.drawRoundedRect(x, y + 2.0f, 10.0f, 10.0f, 2.0f, on ? ComConstants.COLOR_ACCENT : 0xFF2C313A);
        ComGL.drawRoundedOutline(x, y + 2.0f, 10.0f, 10.0f, 2.0f, 0.6f, 0x33FFFFFF);
        ComFont.medium().drawString(label, x + 13.0f, y + 3.8f, 6.2f, 0xFFD5DCE8);
    }

    public static boolean mouseClicked(float px, float py, float pw, float ph, float vw, float vh, int mx, int my) {
        selectedAll = false;
        if (modalOpen) {
            return clickModal(px, py, pw, ph, vw, vh, mx, my);
        }
        float topY = py;
        float addW = 58.0f;
        float addX = px + pw - addW;
        if (hit(mx, my, addX, topY, addW, 14.0f)) {
            openCreateModal();
            return true;
        }
        float eyeW = 52.0f;
        float eyeX = addX - eyeW - 4.0f;
        if (hit(mx, my, eyeX, topY, eyeW, 14.0f)) {
            WaypointManager.setDisplayVisible(!WaypointManager.isDisplayVisible());
            return true;
        }
        float searchW = Math.max(70.0f, eyeX - px - 4.0f);
        if (hit(mx, my, px, topY, searchW, 14.0f)) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        float filterY = topY + 18.0f;
        int[] dims = {99, 0, -1, 1};
        String[] labels = {"ALL", "OVERWORLD", "NETHER", "END"};
        float fx = px;
        for (int i = 0; i < dims.length; i++) {
            float fw = Math.max(30.0f, ComFont.semibold().getWidth(labels[i], 6.4f) + 12.0f);
            if (hit(mx, my, fx, filterY, fw, 12.5f)) {
                dimFilter = dims[i];
                scrollY = 0.0f;
                return true;
            }
            fx += fw + 3.5f;
        }

        float listY = filterY + 17.0f;
        float listH = Math.max(20.0f, py + ph - listY);
        if (!hit(mx, my, px, listY, pw, listH)) return true;

        List<WaypointManager.Waypoint> list = getFilteredWaypoints();
        float rowH = 26.0f;
        float gap = 3.5f;
        for (int i = 0; i < list.size(); i++) {
            WaypointManager.Waypoint wp = list.get(i);
            float ry = listY + i * (rowH + gap) - scrollY;
            if (!hit(mx, my, px, ry, pw, rowH)) continue;

            float right = px + pw - 6.0f;
            boolean confirming = wp.id.equals(pendingDeleteId);
            float delW = confirming ? 38.0f : 14.0f;
            float delX = right - delW;
            if (hit(mx, my, delX, ry + 6.0f, delW, 14.0f)) {
                if (confirming || !ComRuntime.getModuleConfigs().waypoints.confirmDeletion) {
                    WaypointManager.removeWaypoint(wp.id);
                    pendingDeleteId = null;
                } else {
                    pendingDeleteId = wp.id;
                }
                return true;
            }
            float editX = delX - 28.0f;
            if (hit(mx, my, editX, ry + 6.0f, 25.0f, 14.0f)) {
                openEditModal(wp);
                return true;
            }
            float togX = editX - 26.0f;
            if (hit(mx, my, togX, ry + 6.0f, 23.0f, 14.0f)) {
                wp.visible = !wp.visible;
                WaypointManager.save();
                return true;
            }
            pendingDeleteId = null;
            return true;
        }
        pendingDeleteId = null;
        return true;
    }

    private static boolean clickModal(float px, float py, float pw, float ph, float vw, float vh, int mx, int my) {
        float fx = px + 10.0f;
        float fw = pw - 20.0f;
        float y = py + 24.0f;

        if (hit(mx, my, fx, y + 9.0f, fw, 14.0f)) {
            focusedField = 0;
            return true;
        }
        y += 29.0f;
        if (hit(mx, my, fx + fw - 66.0f, y - 2.0f, 66.0f, 11.0f)) {
            formX = String.valueOf((int) Math.floor(ModuleSnapshots.posX));
            formY = String.valueOf((int) Math.floor(ModuleSnapshots.posY));
            formZ = String.valueOf((int) Math.floor(ModuleSnapshots.posZ));
            formDim = WaypointManager.currentDimension;
            return true;
        }
        float coordW = (fw - 8.0f) / 3.0f;
        if (hit(mx, my, fx, y + 9.0f, coordW, 14.0f)) { focusedField = 1; return true; }
        if (hit(mx, my, fx + coordW + 4.0f, y + 9.0f, coordW, 14.0f)) { focusedField = 2; return true; }
        if (hit(mx, my, fx + (coordW + 4.0f) * 2.0f, y + 9.0f, coordW, 14.0f)) { focusedField = 3; return true; }
        y += 29.0f;

        int[] dims = {0, -1, 1};
        float dx = fx;
        for (int i = 0; i < 3; i++) {
            float dw = (fw - 8.0f) / 3.0f;
            if (hit(mx, my, dx, y + 9.0f, dw, 14.0f)) {
                formDim = dims[i];
                return true;
            }
            dx += dw + 4.0f;
        }
        y += 29.0f;

        if (hit(mx, my, fx, y + 9.0f, 66.0f, 14.0f)) {
            ComColorPicker.open("wp_color", formColor, fx + 20.0f, y + 25.0f, new ComColorPicker.Callback() {
                @Override
                public void onColorChanged(String hex) {
                    formColor = hex;
                }
            });
            return true;
        }
        float cx = fx + 78.0f;
        if (hit(mx, my, cx, y + 9.0f, 48.0f, 14.0f)) { formBeam = !formBeam; return true; }
        if (hit(mx, my, cx + 52.0f, y + 9.0f, 48.0f, 14.0f)) { formBlock = !formBlock; return true; }
        if (hit(mx, my, cx + 104.0f, y + 9.0f, 44.0f, 14.0f)) { formText = !formText; return true; }
        if (hit(mx, my, cx + 150.0f, y + 9.0f, 44.0f, 14.0f)) { formDist = !formDist; return true; }

        if (WaypointManager.lastErrorUntilMs > System.currentTimeMillis() && !WaypointManager.lastError.isEmpty()) {
            ComFont.semibold().drawString(truncate(WaypointManager.lastError, 56), fx, py + ph - 34.0f, 6.2f, 0xFFFF6666);
        }

        float by = py + ph - 22.0f;
        if (hit(mx, my, fx + fw - 116.0f, by, 56.0f, 15.0f)) {
            modalOpen = false;
            focusedField = -1;
            return true;
        }
        if (hit(mx, my, fx + fw - 56.0f, by, 56.0f, 15.0f)) {
            int wx = parseInt(formX, 0);
            int wy = parseInt(formY, 64);
            int wz = parseInt(formZ, 0);
            String nm = formName.trim().isEmpty() ? ("Waypoint (" + wx + ", " + wy + ", " + wz + ")") : formName.trim();
            if (editingId == null) {
                WaypointManager.Waypoint wp = new WaypointManager.Waypoint();
                wp.name = nm;
                wp.x = wx; wp.y = wy; wp.z = wz;
                wp.dimension = formDim;
                wp.worldKey = WaypointManager.currentWorldKey;
                wp.color = formColor;
                wp.showBeam = formBeam;
                wp.highlightBlock = formBlock;
                wp.showText = formText;
                wp.showDistance = formDist;
                if (WaypointManager.addWaypoint(wp) == null) {
                    return true;
                }
            } else {
                Integer gy = WaypointManager.resolveGroundY(wx, wy, wz, formDim);
                if (gy == null) {
                    WaypointManager.setError("Cannot move waypoint: no ground block found below (" + wx + ", " + wy + ", " + wz + ")");
                    return true;
                }
                WaypointManager.Waypoint wp = WaypointManager.findById(editingId);
                if (wp != null) {
                    wp.name = nm;
                    wp.x = wx; wp.y = gy.intValue(); wp.z = wz;
                    wp.dimension = formDim;
                    wp.color = formColor;
                    wp.showBeam = formBeam;
                    wp.highlightBlock = formBlock;
                    wp.showText = formText;
                    wp.showDistance = formDist;
                    WaypointManager.save();
                }
            }
            modalOpen = false;
            focusedField = -1;
            return true;
        }
        focusedField = -1;
        return true;
    }

    public static boolean handleKeyTyped(char typedChar, int keyCode) {
        if (TextInput.isSelectAll(keyCode) && isCapturingInput()) {
            selectedAll = !(modalOpen ? getField(focusedField) : searchText).isEmpty();
            return true;
        }
        boolean replaceAll = selectedAll;
        if (isCapturingInput() && keyCode != Keyboard.KEY_LCONTROL && keyCode != Keyboard.KEY_RCONTROL && keyCode != Keyboard.KEY_LSHIFT && keyCode != Keyboard.KEY_RSHIFT) {
            selectedAll = false;
        }
        if (modalOpen) {
            if (keyCode == Keyboard.KEY_ESCAPE) {
                modalOpen = false;
                focusedField = -1;
                return true;
            }
            if (focusedField >= 0) {
                if (keyCode == Keyboard.KEY_TAB || keyCode == Keyboard.KEY_RETURN) {
                    focusedField = (focusedField + 1) % 4;
                    return true;
                }
                if (keyCode == Keyboard.KEY_BACK || keyCode == Keyboard.KEY_DELETE) {
                    setField(focusedField, replaceAll ? "" : TextInput.erase(getField(focusedField)));
                    return true;
                }
                if (focusedField == 0 && typedChar >= 32 && typedChar <= 126 && (replaceAll || formName.length() < 32)) {
                    formName = replaceAll ? String.valueOf(typedChar) : (formName + typedChar);
                    return true;
                }
                if (focusedField >= 1 && ((typedChar >= '0' && typedChar <= '9') || typedChar == '-')) {
                    String cur = replaceAll ? "" : getField(focusedField);
                    if (cur.length() < 9) {
                        setField(focusedField, cur + typedChar);
                    }
                    return true;
                }
                return true;
            }
            return false;
        }
        if (searchFocused) {
            if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RETURN) {
                searchFocused = false;
                return true;
            }
            if (keyCode == Keyboard.KEY_BACK || keyCode == Keyboard.KEY_DELETE) {
                searchText = replaceAll ? "" : TextInput.erase(searchText);
                scrollY = 0.0f;
                return true;
            }
            if (typedChar >= 32 && typedChar <= 126 && (replaceAll || searchText.length() < 24)) {
                searchText = replaceAll ? String.valueOf(typedChar) : (searchText + typedChar);
                scrollY = 0.0f;
                return true;
            }
            return true;
        }
        return false;
    }

    private static String getField(int idx) {
        if (idx == 0) return formName;
        if (idx == 1) return formX;
        if (idx == 2) return formY;
        return formZ;
    }

    private static void setField(int idx, String val) {
        if (idx == 0) formName = val;
        else if (idx == 1) formX = val;
        else if (idx == 2) formY = val;
        else formZ = val;
    }

    private static List<WaypointManager.Waypoint> getFilteredWaypoints() {
        String q = searchText.trim().toLowerCase();
        List<WaypointManager.Waypoint> all = WaypointManager.getForCurrentWorld();
        List<WaypointManager.Waypoint> out = new ArrayList<WaypointManager.Waypoint>();
        for (WaypointManager.Waypoint wp : all) {
            if (dimFilter != 99 && wp.dimension != dimFilter) continue;
            if (!q.isEmpty() && !wp.name.toLowerCase().contains(q)) continue;
            out.add(wp);
        }
        return out;
    }

    private static int parseInt(String raw, int fallback) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : (s.substring(0, Math.max(0, max - 2)) + "..");
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static boolean hit(int mx, int my, float x, float y, float w, float h) {
        return ComCursor.hover(mx >= x && mx <= x + w && my >= y && my <= y + h);
    }
}