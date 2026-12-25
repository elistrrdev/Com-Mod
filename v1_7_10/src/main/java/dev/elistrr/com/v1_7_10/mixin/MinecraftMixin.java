package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.render.ComGuiState;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bao", remap = false)
public abstract class MinecraftMixin {
    private static boolean comMcInit = false;
    private static boolean comModKeyWasDown = false;
    private static Field fWorld;
    private static Field fCurrentScreen;
    private static Field fFullscreen;
    private static Field fDisplayW;
    private static Field fDisplayH;
    private static Method mDisplayGui;
    private static Method mResize;
    private static Method mUpdateDisplay;
    private static Constructor<?> cGuiScreen;
    private static int savedWinW = 1280;
    private static int savedWinH = 720;
    private static int savedWinX = 100;
    private static int savedWinY = 100;

    private static void ensureReflect() throws Exception {
        if (comMcInit) {
            return;
        }
        Class<?> mcClass = Class.forName("bao");
        Class<?> guiScreen = Class.forName("bdw");
        fWorld = mcClass.getField("f");
        fCurrentScreen = mcClass.getField("n");
        fFullscreen = mcClass.getDeclaredField("N");
        fFullscreen.setAccessible(true);
        fDisplayW = mcClass.getField("d");
        fDisplayH = mcClass.getField("e");
        mDisplayGui = mcClass.getMethod("a", guiScreen);
        mResize = mcClass.getDeclaredMethod("a", int.class, int.class);
        mResize.setAccessible(true);
        mUpdateDisplay = mcClass.getMethod("g");
        cGuiScreen = guiScreen.getConstructor();
        comMcInit = true;
    }

    @Inject(method = "p()V", at = @At("RETURN"), remap = false)
    private void comRunTick(CallbackInfo ci) {
        try {
            ensureReflect();
            String keyName = ComRuntime.getProfiles().getActiveProfile().settings.keyModMenu;
            int keyCode = Keyboard.getKeyIndex(keyName);
            boolean down = keyCode > 0 && Keyboard.isKeyDown(keyCode);
            if (down && !comModKeyWasDown) {
                if (fWorld.get(this) != null && fCurrentScreen.get(this) == null) {
                    Object screen = cGuiScreen.newInstance();
                    ComGuiState.open(screen, ComGuiState.View.HUD_EDITOR);
                    mDisplayGui.invoke(this, screen);
                }
            }
            comModKeyWasDown = down;
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "m()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comToggleFullscreen(CallbackInfo ci) {
        if (!ComRuntime.getProfiles().getActiveProfile().settings.borderlessFullscreen) {
            return;
        }
        try {
            ensureReflect();
            boolean nextFs = !fFullscreen.getBoolean(this);
            fFullscreen.setBoolean(this, nextFs);
            if (nextFs) {
                savedWinW = Math.max(320, Display.getWidth());
                savedWinH = Math.max(240, Display.getHeight());
                savedWinX = Display.getX();
                savedWinY = Display.getY();
                DisplayMode dm = Display.getDesktopDisplayMode();
                System.setProperty("org.lwjgl.opengl.Window.undecorated", "true");
                Display.setFullscreen(false);
                Display.setResizable(false);
                Display.setDisplayMode(dm);
                Display.setLocation(0, 0);
                fDisplayW.setInt(this, dm.getWidth());
                fDisplayH.setInt(this, dm.getHeight());
                mResize.invoke(this, Integer.valueOf(dm.getWidth()), Integer.valueOf(dm.getHeight()));
            } else {
                System.setProperty("org.lwjgl.opengl.Window.undecorated", "false");
                Display.setFullscreen(false);
                Display.setResizable(true);
                Display.setDisplayMode(new DisplayMode(savedWinW, savedWinH));
                Display.setLocation(savedWinX, savedWinY);
                fDisplayW.setInt(this, savedWinW);
                fDisplayH.setInt(this, savedWinH);
                mResize.invoke(this, Integer.valueOf(savedWinW), Integer.valueOf(savedWinH));
            }
            mUpdateDisplay.invoke(this);
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }
}