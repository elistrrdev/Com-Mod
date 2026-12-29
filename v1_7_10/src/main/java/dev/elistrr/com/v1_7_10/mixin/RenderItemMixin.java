package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.module.runtime.ShinyPotsState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

@Mixin(targets = "bny", remap = false)
public abstract class RenderItemMixin {
    private static Method mBind;
    private static Method mTexture;
    private static Method mTextureId;
    private static Method mStackItem;
    private static Method mHasEffect;
    private static Method mPotionColor;
    private static Class<?> cPotion;
    private static Object valGlintRes;
    private static boolean comSpErrLogged;
    private static int comPotionTint = 0;

    private static void ensureSpInit() throws Exception {
        if (mPotionColor != null) return;
        Class<?> stack = Class.forName("add");
        Class<?> res = Class.forName("bqx");
        Class<?> manager = Class.forName("bqf");
        mBind = manager.getMethod("a", res);
        mTexture = manager.getMethod("b", res);
        mTextureId = Class.forName("bqh").getMethod("b");
        valGlintRes = res.getConstructor(String.class).newInstance("textures/misc/enchanted_item_glint.png");
        mStackItem = stack.getMethod("b");
        mHasEffect = stack.getMethod("v");
        cPotion = Class.forName("adp");
        mPotionColor = cPotion.getMethod("a", stack, int.class);
    }

    private static int comTintOf(Object stack) {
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
            ComDebug.log("1.7.10 ShinyPots error: " + t);
        }
    }

    private static void comDrawSlotGlint(Object manager, int x, int y) {
        try {
            Object texture = mTexture.invoke(manager, valGlintRes);
            if (texture == null) {
                mBind.invoke(manager, valGlintRes);
                texture = mTexture.invoke(manager, valGlintRes);
            }
            ShinyPotsState.drawSlot(x, y, (Integer) mTextureId.invoke(texture), comPotionTint);
        } catch (Throwable t) {
            comLogError(t);
        }
    }

    @Inject(method = "b(Lbbu;Lbqf;Ladd;II)V", at = @At("HEAD"), remap = false)
    private void comSlotGlintBehind(@Coerce Object font, @Coerce Object manager, @Coerce Object stack, int x, int y, CallbackInfo ci) {
        comPotionTint = comTintOf(stack);
        if (comPotionTint != 0 && ShinyPotsState.fillsSlot() && ShinyPotsState.cfg().glintBehindPotion) {
            comDrawSlotGlint(manager, x, y);
        }
    }

    @Inject(method = "b(Lbbu;Lbqf;Ladd;II)V", at = @At("RETURN"), remap = false)
    private void comSlotGlintOver(@Coerce Object font, @Coerce Object manager, @Coerce Object stack, int x, int y, CallbackInfo ci) {
        if (comPotionTint != 0 && ShinyPotsState.fillsSlot() && !ShinyPotsState.cfg().glintBehindPotion) {
            comDrawSlotGlint(manager, x, y);
        }
        comPotionTint = 0;
    }

    @Inject(method = "a(IIIII)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comItemGlint(int seed, int x, int y, int w, int h, CallbackInfo ci) {
        if (comPotionTint == 0) {
            return;
        }
        if (ShinyPotsState.fillsSlot()) {
            ci.cancel();
        } else {
            ShinyPotsState.setTintColor(comPotionTint);
        }
    }
}