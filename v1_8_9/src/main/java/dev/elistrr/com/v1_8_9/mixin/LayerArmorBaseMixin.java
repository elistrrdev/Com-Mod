package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.HitColorState;
import dev.elistrr.com.module.runtime.Visuals17State;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "bkn", remap = false)
public abstract class LayerArmorBaseMixin {
    @Inject(method = "b()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOldArmorHurtTint(CallbackInfoReturnable<Boolean> cir) {
        if (HitColorState.shouldColorArmor() || Visuals17State.oldAnimations()) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }
}