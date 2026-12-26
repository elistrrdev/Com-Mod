package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.ParticleChangerState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "bkn", remap = false)
public abstract class EffectRendererMixin {
    @Inject(method = "a(IIILaji;I)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comHideBlockBreak1(int x, int y, int z, @Coerce Object block, int meta, CallbackInfo ci) {
        if (ParticleChangerState.shouldCancel("block_break", true, false)) {
            ci.cancel();
        }
    }

    @Inject(method = "a(IIII)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comHideBlockBreak2(int x, int y, int z, int side, CallbackInfo ci) {
        if (ParticleChangerState.shouldCancel("block_break", true, false)) {
            ci.cancel();
        }
    }
}