package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.HitColorState;
import dev.elistrr.com.module.runtime.Visuals17State;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Method;

@Mixin(targets = "bky", remap = false)
public abstract class LayerHeldItemMixin {
    private static boolean comHeldInit = false;
    private static Method mGetHeldItem;
    private static Method mGetItem;
    private static Method mGetUseCount;
    private static Method mTranslate;
    private static Method mRotate;
    private static Class<?> cPlayer;
    private static Class<?> cSword;

    private static void ensureReflect() throws Exception {
        if (comHeldInit) {
            return;
        }
        Class<?> living = Class.forName("pr");
        Class<?> stack = Class.forName("zx");
        Class<?> gl = Class.forName("bfl");
        cPlayer = Class.forName("wn");
        cSword = Class.forName("aay");
        mGetHeldItem = living.getMethod("bA");
        mGetItem = stack.getMethod("b");
        mGetUseCount = cPlayer.getMethod("bR");
        mTranslate = gl.getMethod("b", float.class, float.class, float.class);
        mRotate = gl.getMethod("b", float.class, float.class, float.class, float.class);
        comHeldInit = true;
    }

    @Inject(method = "a(Lpr;FFFFFFF)V", at = @At(value = "INVOKE", target = "Lbfn;a(Lpr;Lzx;Lbgr$b;)V"), remap = false)
    private void comThirdPersonTransform(@Coerce Object entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        if (!Visuals17State.oldThirdPersonItems()) {
            return;
        }
        try {
            ensureReflect();
            if (!cPlayer.isInstance(entity)) {
                return;
            }
            Object stack = mGetHeldItem.invoke(entity);
            if (stack == null) {
                return;
            }
            Object item = mGetItem.invoke(stack);
            int useCount = ((Integer) mGetUseCount.invoke(entity)).intValue();
            if (cSword.isInstance(item) && Visuals17State.oldSwords() && useCount > 0) {
                mTranslate.invoke(null, Float.valueOf(0.05f), Float.valueOf(0.0f), Float.valueOf(-0.1f));
                mRotate.invoke(null, Float.valueOf(-50.0f), Float.valueOf(0.0f), Float.valueOf(1.0f), Float.valueOf(0.0f));
                mRotate.invoke(null, Float.valueOf(-10.0f), Float.valueOf(1.0f), Float.valueOf(0.0f), Float.valueOf(0.0f));
                mRotate.invoke(null, Float.valueOf(-60.0f), Float.valueOf(0.0f), Float.valueOf(0.0f), Float.valueOf(1.0f));
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "b()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void comHeldItemHitTint(CallbackInfoReturnable<Boolean> cir) {
        if (HitColorState.shouldColorHeldItem()) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}