package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class Visuals17State {
    private static float animatedEyeHeight = 1.62f;
    private static long lastEyeTimeNanos = 0L;

    private Visuals17State() {
    }

    private static ModuleConfigs.Visuals17Config cfg() {
        return ComRuntime.getModuleConfigs().visuals17;
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("1_7_visuals");
    }

    public static boolean oldAnimations() {
        return isEnabled() && cfg().animations;
    }

    public static boolean oldGlint() {
        return oldAnimations() && cfg().glintRendering;
    }

    public static boolean oldHealthFlashing() {
        return oldAnimations() && cfg().healthFlashing;
    }

    public static boolean oldHurtCam() {
        return oldAnimations() && cfg().hurtCameraShake;
    }

    public static boolean oldSneaking() {
        return oldAnimations() && cfg().sneaking;
    }

    public static float sneakSpeed() {
        return Math.max(0.1f, Math.min(2.0f, cfg().sneakSpeed));
    }

    public static boolean oldItems() {
        return isEnabled() && cfg().items;
    }

    public static boolean oldBlockHitting() {
        return oldItems() && cfg().blockHitting;
    }

    public static boolean oldItemTransforms() {
        return oldItems() && cfg().itemTransforms;
    }

    public static boolean oldThirdPersonItems() {
        return oldItems() && cfg().thirdPersonHeldItems;
    }

    public static boolean oldSwords() {
        return oldItems() && cfg().swords;
    }

    public static boolean oldBows() {
        return oldItems() && cfg().bows;
    }

    public static boolean oldFishingRods() {
        return oldItems() && cfg().fishingRods;
    }

    public static boolean oldCarpets() {
        return oldItems() && cfg().carpets;
    }

    public static boolean oldPotions() {
        return oldItems() && cfg().potions;
    }

    public static boolean oldFood() {
        return oldItems() && cfg().food;
    }

    public static boolean useItemWhileDigging() {
        return isEnabled() && cfg().useItemWhileDigging;
    }

    public static boolean alwaysSwing() {
        return isEnabled() && cfg().alwaysSwing;
    }

    public static float smoothEyeHeight(float targetEyeHeight) {
        if (!oldSneaking()) {
            animatedEyeHeight = targetEyeHeight;
            lastEyeTimeNanos = System.nanoTime();
            return targetEyeHeight;
        }
        long now = System.nanoTime();
        float dt = lastEyeTimeNanos == 0L ? 0.016f : Math.min(0.1f, Math.max(0.001f, (now - lastEyeTimeNanos) / 1_000_000_000.0f));
        lastEyeTimeNanos = now;
        float rate = 12.0f * sneakSpeed();
        float alpha = 1.0f - (float) Math.exp(-rate * dt);
        animatedEyeHeight += (targetEyeHeight - animatedEyeHeight) * alpha;
        if (Math.abs(targetEyeHeight - animatedEyeHeight) < 0.001f) {
            animatedEyeHeight = targetEyeHeight;
        }
        return animatedEyeHeight;
    }
}