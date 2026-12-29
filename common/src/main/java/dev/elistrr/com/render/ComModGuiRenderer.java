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
import dev.elistrr.com.module.ModuleRegistry;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class ComModGuiRenderer {
    private static final float HEADER_H = 28.0f;
    private static final float SIDEBAR_W = 104.0f;
    private static final float DELETE_OFFSET = 11.0f;
    private static final long DELETE_CONFIRM_MS = 3000L;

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
        SCROLL.stop();
        ComSettingsRenderer.resetFocus();
        ComModuleSettingsRenderer.resetFocus();
        ComWaypointsRenderer.resetFocus();
    }

    public static boolean isTyping() {
        return searchFocused || renamingProfileIdx >= 0 || ComSettingsRenderer.isCapturingInput() || ComModuleSettingsRenderer.isCapturingInput() || ComWaypointsRenderer.isCapturingInput();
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
            } else if (view == ComGuiState.View.MODULE_SETTINGS && ComModuleSettingsRenderer.isSupported(ComGuiState.getSelectedModuleId())) {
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
        ComGL.beginOverlay(scaledW, scaledH);
        try {
            ComGL.drawRect(0.0f, 0.0f, scaledW, scaledH, settings.uiTransparency ? 0x3A0B0D11 : 0x660B0D11);
            ComHudEditorRenderer.renderBehindMenu(scaledW, scaledH, mouseX, mouseY, panelBounds(vs, p));
        } finally {
            ComGL.endOverlay();
        }
        ComGL.beginOverlayF(vs.vw, vs.vh, displayW, displayH);

        int panelBg = settings.uiTransparency ? 0xE222262C : 0xFF22262C;
        int headerBg = settings.uiTransparency ? 0xE8323740 : 0xFF323740;
        ComGL.drawRoundedRect(p.x, p.y, p.w, p.h, 6.0f, panelBg);

        ComGL.drawRoundedRectCorners(p.x, p.y, p.w, HEADER_H, 6.0f, 6.0f, 0.0f, 0.0f, headerBg);
        ComGL.drawRect(p.x, p.y + HEADER_H, p.w, 0.8f, 0x24FFFFFF);

        ComGL.drawLogo(p.x + 15.0f, p.y + HEADER_H * 0.5f, 11.0f, 0xFFFFFFFF);
        ComFont.bold().drawString("COM CLIENT", p.x + 26.0f, p.y + (HEADER_H - 10.0f) * 0.5f, 10.0f, 0xFFFFFFFF);
        drawHeaderTab(p.tabModsX, p.tabY, p.tabW, p.tabH, "MODS", view == ComGuiState.View.MODS || view == ComGuiState.View.MODULE_SETTINGS, false, mx, my);
        drawHeaderTab(p.tabSettingsX, p.tabY, p.tabW, p.tabH, "SETTINGS", view == ComGuiState.View.SETTINGS, false, mx, my);
        drawHeaderTab(p.tabWaypointsX, p.tabY, p.tabWaypointsW, p.tabH, "WAYPOINTS", view == ComGuiState.View.WAYPOINTS, false, mx, my);

        boolean hoverClose = hit(mx, my, p.closeX, p.closeY, p.closeS, p.closeS);
        ComGL.drawRoundedRect(p.closeX, p.closeY, p.closeS, p.closeS, 3.0f, hoverClose ? 0xD8C23B52 : 0x701B1E24);
        ComGL.drawCloseIcon(p.closeX + p.closeS * 0.5f, p.closeY + p.closeS * 0.5f, 3.0f, 1.2f, 0xFFFFFFFF);

        drawSidebar(p, mx, my);

        if (view == ComGuiState.View.MODS) {
            drawModsTab(p, vs.vw, vs.vh, displayW, displayH, mx, my);
        } else if (view == ComGuiState.View.MODULE_SETTINGS) {
            drawModuleSettings(p, vs.vw, vs.vh, displayW, displayH, mx, my);
        } else if (view == ComGuiState.View.SETTINGS) {
            ComSettingsRenderer.render(p.contentX, p.contentY, p.contentW, p.contentH, vs.vw, vs.vh, displayW, displayH, mx, my);
        } else if (view == ComGuiState.View.WAYPOINTS) {
            ComWaypointsRenderer.render(p.contentX, p.contentY, p.contentW, p.contentH, vs.vw, vs.vh, displayW, displayH, mx, my);
        }

        ComGL.drawRoundedOutline(p.x, p.y, p.w, p.h, 6.0f, 0.7f, 0x42FFFFFF);
        ComColorPicker.render(vs.vw, vs.vh, mx, my);
        ComCursor.end();
        ComGL.endOverlay();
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

    private static void drawHeaderTab(float x, float y, float w, float h, String label, boolean active, boolean disabled, int mx, int my) {
        boolean hover = !disabled && hit(mx, my, x, y, w, h);
        int bg = active ? 0xFF474E59 : (hover ? 0xFF3E4550 : 0x4A1E2228);
        int fg = disabled ? 0x66A8B0BE : (active ? 0xFFFFFFFF : (hover ? 0xFFEAEFF7 : 0xFFB8C0CE));
        ComGL.drawRoundedRect(x, y, w, h, 3.0f, bg);
        ComGL.drawRoundedOutline(x, y, w, h, 3.0f, 0.7f, active ? 0x55FFFFFF : 0x22FFFFFF);
        ComFont.semibold().drawCenteredString(label, x + w * 0.5f, y + (h - 7.5f) * 0.5f, 7.5f, fg);
    }

    private static void drawSidebar(Panel p, int mx, int my) {
        float sbY = p.y + HEADER_H + 0.8f;
        float sbH = p.h - HEADER_H - 0.8f;
        ComGL.drawRoundedRectCorners(p.x, sbY, SIDEBAR_W, sbH, 0.0f, 0.0f, 0.0f, 6.0f, 0x7016191E);
        ComGL.drawRect(p.x + SIDEBAR_W, sbY, 0.8f, sbH, 0x20FFFFFF);

        ProfileManager pm = ComRuntime.getProfiles();
        List<ProfileData> list = pm.getProfiles();
        ProfileData active = pm.getActiveProfile();
        float py = p.y + HEADER_H + 6.0f;
        int maxShown = Math.max(1, (int) ((p.btnExportY - 16.0f - py) / 19.0f));
        for (int i = 0; i < list.size() && i < maxShown; i++) {
            ProfileData prof = list.get(i);
            boolean isActive = prof == active;
            boolean hover = hit(mx, my, p.x + 5.0f, py, SIDEBAR_W - 10.0f, 16.0f);
            int bg = isActive ? 0x99353B46 : (hover ? 0x552E333C : 0x00000000);
            if (bg != 0) {
                ComGL.drawRoundedRect(p.x + 5.0f, py, SIDEBAR_W - 10.0f, 16.0f, 2.5f, bg);
            }
            String text = (renamingProfileIdx == i) ? (renameBuffer + (renameSelectedAll ? "" : "_")) : prof.name;
            if (renamingProfileIdx == i && renameSelectedAll) {
                ComGL.drawRoundedRect(p.x + 10.0f, py + 3.0f, Math.min(SIDEBAR_W - 28.0f, (isActive ? ComFont.semibold() : ComFont.medium()).getWidth(renameBuffer, 7.5f) + 2.0f), 10.0f, 1.5f, 0x70759EE5);
            }
            (isActive ? ComFont.semibold() : ComFont.medium()).drawString(truncateByWidth(text, list.size() > 1 && (hover || isActive) ? SIDEBAR_W - 38.0f : SIDEBAR_W - 28.0f, 7.5f), p.x + 11.0f, py + 4.2f, 7.5f, isActive ? 0xFFFFFFFF : 0xFFC5CCD8);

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

        drawSidebarButton(p.btnX, p.btnExportY, p.btnW, 13.0f, "EXPORT PROFILE", false, hit(mx, my, p.btnX, p.btnExportY, p.btnW, 13.0f));
        drawSidebarButton(p.btnX, p.btnImportY, p.btnW, 12.0f, "IMPORT FILE", false, hit(mx, my, p.btnX, p.btnImportY, p.btnW, 12.0f));
        drawSidebarButton(p.btnX, p.btnNewProfY, p.btnW, 13.0f, "SAVE AS NEW PROFILE", false, hit(mx, my, p.btnX, p.btnNewProfY, p.btnW, 13.0f));
        drawSidebarButton(p.btnX, p.btnEditHudY, p.btnW, 15.0f, "EDIT HUD LAYOUT", true, hit(mx, my, p.btnX, p.btnEditHudY, p.btnW, 15.0f));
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

    private static void drawSidebarButton(float x, float y, float w, float h, String label, boolean accent, boolean hover) {
        int bg = accent
            ? (hover ? 0xFF8AB0EF : ComConstants.COLOR_ACCENT)
            : (hover ? 0xC83A404B : 0x9023272E);
        int border = accent ? 0x60FFFFFF : 0x26FFFFFF;
        ComGL.drawRoundedRect(x, y, w, h, 2.5f, bg);
        ComGL.drawRoundedOutline(x, y, w, h, 2.5f, 0.7f, border);
        ComFont.semibold().drawCenteredString(label, x + w * 0.5f, y + (h - 6.8f) * 0.5f, 6.8f, accent ? 0xFFFFFFFF : (hover ? 0xFFFFFFFF : 0xFFCDD4E0));
    }

    private static void drawModsTab(Panel p, float scaledW, float scaledH, int displayW, int displayH, int mx, int my) {
        float px = p.contentX;
        float py = p.contentY;
        ModuleCategory[] cats = ModuleCategory.values();
        float cx = px;
        for (ModuleCategory cat : cats) {
            float cw = Math.max(28.0f, ComFont.medium().getWidth(cat.getLabel(), 7.2f) + 12.0f);
            boolean active = activeCategory == cat;
            boolean hover = hit(mx, my, cx, py, cw, 14.0f);
            int bg = active ? ComConstants.COLOR_ACCENT : (hover ? 0xFF566B8E : 0xFF41516C);
            ComGL.drawRoundedRect(cx, py, cw, 14.0f, 2.5f, bg);
            ComFont.semibold().drawCenteredString(cat.getLabel(), cx + cw * 0.5f, py + 3.4f, 7.2f, 0xFFFFFFFF);
            cx += cw + 4.0f;
        }

        boolean compact = ComRuntime.getProfiles().getActiveProfile().compactView;
        float dotsX = cx + 2.0f;
        boolean hoverDots = hit(mx, my, dotsX, py, 14.0f, 14.0f);
        if (hoverDots) {
            ComGL.drawRoundedRect(dotsX, py, 14.0f, 14.0f, 2.5f, 0x30FFFFFF);
        }
        drawViewDotsIcon(dotsX + 7.0f, py + 7.0f, compact, hoverDots ? 0xFFFFFFFF : 0xFFD8DEE8);

        float searchX = dotsX + 18.0f;
        float searchW = Math.max(60.0f, (p.contentX + p.contentW) - searchX);
        ComCursor.text(mx, my, searchX, py, searchW, 14.0f);
        ComGL.drawRoundedRect(searchX, py, searchW, 14.0f, 3.0f, searchFocused ? 0xFF2B3038 : 0xB820242B);
        ComGL.drawRoundedOutline(searchX, py, searchW, 14.0f, 3.0f, 0.7f, searchFocused ? ComConstants.COLOR_ACCENT : 0x2AFFFFFF);
        ComGL.drawSearchIcon(searchX + 7.0f, py + 6.5f, 2.6f, 0xFFB0B8C5);
        if (searchSelectedAll && !searchText.isEmpty()) {
            float selW = Math.min(searchW - 18.0f, ComFont.medium().getWidth(searchText, 7.2f) + 2.0f);
            ComGL.drawRoundedRect(searchX + 13.0f, py + 2.2f, selW, 9.6f, 1.5f, 0x70759EE5);
        }
        String shown = searchText.isEmpty() ? (searchFocused ? "_" : "search...") : (searchText + (searchFocused && !searchSelectedAll ? "_" : ""));
        ComFont.medium().drawString(shown, searchX + 14.0f, py + 3.2f, 7.2f, searchText.isEmpty() ? 0xFF8C95A5 : 0xFFFFFFFF);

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

        for (int i = 0; i < filtered.size(); i++) {
            ModuleMeta meta = filtered.get(i);
            int col = i % cols;
            int row = i / cols;
            float x = px + col * (cardW + gap);
            float y = listY + row * (cardH + gap) - scrollY;
            if (y + cardH < listY || y > listY + listH) {
                continue;
            }
            if (compact) {
                drawCompactCard(meta, x, y, cardW, cardH, mx, my, listY, listY + listH);
            } else {
                drawGridCard(meta, x, y, cardW, cardH, mx, my, listY, listY + listH);
            }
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
            ComGL.drawRoundedRect(barX, listY, 2.5f, listH, 1.0f, 0x22FFFFFF);
            ComGL.drawRoundedRect(barX, thumbY, 2.5f, thumbH, 1.0f, (draggingScrollbar || hoverBar) ? 0xCCFFFFFF : 0x88FFFFFF);
        } else {
            draggingScrollbar = false;
            lastListH = 0.0f;
        }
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

        ComGL.drawRoundedRect(x, y, w, h, 3.5f, hoverCard && !hoverOpt && !hoverTog ? 0xD0353B45 : 0xB8252930);

        if (hoverCard || fav) {
            float starX = x + 8.0f;
            float starY = y + 8.0f;
            int starCol = fav ? 0xFFF5C542 : (hit(mx, my, x + 3.0f, y + 3.0f, 10.0f, 10.0f) ? 0xFFFFFFFF : 0xFFB8C0CC);
            ComGL.drawStarIcon(starX, starY, 3.6f, fav, starCol);
        }

        ComGL.drawModuleIcon(meta.getId(), x + w * 0.5f, y + 19.0f, 18.0f, 0xFFEAEFF7);
        String cardName = truncateByWidth(meta.getName(), w - 10.0f, 7.3f);
        ComFont.medium().drawCenteredString(cardName, x + w * 0.5f, y + 32.0f, 7.3f, 0xFFCCD4E0);

        ComGL.drawRect(x, optY, w, 14.0f, hoverOpt ? 0xE0474F5C : 0xC0323740);
        ComGL.drawRect(x, optY, w, 0.5f, 0x28FFFFFF);
        ComGL.drawRect(x + w - 16.0f, optY, 0.5f, 14.0f, 0x28FFFFFF);
        ComFont.semibold().drawCenteredString("OPTIONS", x + (w - 16.0f) * 0.5f, optY + 3.4f, 6.8f, builtIn ? 0x66FFFFFF : 0xFFFFFFFF);
        ComGL.drawGearIcon(x + w - 8.0f, optY + 7.0f, 3.4f, builtIn ? 0x66DCE2EC : (hoverOpt ? 0xFFFFFFFF : 0xFFDCE2EC));

        int togBg = enabled
            ? (hoverTog ? 0xFF4AD07F : ComConstants.COLOR_ENABLED)
            : (hoverTog ? 0xFFDE4E68 : ComConstants.COLOR_DISABLED);
        ComGL.drawRoundedRectCorners(x, togY, w, 14.0f, 0.0f, 0.0f, 3.5f, 3.5f, togBg);
        ComFont.bold().drawCenteredString(builtIn ? "ALWAYS ON" : (enabled ? "ENABLED" : "DISABLED"), x + w * 0.5f, togY + 3.2f, 6.8f, 0xFFFFFFFF);

        ComGL.drawRoundedOutline(x, y, w, h, 3.5f, 0.45f, 0x32FFFFFF);
    }

    private static void drawCompactCard(ModuleMeta meta, float x, float y, float w, float h, int mx, int my, float clipTop, float clipBot) {
        boolean inView = my >= clipTop && my <= clipBot;
        boolean builtIn = isBuiltIn(meta);
        boolean enabled = builtIn || ComRuntime.isModuleEnabled(meta.getId());
        boolean fav = ComRuntime.isFavorite(meta.getId());
        boolean hover = inView && hit(mx, my, x, y, w, h);

        int border = enabled ? ComConstants.COLOR_ENABLED : ComConstants.COLOR_DISABLED;
        ComGL.drawRoundedRect(x, y, w, h, 2.5f, hover ? 0xD0343A44 : 0xB8252930);
        ComGL.drawRoundedOutline(x, y, w, h, 2.5f, 0.85f, border);

        if (hover || fav) {
            ComGL.drawStarIcon(x + 8.0f, y + h * 0.5f, 3.2f, fav, fav ? 0xFFF5C542 : 0xFFD0D6E0);
        } else {
            ComGL.drawModuleIcon(meta.getId(), x + 9.0f, y + h * 0.5f, 10.0f, 0xFFC5CCD8);
        }
        String compactName = truncateByWidth(meta.getName(), w - 32.0f, 7.0f);
        ComFont.medium().drawString(compactName, x + 17.0f, y + (h - 7.0f) * 0.5f, 7.0f, 0xFFF0F3F8);
        float gearX = x + w - 12.0f;
        boolean hoverGear = !builtIn && inView && hit(mx, my, gearX, y + 3.0f, 11.0f, h - 6.0f);
        ComGL.drawGearIcon(gearX + 5.0f, y + h * 0.5f, 3.2f, builtIn ? 0x55C0C8D6 : (hoverGear ? 0xFFFFFFFF : 0xFFC0C8D6));
    }

    private static void drawModuleSettings(Panel p, float scaledW, float scaledH, int displayW, int displayH, int mx, int my) {
        String id = ComGuiState.getSelectedModuleId();
        if (id != null && ComModuleSettingsRenderer.isSupported(id)) {
            ComModuleSettingsRenderer.render(id, p.contentX, p.contentY, p.contentW, p.contentH, scaledW, scaledH, displayW, displayH, mx, my);
            return;
        }
        ModuleMeta meta = id == null ? null : ModuleRegistry.findById(id);
        float px = p.contentX;
        float py = p.contentY;

        boolean hoverBack = hit(mx, my, px, py, 16.0f, 16.0f);
        ComGL.drawRoundedRect(px, py, 16.0f, 16.0f, 8.0f, hoverBack ? 0xFF474E5A : 0x8023272E);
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
            ComGL.drawRoundedRect(sliderX, sY + 4.5f, sliderW, 2.5f, 1.2f, 0xFF1A1D22);
            ComGL.drawRoundedRect(sliderX, sY + 4.5f, sliderW * norm, 2.5f, 1.2f, ComConstants.COLOR_ACCENT);
            ComGL.drawRoundedRect(sliderX + sliderW * norm - 3.5f, sY + 2.0f, 7.0f, 7.0f, 3.5f, ComConstants.COLOR_ACCENT);
        }

        ComSettings settings = ComRuntime.getProfiles().getActiveProfile().settings;
        float noteY = hudEl != null ? py + 84.0f : py + 62.0f;
        int textCol = ComSettingsRenderer.parseColorArgb(settings.globalTextColor, 0xFFFFFFFF);
        ComFont.medium().drawString("Text Color", px + 2.0f, noteY, 7.8f, 0xFFE5EAF2);
        ComGL.drawRoundedRect(px + 90.0f, noteY - 1.0f, 9.0f, 9.0f, 2.0f, 0xFF1A1D22);
        ComGL.drawRoundedRect(px + 90.5f, noteY - 0.5f, 8.0f, 8.0f, 1.5f, textCol);
        ComGL.drawRoundedOutline(px + 90.0f, noteY - 1.0f, 9.0f, 9.0f, 2.0f, 0.6f, 0x55FFFFFF);
        ComFont.regular().drawString(settings.globalTextColor, px + 104.0f, noteY + 0.5f, 7.2f, 0xFFB0B8C8);
    }

    public static boolean mouseClicked(int scaledW, int scaledH, int displayW, int displayH, int rawMouseX, int rawMouseY, int button) {
        if (button == 1 && ComGuiState.getView() == ComGuiState.View.MODULE_SETTINGS && "crosshair".equals(ComGuiState.getSelectedModuleId())) {
            VirtualSpace vs = computeSpace(scaledW, scaledH, displayW, displayH);
            int mouseX = Math.round(rawMouseX * vs.mxScale);
            int mouseY = Math.round(rawMouseY * vs.myScale);
            Panel p = computePanel(vs.vw, vs.vh);
            return ComModuleSettingsRenderer.mouseClicked("crosshair", p.contentX, p.contentY, p.contentW, p.contentH, mouseX, mouseY, 1);
        }
        if (button != 0) {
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

        if (hit(mouseX, mouseY, p.btnX, p.btnExportY, p.btnW, 13.0f)) {
            ComProfileIO.exportActiveAsync();
            return true;
        }
        if (hit(mouseX, mouseY, p.btnX, p.btnImportY, p.btnW, 12.0f)) {
            ComProfileIO.importAsync();
            return true;
        }
        if (hit(mouseX, mouseY, p.btnX, p.btnNewProfY, p.btnW, 13.0f)) {
            pm.copyActiveProfile();
            activateProfile(pm.getProfiles().size() - 1);
            return true;
        }
        if (hit(mouseX, mouseY, p.btnX, p.btnEditHudY, p.btnW, 15.0f)) {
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
                if (hit(mx, my, x + 2.0f, y + 2.0f, 12.0f, cardH - 4.0f)) {
                    ComRuntime.toggleFavorite(meta.getId());
                } else if (isBuiltIn(meta)) {
                    return true;
                } else if (hit(mx, my, x + cardW - 13.0f, y + 2.0f, 12.0f, cardH - 4.0f)) {
                    ComGuiState.openModuleSettings(meta.getId());
                } else {
                    ComRuntime.setModuleEnabled(meta.getId(), !ComRuntime.isModuleEnabled(meta.getId()));
                }
            } else {
                float optY = y + cardH - 28.0f;
                float togY = y + cardH - 14.0f;
                if (hit(mx, my, x + 2.0f, y + 2.0f, 12.0f, 12.0f)) {
                    ComRuntime.toggleFavorite(meta.getId());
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
        if (id != null && ComModuleSettingsRenderer.isSupported(id)) {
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
        ComSettingsRenderer.mouseReleased();
        ComModuleSettingsRenderer.mouseReleased();
        ComColorPicker.mouseReleased();
    }

    public static boolean handleKeyTyped(char typedChar, int keyCode) {
        if (ComGuiState.getView() == ComGuiState.View.SETTINGS && ComSettingsRenderer.handleKeyTyped(typedChar, keyCode)) {
            return true;
        }
        if (ComGuiState.getView() == ComGuiState.View.WAYPOINTS && ComWaypointsRenderer.handleKeyTyped(typedChar, keyCode)) {
            return true;
        }
        if (ComGuiState.getView() == ComGuiState.View.MODULE_SETTINGS && ComModuleSettingsRenderer.isSupported(ComGuiState.getSelectedModuleId()) && ComModuleSettingsRenderer.handleKeyTyped(typedChar, keyCode)) {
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
        for (ModuleMeta meta : ModuleRegistry.getAll()) {
            if (activeCategory != ModuleCategory.ALL && meta.getCategory() != activeCategory) {
                continue;
            }
            if (!q.isEmpty() && !meta.getName().toLowerCase().contains(q) && !meta.getDescription().toLowerCase().contains(q)
                && !(byOptions && q.length() > 1 && ComModuleSettingsRenderer.hasOption(meta.getId(), q))) {
                continue;
            }
            out.add(meta);
        }
        Collections.sort(out, new Comparator<ModuleMeta>() {
            @Override
            public int compare(ModuleMeta a, ModuleMeta b) {
                boolean fa = ComRuntime.isFavorite(a.getId());
                boolean fb = ComRuntime.isFavorite(b.getId());
                if (fa != fb) {
                    return fa ? -1 : 1;
                }
                return 0;
            }
        });
        return out;
    }

    private static void drawViewDotsIcon(float cx, float cy, boolean compact, int argb) {
        ComGL.drawViewModeIcon(cx, cy, compact, argb);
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

    private static String truncateByWidth(String s, float maxPx, float size) {
        if (s == null || ComFont.medium().getWidth(s, size) <= maxPx) {
            return s == null ? "" : s;
        }
        String out = s;
        while (out.length() > 3 && ComFont.medium().getWidth(out + "..", size) > maxPx) {
            out = out.substring(0, out.length() - 1);
        }
        return out + "..";
    }

    private static float clamp(float v, float lo, float hi) {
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
        float btnNewProfY = btnEditHudY - 16.0f;
        float btnImportY = btnNewProfY - 15.0f;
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