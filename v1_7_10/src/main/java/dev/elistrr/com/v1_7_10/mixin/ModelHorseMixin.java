package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.OverlayState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "bhs", remap = false)
public abstract class ModelHorseMixin {
    @Inject(method = "a(Lsa;FFFFFF)V", at = @At("HEAD"), remap = false)
    private void comHorseHead(@Coerce Object horse, float a, float b, float c, float d, float e, float f, CallbackInfo ci) {
        OverlayState.beginHorse(this, horse);
    }

    @Inject(method = "a(Lsa;FFFFFF)V", at = @At("RETURN"), remap = false)
    private void comHorseReturn(@Coerce Object horse, float a, float b, float c, float d, float e, float f, CallbackInfo ci) {
        OverlayState.endHorse(this);
    }
}