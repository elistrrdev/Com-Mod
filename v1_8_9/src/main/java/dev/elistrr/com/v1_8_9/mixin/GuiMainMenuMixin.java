package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.render.ComGuiState;
import dev.elistrr.com.render.ComStartMenuRenderer;
import dev.elistrr.com.render.UiSound;
import dev.elistrr.com.v1_8_9.ComScreenFactory;
import dev.elistrr.com.v1_8_9.GameMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

@Mixin(targets = "aya", remap = false)
public abstract class GuiMainMenuMixin {
    private static boolean comInitDone = false;
    private static Field fWidth;
    private static Field fHeight;
    private static Field fButtons;
    private static Field fMc;
    private static Field fDisplayW;
    private static Field fDisplayH;
    private static Field fGameSettings;
    private static Method mDisplayGui;
    private static Method mShutdown;
    private static Method mGetLangMgr;
    private static Method mGetSession;
    private static Method mGetUsername;
    private static Class<?> cGuiScreen;
    private static Constructor<?> cSelectWorld;
    private static Constructor<?> cMultiplayer;
    private static Constructor<?> cOptions;
    private static Constructor<?> cLanguage;

    private static void ensureReflect() throws Exception {
        if (comInitDone) {
            return;
        }
        Class<?> guiScreen = Class.forName("axu");
        Class<?> mcClass = Class.forName("ave");
        Class<?> gsClass = Class.forName("avh");
        Class<?> langClass = Class.forName("bns");
        Class<?> sessionClass = Class.forName("avm");

        fWidth = guiScreen.getField("l");
        fHeight = guiScreen.getField("m");
        fButtons = guiScreen.getDeclaredField("n");
        fButtons.setAccessible(true);
        fMc = guiScreen.getDeclaredField("j");
        fMc.setAccessible(true);

        fDisplayW = mcClass.getField("d");
        fDisplayH = mcClass.getField("e");
        fGameSettings = mcClass.getField("t");

        mDisplayGui = mcClass.getMethod("a", guiScreen);
        mShutdown = mcClass.getMethod("m");
        mGetLangMgr = mcClass.getMethod("S");
        mGetSession = mcClass.getMethod("L");
        mGetUsername = sessionClass.getMethod("c");

        cSelectWorld = Class.forName("axv").getConstructor(guiScreen);
        cMultiplayer = Class.forName("azh").getConstructor(guiScreen);
        cOptions = Class.forName("axn").getConstructor(guiScreen, gsClass);
        cLanguage = Class.forName("axl").getConstructor(guiScreen, gsClass, langClass);
        cGuiScreen = guiScreen;
        GameMenu.providePanorama();
        comInitDone = true;
    }

    @Inject(method = "b()V", at = @At("RETURN"), remap = false)
    private void comInitGui(CallbackInfo ci) {
        try {
            ensureReflect();
            List<?> buttons = (List<?>) fButtons.get(this);
            if (buttons != null) {
                buttons.clear();
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(IIF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comDrawScreen(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        try {
            ensureReflect();
            int sw = fWidth.getInt(this);
            int sh = fHeight.getInt(this);
            Object mc = fMc.get(this);
            int dw = fDisplayW.getInt(mc);
            int dh = fDisplayH.getInt(mc);
            String user = System.getProperty("com.account.name");
            if (user == null || user.trim().isEmpty()) {
                Object session = mGetSession.invoke(mc);
                if (session != null) {
                    user = String.valueOf(mGetUsername.invoke(session));
                }
            }
            ComStartMenuRenderer.render(this, sw, sh, dw, dh, mouseX, mouseY, user);
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(III)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comMouseClicked(int mouseX, int mouseY, int button, CallbackInfo ci) {
        try {
            ensureReflect();
            int sw = fWidth.getInt(this);
            int sh = fHeight.getInt(this);
            Object mc = fMc.get(this);
            int dw = fDisplayW.getInt(mc);
            int dh = fDisplayH.getInt(mc);
            ComStartMenuRenderer.Action action = ComStartMenuRenderer.handleClick(sw, sh, dw, dh, mouseX, mouseY, button);
            if (action == ComStartMenuRenderer.Action.NONE) {
                ci.cancel();
                return;
            }
            UiSound.click();
            Object gs = fGameSettings.get(mc);
            if (action == ComStartMenuRenderer.Action.SINGLEPLAYER) {
                mDisplayGui.invoke(mc, cSelectWorld.newInstance(this));
            } else if (action == ComStartMenuRenderer.Action.MULTIPLAYER) {
                mDisplayGui.invoke(mc, cMultiplayer.newInstance(this));
            } else if (action == ComStartMenuRenderer.Action.MODS || action == ComStartMenuRenderer.Action.COSMETICS) {
                Object screen = ComScreenFactory.create(cGuiScreen);
                ComGuiState.open(screen, action == ComStartMenuRenderer.Action.MODS ? ComGuiState.View.MODS : ComGuiState.View.COSMETICS, this);
                mDisplayGui.invoke(mc, screen);
            } else if (action == ComStartMenuRenderer.Action.OPTIONS) {
                mDisplayGui.invoke(mc, cOptions.newInstance(this, gs));
            } else if (action == ComStartMenuRenderer.Action.LANGUAGE) {
                Object lm = mGetLangMgr.invoke(mc);
                mDisplayGui.invoke(mc, cLanguage.newInstance(this, gs, lm));
            } else if (action == ComStartMenuRenderer.Action.QUIT) {
                mShutdown.invoke(mc);
            }
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(CI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comKeyTyped(char typedChar, int keyCode, CallbackInfo ci) {
        ComStartMenuRenderer.handleKey(keyCode);
        ci.cancel();
    }
}