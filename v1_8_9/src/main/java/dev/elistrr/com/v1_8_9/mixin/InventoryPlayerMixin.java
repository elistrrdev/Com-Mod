package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComRuntime;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "wm", remap = false)
public abstract class InventoryPlayerMixin {
    @Inject(method = "d(I)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comDisableHotbarScroll(int dir, CallbackInfo ci) {
        if (ComRuntime.getProfiles().getActiveProfile().settings.disableHotbarScrolling) {
            ci.cancel();
        }
    }
}