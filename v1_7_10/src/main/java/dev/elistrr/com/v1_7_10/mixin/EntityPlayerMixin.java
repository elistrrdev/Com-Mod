package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.ParticleChangerState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

@Mixin(targets = "yz", remap = false)
public abstract class EntityPlayerMixin {
    private static Method mEnchantCrit;

    @Inject(method = "r(Lsa;)V", at = @At("HEAD"), remap = false)
    private void comAlwaysEnchantStrike(@Coerce Object target, CallbackInfo ci) {
        if (!ParticleChangerState.isEnabled() || !ParticleChangerState.cfg().alwaysEnchantStrikes) {
            return;
        }
        try {
            if (mEnchantCrit == null) {
                mEnchantCrit = Class.forName("yz").getMethod("c", Class.forName("sa"));
            }
            mEnchantCrit.invoke(this, target);
        } catch (Throwable ignored) {
        }
    }
}