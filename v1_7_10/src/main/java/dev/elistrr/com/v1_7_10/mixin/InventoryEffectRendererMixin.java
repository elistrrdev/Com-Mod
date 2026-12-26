package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComRuntime;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "bfo", remap = false)
public abstract class InventoryEffectRendererMixin {
    @Shadow
    private boolean u;

    @Inject(method = "b()V", at = @At("RETURN"), remap = false)
    private void comHidePotionShift(CallbackInfo ci) {
        if (ComRuntime.isModuleEnabled("potion_effects") && ComRuntime.getModuleConfigs().potionEffects.hidePotionStatus) {
            this.u = false;
        }
    }

    @Inject(method = "a()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comHidePotionList(CallbackInfo ci) {
        if (ComRuntime.isModuleEnabled("potion_effects") && ComRuntime.getModuleConfigs().potionEffects.hidePotionStatus) {
            ci.cancel();
        }
    }
}