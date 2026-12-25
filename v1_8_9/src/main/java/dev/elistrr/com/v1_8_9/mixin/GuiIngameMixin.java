package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.render.ComGuiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "avo", remap = false)
public abstract class GuiIngameMixin {
    @Inject(method = "b()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void comShowCrosshair(CallbackInfoReturnable<Boolean> cir) {
        if (ComGuiState.isAnyOpen()) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}