package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.render.ComGuiState;
import org.lwjgl.input.Keyboard;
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
    private static Method mDisplayGui;
    private static Constructor<?> cGuiScreen;

    private static void ensureReflect() throws Exception {
        if (comMcInit) {
            return;
        }
        Class<?> mcClass = Class.forName("bao");
        Class<?> guiScreen = Class.forName("bdw");
        fWorld = mcClass.getField("f");
        fCurrentScreen = mcClass.getField("n");
        mDisplayGui = mcClass.getMethod("a", guiScreen);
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
}