package dev.elistrr.com.render;

import dev.elistrr.com.ComRuntime;

import java.util.HashMap;
import java.util.Map;

final class Motion {
    private static final double ENTER_MS = 240.0;
    private static final double FOLLOW_MS = 220.0;
    private static final double MAX_STEP_MS = 34.0;
    private static final double GONE_MS = 250.0;
    private static final Map<String, Glide> GLIDES = new HashMap<String, Glide>();
    private static double clock = 0.0;
    private static double lastReal = 0.0;

    private Motion() {
    }

    static float follow(String key, float target) {
        return follow(key, target, true);
    }

    static float follow(String key, float target, boolean glide) {
        if (!isEnabled()) {
            return target;
        }
        double real = tick();
        Glide g = GLIDES.get(key);
        if (g == null) {
            g = new Glide();
            GLIDES.put(key, g);
        }
        if (!glide || real - g.seen > GONE_MS) {
            g.from = target;
            g.to = target;
        } else if (g.to != target) {
            g.from = g.value(FOLLOW_MS);
            g.to = target;
            g.start = clock;
        }
        g.seen = real;
        return g.value(FOLLOW_MS);
    }

    static float enter(String key, float id, boolean first) {
        return enter(key, id, first, ENTER_MS);
    }

    static float enter(String key, float id, boolean first, double ms) {
        if (!isEnabled()) {
            return 0.0f;
        }
        double real = tick();
        Glide g = GLIDES.get(key);
        boolean appeared = g == null || real - g.seen > GONE_MS;
        if (g == null) {
            g = new Glide();
            GLIDES.put(key, g);
        }
        if (appeared || g.id != id) {
            g.from = appeared && !first ? 0.0f : (appeared || id > g.id ? 1.0f : -1.0f);
            g.to = 0.0f;
            g.id = id;
            g.start = clock;
        }
        g.seen = real;
        return g.value(ms);
    }

    static float shown(float away) {
        float in = 1.0f - Math.abs(away);
        return in * in;
    }

    static int mix(int from, int to, float t) {
        if (t <= 0.0f) {
            return from;
        }
        if (t >= 1.0f) {
            return to;
        }
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = (from >>> shift) & 0xFF;
            int b = (to >>> shift) & 0xFF;
            out |= Math.round(a + (b - a) * t) << shift;
        }
        return out;
    }

    private static boolean isEnabled() {
        if (ComRuntime.getProfiles().getActiveProfile().settings.animations) {
            return true;
        }
        GLIDES.clear();
        return false;
    }

    private static double tick() {
        double real = System.nanoTime() / 1000000.0;
        clock += Math.max(0.0, Math.min(MAX_STEP_MS, real - lastReal));
        lastReal = real;
        return real;
    }

    private static final class Glide {
        float from;
        float to;
        float id;
        double start;
        double seen;

        float value(double ms) {
            float left = 1.0f - (float) Math.max(0.0, Math.min(1.0, (clock - start) / ms));
            return to + (from - to) * left * left * left;
        }
    }
}