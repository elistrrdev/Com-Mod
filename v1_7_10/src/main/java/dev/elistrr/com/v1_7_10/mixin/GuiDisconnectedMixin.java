package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.ServerTools;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "bdf", remap = false)
public abstract class GuiDisconnectedMixin {
    @Inject(method = "a(IIF)V", at = @At("HEAD"), remap = false)
    private void comDisconnectHead(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        ServerTools.onDisconnectScreen(this);
    }

    @Inject(method = "a(IIF)V", at = @At("RETURN"), remap = false)
    private void comDisconnectReturn(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        ServerTools.renderDisconnectScreen(this);
    }
}