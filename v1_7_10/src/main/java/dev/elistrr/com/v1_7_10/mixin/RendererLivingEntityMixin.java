package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.FreelookState;
import dev.elistrr.com.module.runtime.HitColorState;
import dev.elistrr.com.module.runtime.NametagsState;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "boh", remap = false)
public abstract class RendererLivingEntityMixin {
    private static Field fFlYaw;
    private static Field fFlPitch;
    private static Field fFlPrevYaw;
    private static Field fFlPrevPitch;
    private static Method mMcGet;
    private static Field fMcPlayer;
    private static Field fMcSettings;
    private static Field fThirdPerson;
    private static Field fRiddenBy;
    private static Method mGuiEnabled;

    @Inject(method = "b(Lsv;)Z", at = @At("RETURN"), cancellable = true, remap = false)
    private void comNametagsCanRenderOwn(@Coerce Object entity, CallbackInfoReturnable<Boolean> cir) {
        if (!NametagsState.isEnabled()) {
            return;
        }
        try {
            if (mMcGet == null) {
                Class<?> bao = Class.forName("bao");
                mMcGet = bao.getMethod("B");
                fMcPlayer = bao.getField("h");
                fMcSettings = bao.getField("u");
                fThirdPerson = Class.forName("bbj").getField("aw");
                mGuiEnabled = bao.getMethod("w");
                fRiddenBy = Class.forName("sa").getField("l");
            }
            if (!Boolean.TRUE.equals(mGuiEnabled.invoke(null)) && NametagsState.shouldHideInF1()) {
                cir.setReturnValue(Boolean.FALSE);
                return;
            }
            Object mc = mMcGet.invoke(null);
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
    @Redirect(
        method = "a(Lsv;DDDFF)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V"),
        remap = false
    )
    private void comHitColorTint(float r, float g, float b, float a) {
        if (dev.elistrr.com.module.runtime.OverlayState.hideDamageOverlay() && g == 0.0f && b == 0.0f && Math.abs(a - 0.4f) < 0.001f) {
            GL11.glColor4f(r, g, b, 0.0f);
            return;
        }
        if (HitColorState.enabled() && g == 0.0f && b == 0.0f && Math.abs(a - 0.4f) < 0.001f) {
            int col = HitColorState.getHitColorArgb();
            GL11.glColor4f(HitColorState.r(col), HitColorState.g(col), HitColorState.b(col), HitColorState.a(col));
            return;
        }
        GL11.glColor4f(r, g, b, a);
    }

    @Inject(method = "a(Lsv;DDDFF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comFreelookBodyHead(@Coerce Object entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        if (dev.elistrr.com.module.runtime.OverlayState.skipsDeadEntity(entity)) {
            ci.cancel();
            return;
        }
        if (FreelookState.isSwappedBody(entity)) {
            comSetAngles(entity, FreelookState.bodyYaw, FreelookState.bodyPitch, FreelookState.bodyPrevYaw, FreelookState.bodyPrevPitch);
        }
    }

    @Inject(method = "a(Lsv;DDDFF)V", at = @At("RETURN"), remap = false)
    private void comFreelookBodyReturn(@Coerce Object entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        if (FreelookState.isSwappedBody(entity)) {
            comSetAngles(entity, FreelookState.swapYaw, FreelookState.swapPitch, FreelookState.swapYaw, FreelookState.swapPitch);
        }
    }

    private static void comSetAngles(Object entity, float yaw, float pitch, float prevYaw, float prevPitch) {
        try {
            if (fFlPrevPitch == null) {
                Class<?> ent = Class.forName("sa");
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

    @Inject(method = "e(Lsv;F)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comStuckArrows(@Coerce Object entity, float partialTicks, CallbackInfo ci) {
        if (dev.elistrr.com.module.runtime.OverlayState.hidesStuckArrows()) {
            ci.cancel();
        }
    }
}