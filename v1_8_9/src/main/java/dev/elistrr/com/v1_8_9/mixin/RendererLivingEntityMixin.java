package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.FreelookState;
import dev.elistrr.com.module.runtime.HitColorState;
import dev.elistrr.com.module.runtime.NametagsState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.FloatBuffer;

@Mixin(targets = "bjl", remap = false)
public abstract class RendererLivingEntityMixin {
    private static Field fFlYaw;
    private static Field fFlPitch;
    private static Field fFlPrevYaw;
    private static Field fFlPrevPitch;
    private static Field fMcInst;
    private static Field fMcPlayer;
    private static Field fMcSettings;
    private static Field fThirdPerson;
    private static Field fRiddenBy;
    private static Method mGuiEnabled;

    @Inject(method = "a(Lpr;)Z", at = @At("RETURN"), cancellable = true, remap = false)
    private void comNametagsCanRenderOwn(@Coerce Object entity, CallbackInfoReturnable<Boolean> cir) {
        if (!NametagsState.isEnabled()) {
            return;
        }
        try {
            if (fMcInst == null) {
                Class<?> ave = Class.forName("ave");
                fMcInst = ave.getDeclaredField("S");
                fMcInst.setAccessible(true);
                fMcPlayer = ave.getField("h");
                fMcSettings = ave.getField("t");
                fThirdPerson = Class.forName("avh").getField("aB");
                mGuiEnabled = ave.getMethod("v");
                fRiddenBy = Class.forName("pk").getField("l");
            }
            if (!Boolean.TRUE.equals(mGuiEnabled.invoke(null)) && NametagsState.shouldHideInF1()) {
                cir.setReturnValue(Boolean.FALSE);
                return;
            }
            Object mc = fMcInst.get(null);
            if (mc != null && entity == fMcPlayer.get(mc)) {
                Object gs = fMcSettings.get(mc);
                int tp = gs != null ? fThirdPerson.getInt(gs) : 0;
                if (tp == 0) {
                    cir.setReturnValue(Boolean.FALSE);
                    return;
                }
                boolean hasPassenger = fRiddenBy.get(entity) != null;
                cir.setReturnValue(Boolean.valueOf(NametagsState.shouldShowOwnNametag(hasPassenger)));
            }
        } catch (Throwable ignored) {
        }
    }
    @Inject(method = "a(Lpr;FZ)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void comHideDamageOverlay(@Coerce Object entity, float partialTicks, boolean combine, CallbackInfoReturnable<Boolean> cir) {
        if (dev.elistrr.com.module.runtime.OverlayState.hideDamageOverlay() && dev.elistrr.com.module.runtime.OverlayState.isHurt(entity)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Redirect(
        method = "a(Lpr;FZ)Z",
        at = @At(value = "INVOKE", target = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;", ordinal = 0),
        remap = false
    )
    private FloatBuffer comHitColorR(FloatBuffer buf, float val) {
        if (HitColorState.enabled()) {
            return buf.put(HitColorState.r(HitColorState.getHitColorArgb()));
        }
        return buf.put(val);
    }

    @Redirect(
        method = "a(Lpr;FZ)Z",
        at = @At(value = "INVOKE", target = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;", ordinal = 1),
        remap = false
    )
    private FloatBuffer comHitColorG(FloatBuffer buf, float val) {
        if (HitColorState.enabled()) {
            return buf.put(HitColorState.g(HitColorState.getHitColorArgb()));
        }
        return buf.put(val);
    }

    @Redirect(
        method = "a(Lpr;FZ)Z",
        at = @At(value = "INVOKE", target = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;", ordinal = 2),
        remap = false
    )
    private FloatBuffer comHitColorB(FloatBuffer buf, float val) {
        if (HitColorState.enabled()) {
            return buf.put(HitColorState.b(HitColorState.getHitColorArgb()));
        }
        return buf.put(val);
    }

    @Redirect(
        method = "a(Lpr;FZ)Z",
        at = @At(value = "INVOKE", target = "Ljava/nio/FloatBuffer;put(F)Ljava/nio/FloatBuffer;", ordinal = 3),
        remap = false
    )
    private FloatBuffer comHitColorA(FloatBuffer buf, float val) {
        if (HitColorState.enabled()) {
            return buf.put(HitColorState.a(HitColorState.getHitColorArgb()));
        }
        return buf.put(val);
    }

    @Inject(method = "a(Lpr;DDDFF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comFreelookBodyHead(@Coerce Object entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        if (dev.elistrr.com.module.runtime.OverlayState.skipsDeadEntity(entity)) {
            ci.cancel();
            return;
        }
        if (FreelookState.isSwappedBody(entity)) {
            comSetAngles(entity, FreelookState.bodyYaw, FreelookState.bodyPitch, FreelookState.bodyPrevYaw, FreelookState.bodyPrevPitch);
        }
    }

    @Inject(method = "a(Lpr;DDDFF)V", at = @At("RETURN"), remap = false)
    private void comFreelookBodyReturn(@Coerce Object entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        if (FreelookState.isSwappedBody(entity)) {
            comSetAngles(entity, FreelookState.swapYaw, FreelookState.swapPitch, FreelookState.swapYaw, FreelookState.swapPitch);
        }
    }

    private static void comSetAngles(Object entity, float yaw, float pitch, float prevYaw, float prevPitch) {
        try {
            if (fFlPrevPitch == null) {
                Class<?> ent = Class.forName("pk");
                fFlYaw = ent.getField("y");
                fFlPitch = ent.getField("z");
                fFlPrevYaw = ent.getField("A");
                fFlPrevPitch = ent.getField("B");
            }
            fFlYaw.setFloat(entity, yaw);
            fFlPitch.setFloat(entity, pitch);
            fFlPrevYaw.setFloat(entity, prevYaw);
            fFlPrevPitch.setFloat(entity, prevPitch);
        } catch (Throwable ignored) {
        }
    }
}