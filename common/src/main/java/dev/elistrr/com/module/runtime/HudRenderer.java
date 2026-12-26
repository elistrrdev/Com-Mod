package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ComSettings;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.hud.HudElement;
import dev.elistrr.com.render.ComGL;
import dev.elistrr.com.render.VanillaFont;

import java.util.ArrayList;
import java.util.List;

public final class HudRenderer {
    private HudRenderer() {
    }

    public static void renderIngame(int scaledW, int scaledH, int displayW, int displayH, boolean hideGui, boolean debugInfoOpen) {
        if (hideGui) {
            return;
        }
        CrosshairRenderer.renderIngame(scaledW, scaledH, displayW, displayH);

        ComSettings gs = ComRuntime.getProfiles().getActiveProfile().settings;
        if (debugInfoOpen && !gs.showHudInF3) {
            return;
        }

        boolean drawFps = ComRuntime.isModuleEnabled("fps");
        boolean drawCps = ComRuntime.isModuleEnabled("cps");
        boolean drawTss = ComRuntime.isModuleEnabled("toggle_sneak_sprint") && ComRuntime.getModuleConfigs().toggleSprintSneak.hudEnabled;
        boolean drawArmor = ComRuntime.isModuleEnabled("armor_status") && (!ModuleSnapshots.chatOpen || ComRuntime.getModuleConfigs().armorStatus.showWhileTyping);
        boolean drawKeys = ComRuntime.isModuleEnabled("key_strokes");
        boolean drawCoords = ComRuntime.isModuleEnabled("coordinates") && (!ModuleSnapshots.chatOpen || ComRuntime.getModuleConfigs().coordinates.showWhileTyping);
        boolean drawDay = ComRuntime.isModuleEnabled("day_counter");
        boolean drawBreak = ModuleSnapshots.breakAlertUntilMs > System.currentTimeMillis() && !ModuleSnapshots.breakAlertActiveText.isEmpty();

        if (!drawFps && !drawCps && !drawTss && !drawArmor && !drawKeys && !drawCoords && !drawDay && !drawBreak) {
            return;
        }

        ComGL.beginOverlayF(scaledW, scaledH, displayW, displayH);
        try {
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
            if (drawBreak) {
                ModuleConfigs.ArmorStatusConfig ac = ComRuntime.getModuleConfigs().armorStatus;
                int col = parseArgb(ac.breakAlertColor, 0xFFFFFF55);
                float bs = 1.35f * ac.breakAlertScale;
                drawText(ModuleSnapshots.breakAlertActiveText, scaledW * 0.5f - VanillaFont.getWidth(ModuleSnapshots.breakAlertActiveText, bs) * 0.5f, scaledH * 0.38f, bs, col, true);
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
        return false;
    }

    private static void renderFps(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.FpsConfig cfg = ComRuntime.getModuleConfigs().fps;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);
        int fpsVal = preview && ComRuntime.getCurrentFps() <= 0 ? 144 : ComRuntime.getCurrentFps();
        String text = cfg.showFpsText ? (cfg.reverseOrder ? ("FPS " + fpsVal) : (fpsVal + " FPS")) : String.valueOf(fpsVal);
        drawStyledTextBox(el, st, text, null, null, null, scaledW, scaledH, false);
    }

    private static void renderCps(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.CpsConfig cfg = ComRuntime.getModuleConfigs().cps;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);
        int left = preview ? 12 : CpsTracker.getLeftCps();
        int right = preview ? 8 : CpsTracker.getRightCps();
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
            float x = el.getX(scaledW);
            float y = el.getY(scaledH);
            float s = st.scale;
            float iconBox = 14.0f * s;
            float boxW = st.showBackground && st.staticWidth ? st.bgWidth * s : iconBox + 6.0f * s;
            float boxH = st.showBackground && st.staticHeight ? st.bgHeight * s : iconBox;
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

        if (cfg.showX) parts.add(new String[]{cfg.xShowLabel ? "X: " : "", fmtCoord(xVal, cfg), cfg.xLabelColor, cfg.xTextColor});
        if (cfg.showY) parts.add(new String[]{cfg.yShowLabel ? "Y: " : "", fmtCoord(yVal, cfg), cfg.yLabelColor, cfg.yTextColor});
        if (cfg.showZ) parts.add(new String[]{cfg.zShowLabel ? "Z: " : "", fmtCoord(zVal, cfg), cfg.zLabelColor, cfg.zTextColor});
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

        float bx = el.getX(scaledW);
        float by = el.getY(scaledH);
        if (bx + totalW > scaledW) bx = Math.max(0.0f, scaledW - totalW);
        if (by + totalH > scaledH) by = Math.max(0.0f, scaledH - totalH);

        if (st.showBackground) {
            drawBgAndBorder(bx, by, totalW, totalH, st);
        }

        float cx = bx + pad;
        float cy = by + pad * 0.7f;
        for (int i = 0; i < parts.size(); i++) {
            String[] p = parts.get(i);
            int lCol = parseArgb(p[2], 0xFFFFFFFF);
            int tCol = parseArgb(p[3], 0xFFFFFFFF);
            if (!p[0].isEmpty()) {
                drawText(p[0], cx, cy, s, lCol, cfg.textShadow);
            }
            float lw = p[0].isEmpty() ? 0.0f : VanillaFont.getWidth(p[0], s);
            drawText(p[1], cx + lw, cy, s, tCol, cfg.textShadow);
            if (vertical) {
                cy += rowStep;
            } else {
                cx += lw + VanillaFont.getWidth(p[1] + "  ", s);
            }
        }
    }

    private static String fmtCoord(double v, ModuleConfigs.CoordinatesConfig cfg) {
        if (cfg.decimalCoords) {
            return String.format("%." + cfg.decimalPlaces + "f", Double.valueOf(v));
        }
        return String.valueOf((int) Math.floor(v));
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
        float x = el.getX(scaledW);
        float y = el.getY(scaledH);
        float cy = y;

        boolean arrows = cfg.replaceNamesWithArrows;
        String lw = arrows ? "^" : ModuleSnapshots.labelW;
        String la = arrows ? "<" : ModuleSnapshots.labelA;
        String ls = arrows ? "v" : ModuleSnapshots.labelS;
        String ld = arrows ? ">" : ModuleSnapshots.labelD;

        if (cfg.showMovementKeys) {
            drawKeyBox(cfg, x + box + gap, cy, box, box, lw, null, preview ? 0.0f : ModuleSnapshots.keyFade[0], s);
            cy += box + gap;
            drawKeyBox(cfg, x, cy, box, box, la, null, preview ? 0.0f : ModuleSnapshots.keyFade[1], s);
            drawKeyBox(cfg, x + box + gap, cy, box, box, ls, null, preview ? 0.0f : ModuleSnapshots.keyFade[2], s);
            drawKeyBox(cfg, x + (box + gap) * 2.0f, cy, box, box, ld, null, preview ? 0.0f : ModuleSnapshots.keyFade[3], s);
            cy += box + gap;
        }
        if (cfg.showClicks) {
            float btnW = (totalW - gap) * 0.5f;
            float btnH = box * 0.92f;
            int lCps = preview ? 8 : CpsTracker.getLeftCps();
            int rCps = preview ? 5 : CpsTracker.getRightCps();
            String lSub = cfg.showLmbCps ? (lCps + " CPS") : null;
            String rSub = cfg.showRmbCps ? (rCps + " CPS") : null;
            String lLbl = cfg.showClickCountsOnly ? (lCps + " CPS") : "LMB";
            String rLbl = cfg.showClickCountsOnly ? (rCps + " CPS") : "RMB";
            if (cfg.showClickCountsOnly) {
                lSub = null;
                rSub = null;
            }
            drawKeyBox(cfg, x, cy, btnW, btnH, lLbl, lSub, preview ? 0.0f : ModuleSnapshots.keyFade[5], s);
            drawKeyBox(cfg, x + btnW + gap, cy, btnW, btnH, rLbl, rSub, preview ? 0.0f : ModuleSnapshots.keyFade[6], s);
            cy += btnH + gap;
        }
        if (cfg.showSpaceBar) {
            float sbH = Math.max(8.0f * s, 10.0f * s * cfg.spacebarThickness);
            drawKeyBox(cfg, x, cy, totalW, sbH, "-----", null, preview ? 0.0f : ModuleSnapshots.keyFade[4], s);
            cy += sbH + gap;
        }
        if (cfg.showMouseTracker) {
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
        }
    }

    private static void drawKeyBox(ModuleConfigs.KeyStrokesConfig cfg, float x, float y, float w, float h, String main, String sub, float pressFade, float s) {
        int bgOff = parseArgb(cfg.bgColor, 0x6F000000);
        int bgOn = parseArgb(cfg.bgColorPressed, 0x6FFFFFFF);
        int fgOff = parseArgb(cfg.textColor, 0xFFFFFFFF);
        int fgOn = parseArgb(cfg.textColorPressed, 0xFF000000);
        int bg = lerpArgb(bgOff, bgOn, pressFade);
        int fg = lerpArgb(fgOff, fgOn, pressFade);
        float r = cfg.roundedCorners ? 2.5f * s : 0.0f;
        ComGL.drawRoundedRect(x, y, w, h, r, bg);
        if (cfg.border && cfg.borderThickness > 0.01f) {
            ComGL.drawRoundedOutline(x, y, w, h, r, cfg.borderThickness * s, parseArgb(cfg.borderColor, 0xFFFFFFFF));
        }
        float mainScale = 0.92f * s;
        float mainH = VanillaFont.getLineHeight(mainScale);
        if (sub != null && !sub.isEmpty()) {
            float subScale = 0.62f * s;
            drawText(main, x + (w - VanillaFont.getWidth(main, mainScale)) * 0.5f, y + h * 0.5f - mainH * 0.85f, mainScale, fg, cfg.textShadow);
            drawText(sub, x + (w - VanillaFont.getWidth(sub, subScale)) * 0.5f, y + h * 0.5f + 0.8f * s, subScale, fg, cfg.textShadow);
        } else {
            drawText(main, x + (w - VanillaFont.getWidth(main, mainScale)) * 0.5f, y + (h - mainH) * 0.5f, mainScale, fg, cfg.textShadow);
        }
    }

    private static void renderArmorStatus(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.ArmorStatusConfig cfg = ComRuntime.getModuleConfigs().armorStatus;
        float s = cfg.scale;
        el.setScale(s);
        List<ModuleSnapshots.ItemSlot> slots = new ArrayList<ModuleSnapshots.ItemSlot>();
        if (preview) {
            String[] names = {"Diamond Boots", "Diamond Legs", "Diamond Chest", "Diamond Helm", "Diamond Sword"};
            int[] maxD = {429, 495, 528, 363, 1561};
            int[] curD = {60, 120, 40, 15, 220};
            boolean[] inc = {cfg.showBoots, cfg.showLeggings, cfg.showChestplate, cfg.showHelmet, cfg.showHeldItem};
            for (int i = 0; i < 5; i++) {
                if (!inc[i]) continue;
                ModuleSnapshots.ItemSlot fake = new ModuleSnapshots.ItemSlot();
                fake.present = true;
                fake.name = names[i];
                fake.count = 1;
                fake.damageable = true;
                fake.damage = curD[i];
                fake.maxDamage = maxD[i];
                slots.add(fake);
            }
        } else {
            boolean[] inc = {cfg.showHeldItem, cfg.showBoots, cfg.showLeggings, cfg.showChestplate, cfg.showHelmet};
            for (int i = 0; i < 5; i++) {
                if (!inc[i]) continue;
                ModuleSnapshots.ItemSlot slot = ModuleSnapshots.ARMOR_SLOTS[i];
                if (slot.present) slots.add(slot);
            }
        }
        if (slots.isEmpty() && !(cfg.protection && (!cfg.onlyShowInInventory || ModuleSnapshots.inventoryOpen))) {
            return;
        }

        boolean horiz = "Horizontal".equalsIgnoreCase(cfg.listMode);
        float iconS = 16.0f * s;
        float step = 20.0f * s;
        float x = el.getX(scaledW);
        float y = el.getY(scaledH);
        float ts = 0.88f * s;
        float fs = VanillaFont.getLineHeight(ts);
        float cx = x;
        float cy = y;

        String pos = cfg.damagePosition == null ? "Auto" : cfg.damagePosition;
        if ("Auto".equalsIgnoreCase(pos)) {
            pos = x > scaledW * 0.5f ? "Left" : "Right";
        }

        if (cfg.style.showBackground && !slots.isEmpty()) {
            float bgW = horiz ? slots.size() * 44.0f * s : 64.0f * s;
            float bgH = horiz ? 24.0f * s : slots.size() * step;
            drawBgAndBorder(x - 2.0f * s, y - 2.0f * s, bgW, bgH, cfg.style);
        }

        for (int i = 0; i < slots.size(); i++) {
            ModuleSnapshots.ItemSlot slot = slots.get(i);
            float ix = cx;
            float iy = cy;
            if ("Left".equalsIgnoreCase(pos) && !horiz) {
                ix = cx + 38.0f * s;
            } else if ("Top".equalsIgnoreCase(pos)) {
                iy = cy + fs + 1.0f * s;
            }

            if (slot.nativeStack != null && ModuleSnapshots.itemIconDrawer != null) {
                ModuleSnapshots.itemIconDrawer.draw(slot.nativeStack, ix, iy, s, cfg.showGlint);
            } else {
                ComGL.drawRoundedRect(ix + 1.0f * s, iy + 1.0f * s, iconS - 2.0f * s, iconS - 2.0f * s, 2.0f * s, 0x553B485C);
                ComGL.drawRoundedOutline(ix + 1.0f * s, iy + 1.0f * s, iconS - 2.0f * s, iconS - 2.0f * s, 2.0f * s, 0.7f, 0xAA759EE5);
            }

            if (cfg.showDurabilityBar && slot.damageable && !slot.unbreakable && slot.maxDamage > 0) {
                float pct = Math.max(0.0f, Math.min(1.0f, (slot.maxDamage - slot.damage) / (float) slot.maxDamage));
                float bw = 13.0f * s;
                float bh = 1.6f * s;
                ComGL.drawRect(ix + 1.5f * s, iy + iconS - 2.2f * s, bw, bh, 0xFF000000);
                ComGL.drawRect(ix + 1.5f * s, iy + iconS - 2.2f * s, bw * pct, bh, durabilityColor(cfg, pct * 100.0f));
            }

            if (cfg.itemCount && slot.count > 1) {
                String cText = String.valueOf(slot.count);
                float cScale = 0.78f * s;
                drawText(cText, ix + iconS - VanillaFont.getWidth(cText, cScale), iy + iconS - VanillaFont.getLineHeight(cScale), cScale, 0xFFFFFFFF, cfg.textShadow);
            }

            boolean isArmor = i > 0 || preview;
            boolean showDmg = !"None".equalsIgnoreCase(cfg.damageDisplayType)
                && slot.damageable
                && (!slot.unbreakable || !cfg.hideUnbreakableDamage)
                && (isArmor ? cfg.showArmorDamage : cfg.showItemDamage)
                && slot.maxDamage > 0;
            String label = "";
            int textCol = parseArgb(cfg.defaultDamageColor, 0xFFFFFFFF);
            if (showDmg) {
                int rem = Math.max(0, slot.maxDamage - slot.damage);
                float pct = (rem * 100.0f) / slot.maxDamage;
                if ("Percent".equalsIgnoreCase(cfg.damageDisplayType)) {
                    label = Math.round(pct) + "%";
                } else {
                    label = cfg.showMaxDamage ? (rem + "/" + slot.maxDamage) : String.valueOf(rem);
                }
                if (!cfg.staticDamageColors) {
                    textCol = durabilityColor(cfg, pct);
                }
            }
            if (cfg.itemName && slot.name != null && !slot.name.isEmpty()) {
                label = label.isEmpty() ? slot.name : (slot.name + " " + label);
            }

            if (!label.isEmpty()) {
                float tw = VanillaFont.getWidth(label, ts);
                float tx = ix + iconS + 3.0f * s;
                float ty = iy + (iconS - fs) * 0.5f;
                if ("Left".equalsIgnoreCase(pos)) {
                    tx = ix - tw - 3.0f * s;
                } else if ("Top".equalsIgnoreCase(pos)) {
                    tx = ix + (iconS - tw) * 0.5f;
                    ty = iy - fs - 1.5f * s;
                } else if ("Bottom".equalsIgnoreCase(pos)) {
                    tx = ix + (iconS - tw) * 0.5f;
                    ty = iy + iconS + 1.5f * s;
                }
                drawText(label, tx, ty, ts, textCol, cfg.textShadow);
            }

            if (horiz) {
                cx += (label.isEmpty() ? 20.0f : 48.0f) * s;
            } else {
                cy += (("Top".equalsIgnoreCase(pos) || "Bottom".equalsIgnoreCase(pos)) ? 26.0f : 20.0f) * s;
            }
        }

        if (cfg.protection && (!cfg.onlyShowInInventory || ModuleSnapshots.inventoryOpen || preview)) {
            int pLvl = preview ? 8 : ModuleSnapshots.protectionLevel;
            String pText = "Prot " + pLvl;
            float pScale = 0.9f * cfg.protectionScale;
            float pH = VanillaFont.getLineHeight(pScale);
            float pW = VanillaFont.getWidth(pText, pScale) + 6.0f;
            if (cfg.protectionBg) {
                ComGL.drawRect(x, cy + 2.0f, pW, pH + 4.0f, 0x6F000000);
            }
            drawText(pText, x + 3.0f, cy + 4.0f, pScale, parseArgb(cfg.protectionTextColor, 0xFFFFFFFF), cfg.protectionShadow);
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
        float x = el.getX(scaledW);
        float y = el.getY(scaledH);
        if (x + boxW > scaledW) x = Math.max(0.0f, scaledW - boxW);
        if (y + boxH > scaledH) y = Math.max(0.0f, scaledH - boxH);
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
        if (r > 0.1f) ComGL.drawRoundedRect(x, y, w, h, r, bgCol);
        else ComGL.drawRect(x, y, w, h, bgCol);
        if (st.border && st.borderThickness > 0.01f) {
            ComGL.drawRoundedOutline(x, y, w, h, r, st.borderThickness * st.scale, parseArgb(st.borderColor, 0x9F000000));
        }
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
        for (HudElement el : ComRuntime.getHud().getAll()) {
            if (el.getModuleId().equals(id)) return el;
        }
        return null;
    }

    public static int parseArgb(String raw, int fallback) {
        if (raw == null) return fallback;
        String s = raw.trim();
        if (s.startsWith("#")) s = s.substring(1);
        try {
            if (s.length() == 6) return (int) (0xFF000000L | Long.parseLong(s, 16));
            if (s.length() == 8) return (int) Long.parseLong(s, 16);
        } catch (NumberFormatException ignored) {
        }
        return fallback;
    }
}