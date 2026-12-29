package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.ComDebug;
import dev.elistrr.com.account.Account;
import dev.elistrr.com.account.AccountManager;
import org.lwjgl.input.Mouse;

import java.awt.Desktop;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import java.util.List;

final class ComAccountMenu {
    private static final float HEAD = 14.0f;
    private static final float ROW = 26.0f;
    private static final float PAD = 4.0f;
    private static final float MIN_W = 176.0f;
    private static final float WINDOW_W = 250.0f;
    private static final float WINDOW_H = 138.0f;
    private static final float RADIUS = 4.0f;
    private static final int GLASS = 0xD014181F;
    private static final int GLASS_HOVER = 0xF02C3442;
    private static final int PANEL = 0xF514181F;
    private static final int ROW_HOVER = 0xFF2C3442;
    private static final int TEXT = 0xFFEEF1F6;
    private static final int SOFT = 0xFF9AA2B0;
    private static final long CONFIRM_MS = 4000L;

    private static boolean open = false;
    private static boolean copied = false;
    private static int scroll = 0;
    private static String removing = "";
    private static long removingUntil = 0L;

    private final float screenW;
    private final float screenH;
    private final float top;
    private final float height;
    private final String name;
    private final float chipX;
    private final float chipW;
    private final List<Account> accounts = AccountManager.getAccounts();
    private final int rows;
    private final float menuX;
    private final float menuY;
    private final float menuW;
    private final float windowX;
    private final float windowY;

    ComAccountMenu(float screenW, float screenH, float right, float top, float height, String username) {
        this.screenW = screenW;
        this.screenH = screenH;
        this.top = top;
        this.height = height;
        name = username == null || username.trim().isEmpty() ? "Player" : username.trim();
        chipW = 6.0f + HEAD + 7.0f + ComFont.semibold().getWidth(name, 12.0f) + 10.0f;
        chipX = right - chipW;
        menuW = Math.max(MIN_W, chipW);
        menuX = right - menuW;
        menuY = top + height + 5.0f;
        int fits = Math.max(1, (int) ((screenH - menuY - PAD * 2.0f - 26.0f) / ROW) - 1);
        rows = Math.min(accounts.size(), fits);
        scroll = Math.max(0, Math.min(accounts.size() - rows, scroll));
        windowX = (screenW - WINDOW_W) * 0.5f;
        windowY = (screenH - WINDOW_H) * 0.5f;
    }

    static boolean handleKey(int keyCode) {
        if (keyCode != 1) {
            return false;
        }
        if (isWindowOpen()) {
            AccountManager.cancelLogin();
            return true;
        }
        boolean closed = open;
        open = false;
        return closed;
    }

    private static void close() {
        open = false;
        removing = "";
    }

    private static boolean isWindowOpen() {
        return AccountManager.getLogin() != AccountManager.Login.CLOSED;
    }

    boolean covers(float mx, float my) {
        return isWindowOpen() || (open && inside(mx, my, menuX, menuY, menuW, menuH()));
    }

    private float menuH() {
        return PAD * 2.0f + (rows + 1) * ROW;
    }

    void draw(float mx, float my) {
        boolean window = isWindowOpen();
        boolean chipHover = !window && inside(mx, my, chipX, top, chipW, height);
        ComGL.drawRoundedRect(chipX, top, chipW, height, RADIUS, chipHover || open ? GLASS_HOVER : GLASS);
        drawHead(System.getProperty("com.avatar.path"), name, chipX + 6.0f, top + (height - HEAD) * 0.5f);
        ComFont.semibold().drawString(name, chipX + 13.0f + HEAD, top + (height - 12.0f) * 0.5f, 12.0f, 0xFFFFFFFF);
        if (open) {
            float away = Motion.enter("account menu", 0, true);
            float fade = ComGL.beginGroup(Motion.shown(away), 0.0f, away * -6.0f);
            try {
                drawMenu(window ? -1.0f : mx, window ? -1.0f : my);
            } finally {
                ComGL.endGroup(fade);
            }
        }
        if (window) {
            float away = Motion.enter("sign in", 0, true);
            float fade = ComGL.beginGroup(Motion.shown(away), 0.0f, 0.0f);
            try {
                ComGL.drawRect(0.0f, 0.0f, screenW, screenH, 0x90000000);
            } finally {
                ComGL.endGroup(fade);
            }
            fade = ComGL.beginGroup(Motion.shown(away), 0.0f, away * 10.0f);
            try {
                drawWindow(mx, my);
            } finally {
                ComGL.endGroup(fade);
            }
        }
    }

    private void drawMenu(float mx, float my) {
        int wheel = Mouse.isCreated() ? Mouse.getDWheel() : 0;
        if (wheel != 0) {
            scroll = Math.max(0, Math.min(accounts.size() - rows, scroll - Integer.signum(wheel)));
        }
        ComGL.drawRoundedRect(menuX, menuY, menuW, menuH(), RADIUS, PANEL);
        for (int i = 0; i < rows; i++) {
            Account account = accounts.get(i + scroll);
            float y = menuY + PAD + i * ROW;
            boolean active = AccountManager.isActive(account);
            boolean hover = inside(mx, my, menuX + PAD, y, menuW - PAD * 2.0f, ROW);
            boolean removeHover = hover && !active && mx >= removeX();
            boolean confirm = isRemoving(account);
            if (hover && !active) {
                ComGL.drawRoundedRect(menuX + PAD, y, menuW - PAD * 2.0f, ROW, 3.0f, ROW_HOVER);
            }
            drawHead(AccountManager.headPath(account), account.username, menuX + PAD + 6.0f, y + (ROW - HEAD) * 0.5f);
            String error = AccountManager.getError(account);
            String label = confirm ? "Remove?" : account.username;
            float textX = menuX + PAD + 13.0f + HEAD;
            float textW = removeX() - 3.0f - textX;
            float textY = error.isEmpty() || confirm ? y + (ROW - 12.0f) * 0.5f : y + 3.0f;
            ComFont.semibold().drawString(ComUi.fit(ComFont.semibold(), label, textW, 12.0f), textX, textY, 12.0f, confirm ? ComUi.DISABLED_HOVER : active || hover ? 0xFFFFFFFF : TEXT);
            if (!error.isEmpty() && !confirm) {
                ComFont.medium().drawString(ComUi.fit(error, textW, 8.5f), textX, y + 15.0f, 8.5f, ComUi.DISABLED_HOVER);
            }
            float markX = removeX() + 9.0f;
            float markY = y + ROW * 0.5f;
            if (AccountManager.isSwitching(account)) {
                drawSpinner(markX, markY, 4.5f);
            } else if (active) {
                ComGL.drawCheckIcon(markX, markY, 11.0f, ComConstants.COLOR_ACCENT);
            } else if (hover || confirm) {
                ComGL.drawCloseIcon(markX, markY, 2.8f, 0.9f, removeHover || confirm ? ComUi.DISABLED_HOVER : SOFT);
            }
        }
        float addY = addY();
        boolean hover = inside(mx, my, menuX + PAD, addY, menuW - PAD * 2.0f, ROW);
        if (hover) {
            ComGL.drawRoundedRect(menuX + PAD, addY, menuW - PAD * 2.0f, ROW, 3.0f, ROW_HOVER);
        }
        float plusX = menuX + PAD + 6.0f + HEAD * 0.5f;
        float plusY = addY + ROW * 0.5f;
        int color = hover ? 0xFFFFFFFF : TEXT;
        ComGL.drawRoundedRect(plusX - 4.0f, plusY - 0.6f, 8.0f, 1.2f, 0.6f, color);
        ComGL.drawRoundedRect(plusX - 0.6f, plusY - 4.0f, 1.2f, 8.0f, 0.6f, color);
        ComFont.semibold().drawString("Add account", menuX + PAD + 13.0f + HEAD, addY + (ROW - 12.0f) * 0.5f, 12.0f, color);
    }

    private void drawWindow(float mx, float my) {
        float cx = screenW * 0.5f;
        ComGL.drawRoundedRect(windowX, windowY, WINDOW_W, WINDOW_H, 6.0f, 0xFF14181F);
        ComFont.semibold().drawCenteredString("Sign in with Microsoft", cx, windowY + 13.0f, 13.0f, 0xFFFFFFFF);
        ComGL.drawCloseIcon(windowX + WINDOW_W - 15.0f, windowY + 15.0f, 3.2f, 0.9f, overClose(mx, my) ? 0xFFFFFFFF : SOFT);
        AccountManager.Login login = AccountManager.getLogin();
        if (login == AccountManager.Login.LOADING) {
            drawSpinner(cx, windowY + 78.0f, 9.0f);
            return;
        }
        boolean failed = login == AccountManager.Login.FAILED;
        if (failed) {
            ComFont.medium().drawCenteredString(ComUi.fit(AccountManager.getMessage(), WINDOW_W - 24.0f, 12.0f), cx, windowY + 58.0f, 12.0f, ComUi.DISABLED_HOVER);
        } else {
            int left = AccountManager.getSecondsLeft();
            ComFont.bold().drawCenteredString(AccountManager.getUserCode(), cx, windowY + 38.0f, 26.0f, 0xFFFFFFFF);
            ComFont.medium().drawCenteredString(left / 60 + ":" + (left % 60 < 10 ? "0" : "") + left % 60, cx, windowY + 73.0f, 10.0f, SOFT);
        }
        String label = failed ? "Retry" : copied ? "Code copied" : "Copy code and open browser";
        ComUi.accentButton(windowX + 14.0f, buttonY(), WINDOW_W - 28.0f, 28.0f, label, 12.5f, overButton(mx, my));
    }

    boolean click(float mx, float my) {
        if (isWindowOpen()) {
            return clickWindow(mx, my);
        }
        if (inside(mx, my, chipX, top, chipW, height)) {
            open = !open;
            removing = "";
            if (open) {
                scroll = 0;
                AccountManager.reload();
            }
            return true;
        }
        if (!open) {
            return false;
        }
        if (!covers(mx, my)) {
            close();
            return false;
        }
        if (!inside(mx, my, menuX + PAD, menuY + PAD, menuW - PAD * 2.0f, (rows + 1) * ROW)) {
            return false;
        }
        int row = (int) ((my - menuY - PAD) / ROW);
        if (row >= rows) {
            openWindow();
            return true;
        }
        Account account = accounts.get(row + scroll);
        if (AccountManager.isActive(account) || AccountManager.isSwitching()) {
            return false;
        }
        if (mx >= removeX()) {
            if (isRemoving(account)) {
                removing = "";
                AccountManager.remove(account);
            } else {
                removing = account.uuid;
                removingUntil = System.currentTimeMillis() + CONFIRM_MS;
            }
            return true;
        }
        removing = "";
        if (AccountManager.needsLogin(account)) {
            openWindow();
        } else {
            AccountManager.use(account);
        }
        return true;
    }

    private boolean clickWindow(float mx, float my) {
        if (overClose(mx, my)) {
            AccountManager.cancelLogin();
            return true;
        }
        if (!overButton(mx, my)) {
            return false;
        }
        if (AccountManager.getLogin() == AccountManager.Login.FAILED) {
            openWindow();
            return true;
        }
        if (AccountManager.getLogin() == AccountManager.Login.CODE) {
            copied = true;
            openBrowser(AccountManager.getUserCode(), AccountManager.getLoginPage());
            return true;
        }
        return false;
    }

    private static void openWindow() {
        open = false;
        copied = false;
        AccountManager.startLogin();
    }

    private static void openBrowser(final String code, final String page) {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(code), null);
                } catch (Throwable ex) {
                    ComDebug.log("sign-in code not copied: " + ex.getClass().getSimpleName());
                }
                try {
                    Desktop.getDesktop().browse(new URI(page));
                } catch (Throwable ex) {
                    ComDebug.log("browser not opened: " + ex.getClass().getSimpleName());
                }
            }
        }, "Com Browser");
        thread.setDaemon(true);
        thread.start();
    }

    private static void drawHead(String path, String name, float x, float y) {
        float headX = ComGL.snapPx(x);
        float headY = ComGL.snapPx(y);
        if (!ComGL.drawAvatar(path, headX, headY, HEAD)) {
            ComGL.drawRoundedRect(headX, headY, HEAD, HEAD, 2.0f, ComConstants.COLOR_ACCENT);
            ComFont.semibold().drawCenteredString(name.substring(0, 1).toUpperCase(), headX + HEAD * 0.5f, headY + 2.25f, 9.5f, ComUi.TEXT_ON_ACCENT);
        }
    }

    private static void drawSpinner(float cx, float cy, float radius) {
        float turn = System.currentTimeMillis() % 900L / 900.0f * 360.0f;
        ComGL.drawArc(cx, cy, radius, 1.5f, turn, 250.0f, ComConstants.COLOR_ACCENT);
    }

    private static boolean isRemoving(Account account) {
        return removing.equals(account.uuid) && System.currentTimeMillis() < removingUntil;
    }

    private float removeX() {
        return menuX + menuW - PAD - 21.0f;
    }

    private float addY() {
        return menuY + PAD + rows * ROW;
    }

    private float buttonY() {
        return windowY + WINDOW_H - 42.0f;
    }

    private boolean overButton(float mx, float my) {
        return inside(mx, my, windowX + 14.0f, buttonY(), WINDOW_W - 28.0f, 28.0f);
    }

    private boolean overClose(float mx, float my) {
        return inside(mx, my, windowX + WINDOW_W - 26.0f, windowY + 4.0f, 22.0f, 22.0f);
    }

    private static boolean inside(float mx, float my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}