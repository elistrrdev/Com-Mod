package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.KeyHandling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "bal", remap = false)
public abstract class KeyBindingMixin {
    @Inject(method = "a(IZ)V", at = @At("HEAD"), cancellable = true, remap = false)
    private static void comSetKeyState(int code, boolean pressed, CallbackInfo ci) {
        if (KeyHandling.setState(code, pressed)) {
            ci.cancel();
        }
    }

    @Inject(method = "a(I)V", at = @At("HEAD"), cancellable = true, remap = false)
    private static void comKeyClick(int code, CallbackInfo ci) {
        if (KeyHandling.click(code)) {
            ci.cancel();
        }
    }
}