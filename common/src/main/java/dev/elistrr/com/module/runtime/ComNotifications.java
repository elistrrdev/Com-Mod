package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ComSettings;
import dev.elistrr.com.render.ComGL;
import dev.elistrr.com.render.VanillaFont;

import java.util.ArrayList;
import java.util.List;

public final class ComNotifications {
    private static final class Toast {
        final String title;
        final String body;
        final int accentArgb;
        final long createdMs;
        final long expiresMs;

        Toast(String title, String body, int accentArgb, long durMs) {
            this.title = title;
            this.body = body;
            this.accentArgb = accentArgb;
            this.createdMs = System.currentTimeMillis();
            this.expiresMs = this.createdMs + durMs;
        }
    }

    private static final List<Toast> TOASTS = new ArrayList<Toast>();
    private static long lastDisconnectClickMs = 0L;
    public static String lastServerIp = "";
    public static int lastServerPort = 25565;
    public static long autoReconnectAtMs = 0L;

    private ComNotifications() {
    }

    public static void show(String title, String body, int accentArgb, long durMs) {
        synchronized (TOASTS) {
            if (TOASTS.size() >= 4) {
                TOASTS.remove(0);
            }
            TOASTS.add(new Toast(title, body, accentArgb, durMs));
        }
    }

    public static void notifyModuleToggle(String id, boolean enabled) {
        ComSettings s = ComRuntime.getProfiles().getActiveProfile().settings;
        if (!s.modToggleNotification) {
            return;
        }
        dev.elistrr.com.module.ModuleMeta meta = dev.elistrr.com.module.ModuleRegistry.findById(id);
        String name = meta != null ? meta.getName() : id;
        show(name, enabled ? "Enabled" : "Disabled", enabled ? 0xFF39C16C : 0xFFCF3A55, 2200L);
    }

    public static boolean isSmartDisconnectArmed() {
        if (lastDisconnectClickMs == 0L) {
            return false;
        }
        if (System.currentTimeMillis() - lastDisconnectClickMs <= 3000L) {
            return true;
        }
        lastDisconnectClickMs = 0L;
        return false;
    }

    public static boolean checkSmartDisconnectConfirm() {
        ComSettings s = ComRuntime.getProfiles().getActiveProfile().settings;
        if (!s.smartDisconnect) {
            lastDisconnectClickMs = 0L;
            return true;
        }
        if (isSmartDisconnectArmed()) {
            lastDisconnectClickMs = 0L;
            return true;
        }
        lastDisconnectClickMs = System.currentTimeMillis();
        return false;
    }

    public static boolean hasActive() {
        long now = System.currentTimeMillis();
        synchronized (TOASTS) {
            for (int i = TOASTS.size() - 1; i >= 0; i--) {
                if (now >= TOASTS.get(i).expiresMs) {
                    TOASTS.remove(i);
                }
            }
            return !TOASTS.isEmpty();
        }
    }

    public static void render(int scaledW, int scaledH) {
        List<Toast> snap;
        long now = System.currentTimeMillis();
        synchronized (TOASTS) {
            for (int i = TOASTS.size() - 1; i >= 0; i--) {
                if (now >= TOASTS.get(i).expiresMs) {
                    TOASTS.remove(i);
                }
            }
            if (TOASTS.isEmpty()) return;
            snap = new ArrayList<Toast>(TOASTS);
        }
        ComSettings s = ComRuntime.getProfiles().getActiveProfile().settings;
        String pos = s.notificationsPosition == null ? "Top Right" : s.notificationsPosition;
        boolean right = pos.contains("Right");
        boolean bottom = pos.contains("Bottom");
        float tw = 128.0f;
        float th = 26.0f;
        float x = right ? (scaledW - tw - 6.0f) : 6.0f;
        float baseY = bottom ? (scaledH - th - 6.0f) : 6.0f;
        for (int i = 0; i < snap.size(); i++) {
            Toast t = snap.get(i);
            float y = bottom ? (baseY - i * (th + 4.0f)) : (baseY + i * (th + 4.0f));
            ComGL.drawRoundedRect(x, y, tw, th, 2.5f, 0xCC10141A);
            ComGL.drawRect(x, y + 2.0f, 2.0f, th - 4.0f, t.accentArgb);
            VanillaFont.drawString(t.title, x + 6.0f, y + 4.0f, 0.78f, 0xFFFFFFFF, true);
            VanillaFont.drawString(t.body, x + 6.0f, y + 14.0f, 0.68f, 0xFFBBBBBB, true);
        }
    }
}