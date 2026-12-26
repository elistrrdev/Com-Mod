package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.NickHiderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.lang.reflect.Method;

@Mixin(targets = "bbu", remap = false)
public abstract class FontRendererMixin {
    private static Method mMcGet;
    private static Method mGetSession;
    private static Method mGetUser;
    private static boolean sessionSeeded = false;

    private static void ensureLocalName() {
        if (sessionSeeded || !NickHiderState.getLocalPlayerName().isEmpty()) {
            return;
        }
        try {
            if (mMcGet == null) {
                Class<?> bao = Class.forName("bao");
                mMcGet = bao.getMethod("B");
                mGetSession = bao.getMethod("M");
                mGetUser = Class.forName("bbs").getMethod("c");
            }
            Object mc = mMcGet.invoke(null);
            if (mc != null) {
                Object ses = mGetSession.invoke(mc);
                if (ses != null) {
                    Object u = mGetUser.invoke(ses);
                    if (u != null && !u.toString().isEmpty()) {
                        NickHiderState.setLocalPlayerName(u.toString());
                        sessionSeeded = true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @ModifyVariable(method = "a(Ljava/lang/String;IIIZ)I", at = @At("HEAD"), argsOnly = true, remap = false)
    private String comNickHiderDraw(String text) {
        ensureLocalName();
        return NickHiderState.transformText(text);
    }

    @ModifyVariable(method = "a(Ljava/lang/String;)I", at = @At("HEAD"), argsOnly = true, remap = false)
    private String comNickHiderWidth(String text) {
        ensureLocalName();
        return NickHiderState.transformText(text);
    }

    @ModifyVariable(method = "a(Ljava/lang/String;IZ)Ljava/lang/String;", at = @At("HEAD"), argsOnly = true, remap = false)
    private String comNickHiderTrim(String text) {
        ensureLocalName();
        return NickHiderState.transformText(text);
    }
}