package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class ZoomController {
    private static boolean toggled = false;
    private static boolean keyWasDown = false;
    private static boolean zooming = false;
    private static boolean smoothCamSaved = false;
    private static boolean savedSmoothCam = false;
    private static float scrollFactor = 1.0f;
    private static float currentMultiplier = 1.0f;
    private static long lastFrameNanos = 0L;

    private ZoomController() {
    }

    public static boolean isZooming() {
        return zooming && ComRuntime.isModuleEnabled("zoom");
    }

    public static boolean isKeyDownByName(String keyName) {
        if (keyName == null || keyName.trim().isEmpty() || "NONE".equalsIgnoreCase(keyName.trim())) {
            return false;
        }
        String k = keyName.trim().toUpperCase();
        if (k.startsWith("MOUSE") || k.startsWith("BUTTON")) {
            try {
                int idx = Integer.parseInt(k.replaceAll("[^0-9]", ""));
                return idx >= 0 && idx < Mouse.getButtonCount() && Mouse.isButtonDown(idx);
            } catch (Throwable ignored) {
                return false;
            }
        }
        int code = Keyboard.getKeyIndex(k);
        return code > 0 && Keyboard.isKeyDown(code);
    }

    public static void updateInput(boolean inWorldNoGui) {
        if (!ComRuntime.isModuleEnabled("zoom")) {
            if (zooming) {
                zooming = false;
                toggled = false;
                scrollFactor = 1.0f;
                ComDebug.log("zoom disabled -> reset");
            }
            keyWasDown = false;
            return;
        }

        ModuleConfigs.ZoomConfig cfg = ComRuntime.getModuleConfigs().zoom;
        boolean down = inWorldNoGui && isKeyDownByName(cfg.zoomKey);
        boolean prevZooming = zooming;

        if (cfg.toggleZoom) {
            if (down && !keyWasDown) {
                toggled = !toggled;
                if (toggled) {
                    scrollFactor = 1.0f;
                }
                ComDebug.log("zoom toggle -> " + toggled + " key=" + cfg.zoomKey);
            }
            zooming = inWorldNoGui && toggled;
        } else {
            toggled = false;
            zooming = down;
            if (zooming && !prevZooming) {
                scrollFactor = 1.0f;
            }
        }

        if (zooming != prevZooming) {
            ComDebug.log("zoom active=" + zooming + " level=" + cfg.zoomLevel + " smooth=" + cfg.smoothZoomInOut + " smoothCam=" + cfg.smoothCameraMovement + " scroll=" + cfg.scrollToZoom);
        }
        keyWasDown = down;
    }

    public static boolean handleScrollWheel(int wheelDelta) {
        if (!isZooming() || wheelDelta == 0) {
            return false;
        }
        ModuleConfigs.ZoomConfig cfg = ComRuntime.getModuleConfigs().zoom;
        if (!cfg.scrollToZoom) {
            return false;
        }
        float step = 0.12f * cfg.scrollZoomSpeed;
        float prev = scrollFactor;
        if (wheelDelta > 0) {
            scrollFactor = Math.max(0.15f, scrollFactor * (1.0f - step));
        } else {
            scrollFactor = Math.min(2.5f, scrollFactor * (1.0f + step));
        }
        if (Math.abs(scrollFactor - prev) > 0.001f) {
            ComDebug.log("zoom scroll delta=" + wheelDelta + " scrollFactor=" + String.format("%.3f", Float.valueOf(scrollFactor)));
        }
        return true;
    }

    public static boolean applySmoothCameraState(boolean currentGameSmoothCam) {
        if (isZooming() && ComRuntime.getModuleConfigs().zoom.smoothCameraMovement) {
            if (!smoothCamSaved) {
                savedSmoothCam = currentGameSmoothCam;
                smoothCamSaved = true;
            }
            return true;
        }
        if (smoothCamSaved) {
            smoothCamSaved = false;
            return savedSmoothCam;
        }
        return currentGameSmoothCam;
    }

    public static float getFovMultiplier() {
        long now = System.nanoTime();
        float dt = lastFrameNanos == 0L ? 0.016f : Math.min(0.1f, Math.max(0.001f, (now - lastFrameNanos) / 1_000_000_000.0f));
        lastFrameNanos = now;

        float target = 1.0f;
        boolean smooth = true;
        if (isZooming()) {
            ModuleConfigs.ZoomConfig cfg = ComRuntime.getModuleConfigs().zoom;
            smooth = cfg.smoothZoomInOut;
            float baseDiv = Math.max(1.5f, cfg.zoomLevel);
            target = Math.max(0.04f, Math.min(1.0f, (1.0f / baseDiv) * scrollFactor));
        } else if (ComRuntime.isModuleEnabled("zoom")) {
            smooth = ComRuntime.getModuleConfigs().zoom.smoothZoomInOut;
        }

        if (!smooth) {
            currentMultiplier = target;
        } else {
            float alpha = 1.0f - (float) Math.exp(-16.0f * dt);
            currentMultiplier += (target - currentMultiplier) * alpha;
            if (Math.abs(currentMultiplier - target) < 0.0005f) {
                currentMultiplier = target;
            }
        }
        return currentMultiplier;
    }

    public static float getSensitivityScale() {
        if (!isZooming()) {
            return 1.0f;
        }
        ModuleConfigs.ZoomConfig cfg = ComRuntime.getModuleConfigs().zoom;
        float ratio = Math.max(0.08f, Math.min(1.0f, currentMultiplier));
        return Math.max(0.05f, Math.min(2.0f, cfg.zoomedSensitivity * ratio));
    }

    public static boolean needsSmoothCamRestore() {
        return smoothCamSaved;
    }
}