package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.input.Mouse;

import java.util.ArrayDeque;
import java.util.Deque;

public final class CpsTracker {
    private static final long WINDOW_MS = 1000L;
    private static final Deque<Long> LEFT_RAW = new ArrayDeque<Long>();
    private static final Deque<Long> RIGHT_RAW = new ArrayDeque<Long>();
    private static final Deque<Long> LEFT_VALID = new ArrayDeque<Long>();
    private static final Deque<Long> RIGHT_VALID = new ArrayDeque<Long>();
    private static int lastLoggedLeft = -1;
    private static int lastLoggedRight = -1;
    private static long lastLogMs = 0L;

    private CpsTracker() {
    }

    public static void recordMenuClick() {
        if (!Mouse.getEventButtonState()) {
            return;
        }
        int button = Mouse.getEventButton();
        if (button == 0) {
            recordRawLeft();
            recordValidLeft();
        } else if (button == 1) {
            recordRawRight();
            recordValidRight();
        }
    }

    public static synchronized void recordRawLeft() {
        ModuleSnapshots.lmbTapped = true;
        long now = System.currentTimeMillis();
        LEFT_RAW.addLast(Long.valueOf(now));
        prune(LEFT_RAW, now);
        maybeLog(now, "rawL");
    }

    public static synchronized void recordRawRight() {
        ModuleSnapshots.rmbTapped = true;
        long now = System.currentTimeMillis();
        RIGHT_RAW.addLast(Long.valueOf(now));
        prune(RIGHT_RAW, now);
        maybeLog(now, "rawR");
    }

    public static synchronized void recordValidLeft() {
        long now = System.currentTimeMillis();
        LEFT_VALID.addLast(Long.valueOf(now));
        prune(LEFT_VALID, now);
        maybeLog(now, "validL");
    }

    public static synchronized void recordValidRight() {
        long now = System.currentTimeMillis();
        RIGHT_VALID.addLast(Long.valueOf(now));
        prune(RIGHT_VALID, now);
        maybeLog(now, "validR");
    }

    public static synchronized int getLeftCps() {
        long now = System.currentTimeMillis();
        ModuleConfigs.CpsConfig cfg = ComRuntime.getModuleConfigs().cps;
        Deque<Long> q = cfg.ignoreCancelledClicks ? LEFT_VALID : LEFT_RAW;
        prune(q, now);
        return q.size();
    }

    public static synchronized int getRightCps() {
        long now = System.currentTimeMillis();
        ModuleConfigs.CpsConfig cfg = ComRuntime.getModuleConfigs().cps;
        Deque<Long> q = cfg.ignoreCancelledClicks ? RIGHT_VALID : RIGHT_RAW;
        prune(q, now);
        return q.size();
    }

    private static void prune(Deque<Long> q, long now) {
        long cutoff = now - WINDOW_MS;
        while (!q.isEmpty() && q.peekFirst().longValue() < cutoff) {
            q.removeFirst();
        }
    }

    private static void maybeLog(long now, String src) {
        if (!ComRuntime.isModuleEnabled("cps")) {
            return;
        }
        ModuleConfigs.CpsConfig cfg = ComRuntime.getModuleConfigs().cps;
        int l = cfg.ignoreCancelledClicks ? LEFT_VALID.size() : LEFT_RAW.size();
        int r = cfg.ignoreCancelledClicks ? RIGHT_VALID.size() : RIGHT_RAW.size();
        if ((now - lastLogMs >= 750L) && (l != lastLoggedLeft || r != lastLoggedRight)) {
            lastLoggedLeft = l;
            lastLoggedRight = r;
            lastLogMs = now;
            ComDebug.log("cps src=" + src + " L=" + l + " R=" + r + " ignoreCancelled=" + cfg.ignoreCancelledClicks);
        }
    }
}