package dev.elistrr.com.render;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.module.runtime.CrosshairRenderer;
import dev.elistrr.com.module.runtime.HudRenderer;
import dev.elistrr.com.render.SettingRows.Row;

import static dev.elistrr.com.render.SettingRows.hit;

final class CrosshairEditor {
    private CrosshairEditor() {
    }

    static void drawCrosshairPreview(ModuleConfigs.CrosshairStyle st, float x, float y, float w, float h, int mx, int my, boolean inClip) {
        int[] sceneColors = {0xFF5D7A42, 0xFF3A2B20, 0xFF472022, 0xFFD9D6A5};
        float mainW = w * 0.72f;
        ComGL.drawRoundedRect(x, y + 1.5f, mainW, h - 3.0f, 2.5f, sceneColors[Math.max(0, Math.min(3, st.previewScene))]);
        CrosshairRenderer.renderStyle(st, x + mainW * 0.5f, y + h * 0.5f, 1.35f, false);

        float thumbX = x + mainW + 3.0f;
        float thumbW = w - mainW - 3.0f;
        float thumbH = (h - 3.0f) / 4.0f;
        for (int i = 0; i < 4; i++) {
            float ty = y + 1.5f + i * thumbH;
            ComGL.drawRect(thumbX, ty, thumbW, thumbH - 1.0f, sceneColors[i]);
            if (st.previewScene == i) {
                ComGL.drawBorder(thumbX, ty, thumbW, thumbH - 1.0f, 0.0f, 0xFFF5C542);
            }
        }
    }

    static int crosshairDragButton = -1;
    static int lastGridCol = -1;
    static int lastGridRow = -1;

    static void drawCrosshairGrid(ModuleConfigs.CrosshairStyle st, float x, float y, float w, float h, int mx, int my, boolean inClip) {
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
        ComUi.button(btnX, btnY, btnW, btnH, "CLEAR", 6.0f, hovClr);

        float rstY = btnY + 17.0f;
        boolean hovRst = inClip && hit(mx, my, btnX, rstY, btnW, btnH);
        ComUi.button(btnX, rstY, btnW, btnH, "DEFAULT +", 6.0f, hovRst);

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
                    ComGL.drawBorder(cx, cy, cell, cell, 0.0f, 0xCCFFFFFF);
                }
            }
        }
    }

    static void paintCrosshairLine(ModuleConfigs.CrosshairStyle st, int x0, int y0, int x1, int y1, char ch) {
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

    static boolean clickCrosshairGrid(Row row, float x, float y, float w, int mx, int my, boolean erase) {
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
}