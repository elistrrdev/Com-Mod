package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.module.runtime.HudRenderer;
import dev.elistrr.com.module.runtime.Visuals17State;
import dev.elistrr.com.render.ComGuiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "avo", remap = false)
public abstract class GuiIngameMixin {
    private static boolean comIngameInit = false;
    private static Field fMc;
    private static Field fDisplayW;
    private static Field fDisplayH;
    private static Field fGameSettings;
    private static Field fHideGui;
    private static Field fShowDebug;
    private static Field fHealthHighlightTick;
    private static Constructor<?> cScaledRes;
    private static Method mGetScaledW;
    private static Method mGetScaledH;

    private static void ensureReflect() throws Exception {
        if (comIngameInit) {
            return;
        }
        Class<?> ingame = Class.forName("avo");
        Class<?> mcClass = Class.forName("ave");
        Class<?> gsClass = Class.forName("avh");
        Class<?> srClass = Class.forName("avr");
        fMc = ingame.getDeclaredField("j");
        fMc.setAccessible(true);
        fHealthHighlightTick = ingame.getDeclaredField("F");
        fHealthHighlightTick.setAccessible(true);
        fDisplayW = mcClass.getField("d");
        fDisplayH = mcClass.getField("e");
        fGameSettings = mcClass.getField("t");
        fHideGui = gsClass.getField("aA");
        fShowDebug = gsClass.getField("aC");
        cScaledRes = srClass.getConstructor(mcClass);
        mGetScaledW = srClass.getMethod("a");
        mGetScaledH = srClass.getMethod("b");
        comIngameInit = true;
    }

    @Inject(method = "b()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void comShowCrosshair(CallbackInfoReturnable<Boolean> cir) {
        if (ComGuiState.isAnyOpen()) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Inject(method = "d(Lavr;)V", at = @At("HEAD"), remap = false)
    private void comSuppressHealthFlash(CallbackInfo ci) {
        if (!Visuals17State.oldHealthFlashing()) {
            return;
        }
        try {
            ensureReflect();
            fHealthHighlightTick.setLong(this, 0L);
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(F)V", at = @At("RETURN"), remap = false)
    private void comRenderHud(float partialTicks, CallbackInfo ci) {
        if (ComGuiState.isAnyOpen()) {
            return;
        }
        try {
            ensureReflect();
            Object mc = fMc.get(this);
            if (mc == null) {
                return;
            }
            Object gs = fGameSettings.get(mc);
            boolean hideGui = gs != null && fHideGui.getBoolean(gs);
            boolean debugOpen = gs != null && fShowDebug.getBoolean(gs);
            Object sr = cScaledRes.newInstance(mc);
            int sw = ((Integer) mGetScaledW.invoke(sr)).intValue();
            int sh = ((Integer) mGetScaledH.invoke(sr)).intValue();
            int dw = fDisplayW.getInt(mc);
            int dh = fDisplayH.getInt(mc);
            HudRenderer.renderIngame(sw, sh, dw, dh, hideGui, debugOpen);
        } catch (Throwable ex) {
            ComDebug.log("1.8.9 GuiIngame HUD error: " + ex);
        }
    }
}