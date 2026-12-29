package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.module.runtime.ModuleSnapshots;
import dev.elistrr.com.module.runtime.OverlayState;
import dev.elistrr.com.module.runtime.ShinyPotsState;
import dev.elistrr.com.module.runtime.Visuals17State;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bjh", remap = false)
public abstract class RenderItemMixin {
    private static Field fTextureManager;
    private static Method mBind;
    private static Method mTexture;
    private static Method mTextureId;
    private static Method mStackItem;
    private static Method mHasEffect;
    private static Method mPotionColor;
    private static Class<?> cPotion;
    private static Object valGlintRes;
    private static boolean comSpErrLogged;
    private static int comActivePotionGlint = 0;
    private static int comSlotTint = 0;

    private static void ensureSpInit() throws Exception {
        if (mPotionColor != null) return;
        Class<?> stack = Class.forName("zx");
        Class<?> res = Class.forName("jy");
        Class<?> manager = Class.forName("bmj");
        fTextureManager = Class.forName("bjh").getDeclaredField("e");
        fTextureManager.setAccessible(true);
        mBind = manager.getMethod("a", res);
        mTexture = manager.getMethod("b", res);
        mTextureId = Class.forName("bmk").getMethod("b");
        Constructor<?> newRes = res.getConstructor(String.class);
        valGlintRes = newRes.newInstance("textures/misc/enchanted_item_glint.png");
        mStackItem = stack.getMethod("b");
        mHasEffect = stack.getMethod("t");
        cPotion = Class.forName("aai");
        mPotionColor = cPotion.getMethod("a", stack, int.class);
    }

    private static int comPotionTint(Object stack) {
        if (stack == null || !ShinyPotsState.isEnabled()) {
            return 0;
        }
        try {
            ensureSpInit();
            Object item = mStackItem.invoke(stack);
            if (cPotion.isInstance(item) && (Boolean) mHasEffect.invoke(stack)) {
                return 0xFF000000 | ShinyPotsState.tint((Integer) mPotionColor.invoke(item, stack, 0));
            }
        } catch (Throwable t) {
            comLogError(t);
        }
        return 0;
    }

    private static void comLogError(Throwable t) {
        if (!comSpErrLogged) {
            comSpErrLogged = true;
            ComDebug.log("1.8.9 ShinyPots error: " + t);
        }
    }

    private void comDrawSlotGlint(int x, int y) {
        try {
            Object manager = fTextureManager.get(this);
            Object texture = mTexture.invoke(manager, valGlintRes);
            if (texture == null) {
                mBind.invoke(manager, valGlintRes);
                texture = mTexture.invoke(manager, valGlintRes);
            }
            ShinyPotsState.drawSlot(x, y, (Integer) mTextureId.invoke(texture), comSlotTint);
        } catch (Throwable t) {
            comLogError(t);
        }
    }

    @Inject(method = "a(Lzx;II)V", at = @At("HEAD"), remap = false)
    private void comSlotGlintBehind(@Coerce Object stack, int x, int y, CallbackInfo ci) {
        comSlotTint = ShinyPotsState.fillsSlot() ? comPotionTint(stack) : 0;
        if (comSlotTint != 0 && ShinyPotsState.cfg().glintBehindPotion) {
            comDrawSlotGlint(x, y);
        }
    }

    @Inject(method = "a(Lzx;II)V", at = @At("RETURN"), remap = false)
    private void comSlotGlintOver(@Coerce Object stack, int x, int y, CallbackInfo ci) {
        if (comSlotTint != 0 && !ShinyPotsState.cfg().glintBehindPotion) {
            comDrawSlotGlint(x, y);
        }
        comSlotTint = 0;
    }

    @Inject(method = "a(Lzx;Lboq;)V", at = @At("HEAD"), remap = false)
    private void comCapturePotionStack(@Coerce Object stack, @Coerce Object model, CallbackInfo ci) {
        comActivePotionGlint = ShinyPotsState.isEnabled() && ShinyPotsState.cfg().showPotionColor ? comPotionTint(stack) : 0;
    }

    @Inject(method = "a(Lzx;Lboq;)V", at = @At("RETURN"), remap = false)
    private void comClearPotionStack(@Coerce Object stack, @Coerce Object model, CallbackInfo ci) {
        comActivePotionGlint = 0;
    }

    @Inject(method = "a(Lboq;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOverlayGlint(@Coerce Object model, CallbackInfo ci) {
        if (comSlotTint != 0 || (comActivePotionGlint == 0 && !OverlayState.allowGlint(ModuleSnapshots.inventoryOpen))) {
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