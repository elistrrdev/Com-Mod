package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.cosmetics.CosmeticRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "bkp", remap = false)
public abstract class LayerCapeMixin {
    @Inject(method = "a(Lbet;FFFFFFF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comHideCape(@Coerce Object player, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        if (CosmeticRenderer.hidesCape(player)) {
            ci.cancel();
        }
    }

    @Inject(
        method = "a(Lbet;FFFFFFF)V",
        at = @At(value = "INVOKE", target = "Lbfl;b(FFF)V", shift = At.Shift.AFTER),
        remap = false
    )
    private void comFixSneakingCape(@Coerce Object player, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        CosmeticRenderer.holdVanillaCape(this, player);
    }

    @Inject(method = "a(Lbet;FFFFFFF)V", at = @At(value = "INVOKE", target = "Lbbr;c(F)V"), remap = false)
    private void comDropCapePivot(@Coerce Object player, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        CosmeticRenderer.dropVanillaPivot(player);
    }
}