package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.RawMouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "bbg", remap = false)
public abstract class MouseHelperMixin {
    @Inject(method = "c()V", at = @At("RETURN"), remap = false)
    private void comRawMouse(CallbackInfo ci) {
        RawMouse.onMouseHelper(this);
    }
}