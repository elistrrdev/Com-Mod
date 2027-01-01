package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.cosmetics.CosmeticRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "bop", remap = false)
public abstract class RenderPlayerMixin {
    @Inject(method = "a(Lblg;F)V", at = @At("HEAD"), remap = false)
    private void comDrawCosmetics(@Coerce Object player, float partialTicks, CallbackInfo ci) {
        CosmeticRenderer.render(this, player, partialTicks);
    }
}