package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.ServerTools;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "azh", remap = false)
public abstract class GuiMultiplayerMixin {
    @Inject(method = "a(IIF)V", at = @At("HEAD"), remap = false)
    private void comServerDrag(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        ServerTools.updateServerDrag(this, mouseX, mouseY);
    }
}