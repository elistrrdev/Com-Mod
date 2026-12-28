package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.OverlayState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "ayd", remap = false)
public abstract class GuiAchievementMixin {
    @Inject(method = "a()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comAchievementWindow(CallbackInfo ci) {
        if (!OverlayState.showsAchievements()) {
            ci.cancel();
        }
    }
}