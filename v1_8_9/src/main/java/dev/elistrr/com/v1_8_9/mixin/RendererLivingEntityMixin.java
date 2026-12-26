package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.HitColorState;
import dev.elistrr.com.module.runtime.NametagsState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.FloatBuffer;

@Mixin(targets = "bjl", remap = false)
public abstract class RendererLivingEntityMixin {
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
}