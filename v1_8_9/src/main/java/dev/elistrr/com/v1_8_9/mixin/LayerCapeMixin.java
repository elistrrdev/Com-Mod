package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.cosmetics.CosmeticRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

@Mixin(targets = "bkp", remap = false)
public abstract class LayerCapeMixin {
    private static boolean comInit = false;
    private static Method mIsSneaking;
    private static Method mTranslate;

    private static void ensureInit() throws Exception {
        if (comInit) {
            return;
        }
        mIsSneaking = Class.forName("pk").getMethod("av");
        mTranslate = Class.forName("bfl").getMethod("b", float.class, float.class, float.class);
        comInit = true;
    }

    @Inject(method = "a(Lbet;FFFFFFF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comHideCape(@Coerce Object player, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        if (CosmeticRenderer.hidesCape(player)) {
            ci.cancel();
        }
    }

    @Inject(
        method = "a(Lbet;FFFFFFF)V",
        at = @At(value = "INVOKE", target = "Lbfl;b(FFF)V", shift = At.Shift.AFTER),
        remap = false
    )
    private void comFixSneakingCape(@Coerce Object player, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        try {
            ensureInit();
            if (Boolean.TRUE.equals(mIsSneaking.invoke(player))) {
                mTranslate.invoke(null, Float.valueOf(0.0f), Float.valueOf(0.125f), Float.valueOf(0.0f));
            }
        } catch (Throwable ignored) {
        }
    }
}