package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.OverlayState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "biz", remap = false)
public abstract class RenderFishMixin {
    @ModifyArg(method = "a(Lur;DDDFF)V", at = @At(value = "INVOKE", target = "Lbfd;b(IIII)Lbfd;"), index = 0, remap = false)
    private int comLineRed(int value) {
        return OverlayState.fishingLineColor(0) >>> 16 & 0xFF;
    }

    @ModifyArg(method = "a(Lur;DDDFF)V", at = @At(value = "INVOKE", target = "Lbfd;b(IIII)Lbfd;"), index = 1, remap = false)
    private int comLineGreen(int value) {
        return OverlayState.fishingLineColor(0) >>> 8 & 0xFF;
    }

    @ModifyArg(method = "a(Lur;DDDFF)V", at = @At(value = "INVOKE", target = "Lbfd;b(IIII)Lbfd;"), index = 2, remap = false)
    private int comLineBlue(int value) {
        return OverlayState.fishingLineColor(0) >>> 0 & 0xFF;
    }
}