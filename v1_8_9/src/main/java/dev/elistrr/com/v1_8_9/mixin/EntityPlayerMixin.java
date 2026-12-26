package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.ParticleChangerState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

@Mixin(targets = "wn", remap = false)
public abstract class EntityPlayerMixin {
    private static Method mEnchantCrit;

    @Inject(method = "f(Lpk;)V", at = @At("HEAD"), remap = false)
    private void comAlwaysEnchantStrike(@Coerce Object target, CallbackInfo ci) {
        if (!ParticleChangerState.isEnabled() || !ParticleChangerState.cfg().alwaysEnchantStrikes) {
            return;
        }
        try {
            if (mEnchantCrit == null) {
                mEnchantCrit = Class.forName("wn").getMethod("c", Class.forName("pk"));
            }
            mEnchantCrit.invoke(this, target);
        } catch (Throwable ignored) {
        }
    }
}