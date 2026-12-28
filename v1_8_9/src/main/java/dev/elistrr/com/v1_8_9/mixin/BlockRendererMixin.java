package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.OverlayState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "bgd", remap = false)
public abstract class BlockRendererMixin {
    @Inject(method = "a(Lalz;Lcj;Ladq;Lbfd;)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void comBlockHead(@Coerce Object state, @Coerce Object pos, @Coerce Object world, @Coerce Object buffer, CallbackInfoReturnable<Boolean> cir) {
        if (OverlayState.usesChunkHooks() && OverlayState.beginBlock(state, buffer)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Inject(method = "a(Lalz;Lcj;Ladq;Lbfd;)Z", at = @At("RETURN"), remap = false)
    private void comBlockReturn(@Coerce Object state, @Coerce Object pos, @Coerce Object world, @Coerce Object buffer, CallbackInfoReturnable<Boolean> cir) {
        if (OverlayState.usesChunkHooks()) {
            OverlayState.endBlock(state, buffer, OverlayState.blockY(pos));
        }
    }
}