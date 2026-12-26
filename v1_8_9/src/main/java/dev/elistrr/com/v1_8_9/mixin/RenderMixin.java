package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.NametagsState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "biv", remap = false)
public abstract class RenderMixin {
    private static Field fMcInstance;
    private static Field fMcPlayer;
    private static Method mGuiEnabled;
    private static boolean comLabelIsLocal = false;

    private static void ensureRefs() throws Exception {
        if (fMcInstance != null) return;
        Class<?> ave = Class.forName("ave");
        fMcInstance = ave.getDeclaredField("S");
        fMcInstance.setAccessible(true);
        fMcPlayer = ave.getField("h");
        mGuiEnabled = ave.getMethod("v");
    }

    @Inject(method = "a(Lpk;Ljava/lang/String;DDDI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comNametagHead(@Coerce Object entity, String str, double x, double y, double z, int maxDist, CallbackInfo ci) {
        if (!NametagsState.isEnabled()) {
            comLabelIsLocal = false;
            return;
        }
        try {
            ensureRefs();
            if (!Boolean.TRUE.equals(mGuiEnabled.invoke(null)) && NametagsState.shouldHideInF1()) {
                ci.cancel();
                return;
            }
            Object mc = fMcInstance.get(null);
            if (mc != null) {
                comLabelIsLocal = (entity == fMcPlayer.get(mc));
            }
        } catch (Throwable ignored) {
            comLabelIsLocal = false;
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
}