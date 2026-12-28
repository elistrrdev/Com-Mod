package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.OverlayState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "bnb", remap = false)
public abstract class RenderArrowMixin {
    @Inject(method = "a(Lzc;DDDFF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comGroundArrow(@Coerce Object arrow, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        if (OverlayState.hidesGroundArrow(arrow)) {
            ci.cancel();
        }
    }
}