package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.OverlayState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "bnp", remap = false)
public abstract class RenderXPOrbMixin {
    @ModifyArg(method = "a(Lsq;DDDFF)V", at = @At(value = "INVOKE", target = "Lbmh;a(II)V"), index = 0, remap = false)
    private int comOrbColor(int value) {
        return OverlayState.customXpOrbs() ? OverlayState.xpOrbColor() & 0xFFFFFF : value;
    }
}