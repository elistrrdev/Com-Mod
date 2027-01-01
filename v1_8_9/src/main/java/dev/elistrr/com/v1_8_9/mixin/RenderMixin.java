package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.module.runtime.NametagsState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "biv", remap = false)
public abstract class RenderMixin {
    private static Field fMcInstance;
    private static Field fMcPlayer;
    private static Field fMcSettings;
    private static Field fThirdPerson;
    private static Method mGuiEnabled;
    private static boolean comLabelIsLocal = false;
    private static Object comCurrentLabelEntity = null;

    private static void ensureRefs() throws Exception {
        if (fMcInstance != null) return;
        Class<?> ave = Class.forName("ave");
        fMcInstance = ave.getDeclaredField("S");
        fMcInstance.setAccessible(true);
        fMcPlayer = ave.getField("h");
        fMcSettings = ave.getField("t");
        fThirdPerson = Class.forName("avh").getField("aB");
        mGuiEnabled = ave.getMethod("v");
    }

    @ModifyVariable(
        method = "a(Lpk;Ljava/lang/String;DDDI)V",
        at = @At(value = "INVOKE", target = "Lavn;a(Ljava/lang/String;)I", ordinal = 0),
        argsOnly = true,
        ordinal = 0,
        remap = false
    )
    private String comAppendPingToNametag(String str) {
        if (comCurrentLabelEntity == null || !ComRuntime.isModuleEnabled("ping")) return str;
        try {
            ensureRefs();
            return dev.elistrr.com.module.runtime.PlayerNames.withPing(str, fMcInstance.get(null), comCurrentLabelEntity);
        } catch (Throwable ignored) {
        }
        return str;
    }

    @Inject(method = "a(Lpk;Ljava/lang/String;DDDI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comNametagHead(@Coerce Object entity, String str, double x, double y, double z, int maxDist, CallbackInfo ci) {
        if (dev.elistrr.com.module.runtime.OverlayState.allNametagsHidden) {
            ci.cancel();
            return;
        }
        try {
            ensureRefs();
            if (NametagsState.isEnabled() && !Boolean.TRUE.equals(mGuiEnabled.invoke(null)) && NametagsState.shouldHideInF1()) {
                ci.cancel();
                return;
            }
            Object mc = fMcInstance.get(null);
            comLabelIsLocal = mc != null && (entity == fMcPlayer.get(mc));
        } catch (Throwable ignored) {
            comLabelIsLocal = false;
        }
        comCurrentLabelEntity = entity;
    }

    @Inject(method = "a(Lpk;Ljava/lang/String;DDDI)V", at = @At("RETURN"), remap = false)
    private void comNametagReturn(CallbackInfo ci) {
        comCurrentLabelEntity = null;
    }

    @Redirect(
        method = "a(Lpk;Ljava/lang/String;DDDI)V",
        at = @At(value = "INVOKE", target = "Lbfl;b(FFFF)V"),
        remap = false
    )
    private void comFixFrontViewPitch(float angle, float x, float y, float z) {
        float out = angle;
        if (x == 1.0f && y == 0.0f && z == 0.0f) {
            try {
                ensureRefs();
                Object mc = fMcInstance.get(null);
                Object gs = mc != null ? fMcSettings.get(mc) : null;
                if (gs != null && fThirdPerson.getInt(gs) == 2) {
                    out = -angle;
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            Class.forName("bfl").getMethod("b", float.class, float.class, float.class, float.class)
                .invoke(null, Float.valueOf(out), Float.valueOf(x), Float.valueOf(y), Float.valueOf(z));
        } catch (Throwable ignored) {
        }
    }

    @ModifyArg(
        method = "a(Lpk;Ljava/lang/String;DDDI)V",
        at = @At(value = "INVOKE", target = "Lbfd;a(FFFF)Lbfd;"),
        index = 3,
        remap = false
    )
    private float comNametagBgAlpha(float alpha) {
        if (NametagsState.isEnabled()) {
            return NametagsState.getBackgroundAlpha();
        }
        return alpha;
    }

    @Redirect(
        method = "a(Lpk;Ljava/lang/String;DDDI)V",
        at = @At(value = "INVOKE", target = "Lavn;a(Ljava/lang/String;III)I"),
        remap = false
    )
    private int comNametagDrawText(@Coerce Object fr, String text, int x, int y, int color) {
        try {
            int outCol = color;
            if (comLabelIsLocal && NametagsState.isEnabled() && NametagsState.cfg().replaceOwnNametagColor && color == -1) {
                outCol = NametagsState.getOwnTextColorArgb();
            }
            if (NametagsState.shouldUseShadow() && color == -1) {
                return ((Integer) Class.forName("avn").getMethod("a", String.class, float.class, float.class, int.class, boolean.class)
                    .invoke(fr, text, Float.valueOf(x), Float.valueOf(y), Integer.valueOf(outCol), Boolean.TRUE)).intValue();
            }
            return ((Integer) Class.forName("avn").getMethod("a", String.class, int.class, int.class, int.class)
                .invoke(fr, text, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(outCol))).intValue();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    @Inject(method = "c(Lpk;DDDFF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comEntityShadow(@Coerce Object entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        if (dev.elistrr.com.module.runtime.OverlayState.hideEntityShadow()) {
            ci.cancel();
        }
    }
}