package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.NickHiderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "avn", remap = false)
public abstract class FontRendererMixin {
    private static Field fMcInst;
    private static Method mGetSession;
    private static Method mGetUser;
    private static boolean sessionSeeded = false;

    private static void ensureLocalName() {
        if (sessionSeeded || !NickHiderState.getLocalPlayerName().isEmpty()) {
            return;
        }
        try {
            if (fMcInst == null) {
                Class<?> ave = Class.forName("ave");
                fMcInst = ave.getDeclaredField("S");
                fMcInst.setAccessible(true);
                mGetSession = ave.getMethod("L");
                mGetUser = Class.forName("avm").getMethod("c");
            }
            Object mc = fMcInst.get(null);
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

    @ModifyVariable(method = "a(Ljava/lang/String;FFIZ)I", at = @At("HEAD"), argsOnly = true, remap = false)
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