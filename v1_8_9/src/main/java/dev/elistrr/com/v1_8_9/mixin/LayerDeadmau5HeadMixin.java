package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.cosmetics.CosmeticRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "bkt", remap = false)
public abstract class LayerDeadmau5HeadMixin {
    @Inject(method = "a(Lbet;FFFFFFF)V", at = @At("HEAD"), remap = false)
    private void comDrawCosmetics(@Coerce Object player, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        CosmeticRenderer.render(this, player, partialTicks);
    }
}