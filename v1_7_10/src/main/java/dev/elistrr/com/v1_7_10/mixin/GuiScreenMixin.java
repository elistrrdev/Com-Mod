package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.render.ComGuiState;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bdw", remap = false)
public abstract class GuiScreenMixin {
    private static boolean comScreenInit = false;
    private static Field fWidth;
    private static Field fHeight;
    private static Field fMc;
    private static Field fDisplayW;
    private static Field fDisplayH;
    private static Method mDisplayGui;
    private static boolean comTtInit;
    private static Method mStackGetItem;
    private static Class<?> cItemFood;
    private static Method mFoodHeal;
    private static Method mFoodSat;
    private static int comPendingFoodVal;
    private static float comPendingFoodSat;

    private static void ensureReflect() throws Exception {
        if (comScreenInit) {
            return;
        }
        Class<?> guiScreen = Class.forName("bdw");
        Class<?> mcClass = Class.forName("bao");
        fWidth = guiScreen.getField("l");
        fHeight = guiScreen.getField("m");
        fMc = guiScreen.getDeclaredField("k");
        fMc.setAccessible(true);
        fDisplayW = mcClass.getField("d");
        fDisplayH = mcClass.getField("e");
        mDisplayGui = mcClass.getMethod("a", guiScreen);
        comScreenInit = true;
    }

    @Inject(method = "a(IIF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comDrawScreen(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!ComGuiState.isActive(this)) {
            return;
        }
        try {
            ensureReflect();
            Object mc = fMc.get(this);
            ComGuiState.render(
                fWidth.getInt(this),
                fHeight.getInt(this),
                fDisplayW.getInt(mc),
                fDisplayH.getInt(mc),
                mouseX,
                mouseY
            );
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(III)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comMouseClicked(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (!ComGuiState.isActive(this)) {
            return;
        }
        try {
            ensureReflect();
            Object mc = fMc.get(this);
            boolean shouldClose = ComGuiState.mouseClicked(fWidth.getInt(this), fHeight.getInt(this), fDisplayW.getInt(mc), fDisplayH.getInt(mc), mouseX, mouseY, button);
            if (shouldClose) {
                ComGuiState.close();
                mDisplayGui.invoke(mc, new Object[]{null});
            }
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(IIIJ)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comMouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick, CallbackInfo ci) {
        if (!ComGuiState.isActive(this)) {
            return;
        }
        try {
            ensureReflect();
            Object mc = fMc.get(this);
            ComGuiState.mouseDragged(fWidth.getInt(this), fHeight.getInt(this), fDisplayW.getInt(mc), fDisplayH.getInt(mc), mouseX, mouseY, button);
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "b(III)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comMouseReleased(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (!ComGuiState.isActive(this)) {
            return;
        }
        ComGuiState.mouseReleased(mouseX, mouseY, button);
        ci.cancel();
    }

    @Inject(method = "a(CI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comKeyTyped(char typedChar, int keyCode, CallbackInfo ci) {
        if (!ComGuiState.isActive(this)) {
            if (dev.elistrr.com.module.runtime.PackOrganizerState.isEnabled() && dev.elistrr.com.module.runtime.PackOrganizerState.searchFocused) {
                if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
                    dev.elistrr.com.module.runtime.PackOrganizerState.searchFocused = false;
                } else if (keyCode == Keyboard.KEY_BACK) {
                    String q = dev.elistrr.com.module.runtime.PackOrganizerState.searchQuery;
                    if (!q.isEmpty()) {
                        dev.elistrr.com.module.runtime.PackOrganizerState.searchQuery = q.substring(0, q.length() - 1);
                        if (dev.elistrr.com.module.runtime.PackOrganizerState.onSearchChanged != null) {
                            dev.elistrr.com.module.runtime.PackOrganizerState.onSearchChanged.run();
                        }
                    }
                } else if (typedChar >= 32 && typedChar <= 126 && dev.elistrr.com.module.runtime.PackOrganizerState.searchQuery.length() < 48) {
                    dev.elistrr.com.module.runtime.PackOrganizerState.searchQuery += typedChar;
                    if (dev.elistrr.com.module.runtime.PackOrganizerState.onSearchChanged != null) {
                        dev.elistrr.com.module.runtime.PackOrganizerState.onSearchChanged.run();
                    }
                }
                ci.cancel();
            }
            return;
        }
        try {
            ensureReflect();
            if (ComGuiState.handleKeyTyped(typedChar, keyCode)) {
                ci.cancel();
                return;
            }
            int modKey = Keyboard.getKeyIndex(ComRuntime.getProfiles().getActiveProfile().settings.keyModMenu);
            if (ComGuiState.getView() == ComGuiState.View.HUD_EDITOR && (keyCode == Keyboard.KEY_RSHIFT || (modKey > 0 && keyCode == modKey))) {
                ComGuiState.setView(ComGuiState.View.MODS);
                ci.cancel();
                return;
            }
            if (ComGuiState.shouldCloseOnKey(keyCode, modKey)) {
                Object mc = fMc.get(this);
                ComGuiState.close();
                mDisplayGui.invoke(mc, new Object[]{null});
            }
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "m()V", at = @At("HEAD"), remap = false)
    private void comOnGuiClosed(CallbackInfo ci) {
        if (ComGuiState.isActive(this)) {
            ComGuiState.close();
        }
    }

    @Inject(method = "d()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void comDoesGuiPauseGame(CallbackInfoReturnable<Boolean> cir) {
        if (ComGuiState.isActive(this)) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method = "a(Ladd;II)V", at = @At("HEAD"), remap = false)
    private void comCaptureFoodTooltip(@org.spongepowered.asm.mixin.injection.Coerce Object stack, int x, int y, CallbackInfo ci) {
        comPendingFoodVal = 0;
        comPendingFoodSat = 0.0f;
        if (!dev.elistrr.com.module.runtime.SaturationState.isEnabled() || !dev.elistrr.com.module.runtime.SaturationState.cfg().showTooltipInfo || stack == null) {
            return;
        }
        try {
            if (!comTtInit) {
                Class<?> sc = Class.forName("add");
                cItemFood = Class.forName("acx");
                mStackGetItem = sc.getMethod("b");
                mFoodHeal = cItemFood.getMethod("g", sc);
                mFoodSat = cItemFood.getMethod("h", sc);
                comTtInit = true;
            }
            Object item = mStackGetItem.invoke(stack);
            if (cItemFood.isInstance(item)) {
                comPendingFoodVal = ((Integer) mFoodHeal.invoke(item, stack)).intValue();
                comPendingFoodSat = ((Float) mFoodSat.invoke(item, stack)).floatValue();
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "c_(I)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comMenuBlurWorldBg(int tint, CallbackInfo ci) {
        if (ComGuiState.isActive(this) || !dev.elistrr.com.module.runtime.MenuBlurState.isEnabled()) {
            return;
        }
        String cn = this.getClass().getName();
        boolean isPause = "bdp".equals(cn);
        boolean isInv = false;
        try {
            isInv = Class.forName("bex").isInstance(this);
        } catch (Throwable ignored) {
        }
        if (!isPause && !isInv) {
            return;
        }
        if (!dev.elistrr.com.module.runtime.MenuBlurState.shouldBlur(isPause, false)) {
            return;
        }
        try {
            ensureReflect();
            Object mc = fMc.get(this);
            int sw = fWidth.getInt(this);
            int sh = fHeight.getInt(this);
            int dw = fDisplayW.getInt(mc);
            int dh = fDisplayH.getInt(mc);
            dev.elistrr.com.render.ComGL.beginOverlayF(sw, sh, dw, dh);
            try {
                dev.elistrr.com.render.ComGL.blurCurrentFramebufferF(dw, dh, sw, sh);
                int bg = dev.elistrr.com.module.runtime.MenuBlurState.getBgColorFor(isPause, false);
                if (((bg >>> 24) & 0xFF) > 0) {
                    dev.elistrr.com.render.ComGL.drawRect(0.0f, 0.0f, sw, sh, bg);
                }
            } finally {
                dev.elistrr.com.render.ComGL.endOverlay();
            }
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }

    @org.spongepowered.asm.mixin.injection.ModifyArg(
        method = "a(Ladd;II)V",
        at = @At(value = "INVOKE", target = "Lbdw;a(Ljava/util/List;II)V"),
        index = 0,
        remap = false
    )
    private java.util.List<String> comAppendFoodTooltip(java.util.List<String> lines) {
        if (comPendingFoodVal > 0 && lines != null) {
            dev.elistrr.com.module.runtime.SaturationState.appendFoodTooltip(lines, comPendingFoodVal, comPendingFoodSat);
        }
        return lines;
    }
}