package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.Visuals17State;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bfn", remap = false)
public abstract class ItemRendererMixin {
    private static boolean comIrInit = false;
    private static Field fItemToRender;
    private static Field fMc;
    private static Field fPlayer;
    private static Method mGetItem;
    private static Method mGetSwing;
    private static Method mTransformFirstPerson;
    private static Method mRotate;
    private static Method mTranslate;
    private static Method mScale;
    private static Class<?> cSword;
    private static Class<?> cBow;
    private static Class<?> cFishingRod;
    private static Class<?> cPotion;
    private static Class<?> cFood;
    private static Class<?> cCarpet;
    private static Method mGetBlockFromItem;

    private static void ensureReflect() throws Exception {
        if (comIrInit) {
            return;
        }
        Class<?> ir = Class.forName("bfn");
        Class<?> mc = Class.forName("ave");
        Class<?> player = Class.forName("bet");
        Class<?> stack = Class.forName("zx");
        Class<?> gl = Class.forName("bfl");
        Class<?> block = Class.forName("afh");
        Class<?> item = Class.forName("zw");
        fItemToRender = ir.getDeclaredField("d");
        fItemToRender.setAccessible(true);
        fMc = ir.getDeclaredField("c");
        fMc.setAccessible(true);
        fPlayer = mc.getField("h");
        mGetItem = stack.getMethod("b");
        mGetSwing = player.getMethod("l", float.class);
        mTransformFirstPerson = ir.getDeclaredMethod("b", float.class, float.class);
        mTransformFirstPerson.setAccessible(true);
        mRotate = gl.getMethod("b", float.class, float.class, float.class, float.class);
        mTranslate = gl.getMethod("b", float.class, float.class, float.class);
        mScale = gl.getMethod("a", float.class, float.class, float.class);
        mGetBlockFromItem = block.getMethod("a", item);
        cSword = Class.forName("aay");
        cBow = Class.forName("yt");
        cFishingRod = Class.forName("zq");
        cPotion = Class.forName("aai");
        cFood = Class.forName("zs");
        cCarpet = Class.forName("aks");
        comIrInit = true;
    }

    private static float comCurrentSwing = 0.0f;

    @Inject(method = "a(F)V", at = @At("HEAD"), remap = false)
    private void comCaptureSwing(float partialTicks, CallbackInfo ci) {
        try {
            ensureReflect();
            Object mc = fMc.get(this);
            Object p = mc == null ? null : fPlayer.get(mc);
            comCurrentSwing = p == null ? 0.0f : ((Float) mGetSwing.invoke(p, Float.valueOf(partialTicks))).floatValue();
        } catch (Throwable ignored) {
            comCurrentSwing = 0.0f;
        }
    }

    @Redirect(
        method = "a(F)V",
        at = @At(value = "INVOKE", target = "Lbfn;b(FF)V"),
        remap = false
    )
    private void comRedirectTransform(@Coerce Object self, float equipProgress, float swingProgress) {
        try {
            ensureReflect();
            Object stack = fItemToRender.get(self);
            Object item = stack == null ? null : mGetItem.invoke(stack);
            float effectiveSwing = swingProgress;
            if (effectiveSwing == 0.0f && comCurrentSwing > 0.0f && Visuals17State.oldBlockHitting() && item != null) {
                boolean allow = (cSword.isInstance(item) && Visuals17State.oldSwords())
                    || (cBow.isInstance(item) && Visuals17State.oldBows())
                    || (cPotion.isInstance(item) && Visuals17State.oldPotions())
                    || (cFood.isInstance(item) && Visuals17State.oldFood());
                if (allow) {
                    effectiveSwing = comCurrentSwing;
                }
            }
            mTransformFirstPerson.invoke(self, Float.valueOf(equipProgress), Float.valueOf(effectiveSwing));
            if (Visuals17State.oldItemTransforms() && item != null) {
                if (cFishingRod.isInstance(item) && Visuals17State.oldFishingRods()) {
                    mTranslate.invoke(null, Float.valueOf(0.08f), Float.valueOf(-0.027f), Float.valueOf(-0.33f));
                    mScale.invoke(null, Float.valueOf(0.93f), Float.valueOf(1.0f), Float.valueOf(1.0f));
                } else if (cSword.isInstance(item) && Visuals17State.oldSwords()) {
                    mTranslate.invoke(null, Float.valueOf(0.0f), Float.valueOf(0.04f), Float.valueOf(0.0f));
                    mRotate.invoke(null, Float.valueOf(-2.0f), Float.valueOf(0.0f), Float.valueOf(1.0f), Float.valueOf(0.0f));
                } else if (cCarpet.isInstance(mGetBlockFromItem.invoke(null, item)) && Visuals17State.oldCarpets()) {
                    mTranslate.invoke(null, Float.valueOf(0.0f), Float.valueOf(-0.22f), Float.valueOf(0.0f));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "d()V", at = @At("HEAD"), remap = false)
    private void comOldBlockPose(CallbackInfo ci) {
        if (!Visuals17State.oldBlockHitting() || !Visuals17State.oldSwords()) {
            return;
        }
        try {
            ensureReflect();
            mTranslate.invoke(null, Float.valueOf(-0.14142136f), Float.valueOf(0.08f), Float.valueOf(0.14142136f));
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "f(F)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOverlayFireHeight(float partialTicks, CallbackInfo ci) {
        if (dev.elistrr.com.module.runtime.OverlayState.hideFireOverlay()) {
            ci.cancel();
            return;
        }
        float h = dev.elistrr.com.module.runtime.OverlayState.fireOverlayHeight();
        if (h <= 0.01f) {
            ci.cancel();
            return;
        }
        if (h < 0.999f) {
            org.lwjgl.opengl.GL11.glPushMatrix();
            org.lwjgl.opengl.GL11.glTranslatef(0.0f, (h - 1.0f) * 0.45f, 0.0f);
            comFirePushed = true;
        } else {
            comFirePushed = false;
        }
    }

    private static boolean comFirePushed = false;

    @Inject(method = "f(F)V", at = @At("RETURN"), remap = false)
    private void comOverlayFireHeightEnd(float partialTicks, CallbackInfo ci) {
        if (comFirePushed) {
            comFirePushed = false;
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }
}