package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.OverlayState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "bns", remap = false)
public abstract class RenderFishMixin {
    @ModifyArg(method = "a(Lxe;DDDFF)V", at = @At(value = "INVOKE", target = "Lbmh;c(I)V"), index = 0, remap = false)
    private int comLineColor(int value) {
        return OverlayState.fishingLineColor(value);
    }
}