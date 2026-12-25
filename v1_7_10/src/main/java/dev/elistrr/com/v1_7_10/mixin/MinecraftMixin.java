package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.render.ComGuiState;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bao", remap = false)
public abstract class MinecraftMixin {
    private static boolean comMcInit = false;
    private static boolean comModKeyWasDown = false;
    private static boolean comInitialFsChecked = false;
    private static boolean comLastActive = true;
    private static Field fWorld;
    private static Field fCurrentScreen;
    private static Field fFullscreen;
    private static Field fDisplayW;
    private static Field fDisplayH;
    private static Method mDisplayGui;
    private static Method mResize;
    private static Method mUpdateFb;
    private static Method mUpdateDisplay;
    private static Method mToggleFs;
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
        mUpdateFb = mcClass.getDeclaredMethod("an");
        mUpdateFb.setAccessible(true);
        mUpdateDisplay = mcClass.getMethod("g");
        mToggleFs = mcClass.getMethod("o");
        cGuiScreen = guiScreen.getConstructor();
        comMcInit = true;
        ComDebug.log("1.7.10 MinecraftMixin initialized");
    }

    private static void applyBorderless(Object mc, boolean nextFs) throws Exception {
        fFullscreen.setBoolean(mc, nextFs);
        ComDebug.log("1.7.10 borderless nextFs=" + nextFs + " wasDisplayFs=" + Display.isFullscreen() + " active=" + Display.isActive() + " size=" + Display.getWidth() + "x" + Display.getHeight());
        if (Display.isFullscreen()) {
            System.setProperty("org.lwjgl.opengl.Window.undecorated", nextFs ? "true" : "false");
            Display.setFullscreen(false);
        }
        if (nextFs) {
            DisplayMode dm = Display.getDesktopDisplayMode();
            if (Display.getWidth() < dm.getWidth() - 10 && Display.getHeight() < dm.getHeight() - 30) {
                savedWinW = Math.max(320, Display.getWidth());
                savedWinH = Math.max(240, Display.getHeight());
                savedWinX = Display.getX();
                savedWinY = Display.getY();
            }
            boolean alreadyBorderless = !Display.isFullscreen()
                && Display.getWidth() == dm.getWidth()
                && Display.getHeight() == dm.getHeight()
                && Display.getX() == 0
                && Display.getY() == 0
                && "true".equalsIgnoreCase(System.getProperty("org.lwjgl.opengl.Window.undecorated"));
            if (!alreadyBorderless) {
                System.setProperty("org.lwjgl.opengl.Window.undecorated", "false");
                Display.setLocation(0, 0);
                System.setProperty("org.lwjgl.opengl.Window.undecorated", "true");
                Display.setResizable(false);
                Display.setDisplayMode(new DisplayMode(dm.getWidth(), dm.getHeight()));
            }
            fDisplayW.setInt(mc, dm.getWidth());
            fDisplayH.setInt(mc, dm.getHeight());
        } else {
            System.setProperty("org.lwjgl.opengl.Window.undecorated", "false");
            Display.setResizable(true);
            Display.setDisplayMode(new DisplayMode(savedWinW, savedWinH));
            Display.setLocation(savedWinX, savedWinY);
            fDisplayW.setInt(mc, savedWinW);
            fDisplayH.setInt(mc, savedWinH);
        }
        if (fCurrentScreen.get(mc) != null) {
            mResize.invoke(mc, Integer.valueOf(fDisplayW.getInt(mc)), Integer.valueOf(fDisplayH.getInt(mc)));
        } else {
            mUpdateFb.invoke(mc);
        }
        mUpdateDisplay.invoke(mc);
        ComDebug.log("1.7.10 borderless complete " + fDisplayW.getInt(mc) + "x" + fDisplayH.getInt(mc));
    }

    @Inject(method = "p()V", at = @At("RETURN"), remap = false)
    private void comRunTick(CallbackInfo ci) {
        try {
            ensureReflect();
            if (!comInitialFsChecked) {
                comInitialFsChecked = true;
                boolean wantFs = ComRuntime.getProfiles().getActiveProfile().settings.borderlessFullscreen
                    && (Display.isFullscreen() || fFullscreen.getBoolean(this) || "true".equalsIgnoreCase(System.getProperty("org.lwjgl.opengl.Window.undecorated")));
                if (wantFs) {
                    DisplayMode dm = Display.getDesktopDisplayMode();
                    boolean alreadyClean = !Display.isFullscreen()
                        && Display.getWidth() == dm.getWidth()
                        && Display.getHeight() == dm.getHeight()
                        && Display.getX() == 0
                        && Display.getY() == 0;
                    if (alreadyClean) {
                        fFullscreen.setBoolean(this, true);
                        ComDebug.log("1.7.10 startup already clean borderless " + dm.getWidth() + "x" + dm.getHeight());
                    } else {
                        applyBorderless(this, true);
                    }
                }
            }
            boolean active = Display.isActive();
            if (active != comLastActive) {
                comLastActive = active;
                ComDebug.log("1.7.10 focus active=" + active + " fsField=" + fFullscreen.getBoolean(this) + " dispFs=" + Display.isFullscreen() + " size=" + Display.getWidth() + "x" + Display.getHeight() + " pos=" + Display.getX() + "," + Display.getY());
            }
            String keyName = ComRuntime.getProfiles().getActiveProfile().settings.keyModMenu;
            int keyCode = Keyboard.getKeyIndex(keyName);
            boolean down = keyCode > 0 && Keyboard.isKeyDown(keyCode);
            if (down && !comModKeyWasDown) {
                if (fWorld.get(this) != null && fCurrentScreen.get(this) == null) {
                    ComDebug.log("1.7.10 opening HUD editor via " + keyName);
                    Object screen = cGuiScreen.newInstance();
                    ComGuiState.open(screen, ComGuiState.View.HUD_EDITOR);
                    mDisplayGui.invoke(this, screen);
                }
            }
            comModKeyWasDown = down;
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 runTick error: " + ex);
        }
    }

    @Redirect(
        method = "ak()V",
        at = @At(value = "INVOKE", target = "Lbao;o()V"),
        remap = false
    )
    private void comSuppressUnfocusedFullscreen(@Coerce Object mc) {
        if (ComRuntime.getProfiles().getActiveProfile().settings.borderlessFullscreen) {
            return;
        }
        try {
            ensureReflect();
            mToggleFs.invoke(mc);
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 redirect toggleFullscreen error: " + ex);
        }
    }

    @Inject(method = "o()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comToggleFullscreen(CallbackInfo ci) {
        if (!ComRuntime.getProfiles().getActiveProfile().settings.borderlessFullscreen) {
            ComDebug.log("1.7.10 F11 vanilla fullscreen (borderless disabled)");
            return;
        }
        try {
            ensureReflect();
            boolean nextFs = !fFullscreen.getBoolean(this);
            applyBorderless(this, nextFs);
            ci.cancel();
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 F11 error: " + ex);
            ci.cancel();
        }
    }
}