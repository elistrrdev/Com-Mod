package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.ShinyPotsState;
import dev.elistrr.com.module.runtime.Visuals17State;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

@Mixin(targets = "bjh", remap = false)
public abstract class RenderItemMixin {
    private static boolean comSpInit;
    private static Method mStackItem;
    private static Class<?> cPotion;
    private static Method mPotionColor;
    private static int comActivePotionGlint = 0;

    private static void ensureSpInit() throws Exception {
        if (comSpInit) return;
        Class<?> stack = Class.forName("zx");
        mStackItem = stack.getMethod("b");
        cPotion = Class.forName("aai");
        mPotionColor = cPotion.getMethod("a", stack, int.class);
        comSpInit = true;
    }

    @Inject(method = "a(Lzx;Lboq;)V", at = @At("HEAD"), remap = false)
    private void comCapturePotionStack(@Coerce Object stack, @Coerce Object model, CallbackInfo ci) {
        comActivePotionGlint = 0;
        if (!ShinyPotsState.isEnabled() || !ShinyPotsState.cfg().showPotionColor || stack == null) {
            return;
        }
        try {
            ensureSpInit();
            Object item = mStackItem.invoke(stack);
            if (cPotion.isInstance(item)) {
                int rgb = ((Integer) mPotionColor.invoke(item, stack, Integer.valueOf(0))).intValue();
                comActivePotionGlint = 0xFF000000 | (rgb & 0x00FFFFFF);
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(Lzx;Lboq;)V", at = @At("RETURN"), remap = false)
    private void comClearPotionStack(@Coerce Object stack, @Coerce Object model, CallbackInfo ci) {
        comActivePotionGlint = 0;
    }

    @Inject(method = "a(Lboq;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOverlayGlint(@Coerce Object model, CallbackInfo ci) {
        if (comActivePotionGlint == 0 && !dev.elistrr.com.module.runtime.OverlayState.allowGlint(dev.elistrr.com.module.runtime.ModuleSnapshots.inventoryOpen)) {
            ci.cancel();
        }
    }

    @ModifyArg(
        method = "a(Lboq;)V",
        at = @At(value = "INVOKE", target = "Lbjh;a(Lboq;I)V"),
        index = 1,
        remap = false
    )
    private int comOldGlintColor(int origColor) {
        if (comActivePotionGlint != 0) {
            return comActivePotionGlint;
        }
        if (Visuals17State.oldGlint()) {
            return -10397848;
        }
        return origColor;
    }
}