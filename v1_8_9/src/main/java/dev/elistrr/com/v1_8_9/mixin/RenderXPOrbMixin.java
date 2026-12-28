package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.OverlayState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "biw", remap = false)
public abstract class RenderXPOrbMixin {
    @ModifyArg(method = "a(Lpp;DDDFF)V", at = @At(value = "INVOKE", target = "Lbfd;b(IIII)Lbfd;"), index = 0, remap = false)
    private int comOrbRed(int value) {
        return OverlayState.customXpOrbs() ? OverlayState.xpOrbColor() >>> 16 & 0xFF : value;
    }

    @ModifyArg(method = "a(Lpp;DDDFF)V", at = @At(value = "INVOKE", target = "Lbfd;b(IIII)Lbfd;"), index = 1, remap = false)
    private int comOrbGreen(int value) {
        return OverlayState.customXpOrbs() ? OverlayState.xpOrbColor() >>> 8 & 0xFF : value;
    }

    @ModifyArg(method = "a(Lpp;DDDFF)V", at = @At(value = "INVOKE", target = "Lbfd;b(IIII)Lbfd;"), index = 2, remap = false)
    private int comOrbBlue(int value) {
        return OverlayState.customXpOrbs() ? OverlayState.xpOrbColor() >>> 0 & 0xFF : value;
    }
}