package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ComSettings;
import net.java.games.input.Component;
import net.java.games.input.Controller;
import net.java.games.input.ControllerEnvironment;
import net.java.games.input.Event;
import net.java.games.input.EventQueue;
import net.java.games.input.RawInputEnvironmentPlugin;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.List;

public final class RawMouse {
    private static final Mc.F DELTA_X = Mc.f("avf.a", "bbg.a");
    private static final Mc.F DELTA_Y = Mc.f("avf.b", "bbg.b");
    private static final int HIGH_RATE = 1500;
    private static final int WARN_SECONDS = 3;
    private static final long MEASURE_LIMIT_MS = 120000L;

    private static final Object LOCK = new Object();
    private static Thread thread;
    private static volatile boolean ready = false;
    private static volatile boolean failed = false;
    private static volatile boolean rateChecked = false;
    private static volatile int detectedRate = 0;
    private static double rawX = 0.0;
    private static double rawY = 0.0;
    private static boolean wasRaw = false;

    private RawMouse() {
    }

    private static ComSettings settings() {
        return ComRuntime.getProfiles().getActiveProfile().settings;
    }

    public static void onMouseHelper(Object helper) {
        boolean want = settings().rawMouseInput;
        if (want || (settings().highPollingRateWarning && !rateChecked)) {
            start();
        }
        if (want && ready && !failed) {
            int mx;
            int my;
            synchronized (LOCK) {
                mx = (int) rawX;
                my = (int) rawY;
                rawX -= mx;
                rawY -= my;
            }
            if (wasRaw) {
                DELTA_X.set(helper, Integer.valueOf(mx));
                DELTA_Y.set(helper, Integer.valueOf(-my));
            }
            wasRaw = true;
        } else {
            wasRaw = false;
        }
    }

    public static void resetPending() {
        synchronized (LOCK) {
            rawX = 0.0;
            rawY = 0.0;
        }
    }

    public static int takeHighRate() {
        int v = detectedRate;
        detectedRate = 0;
        return v;
    }

    private static void start() {
        if (failed || (thread != null && thread.isAlive())) {
            return;
        }
        thread = new Thread(new Runnable() {
            @Override
            public void run() {
                loop();
            }
        }, "Com raw mouse");
        thread.setDaemon(true);
        thread.setPriority(Thread.MAX_PRIORITY - 1);
        thread.start();
    }

    private static List<Controller> openMice() throws Exception {
        List<Controller> mice;
        try {
            mice = openMice(new RawInputEnvironmentPlugin());
        } catch (Throwable ex) {
            mice = new ArrayList<Controller>();
        }
        return mice.isEmpty() ? openMice(ControllerEnvironment.getDefaultEnvironment()) : mice;
    }

    private static List<Controller> openMice(ControllerEnvironment env) {
        List<Controller> mice = new ArrayList<Controller>();
        for (Controller c : env.getControllers()) {
            if (c.getType() == Controller.Type.MOUSE) {
                c.setEventQueueSize(256);
                c.poll();
                drain(c.getEventQueue());
                mice.add(c);
            }
        }
        return mice;
    }

    private static void drain(EventQueue queue) {
        Event e = new Event();
        while (queue.getNextEvent(e)) {
            continue;
        }
    }

    private static void loop() {
        try {
            List<Controller> mice = openMice();
            if (mice.isEmpty()) {
                failed = true;
                ComDebug.log("raw mouse input: no mouse found, normal input stays active");
                return;
            }
            ComDebug.log("raw mouse input ready, mice=" + mice.size());
            ready = true;
            Event event = new Event();
            long windowStart = System.currentTimeMillis();
            long measureStart = windowStart;
            long lastStamp = 0L;
            int packets = 0;
            int highSeconds = 0;
            while (settings().rawMouseInput || (settings().highPollingRateWarning && !rateChecked)) {
                boolean grabbed = Mouse.isCreated() && Mouse.isGrabbed();
                for (int i = 0; i < mice.size(); i++) {
                    Controller mouse = mice.get(i);
                    if (!mouse.poll()) {
                        continue;
                    }
                    EventQueue queue = mouse.getEventQueue();
                    while (queue.getNextEvent(event)) {
                        Component.Identifier id = event.getComponent().getIdentifier();
                        boolean isX = id == Component.Identifier.Axis.X;
                        if (!isX && id != Component.Identifier.Axis.Y) {
                            continue;
                        }
                        if (event.getNanos() != lastStamp) {
                            lastStamp = event.getNanos();
                            packets++;
                        }
                        if (grabbed) {
                            synchronized (LOCK) {
                                if (isX) {
                                    rawX += event.getValue();
                                } else {
                                    rawY += event.getValue();
                                }
                            }
                        }
                    }
                }
                long now = System.currentTimeMillis();
                if (!rateChecked && now - windowStart >= 1000L) {
                    int rate = (int) (packets * 1000L / Math.max(1L, now - windowStart));
                    highSeconds = rate >= HIGH_RATE ? highSeconds + 1 : 0;
                    if (highSeconds >= WARN_SECONDS) {
                        detectedRate = rate;
                        rateChecked = true;
                    } else if (now - measureStart > MEASURE_LIMIT_MS) {
                        rateChecked = true;
                    }
                    packets = 0;
                    windowStart = now;
                }
                Thread.sleep(1L);
            }
        } catch (Throwable ex) {
            failed = true;
            ComDebug.log("raw mouse input unavailable, normal input stays active: " + ex);
        } finally {
            ready = false;
        }
    }
}