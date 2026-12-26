package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.module.runtime.Visuals17State;
import dev.elistrr.com.module.runtime.WaypointRenderer;
import dev.elistrr.com.module.runtime.ZoomController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bfk", remap = false)
public abstract class EntityRendererMixin {
    private static boolean comErInit = false;
    private static Field fMc;
    private static Field fGameSettings;
    private static Field fSens;
    private static Field fThirdPerson;
    private static Method mGetRenderManager;
    private static Field fRmX;
    private static Field fRmY;
    private static Field fRmZ;
    private static Field fRmYaw;
    private static Field fRmPitch;
    private static Method mGetEyeHeight;
    private static boolean comZoomStateActive = false;
    private static float comSavedSens = 0.5f;

    private static void ensureReflect() throws Exception {
        if (comErInit) {
            return;
        }
        Class<?> erClass = Class.forName("bfk");
        Class<?> mcClass = Class.forName("ave");
        Class<?> gsClass = Class.forName("avh");
        Class<?> entClass = Class.forName("pk");
        fMc = erClass.getDeclaredField("h");
        fMc.setAccessible(true);
        fGameSettings = mcClass.getField("t");
        fSens = gsClass.getField("a");
        fThirdPerson = gsClass.getField("aB");
        mGetRenderManager = mcClass.getMethod("af");
        Class<?> rmClass = Class.forName("biu");
        fRmX = rmClass.getField("h");
        fRmY = rmClass.getField("i");
        fRmZ = rmClass.getField("j");
        fRmYaw = rmClass.getField("e");
        fRmPitch = rmClass.getField("f");
        mGetEyeHeight = entClass.getMethod("aS");
        comErInit = true;
    }

    @Inject(method = "a(FZ)F", at = @At("RETURN"), cancellable = true, remap = false)
    private void comApplyZoomFov(float partialTicks, boolean useFOVSetting, CallbackInfoReturnable<Float> cir) {
        if (!useFOVSetting) {
            return;
        }
        float mult = ZoomController.getFovMultiplier();
        if (Math.abs(mult - 1.0f) > 0.0005f) {
            cir.setReturnValue(Float.valueOf(cir.getReturnValueF() * mult));
        }
    }

    @Inject(method = "a(FJ)V", at = @At("HEAD"), remap = false)
    private void comBeforeUpdateCamera(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        if (!ZoomController.isZooming()) {
            return;
        }
        try {
            ensureReflect();
            Object mc = fMc.get(this);
            Object gs = mc == null ? null : fGameSettings.get(mc);
            if (gs == null) {
                return;
            }
            comSavedSens = fSens.getFloat(gs);
            comZoomStateActive = true;
            if (ComRuntime.getModuleConfigs().zoom.smoothCameraMovement) {
                float smoothScale = Math.max(0.55f, Math.min(1.5f, ComRuntime.getModuleConfigs().zoom.zoomedSensitivity));
                fSens.setFloat(gs, comSavedSens * smoothScale);
            } else {
                fSens.setFloat(gs, comSavedSens * ZoomController.getSensitivityScale());
            }
        } catch (Throwable ignored) {
            comZoomStateActive = false;
        }
    }

    @Inject(method = "a(FJ)V", at = @At("RETURN"), remap = false)
    private void comAfterUpdateCamera(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        if (!comZoomStateActive) {
            return;
        }
        comZoomStateActive = false;
        try {
            ensureReflect();
            Object mc = fMc.get(this);
            Object gs = mc == null ? null : fGameSettings.get(mc);
            if (gs == null) {
                return;
            }
            fSens.setFloat(gs, comSavedSens);
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "d(F)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOldHurtCam(float partialTicks, CallbackInfo ci) {
        if (Visuals17State.oldHurtCam()) {
            ci.cancel();
        }
    }

    @Redirect(
        method = "f(F)V",
        at = @At(value = "INVOKE", target = "Lpk;aS()F"),
        remap = false
    )
    private float comSmoothSneakEyeHeight(@Coerce Object entity) {
        try {
            ensureReflect();
            float raw = ((Float) mGetEyeHeight.invoke(entity)).floatValue();
            return Visuals17State.smoothEyeHeight(raw);
        } catch (Throwable ignored) {
            return 1.62f;
        }
    }

    @Inject(
        method = "a(IFJ)V",
        at = @At(value = "INVOKE", target = "Lbfk;b(FI)V"),
        remap = false
    )
    private void comRenderWaypointsWorld(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
        try {
            ensureReflect();
            Object mc = fMc.get(this);
            if (mc == null) return;
            Object rm = mGetRenderManager.invoke(mc);
            if (rm == null) return;
            Object gs = fGameSettings.get(mc);
            int tp = gs == null ? 0 : fThirdPerson.getInt(gs);
            WaypointRenderer.renderWorld(
                fRmX.getDouble(rm),
                fRmY.getDouble(rm),
                fRmZ.getDouble(rm),
                fRmYaw.getFloat(rm),
                fRmPitch.getFloat(rm),
                tp
            );
            if (dev.elistrr.com.render.ComGL.afterOverlayHook != null) {
                dev.elistrr.com.render.ComGL.afterOverlayHook.run();
            }
        } catch (Throwable ignored) {
        }
    }
}