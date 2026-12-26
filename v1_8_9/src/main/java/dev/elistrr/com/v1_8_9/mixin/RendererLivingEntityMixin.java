package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.HitColorState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.nio.FloatBuffer;

@Mixin(targets = "bjl", remap = false)
public abstract class RendererLivingEntityMixin {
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