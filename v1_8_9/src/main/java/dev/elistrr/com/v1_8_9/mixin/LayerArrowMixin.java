package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.OverlayState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "bko", remap = false)
public abstract class LayerArrowMixin {
    @Inject(method = "a(Lpr;FFFFFFF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comStuckArrows(@Coerce Object entity, float a, float b, float c, float d, float e, float f, float g, CallbackInfo ci) {
        if (OverlayState.hidesStuckArrows()) {
            ci.cancel();
        }
    }
}