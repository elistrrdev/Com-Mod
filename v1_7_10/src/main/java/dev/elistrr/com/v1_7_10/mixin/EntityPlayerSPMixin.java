package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.ToggleSprintSneakController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "blk", remap = false)
public abstract class EntityPlayerSPMixin {
    private static boolean comSpInit = false;
    private static Field fMc;
    private static Field fCurrentScreen;
    private static Field fGameSettings;
    private static Field fKeySprint;
    private static Field fKeySneak;
    private static Field fKeyPressed;
    private static Field fMoveInput;
    private static Field fMoveForward;
    private static Field fInputSneak;
    private static Field fInputJump;
    private static Field fCaps;
    private static Field fIsFlying;
    private static Field fFlySpeed;
    private static Method mSetSprinting;
    private static Method mIsRiding;
    private static Method mIsSprinting;
    private static Method mIsSneaking;
    private static float baseFlySpeed = 0.05f;
    private static boolean flySpeedBoosted = false;
    private static float comFlyBoost = 1.0f;

    private static void ensureReflect() throws Exception {
        if (comSpInit) {
            return;
        }
        Class<?> sp = Class.forName("blk");
        Class<?> mc = Class.forName("bao");
        Class<?> gs = Class.forName("bbj");
        Class<?> kb = Class.forName("bal");
        Class<?> mi = Class.forName("bli");
        Class<?> player = Class.forName("yz");
        Class<?> caps = Class.forName("yw");
        Class<?> entity = Class.forName("sa");
        fMc = sp.getDeclaredField("d");
        fMc.setAccessible(true);
        fCurrentScreen = mc.getField("n");
        fGameSettings = mc.getField("u");
        fKeySprint = gs.getField("af");
        fKeySneak = gs.getField("Z");
        fKeyPressed = kb.getDeclaredField("h");
        fKeyPressed.setAccessible(true);
        fMoveInput = sp.getField("c");
        fMoveForward = mi.getField("b");
        fInputSneak = mi.getField("d");
        fInputJump = mi.getField("c");
        fCaps = player.getField("bE");
        fIsFlying = caps.getField("b");
        fFlySpeed = caps.getDeclaredField("f");
        fFlySpeed.setAccessible(true);
        mSetSprinting = sp.getMethod("c", boolean.class);
        mIsRiding = entity.getMethod("am");
        mIsSneaking = entity.getMethod("an");
        mIsSprinting = entity.getMethod("ao");
        comSpInit = true;
    }

    @ModifyConstant(method = "e()V", constant = @Constant(doubleValue = 0.15), require = 2, remap = false)
    private double comBoostUpAndDown(double speed) {
        return speed * comFlyBoost;
    }

    @Inject(method = "e()V", at = @At(value = "INVOKE", target = "Lbli;a()V", shift = At.Shift.AFTER), remap = false)
    private void comToggleSprintSneakTick(CallbackInfo ci) {
        try {
            ensureReflect();
            Object mc = fMc.get(this);
            if (mc == null) {
                return;
            }
            boolean inGui = fCurrentScreen.get(mc) != null;
            Object gs = fGameSettings.get(mc);
            boolean vanillaSprint = gs != null && fKeyPressed.getBoolean(fKeySprint.get(gs));
            boolean vanillaSneak = gs != null && fKeyPressed.getBoolean(fKeySneak.get(gs));
            Object mi = fMoveInput.get(this);
            float moveFwd = mi != null ? fMoveForward.getFloat(mi) : 0.0f;
            boolean wantSneak = ToggleSprintSneakController.shouldSneak(inGui, vanillaSneak);
            if (mi != null) {
                fInputSneak.setBoolean(mi, wantSneak);
            }
            boolean wantSprint = ToggleSprintSneakController.shouldSprint(moveFwd > 0.0f, wantSneak, inGui, vanillaSprint);
            if (wantSprint && !Boolean.TRUE.equals(mIsSprinting.invoke(this))) {
                mSetSprinting.invoke(this, Boolean.TRUE);
            }
            Object caps = fCaps.get(this);
            boolean flying = caps != null && fIsFlying.getBoolean(caps);
            if (caps != null) {
                float boost = ToggleSprintSneakController.getFlyBoostMultiplier(flying, vanillaSprint);
                comFlyBoost = boost;
                if (boost > 1.0f) {
                    if (!flySpeedBoosted) {
                        baseFlySpeed = fFlySpeed.getFloat(caps);
                        flySpeedBoosted = true;
                    }
                    fFlySpeed.setFloat(caps, baseFlySpeed * boost);
                } else if (flySpeedBoosted) {
                    fFlySpeed.setFloat(caps, baseFlySpeed);
                    flySpeedBoosted = false;
                }
            }
            boolean riding = Boolean.TRUE.equals(mIsRiding.invoke(this));
            boolean descending = flying && wantSneak && (mi == null || !fInputJump.getBoolean(mi));
            boolean sprinting = Boolean.TRUE.equals(mIsSprinting.invoke(this));
            boolean sneaking = Boolean.TRUE.equals(mIsSneaking.invoke(this));
            ToggleSprintSneakController.updateHudSnapshot(flying, riding, descending, sprinting, sneaking);
        } catch (Throwable ignored) {
        }
    }
}