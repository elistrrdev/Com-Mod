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
    private static final int ROW_BUTTON = 0xFF3A414B;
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

    static boolean isModalOpen() {
        return modalOpen;
    }

    private static int indexOf(int[] values, int wanted) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == wanted) {
                return i;
            }
        }
        return -1;
    }

    static void closeModal() {
        modalOpen = false;
        editingId = null;
        focusedField = -1;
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
        boolean inWorld = !ComGuiState.isFromMainMenu();
        float topY = py;
        float addW = 58.0f;
        float addX = px + pw - addW;
        if (inWorld) {
            ComUi.enabledButton(addX, topY, addW, 14.0f, "+ ADD", 7.0f, hit(mx, my, addX, topY, addW, 14.0f));
        } else {
            addX = px + pw + 4.0f;
        }

        float eyeW = 52.0f;
        float eyeX = addX - eyeW - 4.0f;
        boolean disp = WaypointManager.isDisplayVisible();
        boolean hovEye = hit(mx, my, eyeX, topY, eyeW, 14.0f);
        if (disp) {
            ComUi.button(eyeX, topY, eyeW, 14.0f, "VISIBLE", 7.0f, hovEye);
        } else {
            ComUi.disabledButton(eyeX, topY, eyeW, 14.0f, "HIDDEN", 7.0f, hovEye);
        }

        float searchW = Math.max(70.0f, eyeX - px - 4.0f);
        ComUi.searchField(mx, my, px, topY, searchW, 14.0f, searchText, searchFocused, selectedAll, "search waypoints...", 7.0f);

        float filterY = topY + 18.0f;
        int[] dims = {99, 0, -1, 1};
        String[] labels = {"ALL", "OVERWORLD", "NETHER", "END"};
        float[] widths = new float[dims.length];
        for (int i = 0; i < dims.length; i++) {
            widths[i] = Math.max(30.0f, ComFont.semibold().getWidth(labels[i], 6.4f) + 12.0f);
        }
        float fx = ComUi.pills("waypoint filter", px, filterY, 12.5f, 3.5f, widths, labels, 6.4f, indexOf(dims, dimFilter), mx, my);
        String worldTag = !modOn ? "Module Disabled" : (inWorld ? WaypointManager.currentWorldKey : "All Worlds");
        ComFont.regular().drawRightString(ComUi.fit(ComFont.regular(), worldTag, px + pw - fx - 4.0f, 6.2f), px + pw, filterY + 3.2f, 6.2f, modOn ? 0xFF9EA6B5 : 0xFFFF8888);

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
            ComFont.regular().drawCenteredString(inWorld ? "No waypoints in this world yet." : "No waypoints yet.", px + pw * 0.5f, listY + listH * 0.4f, 7.2f, 0xFF9CA6B8);
            ComFont.regular().drawCenteredString(inWorld ? "Click + ADD to create one." : "Join a world to create one.", px + pw * 0.5f, listY + listH * 0.4f + 12.0f, 6.5f, 0xFF7D8799);
        }

        for (int i = 0; i < list.size(); i++) {
            WaypointManager.Waypoint wp = list.get(i);
            float ry = listY + i * (rowH + gap) - scrollY;
            if (ry + rowH < listY || ry > listY + listH) continue;
            ComGL.drawRoundedRect(px, ry, pw - 2.0f, rowH, 3.0f, ComUi.CARD);

            int col = HudRenderer.parseArgb(wp.color, 0xFF55AAFF);
            ComGL.drawRoundedRect(px + 6.0f, ry + 8.0f, 10.0f, 10.0f, 5.0f, wp.visible ? col : (0x55000000 | (col & 0x00FFFFFF)));

            String meta = wp.x + ", " + wp.y + ", " + wp.z + "  |  " + WaypointManager.dimensionLabel(wp.dimension) + "  |  ";
            if (inWorld) {
                double dist = Math.sqrt(Math.pow(wp.x + 0.5 - ModuleSnapshots.posX, 2) + Math.pow(wp.y - ModuleSnapshots.posY, 2) + Math.pow(wp.z + 0.5 - ModuleSnapshots.posZ, 2));
                meta += Math.round(dist) + "m";
            } else {
                meta += wp.worldKey;
            }

            float right = px + pw - 6.0f;
            boolean confirming = wp.id.equals(pendingDeleteId);
            float delW = confirming ? 38.0f : 14.0f;
            float delX = right - delW;
            boolean hovDel = hit(mx, my, delX, ry + 6.0f, delW, 14.0f);
            if (confirming) {
                ComUi.disabledButton(delX, ry + 6.0f, delW, 14.0f, "DELETE?", 6.0f, hovDel);
            } else {
                ComGL.drawRoundedRect(delX, ry + 6.0f, delW, 14.0f, ComUi.RADIUS, hovDel ? ComConstants.COLOR_DISABLED : ROW_BUTTON);
                ComGL.drawCloseIcon(delX + 7.0f, ry + 13.0f, 2.1f, 1.0f, 0xFFFFFFFF);
            }

            float editX = delX - 28.0f;
            drawRowButton(editX, ry + 6.0f, 25.0f, "EDIT", hit(mx, my, editX, ry + 6.0f, 25.0f, 14.0f));

            float togX = editX - 26.0f;
            boolean hovTog = hit(mx, my, togX, ry + 6.0f, 23.0f, 14.0f);
            if (wp.visible) {
                ComUi.enabledButton(togX, ry + 6.0f, 23.0f, 14.0f, "ON", 6.0f, hovTog);
            } else {
                drawRowButton(togX, ry + 6.0f, 23.0f, "OFF", hovTog);
            }
            float textW = togX - px - 26.0f;
            ComFont.semibold().drawString(ComUi.fit(ComFont.semibold(), wp.name, textW, 7.4f), px + 21.0f, ry + 4.0f, 7.4f, wp.visible ? 0xFFFFFFFF : 0xFF8C95A5);
            ComFont.regular().drawString(ComUi.fit(ComFont.regular(), meta, textW, 6.0f), px + 21.0f, ry + 14.5f, 6.0f, 0xFF9EA6B5);
        }
        ComGL.disableScissor();
    }

    private static void drawRowButton(float x, float y, float w, String label, boolean hover) {
        ComGL.drawRoundedRect(x, y, w, 14.0f, ComUi.RADIUS, hover ? 0xFF4C5563 : ROW_BUTTON);
        ComFont.semibold().drawCenteredString(label, x + w * 0.5f, y + 4.0f, 6.0f, 0xFFFFFFFF);
    }

    private static void renderModal(float px, float py, float pw, float ph, int mx, int my) {
        boolean inWorld = !ComGuiState.isFromMainMenu();
        ComFont.bold().drawString(editingId == null ? "CREATE WAYPOINT" : "EDIT WAYPOINT", px + 2.0f, py + 4.0f, 8.2f, 0xFFFFFFFF);

        float fx = px + 2.0f;
        float fw = pw - 8.0f;
        float y = py + 22.0f;

        ComFont.semibold().drawString("NAME", fx, y, 6.2f, 0xFF9EA6B5);
        drawInputBox(mx, my, fx, y + 9.0f, fw, formName, 0, "Enter waypoint name...");
        y += 32.5f;

        ComFont.semibold().drawString("COORDINATES", fx, y, 6.2f, 0xFF9EA6B5);
        if (inWorld) {
            boolean hovCur = hit(mx, my, fx + fw - 44.0f, y - 1.5f, 44.0f, 10.0f);
            ComFont.semibold().drawRightString("SET CURRENT", fx + fw, y, 6.2f, hovCur ? 0xFFFFFFFF : ComConstants.COLOR_ACCENT);
        }
        float coordW = (fw - 8.0f) / 3.0f;
        drawInputBox(mx, my, fx, y + 9.0f, coordW, "X: " + formX, 1, "");
        drawInputBox(mx, my, fx + coordW + 4.0f, y + 9.0f, coordW, "Y: " + formY, 2, "");
        drawInputBox(mx, my, fx + (coordW + 4.0f) * 2.0f, y + 9.0f, coordW, "Z: " + formZ, 3, "");
        y += 32.5f;

        ComFont.semibold().drawString("DIMENSION", fx, y, 6.2f, 0xFF9EA6B5);
        int[] dims = {0, -1, 1};
        String[] dLabels = {"OVERWORLD", "NETHER", "END"};
        float dw = (fw - 8.0f) / 3.0f;
        ComUi.pills("waypoint dimension", fx, y + 9.0f, 14.0f, 4.0f, new float[]{dw, dw, dw}, dLabels, 6.8f, indexOf(dims, formDim), mx, my);
        y += 32.5f;

        ComFont.semibold().drawString("COLOR & DISPLAY", fx, y, 6.2f, 0xFF9EA6B5);
        int col = HudRenderer.parseArgb(formColor, 0xFF55AAFF);
        ComUi.swatch(fx, y + 9.0f, 18.0f, 14.0f, col);
        ComUi.button(fx + 22.0f, y + 9.0f, 44.0f, 14.0f, "PICK COLOR", 5.7f, hit(mx, my, fx + 22.0f, y + 9.0f, 44.0f, 14.0f));

        float cx = fx + 78.0f;
        drawCheck(mx, my, cx, y + 9.0f, "Beam", formBeam);
        drawCheck(mx, my, cx + 39.0f, y + 9.0f, "Block", formBlock);
        drawCheck(mx, my, cx + 78.0f, y + 9.0f, "Text", formText);
        drawCheck(mx, my, cx + 113.0f, y + 9.0f, "Dist", formDist);

        if (WaypointManager.lastErrorUntilMs > System.currentTimeMillis() && !WaypointManager.lastError.isEmpty()) {
            ComFont.semibold().drawString(ComUi.fit(ComFont.semibold(), WaypointManager.lastError, fw, 6.2f), fx, py + ph - 34.0f, 6.2f, 0xFFFF6666);
        }

        float by = py + ph - 20.0f;
        ComUi.accentButton(fx + fw - 56.0f, by, 56.0f, 14.0f, editingId == null ? "CREATE" : "SAVE", 6.8f, hit(mx, my, fx + fw - 56.0f, by, 56.0f, 14.0f));
        ComUi.button(fx + fw - 116.0f, by, 56.0f, 14.0f, "CANCEL", 6.8f, hit(mx, my, fx + fw - 116.0f, by, 56.0f, 14.0f));
    }

    private static void drawInputBox(int mx, int my, float x, float y, float w, String val, int field, String placeholder) {
        ComUi.input(mx, my, x, y, w, 14.0f, val, focusedField == field, selectedAll, placeholder, 6.8f);
    }

    private static void drawCheck(int mx, int my, float x, float y, String label, boolean on) {
        ComUi.checkbox(x, y + 2.0f, 10.0f, on, hit(mx, my, x, y, 34.0f, 14.0f));
        ComFont.medium().drawString(label, x + 14.0f, y + 3.8f, 6.4f, 0xFFD5DCE8);
    }

    public static boolean mouseClicked(float px, float py, float pw, float ph, float vw, float vh, int mx, int my) {
        selectedAll = false;
        if (modalOpen) {
            return clickModal(px, py, pw, ph, vw, vh, mx, my);
        }
        float topY = py;
        float addW = 58.0f;
        float addX = px + pw - addW;
        if (ComGuiState.isFromMainMenu()) {
            addX = px + pw + 4.0f;
        } else if (hit(mx, my, addX, topY, addW, 14.0f)) {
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
        float fx = px + 2.0f;
        float fw = pw - 8.0f;
        float y = py + 22.0f;

        if (hit(mx, my, fx, y + 9.0f, fw, 14.0f)) {
            focusedField = 0;
            return true;
        }
        y += 32.5f;
        if (!ComGuiState.isFromMainMenu() && hit(mx, my, fx + fw - 44.0f, y - 2.0f, 44.0f, 11.0f)) {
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
        y += 32.5f;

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
        y += 32.5f;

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
        if (hit(mx, my, cx, y + 9.0f, 34.0f, 14.0f)) { formBeam = !formBeam; return true; }
        if (hit(mx, my, cx + 39.0f, y + 9.0f, 34.0f, 14.0f)) { formBlock = !formBlock; return true; }
        if (hit(mx, my, cx + 78.0f, y + 9.0f, 34.0f, 14.0f)) { formText = !formText; return true; }
        if (hit(mx, my, cx + 113.0f, y + 9.0f, 34.0f, 14.0f)) { formDist = !formDist; return true; }

        float by = py + ph - 20.0f;
        if (hit(mx, my, fx + fw - 116.0f, by, 56.0f, 14.0f)) {
            modalOpen = false;
            focusedField = -1;
            return true;
        }
        if (hit(mx, my, fx + fw - 56.0f, by, 56.0f, 14.0f)) {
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
                Integer gy = ComGuiState.isFromMainMenu() ? Integer.valueOf(wy) : WaypointManager.resolveGroundY(wx, wy, wz, formDim);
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
        List<WaypointManager.Waypoint> all = ComGuiState.isFromMainMenu() ? WaypointManager.getAll() : WaypointManager.getForCurrentWorld();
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

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static boolean hit(int mx, int my, float x, float y, float w, float h) {
        return ComCursor.hover(mx >= x && mx <= x + w && my >= y && my <= y + h);
    }
}