package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ComProfileIO;
import dev.elistrr.com.config.ComSettings;
import dev.elistrr.com.config.ProfileData;
import dev.elistrr.com.config.ProfileManager;
import dev.elistrr.com.hud.HudElement;
import dev.elistrr.com.module.ModuleCategory;
import dev.elistrr.com.module.ModuleMeta;
import dev.elistrr.com.module.ModuleOrder;
import dev.elistrr.com.module.ModuleRegistry;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.List;

public final class ComModGuiRenderer {
    private static final float HEADER_H = 28.0f;
    private static final float SIDEBAR_W = 104.0f;
    private static final float SIDEBAR_BTN_H = 14.0f;
    private static final float DELETE_OFFSET = 11.0f;
    private static final float COMPACT_RADIUS = 2.5f;
    private static final long DELETE_CONFIRM_MS = 3000L;
    private static final float DRAG_START = 3.0f;
    private static final float EDGE_ZONE = 16.0f;
    private static final float EDGE_SCROLL = 260.0f;
    private static final long GLIDE_MS = 250L;

    private static ModuleCategory activeCategory = ModuleCategory.ALL;
    private static String searchText = "";
    private static boolean searchFocused = false;
    private static boolean searchSelectedAll = false;
    private static int renamingProfileIdx = -1;
    private static int deletingProfileIdx = -1;
    private static long deletingUntilMs = 0L;
    private static String renameBuffer = "";
    private static boolean renameSelectedAll = false;
    private static float scrollY = 0.0f;
    private static float maxScrollY = 0.0f;
    private static final SmoothScroll SCROLL = new SmoothScroll();
    private static boolean draggingScale = false;
    private static boolean draggingScrollbar = false;
    private static float scrollDragOffsetY = 0.0f;
    private static float lastBarX = 0.0f;
    private static float lastListY = 0.0f;
    private static float lastListH = 0.0f;
    private static float lastThumbY = 0.0f;
    private static float lastThumbH = 0.0f;
    private static String heldId = null;
    private static boolean heldMoved = false;
    private static boolean heldToggles = false;
    private static int heldIndex = 0;
    private static float heldPressX = 0.0f;
    private static float heldPressY = 0.0f;
    private static float heldOffsetX = 0.0f;
    private static float heldOffsetY = 0.0f;
    private static long lastDragMs = 0L;
    private static long cardsGlideUntil = 0L;

    private ComModGuiRenderer() {
    }

    public static void resetFocus() {
        searchFocused = false;
        searchSelectedAll = false;
        renamingProfileIdx = -1;
        renameBuffer = "";
        renameSelectedAll = false;
        draggingScale = false;
        draggingScrollbar = false;
        heldId = null;
        SCROLL.stop();
        ComSettingsRenderer.resetFocus();
        ComModuleSettingsRenderer.resetFocus();
        ComWaypointsRenderer.resetFocus();
        ComCosmeticsRenderer.resetFocus();
    }

    public static boolean isTyping() {
        return searchFocused || renamingProfileIdx >= 0 || ComSettingsRenderer.isCapturingInput() || ComModuleSettingsRenderer.isCapturingInput() || ComWaypointsRenderer.isCapturingInput() || ComCosmeticsRenderer.isCapturingInput();
    }

    public static void render(int scaledW, int scaledH, int displayW, int displayH, int mouseX, int mouseY) {
        ComGuiState.View view = ComGuiState.getView();
        ComSettings settings = ComRuntime.getProfiles().getActiveProfile().settings;
        int wheel = Mouse.getDWheel();
        if (wheel != 0) {
            if (view == ComGuiState.View.SETTINGS) {
                ComSettingsRenderer.handleWheel(wheel);
            } else if (view == ComGuiState.View.WAYPOINTS) {
                ComWaypointsRenderer.handleWheel(wheel);
            } else if (view == ComGuiState.View.COSMETICS) {
                ComCosmeticsRenderer.handleWheel(wheel);
            } else if (view == ComGuiState.View.MODULE_SETTINGS && ModuleRows.isSupported(ComGuiState.getSelectedModuleId())) {
                ComModuleSettingsRenderer.handleWheel(wheel);
            } else {
                scrollY = SCROLL.wheel(scrollY, wheel, 26.0f, maxScrollY);
            }
        }

        scrollY = SCROLL.update(scrollY, maxScrollY);
        ComCursor.begin();
        VirtualSpace vs = computeSpace(scaledW, scaledH, displayW, displayH);
        int mx = Math.round(mouseX * vs.mxScale);
        int my = Math.round(mouseY * vs.myScale);
        Panel p = computePanel(vs.vw, vs.vh);
        float away = Motion.enter("panel", 0, true);
        float shown = Motion.shown(away);
        ComGL.beginOverlayF(scaledW, scaledH, displayW, displayH);
        try {
            int shade = settings.uiTransparency ? 0x3A : 0x66;
            ComGL.drawRect(0.0f, 0.0f, scaledW, scaledH, Math.round(shade * shown) << 24 | 0x0B0D11);
            ComHudEditorRenderer.renderBehindMenu(scaledW, scaledH, mouseX, mouseY, panelBounds(vs, p));
        } finally {
            ComGL.endOverlay();
        }
        ComGL.beginOverlayF(vs.vw, vs.vh, displayW, displayH);
        float fade = ComGL.beginGroup(shown, 0.0f, away * 10.0f);
        try {
            drawPanel(p, vs, settings, view, displayW, displayH, mx, my);
        } finally {
            ComGL.endGroup(fade);
        }
        ComColorPicker.render(vs.vw, vs.vh, mx, my);
        ComCursor.end();
        ComGL.endOverlay();
    }

    private static void drawPanel(Panel p, VirtualSpace vs, ComSettings settings, ComGuiState.View view, int displayW, int displayH, int mx, int my) {
        int panelBg = settings.uiTransparency ? 0xE820242A : 0xFF20242A;
        int headerBg = settings.uiTransparency ? 0xF02E333C : 0xFF2E333C;
        ComGL.drawRoundedRectCorners(p.x, p.y, p.w, HEADER_H, 6.0f, 6.0f, 0.0f, 0.0f, headerBg);
        ComGL.drawRoundedRectCorners(p.x, p.y + HEADER_H, p.w, p.h - HEADER_H, 0.0f, 0.0f, 6.0f, 6.0f, panelBg);

        ComGL.drawLogo(p.x + 15.0f, p.y + HEADER_H * 0.5f, 11.0f, 0xFFFFFFFF);
        ComFont.bold().drawString("COM CLIENT", p.x + 26.0f, p.y + (HEADER_H - 10.0f) * 0.5f, 10.0f, 0xFFFFFFFF);
        boolean cosmetics = view == ComGuiState.View.COSMETICS;
        if (cosmetics) {
            drawCosmeticTabs(p, mx, my);
        } else {
            drawTabs(p, view, mx, my);
        }

        boolean hoverClose = hit(mx, my, p.closeX, p.closeY, p.closeS, p.closeS);
        ComGL.drawRoundedRect(p.closeX, p.closeY, p.closeS, p.closeS, 3.0f, hoverClose ? ComConstants.COLOR_DISABLED : 0xA01B1E24);
        ComGL.drawCloseIcon(p.closeX + p.closeS * 0.5f, p.closeY + p.closeS * 0.5f, 3.0f, 1.2f, 0xFFFFFFFF);

        if (cosmetics) {
            drawCosmetics(p, vs, displayW, displayH, mx, my);
            return;
        }
        drawSidebar(p, mx, my);

        float away = Motion.enter("page", pageNumber(view), false);
        float fade = ComGL.beginGroup(Motion.shown(away), away * ComUi.PAGE_SLIDE, 0.0f);
        try {
            drawPage(p, vs, view, displayW, displayH, mx, my);
        } finally {
            ComGL.endGroup(fade);
        }
    }

    private static void drawTabs(Panel p, ComGuiState.View view, int mx, int my) {
        float activeX = view == ComGuiState.View.SETTINGS ? p.tabSettingsX : (view == ComGuiState.View.WAYPOINTS ? p.tabWaypointsX : p.tabModsX);
        float activeW = view == ComGuiState.View.WAYPOINTS ? p.tabWaypointsW : p.tabW;
        drawTabMark(p, activeX, activeW);
        drawHeaderTab(p.tabModsX, p.tabY, p.tabW, p.tabH, "MODS", view == ComGuiState.View.MODS || view == ComGuiState.View.MODULE_SETTINGS, mx, my);
        drawHeaderTab(p.tabSettingsX, p.tabY, p.tabW, p.tabH, "SETTINGS", view == ComGuiState.View.SETTINGS, mx, my);
        drawHeaderTab(p.tabWaypointsX, p.tabY, p.tabWaypointsW, p.tabH, "WAYPOINTS", view == ComGuiState.View.WAYPOINTS, mx, my);
    }

    private static void drawCosmeticTabs(Panel p, int mx, int my) {
        int active = ComCosmeticsRenderer.getTab();
        drawTabMark(p, cosmeticTabX(p, active), ComCosmeticsRenderer.TAB_W);
        for (int i = 0; i < ComCosmeticsRenderer.TABS.length; i++) {
            drawHeaderTab(cosmeticTabX(p, i), p.tabY, ComCosmeticsRenderer.TAB_W, p.tabH, ComCosmeticsRenderer.TABS[i], i == active, mx, my);
        }
    }

    private static void drawTabMark(Panel p, float x, float w) {
        float markX = p.x + Motion.follow("header tab x", x - p.x);
        ComGL.drawRoundedRect(markX, p.tabY, Motion.follow("header tab w", w), p.tabH, 3.0f, 0xFF474E59);
    }

    private static float cosmeticTabX(Panel p, int index) {
        float step = ComCosmeticsRenderer.TAB_W + 4.0f;
        return p.x + (p.w - step * ComCosmeticsRenderer.TABS.length + 4.0f) * 0.5f + index * step;
    }

    private static void drawCosmetics(Panel p, VirtualSpace vs, int displayW, int displayH, int mx, int my) {
        float previewW = ComCosmeticsRenderer.PREVIEW_W;
        ComGL.drawRoundedRectCorners(p.x, p.y + HEADER_H, previewW, p.h - HEADER_H, 0.0f, 0.0f, 0.0f, 6.0f, 0x8016191E);
        boolean covered = ComCosmeticsRenderer.isAdjusting();
        ComCosmeticsRenderer.renderPreview(p.x, p.y + HEADER_H, previewW, p.h - HEADER_H, vs.vw, vs.vh, displayW, displayH, mx, my);
        ComCosmeticsRenderer.render(p.x + previewW + 6.0f, p.contentY, p.w - previewW - 12.0f, p.contentH, vs.vw, vs.vh, displayW, displayH, covered ? -1 : mx, covered ? -1 : my);
        ComCosmeticsRenderer.renderHeight(p.x, p.y + HEADER_H, p.w, p.h - HEADER_H, mx, my);
    }

    private static boolean clickCosmetics(Panel p, int mx, int my, int button) {
        if (button == 1) {
            ComCosmeticsRenderer.rightClicked(p.x + ComCosmeticsRenderer.PREVIEW_W + 6.0f, p.contentY, p.w - ComCosmeticsRenderer.PREVIEW_W - 12.0f, p.contentH, mx, my);
            return true;
        }
        for (int i = 0; i < ComCosmeticsRenderer.TABS.length; i++) {
            if (hit(mx, my, cosmeticTabX(p, i), p.tabY, ComCosmeticsRenderer.TAB_W, p.tabH)) {
                ComCosmeticsRenderer.setTab(i);
                return true;
            }
        }
        float previewW = ComCosmeticsRenderer.PREVIEW_W;
        if (ComCosmeticsRenderer.clickHeight(p.x, p.y + HEADER_H, p.w, p.h - HEADER_H, mx, my)) {
            return true;
        }
        if (hit(mx, my, p.x, p.y + HEADER_H, previewW, p.h - HEADER_H)) {
            ComCosmeticsRenderer.clickPreview(mx, my);
            return true;
        }
        return ComCosmeticsRenderer.mouseClicked(p.x + previewW + 6.0f, p.contentY, p.w - previewW - 12.0f, p.contentH, mx, my);
    }

    private static int pageNumber(ComGuiState.View view) {
        if (view == ComGuiState.View.WAYPOINTS) {
            return ComWaypointsRenderer.isModalOpen() ? 4 : 3;
        }
        return view == ComGuiState.View.MODS ? 0 : (view == ComGuiState.View.MODULE_SETTINGS ? 1 : 2);
    }

    private static void drawPage(Panel p, VirtualSpace vs, ComGuiState.View view, int displayW, int displayH, int mx, int my) {
        if (view == ComGuiState.View.MODS) {
            drawModsTab(p, vs.vw, vs.vh, displayW, displayH, mx, my);
        } else if (view == ComGuiState.View.MODULE_SETTINGS) {
            drawModuleSettings(p, vs.vw, vs.vh, displayW, displayH, mx, my);
        } else if (view == ComGuiState.View.SETTINGS) {
            ComSettingsRenderer.render(p.contentX, p.contentY, p.contentW, p.contentH, vs.vw, vs.vh, displayW, displayH, mx, my);
        } else if (view == ComGuiState.View.WAYPOINTS) {
            ComWaypointsRenderer.render(p.contentX, p.contentY, p.contentW, p.contentH, vs.vw, vs.vh, displayW, displayH, mx, my);
        }
    }

    private static float[] panelBounds(VirtualSpace vs, Panel p) {
        return new float[]{p.x / vs.mxScale, p.y / vs.myScale, p.w / vs.mxScale, p.h / vs.myScale};
    }

    static boolean clickBehindMenu(int scaledW, int scaledH, int displayW, int displayH, int mouseX, int mouseY) {
        if (ComColorPicker.isOpen()) {
            return false;
        }
        VirtualSpace vs = computeSpace(scaledW, scaledH, displayW, displayH);
        float[] b = panelBounds(vs, computePanel(vs.vw, vs.vh));
        if (mouseX >= b[0] && mouseX <= b[0] + b[2] && mouseY >= b[1] && mouseY <= b[1] + b[3]) {
            return false;
        }
        return ComHudEditorRenderer.openFromMenu(scaledW, scaledH, mouseX, mouseY);
    }

    private static void drawHeaderTab(float x, float y, float w, float h, String label, boolean active, int mx, int my) {
        boolean hover = hit(mx, my, x, y, w, h);
        if (hover && !active) {
            ComGL.drawRoundedRect(x, y, w, h, 3.0f, 0x803E4550);
        }
        ComFont.semibold().drawCenteredString(label, x + w * 0.5f, y + (h - 7.5f) * 0.5f, 7.5f, active || hover ? 0xFFFFFFFF : 0xFFB8C0CE);
    }

    private static void drawSidebar(Panel p, int mx, int my) {
        ComGL.drawRoundedRectCorners(p.x, p.y + HEADER_H, SIDEBAR_W, p.h - HEADER_H, 0.0f, 0.0f, 0.0f, 6.0f, 0x8016191E);

        ProfileManager pm = ComRuntime.getProfiles();
        List<ProfileData> list = pm.getProfiles();
        ProfileData active = pm.getActiveProfile();
        float py = p.y + HEADER_H + 6.0f;
        int maxShown = Math.max(1, (int) ((p.btnExportY - 16.0f - py) / 19.0f));
        int activeRow = list.indexOf(active);
        if (activeRow < maxShown) {
            float markY = py + Motion.follow("profile", activeRow * 19.0f);
            ComGL.drawRoundedRect(p.x + 5.0f, markY, SIDEBAR_W - 10.0f, 16.0f, 2.5f, 0xB0353B46);
        }
        for (int i = 0; i < list.size() && i < maxShown; i++) {
            ProfileData prof = list.get(i);
            boolean isActive = prof == active;
            boolean hover = hit(mx, my, p.x + 5.0f, py, SIDEBAR_W - 10.0f, 16.0f);
            if (hover && !isActive) {
                ComGL.drawRoundedRect(p.x + 5.0f, py, SIDEBAR_W - 10.0f, 16.0f, 2.5f, 0x602E333C);
            }
            float textW = list.size() > 1 && (hover || isActive) ? SIDEBAR_W - 38.0f : SIDEBAR_W - 28.0f;
            if (renamingProfileIdx == i) {
                ComUi.input(mx, my, p.x + 6.0f, py + 1.0f, textW + 5.0f, 14.0f, renameBuffer, true, renameSelectedAll, "", 7.5f);
            } else {
                ComFont font = isActive ? ComFont.semibold() : ComFont.medium();
                font.drawString(ComUi.fit(font, prof.name, textW, 7.5f), p.x + 11.0f, py + 4.2f, 7.5f, isActive ? 0xFFFFFFFF : 0xFFC5CCD8);
            }

            float pencilX = p.x + SIDEBAR_W - 15.0f;
            float pencilY = py + 4.0f;
            if (hover || isActive) {
                ComGL.drawPencilIcon(pencilX + 3.5f, pencilY + 3.5f, 3.0f, hit(mx, my, pencilX, pencilY, 8.0f, 8.0f) ? 0xFFFFFFFF : 0xFF9EA6B5);
                if (list.size() > 1) {
                    boolean armed = isDeleteArmed(i);
                    float deleteX = pencilX - DELETE_OFFSET;
                    boolean hoverDelete = hit(mx, my, deleteX, pencilY, 8.0f, 8.0f);
                    ComGL.drawCloseIcon(deleteX + 4.0f, pencilY + 4.0f, 2.4f, 1.1f, armed ? 0xFFFF5A52 : (hoverDelete ? 0xFFFFFFFF : 0xFF9EA6B5));
                }
            }
            py += 19.0f;
        }

        String status = isDeleteArmed(deletingProfileIdx) ? "Click again to delete" : ComProfileIO.getActiveStatus();
        if (!status.isEmpty()) {
            ComFont.medium().drawCenteredString(status, p.x + SIDEBAR_W * 0.5f, p.btnExportY - 12.0f, 6.8f, ComConstants.COLOR_ACCENT_LIGHT);
        }

        ComUi.button(p.btnX, p.btnExportY, p.btnW, SIDEBAR_BTN_H, "EXPORT PROFILE", 6.8f, hit(mx, my, p.btnX, p.btnExportY, p.btnW, SIDEBAR_BTN_H));
        ComUi.button(p.btnX, p.btnImportY, p.btnW, SIDEBAR_BTN_H, "IMPORT FILE", 6.8f, hit(mx, my, p.btnX, p.btnImportY, p.btnW, SIDEBAR_BTN_H));
        ComUi.button(p.btnX, p.btnNewProfY, p.btnW, SIDEBAR_BTN_H, "SAVE AS NEW PROFILE", 6.8f, hit(mx, my, p.btnX, p.btnNewProfY, p.btnW, SIDEBAR_BTN_H));
        ComUi.accentButton(p.btnX, p.btnEditHudY, p.btnW, SIDEBAR_BTN_H, "EDIT HUD LAYOUT", 6.8f, hit(mx, my, p.btnX, p.btnEditHudY, p.btnW, SIDEBAR_BTN_H));
    }

    private static boolean isDeleteArmed(int index) {
        return index >= 0 && index == deletingProfileIdx && System.currentTimeMillis() < deletingUntilMs;
    }

    private static void deleteProfile(int index) {
        deletingProfileIdx = -1;
        if (ComRuntime.getProfiles().deleteProfile(index)) {
            activateProfile(ComRuntime.getProfiles().getProfiles().indexOf(ComRuntime.getProfiles().getActiveProfile()));
        }
    }

    private static void activateProfile(int index) {
        ComRuntime.getProfiles().setActiveIndex(index);
        ComRuntime.getHud().loadPositionsFromProfile();
        ComRuntime.notifyVisualChange();
        resetFocus();
    }

    private static void drawModsTab(Panel p, float scaledW, float scaledH, int displayW, int displayH, int mx, int my) {
        float px = p.contentX;
        float py = p.contentY;
        ModuleCategory[] cats = ModuleCategory.values();
        String[] labels = new String[cats.length];
        float[] widths = new float[cats.length];
        for (int i = 0; i < cats.length; i++) {
            labels[i] = cats[i].getLabel();
            widths[i] = Math.max(28.0f, ComFont.medium().getWidth(labels[i], 7.2f) + 12.0f);
        }
        float cx = ComUi.pills("categories", px, py, 14.0f, 4.0f, widths, labels, 7.2f, activeCategory.ordinal(), mx, my);

        boolean compact = ComRuntime.getProfiles().getActiveProfile().compactView;
        float dotsX = cx + 2.0f;
        boolean hoverDots = hit(mx, my, dotsX, py, 14.0f, 14.0f);
        if (hoverDots) {
            ComGL.drawRoundedRect(dotsX, py, 14.0f, 14.0f, 2.5f, 0x30FFFFFF);
        }
        ComGL.drawViewModeIcon(dotsX + 7.0f, py + 7.0f, compact, hoverDots ? 0xFFFFFFFF : 0xFFD8DEE8);

        float searchX = dotsX + 18.0f;
        float searchW = Math.max(60.0f, (p.contentX + p.contentW) - searchX);
        ComUi.searchField(mx, my, searchX, py, searchW, 14.0f, searchText, searchFocused, searchSelectedAll, "search...", 7.2f);

        float listY = py + 20.0f;
        float listH = p.contentH - 20.0f;
        List<ModuleMeta> filtered = getFilteredModules();

        ComGL.enableScissorF(px, listY, p.contentW, listH, scaledW, scaledH, displayW, displayH);

        int cols = 3;
        float gap = 5.0f;
        float cardW = (p.contentW - gap * (cols - 1) - 6.0f) / cols;
        float cardH = compact ? 22.0f : 72.0f;
        int rows = (filtered.size() + cols - 1) / cols;
        float totalH = rows * cardH + Math.max(0, rows - 1) * gap;
        maxScrollY = Math.max(0.0f, totalH - listH + 4.0f);
        scrollY = clamp(scrollY, 0.0f, maxScrollY);

        if (filtered.isEmpty()) {
            maxScrollY = 0.0f;
            scrollY = 0.0f;
            ComFont.regular().drawCenteredString("No modules match your search.", px + p.contentW * 0.5f, listY + listH * 0.4f, 7.6f, 0xFF9CA6B8);
        }

        ModuleMeta held = dragHeldCard(filtered, cols, cardW, cardH, gap, px, listY, listH, mx, my);
        int cardMx = held == null ? mx : -1;
        long now = System.currentTimeMillis();
        boolean glide = held != null || now < cardsGlideUntil;
        float away = Motion.enter("mods list", activeCategory.ordinal() + (compact ? 0.5f : 0.0f), false);
        float fade = ComGL.beginGroup(Motion.shown(away), away * ComUi.PAGE_SLIDE, 0.0f);
        try {
            for (int i = 0; i < filtered.size(); i++) {
                ModuleMeta meta = filtered.get(i);
                if (meta == held) {
                    continue;
                }
                float x = px + Motion.follow("card x " + meta.getId(), i % cols * (cardW + gap), glide);
                float y = listY + Motion.follow("card y " + meta.getId(), i / cols * (cardH + gap), glide) - scrollY;
                drawCard(meta, compact, x, y, cardW, cardH, cardMx, my, listY, listH);
            }
            if (held != null) {
                float x = mx - heldOffsetX;
                float y = my - heldOffsetY;
                Motion.follow("card x " + heldId, x - px, false);
                Motion.follow("card y " + heldId, y - listY + scrollY, false);
                drawCard(held, compact, x, y, cardW, cardH, mx, my, listY, listH);
            }
        } finally {
            ComGL.endGroup(fade);
        }

        ComGL.disableScissor();

        if (maxScrollY > 1.0f) {
            float barX = p.contentX + p.contentW - 3.0f;
            float thumbH = Math.max(18.0f, listH * (listH / totalH));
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

    private static void drawCard(ModuleMeta meta, boolean compact, float x, float y, float w, float h, int mx, int my, float listY, float listH) {
        if (y + h < listY || y > listY + listH) {
            return;
        }
        if (compact) {
            drawCompactCard(meta, x, y, w, h, mx, my, listY, listY + listH);
        } else {
            drawGridCard(meta, x, y, w, h, mx, my, listY, listY + listH);
        }
    }

    private static void holdCard(ModuleMeta meta, float x, float y, int mx, int my, boolean toggles) {
        heldId = meta.getId();
        heldMoved = false;
        heldToggles = toggles;
        heldPressX = mx;
        heldPressY = my;
        heldOffsetX = mx - x;
        heldOffsetY = my - y;
        lastDragMs = System.currentTimeMillis();
    }

    private static ModuleMeta dragHeldCard(List<ModuleMeta> shown, int cols, float cardW, float cardH, float gap, float px, float listY, float listH, int mx, int my) {
        ModuleMeta held = heldId == null ? null : ModuleRegistry.findById(heldId);
        if (held == null || !shown.contains(held)) {
            heldId = null;
            return null;
        }
        if (!heldMoved && Math.abs(mx - heldPressX) < DRAG_START && Math.abs(my - heldPressY) < DRAG_START) {
            return null;
        }
        heldMoved = true;
        long now = System.currentTimeMillis();
        float step = Math.min(50L, now - lastDragMs) * 0.001f * EDGE_SCROLL;
        lastDragMs = now;
        if (my < listY + EDGE_ZONE) {
            scrollY = clamp(scrollY - step, 0.0f, maxScrollY);
        } else if (my > listY + listH - EDGE_ZONE) {
            scrollY = clamp(scrollY + step, 0.0f, maxScrollY);
        }
        float centerX = mx - heldOffsetX + cardW * 0.5f - px;
        float centerY = my - heldOffsetY + cardH * 0.5f - listY + scrollY;
        int col = (int) clamp((centerX + gap * 0.5f) / (cardW + gap), 0.0f, cols - 1.0f);
        int row = (int) Math.max(0.0f, (centerY + gap * 0.5f) / (cardH + gap));
        heldIndex = Math.min(shown.size() - 1, row * cols + col);
        shown.remove(held);
        shown.add(heldIndex, held);
        ComCursor.hover(true);
        return held;
    }

    private static void releaseCard() {
        String id = heldId;
        heldId = null;
        if (id == null) {
            return;
        }
        if (!heldMoved) {
            if (heldToggles) {
                ComRuntime.setModuleEnabled(id, !ComRuntime.isModuleEnabled(id));
            }
            return;
        }
        cardsGlideUntil = System.currentTimeMillis() + GLIDE_MS;
        List<ModuleMeta> shown = getFilteredModules();
        ModuleMeta held = ModuleRegistry.findById(id);
        int before = shown.indexOf(held);
        if (before < 0 || before == heldIndex) {
            return;
        }
        shown.remove(held);
        String previous = heldIndex > 0 ? shown.get(heldIndex - 1).getId() : null;
        String next = heldIndex < shown.size() ? shown.get(heldIndex).getId() : null;
        ModuleOrder.move(id, previous, next);
    }

    private static void toggleFavorite(ModuleMeta meta) {
        cardsGlideUntil = System.currentTimeMillis() + GLIDE_MS;
        ComRuntime.toggleFavorite(meta.getId());
    }

    private static void drawGridCard(ModuleMeta meta, float x, float y, float w, float h, int mx, int my, float clipTop, float clipBot) {
        boolean inView = my >= clipTop && my <= clipBot;
        boolean builtIn = isBuiltIn(meta);
        boolean enabled = builtIn || ComRuntime.isModuleEnabled(meta.getId());
        boolean fav = ComRuntime.isFavorite(meta.getId());
        float optY = y + h - 28.0f;
        float togY = y + h - 14.0f;

        boolean hoverCard = inView && hit(mx, my, x, y, w, h);
        boolean hoverOpt = !builtIn && inView && hit(mx, my, x, optY, w, 14.0f);
        boolean hoverTog = !builtIn && inView && hit(mx, my, x, togY, w, 14.0f);

        ComGL.drawRoundedRectCorners(x, y, w, h - 28.0f, 3.5f, 3.5f, 0.0f, 0.0f, hoverCard ? ComUi.CARD_HOVER : ComUi.CARD);

        if (hoverCard || fav) {
            float starX = x + 8.0f;
            float starY = y + 8.0f;
            int starCol = fav ? 0xFFF5C542 : (hit(mx, my, x + 3.0f, y + 3.0f, 10.0f, 10.0f) ? 0xFFFFFFFF : 0xFFB8C0CC);
            ComGL.drawStarIcon(starX, starY, 3.6f, fav, starCol);
        }

        ComGL.drawModuleIcon(meta.getId(), x + w * 0.5f, y + 19.0f, 18.0f, 0xFFEAEFF7);
        String cardName = ComUi.fit(meta.getName(), w - 10.0f, 7.3f);
        ComFont.medium().drawCenteredString(cardName, x + w * 0.5f, y + 32.0f, 7.3f, 0xFFDFE4EC);

        ComGL.drawRect(x, ComGL.snapPx(optY), w, ComGL.snapPx(togY) - ComGL.snapPx(optY), hoverOpt ? 0xFF4A5260 : 0xFF363C46);
        ComFont.semibold().drawCenteredString("OPTIONS", x + w * 0.5f, optY + 3.6f, 6.8f, builtIn ? 0x66FFFFFF : 0xFFFFFFFF);
        ComGL.drawGearIcon(x + w - 8.0f, optY + 7.0f, 3.4f, builtIn ? 0x66DCE2EC : (hoverOpt ? 0xFFFFFFFF : 0xFFDCE2EC));

        int togBg = enabled
            ? (hoverTog ? ComUi.ENABLED_HOVER : ComConstants.COLOR_ENABLED)
            : (hoverTog ? ComUi.DISABLED_HOVER : ComConstants.COLOR_DISABLED);
        ComGL.drawRoundedRectCorners(x, togY, w, 14.0f, 0.0f, 0.0f, 3.5f, 3.5f, togBg);
        ComFont.bold().drawCenteredString(builtIn ? "ALWAYS ON" : (enabled ? "ENABLED" : "DISABLED"), x + w * 0.5f, togY + 3.6f, 6.8f, 0xFFFFFFFF);
    }

    private static void drawCompactCard(ModuleMeta meta, float x, float y, float w, float h, int mx, int my, float clipTop, float clipBot) {
        boolean inView = my >= clipTop && my <= clipBot;
        boolean builtIn = isBuiltIn(meta);
        boolean enabled = builtIn || ComRuntime.isModuleEnabled(meta.getId());
        boolean fav = ComRuntime.isFavorite(meta.getId());
        boolean hover = inView && hit(mx, my, x, y, w, h);

        boolean hoverField = inView && hit(mx, my, x, y, h, h);
        ComGL.drawRoundedRectCorners(x + h, y, w - h, h, 0.0f, COMPACT_RADIUS, COMPACT_RADIUS, 0.0f, hover ? ComUi.CARD_HOVER : ComUi.CARD);
        ComGL.drawRoundedRectCorners(x, y, h, h, COMPACT_RADIUS, 0.0f, 0.0f, COMPACT_RADIUS, enabled ? ComConstants.COLOR_ENABLED : ComConstants.COLOR_DISABLED);
        if (hoverField) {
            ComGL.drawStarIcon(x + h * 0.5f, y + h * 0.5f, 4.6f, fav, fav ? 0xFFFFD75E : 0xFFFFFFFF);
        } else {
            ComGL.drawModuleIcon(meta.getId(), x + h * 0.5f, y + h * 0.5f, 13.0f, 0xFFFFFFFF);
            if (fav) {
                ComGL.drawStarIcon(x + h - 4.0f, y + 4.0f, 2.4f, true, 0xFFFFD75E);
            }
        }
        String compactName = ComUi.fit(meta.getName(), w - h - 21.0f, 7.0f);
        ComFont.medium().drawString(compactName, x + h + 6.0f, y + (h - 7.0f) * 0.5f, 7.0f, 0xFFF0F3F8);
        float gearX = x + w - 12.0f;
        boolean hoverGear = !builtIn && inView && hit(mx, my, gearX, y + 3.0f, 11.0f, h - 6.0f);
        ComGL.drawGearIcon(gearX + 5.0f, y + h * 0.5f, 3.2f, builtIn ? 0x55B8C0CE : (hoverGear ? 0xFFFFFFFF : 0xFFB8C0CE));
    }

    private static void drawModuleSettings(Panel p, float scaledW, float scaledH, int displayW, int displayH, int mx, int my) {
        String id = ComGuiState.getSelectedModuleId();
        if (id != null && ModuleRows.isSupported(id)) {
            ComModuleSettingsRenderer.render(id, p.contentX, p.contentY, p.contentW, p.contentH, scaledW, scaledH, displayW, displayH, mx, my);
            return;
        }
        ModuleMeta meta = id == null ? null : ModuleRegistry.findById(id);
        float px = p.contentX;
        float py = p.contentY;

        boolean hoverBack = hit(mx, my, px, py, 16.0f, 16.0f);
        ComGL.drawRoundedRect(px, py, 16.0f, 16.0f, 8.0f, hoverBack ? ComUi.BUTTON_HOVER : ComUi.BUTTON);
        ComGL.drawBackArrow(px + 8.0f, py + 8.0f, 3.8f, 0xFFFFFFFF);

        String title = meta != null ? meta.getName().toUpperCase() : "MODULE";
        String desc = meta != null ? meta.getDescription() : "";
        ComFont.bold().drawString(title, px + 22.0f, py + 2.5f, 9.5f, 0xFFFFFFFF);
        ComFont.regular().drawString(desc, px + 2.0f, py + 20.0f, 7.2f, 0xFFB0B8C8);

        boolean enabled = meta != null && ComRuntime.isModuleEnabled(meta.getId());
        float togX = px + 2.0f;
        float togY = py + 38.0f;
        ComSettingsRenderer.drawToggleRow(togX, togY, "Enabled", enabled, hit(mx, my, togX, togY, 38.0f, 12.0f));

        HudElement hudEl = findHudElement(id);
        if (hudEl != null) {
            float sY = py + 58.0f;
            float sliderX = px + 76.0f;
            float sliderW = 140.0f;
            float norm = (hudEl.getScale() - 0.5f) / 2.5f;
            if (draggingScale) {
                float pct = clamp((mx - sliderX) / sliderW, 0.0f, 1.0f);
                hudEl.setScale(0.5f + pct * 2.5f);
                norm = pct;
            }
            ComFont.medium().drawString("Scale", px + 2.0f, sY + 1.0f, 7.8f, 0xFFE5EAF2);
            ComFont.regular().drawString(String.format("%.2f", hudEl.getScale()), px + 50.0f, sY + 1.5f, 7.0f, 0xFFB8C0CE);
            ComUi.slider(sliderX, sY + 4.5f, sliderW, norm);
        }

        ComSettings settings = ComRuntime.getProfiles().getActiveProfile().settings;
        float noteY = hudEl != null ? py + 84.0f : py + 62.0f;
        int textCol = ComSettingsRenderer.parseColorArgb(settings.globalTextColor, 0xFFFFFFFF);
        ComFont.medium().drawString("Text Color", px + 2.0f, noteY, 7.8f, 0xFFE5EAF2);
        ComUi.swatch(px + 90.0f, noteY - 1.0f, 9.0f, 9.0f, textCol);
        ComFont.regular().drawString(settings.globalTextColor, px + 104.0f, noteY + 0.5f, 7.2f, 0xFFB0B8C8);
    }

    public static boolean captureMouseKey(int button) {
        return ComModuleSettingsRenderer.captureMouseKey(button) || ComSettingsRenderer.captureMouseKey(button);
    }

    public static boolean mouseClicked(int scaledW, int scaledH, int displayW, int displayH, int rawMouseX, int rawMouseY, int button) {
        if (button == 1 && ComGuiState.getView() == ComGuiState.View.MODULE_SETTINGS && "crosshair".equals(ComGuiState.getSelectedModuleId())) {
            VirtualSpace vs = computeSpace(scaledW, scaledH, displayW, displayH);
            int mouseX = Math.round(rawMouseX * vs.mxScale);
            int mouseY = Math.round(rawMouseY * vs.myScale);
            Panel p = computePanel(vs.vw, vs.vh);
            return ComModuleSettingsRenderer.mouseClicked("crosshair", p.contentX, p.contentY, p.contentW, p.contentH, mouseX, mouseY, 1);
        }
        boolean cosmetics = ComGuiState.getView() == ComGuiState.View.COSMETICS;
        if (button != 0 && !(button == 1 && cosmetics)) {
            return false;
        }
        VirtualSpace vs = computeSpace(scaledW, scaledH, displayW, displayH);
        int mouseX = Math.round(rawMouseX * vs.mxScale);
        int mouseY = Math.round(rawMouseY * vs.myScale);
        if (ComColorPicker.isOpen() && ComColorPicker.mouseClicked(vs.vw, vs.vh, mouseX, mouseY, button)) {
            return true;
        }
        Panel p = computePanel(vs.vw, vs.vh);

        if (hit(mouseX, mouseY, p.closeX, p.closeY, p.closeS, p.closeS)) {
            return false;
        }
        if (cosmetics) {
            return clickCosmetics(p, mouseX, mouseY, button);
        }
        if (hit(mouseX, mouseY, p.tabModsX, p.tabY, p.tabW, p.tabH)) {
            resetFocus();
            scrollY = 0.0f;
            ComGuiState.setView(ComGuiState.View.MODS);
            return true;
        }
        if (hit(mouseX, mouseY, p.tabSettingsX, p.tabY, p.tabW, p.tabH)) {
            resetFocus();
            scrollY = 0.0f;
            ComGuiState.setView(ComGuiState.View.SETTINGS);
            return true;
        }
        if (hit(mouseX, mouseY, p.tabWaypointsX, p.tabY, p.tabWaypointsW, p.tabH)) {
            resetFocus();
            scrollY = 0.0f;
            ComGuiState.setView(ComGuiState.View.WAYPOINTS);
            return true;
        }

        ProfileManager pm = ComRuntime.getProfiles();
        List<ProfileData> list = pm.getProfiles();
        float py = p.y + HEADER_H + 6.0f;
        int maxShown = Math.max(1, (int) ((p.btnExportY - 16.0f - py) / 19.0f));
        for (int i = 0; i < list.size() && i < maxShown; i++) {
            float pencilX = p.x + SIDEBAR_W - 15.0f;
            float pencilY = py + 4.0f;
            if (list.size() > 1 && hit(mouseX, mouseY, pencilX - DELETE_OFFSET, pencilY, 8.0f, 8.0f)) {
                if (isDeleteArmed(i)) {
                    deleteProfile(i);
                } else {
                    deletingProfileIdx = i;
                    deletingUntilMs = System.currentTimeMillis() + DELETE_CONFIRM_MS;
                }
                return true;
            }
            if (hit(mouseX, mouseY, pencilX, pencilY, 9.0f, 9.0f)) {
                renamingProfileIdx = i;
                renameBuffer = list.get(i).name;
                renameSelectedAll = false;
                searchFocused = false;
                return true;
            }
            if (hit(mouseX, mouseY, p.x + 5.0f, py, SIDEBAR_W - 10.0f, 16.0f)) {
                activateProfile(i);
                return true;
            }
            py += 19.0f;
        }

        if (hit(mouseX, mouseY, p.btnX, p.btnExportY, p.btnW, SIDEBAR_BTN_H)) {
            ComProfileIO.exportActiveAsync();
            return true;
        }
        if (hit(mouseX, mouseY, p.btnX, p.btnImportY, p.btnW, SIDEBAR_BTN_H)) {
            ComProfileIO.importAsync();
            return true;
        }
        if (hit(mouseX, mouseY, p.btnX, p.btnNewProfY, p.btnW, SIDEBAR_BTN_H)) {
            pm.copyActiveProfile();
            activateProfile(pm.getProfiles().size() - 1);
            return true;
        }
        if (hit(mouseX, mouseY, p.btnX, p.btnEditHudY, p.btnW, SIDEBAR_BTN_H)) {
            resetFocus();
            ComGuiState.setView(ComGuiState.View.HUD_EDITOR);
            return true;
        }

        ComGuiState.View view = ComGuiState.getView();
        if (view == ComGuiState.View.MODS) {
            return clickModsTab(p, mouseX, mouseY);
        } else if (view == ComGuiState.View.MODULE_SETTINGS) {
            return clickModuleSettings(p, mouseX, mouseY);
        } else if (view == ComGuiState.View.SETTINGS) {
            return ComSettingsRenderer.mouseClicked(p.contentX, p.contentY, p.contentW, p.contentH, mouseX, mouseY);
        } else if (view == ComGuiState.View.WAYPOINTS) {
            return ComWaypointsRenderer.mouseClicked(p.contentX, p.contentY, p.contentW, p.contentH, vs.vw, vs.vh, mouseX, mouseY);
        }
        return true;
    }

    private static boolean clickModsTab(Panel p, int mx, int my) {
        float px = p.contentX;
        float py = p.contentY;
        float cx = px;
        for (ModuleCategory cat : ModuleCategory.values()) {
            float cw = Math.max(28.0f, ComFont.medium().getWidth(cat.getLabel(), 7.2f) + 12.0f);
            if (hit(mx, my, cx, py, cw, 14.0f)) {
                activeCategory = cat;
                scrollY = 0.0f;
                return true;
            }
            cx += cw + 4.0f;
        }
        float dotsX = cx + 2.0f;
        if (hit(mx, my, dotsX, py, 14.0f, 14.0f)) {
            ProfileData active = ComRuntime.getProfiles().getActiveProfile();
            active.compactView = !active.compactView;
            scrollY = 0.0f;
            return true;
        }
        float searchX = dotsX + 18.0f;
        float searchW = Math.max(60.0f, (p.contentX + p.contentW) - searchX);
        if (hit(mx, my, searchX, py, searchW, 14.0f)) {
            searchFocused = true;
            searchSelectedAll = false;
            renamingProfileIdx = -1;
            return true;
        }
        searchFocused = false;
        searchSelectedAll = false;

        float listY = py + 20.0f;
        float listH = p.contentH - 20.0f;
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
        if (!hit(mx, my, px, listY, p.contentW, listH)) {
            return true;
        }

        boolean compact = ComRuntime.getProfiles().getActiveProfile().compactView;
        List<ModuleMeta> filtered = getFilteredModules();
        int cols = 3;
        float gap = 5.0f;
        float cardW = (p.contentW - gap * (cols - 1) - 6.0f) / cols;
        float cardH = compact ? 22.0f : 72.0f;

        if (filtered.isEmpty()) {
            maxScrollY = 0.0f;
            scrollY = 0.0f;
        }

        for (int i = 0; i < filtered.size(); i++) {
            ModuleMeta meta = filtered.get(i);
            int col = i % cols;
            int row = i / cols;
            float x = px + col * (cardW + gap);
            float y = listY + row * (cardH + gap) - scrollY;
            if (!hit(mx, my, x, y, cardW, cardH)) {
                continue;
            }
            if (compact) {
                if (hit(mx, my, x, y, cardH, cardH)) {
                    toggleFavorite(meta);
                } else if (!isBuiltIn(meta) && hit(mx, my, x + cardW - 13.0f, y + 2.0f, 12.0f, cardH - 4.0f)) {
                    ComGuiState.openModuleSettings(meta.getId());
                } else {
                    holdCard(meta, x, y, mx, my, !isBuiltIn(meta));
                }
            } else {
                float optY = y + cardH - 28.0f;
                float togY = y + cardH - 14.0f;
                if (hit(mx, my, x + 2.0f, y + 2.0f, 12.0f, 12.0f)) {
                    toggleFavorite(meta);
                } else if (my < optY) {
                    holdCard(meta, x, y, mx, my, false);
                } else if (isBuiltIn(meta)) {
                    return true;
                } else if (hit(mx, my, x, optY, cardW, 14.0f)) {
                    ComGuiState.openModuleSettings(meta.getId());
                } else if (hit(mx, my, x, togY, cardW, 14.0f)) {
                    ComRuntime.setModuleEnabled(meta.getId(), !ComRuntime.isModuleEnabled(meta.getId()));
                }
            }
            return true;
        }
        return true;
    }

    private static boolean clickModuleSettings(Panel p, int mx, int my) {
        String id = ComGuiState.getSelectedModuleId();
        if (id != null && ModuleRows.isSupported(id)) {
            return ComModuleSettingsRenderer.mouseClicked(id, p.contentX, p.contentY, p.contentW, p.contentH, mx, my, 0);
        }
        float px = p.contentX;
        float py = p.contentY;
        if (hit(mx, my, px, py, 16.0f, 16.0f)) {
            ComGuiState.setView(ComGuiState.View.MODS);
            return true;
        }
        if (id != null && hit(mx, my, px + 2.0f, py + 38.0f, 38.0f, 12.0f)) {
            ComRuntime.setModuleEnabled(id, !ComRuntime.isModuleEnabled(id));
            return true;
        }
        HudElement hudEl = findHudElement(id);
        if (hudEl != null) {
            float sliderX = px + 76.0f;
            float sliderW = 140.0f;
            if (hit(mx, my, sliderX, py + 56.0f, sliderW, 14.0f)) {
                draggingScale = true;
                float pct = clamp((mx - sliderX) / sliderW, 0.0f, 1.0f);
                hudEl.setScale(0.5f + pct * 2.5f);
                return true;
            }
        }
        return true;
    }

    public static void mouseReleased() {
        draggingScale = false;
        draggingScrollbar = false;
        releaseCard();
        ComSettingsRenderer.mouseReleased();
        ComModuleSettingsRenderer.mouseReleased();
        ComColorPicker.mouseReleased();
        ComCosmeticsRenderer.mouseReleased();
    }

    public static boolean handleKeyTyped(char typedChar, int keyCode) {
        if (ComGuiState.getView() == ComGuiState.View.COSMETICS) {
            return ComCosmeticsRenderer.handleKeyTyped(typedChar, keyCode);
        }
        if (ComGuiState.getView() == ComGuiState.View.SETTINGS && ComSettingsRenderer.handleKeyTyped(typedChar, keyCode)) {
            return true;
        }
        if (ComGuiState.getView() == ComGuiState.View.WAYPOINTS && ComWaypointsRenderer.handleKeyTyped(typedChar, keyCode)) {
            return true;
        }
        if (ComGuiState.getView() == ComGuiState.View.MODULE_SETTINGS && ModuleRows.isSupported(ComGuiState.getSelectedModuleId()) && ComModuleSettingsRenderer.handleKeyTyped(typedChar, keyCode)) {
            return true;
        }
        boolean ctrlDown = org.lwjgl.input.Keyboard.isKeyDown(29) || org.lwjgl.input.Keyboard.isKeyDown(157);
        if (renamingProfileIdx >= 0) {
            if (ctrlDown && keyCode == 30) {
                renameSelectedAll = !renameBuffer.isEmpty();
                return true;
            }
            if (keyCode == 28 || keyCode == 156) {
                List<ProfileData> list = ComRuntime.getProfiles().getProfiles();
                if (renamingProfileIdx < list.size() && !renameBuffer.trim().isEmpty()) {
                    list.get(renamingProfileIdx).name = renameBuffer.trim();
                    ComRuntime.getProfiles().saveDefaultStore();
                }
                renamingProfileIdx = -1;
                renameBuffer = "";
                renameSelectedAll = false;
                return true;
            }
            if (keyCode == 211) {
                deleteProfile(renamingProfileIdx);
                renamingProfileIdx = -1;
                renameBuffer = "";
                renameSelectedAll = false;
                return true;
            }
            if (keyCode == 1) {
                renamingProfileIdx = -1;
                renameBuffer = "";
                renameSelectedAll = false;
                return true;
            }
            if (keyCode == 14) {
                if (renameSelectedAll) {
                    renameBuffer = "";
                    renameSelectedAll = false;
                } else if (!renameBuffer.isEmpty()) {
                    renameBuffer = TextInput.erase(renameBuffer);
                }
                return true;
            }
            if (isPrintable(typedChar) && (renameSelectedAll || renameBuffer.length() < 20)) {
                renameBuffer = renameSelectedAll ? String.valueOf(typedChar) : (renameBuffer + typedChar);
                renameSelectedAll = false;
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
            if (isPrintable(typedChar) && (searchSelectedAll || searchText.length() < 24)) {
                searchText = searchSelectedAll ? String.valueOf(typedChar) : (searchText + typedChar);
                searchSelectedAll = false;
                scrollY = 0.0f;
                return true;
            }
            return true;
        }
        return false;
    }

    public static boolean isCloseButtonHit(int scaledW, int scaledH, int displayW, int displayH, int rawMouseX, int rawMouseY) {
        VirtualSpace vs = computeSpace(scaledW, scaledH, displayW, displayH);
        int mouseX = Math.round(rawMouseX * vs.mxScale);
        int mouseY = Math.round(rawMouseY * vs.myScale);
        Panel p = computePanel(vs.vw, vs.vh);
        return hit(mouseX, mouseY, p.closeX, p.closeY, p.closeS, p.closeS);
    }

    private static boolean isBuiltIn(ModuleMeta meta) {
        return "1_7_visuals".equals(meta.getId()) && "1.7.10".equals(ComRuntime.getMcVersion());
    }

    private static List<ModuleMeta> getFilteredModules() {
        String q = searchText.trim().toLowerCase();
        List<ModuleMeta> out = new ArrayList<ModuleMeta>();
        boolean byOptions = ComRuntime.getProfiles().getActiveProfile().settings.searchModsByOptions;
        for (ModuleMeta meta : ModuleOrder.all()) {
            if (activeCategory != ModuleCategory.ALL && meta.getCategory() != activeCategory) {
                continue;
            }
            if (!q.isEmpty() && !meta.getName().toLowerCase().contains(q) && !meta.getDescription().toLowerCase().contains(q)
                && !(byOptions && q.length() > 1 && ComModuleSettingsRenderer.hasOption(meta.getId(), q))) {
                continue;
            }
            out.add(meta);
        }
        return out;
    }

    private static HudElement findHudElement(String moduleId) {
        if (moduleId == null) {
            return null;
        }
        for (HudElement el : ComRuntime.getHud().getAll()) {
            if (el.getModuleId().equals(moduleId)) {
                return el;
            }
        }
        return null;
    }

    private static boolean isPrintable(char c) {
        return c >= 32 && c <= 126;
    }

    static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static boolean hit(int mx, int my, float x, float y, float w, float h) {
        return ComCursor.hover(mx >= x && mx <= x + w && my >= y && my <= y + h);
    }

    private static VirtualSpace computeSpace(int scaledW, int scaledH, int displayW, int displayH) {
        float uiScale = displayH >= 400 ? 2.0f : Math.max(1.0f, displayH / 360.0f);
        float uiW = displayW > 0 ? (displayW / uiScale) : scaledW;
        float uiH = displayH > 0 ? (displayH / uiScale) : scaledH;
        float targetScaleW = (uiW * 0.62f) / 440.0f;
        float targetScaleH = (uiH * 0.63f) / 256.0f;
        float panelScale = clamp(Math.min(targetScaleW, targetScaleH), 1.0f, 1.42f);
        String mode = ComRuntime.getProfiles().getActiveProfile().settings.guiScaleMode;
        if (mode != null && mode.length() == 1 && Character.isDigit(mode.charAt(0))) {
            uiW = displayW > 0 ? displayW : uiW * uiScale;
            uiH = displayH > 0 ? displayH : uiH * uiScale;
            float fits = Math.min(uiW / 456.0f, uiH / 268.0f);
            panelScale = Math.max(0.5f, Math.min(mode.charAt(0) - '0', fits));
        }
        float vw = uiW / panelScale;
        float vh = uiH / panelScale;
        float mxScale = scaledW > 0 ? (vw / scaledW) : 1.0f;
        float myScale = scaledH > 0 ? (vh / scaledH) : 1.0f;
        return new VirtualSpace(vw, vh, mxScale, myScale);
    }

    private static Panel computePanel(float scaledW, float scaledH) {
        float w = Math.min(440.0f, Math.max(340.0f, scaledW * 0.90f));
        float h = Math.min(256.0f, Math.max(200.0f, scaledH * 0.88f));
        float x = (scaledW - w) * 0.5f;
        float y = (scaledH - h) * 0.5f;

        float tabW = 54.0f;
        float tabWaypointsW = 62.0f;
        float tabH = 14.0f;
        float tabY = y + (HEADER_H - tabH) * 0.5f;
        float totalTabsW = tabW * 2.0f + tabWaypointsW + 8.0f;
        float tabModsX = x + (w - totalTabsW) * 0.5f + 16.0f;
        float tabSettingsX = tabModsX + tabW + 4.0f;
        float tabWaypointsX = tabSettingsX + tabW + 4.0f;

        float closeS = 14.0f;
        float closeX = x + w - closeS - 7.0f;
        float closeY = y + (HEADER_H - closeS) * 0.5f;

        float btnW = SIDEBAR_W - 10.0f;
        float btnX = x + 5.0f;
        float btnEditHudY = y + h - 20.0f;
        float btnNewProfY = btnEditHudY - 19.0f;
        float btnImportY = btnNewProfY - 16.0f;
        float btnExportY = btnImportY - 16.0f;

        float contentX = x + SIDEBAR_W + 6.0f;
        float contentY = y + HEADER_H + 6.0f;
        float contentW = w - SIDEBAR_W - 12.0f;
        float contentH = h - HEADER_H - 12.0f;

        return new Panel(x, y, w, h, tabModsX, tabSettingsX, tabWaypointsX, tabY, tabW, tabWaypointsW, tabH, closeX, closeY, closeS, btnX, btnW, btnExportY, btnImportY, btnNewProfY, btnEditHudY, contentX, contentY, contentW, contentH);
    }

    private static final class VirtualSpace {
        final float vw, vh, mxScale, myScale;

        VirtualSpace(float vw, float vh, float mxScale, float myScale) {
            this.vw = vw;
            this.vh = vh;
            this.mxScale = mxScale;
            this.myScale = myScale;
        }
    }

    private static final class Panel {
        final float x, y, w, h;
        final float tabModsX, tabSettingsX, tabWaypointsX, tabY, tabW, tabWaypointsW, tabH;
        final float closeX, closeY, closeS;
        final float btnX, btnW, btnExportY, btnImportY, btnNewProfY, btnEditHudY;
        final float contentX, contentY, contentW, contentH;

        Panel(
            float x, float y, float w, float h,
            float tabModsX, float tabSettingsX, float tabWaypointsX, float tabY, float tabW, float tabWaypointsW, float tabH,
            float closeX, float closeY, float closeS,
            float btnX, float btnW, float btnExportY, float btnImportY, float btnNewProfY, float btnEditHudY,
            float contentX, float contentY, float contentW, float contentH
        ) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.tabModsX = tabModsX;
            this.tabSettingsX = tabSettingsX;
            this.tabWaypointsX = tabWaypointsX;
            this.tabY = tabY;
            this.tabW = tabW;
            this.tabWaypointsW = tabWaypointsW;
            this.tabH = tabH;
            this.closeX = closeX;
            this.closeY = closeY;
            this.closeS = closeS;
            this.btnX = btnX;
            this.btnW = btnW;
            this.btnExportY = btnExportY;
            this.btnImportY = btnImportY;
            this.btnNewProfY = btnNewProfY;
            this.btnEditHudY = btnEditHudY;
            this.contentX = contentX;
            this.contentY = contentY;
            this.contentW = contentW;
            this.contentH = contentH;
        }
    }
}