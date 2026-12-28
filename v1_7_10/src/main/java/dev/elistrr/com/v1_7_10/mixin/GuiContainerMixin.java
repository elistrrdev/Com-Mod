package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.module.runtime.ShinyPotsState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bex", remap = false)
public abstract class GuiContainerMixin {
    private static boolean comSpInit;
    private static boolean comSpErrLogged;
    private static Field fMc;
    private static Method mGetTexMgr;
    private static Method mBindRes;
    private static Object valGlintRes;
    private static Field fSlotX;
    private static Field fSlotY;
    private static Method mSlotStack;
    private static Method mStackItem;
    private static Class<?> cPotion;
    private static Method mPotionColor;

    private static void ensureInit() throws Exception {
        if (comSpInit) return;
        fMc = Class.forName("bdw").getDeclaredField("k");
        fMc.setAccessible(true);
        Class<?> mc = Class.forName("bao");
        mGetTexMgr = mc.getMethod("P");
        Class<?> res = Class.forName("bqx");
        mBindRes = Class.forName("bqf").getMethod("a", res);
        valGlintRes = res.getConstructor(String.class).newInstance("textures/misc/enchanted_item_glint.png");
        Class<?> slot = Class.forName("aay");
        fSlotX = slot.getField("h");
        fSlotY = slot.getField("i");
        mSlotStack = slot.getMethod("d");
        Class<?> stack = Class.forName("add");
        mStackItem = stack.getMethod("b");
        cPotion = Class.forName("adp");
        mPotionColor = cPotion.getMethod("a", stack, int.class);
        comSpInit = true;
    }

    private void drawGlintForStack(Object stack, int sx, int sy, boolean behind) {
        if (!ShinyPotsState.isEnabled() || stack == null) {
            return;
        }
        if (ShinyPotsState.cfg().renderGlintBehindPotion != behind) {
            return;
        }
        if (!ShinyPotsState.cfg().renderGlintOverEntireSlot) {
            return;
        }
        try {
            ensureInit();
            Object item = mStackItem.invoke(stack);
            if (!cPotion.isInstance(item)) return;
            int col = ((Integer) mPotionColor.invoke(item, stack, Integer.valueOf(0))).intValue();
            final Object tm = mGetTexMgr.invoke(fMc.get(this));
            ShinyPotsState.drawSlotGlint(sx, sy, 16.0f, 16.0f, col, new Runnable() {
                @Override
                public void run() {
                    try {
                        if (tm != null) mBindRes.invoke(tm, valGlintRes);
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable t) {
            if (!comSpErrLogged) {
                comSpErrLogged = true;
                ComDebug.log("1.7.10 ShinyPots error: " + t);
            }
        }
    }

    private void drawGlintForSlot(Object slot, boolean behind) {
        if (!ShinyPotsState.isEnabled() || slot == null) {
            return;
        }
        try {
            ensureInit();
            Object stack = mSlotStack.invoke(slot);
            if (stack == null) return;
            drawGlintForStack(stack, fSlotX.getInt(slot), fSlotY.getInt(slot), behind);
        } catch (Throwable t) {
            if (!comSpErrLogged) {
                comSpErrLogged = true;
                ComDebug.log("1.7.10 ShinyPots slot error: " + t);
            }
        }
    }

    @Inject(method = "a(Laay;)V", at = @At("HEAD"), remap = false)
    private void comDrawSlotGlintBehind(@Coerce Object slot, CallbackInfo ci) {
        drawGlintForSlot(slot, true);
    }

    @Inject(method = "a(Laay;)V", at = @At("RETURN"), remap = false)
    private void comDrawSlotGlintOver(@Coerce Object slot, CallbackInfo ci) {
        drawGlintForSlot(slot, false);
    }

    @Inject(method = "a(Ladd;IILjava/lang/String;)V", at = @At("HEAD"), remap = false)
    private void comDrawDraggedGlintBehind(@Coerce Object stack, int x, int y, String altText, CallbackInfo ci) {
        drawGlintForStack(stack, x, y, true);
    }

    @Inject(method = "a(Ladd;IILjava/lang/String;)V", at = @At("RETURN"), remap = false)
    private void comDrawDraggedGlintOver(@Coerce Object stack, int x, int y, String altText, CallbackInfo ci) {
        drawGlintForStack(stack, x, y, false);
    }

    @Inject(method = "a(IIF)V", at = @At(value = "INVOKE", target = "Lbex;a(FII)V"), remap = false)
    private void comGuiTintBegin(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        dev.elistrr.com.module.runtime.GuiTint.begin();
    }

    @Inject(method = "a(IIF)V", at = @At(value = "INVOKE", target = "Lbex;a(FII)V", shift = At.Shift.AFTER), remap = false)
    private void comGuiTintEnd(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        dev.elistrr.com.module.runtime.GuiTint.end();
    }

    @org.spongepowered.asm.mixin.injection.Redirect(method = "a(CI)V", at = @At(value = "INVOKE", target = "Lbex;q()Z"), remap = false)
    private boolean comDropStackKey() {
        return dev.elistrr.com.module.runtime.KeyHandling.isDropStackDown();
    }
}