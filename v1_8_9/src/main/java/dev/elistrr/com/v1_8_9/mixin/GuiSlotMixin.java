package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.PackOrganizerState;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;

@Mixin(targets = "awi", remap = false)
public abstract class GuiSlotMixin {
    private static boolean comSlotInit = false;
    private static Field fMc;
    private static Field fCurrentScreen;
    private static Field fWorld;
    private static Class<?> cPackScreen;
    private static Method mBindTex;
    private static Method mBflBindTex;
    private static Method mBflColor;
    private static int darkTexId = -1;

    private static void ensureReflect() throws Exception {
        if (comSlotInit) {
            return;
        }
        Class<?> awi = Class.forName("awi");
        Class<?> ave = Class.forName("ave");
        fMc = awi.getDeclaredField("a");
        fMc.setAccessible(true);
        fCurrentScreen = ave.getField("m");
        fWorld = ave.getField("f");
        cPackScreen = Class.forName("azo");
        mBindTex = Class.forName("bmj").getMethod("a", Class.forName("jy"));
        Class<?> bfl = Class.forName("bfl");
        mBflBindTex = bfl.getMethod("i", int.class);
        mBflColor = bfl.getMethod("c", float.class, float.class, float.class, float.class);
        comSlotInit = true;
    }

    private static boolean shouldTransparent(Object self) {
        if (!PackOrganizerState.isEnabled() || !PackOrganizerState.cfg().transparentBackground) {
            return false;
        }
        try {
            ensureReflect();
            Object mc = fMc.get(self);
            if (mc == null || fWorld.get(mc) == null) return false;
            Object scr = fCurrentScreen.get(mc);
            return scr != null && cPackScreen.isInstance(scr);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int ensureDarkTex() {
        if (darkTexId > 0) {
            return darkTexId;
        }
        darkTexId = GL11.glGenTextures();
        ByteBuffer buf = BufferUtils.createByteBuffer(4);
        buf.put((byte) 0).put((byte) 0).put((byte) 0).put((byte) 130).flip();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, darkTexId);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, 1, 1, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
        return darkTexId;
    }

    @Redirect(
        method = "a(IIF)V",
        at = @At(value = "INVOKE", target = "Lbmj;a(Ljy;)V", ordinal = 0),
        remap = false
    )
    private void comRedirectSlotDirt(@Coerce Object texMgr, @Coerce Object loc) {
        try {
            ensureReflect();
            if (shouldTransparent(this)) {
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                int id = ensureDarkTex();
                mBflBindTex.invoke(null, Integer.valueOf(id));
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
                return;
            }
            mBindTex.invoke(texMgr, loc);
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(IILbfx;)V", at = @At("HEAD"), remap = false)
    private void comRestoreBeforeHeader(int x, int y, @Coerce Object tess, CallbackInfo ci) {
        if (!shouldTransparent(this)) return;
        try {
            mBflBindTex.invoke(null, Integer.valueOf(0));
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
            mBflColor.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(IIF)V", at = @At("RETURN"), remap = false)
    private void comRestoreAfterSlot(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!shouldTransparent(this)) return;
        try {
            mBflBindTex.invoke(null, Integer.valueOf(0));
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
            mBflColor.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "c(IIII)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comSkipOverlayDirt(int startY, int endY, int startAlpha, int endAlpha, CallbackInfo ci) {
        if (shouldTransparent(this)) {
            ci.cancel();
        }
    }
}