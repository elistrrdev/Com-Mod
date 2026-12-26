package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.module.runtime.WaypointRenderer;
import dev.elistrr.com.module.runtime.ZoomController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;

@Mixin(targets = "blt", remap = false)
public abstract class EntityRendererMixin {
    private static boolean comErInit = false;
    private static Field fMc;
    private static Field fGameSettings;
    private static Field fSens;
    private static Field fThirdPerson;
    private static Field fRmInst;
    private static Field fRmX;
    private static Field fRmY;
    private static Field fRmZ;
    private static Field fRmYaw;
    private static Field fRmPitch;
    private static boolean comZoomStateActive = false;
    private static float comSavedSens = 0.5f;

    private static void ensureReflect() throws Exception {
        if (comErInit) {
            return;
        }
        Class<?> erClass = Class.forName("blt");
        Class<?> mcClass = Class.forName("bao");
        Class<?> gsClass = Class.forName("bbj");
        fMc = erClass.getDeclaredField("t");
        fMc.setAccessible(true);
        fGameSettings = mcClass.getField("u");
        fSens = gsClass.getField("a");
        fThirdPerson = gsClass.getField("aw");
        Class<?> rmClass = Class.forName("bnn");
        fRmInst = rmClass.getField("a");
        fRmX = rmClass.getField("b");
        fRmY = rmClass.getField("c");
        fRmZ = rmClass.getField("d");
        fRmYaw = rmClass.getField("j");
        fRmPitch = rmClass.getField("k");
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

    @Inject(method = "b(F)V", at = @At("HEAD"), remap = false)
    private void comBeforeUpdateCamera(float partialTicks, CallbackInfo ci) {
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

    @Inject(method = "b(F)V", at = @At("RETURN"), remap = false)
    private void comAfterUpdateCamera(float partialTicks, CallbackInfo ci) {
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

    @Inject(
        method = "a(FJ)V",
        at = @At(value = "INVOKE", target = "Lblt;b(FI)V"),
        remap = false
    )
    private void comRenderWaypointsWorld(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        try {
            ensureReflect();
            Object mc = fMc.get(this);
            Object rm = fRmInst.get(null);
            if (mc == null || rm == null) return;
            Object gs = fGameSettings.get(mc);
            int tp = gs == null ? 0 : fThirdPerson.getInt(gs);
            WaypointRenderer.renderWorld(
                fRmX.getDouble(null),
                fRmY.getDouble(null),
                fRmZ.getDouble(null),
                fRmYaw.getFloat(rm),
                fRmPitch.getFloat(rm),
                tp
            );
        } catch (Throwable ignored) {
        }
    }
}