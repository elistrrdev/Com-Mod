package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.ShinyPotsState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "aai", remap = false)
public abstract class ItemPotionMixin {
    @Inject(method = "f(Lzx;)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void comShinyPotsHasEffect(@Coerce Object stack, CallbackInfoReturnable<Boolean> cir) {
        if (ShinyPotsState.isEnabled()) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}