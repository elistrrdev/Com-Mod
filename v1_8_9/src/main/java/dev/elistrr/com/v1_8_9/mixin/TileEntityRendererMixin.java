package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.OverlayState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "bhc", remap = false)
public abstract class TileEntityRendererMixin {
    @Inject(method = "a(Lakw;DDDFI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comHideTileEntity(@Coerce Object tileEntity, double x, double y, double z, float partialTicks, int stage, CallbackInfo ci) {
        if (OverlayState.hidesTileEntity(tileEntity)) {
            ci.cancel();
        }
    }
}