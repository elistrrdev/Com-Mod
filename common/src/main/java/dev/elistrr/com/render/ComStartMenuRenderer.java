package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.account.AccountManager;

import java.util.Arrays;

public final class ComStartMenuRenderer {
    public enum Action {
        NONE,
        SINGLEPLAYER,
        MULTIPLAYER,
        MODS,
        COSMETICS,
        OPTIONS,
        LANGUAGE,
        ACCOUNT,
        QUIT
    }

    private static final float DESIGN_W = 960.0f;
    private static final float DESIGN_H = 540.0f;
    private static final float MIN_W = 440.0f;
    private static final float MIN_H = 340.0f;
    private static final float SMALL_SCALE = 1.5f;
    private static final float BUTTON_W = 220.0f;
    private static final float BUTTON_H = 30.0f;
    private static final float ICON = 26.0f;
    private static final float ICON_GAP = 6.0f;
    private static final Action[] ICONS = {Action.MODS, Action.COSMETICS, Action.OPTIONS, Action.LANGUAGE};
    private static final float EDGE = 10.0f;
    private static final float RADIUS = 4.0f;
    private static final int GLASS = 0xD014181F;
    private static final int GLASS_HOVER = 0xF02C3442;
    private static final int FOOTER_TEXT = 0x99FFFFFF;

    private static boolean introPlayed = false;
    private static String accountName = "";

    private ComStartMenuRenderer() {
    }

    public static void render(Object mainMenu, int scaledW, int scaledH, int displayW, int displayH, int mouseX, int mouseY, String username) {
        Layout l = new Layout(scaledW, scaledH, displayW, displayH);
        float mx = l.mouseX(mouseX);
        float my = l.mouseY(mouseY);
        AccountManager.applyPending();
        String name = System.getProperty("com.account.name");
        accountName = name == null || name.trim().isEmpty() ? username : name;
        ComAccountMenu account = accountMenu(l);
        Action hover = account.covers(mx, my) ? Action.NONE : l.actionAt(mx, my);

        ComBackground.draw(mainMenu, scaledW, scaledH, displayW, displayH);
        ComGL.beginOverlayF(l.w, l.h, displayW, displayH);
        float away = introPlayed ? 0.0f : Motion.enter("main menu", 0, true);
        introPlayed = away == 0.0f;
        float fade = ComGL.beginGroup(Motion.shown(away), 0.0f, away * 10.0f);
        try {
            ComGL.drawLogo(l.centerX - 1.0f, l.top + 42.0f, 133.6f, 0xFFFFFFFF);

            drawButton(l, l.playY, "Singleplayer", hover == Action.SINGLEPLAYER);
            drawButton(l, l.playY + BUTTON_H + ICON_GAP, "Multiplayer", hover == Action.MULTIPLAYER);

            drawIconButton(l, Action.MODS, "Mods", hover);
            drawIconButton(l, Action.COSMETICS, "Cosmetics", hover);
            drawIconButton(l, Action.OPTIONS, "Options", hover);
            drawIconButton(l, Action.LANGUAGE, "Language", hover);

            ComGL.drawRoundedRect(l.quitX, EDGE, ICON, ICON, RADIUS, hover == Action.QUIT ? ComConstants.COLOR_DISABLED : GLASS);
            ComGL.drawCloseIcon(l.quitX + ICON * 0.5f, EDGE + ICON * 0.5f, 3.4f, 0.9f, hover == Action.QUIT ? 0xFFFFFFFF : 0xFFC9D0DC);

            float footerY = l.h - 9.0f - 10.5f;
            ComFont.regular().drawString(ComConstants.NAME + " " + version(), EDGE, footerY, 10.5f, FOOTER_TEXT);
            ComFont.regular().drawRightString(ComConstants.COPYRIGHT_LINE, l.w - EDGE, footerY, 10.5f, FOOTER_TEXT);
            account.draw(mx, my);
        } finally {
            ComGL.endGroup(fade);
            ComGL.endOverlay();
        }
    }

    public static Action handleClick(int scaledW, int scaledH, int displayW, int displayH, int mouseX, int mouseY, int button) {
        if (button != 0) {
            return Action.NONE;
        }
        Layout l = new Layout(scaledW, scaledH, displayW, displayH);
        float mx = l.mouseX(mouseX);
        float my = l.mouseY(mouseY);
        ComAccountMenu account = accountMenu(l);
        boolean covered = account.covers(mx, my);
        if (account.click(mx, my)) {
            return Action.ACCOUNT;
        }
        return covered ? Action.NONE : l.actionAt(mx, my);
    }

    public static boolean handleKey(int keyCode) {
        return ComAccountMenu.handleKey(keyCode);
    }

    private static ComAccountMenu accountMenu(Layout l) {
        return new ComAccountMenu(l.w, l.h, l.quitX - 5.0f, EDGE, ICON, accountName);
    }

    private static String version() {
        String version = System.getProperty("com.mod.version");
        return version == null || version.trim().isEmpty() ? ComConstants.VERSION : version;
    }

    private static void drawButton(Layout l, float y, String label, boolean hover) {
        ComGL.drawRoundedRect(l.playX, y, BUTTON_W, BUTTON_H, RADIUS, hover ? ComConstants.COLOR_ACCENT : 0xD914181F);
        ComFont.semibold().drawCenteredString(label, l.centerX, y + (BUTTON_H - 14.0f) * 0.5f - 0.25f, 14.0f, hover ? ComUi.TEXT_ON_ACCENT : 0xFFEEF1F6);
    }

    private static void drawIconButton(Layout l, Action action, String name, Action hovered) {
        boolean hover = action == hovered;
        float x = l.iconX(action);
        float cx = x + ICON * 0.5f;
        float cy = l.iconY + ICON * 0.5f;
        int color = hover ? 0xFFFFFFFF : 0xFFC9D0DC;
        ComGL.drawRoundedRect(x, l.iconY, ICON, ICON, RADIUS, hover ? GLASS_HOVER : GLASS);
        if (action == Action.MODS) {
            ComGL.drawModsIcon(cx, cy, 13.0f, color);
        } else if (action == Action.COSMETICS) {
            ComGL.drawHangerIcon(cx, cy, 14.5f, color);
        } else if (action == Action.OPTIONS) {
            ComGL.drawOptionsIcon(cx, cy, 14.0f, color);
        } else {
            ComGL.drawGlobeIcon(cx, cy, 13.5f, color);
        }
        if (hover) {
            float w = ComFont.semibold().getWidth(name, 10.0f) + 12.0f;
            float y = l.iconY + ICON + ICON_GAP;
            ComGL.drawRoundedRect(cx - w * 0.5f, y, w, 16.0f, RADIUS, GLASS);
            ComFont.semibold().drawCenteredString(name, cx, y + 3.0f, 10.0f, 0xFFFFFFFF);
        }
    }

    private static final class Layout {
        final float w;
        final float h;
        final float centerX;
        final float top;
        final float playX;
        final float playY;
        final float iconY;
        final float quitX;
        private final float mouseScaleX;
        private final float mouseScaleY;

        Layout(int scaledW, int scaledH, int displayW, int displayH) {
            float dw = Math.max(1, displayW);
            float dh = Math.max(1, displayH);
            float full = Math.min(dw / DESIGN_W, dh / DESIGN_H);
            float small = Math.min(SMALL_SCALE, Math.min(dw / MIN_W, dh / MIN_H));
            float scale = Math.max(full, small);
            w = dw / scale;
            h = dh / scale;
            mouseScaleX = scaledW > 0 ? w / scaledW : 1.0f;
            mouseScaleY = scaledH > 0 ? h / scaledH : 1.0f;
            centerX = w * 0.5f;
            top = h * 0.5f - 142.0f;
            playX = centerX - BUTTON_W * 0.5f;
            playY = top + 122.0f;
            iconY = top + 202.0f;
            quitX = w - EDGE - ICON;
        }

        float mouseX(int x) {
            return x * mouseScaleX;
        }

        float mouseY(int y) {
            return y * mouseScaleY;
        }

        float iconX(Action action) {
            float step = ICON + ICON_GAP;
            float left = centerX - (ICONS.length * step - ICON_GAP) * 0.5f;
            return left + Arrays.asList(ICONS).indexOf(action) * step;
        }

        Action actionAt(float mx, float my) {
            if (inside(mx, my, playX, playY, BUTTON_W, BUTTON_H)) {
                return Action.SINGLEPLAYER;
            }
            if (inside(mx, my, playX, playY + BUTTON_H + ICON_GAP, BUTTON_W, BUTTON_H)) {
                return Action.MULTIPLAYER;
            }
            for (Action action : ICONS) {
                if (inside(mx, my, iconX(action), iconY, ICON, ICON)) {
                    return action;
                }
            }
            return inside(mx, my, quitX, EDGE, ICON, ICON) ? Action.QUIT : Action.NONE;
        }

        private static boolean inside(float mx, float my, float x, float y, float w, float h) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }
    }
}