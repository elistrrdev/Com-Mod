package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.animation.RingAnimator;
import dev.elistrr.com.hud.HudElement;
import dev.elistrr.com.hud.HudLayoutManager;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.util.List;

public final class ComHudEditorRenderer {
    private static final float DOT_SIZE = 6.0f;
    private static final float ICON_BOX = 11.0f;
    private static final float MODS_BTN_W = 82.0f;
    private static final float MODS_BTN_H = 22.0f;
    private static final float COSMETICS_X = MODS_BTN_W * 0.5f + 6.0f;
    private static final float DRAG_START = 2.0f;

    private static HudElement draggingElement = null;
    private static boolean resizing = false;
    private static boolean dragStarted = false;
    private static boolean movedFreely = false;
    private static float pressX = 0.0f;
    private static float pressY = 0.0f;
    private static float dragOffsetX = 0.0f;
    private static float dragOffsetY = 0.0f;
    private static float resizeStartMouseX = 0.0f;
    private static float resizeStartMouseY = 0.0f;
    private static float resizeStartScale = 1.0f;
    private static float resizeAnchorX = 0.0f;
    private static float resizeAnchorY = 0.0f;
    private static boolean resizeRight = true;
    private static boolean resizeBottom = true;

    private ComHudEditorRenderer() {
    }

    public static void resetInteraction() {
        draggingElement = null;
        resizing = false;
        dragStarted = false;
        ComRuntime.getHud().clearSnapLines();
    }

    public static void render(int scaledW, int scaledH, int displayW, int displayH, int mouseX, int mouseY) {
        if (dragStarted && !resizing && movedFreely != Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) {
            mouseDragged(scaledW, scaledH, mouseX, mouseY, 0);
        }
        ComGL.beginOverlayF(scaledW, scaledH, displayW, displayH);
        try {
            ComGL.drawBorder(0.0f, 0.0f, scaledW, scaledH, 0.0f, 0xB83CE0D8);

            HudLayoutManager hud = ComRuntime.getHud();
            if (hud.getSnapLineX() >= 0.0f) {
                ComGL.drawLine(Math.min(hud.getSnapLineX(), scaledW - ComGL.linePx()), 0.0f, scaledH, true, 0xCC3CE0D8);
            }
            if (hud.getSnapLineY() >= 0.0f) {
                ComGL.drawLine(0.0f, Math.min(hud.getSnapLineY(), scaledH - ComGL.linePx()), scaledW, false, 0xCC3CE0D8);
            }

            List<HudElement> visible = hud.getVisibleElements();
            for (HudElement el : visible) {
                drawHudElement(el, scaledW, scaledH, mouseX, mouseY, true);
            }

            float cx = scaledW * 0.5f;
            float cy = scaledH * 0.5f;
            float gapDeg = RingAnimator.getGapAngleDegrees(System.currentTimeMillis());
            float fade = ComGL.beginGroup(Motion.shown(Motion.enter("hud editor", 0, true)), 0.0f, 0.0f);
            ComGL.drawOscillatingRing(cx, cy - 30.0f, 20.0f, 2.0f, gapDeg, ComConstants.COLOR_ACCENT);
            ComGL.drawLogo(cx, cy - 30.0f, 26.0f, 0xFFFFFFFF);
            ComFont.bold().drawCenteredString("COM CLIENT", cx, cy - 2.0f, 10.5f, 0xFFFFFFFF);

            float bx = cx - MODS_BTN_W * 0.5f;
            float by = cy + 16.0f;
            boolean overMods = hit(mouseX, mouseY, bx, by, MODS_BTN_W, MODS_BTN_H);
            drawMenuBox(bx, by, MODS_BTN_W, overMods);
            ComFont.semibold().drawCenteredString("MODS", cx, by + (MODS_BTN_H - 9.5f) * 0.5f, 9.5f, overMods ? 0xFFFFFFFF : 0xFFE6EAF0);
            boolean overCosmetics = hit(mouseX, mouseY, cx + COSMETICS_X, by, MODS_BTN_H, MODS_BTN_H);
            drawMenuBox(cx + COSMETICS_X, by, MODS_BTN_H, overCosmetics);
            ComGL.drawHangerIcon(cx + COSMETICS_X + MODS_BTN_H * 0.5f, by + MODS_BTN_H * 0.5f, 12.5f, overCosmetics ? 0xFFFFFFFF : 0xFFE6EAF0);
            ComGL.endGroup(fade);
        } finally {
            ComGL.endOverlay();
        }
    }

    public static void renderBehindMenu(int scaledW, int scaledH, int mouseX, int mouseY, float[] panel) {
        boolean interactive = !hit(mouseX, mouseY, panel[0], panel[1], panel[2], panel[3]);
        for (HudElement el : ComRuntime.getHud().getVisibleElements()) {
            boolean covered = el.hasRenderedBounds()
                && el.getRenderX(scaledW) >= panel[0] && el.getRenderX(scaledW) + el.getRenderW() <= panel[0] + panel[2]
                && el.getRenderY(scaledH) >= panel[1] && el.getRenderY(scaledH) + el.getRenderH() <= panel[1] + panel[3];
            if (covered) {
                GL11.glColorMask(false, false, false, false);
            }
            try {
                drawHudElement(el, scaledW, scaledH, mouseX, mouseY, interactive && !covered);
            } finally {
                if (covered) {
                    GL11.glColorMask(true, true, true, true);
                }
            }
        }
        ComCursor.hover(interactive && elementAt(scaledW, scaledH, mouseX, mouseY) != null);
    }

    public static boolean openFromMenu(int scaledW, int scaledH, int mouseX, int mouseY) {
        if (elementAt(scaledW, scaledH, mouseX, mouseY) == null) {
            return false;
        }
        ComGuiState.setView(ComGuiState.View.HUD_EDITOR);
        mouseClicked(scaledW, scaledH, mouseX, mouseY, 0);
        return true;
    }

    private static HudElement elementAt(int scaledW, int scaledH, int mouseX, int mouseY) {
        List<HudElement> visible = ComRuntime.getHud().getVisibleElements();
        for (int i = visible.size() - 1; i >= 0; i--) {
            HudElement el = visible.get(i);
            SmartBounds sb = computeSmartBounds(el.getRenderX(scaledW), el.getRenderY(scaledH), el.getRenderW(), el.getRenderH(), scaledW, scaledH);
            if (el.hit(mouseX, mouseY, scaledW, scaledH) || hitSmartControls(sb, mouseX, mouseY)) {
                return el;
            }
        }
        return null;
    }

    private static void drawHudElement(HudElement el, int scaledW, int scaledH, int mouseX, int mouseY, boolean interactive) {
        boolean customPreview = dev.elistrr.com.module.runtime.HudRenderer.renderEditorPreview(el, scaledW, scaledH);
        float x = customPreview ? el.getRenderX(scaledW) : el.getX(scaledW);
        float y = customPreview ? el.getRenderY(scaledH) : el.getY(scaledH);
        float w = customPreview ? el.getRenderW() : el.getWidth();
        float h = customPreview ? el.getRenderH() : el.getHeight();
        SmartBounds sb = computeSmartBounds(x, y, w, h, scaledW, scaledH);

        float modsBtnX = scaledW * 0.5f - MODS_BTN_W * 0.5f;
        float modsBtnY = scaledH * 0.5f + 16.0f;
        boolean hoverModsBtn = hit(mouseX, mouseY, modsBtnX, modsBtnY, MODS_BTN_W, MODS_BTN_H) || hit(mouseX, mouseY, scaledW * 0.5f + COSMETICS_X, modsBtnY, MODS_BTN_H, MODS_BTN_H);
        boolean hover = draggingElement == el || (interactive && !hoverModsBtn && (hit(mouseX, mouseY, x, y, w, h) || hitSmartControls(sb, mouseX, mouseY)));
        if (customPreview) {
            float pad = "tab_editor".equals(el.getModuleId()) ? el.getScale() : 0.0f;
            ComGL.drawBorder(x - pad, y - pad, w + pad * 2.0f, h + pad * 2.0f, 0.0f, hover ? 0xE63CE0D8 : 0x5520242A);
        } else {
            el.setRenderedBounds(x, y, w, h);
            ComGL.drawRect(x, y, w, h, hover ? 0x889BA3A8 : 0x48383E46);
            ComGL.drawBorder(x, y, w, h, 0.0f, hover ? 0xE6141618 : 0x8020242A);

            String[] lines = el.getPreviewLines();
            float lineH = Math.max(6.5f, (h - 4.0f) / Math.max(1, lines.length));
            float textScale = Math.min(el.getScale(), Math.max(0.45f, (lineH - 1.5f) / 8.0f));
            for (int i = 0; i < lines.length; i++) {
                VanillaFont.drawString(
                    lines[i],
                    x + 4.0f,
                    y + 2.5f + i * lineH,
                    textScale,
                    0xFFFFFFFF,
                    true
                );
            }
        }

        if (hover) {
            ComGL.drawRect(sb.dotX, sb.dotY, DOT_SIZE, DOT_SIZE, ComConstants.COLOR_ACCENT);
            ComGL.drawBorder(sb.dotX, sb.dotY, DOT_SIZE, DOT_SIZE, 0.0f, 0xCC111317);

            boolean hoverGear = hit(mouseX, mouseY, sb.gearX, sb.gearY, ICON_BOX, ICON_BOX);
            boolean hoverClose = hit(mouseX, mouseY, sb.closeX, sb.closeY, ICON_BOX, ICON_BOX);

            ComGL.drawGearIcon(sb.gearX + ICON_BOX * 0.5f, sb.gearY + ICON_BOX * 0.5f, 4.0f, hoverGear ? 0xFFFFFFFF : 0xFFE2E6EE);
            ComGL.drawCloseIcon(sb.closeX + ICON_BOX * 0.5f, sb.closeY + ICON_BOX * 0.5f, 3.0f, 1.5f, hoverClose ? 0xFFFF5A52 : 0xFFD9413A);
        }
    }

    private static void drawMenuBox(float x, float y, float w, boolean hover) {
        ComGL.drawRoundedRect(x, y, w, MODS_BTN_H, 4.0f, hover ? 0xB8353942 : 0x96202328);
        ComGL.drawBorder(x, y, w, MODS_BTN_H, 4.0f, hover ? 0x80FFFFFF : 0x3AFFFFFF);
    }

    public static boolean mouseClicked(int scaledW, int scaledH, int mouseX, int mouseY, int button) {
        if (button != 0) {
            return false;
        }
        float cx = scaledW * 0.5f;
        float cy = scaledH * 0.5f;
        float bx = cx - MODS_BTN_W * 0.5f;
        float by = cy + 16.0f;
        if (hit(mouseX, mouseY, bx, by, MODS_BTN_W, MODS_BTN_H)) {
            UiSound.click();
            ComGuiState.setView(ComGuiState.View.MODS);
            return true;
        }
        if (hit(mouseX, mouseY, cx + COSMETICS_X, by, MODS_BTN_H, MODS_BTN_H)) {
            UiSound.click();
            ComGuiState.setView(ComGuiState.View.COSMETICS);
            return true;
        }

        pressX = mouseX;
        pressY = mouseY;
        dragStarted = false;
        List<HudElement> visible = ComRuntime.getHud().getVisibleElements();
        for (int i = visible.size() - 1; i >= 0; i--) {
            HudElement el = visible.get(i);
            float x = el.getRenderX(scaledW);
            float y = el.getRenderY(scaledH);
            float w = el.getRenderW();
            float h = el.getRenderH();
            SmartBounds sb = computeSmartBounds(x, y, w, h, scaledW, scaledH);

            if (hit(mouseX, mouseY, sb.dotX, sb.dotY, DOT_SIZE, DOT_SIZE)) {
                draggingElement = el;
                resizing = true;
                resizeStartMouseX = mouseX;
                resizeStartMouseY = mouseY;
                resizeStartScale = el.getScale();
                resizeRight = sb.dotRight;
                resizeBottom = sb.dotBottom;
                resizeAnchorX = resizeRight ? x : x + w;
                resizeAnchorY = resizeBottom ? y : y + h;
                return true;
            }
            if (hit(mouseX, mouseY, sb.gearX, sb.gearY, ICON_BOX, ICON_BOX)) {
                ComGuiState.openModuleSettings(el.getModuleId());
                return true;
            }
            if (hit(mouseX, mouseY, sb.closeX, sb.closeY, ICON_BOX, ICON_BOX)) {
                ComRuntime.setModuleEnabled(el.getModuleId(), false);
                resetInteraction();
                return true;
            }
            if (el.hit(mouseX, mouseY, scaledW, scaledH)) {
                draggingElement = el;
                resizing = false;
                dragOffsetX = mouseX - x;
                dragOffsetY = mouseY - y;
                return true;
            }
        }
        return false;
    }

    public static void mouseDragged(int scaledW, int scaledH, int mouseX, int mouseY, int button) {
        if (draggingElement == null || button != 0) {
            return;
        }
        if (!dragStarted && Math.abs(mouseX - pressX) < DRAG_START && Math.abs(mouseY - pressY) < DRAG_START) {
            return;
        }
        dragStarted = true;
        if (resizing) {
            float dx = (mouseX - resizeStartMouseX) * (resizeRight ? 1.0f : -1.0f);
            float dy = (mouseY - resizeStartMouseY) * (resizeBottom ? 1.0f : -1.0f);
            float delta = (dx + dy) * 0.008f;
            draggingElement.setScale(resizeStartScale + delta);
            syncHudScaleToConfig(draggingElement);
            float nx = resizeRight ? resizeAnchorX : resizeAnchorX - draggingElement.getScaledRenderW();
            float ny = resizeBottom ? resizeAnchorY : resizeAnchorY - draggingElement.getScaledRenderH();
            draggingElement.setPosition(nx, ny, scaledW, scaledH);
        } else {
            String id = draggingElement.getModuleId();
            if ("tab_editor".equals(id)) {
                ComRuntime.getModuleConfigs().tabEditor.lockToVanillaPosition = false;
            } else if ("scoreboard".equals(id)) {
                ComRuntime.getModuleConfigs().scoreboard.lockToVanillaPosition = false;
            } else if ("titles".equals(id)) {
                ComRuntime.getModuleConfigs().titles.lockToVanillaPosition = false;
            } else if ("boss_bar".equals(id)) {
                ComRuntime.getModuleConfigs().bossBar.lockToVanillaPosition = false;
            } else if ("action_bar".equals(id)) {
                ComRuntime.getModuleConfigs().actionBar.lockToVanillaPosition = false;
            }
            movedFreely = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT);
            if (movedFreely) {
                ComRuntime.getHud().moveFreely(draggingElement, mouseX - dragOffsetX, mouseY - dragOffsetY, scaledW, scaledH);
            } else {
                ComRuntime.getHud().moveWithSnap(draggingElement, mouseX - dragOffsetX, mouseY - dragOffsetY, scaledW, scaledH);
            }
        }
    }

    public static void mouseReleased() {
        if (draggingElement != null && dragStarted) {
            dev.elistrr.com.ComDebug.log("HUD moved " + draggingElement.getModuleId()
                + " nx=" + draggingElement.getNx() + " ny=" + draggingElement.getNy()
                + " scale=" + draggingElement.getScale());
            ComRuntime.getHud().savePositionsToProfile();
        }
        resetInteraction();
    }

    private static void syncHudScaleToConfig(HudElement el) {
        String id = el.getModuleId();
        float sc = el.getScale();
        if ("fps".equals(id)) {
            ComRuntime.getModuleConfigs().fps.style.scale = sc;
        } else if ("cps".equals(id)) {
            ComRuntime.getModuleConfigs().cps.style.scale = sc;
        } else if ("toggle_sneak_sprint".equals(id)) {
            ComRuntime.getModuleConfigs().toggleSprintSneak.style.scale = sc;
        } else if ("armor_status".equals(id)) {
            ComRuntime.getModuleConfigs().armorStatus.scale = sc;
        } else if ("key_strokes".equals(id)) {
            ComRuntime.getModuleConfigs().keyStrokes.scale = sc;
        } else if ("coordinates".equals(id)) {
            ComRuntime.getModuleConfigs().coordinates.scale = sc;
            ComRuntime.getModuleConfigs().coordinates.style.scale = sc;
        } else if ("day_counter".equals(id)) {
            ComRuntime.getModuleConfigs().dayCounter.style.scale = sc;
        } else if ("potion_effects".equals(id)) {
            ComRuntime.getModuleConfigs().potionEffects.style.scale = sc;
        } else if ("direction_hud".equals(id)) {
            ComRuntime.getModuleConfigs().directionHud.scale = sc;
            ComRuntime.getModuleConfigs().directionHud.style.scale = sc;
        } else if ("scoreboard".equals(id)) {
            ComRuntime.getModuleConfigs().scoreboard.scale = sc;
        } else if ("titles".equals(id)) {
            ComRuntime.getModuleConfigs().titles.scale = sc;
        } else if ("tab_editor".equals(id)) {
            ComRuntime.getModuleConfigs().tabEditor.scale = sc;
        } else if ("item_counter".equals(id)) {
            ComRuntime.getModuleConfigs().itemCounter.scale = sc;
            ComRuntime.getModuleConfigs().itemCounter.style.scale = sc;
        } else if ("potion_counter".equals(id)) {
            ComRuntime.getModuleConfigs().potionCounter.scale = sc;
            ComRuntime.getModuleConfigs().potionCounter.style.scale = sc;
        } else if ("clock".equals(id)) {
            ComRuntime.getModuleConfigs().clock.style.scale = sc;
        } else if ("memory_usage".equals(id)) {
            ComRuntime.getModuleConfigs().memoryUsage.style.scale = sc;
        } else if ("combo_counter".equals(id)) {
            ComRuntime.getModuleConfigs().comboCounter.style.scale = sc;
        } else if ("reach_display".equals(id)) {
            ComRuntime.getModuleConfigs().reachDisplay.style.scale = sc;
        } else if ("server_address".equals(id)) {
            ComRuntime.getModuleConfigs().serverAddress.style.scale = sc;
        } else if ("saturation".equals(id)) {
            ComRuntime.getModuleConfigs().saturation.style.scale = sc;
        } else if ("boss_bar".equals(id)) {
            ComRuntime.getModuleConfigs().bossBar.scale = sc;
        } else if ("ping".equals(id)) {
            ComRuntime.getModuleConfigs().ping.scale = sc;
        } else if ("action_bar".equals(id)) {
            ComRuntime.getModuleConfigs().actionBar.scale = sc;
        } else if ("f3_display".equals(id)) {
            ComRuntime.getModuleConfigs().f3Display.scale = sc;
        }
    }

    private static SmartBounds computeSmartBounds(float x, float y, float w, float h, int scaledW, int scaledH) {
        float elCx = x + w * 0.5f;
        float elCy = y + h * 0.5f;
        boolean onRight = elCx > scaledW * 0.5f;
        boolean onBottom = elCy > scaledH * 0.5f;

        boolean dotRight = !onRight;
        boolean dotBottom = !onBottom;

        float dotX = dotRight ? (x + w - DOT_SIZE * 0.45f) : (x - DOT_SIZE * 0.55f);
        float dotY = dotBottom ? (y + h - DOT_SIZE * 0.45f) : (y - DOT_SIZE * 0.55f);
        dotX = Math.max(0.0f, Math.min(scaledW - DOT_SIZE, dotX));
        dotY = Math.max(0.0f, Math.min(scaledH - DOT_SIZE, dotY));

        float gearX;
        float gearY;
        float closeX;
        float closeY;
        if (h < 22.0f || onRight) {
            float totalW = ICON_BOX * 2.0f + 2.0f;
            float startX = Math.max(2.0f, Math.min(scaledW - totalW - 2.0f, elCx - totalW * 0.5f));
            float belowY = y + h + 2.0f;
            float iconY = (belowY + ICON_BOX <= scaledH - 1.0f) ? belowY : Math.max(1.0f, y - ICON_BOX - 2.0f);
            gearX = startX;
            gearY = iconY;
            closeX = startX + ICON_BOX + 2.0f;
            closeY = iconY;
        } else {
            gearX = x + 2.0f;
            gearY = y + 2.0f;
            closeX = x + w - ICON_BOX - 2.0f;
            closeY = y + 2.0f;
        }

        return new SmartBounds(dotX, dotY, dotRight, dotBottom, gearX, gearY, closeX, closeY);
    }

    private static boolean hitSmartControls(SmartBounds sb, int mx, int my) {
        return hit(mx, my, sb.dotX, sb.dotY, DOT_SIZE, DOT_SIZE)
            || hit(mx, my, sb.gearX, sb.gearY, ICON_BOX, ICON_BOX)
            || hit(mx, my, sb.closeX, sb.closeY, ICON_BOX, ICON_BOX);
    }

    private static boolean hit(int mx, int my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static final class SmartBounds {
        final float dotX, dotY;
        final boolean dotRight, dotBottom;
        final float gearX, gearY;
        final float closeX, closeY;

        SmartBounds(float dotX, float dotY, boolean dotRight, boolean dotBottom, float gearX, float gearY, float closeX, float closeY) {
            this.dotX = dotX;
            this.dotY = dotY;
            this.dotRight = dotRight;
            this.dotBottom = dotBottom;
            this.gearX = gearX;
            this.gearY = gearY;
            this.closeX = closeX;
            this.closeY = closeY;
        }
    }
}