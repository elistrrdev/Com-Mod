package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.cosmetics.CosmeticRenderer;
import dev.elistrr.com.module.runtime.NickHiderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "blg", remap = false)
public abstract class AbstractClientPlayerMixin {
    private static Object steveSkinLoc = null;
    private static Method mMcGet;
    private static Field fMcPlayer;

    @Inject(method = "n()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void comHideCape(CallbackInfoReturnable<Boolean> cir) {
        if (CosmeticRenderer.hidesCape(this)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Inject(method = "r()Lbqx;", at = @At("HEAD"), cancellable = true, remap = false)
    private void comNickHiderSkin(CallbackInfoReturnable<Object> cir) {
        if (!NickHiderState.isEnabled()) {
            return;
        }
        try {
            if (mMcGet == null) {
                Class<?> bao = Class.forName("bao");
                mMcGet = bao.getMethod("B");
                fMcPlayer = bao.getField("h");
            }
            Object mc = mMcGet.invoke(null);
            Object selfPlayer = mc != null ? fMcPlayer.get(mc) : null;
            boolean isLocal = (this == selfPlayer);
            if (NickHiderState.shouldHideSkin(isLocal)) {
                if (steveSkinLoc == null) {
                    Constructor<?> c = Class.forName("bqx").getConstructor(String.class);
                    steveSkinLoc = c.newInstance("textures/entity/steve.png");
                }
                cir.setReturnValue(steveSkinLoc);
            }
        } catch (Throwable ignored) {
        }
    }
}