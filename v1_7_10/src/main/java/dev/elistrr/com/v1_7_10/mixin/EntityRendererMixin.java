package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.module.runtime.ZoomController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;

@Mixin(targets = "blt", remap = false)
public abstract class EntityRendererMixin {
    private static boolean comErInit = false;
    private static Field fSens;
    private static Field fSmoothCam;

    private static void ensureReflect() throws Exception {
        if (comErInit) {
            return;
        }
        Class<?> gsClass = Class.forName("bbj");
        fSens = gsClass.getField("a");
        fSmoothCam = gsClass.getField("aB");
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

    @Redirect(
        method = "b(F)V",
        at = @At(value = "FIELD", target = "Lbbj;aB:Z"),
        remap = false
    )
    private boolean comRedirectSmoothCamera(@Coerce Object gs) {
        try {
            ensureReflect();
            boolean orig = fSmoothCam.getBoolean(gs);
            if (ZoomController.isZooming()) {
                return orig || ComRuntime.getModuleConfigs().zoom.smoothCameraMovement;
            }
            return orig;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Redirect(
        method = "b(F)V",
        at = @At(value = "FIELD", target = "Lbbj;a:F"),
        remap = false
    )
    private float comRedirectZoomSensitivity(@Coerce Object gs) {
        try {
            ensureReflect();
            return fSens.getFloat(gs) * ZoomController.getSensitivityScale();
        } catch (Throwable ignored) {
            return 0.5f;
        }
    }
}