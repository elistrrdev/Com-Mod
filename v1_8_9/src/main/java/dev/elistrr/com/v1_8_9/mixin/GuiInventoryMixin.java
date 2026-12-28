package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.GuiTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "azc", remap = false)
public abstract class GuiInventoryMixin {
    @Inject(method = "a(IIIFFLpr;)V", at = @At("HEAD"), remap = false)
    private static void comEntityHead(int x, int y, int scale, float mouseX, float mouseY, @Coerce Object entity, CallbackInfo ci) {
        GuiTint.pause();
    }

    @Inject(method = "a(IIIFFLpr;)V", at = @At("RETURN"), remap = false)
    private static void comEntityReturn(int x, int y, int scale, float mouseX, float mouseY, @Coerce Object entity, CallbackInfo ci) {
        GuiTint.resume();
    }
}