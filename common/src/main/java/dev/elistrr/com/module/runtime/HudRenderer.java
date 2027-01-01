package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ComSettings;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.hud.HudElement;
import dev.elistrr.com.render.ClientAssets;
import dev.elistrr.com.render.ComGL;
import dev.elistrr.com.render.ComGuiState;
import dev.elistrr.com.render.PotionIcons;
import dev.elistrr.com.render.VanillaFont;

import java.util.ArrayList;
import java.util.List;

public final class HudRenderer {
    private static final ModuleSnapshots.ItemSlot[] ARMOR_EXAMPLE = {
        armorExample("Diamond Sword", "diamond_sword", 220, 1561),
        armorExample("Diamond Boots", "diamond_boots", 240, 429),
        armorExample("Diamond Leggings", "diamond_leggings", 60, 495),
        armorExample("Diamond Chestplate", "diamond_chestplate", 150, 528),
        armorExample("Diamond Helmet", "diamond_helmet", 40, 363)
    };
    private static final long NO_COLOR = Long.MIN_VALUE;
    private static final java.util.Map<String, Long> COLORS = new java.util.concurrent.ConcurrentHashMap<String, Long>();
    private static final CoordText[] COORDS = {new CoordText(), new CoordText(), new CoordText()};
    private static int shownFps = -1;
    private static String shownFpsText = "";

    private HudRenderer() {
    }

    public static void renderIngame(int scaledW, int scaledH, int displayW, int displayH, boolean hideGui, boolean debugInfoOpen) {
        if (hideGui) {
            return;
        }
        ModuleConfigs.CrosshairStyle crosshair = CrosshairRenderer.ingameStyle();

        ComSettings gs = ComRuntime.getProfiles().getActiveProfile().settings;
        if (debugInfoOpen && !gs.showHudInF3) {
            CrosshairRenderer.renderAlone(crosshair, scaledW, scaledH, displayW, displayH);
            return;
        }

        boolean drawFps = ComRuntime.isModuleEnabled("fps");
        boolean drawCps = ComRuntime.isModuleEnabled("cps");
        boolean drawTss = ComRuntime.isModuleEnabled("toggle_sneak_sprint") && ComRuntime.getModuleConfigs().toggleSprintSneak.hudEnabled;
        boolean drawArmor = ComRuntime.isModuleEnabled("armor_status") && (!ModuleSnapshots.chatOpen || ComRuntime.getModuleConfigs().armorStatus.showWhileTyping);
        boolean drawKeys = ComRuntime.isModuleEnabled("key_strokes");
        boolean drawCoords = ComRuntime.isModuleEnabled("coordinates") && (!ModuleSnapshots.chatOpen || ComRuntime.getModuleConfigs().coordinates.showWhileTyping);
        boolean drawDay = ComRuntime.isModuleEnabled("day_counter");
        boolean drawPotions = ComRuntime.isModuleEnabled("potion_effects")
            && (!ModuleSnapshots.chatOpen || ComRuntime.getModuleConfigs().potionEffects.showWhileTyping)
            && (!ModuleSnapshots.inventoryOpen || ComRuntime.getModuleConfigs().potionEffects.showInInventory);
        boolean drawDir = ComRuntime.isModuleEnabled("direction_hud")
            && (!ModuleSnapshots.tabListOpen || ComRuntime.getModuleConfigs().directionHud.showWithTab);
        boolean drawPing = ComRuntime.isModuleEnabled("ping") && ComRuntime.getModuleConfigs().ping.pingHud;
        boolean drawItemCounter = ComRuntime.isModuleEnabled("item_counter");
        boolean drawPotionCounter = ComRuntime.isModuleEnabled("potion_counter");
        boolean drawClock = ComRuntime.isModuleEnabled("clock");
        boolean drawMemory = ComRuntime.isModuleEnabled("memory_usage");
        boolean drawCombo = ComRuntime.isModuleEnabled("combo_counter");
        boolean drawReach = ComRuntime.isModuleEnabled("reach_display") && !ComboReachState.shouldHideReach(false);
        boolean drawServerAddr = ComRuntime.isModuleEnabled("server_address");
        boolean drawSaturationHud = ComRuntime.isModuleEnabled("saturation") && ComRuntime.getModuleConfigs().saturation.saturationHud;
        boolean drawBossBar = BossBarState.isEnabled() && BossBarState.active;
        boolean drawActionBar = ActionBarState.isEnabled() && ActionBarState.timeLeft > 0 && !ActionBarState.currentText.isEmpty();
        boolean drawF3Display = F3DisplayState.isEnabled() && debugInfoOpen;
        boolean drawTitles = ComRuntime.isModuleEnabled("titles")
            && ModuleSnapshots.activeTitleAlpha > 0.02f
            && ((!ModuleSnapshots.activeTitle.isEmpty() && ComRuntime.getModuleConfigs().titles.showTitle)
                || (!ModuleSnapshots.activeSubtitle.isEmpty() && ComRuntime.getModuleConfigs().titles.showSubtitle));
        boolean drawBreak = ModuleSnapshots.breakAlertUntilMs > System.currentTimeMillis() && !ModuleSnapshots.breakAlertActiveText.isEmpty();
        boolean drawSbNotice = ModuleSnapshots.scoreboardNoticeUntilMs > System.currentTimeMillis() && !ModuleSnapshots.scoreboardNoticeText.isEmpty();
        boolean drawWpErr = WaypointManager.lastErrorUntilMs > System.currentTimeMillis() && !WaypointManager.lastError.isEmpty();

        boolean drawChatExtras = ChatState.isEnabled();
        boolean drawNotifs = ComNotifications.hasActive();
        if (!drawFps && !drawCps && !drawTss && !drawArmor && !drawKeys && !drawCoords && !drawDay
            && !drawPotions && !drawDir && !drawPing && !drawItemCounter && !drawPotionCounter
            && !drawClock && !drawMemory && !drawCombo && !drawReach && !drawServerAddr && !drawSaturationHud && !drawBossBar
            && !drawActionBar && !drawF3Display
            && !drawTitles && !drawBreak && !drawSbNotice && !drawWpErr && !drawChatExtras && !drawNotifs) {
            CrosshairRenderer.renderAlone(crosshair, scaledW, scaledH, displayW, displayH);
            return;
        }

        ComGL.beginOverlayF(scaledW, scaledH, displayW, displayH);
        try {
            if (crosshair != null) {
                CrosshairRenderer.renderStyle(crosshair, scaledW * 0.5f, scaledH * 0.5f, 1.0f, true);
            }
            if (drawFps) {
                HudElement el = findElement("fps");
                if (el != null) renderFps(el, scaledW, scaledH, false);
            }
            if (drawCps) {
                HudElement el = findElement("cps");
                if (el != null) renderCps(el, scaledW, scaledH, false);
            }
            if (drawTss) {
                HudElement el = findElement("toggle_sneak_sprint");
                if (el != null) renderToggleSprintSneak(el, scaledW, scaledH, false);
            }
            if (drawArmor) {
                HudElement el = findElement("armor_status");
                if (el != null) renderArmorStatus(el, scaledW, scaledH, false);
            }
            if (drawKeys) {
                HudElement el = findElement("key_strokes");
                if (el != null) renderKeyStrokes(el, scaledW, scaledH, false);
            }
            if (drawCoords) {
                HudElement el = findElement("coordinates");
                if (el != null) renderCoordinates(el, scaledW, scaledH, false);
            }
            if (drawDay) {
                HudElement el = findElement("day_counter");
                if (el != null) renderDayCounter(el, scaledW, scaledH, false);
            }
            if (drawPotions) {
                HudElement el = findElement("potion_effects");
                if (el != null) renderPotionEffects(el, scaledW, scaledH, false);
            }
            if (drawDir) {
                HudElement el = findElement("direction_hud");
                if (el != null) renderDirectionHud(el, scaledW, scaledH, false);
            }
            if (drawTitles) {
                HudElement el = findElement("titles");
                if (el != null) renderTitles(el, scaledW, scaledH, false);
            }
            if (drawPing) {
                HudElement el = findElement("ping");
                if (el != null) renderPing(el, scaledW, scaledH, false);
            }
            if (drawItemCounter) {
                HudElement el = findElement("item_counter");
                if (el != null) renderItemCounter(el, scaledW, scaledH, false);
            }
            if (drawPotionCounter) {
                HudElement el = findElement("potion_counter");
                if (el != null) renderPotionCounter(el, scaledW, scaledH, false);
            }
            if (drawClock) {
                HudElement el = findElement("clock");
                if (el != null) renderClock(el, scaledW, scaledH, false);
            }
            if (drawMemory) {
                HudElement el = findElement("memory_usage");
                if (el != null) renderMemoryUsage(el, scaledW, scaledH, false);
            }
            if (drawCombo) {
                HudElement el = findElement("combo_counter");
                if (el != null) renderComboCounter(el, scaledW, scaledH, false);
            }
            if (drawReach) {
                HudElement el = findElement("reach_display");
                if (el != null) renderReachDisplay(el, scaledW, scaledH, false);
            }
            if (drawServerAddr) {
                HudElement el = findElement("server_address");
                if (el != null) renderServerAddress(el, scaledW, scaledH, false);
            }
            if (drawSaturationHud) {
                HudElement el = findElement("saturation");
                if (el != null) renderSaturationHud(el, scaledW, scaledH, false);
            }
            if (drawBossBar) {
                HudElement el = findElement("boss_bar");
                if (el != null) renderBossBar(el, scaledW, scaledH, false);
            }
            if (drawActionBar) {
                HudElement el = findElement("action_bar");
                if (el != null) renderActionBar(el, scaledW, scaledH, false);
            }
            if (drawF3Display) {
                HudElement el = findElement("f3_display");
                if (el != null) renderF3Display(el, scaledW, scaledH, false);
            }
            if (drawChatExtras) {
                ChatExtras.renderOverlays(scaledW, scaledH, ModuleSnapshots.chatOpen);
            }
            if (drawNotifs) {
                ComNotifications.render(scaledW, scaledH);
            }
            if (drawBreak) {
                ModuleConfigs.ArmorStatusConfig ac = ComRuntime.getModuleConfigs().armorStatus;
                int col = parseArgb(ac.breakAlertColor, 0xFFFFFF55);
                float bs = 1.35f * ac.breakAlertScale;
                drawText(ModuleSnapshots.breakAlertActiveText, scaledW * 0.5f - VanillaFont.getWidth(ModuleSnapshots.breakAlertActiveText, bs) * 0.5f, scaledH * 0.38f, bs, col, true);
            }
            if (drawSbNotice) {
                float bs = 1.0f;
                drawText(ModuleSnapshots.scoreboardNoticeText, scaledW * 0.5f - VanillaFont.getWidth(ModuleSnapshots.scoreboardNoticeText, bs) * 0.5f, scaledH * 0.86f, bs, 0xFFFFFFFF, true);
            }
            if (drawWpErr) {
                float bs = 0.95f;
                String msg = WaypointManager.lastError;
                float mw = VanillaFont.getWidth(msg, bs);
                float mx = scaledW * 0.5f - mw * 0.5f;
                float my = scaledH * 0.82f;
                ComGL.drawRect(mx - 4.0f, my - 2.0f, mw + 8.0f, VanillaFont.getLineHeight(bs) + 4.0f, 0xA0141418);
                drawText(msg, mx, my, bs, 0xFFFF6666, true);
            }
        } finally {
            ComGL.endOverlay();
        }
    }

    public static boolean renderEditorPreview(HudElement el, int scaledW, int scaledH) {
        String id = el.getModuleId();
        if ("fps".equals(id)) {
            renderFps(el, scaledW, scaledH, true);
            return true;
        }
        if ("cps".equals(id)) {
            renderCps(el, scaledW, scaledH, true);
            return true;
        }
        if ("toggle_sneak_sprint".equals(id)) {
            renderToggleSprintSneak(el, scaledW, scaledH, true);
            return true;
        }
        if ("armor_status".equals(id)) {
            renderArmorStatus(el, scaledW, scaledH, true);
            return true;
        }
        if ("key_strokes".equals(id)) {
            renderKeyStrokes(el, scaledW, scaledH, true);
            return true;
        }
        if ("coordinates".equals(id)) {
            renderCoordinates(el, scaledW, scaledH, true);
            return true;
        }
        if ("day_counter".equals(id)) {
            renderDayCounter(el, scaledW, scaledH, true);
            return true;
        }
        if ("potion_effects".equals(id)) {
            renderPotionEffects(el, scaledW, scaledH, true);
            return true;
        }
        if ("direction_hud".equals(id)) {
            renderDirectionHud(el, scaledW, scaledH, true);
            return true;
        }
        if ("scoreboard".equals(id)) {
            renderScoreboardPreview(el, scaledW, scaledH);
            return true;
        }
        if ("titles".equals(id)) {
            if (ComRuntime.getModuleConfigs().titles.showInHudEditor) {
                renderTitles(el, scaledW, scaledH, true);
                return true;
            }
            return false;
        }
        if ("ping".equals(id)) {
            if (ComRuntime.getModuleConfigs().ping.pingHud) {
                renderPing(el, scaledW, scaledH, true);
                return true;
            }
            return false;
        }
        if ("item_counter".equals(id)) {
            renderItemCounter(el, scaledW, scaledH, true);
            return true;
        }
        if ("potion_counter".equals(id)) {
            renderPotionCounter(el, scaledW, scaledH, true);
            return true;
        }
        if ("tab_editor".equals(id)) {
            TabPreview.render(el, scaledW, scaledH);
            return true;
        }
        if ("clock".equals(id)) {
            renderClock(el, scaledW, scaledH, true);
            return true;
        }
        if ("memory_usage".equals(id)) {
            renderMemoryUsage(el, scaledW, scaledH, true);
            return true;
        }
        if ("combo_counter".equals(id)) {
            renderComboCounter(el, scaledW, scaledH, true);
            return true;
        }
        if ("reach_display".equals(id)) {
            renderReachDisplay(el, scaledW, scaledH, true);
            return true;
        }
        if ("server_address".equals(id)) {
            renderServerAddress(el, scaledW, scaledH, true);
            return true;
        }
        if ("saturation".equals(id)) {
            renderSaturationHud(el, scaledW, scaledH, true);
            return true;
        }
        if ("boss_bar".equals(id)) {
            renderBossBar(el, scaledW, scaledH, true);
            return true;
        }
        if ("action_bar".equals(id)) {
            renderActionBar(el, scaledW, scaledH, true);
            return true;
        }
        if ("f3_display".equals(id)) {
            renderF3Display(el, scaledW, scaledH, true);
            return true;
        }
        return false;
    }

    private static void renderFps(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.FpsConfig cfg = ComRuntime.getModuleConfigs().fps;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);
        int fpsVal = preview && ComRuntime.getCurrentFps() <= 0 ? 144 : ComRuntime.getCurrentFps();
        int wanted = fpsVal * 4 + (cfg.showFpsText ? 2 : 0) + (cfg.reverseOrder ? 1 : 0);
        if (wanted != shownFps) {
            shownFps = wanted;
            shownFpsText = cfg.showFpsText ? (cfg.reverseOrder ? ("FPS " + fpsVal) : (fpsVal + " FPS")) : String.valueOf(fpsVal);
        }
        String text = shownFpsText;
        drawStyledTextBox(el, st, text, null, null, null, scaledW, scaledH, false);
    }

    private static void renderCps(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.CpsConfig cfg = ComRuntime.getModuleConfigs().cps;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);
        int left = CpsTracker.getLeftCps();
        int right = CpsTracker.getRightCps();
        String leftPart = String.valueOf(left);
        String rightPart = cfg.rightClickCps ? String.valueOf(right) : null;
        String suffix = cfg.showCpsText ? "CPS" : "";
        String mainText;
        String sep = null;
        String tail = null;
        if (cfg.rightClickCps) {
            if (cfg.reverseText && !suffix.isEmpty()) {
                mainText = suffix + " " + leftPart;
                sep = " | ";
                tail = rightPart;
            } else {
                mainText = leftPart;
                sep = " | ";
                tail = rightPart + (suffix.isEmpty() ? "" : (" " + suffix));
            }
        } else {
            mainText = (cfg.reverseText && !suffix.isEmpty()) ? (suffix + " " + leftPart) : (leftPart + (suffix.isEmpty() ? "" : (" " + suffix)));
        }
        drawStyledTextBox(el, st, mainText, sep, tail, cfg.lineColor, scaledW, scaledH, false);
    }

    private static void renderToggleSprintSneak(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.ToggleSprintSneakConfig cfg = ComRuntime.getModuleConfigs().toggleSprintSneak;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);
        String inner = ToggleSprintSneakController.getHudText(preview);
        if (inner.isEmpty() && !preview) return;
        if (cfg.iconMode) {
            float s = st.scale;
            float iconBox = 14.0f * s;
            float boxW = st.showBackground && st.staticWidth ? st.bgWidth * s : iconBox + 6.0f * s;
            float boxH = st.showBackground && st.staticHeight ? st.bgHeight * s : iconBox;
            float x = el.getX(scaledW, boxW);
            float y = el.getY(scaledH, boxH);
            el.setRenderedBounds(x, y, boxW, boxH);
            drawBgAndBorder(x, y, boxW, boxH, st);
            ComGL.drawModuleIcon("toggle_sneak_sprint", x + boxW * 0.5f, y + boxH * 0.5f, 10.5f * s, parseArgb(st.textColor, 0xFFFFFFFF));
            return;
        }
        drawStyledTextBox(el, st, inner, null, null, null, scaledW, scaledH, false);
    }

    private static void renderDayCounter(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.DayCounterConfig cfg = ComRuntime.getModuleConfigs().dayCounter;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);
        int day = preview ? 1 : ModuleSnapshots.getDisplayDay();
        drawStyledTextBox(el, st, "Day " + day, null, null, null, scaledW, scaledH, false);
    }

    private static void renderCoordinates(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.CoordinatesConfig cfg = ComRuntime.getModuleConfigs().coordinates;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(cfg.scale);
        float s = cfg.scale;
        float lineH = VanillaFont.getLineHeight(s);

        List<String[]> parts = new ArrayList<String[]>();
        double xVal = preview ? 500.0 : ModuleSnapshots.posX;
        double yVal = preview ? 62.0 : ModuleSnapshots.posY;
        double zVal = preview ? 250.0 : ModuleSnapshots.posZ;
        float yaw = preview ? 180.0f : ModuleSnapshots.yaw;
        String biome = preview ? "Plains" : ModuleSnapshots.biomeName;
        String cStr = preview ? "12/84" : ModuleSnapshots.cRenderers;

        if (cfg.showX) parts.add(new String[]{cfg.xShowLabel ? "X: " : "", COORDS[0].get(xVal, cfg), cfg.xLabelColor, cfg.xTextColor});
        if (cfg.showY) parts.add(new String[]{cfg.yShowLabel ? "Y: " : "", COORDS[1].get(yVal, cfg), cfg.yLabelColor, cfg.yTextColor});
        if (cfg.showZ) parts.add(new String[]{cfg.zShowLabel ? "Z: " : "", COORDS[2].get(zVal, cfg), cfg.zLabelColor, cfg.zTextColor});
        if (cfg.showC) parts.add(new String[]{cfg.cShowLabel ? "C: " : "", cStr, cfg.cLabelColor, cfg.cTextColor});
        if (cfg.showDirection) {
            String dirVal = "";
            if (cfg.dirShowCardinal) dirVal += ModuleSnapshots.getCardinalDirection(yaw);
            if (cfg.dirShowMod) {
                String mx = ModuleSnapshots.getModX(yaw);
                String mz = ModuleSnapshots.getModZ(yaw);
                String mod = (mx.isEmpty() ? "" : (mx + "X")) + (!mx.isEmpty() && !mz.isEmpty() ? " " : "") + (mz.isEmpty() ? "" : (mz + "Z"));
                if (!mod.isEmpty()) dirVal += (dirVal.isEmpty() ? "" : " ") + "(" + mod + ")";
            }
            parts.add(new String[]{cfg.dirShowLabel ? "Facing: " : "", dirVal, cfg.dirLabelColor, cfg.dirTextColor});
        }
        if (cfg.showBiome) {
            String bCol = cfg.biomeUsePresetColors ? biomePresetColor(biome) : cfg.biomeTextColor;
            parts.add(new String[]{cfg.biomeShowLabel ? "Biome: " : "", biome, cfg.biomeLabelColor, bCol});
        }
        if (parts.isEmpty()) return;

        boolean vertical = "Vertical".equalsIgnoreCase(cfg.listMode);
        float pad = 4.0f * s;
        float rowStep = lineH + 2.5f * s;
        float totalW = 0.0f;
        float totalH = 0.0f;
        if (vertical) {
            for (int i = 0; i < parts.size(); i++) {
                float lw = VanillaFont.getWidth(parts.get(i)[0] + parts.get(i)[1], s);
                if (lw > totalW) totalW = lw;
            }
            totalW += pad * 2.0f;
            totalH = parts.size() * rowStep + pad;
        } else {
            String sep = "  ";
            float sepW = VanillaFont.getWidth(sep, s);
            for (int i = 0; i < parts.size(); i++) {
                totalW += VanillaFont.getWidth(parts.get(i)[0] + parts.get(i)[1], s);
                if (i < parts.size() - 1) totalW += sepW;
            }
            totalW += pad * 2.0f;
            totalH = lineH + pad * 1.6f;
        }

        float bx = el.getX(scaledW, totalW);
        float by = el.getY(scaledH, totalH);
        if (bx + totalW > scaledW) bx = Math.max(0.0f, scaledW - totalW);
        if (by + totalH > scaledH) by = Math.max(0.0f, scaledH - totalH);
        el.setRenderedBounds(bx, by, totalW, totalH);

        if (st.showBackground) {
            drawBgAndBorder(bx, by, totalW, totalH, st);
        }

        float cx = bx + pad;
        float cy = by + pad * 0.7f;
        float rowGapExtra = cfg.moveIndividually ? (3.0f * s) : 0.0f;
        for (int i = 0; i < parts.size(); i++) {
            String[] p = parts.get(i);
            int lCol = parseArgb(p[2], 0xFFFFFFFF);
            int tCol = parseArgb(p[3], 0xFFFFFFFF);
            if (!p[0].isEmpty()) {
                drawText(p[0], cx, cy, s, lCol, cfg.textShadow);
            }
            float lw = p[0].isEmpty() ? 0.0f : VanillaFont.getWidth(p[0], s);
            if (cfg.dirShowMod && "Facing: ".equals(p[0]) || (cfg.showDirection && i == parts.size() - (cfg.showBiome ? 2 : 1) && cfg.dirShowMod)) {
                String mxStr = ModuleSnapshots.getModX(yaw);
                String mzStr = ModuleSnapshots.getModZ(yaw);
                String baseDir = cfg.dirShowCardinal ? ModuleSnapshots.getCardinalDirection(yaw) : "";
                float fx = cx + lw;
                if (!baseDir.isEmpty()) {
                    drawText(baseDir, fx, cy, s, tCol, cfg.textShadow);
                    fx += VanillaFont.getWidth(baseDir, s);
                }
                if (!mxStr.isEmpty() || !mzStr.isEmpty()) {
                    String open = (baseDir.isEmpty() ? "" : " ") + "(";
                    drawText(open, fx, cy, s, tCol, cfg.textShadow);
                    fx += VanillaFont.getWidth(open, s);
                    if (!mxStr.isEmpty()) {
                        String xSeg = mxStr + "X";
                        drawText(xSeg, fx, cy, s, parseArgb(cfg.dirModColorX, tCol), cfg.textShadow);
                        fx += VanillaFont.getWidth(xSeg, s);
                    }
                    if (!mxStr.isEmpty() && !mzStr.isEmpty()) {
                        drawText(" ", fx, cy, s, tCol, cfg.textShadow);
                        fx += VanillaFont.getWidth(" ", s);
                    }
                    if (!mzStr.isEmpty()) {
                        String zSeg = mzStr + "Z";
                        drawText(zSeg, fx, cy, s, parseArgb(cfg.dirModColorZ, tCol), cfg.textShadow);
                        fx += VanillaFont.getWidth(zSeg, s);
                    }
                    drawText(")", fx, cy, s, tCol, cfg.textShadow);
                }
            } else {
                drawText(p[1], cx + lw, cy, s, tCol, cfg.textShadow);
            }
            if (vertical) {
                cy += rowStep + rowGapExtra;
            } else {
                cx += lw + VanillaFont.getWidth(p[1] + (cfg.moveIndividually ? "    " : "  "), s);
            }
        }
    }

    private static final class CoordText {
        private long value = Long.MIN_VALUE;
        private int places = -1;
        private String text = "";

        String get(double v, ModuleConfigs.CoordinatesConfig cfg) {
            int wanted = cfg.decimalCoords ? cfg.decimalPlaces : 0;
            long rounded = cfg.decimalCoords ? Math.round(v * Math.pow(10.0, wanted)) : (long) Math.floor(v);
            int mode = cfg.decimalCoords ? wanted : -2;
            if (rounded != value || mode != places) {
                value = rounded;
                places = mode;
                text = cfg.decimalCoords ? String.format(java.util.Locale.ROOT, "%." + wanted + "f", Double.valueOf(v)) : String.valueOf(rounded);
            }
            return text;
        }
    }

    private static String biomePresetColor(String biome) {
        if (biome == null) return "#ffffffff";
        String b = biome.toLowerCase();
        if (b.contains("desert") || b.contains("mesa")) return "#ffe8c668";
        if (b.contains("hell") || b.contains("nether")) return "#ffff5555";
        if (b.contains("end") || b.contains("sky")) return "#ffb599ff";
        if (b.contains("ocean") || b.contains("river")) return "#ff55aaff";
        if (b.contains("ice") || b.contains("snow") || b.contains("taiga")) return "#ffaeeeff";
        return "#ff7ce06e";
    }

    private static void renderKeyStrokes(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.KeyStrokesConfig cfg = ComRuntime.getModuleConfigs().keyStrokes;
        float s = cfg.scale;
        el.setScale(s);
        float box = cfg.boxSize * s;
        float gap = 2.0f * s;
        float totalW = box * 3.0f + gap * 2.0f;
        float x = el.getX(scaledW, totalW);
        float y = el.getY(scaledH);
        float cy = y;

        boolean arrows = cfg.replaceNamesWithArrows;
        String lw = arrows ? "\u0001U" : ModuleSnapshots.labelW;
        String la = arrows ? "\u0001L" : ModuleSnapshots.labelA;
        String ls = arrows ? "\u0001D" : ModuleSnapshots.labelS;
        String ld = arrows ? "\u0001R" : ModuleSnapshots.labelD;

        boolean ind = "Individual".equalsIgnoreCase(cfg.mode);
        boolean showW = !ind || cfg.indForward;
        boolean showA = !ind || cfg.indLeft;
        boolean showS = !ind || cfg.indBack;
        boolean showD = !ind || cfg.indRight;
        boolean showLmb = !ind || cfg.indAttack;
        boolean showRmb = !ind || cfg.indUse;
        boolean showSp = cfg.showSpaceBar && (!ind || cfg.indJump);
        boolean showMt = cfg.showMouseTracker && (!ind || cfg.indMouseTracker);

        if (cfg.showMovementKeys && (showW || showA || showS || showD)) {
            float pW = easeKeyFade(cfg, preview ? 0.0f : (cfg.animate ? ModuleSnapshots.keyFade[0] : (ModuleSnapshots.keyW ? 1.0f : 0.0f)));
            float pA = easeKeyFade(cfg, preview ? 0.0f : (cfg.animate ? ModuleSnapshots.keyFade[1] : (ModuleSnapshots.keyA ? 1.0f : 0.0f)));
            float pS = easeKeyFade(cfg, preview ? 0.0f : (cfg.animate ? ModuleSnapshots.keyFade[2] : (ModuleSnapshots.keyS ? 1.0f : 0.0f)));
            float pD = easeKeyFade(cfg, preview ? 0.0f : (cfg.animate ? ModuleSnapshots.keyFade[3] : (ModuleSnapshots.keyD ? 1.0f : 0.0f)));
            if (showW) drawKeyBox(cfg, x + box + gap, cy, box, box, lw, null, pW, s);
            if (showW) cy += box + gap;
            if (showA || showS || showD) {
                if (showA) drawKeyBox(cfg, x, cy, box, box, la, null, pA, s);
                if (showS) drawKeyBox(cfg, x + box + gap, cy, box, box, ls, null, pS, s);
                if (showD) drawKeyBox(cfg, x + (box + gap) * 2.0f, cy, box, box, ld, null, pD, s);
                cy += box + gap;
            }
        }
        if (cfg.showClicks && (showLmb || showRmb)) {
            float btnW = (showLmb && showRmb) ? ((totalW - gap) * 0.5f) : totalW;
            float btnH = box * 0.92f;
            int lCps = CpsTracker.getLeftCps();
            int rCps = CpsTracker.getRightCps();
            String lSub = cfg.showLmbCps ? (lCps + " CPS") : null;
            String rSub = cfg.showRmbCps ? (rCps + " CPS") : null;
            String lLbl = cfg.showClickCountsOnly ? (lCps + " CPS") : "LMB";
            String rLbl = cfg.showClickCountsOnly ? (rCps + " CPS") : "RMB";
            if (cfg.showClickCountsOnly) {
                lSub = null;
                rSub = null;
            }
            float pL = easeKeyFade(cfg, cfg.animate ? ModuleSnapshots.keyFade[5] : (ModuleSnapshots.keyLmb ? 1.0f : 0.0f));
            float pR = easeKeyFade(cfg, cfg.animate ? ModuleSnapshots.keyFade[6] : (ModuleSnapshots.keyRmb ? 1.0f : 0.0f));
            if (showLmb) drawKeyBox(cfg, x, cy, btnW, btnH, lLbl, lSub, pL, s);
            if (showRmb) drawKeyBox(cfg, showLmb ? (x + btnW + gap) : x, cy, btnW, btnH, rLbl, rSub, pR, s);
            cy += btnH + gap;
        }
        if (showSp) {
            float sbH = Math.max(8.0f * s, 10.0f * s * cfg.spacebarThickness);
            float pSp = easeKeyFade(cfg, preview ? 0.0f : (cfg.animate ? ModuleSnapshots.keyFade[4] : (ModuleSnapshots.keySpace ? 1.0f : 0.0f)));
            drawKeyBox(cfg, x, cy, totalW, sbH, null, null, pSp, s);
            int fg = lerpArgb(parseArgb(cfg.textColor, 0xFFFFFFFF), parseArgb(cfg.textColorPressed, 0xFF000000), cfg.animateColor ? pSp : (pSp > 0.5f ? 1.0f : 0.0f));
            float barW = totalW * 0.56f;
            float barH = Math.max(1.2f, 1.4f * s);
            ComGL.drawRect(x + (totalW - barW) * 0.5f, cy + (sbH - barH) * 0.5f, barW, barH, fg);
            cy += sbH + gap;
        }
        if (showMt) {
            float th;
            if ("Full".equalsIgnoreCase(cfg.mouseTrackerStyle)) {
                th = totalW;
            } else if ("Half".equalsIgnoreCase(cfg.mouseTrackerStyle)) {
                th = totalW * 0.5f;
            } else {
                th = box * 1.1f;
            }
            float r = cfg.roundedCorners ? 2.5f * s : 0.0f;
            int bg = parseArgb(cfg.bgColor, 0x6F000000);
            ComGL.drawRoundedRect(x, cy, totalW, th, r, bg);
            if (cfg.border && cfg.borderThickness > 0.01f) {
                ComGL.drawRoundedOutline(x, cy, totalW, th, r, cfg.borderThickness * s, parseArgb(cfg.borderColor, 0xFFFFFFFF));
            }
            float mcx = x + totalW * 0.5f;
            float mcy = cy + th * 0.5f;
            ComGL.drawRect(mcx - 0.35f, cy + 2.0f, 0.7f, th - 4.0f, 0x26FFFFFF);
            ComGL.drawRect(x + 2.0f, mcy - 0.35f, totalW - 4.0f, 0.7f, 0x26FFFFFF);
            float maxOx = totalW * 0.5f - 4.0f * s;
            float maxOy = th * 0.5f - 4.0f * s;
            float dx = preview ? 5.0f * s : (ModuleSnapshots.mouseDotX / 14.0f) * maxOx;
            float dy = preview ? -3.0f * s : (ModuleSnapshots.mouseDotY / 14.0f) * maxOy;
            float dotS = Math.max(2.0f, 3.2f * cfg.mouseTrackerDotSize * s);
            ComGL.drawRoundedRect(mcx + dx - dotS * 0.5f, mcy + dy - dotS * 0.5f, dotS, dotS, dotS * 0.5f, parseArgb(cfg.mouseTrackerColor, 0xFFFFFFFF));
            cy += th + gap;
        }
        float totalH = Math.max(box, cy - y - gap);
        el.setRenderedBounds(x, y, totalW, totalH);
    }

    private static float easeKeyFade(ModuleConfigs.KeyStrokesConfig cfg, float raw) {
        if (!cfg.animate) return raw > 0.5f ? 1.0f : 0.0f;
        float t = Math.max(0.0f, Math.min(1.0f, raw));
        String fn = cfg.timingFunction == null ? "Linear" : cfg.timingFunction;
        if ("Ease In".equalsIgnoreCase(fn)) return t * t;
        if ("Ease Out".equalsIgnoreCase(fn)) return 1.0f - (1.0f - t) * (1.0f - t);
        if ("Ease In Out".equalsIgnoreCase(fn)) return t < 0.5f ? 2.0f * t * t : 1.0f - (float) Math.pow(-2.0f * t + 2.0f, 2.0) * 0.5f;
        return t;
    }

    private static void drawKeyBox(ModuleConfigs.KeyStrokesConfig cfg, float x, float y, float w, float h, String main, String sub, float pressFade, float s) {
        int bgOff = parseArgb(cfg.bgColor, 0x6F000000);
        int bgOn = parseArgb(cfg.bgColorPressed, 0x6FFFFFFF);
        int fgOff = parseArgb(cfg.textColor, 0xFFFFFFFF);
        int fgOn = parseArgb(cfg.textColorPressed, 0xFF000000);
        float colT = cfg.animateColor ? pressFade : (pressFade > 0.5f ? 1.0f : 0.0f);
        int bg = lerpArgb(bgOff, bgOn, colT);
        int fg = lerpArgb(fgOff, fgOn, colT);
        float r = cfg.roundedCorners ? 2.5f * s : 0.0f;
        if (cfg.animate && pressFade > 0.01f && "Ripple".equalsIgnoreCase(cfg.animationStyle)) {
            ComGL.drawRoundedRect(x, y, w, h, r, bgOff);
            float rad = Math.max(w, h) * 0.5f * pressFade;
            ComGL.drawRoundedRect(x + w * 0.5f - rad, y + h * 0.5f - rad, rad * 2.0f, rad * 2.0f, rad, bgOn);
        } else if (cfg.animate && pressFade > 0.01f && "Slide".equalsIgnoreCase(cfg.animationStyle)) {
            ComGL.drawRoundedRect(x, y, w, h, r, bgOff);
            ComGL.drawRoundedRect(x, y + h * (1.0f - pressFade), w, h * pressFade, r, bgOn);
        } else if (cfg.animate && pressFade > 0.01f && "Stacked".equalsIgnoreCase(cfg.animationType)) {
            ComGL.drawRoundedRect(x, y, w, h, r, bgOff);
            float fillH = h * pressFade;
            ComGL.drawRoundedRect(x, y + (h - fillH), w, fillH, r, bgOn);
            float pulseA = Math.min(1.0f, pressFade * 0.8f);
            ComGL.drawRect(x, y, w, Math.max(1.0f, 1.2f * s), ((Math.round(pulseA * 180.0f)) << 24) | (fgOn & 0x00FFFFFF));
        } else if (cfg.animate && pressFade > 0.01f && "Replace".equalsIgnoreCase(cfg.animationType)) {
            float inset = (1.0f - pressFade) * 1.6f * s;
            ComGL.drawRoundedRect(x, y, w, h, r, bgOff);
            ComGL.drawRoundedRect(x + inset, y + inset, Math.max(1.0f, w - inset * 2.0f), Math.max(1.0f, h - inset * 2.0f), r, lerpArgb(bgOff, bgOn, colT));
        } else {
            ComGL.drawRoundedRect(x, y, w, h, r, bg);
        }
        if (cfg.border && cfg.borderThickness > 0.01f) {
            ComGL.drawRoundedOutline(x, y, w, h, r, cfg.borderThickness * s, parseArgb(cfg.borderColor, 0xFFFFFFFF));
        }
        if (main == null || main.isEmpty()) {
            return;
        }
        if (main.length() == 2 && main.charAt(0) == '\u0001') {
            drawKeyArrow(x + w * 0.5f, y + h * 0.5f, main.charAt(1), Math.min(w, h) * 0.2f, fg);
            return;
        }
        float mainScale = 0.92f * s;
        float mainH = VanillaFont.getLineHeight(mainScale);
        float ySlide = (cfg.animate && "Replace".equalsIgnoreCase(cfg.animationType)) ? (-pressFade * 0.8f * s) : 0.0f;
        if (sub != null && !sub.isEmpty()) {
            float subScale = 0.62f * s;
            drawText(main, x + (w - VanillaFont.getWidth(main, mainScale)) * 0.5f, y + h * 0.5f - mainH * 0.85f + ySlide, mainScale, fg, cfg.textShadow);
            drawText(sub, x + (w - VanillaFont.getWidth(sub, subScale)) * 0.5f, y + h * 0.5f + 0.8f * s + ySlide, subScale, fg, cfg.textShadow);
        } else {
            drawText(main, x + (w - VanillaFont.getWidth(main, mainScale)) * 0.5f, y + (h - mainH) * 0.5f + ySlide, mainScale, fg, cfg.textShadow);
        }
    }

    private static void drawKeyArrow(float cx, float cy, char dir, float r, int argb) {
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
        ComGL.color(argb);
        org.lwjgl.opengl.GL11.glBegin(org.lwjgl.opengl.GL11.GL_TRIANGLES);
        if (dir == 'U') {
            org.lwjgl.opengl.GL11.glVertex2f(cx, cy - r * 0.8f);
            org.lwjgl.opengl.GL11.glVertex2f(cx - r, cy + r * 0.7f);
            org.lwjgl.opengl.GL11.glVertex2f(cx + r, cy + r * 0.7f);
        } else if (dir == 'D') {
            org.lwjgl.opengl.GL11.glVertex2f(cx - r, cy - r * 0.7f);
            org.lwjgl.opengl.GL11.glVertex2f(cx, cy + r * 0.8f);
            org.lwjgl.opengl.GL11.glVertex2f(cx + r, cy - r * 0.7f);
        } else if (dir == 'L') {
            org.lwjgl.opengl.GL11.glVertex2f(cx - r * 0.8f, cy);
            org.lwjgl.opengl.GL11.glVertex2f(cx + r * 0.7f, cy + r);
            org.lwjgl.opengl.GL11.glVertex2f(cx + r * 0.7f, cy - r);
        } else {
            org.lwjgl.opengl.GL11.glVertex2f(cx + r * 0.8f, cy);
            org.lwjgl.opengl.GL11.glVertex2f(cx - r * 0.7f, cy - r);
            org.lwjgl.opengl.GL11.glVertex2f(cx - r * 0.7f, cy + r);
        }
        org.lwjgl.opengl.GL11.glEnd();
    }

    private static void renderArmorStatus(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.ArmorStatusConfig cfg = ComRuntime.getModuleConfigs().armorStatus;
        float s = cfg.scale;
        el.setScale(s);
        List<ModuleSnapshots.ItemSlot> slots = armorSlots(cfg, preview);
        boolean showProtection = cfg.protection && (!cfg.onlyShowInInventory || ModuleSnapshots.inventoryOpen || preview);
        if (slots.isEmpty() && !showProtection) {
            return;
        }

        float iconS = 16.0f * s;
        float textH = VanillaFont.getLineHeight(s);
        float labelW = 0.0f;
        for (ModuleSnapshots.ItemSlot slot : slots) {
            labelW = Math.max(labelW, VanillaFont.getWidth(armorLabel(slot, cfg), s));
        }
        String pos = cfg.vanillaMode ? "Right" : cfg.damagePosition;
        boolean stacked = "Top".equalsIgnoreCase(pos) || "Bottom".equalsIgnoreCase(pos);
        boolean horiz = !cfg.vanillaMode && "Horizontal".equalsIgnoreCase(cfg.listMode);
        float labelGap = labelW <= 0.0f ? 0.0f : 3.0f * s;
        float cellW = stacked ? Math.max(iconS, labelW) : iconS + labelGap + labelW;
        float cellH = stacked && labelW > 0.0f ? iconS + textH + 1.5f * s : iconS;
        float gap = (horiz ? 6.0f : cfg.movePiecesIndividually ? 5.0f : stacked ? 4.0f : 2.0f) * s;
        int columns = horiz ? slots.size() : Math.min(1, slots.size());
        int lines = horiz ? Math.min(1, slots.size()) : slots.size();
        float listW = columns * (cellW + gap) - Math.min(1, columns) * gap;
        float listH = lines * (cellH + gap) - Math.min(1, lines) * gap;

        String protection = "Prot " + (preview ? 8 : ModuleSnapshots.protectionLevel);
        float protScale = 0.9f * cfg.protectionScale;
        float protTextH = VanillaFont.getLineHeight(protScale);
        float protW = showProtection ? VanillaFont.getWidth(protection, protScale) + 6.0f : 0.0f;
        float protH = showProtection ? protTextH + 6.0f : 0.0f;

        float w = Math.max(listW, protW);
        float h = listH + protH;
        float x = ComGL.snapPx(el.getX(scaledW, w));
        float y = ComGL.snapPx(el.getY(scaledH, h));
        el.setRenderedBounds(x, y, w, h);
        boolean labelLeft = "Left".equalsIgnoreCase(pos) || ("Auto".equalsIgnoreCase(pos) && x + w * 0.5f > scaledW * 0.5f);
        float listX = labelLeft ? x + w - listW : x;

        if (!cfg.vanillaMode && cfg.style.showBackground && !slots.isEmpty()) {
            drawBgAndBorder(listX - 3.0f * s, y - 3.0f * s, listW + 6.0f * s, listH + 6.0f * s, cfg.style);
        }
        if (cfg.armorBars) {
            int armorPts = preview ? 20 : Math.max(0, Math.min(20, ModuleSnapshots.totalArmor));
            float barY = y - 6.0f * s;
            float barW = 48.0f * s;
            float barX = labelLeft ? x + w - barW : x;
            ComGL.drawRect(barX, barY, barW, 3.5f * s, 0xAA000000);
            int barCol = cfg.smartArmorColors ? (armorPts >= 16 ? 0xFF55E5FF : (armorPts >= 10 ? 0xFFDDDDDD : 0xFFFFAA00)) : 0xFFDDDDDD;
            ComGL.drawRect(barX + 0.5f * s, barY + 0.5f * s, (barW - 1.0f * s) * (armorPts / 20.0f), 2.5f * s, barCol);
        }

        for (int i = 0; i < slots.size(); i++) {
            ModuleSnapshots.ItemSlot slot = slots.get(i);
            float cellX = listX + (horiz ? i * (cellW + gap) : 0.0f);
            float cellY = y + (horiz ? 0.0f : i * (cellH + gap));
            float ix = cellX;
            float iy = cellY;
            if (stacked) {
                ix = cellX + (cellW - iconS) * 0.5f;
                iy = "Top".equalsIgnoreCase(pos) ? cellY + cellH - iconS : cellY;
            } else if (labelLeft) {
                ix = cellX + cellW - iconS;
            }
            ix = ComGL.snapPx(ix);
            iy = ComGL.snapPx(iy);
            drawArmorItem(slot, cfg, ix, iy, s);

            String label = armorLabel(slot, cfg);
            if (label.isEmpty()) {
                continue;
            }
            float tw = VanillaFont.getWidth(label, s);
            float tx = labelLeft ? ix - labelGap - tw : ix + iconS + labelGap;
            float ty = iy + (iconS - textH) * 0.5f;
            if (stacked) {
                tx = ix + (iconS - tw) * 0.5f;
                ty = "Top".equalsIgnoreCase(pos) ? cellY : iy + iconS + 1.5f * s;
            }
            boolean colored = !cfg.staticDamageColors && slot.maxDamage > 0;
            drawText(label, tx, ty, s, colored ? durabilityColor(cfg, durabilityLeft(slot) * 100.0f) : parseArgb(cfg.defaultDamageColor, 0xFFFFFFFF), cfg.textShadow);
        }

        if (showProtection) {
            float protX = labelLeft ? x + w - protW : x;
            float protY = y + listH + 2.0f;
            if (cfg.protectionBg) {
                ComGL.drawRect(protX, protY, protW, protTextH + 4.0f, 0x6F000000);
            }
            drawText(protection, protX + 3.0f, protY + 2.0f, protScale, parseArgb(cfg.protectionTextColor, 0xFFFFFFFF), cfg.protectionShadow);
        }
    }

    private static List<ModuleSnapshots.ItemSlot> armorSlots(ModuleConfigs.ArmorStatusConfig cfg, boolean preview) {
        boolean[] wanted = {cfg.showHeldItem, cfg.showBoots, cfg.showLeggings, cfg.showChestplate, cfg.showHelmet};
        List<ModuleSnapshots.ItemSlot> slots = new ArrayList<ModuleSnapshots.ItemSlot>();
        for (int i = 4; i >= 0; i--) {
            ModuleSnapshots.ItemSlot slot = preview ? ARMOR_EXAMPLE[i] : ModuleSnapshots.ARMOR_SLOTS[i];
            if (wanted[i] && slot.present) {
                slots.add(slot);
            }
        }
        return slots;
    }

    private static ModuleSnapshots.ItemSlot armorExample(String name, String icon, int damage, int maxDamage) {
        ModuleSnapshots.ItemSlot slot = new ModuleSnapshots.ItemSlot();
        slot.present = true;
        slot.name = name;
        slot.icon = "assets/minecraft/textures/items/" + icon + ".png";
        slot.count = 1;
        slot.damageable = true;
        slot.damage = damage;
        slot.maxDamage = maxDamage;
        return slot;
    }

    private static float durabilityLeft(ModuleSnapshots.ItemSlot slot) {
        return Math.max(0.0f, Math.min(1.0f, (slot.maxDamage - slot.damage) / (float) slot.maxDamage));
    }

    private static String armorLabel(ModuleSnapshots.ItemSlot slot, ModuleConfigs.ArmorStatusConfig cfg) {
        boolean held = slot == ModuleSnapshots.ARMOR_SLOTS[0] || slot == ARMOR_EXAMPLE[0];
        String label = "";
        if (!"None".equalsIgnoreCase(cfg.damageDisplayType) && slot.damageable && slot.maxDamage > 0
            && (!slot.unbreakable || !cfg.hideUnbreakableDamage) && (held ? cfg.showItemDamage : cfg.showArmorDamage)) {
            int left = Math.max(0, slot.maxDamage - slot.damage);
            if ("Percent".equalsIgnoreCase(cfg.damageDisplayType)) {
                label = Math.round(durabilityLeft(slot) * 100.0f) + "%";
            } else {
                label = cfg.showMaxDamage ? left + "/" + slot.maxDamage : String.valueOf(left);
            }
        }
        if (cfg.itemName && slot.name != null && !slot.name.isEmpty()) {
            return label.isEmpty() ? slot.name : slot.name + " " + label;
        }
        return label;
    }

    private static void drawArmorItem(ModuleSnapshots.ItemSlot slot, ModuleConfigs.ArmorStatusConfig cfg, float x, float y, float s) {
        float size = 16.0f * s;
        if (slot.nativeStack != null && ModuleSnapshots.itemIconDrawer != null) {
            ModuleSnapshots.itemIconDrawer.draw(slot.nativeStack, x, y, s, cfg.showGlint);
        } else if (slot.icon != null) {
            int texture = ClientAssets.texture(slot.icon);
            if (texture > 0) {
                ClientAssets.drawTexture(texture, x, y, size, size, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
            }
        }
        if (cfg.showDurabilityBar && slot.damageable && !slot.unbreakable && slot.maxDamage > 0 && slot.damage > 0) {
            float left = durabilityLeft(slot);
            if (cfg.lowDurabilityIndicator && left <= 0.15f && ((System.currentTimeMillis() / 250L) & 1L) == 0L) {
                ComGL.drawRoundedOutline(x - 0.5f * s, y - 0.5f * s, size + s, size + s, 1.5f * s, s, 0xCCFF3333);
            }
            float barX = ComGL.snapPx(x + 2.0f * s);
            float barY = ComGL.snapPx(y + 13.0f * s);
            ComGL.drawRect(barX, barY, 13.0f * s, 2.0f * s, 0xFF000000);
            ComGL.drawRect(barX, barY, 13.0f * s * left, s, durabilityColor(cfg, left * 100.0f));
        }
        if (cfg.itemCount && slot.count > 1) {
            String count = String.valueOf(slot.count);
            drawText(count, x + 17.0f * s - VanillaFont.getWidth(count, s), y + 9.0f * s, s, 0xFFFFFFFF, cfg.textShadow);
        }
    }

    private static int durabilityColor(ModuleConfigs.ArmorStatusConfig cfg, float pct) {
        if (pct >= 80.0f) return parseArgb(cfg.highDamageColor, 0xFF55FF55);
        if (pct >= 60.0f) return parseArgb(cfg.mediumDamageColor, 0xFFFFFF55);
        if (pct >= 40.0f) return parseArgb(cfg.mediumLowDamageColor, 0xFFFFAA00);
        if (pct >= 20.0f) return parseArgb(cfg.lowDamageColor, 0xFFFF5555);
        return parseArgb(cfg.lowestDamageColor, 0xFFAA0000);
    }

    private static void drawStyledTextBox(HudElement el, ModuleConfigs.HudStyleConfig st, String mainText, String sep, String tail, String sepColorHex, int scaledW, int scaledH, boolean forceBg) {
        float s = st.scale;
        float fontH = VanillaFont.getLineHeight(s);
        String openBr = st.showBrackets ? "[" : "";
        String closeBr = st.showBrackets ? "]" : "";
        float openW = openBr.isEmpty() ? 0.0f : VanillaFont.getWidth(openBr, s);
        float mainW = VanillaFont.getWidth(mainText, s);
        float sepW = sep == null ? 0.0f : VanillaFont.getWidth(sep, s);
        float tailW = tail == null ? 0.0f : VanillaFont.getWidth(tail, s);
        float closeW = closeBr.isEmpty() ? 0.0f : VanillaFont.getWidth(closeBr, s);
        float textW = openW + mainW + sepW + tailW + closeW;
        float padX = 4.0f * s;
        float padY = 3.0f * s;
        float autoW = textW + padX * 2.0f;
        float autoH = fontH + padY * 2.0f;
        boolean drawBg = st.showBackground || forceBg;
        float boxW = (drawBg && st.staticWidth) ? Math.max(autoW, st.bgWidth * s) : autoW;
        float boxH = (drawBg && st.staticHeight) ? Math.max(autoH, st.bgHeight * s) : autoH;
        float x = el.getX(scaledW, boxW);
        float y = el.getY(scaledH, boxH);
        if (x + boxW > scaledW) x = Math.max(0.0f, scaledW - boxW);
        if (y + boxH > scaledH) y = Math.max(0.0f, scaledH - boxH);
        el.setRenderedBounds(x, y, boxW, boxH);
        if (drawBg) drawBgAndBorder(x, y, boxW, boxH, st);
        float tx = x + (boxW - textW) * 0.5f;
        float ty = y + (boxH - fontH) * 0.5f;
        int textCol = parseArgb(st.textColor, 0xFFFFFFFF);
        int bracketCol = parseArgb(st.bracketColor, textCol);
        int sepCol = sepColorHex == null ? textCol : parseArgb(sepColorHex, textCol);
        float cx = tx;
        if (!openBr.isEmpty()) { drawText(openBr, cx, ty, s, bracketCol, st.textShadow); cx += openW; }
        drawText(mainText, cx, ty, s, textCol, st.textShadow); cx += mainW;
        if (sep != null) { drawText(sep, cx, ty, s, sepCol, st.textShadow); cx += sepW; }
        if (tail != null) { drawText(tail, cx, ty, s, textCol, st.textShadow); cx += tailW; }
        if (!closeBr.isEmpty()) drawText(closeBr, cx, ty, s, bracketCol, st.textShadow);
    }

    private static void drawBgAndBorder(float x, float y, float w, float h, ModuleConfigs.HudStyleConfig st) {
        float r = st.roundedCorners ? 3.0f * st.scale : 0.0f;
        int bgCol = parseArgb(st.bgColor, 0x6F000000);
        float tl = r;
        float tr = r;
        float br = r;
        float bl = r;
        if (r > 0.1f && ComRuntime.getProfiles().getActiveProfile().settings.squareConnectedHudCorners) {
            tl = touchesOtherHud(x, y, x, y, w, h) ? 0.0f : r;
            tr = touchesOtherHud(x + w, y, x, y, w, h) ? 0.0f : r;
            br = touchesOtherHud(x + w, y + h, x, y, w, h) ? 0.0f : r;
            bl = touchesOtherHud(x, y + h, x, y, w, h) ? 0.0f : r;
        }
        if (r > 0.1f) ComGL.drawRoundedRectCorners(x, y, w, h, tl, tr, br, bl, bgCol);
        else ComGL.drawRect(x, y, w, h, bgCol);
        if (st.border && st.borderThickness > 0.01f) {
            ComGL.drawRoundedOutlineCorners(x, y, w, h, tl, tr, br, bl, st.borderThickness * st.scale, parseArgb(st.borderColor, 0x9F000000));
        }
    }

    private static boolean touchesOtherHud(float px, float py, float x, float y, float w, float h) {
        List<HudElement> all = ComRuntime.getHud().getAll();
        for (int i = 0; i < all.size(); i++) {
            HudElement el = all.get(i);
            if (!el.wasRenderedRecently() || !ComRuntime.isModuleEnabled(el.getModuleId())) {
                continue;
            }
            float ex = el.getRenderX(0) - 0.75f;
            float ey = el.getRenderY(0) - 0.75f;
            float ex2 = ex + el.getRenderW() + 1.5f;
            float ey2 = ey + el.getRenderH() + 1.5f;
            if (px < ex || px > ex2 || py < ey || py > ey2) {
                continue;
            }
            if (x + 1.5f >= ex && y + 1.5f >= ey && x + w - 1.5f <= ex2 && y + h - 1.5f <= ey2) {
                continue;
            }
            return true;
        }
        return false;
    }

    private static void drawText(String s, float x, float y, float scale, int argb, boolean shadow) {
        VanillaFont.drawString(s, x, y, scale, argb, shadow);
    }

    private static int lerpArgb(int a, int b, float t) {
        t = Math.max(0.0f, Math.min(1.0f, t));
        int aa = (a >>> 24) & 0xFF, ar = (a >>> 16) & 0xFF, ag = (a >>> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF, br = (b >>> 16) & 0xFF, bg = (b >>> 8) & 0xFF, bb = b & 0xFF;
        int oa = Math.round(aa + (ba - aa) * t);
        int or = Math.round(ar + (br - ar) * t);
        int og = Math.round(ag + (bg - ag) * t);
        int ob = Math.round(ab + (bb - ab) * t);
        return (oa << 24) | (or << 16) | (og << 8) | ob;
    }

    public static HudElement findElement(String id) {
        return ComRuntime.getHud().get(id);
    }

    public static int parseArgb(String raw, int fallback) {
        if (raw == null) return fallback;
        Long known = COLORS.get(raw);
        if (known == null) {
            if (COLORS.size() >= 2048) {
                COLORS.clear();
            }
            known = Long.valueOf(readArgb(raw));
            COLORS.put(raw, known);
        }
        return known.longValue() == NO_COLOR ? fallback : (int) known.longValue();
    }

    private static long readArgb(String raw) {
        String s = raw.trim();
        if (s.startsWith("#")) s = s.substring(1);
        try {
            if (s.length() == 6) return 0xFF000000L | Long.parseLong(s, 16);
            if (s.length() == 8) return Long.parseLong(s, 16);
        } catch (NumberFormatException ignored) {
        }
        return NO_COLOR;
    }

    private static void renderPotionEffects(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.PotionEffectsConfig cfg = ComRuntime.getModuleConfigs().potionEffects;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        float s = st.scale;
        el.setScale(s);

        List<ModuleSnapshots.PotionEntry> list = new ArrayList<ModuleSnapshots.PotionEntry>();
        if (preview) {
            ModuleSnapshots.PotionEntry p1 = new ModuleSnapshots.PotionEntry();
            p1.id = 1; p1.name = "Speed"; p1.amplifier = 1; p1.durationTicks = 1200; p1.maxDurationTicks = 1800; p1.liquidColor = 0xFF7CAFC6; p1.icon = 0;
            ModuleSnapshots.PotionEntry p2 = new ModuleSnapshots.PotionEntry();
            p2.id = 5; p2.name = "Strength"; p2.amplifier = 0; p2.durationTicks = 180; p2.maxDurationTicks = 1800; p2.liquidColor = 0xFF932423; p2.icon = 4;
            list.add(p1);
            list.add(p2);
        } else {
            for (int i = 0; i < ModuleSnapshots.ACTIVE_POTIONS.size(); i++) {
                ModuleSnapshots.PotionEntry e = ModuleSnapshots.ACTIVE_POTIONS.get(i);
                if (cfg.excludePermanent && e.permanent) continue;
                if (cfg.isExcluded(e.id)) continue;
                list.add(e);
            }
        }
        if (list.isEmpty()) return;

        if ("Vanilla".equalsIgnoreCase(cfg.mode) && cfg.groupGoodAndBad) {
            List<ModuleSnapshots.PotionEntry> good = new ArrayList<ModuleSnapshots.PotionEntry>();
            List<ModuleSnapshots.PotionEntry> bad = new ArrayList<ModuleSnapshots.PotionEntry>();
            for (int i = 0; i < list.size(); i++) {
                ModuleSnapshots.PotionEntry e = list.get(i);
                if (e.isBad) bad.add(e);
                else good.add(e);
            }
            list.clear();
            list.addAll(good);
            list.addAll(bad);
        }

        boolean blinkOn = !cfg.blink || ((System.currentTimeMillis() / 250L) % 2L == 0L);

        if ("Minimal".equalsIgnoreCase(cfg.mode) || "Vanilla".equalsIgnoreCase(cfg.mode)) {
            boolean vanilla = "Vanilla".equalsIgnoreCase(cfg.mode);
            float tile = (vanilla ? 24.0f : 22.0f) * s;
            float gap = (vanilla && cfg.useVanillaSpacing ? 25.0f : (vanilla ? 26.0f : 24.0f)) * s;
            int tpl = Math.max(1, cfg.tilesPerLine);
            int lineLen = Math.min(tpl, list.size());
            int lineCount = (list.size() + tpl - 1) / tpl;
            float gridW = ((cfg.horizontal ? lineLen : lineCount) - 1) * gap + tile;
            float gridH = ((cfg.horizontal ? lineCount : lineLen) - 1) * (tile + 4.0f * s) + tile;
            float x = el.getX(scaledW, gridW);
            float y = el.getY(scaledH, gridH);
            for (int i = 0; i < list.size(); i++) {
                ModuleSnapshots.PotionEntry e = list.get(i);
                int row = i / tpl;
                int col = i % tpl;
                float tx = x + (cfg.horizontal ? col * gap : row * gap);
                float ty = y + (cfg.horizontal ? row * (tile + 4.0f * s) : col * (tile + 4.0f * s));
                if (st.showBackground) {
                    drawBgAndBorder(tx, ty, tile, tile, st);
                } else {
                    ComGL.drawRoundedRect(tx, ty, tile, tile, 2.0f * s, 0x7010141A);
                }
                int dotCol = (0xFF << 24) | (e.liquidColor & 0x00FFFFFF);
                float ics = 18.0f * s;
                if (!PotionIcons.draw(e.icon, tx + (tile - ics) * 0.5f, ty + (tile - ics) * 0.5f, ics)) {
                    ComGL.drawRoundedRect(tx + tile * 0.25f, ty + tile * 0.2f, tile * 0.5f, tile * 0.5f, tile * 0.25f, dotCol);
                }
                if (cfg.durationBars && (cfg.barShowOnComHud || cfg.barShowOnHudIcons)) {
                    boolean barTop = "Top".equalsIgnoreCase(cfg.barPosition);
                    drawPotionBar(cfg, e, tx + 2.0f * s, barTop ? (ty + 1.0f * s) : (ty + tile - 3.0f * s), tile - 4.0f * s, 2.0f * s);
                }
                boolean blinking = !preview && cfg.blink && !e.permanent && e.durationTicks <= cfg.blinkDuration * 20;
                if (cfg.showEffectDuration && (!blinking || blinkOn)) {
                    String dur = formatPotionDuration(e, cfg.formattedDurations);
                    float ds = 0.62f * s;
                    float dw = VanillaFont.getWidth(dur, ds);
                    float dh = VanillaFont.getLineHeight(ds);
                    float dx = tx + (tile - dw) * 0.5f;
                    float dy = ty + tile - dh - 1.0f * s;
                    if (vanilla) {
                        if (cfg.durationPosition.contains("Top")) dy = ty + 1.0f * s;
                        if (cfg.durationPosition.contains("Left")) dx = tx + 1.0f * s;
                        else if (cfg.durationPosition.contains("Right")) dx = tx + tile - dw - 1.0f * s;
                    }
                    int ic = cfg.colorInfoBasedOnEffect ? dotCol : parseArgb(cfg.infoColor, 0xFFFFFFFF);
                    drawText(dur, dx, dy, ds, ic, st.textShadow);
                }
                if (vanilla && cfg.showEffectAmplifier && e.amplifier > 0) {
                    String amp = toRoman(e.amplifier + 1);
                    float as = 0.62f * s;
                    float aw = VanillaFont.getWidth(amp, as);
                    float ah = VanillaFont.getLineHeight(as);
                    float ax = cfg.amplifierPosition.contains("Left") ? tx + 1.0f * s : tx + tile - aw - 1.0f * s;
                    float ay = cfg.amplifierPosition.contains("Bottom") ? ty + tile - ah - 1.0f * s : ty + 1.0f * s;
                    int ic = cfg.colorInfoBasedOnEffect ? dotCol : parseArgb(cfg.infoColor, 0xFFFFFFFF);
                    drawText(amp, ax, ay, as, ic, st.textShadow);
                }
            }
            el.setRenderedBounds(x, y, gridW, gridH);
            return;
        }

        float lineH = VanillaFont.getLineHeight(s);
        float rowH = 18.0f * s;
        float durGap = (cfg.durationBars && cfg.barShowOnComHud ? 0.5f : 1.5f) * s;
        float maxW = 60.0f * s;
        for (int i = 0; i < list.size(); i++) {
            ModuleSnapshots.PotionEntry e = list.get(i);
            String title = buildPotionTitle(e, cfg);
            String dur = cfg.showEffectDuration ? formatPotionDuration(e, cfg.formattedDurations) : "";
            float w1 = VanillaFont.getWidth(title, s);
            float w2 = dur.isEmpty() ? 0.0f : VanillaFont.getWidth(dur, 0.85f * s);
            maxW = Math.max(maxW, Math.max(w1, w2) + 20.0f * s);
        }
        float listW = maxW + 6.0f * s;
        float listH = list.size() * rowH + 4.0f * s;
        float x = el.getX(scaledW, listW) + 3.0f * s;
        float y = el.getY(scaledH, listH) + 2.0f * s;
        el.setRenderedBounds(x - 3.0f * s, y - 2.0f * s, listW, listH);
        if (st.showBackground) {
            drawBgAndBorder(x - 3.0f * s, y - 2.0f * s, listW, listH, st);
        }
        for (int i = 0; i < list.size(); i++) {
            ModuleSnapshots.PotionEntry e = list.get(i);
            float ry = y + i * rowH;
            int effCol = (0xFF << 24) | (e.liquidColor & 0x00FFFFFF);
            float ix = cfg.reversedText ? x + maxW - 16.0f * s : x;
            if (!PotionIcons.draw(e.icon, ix, ry + 1.0f * s, 16.0f * s)) {
                ComGL.drawRoundedRect(ix + 3.0f * s, ry + 4.0f * s, 10.0f * s, 10.0f * s, 5.0f * s, effCol);
            }
            String title = buildPotionTitle(e, cfg);
            int nameCol = cfg.colorNameBasedOnEffect ? effCol : parseArgb(st.textColor, 0xFFFFFFFF);
            int infoCol = cfg.colorInfoBasedOnEffect ? effCol : parseArgb(cfg.infoColor, 0xFFFFFFFF);
            boolean blinking = !preview && cfg.blink && !e.permanent && e.durationTicks <= cfg.blinkDuration * 20;
            String dur = (cfg.showEffectDuration && (!blinking || blinkOn)) ? formatPotionDuration(e, cfg.formattedDurations) : "";
            float tx = x + 18.0f * s;
            if (cfg.reversedText) {
                float tw = VanillaFont.getWidth(title, s);
                drawText(title, x + maxW - tw - 18.0f * s, ry + 1.0f * s, s, nameCol, st.textShadow);
                if (!dur.isEmpty()) {
                    float dw = VanillaFont.getWidth(dur, 0.85f * s);
                    drawText(dur, x + maxW - dw - 18.0f * s, ry + lineH + durGap, 0.85f * s, infoCol, st.textShadow);
                }
            } else {
                drawText(title, tx, ry + 1.0f * s, s, nameCol, st.textShadow);
                if (!dur.isEmpty()) {
                    drawText(dur, tx, ry + lineH + durGap, 0.85f * s, infoCol, st.textShadow);
                }
            }
            if (cfg.durationBars && cfg.barShowOnComHud) {
                boolean barTop = "Top".equalsIgnoreCase(cfg.barPosition);
                drawPotionBar(cfg, e, cfg.reversedText ? x : tx, barTop ? (ry + 0.5f * s) : (ry + rowH - 2.2f * s), maxW - 18.0f * s, 1.6f * s);
            }
        }
    }

    private static void drawPotionBar(ModuleConfigs.PotionEffectsConfig cfg, ModuleSnapshots.PotionEntry e, float x, float y, float w, float h) {
        if (e.permanent || e.maxDurationTicks <= 0) return;
        float pct = Math.max(0.0f, Math.min(1.0f, e.durationTicks / (float) e.maxDurationTicks));
        ComGL.drawRect(x, y, w, h, 0x88000000);
        int col;
        if (cfg.barCustomColor) {
            col = parseArgb(cfg.barColor, 0xFF759EE5);
        } else if (cfg.barGradient) {
            col = pct > 0.5f ? 0xFF55FF55 : (pct > 0.25f ? 0xFFFFFF55 : 0xFFFF5555);
        } else {
            col = (0xFF << 24) | (e.liquidColor & 0x00FFFFFF);
        }
        ComGL.drawRect(x, y, w * pct, h, col);
    }

    private static String buildPotionTitle(ModuleSnapshots.PotionEntry e, ModuleConfigs.PotionEffectsConfig cfg) {
        String out = cfg.showEffectName ? (e.name == null ? "Effect" : e.name) : "";
        if (cfg.showEffectAmplifier && e.amplifier > 0) {
            String amp = toRoman(e.amplifier + 1);
            out = out.isEmpty() ? amp : (out + " " + amp);
        }
        if (cfg.uppercaseNames) {
            out = out.toUpperCase();
        }
        return out;
    }

    private static String formatPotionDuration(ModuleSnapshots.PotionEntry e, boolean formatted) {
        if (e.permanent) return "**:**";
        int secs = Math.max(0, e.durationTicks / 20);
        if (formatted) {
            int mins = secs / 60;
            int hrs = mins / 60;
            if (hrs > 0) return hrs + "h " + (mins % 60) + "m";
            if (mins > 0) return mins + "m " + (secs % 60) + "s";
            return secs + "s";
        }
        return secs / 60 + (secs % 60 < 10 ? ":0" : ":") + secs % 60;
    }

    private static String toRoman(int n) {
        if (n <= 1) return "I";
        if (n == 2) return "II";
        if (n == 3) return "III";
        if (n == 4) return "IV";
        if (n == 5) return "V";
        if (n == 6) return "VI";
        if (n == 7) return "VII";
        if (n == 8) return "VIII";
        if (n == 9) return "IX";
        if (n == 10) return "X";
        return String.valueOf(n);
    }

    private static void renderDirectionHud(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.DirectionHudConfig cfg = ComRuntime.getModuleConfigs().directionHud;
        float s = cfg.scale;
        el.setScale(s);
        float yaw = preview ? 180.0f : ModuleSnapshots.yaw;
        float normYaw = ((yaw % 360.0f) + 360.0f) % 360.0f;
        String style = cfg.hudStyle == null ? "Normal" : cfg.hudStyle;

        if ("Simple".equalsIgnoreCase(style)) {
            String dir = ModuleSnapshots.getCardinalDirection(yaw) + " " + Math.round(normYaw);
            float tw = VanillaFont.getWidth(dir, s);
            float th = VanillaFont.getLineHeight(s);
            float pad = 4.0f * s;
            float bw = tw + pad * 2.0f;
            float bh = th + pad * 1.5f;
            float x = el.getX(scaledW, bw);
            float y = el.getY(scaledH, bh);
            el.setRenderedBounds(x, y, bw, bh);
            if (cfg.style.showBackground) drawBgAndBorder(x, y, bw, bh, cfg.style);
            drawText(dir, x + pad, y + pad * 0.75f, s, parseArgb(cfg.directionColor, 0xFFFFFFFF), cfg.textShadow);
            return;
        }
        if ("Legacy".equalsIgnoreCase(style)) {
            String[] labels = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
            float w = 84.0f * s;
            float h = 14.0f * s;
            float x = el.getX(scaledW, w);
            float y = el.getY(scaledH, h);
            el.setRenderedBounds(x, y, w, h);
            int idx = Math.round(normYaw / 45.0f) % 8;
            String prev = labels[(idx + 7) % 8];
            String cur = labels[idx];
            String next = labels[(idx + 1) % 8];
            String strip = prev + "   " + cur + "   " + next;
            float tw = VanillaFont.getWidth(strip, s);
            drawText(strip, x + (w - tw) * 0.5f, y + 3.0f * s, s, parseArgb(cfg.directionColor, 0xFFFFFFFF), true);
            if (cfg.showMarker) {
                ComGL.drawRect(x + w * 0.5f - 0.5f, y, 1.0f, 3.0f * s, parseArgb(cfg.markerColor, 0xFFFFFFFF));
                ComGL.drawRect(x + w * 0.5f - 0.5f, y + h - 3.0f * s, 1.0f, 3.0f * s, parseArgb(cfg.markerColor, 0xFFFFFFFF));
            }
            return;
        }
        if ("Real Compass".equalsIgnoreCase(style)) {
            float rad = 20.0f * s;
            float size = rad * 2.0f + 4.0f * s;
            float x = el.getX(scaledW, size) + 2.0f * s;
            float y = el.getY(scaledH, size) + 2.0f * s;
            float cx = x + rad;
            float cy = y + rad;
            el.setRenderedBounds(x - 2.0f * s, y - 2.0f * s, rad * 2.0f + 4.0f * s, rad * 2.0f + 4.0f * s);
            if (cfg.style.showBackground) {
                drawBgAndBorder(x - 2.0f * s, y - 2.0f * s, rad * 2.0f + 4.0f * s, rad * 2.0f + 4.0f * s, cfg.style);
            }
            ComGL.drawArc(cx, cy, rad, 1.4f * s, 0.0f, 360.0f, parseArgb(cfg.style.borderColor, 0xAAFFFFFF));
            String[] card = {"S", "W", "N", "E"};
            float[] base = {0.0f, 90.0f, 180.0f, 270.0f};
            for (int i = 0; i < 4; i++) {
                double a = Math.toRadians(base[i] - normYaw - 90.0f);
                float lx = cx + (float) Math.cos(a) * (rad - 6.0f * s);
                float ly = cy + (float) Math.sin(a) * (rad - 6.0f * s);
                float cs = 0.72f * s;
                drawText(card[i], lx - VanillaFont.getWidth(card[i], cs) * 0.5f, ly - VanillaFont.getLineHeight(cs) * 0.5f, cs, i == 2 ? 0xFFFF5555 : 0xFFFFFFFF, true);
            }
            ComGL.drawRect(cx - 0.6f, cy - 6.0f * s, 1.2f, 6.0f * s, parseArgb(cfg.markerColor, 0xFFFF5555));
            return;
        }

        float barW = cfg.width * 0.45f * s;
        float barH = (cfg.showMarkerValue ? 20.0f : 14.0f) * s;
        float x = el.getX(scaledW, barW);
        float y = el.getY(scaledH, barH);
        el.setRenderedBounds(x, y, barW, barH);
        if (cfg.style.showBackground) {
            drawBgAndBorder(x, y, barW, barH, cfg.style);
        }
        float centerX = x + barW * 0.5f;
        String[] dirs = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        float pxPerDeg = barW / 180.0f;
        for (int i = 0; i < dirs.length; i++) {
            float deg = i * 45.0f;
            float delta = deg - normYaw;
            while (delta > 180.0f) delta -= 360.0f;
            while (delta < -180.0f) delta += 360.0f;
            if (Math.abs(delta) > 85.0f) continue;
            float dx = centerX + delta * pxPerDeg;
            float fade = 1.0f - Math.abs(delta) / 90.0f;
            int alpha = Math.max(40, Math.min(255, (int) (fade * 255.0f)));
            int col = (alpha << 24) | (parseArgb(cfg.directionColor, 0xFFFFFFFF) & 0x00FFFFFF);
            float ls = (dirs[i].length() == 1 ? 0.92f : 0.72f) * s;
            float tw = VanillaFont.getWidth(dirs[i], ls);
            float tx = dx - tw * 0.5f;
            float ty = y + (cfg.showMarkerValue ? 8.0f : 3.0f) * s;
            drawText(dirs[i], tx, ty, ls, col, cfg.textShadow);
            if (cfg.bold) {
                drawText(dirs[i], tx + 0.5f, ty, ls, col, false);
            }
        }
        if (cfg.showMarker) {
            int mc = parseArgb(cfg.markerColor, 0xFFFFFFFF);
            ComGL.drawRect(centerX - 0.6f, y, 1.2f, 4.0f * s, mc);
            if (cfg.showMarkerValue) {
                String mv = String.valueOf(Math.round(normYaw));
                float ms = 0.72f * s;
                drawText(mv, centerX - VanillaFont.getWidth(mv, ms) * 0.5f, y + 1.0f * s, ms, mc, cfg.textShadow);
            }
        }
        if (!"OFF".equalsIgnoreCase(cfg.waypointsMode)) {
            boolean above = "ABOVE".equalsIgnoreCase(cfg.waypointsMode);
            List<WaypointManager.Waypoint> wps = WaypointManager.getRenderable();
            float my = above ? (y - 4.0f * s) : (y + barH + 1.0f * s);
            for (int i = 0; i < wps.size(); i++) {
                WaypointManager.Waypoint wp = wps.get(i);
                double ddx = wp.x + 0.5 - ModuleSnapshots.posX;
                double ddz = wp.z + 0.5 - ModuleSnapshots.posZ;
                float bearing = (float) Math.toDegrees(Math.atan2(-ddx, ddz));
                float delta = bearing - normYaw;
                while (delta > 180.0f) delta -= 360.0f;
                while (delta < -180.0f) delta += 360.0f;
                if (Math.abs(delta) > 85.0f) continue;
                float mx = centerX + delta * pxPerDeg;
                ComGL.drawRoundedRect(mx - 2.0f * s, my, 4.0f * s, 4.0f * s, 1.0f * s, parseArgb(wp.color, 0xFF55AAFF) | 0xFF000000);
            }
        }
        if (!preview && !"OFF".equalsIgnoreCase(cfg.teammatesMode)) {
            boolean above = "ABOVE".equalsIgnoreCase(cfg.teammatesMode);
            float my = above ? (y - 4.0f * s) : (y + barH + 1.0f * s);
            List<double[]> mates = Teammates.positions();
            for (int i = 0; i < mates.size(); i++) {
                float bearing = (float) Math.toDegrees(Math.atan2(-(mates.get(i)[0] - ModuleSnapshots.posX), mates.get(i)[1] - ModuleSnapshots.posZ));
                float delta = bearing - normYaw;
                while (delta > 180.0f) delta -= 360.0f;
                while (delta < -180.0f) delta += 360.0f;
                if (Math.abs(delta) > 85.0f) continue;
                float mx = centerX + delta * pxPerDeg;
                ComGL.drawRoundedRect(mx - 1.5f * s, my, 3.0f * s, 4.0f * s, 1.5f * s, 0xFF55FF55);
            }
        }
    }

    private static void renderScoreboardPreview(HudElement el, int scaledW, int scaledH) {
        if (!ModuleSnapshots.SCOREBOARD_LINES.isEmpty() && !ComGuiState.isFromMainMenu()) {
            Runnable live = ModuleSnapshots.menuScoreboard;
            ModuleSnapshots.menuScoreboard = null;
            if (live != null) {
                ComGL.endOverlay();
                try {
                    live.run();
                } finally {
                    ComGL.beginOverlay(scaledW, scaledH);
                }
            }
            return;
        }
        ModuleConfigs.ScoreboardConfig cfg = ComRuntime.getModuleConfigs().scoreboard;
        el.setScale(cfg.useMcGuiScale ? 1.0f : cfg.scale);
        float s = el.getScale();
        float grow = Math.max(1.0f, VanillaFont.fit(s) / s);
        float middle = VanillaFont.centered(s);
        String title = "Com Client";
        String[] names = {"Alex", "Enderman", "Steve", "Villager"};
        float unit = grow / VanillaFont.fit(s);
        float maxW = VanillaFont.getWidth(title, s) * unit;
        for (int i = 0; i < names.length; i++) {
            String line = cfg.hideNumbers ? names[i] : (names[i] + ": " + (names.length - i));
            maxW = Math.max(maxW, VanillaFont.getWidth(line, s) * unit);
        }
        float boxW = (maxW + 4.0f) * s;
        float headerH = 11.0f * s;
        float bodyH = names.length * 9.0f * s;
        float boxH = headerH + bodyH;
        float x = cfg.lockToVanillaPosition ? (scaledW - boxW - 1.0f) : el.getX(scaledW, boxW);
        float y = cfg.lockToVanillaPosition ? (scaledH * 0.5f + bodyH / 3.0f - boxH) : el.getY(scaledH, boxH);
        x = Math.max(0.0f, Math.min(x, scaledW - boxW));
        y = Math.max(0.0f, Math.min(y, scaledH - boxH));
        el.setRenderedBounds(x, y, boxW, boxH);

        float r = cfg.roundedCorners ? 3.0f * s : 0.0f;
        int hdrCol = parseArgb(cfg.headerColor, 0x60000000);
        int bgCol = parseArgb(cfg.backgroundColor, 0x50000000);
        if (r > 0.1f) {
            ComGL.drawRoundedRectCorners(x, y, boxW, headerH, r, r, 0.0f, 0.0f, hdrCol);
            ComGL.drawRoundedRectCorners(x, y + headerH, boxW, bodyH, 0.0f, 0.0f, r, r, bgCol);
        } else {
            ComGL.drawRect(x, y, boxW, headerH, hdrCol);
            ComGL.drawRect(x, y + headerH, boxW, bodyH, bgCol);
        }
        if (cfg.border && cfg.borderThickness > 0.01f) {
            ComGL.drawRoundedOutline(x, y, boxW, boxH, r, cfg.borderThickness * s, parseArgb(cfg.borderColor, 0x9F000000));
        }
        drawText(title, x + (boxW - VanillaFont.getWidth(title, s)) * 0.5f, y + 1.0f * s + middle, s, 0xFFFFFFFF, cfg.textShadow);
        for (int i = 0; i < names.length; i++) {
            float ly = y + headerH + i * 9.0f * s + middle;
            drawText(names[i], x + 2.0f * s, ly, s, 0xFFFFFFFF, cfg.textShadow);
            if (!cfg.hideNumbers) {
                String num = String.valueOf(names.length - i);
                drawText(num, x + boxW - 1.0f * s - VanillaFont.getWidth(num, s), ly, s, 0xFFFF5555, cfg.textShadow);
            }
        }
    }

    private static void renderTitles(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.TitlesConfig cfg = ComRuntime.getModuleConfigs().titles;
        float s = cfg.useMcGuiScale ? 1.0f : cfg.scale;
        el.setScale(s);
        float alpha = preview ? 1.0f : Math.max(0.0f, Math.min(1.0f, ModuleSnapshots.activeTitleAlpha));
        int aByte = (int) (alpha * 255.0f);
        if (aByte <= 4) return;

        String title = preview ? cfg.previewTitle : ModuleSnapshots.activeTitle;
        String sub = preview ? cfg.previewSubtitle : ModuleSnapshots.activeSubtitle;
        int tCol = (aByte << 24) | ((preview ? parseArgb(cfg.previewTitleColor, 0xFFFF5555) : 0xFFFFFFFF) & 0x00FFFFFF);
        int sCol = (aByte << 24) | ((preview ? parseArgb(cfg.previewSubtitleColor, 0xFFFFFFFF) : 0xFFFFFFFF) & 0x00FFFFFF);

        float tScale = 4.0f * s;
        float sScale = 2.0f * s;
        float tw = (cfg.showTitle && title != null && !title.isEmpty()) ? VanillaFont.getWidth(title, tScale) : 0.0f;
        float sw = (cfg.showSubtitle && sub != null && !sub.isEmpty()) ? VanillaFont.getWidth(sub, sScale) : 0.0f;
        float tH = (tw > 0.0f) ? VanillaFont.getLineHeight(tScale) : 0.0f;
        float sH = (sw > 0.0f) ? VanillaFont.getLineHeight(sScale) : 0.0f;
        float boxW = Math.max(24.0f, Math.max(tw, sw) + 6.0f * s);
        float gap = (tw > 0.0f && sw > 0.0f) ? 18.0f * s : 0.0f;
        float boxH = Math.max(14.0f, tH + gap + sH + 2.0f * s);

        float leftX = cfg.lockToVanillaPosition ? (scaledW * 0.5f - boxW * 0.5f) : el.getX(scaledW, boxW);
        float topY = cfg.lockToVanillaPosition ? (scaledH * 0.5f + (tw > 0.0f ? -41.0f : 9.0f) * s) : el.getY(scaledH, boxH);
        if (boxW > scaledW) leftX = (scaledW - boxW) * 0.5f;
        else if (leftX + boxW > scaledW) leftX = scaledW - boxW;
        if (topY + boxH > scaledH) topY = Math.max(0.0f, scaledH - boxH);
        float cx = leftX + boxW * 0.5f;
        el.setRenderedBounds(leftX, topY, boxW, boxH);
        float curY = topY + 1.0f * s;
        if (cfg.showTitle && title != null && !title.isEmpty()) {
            float tx = cfg.keepTitleCentered ? (cx - tw * 0.5f) : (leftX + 3.0f * s);
            drawText(title, tx, curY, tScale, tCol, true);
            curY += tH + gap;
        }
        if (cfg.showSubtitle && sub != null && !sub.isEmpty()) {
            float sx = cfg.keepTitleCentered ? (cx - sw * 0.5f) : (leftX + 3.0f * s);
            drawText(sub, sx, curY, sScale, sCol, true);
        }
    }

    private static void renderPing(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.PingConfig cfg = ComRuntime.getModuleConfigs().ping;
        float s = cfg.scale;
        el.setScale(s);
        int ms = preview ? 24 : ModuleSnapshots.displayPingMs;
        int valCol = pingColorFor(cfg, ms, preview ? 0 : ModuleSnapshots.pingSpikeLevel);

        if (cfg.iconMode) {
            float bw = 20.0f * s;
            float bh = 12.0f * s;
            float pad = 3.0f * s;
            String num = String.valueOf(ms) + (cfg.showMs ? "ms" : "");
            float nw = VanillaFont.getWidth(num, s * 0.85f);
            float nh = VanillaFont.getLineHeight(s * 0.85f);
            float totalW = bw + 4.0f * s + nw + pad * 2.0f;
            float totalH = Math.max(bh, nh) + pad * 2.0f;
            float x = el.getX(scaledW, totalW);
            float y = el.getY(scaledH, totalH);
            if (x + totalW > scaledW) x = Math.max(0.0f, scaledW - totalW);
            if (y + totalH > scaledH) y = Math.max(0.0f, scaledH - totalH);
            el.setRenderedBounds(x, y, totalW, totalH);
            if (cfg.showBackground) {
                ModuleConfigs.HudStyleConfig st = cfg.style;
                st.scale = s;
                drawBgAndBorder(x, y, totalW, totalH, st);
            }
            int bars = ms <= 0 ? 5 : (ms < 65 ? 5 : (ms < 120 ? 4 : (ms < 200 ? 3 : (ms < 300 ? 2 : 1))));
            int onCol = cfg.dynamicIconColor ? valCol : parseArgb(cfg.iconColor, 0xFF00FF1B);
            int offCol = parseArgb(cfg.iconBackgroundColor, 0xFF606060);
            float bx = x + pad;
            float by = y + (totalH - bh) * 0.5f;
            for (int i = 0; i < 5; i++) {
                float hFrac = (i + 1) / 5.0f;
                float barH = bh * hFrac;
                float barW = 2.6f * s;
                float rx = bx + i * 3.8f * s;
                float ry = by + (bh - barH);
                if (cfg.iconShadow) {
                    ComGL.drawRect(rx + 0.8f * s, ry + 0.8f * s, barW, barH, 0x99000000);
                }
                ComGL.drawRect(rx, ry, barW, barH, i < bars ? onCol : offCol);
            }
            int textCol = cfg.overridePingTextColor ? parseArgb(cfg.pingTextColor, 0xFFFFFFFF) : valCol;
            drawText(num, bx + bw + 3.0f * s, y + (totalH - nh) * 0.5f, s * 0.85f, textCol, cfg.textShadow);
            return;
        }

        String prefix = (cfg.showPingPrefix && cfg.pingPrefix != null && !cfg.pingPrefix.isEmpty()) ? (cfg.pingPrefix + " ") : "";
        String numStr = String.valueOf(ms) + (cfg.showMs ? " ms" : "");
        float pw = prefix.isEmpty() ? 0.0f : VanillaFont.getWidth(prefix, s);
        float nw = VanillaFont.getWidth(numStr, s);
        float textH = VanillaFont.getLineHeight(s);
        float padX = 4.0f * s;
        float padY = 3.0f * s;
        float boxW = pw + nw + padX * 2.0f;
        float boxH = textH + padY * 2.0f;
        float x = el.getX(scaledW, boxW);
        float y = el.getY(scaledH, boxH);
        if (x + boxW > scaledW) x = Math.max(0.0f, scaledW - boxW);
        if (y + boxH > scaledH) y = Math.max(0.0f, scaledH - boxH);
        el.setRenderedBounds(x, y, boxW, boxH);
        if (cfg.showBackground) {
            ModuleConfigs.HudStyleConfig st = cfg.style;
            st.scale = s;
            drawBgAndBorder(x, y, boxW, boxH, st);
        }
        float tx = x + padX;
        float ty = y + (boxH - textH) * 0.5f;
        if (!prefix.isEmpty()) {
            drawText(prefix, tx, ty, s, parseArgb(cfg.pingPrefixColor, 0xFFFFFFFF), cfg.textShadow);
        }
        int numCol = cfg.overridePingTextColor ? parseArgb(cfg.pingTextColor, 0xFFFFFFFF) : (cfg.dynamicPingNumberColor ? valCol : 0xFFFFFFFF);
        drawText(numStr, tx + pw, ty, s, numCol, cfg.textShadow);
    }

    private static int pingColorFor(ModuleConfigs.PingConfig cfg, int ms, int spikeLevel) {
        if (cfg.detectPingSpikes) {
            if (spikeLevel == 2) return parseArgb(cfg.largeSpikeColor, 0xFFFF0000);
            if (spikeLevel == 1) return parseArgb(cfg.mediumSpikeColor, 0xFFFF9100);
        }
        if (ms < 65) return parseArgb(cfg.lowPingColor, 0xFF55FF55);
        if (ms <= 120) return parseArgb(cfg.mediumPingColor, 0xFFFFFF55);
        if (ms <= 250) return parseArgb(cfg.highPingColor, 0xFFFF5555);
        return parseArgb(cfg.extremelyHighPingColor, 0xFFAA0000);
    }

    private static void renderItemCounter(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.ItemCounterConfig cfg = ComRuntime.getModuleConfigs().itemCounter;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        float s = cfg.scale;
        st.scale = s;
        el.setScale(s);

        List<String> items = cfg.selectedItems;
        boolean useSample = (items == null || items.isEmpty());
        int count = useSample ? (preview ? 2 : 0) : items.size();
        if (count == 0) {
            if (!preview) return;
            count = 2;
        }

        float cell = 18.0f * s;
        float gap = cfg.grouped ? (2.0f * s) : (4.0f * s);
        float pad = 3.0f * s;
        float totalW = count * cell + (count - 1) * gap + pad * 2.0f;
        float totalH = cell + pad * 2.0f;
        float x = el.getX(scaledW, totalW);
        float y = el.getY(scaledH, totalH);
        if (x + totalW > scaledW) x = Math.max(0.0f, scaledW - totalW);
        if (y + totalH > scaledH) y = Math.max(0.0f, scaledH - totalH);
        el.setRenderedBounds(x, y, totalW, totalH);

        if (cfg.grouped) {
            drawBgAndBorder(x, y, totalW, totalH, st);
        }

        for (int i = 0; i < count; i++) {
            float cx = x + pad + i * (cell + gap);
            float cy = y + pad;
            if (!cfg.grouped) {
                drawBgAndBorder(cx - 1.5f * s, cy - 1.5f * s, cell + 3.0f * s, cell + 3.0f * s, st);
            }
            Object stack = null;
            int qty = 0;
            String fallbackLbl = "";
            if (useSample) {
                stack = i == 0 ? ItemCatalog.samplePearlStack : ItemCatalog.sampleGappleStack;
                qty = i == 0 ? 16 : 64;
                fallbackLbl = i == 0 ? "EP" : "GA";
            } else {
                String id = items.get(i);
                stack = ItemCatalog.getSampleStack(id);
                qty = ItemCatalog.getCount(id);
                String dn = ItemCatalog.getDisplayName(id);
                fallbackLbl = dn.length() > 2 ? dn.substring(0, 2) : dn;
            }
            if (stack != null && ModuleSnapshots.itemIconDrawer != null) {
                ModuleSnapshots.itemIconDrawer.draw(stack, cx + 1.0f * s, cy + 1.0f * s, s, false);
            } else {
                ComGL.drawRect(cx + 2.0f * s, cy + 2.0f * s, 14.0f * s, 14.0f * s, 0x44FFFFFF);
                drawText(fallbackLbl, cx + 3.0f * s, cy + 5.0f * s, 0.7f * s, 0xFFFFFFFF, true);
            }
            String num = String.valueOf(qty);
            float nw = VanillaFont.getWidth(num, 0.78f * s);
            drawText(num, cx + cell - nw, cy + cell - VanillaFont.getLineHeight(0.78f * s) + 1.0f * s, 0.78f * s, 0xFFFFFFFF, true);
        }
    }

    private static void renderPotionCounter(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.PotionCounterConfig cfg = ComRuntime.getModuleConfigs().potionCounter;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        float s = cfg.scale;
        st.scale = s;
        el.setScale(s);

        boolean isSoup = "Soup".equalsIgnoreCase(cfg.healingType);
        int qty = preview ? (isSoup ? 8 : 12) : (isSoup ? ItemCatalog.soupCount : ItemCatalog.healingPotionCount);
        Object stack = isSoup ? ItemCatalog.sampleSoupStack : ItemCatalog.sampleHealingPotionStack;
        String num = String.valueOf(qty);

        float iconSize = 16.0f * s;
        float pad = 3.0f * s;
        float nw = VanillaFont.getWidth(num, s);
        float nh = VanillaFont.getLineHeight(s);
        float totalW = iconSize + 3.0f * s + nw + pad * 2.0f;
        float totalH = Math.max(iconSize, nh) + pad * 2.0f;
        float x = el.getX(scaledW, totalW);
        float y = el.getY(scaledH, totalH);
        if (x + totalW > scaledW) x = Math.max(0.0f, scaledW - totalW);
        if (y + totalH > scaledH) y = Math.max(0.0f, scaledH - totalH);
        el.setRenderedBounds(x, y, totalW, totalH);

        drawBgAndBorder(x, y, totalW, totalH, st);

        float ix = x + pad;
        float iy = y + (totalH - iconSize) * 0.5f;
        if (stack != null && ModuleSnapshots.itemIconDrawer != null) {
            ModuleSnapshots.itemIconDrawer.draw(stack, ix, iy, s, false);
        } else {
            ComGL.drawModuleIcon("potion_counter", ix + iconSize * 0.5f, iy + iconSize * 0.5f, 12.0f * s, isSoup ? 0xFFE8A45E : 0xFFFF5E7E);
        }
        drawText(num, ix + iconSize + 3.0f * s, y + (totalH - nh) * 0.5f, s, parseArgb(st.textColor, 0xFFFFFFFF), st.textShadow);
    }

    private static long lastClockSec = -1L;
    private static String cachedClockKey = "";
    private static String cachedClockText = "12:00 PM";

    private static void renderClock(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.ClockConfig cfg = ComRuntime.getModuleConfigs().clock;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);
        long sec = System.currentTimeMillis() / 1000L;
        String fmtKey = (cfg.militaryTime ? "24" : "12") + ":" + (cfg.showAmPm ? "a" : "") + ":" + (cfg.showSeconds ? "s" : "");
        if (sec != lastClockSec || !fmtKey.equals(cachedClockKey)) {
            lastClockSec = sec;
            cachedClockKey = fmtKey;
            String pattern;
            if (cfg.militaryTime) {
                pattern = cfg.showSeconds ? "HH:mm:ss" : "HH:mm";
            } else {
                pattern = cfg.showSeconds ? "h:mm:ss" : "h:mm";
                if (cfg.showAmPm) {
                    pattern += " a";
                }
            }
            cachedClockText = new java.text.SimpleDateFormat(pattern).format(new java.util.Date());
        }
        drawStyledTextBox(el, st, cachedClockText, null, null, null, scaledW, scaledH, false);
    }

    private static void renderMemoryUsage(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.MemoryUsageConfig cfg = ComRuntime.getModuleConfigs().memoryUsage;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);
        Runtime rt = Runtime.getRuntime();
        long max = rt.maxMemory();
        long used = rt.totalMemory() - rt.freeMemory();
        int pct = max > 0 ? (int) Math.max(0L, Math.min(100L, (used * 100L) / max)) : 0;
        String text = cfg.showInMb ? "Mem: " + (used >> 20) + "/" + (max >> 20) + " MB" : "Mem: " + pct + "%";
        String prevColor = st.textColor;
        if (cfg.colorBasedOnUsage) {
            st.textColor = pct < 50 ? cfg.lowMemColor : (pct < 80 ? cfg.medMemColor : cfg.highMemColor);
        }
        try {
            drawStyledTextBox(el, st, text, null, null, null, scaledW, scaledH, false);
        } finally {
            st.textColor = prevColor;
        }
    }

    private static void renderComboCounter(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.ComboCounterConfig cfg = ComRuntime.getModuleConfigs().comboCounter;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);
        drawStyledTextBox(el, st, ComboReachState.getComboText(preview), null, null, null, scaledW, scaledH, false);
    }

    private static void renderReachDisplay(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.ReachDisplayConfig cfg = ComRuntime.getModuleConfigs().reachDisplay;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);
        drawStyledTextBox(el, st, ComboReachState.getReachText(preview), null, null, null, scaledW, scaledH, false);
    }

    private static void renderServerAddress(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.ServerAddressConfig cfg = ComRuntime.getModuleConfigs().serverAddress;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);
        String text = ServerAddressState.getDisplayAddress(preview);
        int iconTex = cfg.displayServerIcon ? ServerAddressState.getIconTextureId() : -1;
        boolean drawPlaceholderIcon = cfg.displayServerIcon && iconTex <= 0 && preview;
        if (iconTex <= 0 && !drawPlaceholderIcon) {
            drawStyledTextBox(el, st, text, null, null, null, scaledW, scaledH, false);
            return;
        }
        float s = st.scale;
        float lineH = VanillaFont.getLineHeight(s);
        float iconSize = Math.max(8.0f * s, lineH + 1.0f * s);
        float gap = 3.0f * s;
        float textW = VanillaFont.getWidth(text, s);
        float padX = st.showBackground ? 4.0f * s : 1.0f * s;
        float padY = st.showBackground ? 3.0f * s : 1.0f * s;
        float contentW = iconSize + gap + textW;
        float boxW = st.showBackground && st.staticWidth ? Math.max(contentW + padX * 2.0f, st.bgWidth * s) : (contentW + padX * 2.0f);
        float boxH = st.showBackground && st.staticHeight ? Math.max(iconSize + padY * 2.0f, st.bgHeight * s) : (Math.max(iconSize, lineH) + padY * 2.0f);
        float x = el.getX(scaledW, boxW);
        float y = el.getY(scaledH, boxH);
        if (x + boxW > scaledW) x = Math.max(0.0f, scaledW - boxW);
        if (y + boxH > scaledH) y = Math.max(0.0f, scaledH - boxH);
        el.setRenderedBounds(x, y, boxW, boxH);
        drawBgAndBorder(x, y, boxW, boxH, st);
        float ix = x + (boxW - contentW) * 0.5f;
        float iy = y + (boxH - iconSize) * 0.5f;
        if (iconTex > 0) {
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
            org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, iconTex);
            org.lwjgl.opengl.GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            org.lwjgl.opengl.GL11.glBegin(org.lwjgl.opengl.GL11.GL_QUADS);
            org.lwjgl.opengl.GL11.glTexCoord2f(0.0f, 0.0f); org.lwjgl.opengl.GL11.glVertex2f(ix, iy);
            org.lwjgl.opengl.GL11.glTexCoord2f(0.0f, 1.0f); org.lwjgl.opengl.GL11.glVertex2f(ix, iy + iconSize);
            org.lwjgl.opengl.GL11.glTexCoord2f(1.0f, 1.0f); org.lwjgl.opengl.GL11.glVertex2f(ix + iconSize, iy + iconSize);
            org.lwjgl.opengl.GL11.glTexCoord2f(1.0f, 0.0f); org.lwjgl.opengl.GL11.glVertex2f(ix + iconSize, iy);
            org.lwjgl.opengl.GL11.glEnd();
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
        } else {
            ComGL.drawModuleIcon("server_address", ix + iconSize * 0.5f, iy + iconSize * 0.5f, iconSize, parseArgb(st.textColor, 0xFFFFFFFF));
        }
        drawText(text, ix + iconSize + gap, y + (boxH - lineH) * 0.5f, s, parseArgb(st.textColor, 0xFFFFFFFF), st.textShadow);
    }

    private static void renderSaturationHud(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.SaturationConfig cfg = ComRuntime.getModuleConfigs().saturation;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);
        float satVal = preview ? 5.0f : SaturationState.saturationLevel;
        String text = String.format(java.util.Locale.US, "Saturation: %.1f", Float.valueOf(satVal));
        drawStyledTextBox(el, st, text, null, null, null, scaledW, scaledH, false);
    }

    private static void renderBossBar(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.BossBarConfig cfg = ComRuntime.getModuleConfigs().bossBar;
        float s = cfg.useMcGuiScale ? 1.0f : cfg.scale;
        el.setScale(s);
        String name = preview && !BossBarState.active ? "Ender Dragon" : BossBarState.bossName;
        float pct = preview && !BossBarState.active ? 1.0f : BossBarState.healthScale;
        if (!cfg.renderHealth && !cfg.renderText) {
            return;
        }
        float barW = 182.0f * s;
        float barH = 5.0f * s;
        float textH = cfg.renderText ? (VanillaFont.getLineHeight(s) + 1.0f * s) : 0.0f;
        float totalH = textH + (cfg.renderHealth ? barH : 0.0f);
        float x = cfg.lockToVanillaPosition ? (scaledW - barW) * 0.5f : el.getX(scaledW, barW);
        float y = cfg.lockToVanillaPosition ? 3.0f : el.getY(scaledH, totalH);
        if (x + barW > scaledW) x = Math.max(0.0f, scaledW - barW);
        if (y + totalH > scaledH) y = Math.max(0.0f, scaledH - totalH);
        el.setRenderedBounds(x, y, barW, Math.max(8.0f * s, totalH));
        if (cfg.renderText) {
            float tw = VanillaFont.getWidth(name, s);
            drawText(name, x + (barW - tw) * 0.5f, y, s, 0xFFFFFFFF, true);
        }
        if (cfg.renderHealth) {
            float by = y + textH;
            if (!cfg.useCustomBossBar && drawVanillaBossBar(x, by, s, pct)) {
                return;
            }
            int fillCol = cfg.useCustomBossBar ? parseArgb(cfg.bossBarColor, 0xFFF249F2) : 0xFFE846E8;
            int bgCol = 0xFF281828;
            int rimCol = 0xFF000000;
            ComGL.drawRect(x - 0.5f * s, by - 0.5f * s, barW + 1.0f * s, barH + 1.0f * s, rimCol);
            ComGL.drawRect(x, by, barW, barH, bgCol);
            float fw = barW * Math.max(0.0f, Math.min(1.0f, pct));
            if (fw > 0.0f) {
                ComGL.drawRect(x, by, fw, barH, fillCol);
                ComGL.drawRect(x, by, fw, Math.max(1.0f, barH * 0.35f), 0x44FFFFFF);
            }
        }
    }

    private static boolean drawVanillaBossBar(float x, float y, float s, float pct) {
        int tex = BossBarState.iconsTexture > 0 ? BossBarState.iconsTexture : ClientAssets.texture("assets/minecraft/textures/gui/icons.png");
        if (tex <= 0) {
            return false;
        }
        drawBossBarPart(tex, x, y, s, 182, 74);
        drawBossBarPart(tex, x, y, s, 182, 74);
        drawBossBarPart(tex, x, y, s, Math.min(182, (int) (pct * 183.0f)), 79);
        return true;
    }

    private static void drawBossBarPart(int tex, float x, float y, float s, int w, int v) {
        if (w > 0) {
            ClientAssets.drawTexture(tex, x, y, w * s, 5.0f * s, 0.0f, v / 256.0f, w / 256.0f, (v + 5) / 256.0f, 1.0f);
        }
    }

    private static void renderActionBar(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.ActionBarConfig cfg = ComRuntime.getModuleConfigs().actionBar;
        float s = (!cfg.lockToVanillaPosition && cfg.useMinecraftGuiScale) ? 1.0f : cfg.scale;
        el.setScale(s);
        String text = preview && ActionBarState.currentText.isEmpty() ? "Action Bar Message" : ActionBarState.currentText;
        if (text.isEmpty()) {
            return;
        }
        float tw = VanillaFont.getWidth(text, s);
        float th = VanillaFont.getLineHeight(s);
        float x = cfg.lockToVanillaPosition ? (scaledW - tw) * 0.5f : el.getX(scaledW, tw);
        float y = cfg.lockToVanillaPosition ? (scaledH - 68.0f) : el.getY(scaledH, th);
        if (x + tw > scaledW) x = Math.max(0.0f, scaledW - tw);
        if (y + th > scaledH) y = Math.max(0.0f, scaledH - th);
        el.setRenderedBounds(x, y, Math.max(20.0f * s, tw), Math.max(8.0f * s, th));
        drawText(text, x, y, s, 0xFFFFFFFF, cfg.textShadow);
    }

    private static void renderF3Display(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.F3DisplayConfig cfg = ComRuntime.getModuleConfigs().f3Display;
        float s = cfg.scale;
        el.setScale(s);
        float alpha = preview ? 1.0f : F3DisplayState.getAnimAlpha(F3DisplayState.debugScreenOpen);
        if (alpha <= 0.01f) {
            return;
        }
        int ai = Math.max(0, Math.min(255, Math.round(alpha * 255.0f)));
        int labelCol = (ai << 24) | (parseArgb(cfg.labelColor, 0xFFFFFFFF) & 0x00FFFFFF);
        int valueCol = (ai << 24) | (parseArgb(cfg.valueColor, 0xFFFFFFFF) & 0x00FFFFFF);
        java.util.List<String> lines = new java.util.ArrayList<String>();
        if (cfg.gameInfo) {
            if (cfg.showMcVersion) {
                lines.add("Minecraft " + ComRuntime.getMcVersion() + (cfg.showClientBrand ? " (Com Client)" : ""));
            }
            if (cfg.showFps) {
                lines.add((preview && ComRuntime.getCurrentFps() <= 0 ? 144 : ComRuntime.getCurrentFps()) + " fps");
            }
            if (cfg.showServerInfo) {
                lines.add("Server: " + ServerAddressState.getDisplayAddress(preview));
            }
        }
        if (cfg.playerInfo) {
            if (cfg.showCoords) {
                lines.add(String.format(java.util.Locale.US, "XYZ: %.1f / %.1f / %.1f",
                    Double.valueOf(ModuleSnapshots.posX),
                    Double.valueOf(ModuleSnapshots.posY),
                    Double.valueOf(ModuleSnapshots.posZ)));
            }
            if (cfg.showFacing) {
                lines.add("Facing: " + ModuleSnapshots.getCardinalDirection(ModuleSnapshots.yaw));
            }
            if (cfg.showLight) {
                F3Info.addPlayer(lines, preview);
            }
        }
        if (cfg.worldInfo) {
            if (cfg.showChunk) {
                F3Info.addChunk(lines);
            }
            if (cfg.showBiome && !ModuleSnapshots.biomeName.isEmpty()) {
                lines.add("Biome: " + ModuleSnapshots.biomeName);
            }
            if (cfg.showDay) {
                lines.add("Day: " + ModuleSnapshots.getDisplayDay());
            }
            if (cfg.showEntities) {
                F3Info.addEntities(lines, preview);
            }
        }
        if (cfg.systemSpecs) {
            if (cfg.showJava) {
                lines.add("Java: " + System.getProperty("java.version"));
            }
            if (cfg.showMemory) {
                Runtime rt = Runtime.getRuntime();
                long used = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
                long max = rt.maxMemory() / (1024L * 1024L);
                lines.add("Mem: " + used + "MB / " + max + "MB");
            }
            if (cfg.showDisplay) {
                F3Info.addDisplay(lines);
            }
        }
        if (cfg.targetInfo) {
            F3Info.addTarget(lines, preview);
        }
        if (lines.isEmpty()) {
            lines.add("F3 Display");
        }
        float lineH = VanillaFont.getLineHeight(s) + 1.5f * s;
        float maxW = 0.0f;
        for (int i = 0; i < lines.size(); i++) {
            maxW = Math.max(maxW, VanillaFont.getWidth(lines.get(i), s));
        }
        float boxW = maxW + 6.0f * s;
        float boxH = lines.size() * lineH + 4.0f * s;
        float x = el.getX(scaledW, boxW);
        float y = el.getY(scaledH, boxH);
        if (x + boxW > scaledW) x = Math.max(0.0f, scaledW - boxW);
        if (y + boxH > scaledH) y = Math.max(0.0f, scaledH - boxH);
        el.setRenderedBounds(x, y, boxW, boxH);
        if (cfg.showBackground) {
            int bgA = Math.round(0x70 * alpha);
            ComGL.drawRect(x, y, boxW, boxH, bgA << 24);
        }
        float cy = y + 2.0f * s;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int colon = line.indexOf(": ");
            if (colon > 0 && labelCol != valueCol) {
                String l = line.substring(0, colon + 2);
                String v = line.substring(colon + 2);
                drawText(l, x + 3.0f * s, cy, s, labelCol, cfg.textShadow);
                drawText(v, x + 3.0f * s + VanillaFont.getWidth(l, s), cy, s, valueCol, cfg.textShadow);
            } else {
                drawText(line, x + 3.0f * s, cy, s, labelCol, cfg.textShadow);
            }
            cy += lineH;
        }
    }
}