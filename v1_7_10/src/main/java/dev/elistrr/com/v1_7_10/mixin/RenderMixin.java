package dev.elistrr.com.v1_7_10.mixin;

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

@Mixin(targets = "bno", remap = false)
public abstract class RenderMixin {
    private static Method mMcGet;
    private static Field fMcPlayer;
    private static Method mGuiEnabled;
    private static boolean comLabelIsLocal = false;

    private static void ensureRefs() throws Exception {
        if (mMcGet != null) return;
        Class<?> bao = Class.forName("bao");
        mMcGet = bao.getMethod("B");
        fMcPlayer = bao.getField("h");
        mGuiEnabled = bao.getMethod("w");
    }

    @Inject(method = "a(Lsa;Ljava/lang/String;DDDI)V", at = @At("HEAD"), cancellable = true, remap = false)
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
            Object mc = mMcGet.invoke(null);
            if (mc != null) {
                comLabelIsLocal = (entity == fMcPlayer.get(mc));
            }
        } catch (Throwable ignored) {
            comLabelIsLocal = false;
        }
    }

    @ModifyArg(
        method = "a(Lsa;Ljava/lang/String;DDDI)V",
        at = @At(value = "INVOKE", target = "Lbmh;a(FFFF)V"),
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
        method = "a(Lsa;Ljava/lang/String;DDDI)V",
        at = @At(value = "INVOKE", target = "Lbbu;b(Ljava/lang/String;III)I"),
        remap = false
    )
    private int comNametagDrawText(@Coerce Object fr, String text, int x, int y, int color) {
        try {
            int outCol = color;
            if (comLabelIsLocal && NametagsState.isEnabled() && NametagsState.cfg().replaceOwnNametagColor && color == -1) {
                outCol = NametagsState.getOwnTextColorArgb();
            }
            if (NametagsState.shouldUseShadow() && color == -1) {
                return ((Integer) Class.forName("bbu").getMethod("a", String.class, int.class, int.class, int.class)
                    .invoke(fr, text, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(outCol))).intValue();
            }
            return ((Integer) Class.forName("bbu").getMethod("b", String.class, int.class, int.class, int.class)
                .invoke(fr, text, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(outCol))).intValue();
        } catch (Throwable ignored) {
            return 0;
        }
    }
}