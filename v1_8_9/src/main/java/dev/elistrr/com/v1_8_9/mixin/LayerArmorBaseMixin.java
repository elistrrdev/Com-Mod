package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.HitColorState;
import dev.elistrr.com.module.runtime.OverlayState;
import dev.elistrr.com.module.runtime.Visuals17State;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bkn", remap = false)
public abstract class LayerArmorBaseMixin {
    private static Method mGetMc;
    private static Field fPlayer;

    @Inject(method = "b()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOldArmorHurtTint(CallbackInfoReturnable<Boolean> cir) {
        if (HitColorState.shouldColorArmor() || Visuals17State.oldAnimations()) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method = "a(Lpr;FFFFFFFI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comHideArmorLayer(@Coerce Object entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, int armorSlot, CallbackInfo ci) {
        if (!OverlayState.isEnabled()) {
            return;
        }
        boolean isSelf = false;
        try {
            if (mGetMc == null) {
                Class<?> mc = Class.forName("ave");
                mGetMc = mc.getMethod("A");
                fPlayer = mc.getField("h");
            }
            Object mc = mGetMc.invoke(null);
            isSelf = mc != null && fPlayer.get(mc) == entity;
        } catch (Throwable ignored) {
        }
        if (OverlayState.hideArmorSlot(armorSlot - 1, isSelf)) {
            ci.cancel();
        }
    }
}