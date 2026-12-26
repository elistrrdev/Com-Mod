package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.ToggleSprintSneakController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bew", remap = false)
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

    private static void ensureReflect() throws Exception {
        if (comSpInit) {
            return;
        }
        Class<?> sp = Class.forName("bew");
        Class<?> mc = Class.forName("ave");
        Class<?> gs = Class.forName("avh");
        Class<?> kb = Class.forName("avb");
        Class<?> mi = Class.forName("beu");
        Class<?> player = Class.forName("wn");
        Class<?> caps = Class.forName("wl");
        Class<?> entity = Class.forName("pk");
        fMc = sp.getDeclaredField("c");
        fMc.setAccessible(true);
        fCurrentScreen = mc.getField("m");
        fGameSettings = mc.getField("t");
        fKeySprint = gs.getField("ae");
        fKeySneak = gs.getField("ad");
        fKeyPressed = kb.getDeclaredField("h");
        fKeyPressed.setAccessible(true);
        fMoveInput = sp.getField("b");
        fMoveForward = mi.getField("b");
        fInputSneak = mi.getField("d");
        fInputJump = mi.getField("c");
        fCaps = player.getField("bA");
        fIsFlying = caps.getField("b");
        fFlySpeed = caps.getDeclaredField("f");
        fFlySpeed.setAccessible(true);
        mSetSprinting = sp.getMethod("d", boolean.class);
        mIsRiding = entity.getMethod("au");
        mIsSprinting = entity.getMethod("aw");
        mIsSneaking = entity.getMethod("av");
        comSpInit = true;
    }

    @ModifyVariable(method = "e(Ljava/lang/String;)V", at = @At("HEAD"), argsOnly = true, remap = false)
    private String comExpandOutgoingChat(String msg) {
        String out = dev.elistrr.com.module.runtime.ChatExtras.expandOutgoingMessage(msg);
        return out == null ? "" : out;
    }

    @Inject(method = "e(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comCancelAliasCmd(String msg, CallbackInfo ci) {
        if (msg != null && msg.isEmpty()) {
            ci.cancel();
        }
    }

    @Inject(method = "m()V", at = @At(value = "INVOKE", target = "Lbeu;a()V", shift = At.Shift.AFTER), remap = false)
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