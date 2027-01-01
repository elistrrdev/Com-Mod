package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class FreelookState {
    private static boolean active = false;
    private static boolean keyWasDown = false;
    private static boolean blockedKeyWasDown = false;
    private static int savedPerspective = 0;
    private static float cameraYaw = 0.0f;
    private static float cameraPitch = 0.0f;
    private static float smoothYaw = 0.0f;
    private static float smoothPitch = 0.0f;
    private static long lastSmoothNanos = 0L;
    private static Object swappedBody = null;
    public static float bodyYaw, bodyPitch, bodyPrevYaw, bodyPrevPitch;
    public static float swapYaw, swapPitch;

    private FreelookState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("freelook") && !ServerTools.isOnHypixel();
    }

    public static ModuleConfigs.FreelookConfig cfg() {
        return ComRuntime.getModuleConfigs().freelook;
    }

    public static boolean isActive() {
        return active;
    }

    public static float getCameraYaw() {
        updateSmooth();
        return cfg().smoothCameraMovement ? smoothYaw : cameraYaw;
    }

    public static float getCameraPitch() {
        updateSmooth();
        return cfg().smoothCameraMovement ? smoothPitch : cameraPitch;
    }

    private static void updateSmooth() {
        long now = System.nanoTime();
        if (lastSmoothNanos == 0L) {
            lastSmoothNanos = now;
            return;
        }
        float dt = Math.min(0.1f, Math.max(0.0005f, (now - lastSmoothNanos) / 1_000_000_000.0f));
        lastSmoothNanos = now;
        if (cfg().smoothCameraMovement) {
            float k = 1.0f - (float) Math.exp(-18.0f * dt);
            smoothYaw += (cameraYaw - smoothYaw) * k;
            smoothPitch += (cameraPitch - smoothPitch) * k;
        } else {
            smoothYaw = cameraYaw;
            smoothPitch = cameraPitch;
        }
    }

    public static int getDesiredPerspective() {
        String mode = cfg().listMode;
        if ("FORWARD".equalsIgnoreCase(mode)) {
            return 2;
        }
        if ("FIRST".equalsIgnoreCase(mode)) {
            return 0;
        }
        return 1;
    }

    public static void update(boolean inWorldNoGui, float playerYaw, float playerPitch, int currentPerspective) {
        if (!isEnabled() || !inWorldNoGui) {
            if (active && !isEnabled()) {
                active = false;
            }
            boolean blocked = inWorldNoGui && ServerTools.isOnHypixel() && ComRuntime.isModuleEnabled("freelook") && KeyHandling.isBindDown(cfg().freelookKey);
            if (blocked && !blockedKeyWasDown) {
                ComNotifications.show("Freelook is off", "Hypixel does not allow it", 0xFFE0A030, 3000L);
            }
            blockedKeyWasDown = blocked;
            keyWasDown = false;
            return;
        }
        ModuleConfigs.FreelookConfig c = cfg();
        boolean down = KeyHandling.isBindDown(c.freelookKey);
        if (c.toggleFreelook) {
            if (down && !keyWasDown) {
                if (!active) {
                    activate(playerYaw, playerPitch, currentPerspective);
                } else {
                    active = false;
                }
            }
        } else {
            if (down && !active) {
                activate(playerYaw, playerPitch, currentPerspective);
            } else if (!down && active) {
                active = false;
            }
        }
        keyWasDown = down;
    }

    private static void activate(float playerYaw, float playerPitch, int currentPerspective) {
        active = true;
        savedPerspective = currentPerspective;
        cameraYaw = playerYaw;
        cameraPitch = playerPitch;
        smoothYaw = playerYaw;
        smoothPitch = playerPitch;
        lastSmoothNanos = System.nanoTime();
    }

    public static void beginBodySwap(Object entity, float yaw, float pitch, float prevYaw, float prevPitch, float camYaw, float camPitch) {
        swappedBody = entity;
        bodyYaw = yaw;
        bodyPitch = pitch;
        bodyPrevYaw = prevYaw;
        bodyPrevPitch = prevPitch;
        swapYaw = camYaw;
        swapPitch = camPitch;
    }

    public static void endBodySwap() {
        swappedBody = null;
    }

    public static boolean isSwappedBody(Object entity) {
        return swappedBody != null && swappedBody == entity;
    }

    public static int getSavedPerspective() {
        return savedPerspective;
    }

    public static void handleMouseDelta(float dx, float dy) {
        ModuleConfigs.FreelookConfig c = cfg();
        float yawMul = c.invertYaw ? -1.0f : 1.0f;
        float pitchMul = c.invertPitch ? 1.0f : -1.0f;
        cameraYaw += dx * 0.15f * yawMul;
        cameraPitch += dy * 0.15f * pitchMul;
        if (cameraPitch > 90.0f) cameraPitch = 90.0f;
        if (cameraPitch < -90.0f) cameraPitch = -90.0f;
    }
}