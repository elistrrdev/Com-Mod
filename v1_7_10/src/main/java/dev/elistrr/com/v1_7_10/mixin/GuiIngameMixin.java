package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.module.runtime.HudRenderer;
import dev.elistrr.com.render.ComGuiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bbv", remap = false)
public abstract class GuiIngameMixin {
    private static Method comDrawModalRect = null;
    private static boolean comIngameInit = false;
    private static Field fMc;
    private static Field fDisplayW;
    private static Field fDisplayH;
    private static Field fGameSettings;
    private static Field fHideGui;
    private static Field fShowDebug;
    private static Constructor<?> cScaledRes;
    private static Method mGetScaledW;
    private static Method mGetScaledH;

    private static void ensureReflect() throws Exception {
        if (comIngameInit) {
            return;
        }
        Class<?> ingame = Class.forName("bbv");
        Class<?> mcClass = Class.forName("bao");
        Class<?> gsClass = Class.forName("bbj");
        Class<?> srClass = Class.forName("bca");
        fMc = ingame.getDeclaredField("k");
        fMc.setAccessible(true);
        fDisplayW = mcClass.getField("d");
        fDisplayH = mcClass.getField("e");
        fGameSettings = mcClass.getField("u");
        fHideGui = gsClass.getField("av");
        fShowDebug = gsClass.getField("ax");
        cScaledRes = srClass.getConstructor(mcClass, int.class, int.class);
        mGetScaledW = srClass.getMethod("a");
        mGetScaledH = srClass.getMethod("b");
        comIngameInit = true;
    }

    @Redirect(
        method = "a(FZII)V",
        at = @At(value = "INVOKE", target = "Lbbv;b(IIIIII)V", ordinal = 2),
        remap = false
    )
    private void comRedirectCrosshair(@Coerce Object self, int x, int y, int u, int v, int w, int h) {
        if ((ComGuiState.isAnyOpen() || ComGuiState.isSuppressCrosshair()) && u == 0 && v == 0 && w == 16 && h == 16) {
            return;
        }
        try {
            if (comDrawModalRect == null) {
                comDrawModalRect = Class.forName("bbv").getMethod("b", int.class, int.class, int.class, int.class, int.class, int.class);
            }
            comDrawModalRect.invoke(self, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(u), Integer.valueOf(v), Integer.valueOf(w), Integer.valueOf(h));
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(FZII)V", at = @At("RETURN"), remap = false)
    private void comRenderHud(float partialTicks, boolean hasScreen, int mouseX, int mouseY, CallbackInfo ci) {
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
            int dw = fDisplayW.getInt(mc);
            int dh = fDisplayH.getInt(mc);
            Object sr = cScaledRes.newInstance(mc, Integer.valueOf(dw), Integer.valueOf(dh));
            int sw = ((Integer) mGetScaledW.invoke(sr)).intValue();
            int sh = ((Integer) mGetScaledH.invoke(sr)).intValue();
            HudRenderer.renderIngame(sw, sh, dw, dh, hideGui, debugOpen);
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 GuiIngame HUD error: " + ex);
        }
    }
}