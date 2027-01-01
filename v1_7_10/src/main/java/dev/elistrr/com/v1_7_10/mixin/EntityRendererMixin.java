package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.module.runtime.ChunkBordersState;
import dev.elistrr.com.module.runtime.FreelookState;
import dev.elistrr.com.module.runtime.FullbrightState;
import dev.elistrr.com.module.runtime.HudRenderer;
import dev.elistrr.com.module.runtime.HurtCamState;
import dev.elistrr.com.module.runtime.OverlayState;
import dev.elistrr.com.module.runtime.WaypointRenderer;
import dev.elistrr.com.module.runtime.WeatherChangerState;
import dev.elistrr.com.module.runtime.ZoomController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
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
    private static boolean comFlInit = false;
    private static Field fCurrentScreen;
    private static Field fPlayer;
    private static Field fRenderView;
    private static Field fYaw, fPitch, fPrevYaw, fPrevPitch;
    private static java.lang.reflect.Method mSetAngles;
    private static boolean comFlWasActive = false;
    private static boolean comFlSwapped = false;
    private static float comSaveYaw, comSavePitch, comSavePrevYaw, comSavePrevPitch;
    private static Object comSaveEntity;
    private static Field fGamma;
    private static Field fLightmapDirty;
    private static boolean comFbSwapped = false;
    private static float comSaveGamma = 0.0f;
    private static boolean comFbLastEnabled = false;
    private static float comFbLastBoost = Float.NaN;
    private static long comFbLastVer = -1L;

    private static void ensureFlReflect() throws Exception {
        if (comFlInit) return;
        Class<?> mc = Class.forName("bao");
        Class<?> ent = Class.forName("sa");
        fCurrentScreen = mc.getField("n");
        fPlayer = mc.getField("h");
        fRenderView = mc.getField("i");
        fYaw = ent.getField("y");
        fPitch = ent.getField("z");
        fPrevYaw = ent.getField("A");
        fPrevPitch = ent.getField("B");
        mSetAngles = ent.getMethod("c", float.class, float.class);
        comFlInit = true;
    }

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
        try {
            ensureReflect();
            ensureFlReflect();
            Object mc = fMc.get(this);
            Object gs = mc == null ? null : fGameSettings.get(mc);
            Object pl = mc == null ? null : fPlayer.get(mc);
            if (mc != null && gs != null && pl != null) {
                boolean inWorldNoGui = fCurrentScreen.get(mc) == null;
                boolean wasActive = FreelookState.isActive();
                FreelookState.update(inWorldNoGui, fYaw.getFloat(pl), fPitch.getFloat(pl), fThirdPerson.getInt(gs));
                boolean nowActive = FreelookState.isActive();
                if (nowActive && !wasActive) {
                    comFlWasActive = true;
                    fThirdPerson.setInt(gs, FreelookState.getDesiredPerspective());
                } else if (!nowActive && comFlWasActive) {
                    comFlWasActive = false;
                    fThirdPerson.setInt(gs, FreelookState.getSavedPerspective());
                }
            }
        } catch (Throwable ignored) {
        }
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

    @Redirect(
        method = "b(F)V",
        at = @At(value = "INVOKE", target = "Lbjk;c(FF)V"),
        remap = false
    )
    private void comFreelookSetAngles(@Coerce Object player, float yawDelta, float pitchDelta) {
        if (FreelookState.isActive()) {
            FreelookState.handleMouseDelta(yawDelta, pitchDelta);
            return;
        }
        try {
            ensureFlReflect();
            mSetAngles.invoke(player, Float.valueOf(yawDelta), Float.valueOf(pitchDelta));
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(FJ)V", at = @At("HEAD"), remap = false)
    private void comFreelookWorldHead(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        boolean fbEnabled = FullbrightState.isEnabled();
        float fbBoost = FullbrightState.cfg().boostFactor;
        long fbVer = ComRuntime.getVisualChangeVersion();
        if (fbEnabled != comFbLastEnabled || fbBoost != comFbLastBoost || fbVer != comFbLastVer) {
            comFbLastEnabled = fbEnabled;
            comFbLastBoost = fbBoost;
            comFbLastVer = fbVer;
            try {
                if (fLightmapDirty == null) {
                    fLightmapDirty = Class.forName("blt").getDeclaredField("ak");
                    fLightmapDirty.setAccessible(true);
                }
                fLightmapDirty.setBoolean(this, true);
            } catch (Throwable ignored) {
            }
        }
        comFlSwapped = false;
        if (!FreelookState.isActive()) {
            return;
        }
        try {
            ensureReflect();
            ensureFlReflect();
            Object mc = fMc.get(this);
            Object ent = mc == null ? null : fRenderView.get(mc);
            if (ent == null) return;
            comSaveEntity = ent;
            comSaveYaw = fYaw.getFloat(ent);
            comSavePitch = fPitch.getFloat(ent);
            comSavePrevYaw = fPrevYaw.getFloat(ent);
            comSavePrevPitch = fPrevPitch.getFloat(ent);
            float cy = FreelookState.getCameraYaw();
            float cp = FreelookState.getCameraPitch();
            fYaw.setFloat(ent, cy);
            fPrevYaw.setFloat(ent, cy);
            fPitch.setFloat(ent, cp);
            fPrevPitch.setFloat(ent, cp);
            comFlSwapped = true;
            FreelookState.beginBodySwap(ent, comSaveYaw, comSavePitch, comSavePrevYaw, comSavePrevPitch, cy, cp);
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(FJ)V", at = @At("RETURN"), remap = false)
    private void comFreelookWorldReturn(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        if (!comFlSwapped || comSaveEntity == null) {
            return;
        }
        comFlSwapped = false;
        FreelookState.endBodySwap();
        try {
            fYaw.setFloat(comSaveEntity, comSaveYaw);
            fPitch.setFloat(comSaveEntity, comSavePitch);
            fPrevYaw.setFloat(comSaveEntity, comSavePrevYaw);
            fPrevPitch.setFloat(comSaveEntity, comSavePrevPitch);
        } catch (Throwable ignored) {
        }
        comSaveEntity = null;
    }

    @Inject(method = "i(F)V", at = @At("HEAD"), remap = false)
    private void comFullbrightHead(float partialTicks, CallbackInfo ci) {
        comFbSwapped = false;
        if (!FullbrightState.isEnabled()) {
            return;
        }
        try {
            ensureReflect();
            if (fGamma == null) {
                fGamma = Class.forName("bbj").getField("aG");
            }
            Object mc = fMc.get(this);
            Object gs = mc == null ? null : fGameSettings.get(mc);
            if (gs == null) return;
            comSaveGamma = fGamma.getFloat(gs);
            fGamma.setFloat(gs, FullbrightState.getEffectiveGamma(comSaveGamma));
            comFbSwapped = true;
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "i(F)V", at = @At("RETURN"), remap = false)
    private void comFullbrightReturn(float partialTicks, CallbackInfo ci) {
        if (!comFbSwapped) {
            return;
        }
        comFbSwapped = false;
        try {
            Object mc = fMc.get(this);
            Object gs = mc == null ? null : fGameSettings.get(mc);
            if (gs != null && fGamma != null) {
                fGamma.setFloat(gs, comSaveGamma);
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "e(F)V", at = @At("HEAD"), remap = false)
    private void comWeatherTintHead(float partialTicks, CallbackInfo ci) {
        if (!WeatherChangerState.isEnabled()) {
            return;
        }
        int col = HudRenderer.parseArgb(WeatherChangerState.cfg().rainSnowColor, 0xFFFFFFFF);
        org.lwjgl.opengl.GL11.glColor4f(
            ((col >>> 16) & 0xFF) / 255.0f,
            ((col >>> 8) & 0xFF) / 255.0f,
            (col & 0xFF) / 255.0f,
            ((col >>> 24) & 0xFF) / 255.0f
        );
    }

    @Inject(method = "f(F)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comHurtCam(float partialTicks, CallbackInfo ci) {
        if (HurtCamState.shouldDisableShake()) {
            ci.cancel();
        }
    }

    @Inject(method = "g(F)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOverlayViewBobbing(float partialTicks, CallbackInfo ci) {
        if (OverlayState.minimalViewBobbing() || (comInHand && OverlayState.noMapBobbing() && OverlayState.holdsMap())) {
            ci.cancel();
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
            double camX = fRmX.getDouble(null);
            double camY = fRmY.getDouble(null);
            double camZ = fRmZ.getDouble(null);
            dev.elistrr.com.module.runtime.ComboReachState.renderHighlightWorld(camX, camY, camZ);
            ChunkBordersState.renderWorld(camX, camY, camZ);
            dev.elistrr.com.module.runtime.WorldOverlays.renderWorld(camX, camY, camZ);
            WaypointRenderer.renderWorld(
                camX,
                camY,
                camZ,
                fRmYaw.getFloat(rm),
                fRmPitch.getFloat(rm),
                tp
            );
        } catch (Throwable ignored) {
        }
    }

    private static boolean comInHand = false;

    @Inject(method = "b(FI)V", at = @At("HEAD"), remap = false)
    private void comHandHead(float partialTicks, int pass, CallbackInfo ci) {
        comInHand = true;
    }

    @Inject(method = "b(FI)V", at = @At("RETURN"), remap = false)
    private void comHandReturn(float partialTicks, int pass, CallbackInfo ci) {
        comInHand = false;
    }
}