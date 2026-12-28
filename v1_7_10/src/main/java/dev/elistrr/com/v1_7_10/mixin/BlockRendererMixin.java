package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.OverlayState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "blm", remap = false)
public abstract class BlockRendererMixin {
    @Inject(method = "b(Laji;III)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void comBlockHead(@Coerce Object block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (OverlayState.usesChunkHooks() && OverlayState.beginBlock(block, null)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Inject(method = "b(Laji;III)Z", at = @At("RETURN"), remap = false)
    private void comBlockReturn(@Coerce Object block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (OverlayState.usesChunkHooks()) {
            OverlayState.endBlock(block, null, y);
        }
    }
}