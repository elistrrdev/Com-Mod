package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.F3DisplayState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "avv", remap = false)
public abstract class GuiOverlayDebugMixin {
    @Inject(method = "a(Lavr;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comCustomF3Display(@Coerce Object sr, CallbackInfo ci) {
        if (F3DisplayState.isEnabled()) {
            F3DisplayState.debugScreenOpen = true;
            ci.cancel();
        }
    }
}