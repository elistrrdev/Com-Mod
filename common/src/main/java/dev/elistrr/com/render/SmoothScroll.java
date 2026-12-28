package dev.elistrr.com.render;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ComSettings;

final class SmoothScroll {
    private float velocity = 0.0f;
    private long lastMs = 0L;

    float wheel(float scroll, int wheel, float baseStep, float max) {
        ComSettings s = ComRuntime.getProfiles().getActiveProfile().settings;
        float step = Math.signum(wheel) * baseStep * (Math.max(25, s.scrollingSpeed) / 100.0f);
        if (s.momentumScrolling) {
            velocity -= step * 6.0f;
            return scroll;
        }
        return Math.max(0.0f, Math.min(max, scroll - step));
    }

    float update(float scroll, float max) {
        long now = System.currentTimeMillis();
        float dt = Math.min(0.05f, (now - lastMs) / 1000.0f);
        lastMs = now;
        if (Math.abs(velocity) <= 0.5f) {
            velocity = 0.0f;
            return scroll;
        }
        float next = Math.max(0.0f, Math.min(max, scroll + velocity * dt));
        velocity *= (float) Math.pow(0.002f, dt);
        return next;
    }

    void stop() {
        velocity = 0.0f;
    }
}