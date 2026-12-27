package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.input.Keyboard;

public final class FreelookState {
    private static boolean active = false;
    private static boolean keyWasDown = false;
    private static int savedPerspective = 0;
    private static boolean savedSmoothCam = false;
    private static float cameraYaw = 0.0f;
    private static float cameraPitch = 0.0f;

    private FreelookState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("freelook");
    }

    public static ModuleConfigs.FreelookConfig cfg() {
        return ComRuntime.getModuleConfigs().freelook;
    }

    public static boolean isActive() {
        return active && isEnabled();
    }

    public static float getCameraYaw() {
        return cameraYaw;
    }

    public static float getCameraPitch() {
        return cameraPitch;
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

    public static void update(boolean inWorldNoGui, float playerYaw, float playerPitch, int currentPerspective, boolean currentSmoothCam) {
        if (!isEnabled() || !inWorldNoGui) {
            if (active && !isEnabled()) {
                active = false;
            }
            keyWasDown = false;
            return;
        }
        ModuleConfigs.FreelookConfig c = cfg();
        int code = 0;
        if (c.freelookKey != null && !c.freelookKey.trim().isEmpty() && !"NONE".equalsIgnoreCase(c.freelookKey.trim())) {
            code = Keyboard.getKeyIndex(c.freelookKey.trim().toUpperCase());
        }
        boolean down = code > 0 && Keyboard.isKeyDown(code);

        if (c.toggleFreelook) {
            if (down && !keyWasDown) {
                if (!active) {
                    activate(playerYaw, playerPitch, currentPerspective, currentSmoothCam);
                } else {
                    active = false;
                }
            }
        } else {
            if (down && !active) {
                activate(playerYaw, playerPitch, currentPerspective, currentSmoothCam);
            } else if (!down && active) {
                active = false;
            }
        }
        keyWasDown = down;
    }

    private static void activate(float playerYaw, float playerPitch, int currentPerspective, boolean currentSmoothCam) {
        active = true;
        savedPerspective = currentPerspective;
        savedSmoothCam = currentSmoothCam;
        cameraYaw = playerYaw;
        cameraPitch = playerPitch;
    }

    public static boolean consumeDeactivatedPerspective() {
        return !active;
    }

    public static int getSavedPerspective() {
        return savedPerspective;
    }

    public static boolean getSavedSmoothCam() {
        return savedSmoothCam;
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