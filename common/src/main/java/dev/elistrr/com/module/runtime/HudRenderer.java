package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ComSettings;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.hud.HudElement;
import dev.elistrr.com.render.ComFont;
import dev.elistrr.com.render.ComGL;

public final class HudRenderer {
    private static final float FONT_SIZE = 8.0f;

    private HudRenderer() {
    }

    public static void renderIngame(int scaledW, int scaledH, int displayW, int displayH, boolean hideGui, boolean debugInfoOpen) {
        if (hideGui) {
            return;
        }
        ComSettings gs = ComRuntime.getProfiles().getActiveProfile().settings;
        if (debugInfoOpen && !gs.showHudInF3) {
            return;
        }

        boolean drawFps = ComRuntime.isModuleEnabled("fps");
        boolean drawCps = ComRuntime.isModuleEnabled("cps");
        boolean drawTss = ComRuntime.isModuleEnabled("toggle_sneak_sprint") && ComRuntime.getModuleConfigs().toggleSprintSneak.hudEnabled;
        if (!drawFps && !drawCps && !drawTss) {
            return;
        }

        ComGL.beginOverlayF(scaledW, scaledH, displayW, displayH);

        if (drawFps) {
            HudElement el = findElement("fps");
            if (el != null) {
                renderFps(el, scaledW, scaledH, false);
            }
        }
        if (drawCps) {
            HudElement el = findElement("cps");
            if (el != null) {
                renderCps(el, scaledW, scaledH, false);
            }
        }
        if (drawTss) {
            HudElement el = findElement("toggle_sneak_sprint");
            if (el != null) {
                renderToggleSprintSneak(el, scaledW, scaledH, false);
            }
        }

        ComGL.endOverlay();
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
        return false;
    }

    private static void renderFps(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.FpsConfig cfg = ComRuntime.getModuleConfigs().fps;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);

        int fpsVal = preview && ComRuntime.getCurrentFps() <= 0 ? 144 : ComRuntime.getCurrentFps();
        String text = formatFps(fpsVal, cfg);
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
            if (cfg.reverseText && !suffix.isEmpty()) {
                mainText = suffix + " " + leftPart;
            } else {
                mainText = leftPart + (suffix.isEmpty() ? "" : (" " + suffix));
            }
        }
        drawStyledTextBox(el, st, mainText, sep, tail, cfg.lineColor, scaledW, scaledH, false);
    }

    private static void renderToggleSprintSneak(HudElement el, int scaledW, int scaledH, boolean preview) {
        ModuleConfigs.ToggleSprintSneakConfig cfg = ComRuntime.getModuleConfigs().toggleSprintSneak;
        ModuleConfigs.HudStyleConfig st = cfg.style;
        el.setScale(st.scale);

        String inner = ToggleSprintSneakController.getHudText(preview);
        if (inner.isEmpty() && !preview) {
            return;
        }
        if (cfg.iconMode) {
            float x = el.getX(scaledW);
            float y = el.getY(scaledH);
            float s = st.scale;
            float iconBox = 14.0f * s;
            float boxW = st.showBackground && st.staticWidth ? st.bgWidth * s : iconBox + 6.0f * s;
            float boxH = st.showBackground && st.staticHeight ? st.bgHeight * s : iconBox;
            drawBgAndBorder(x, y, boxW, boxH, st);
            int tc = parseArgb(st.textColor, 0xFFFFFFFF);
            ComGL.drawModuleIcon("toggle_sneak_sprint", x + boxW * 0.5f, y + boxH * 0.5f, 10.5f * s, tc);
            return;
        }
        drawStyledTextBox(el, st, inner, null, null, null, scaledW, scaledH, false);
    }

    private static String formatFps(int fps, ModuleConfigs.FpsConfig cfg) {
        if (!cfg.showFpsText) {
            return String.valueOf(fps);
        }
        return cfg.reverseOrder ? ("FPS " + fps) : (fps + " FPS");
    }

    private static void drawStyledTextBox(
        HudElement el,
        ModuleConfigs.HudStyleConfig st,
        String mainText,
        String sep,
        String tail,
        String sepColorHex,
        int scaledW,
        int scaledH,
        boolean forceBg
    ) {
        float s = st.scale;
        float fontSize = FONT_SIZE * s;
        String openBr = st.showBrackets ? "[" : "";
        String closeBr = st.showBrackets ? "]" : "";

        float openW = openBr.isEmpty() ? 0.0f : ComFont.medium().getWidth(openBr, fontSize);
        float mainW = ComFont.medium().getWidth(mainText, fontSize);
        float sepW = sep == null ? 0.0f : ComFont.medium().getWidth(sep, fontSize);
        float tailW = tail == null ? 0.0f : ComFont.medium().getWidth(tail, fontSize);
        float closeW = closeBr.isEmpty() ? 0.0f : ComFont.medium().getWidth(closeBr, fontSize);
        float textW = openW + mainW + sepW + tailW + closeW;

        float padX = 4.0f * s;
        float padY = 3.0f * s;
        float autoW = textW + padX * 2.0f;
        float autoH = fontSize + padY * 2.0f;

        boolean drawBg = st.showBackground || forceBg;
        float boxW = (drawBg && st.staticWidth) ? Math.max(autoW, st.bgWidth * s) : autoW;
        float boxH = (drawBg && st.staticHeight) ? Math.max(autoH, st.bgHeight * s) : autoH;

        float x = el.getX(scaledW);
        float y = el.getY(scaledH);
        if (x + boxW > scaledW) {
            x = Math.max(0.0f, scaledW - boxW);
        }
        if (y + boxH > scaledH) {
            y = Math.max(0.0f, scaledH - boxH);
        }

        if (drawBg) {
            drawBgAndBorder(x, y, boxW, boxH, st);
        }

        float tx = x + (boxW - textW) * 0.5f;
        float ty = y + (boxH - fontSize) * 0.5f;

        int textCol = parseArgb(st.textColor, 0xFFFFFFFF);
        int bracketCol = parseArgb(st.bracketColor, textCol);
        int sepCol = sepColorHex == null ? textCol : parseArgb(sepColorHex, textCol);

        float cx = tx;
        if (!openBr.isEmpty()) {
            drawText(openBr, cx, ty, fontSize, bracketCol, st.textShadow);
            cx += openW;
        }
        drawText(mainText, cx, ty, fontSize, textCol, st.textShadow);
        cx += mainW;
        if (sep != null) {
            drawText(sep, cx, ty, fontSize, sepCol, st.textShadow);
            cx += sepW;
        }
        if (tail != null) {
            drawText(tail, cx, ty, fontSize, textCol, st.textShadow);
            cx += tailW;
        }
        if (!closeBr.isEmpty()) {
            drawText(closeBr, cx, ty, fontSize, bracketCol, st.textShadow);
        }
    }

    private static void drawBgAndBorder(float x, float y, float w, float h, ModuleConfigs.HudStyleConfig st) {
        float r = st.roundedCorners ? 3.0f * st.scale : 0.0f;
        int bgCol = parseArgb(st.bgColor, 0x6F000000);
        if (r > 0.1f) {
            ComGL.drawRoundedRect(x, y, w, h, r, bgCol);
        } else {
            ComGL.drawRect(x, y, w, h, bgCol);
        }
        if (st.border && st.borderThickness > 0.01f) {
            int bCol = parseArgb(st.borderColor, 0x9F000000);
            ComGL.drawRoundedOutline(x, y, w, h, r, st.borderThickness * st.scale, bCol);
        }
    }

    private static void drawText(String s, float x, float y, float size, int argb, boolean shadow) {
        if (shadow) {
            int alpha = (argb >>> 24) & 0xFF;
            int shAlpha = Math.max(0, Math.min(255, (alpha * 180) / 255));
            ComFont.medium().drawString(s, x + 0.65f, y + 0.65f, size, (shAlpha << 24));
        }
        ComFont.medium().drawString(s, x, y, size, argb);
    }

    public static HudElement findElement(String id) {
        for (HudElement el : ComRuntime.getHud().getAll()) {
            if (el.getModuleId().equals(id)) {
                return el;
            }
        }
        return null;
    }

    public static int parseArgb(String raw, int fallback) {
        if (raw == null) {
            return fallback;
        }
        String s = raw.trim();
        if (s.startsWith("#")) {
            s = s.substring(1);
        }
        try {
            if (s.length() == 6) {
                return (int) (0xFF000000L | Long.parseLong(s, 16));
            }
            if (s.length() == 8) {
                return (int) Long.parseLong(s, 16);
            }
        } catch (NumberFormatException ignored) {
        }
        return fallback;
    }
}