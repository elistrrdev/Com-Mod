package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.HitColorState;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "boh", remap = false)
public abstract class RendererLivingEntityMixin {
    @Redirect(
        method = "a(Lsv;DDDFF)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V"),
        remap = false
    )
    private void comHitColorTint(float r, float g, float b, float a) {
        if (HitColorState.enabled() && g == 0.0f && b == 0.0f && Math.abs(a - 0.4f) < 0.001f) {
            int col = HitColorState.getHitColorArgb();
            GL11.glColor4f(HitColorState.r(col), HitColorState.g(col), HitColorState.b(col), HitColorState.a(col));
            return;
        }
        GL11.glColor4f(r, g, b, a);
    }
}