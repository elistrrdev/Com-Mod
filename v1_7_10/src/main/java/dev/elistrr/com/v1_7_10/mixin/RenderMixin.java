package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.module.runtime.NametagsState;
import org.lwjgl.opengl.GL11;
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
import java.util.List;

@Mixin(targets = "bno", remap = false)
public abstract class RenderMixin {
    private static Method mMcGet;
    private static Field fMcPlayer;
    private static Field fMcSettings;
    private static Field fThirdPerson;
    private static Method mGuiEnabled;
    private static Method mGetNetHandler;
    private static Field fInfoList;
    private static Field fInfoName;
    private static Field fInfoPing;
    private static Method mGetEntityName;
    private static Class<?> cPlayer;
    private static boolean comLabelIsLocal = false;
    private static Object comCurrentLabelEntity = null;

    private static void ensureRefs() throws Exception {
        if (mMcGet != null) return;
        Class<?> bao = Class.forName("bao");
        mMcGet = bao.getMethod("B");
        fMcPlayer = bao.getField("h");
        fMcSettings = bao.getField("u");
        fThirdPerson = Class.forName("bbj").getField("aw");
        mGuiEnabled = bao.getMethod("w");
        mGetNetHandler = bao.getMethod("v");
        fInfoList = Class.forName("bjb").getField("b");
        Class<?> bgu = Class.forName("bgu");
        fInfoName = bgu.getField("a");
        fInfoPing = bgu.getField("b");
        cPlayer = Class.forName("yz");
        mGetEntityName = Class.forName("yz").getMethod("b_");
    }

    private static int lookupPlayerPing(Object mc, Object entity) {
        if (mc == null || entity == null || !cPlayer.isInstance(entity)) return -1;
        try {
            Object targetName = mGetEntityName.invoke(entity);
            if (targetName == null) return -1;
            String tn = targetName.toString();
            Object nh = mGetNetHandler.invoke(mc);
            if (nh == null) return -1;
            List<?> list = (List<?>) fInfoList.get(nh);
            if (list == null) return -1;
            for (int i = 0; i < list.size(); i++) {
                Object info = list.get(i);
                if (info == null) continue;
                Object gn = fInfoName.get(info);
                if (gn != null && tn.equalsIgnoreCase(gn.toString())) {
                    return fInfoPing.getInt(info);
                }
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }

    @ModifyVariable(
        method = "a(Lsa;Ljava/lang/String;DDDI)V",
        at = @At(value = "INVOKE", target = "Lbbu;a(Ljava/lang/String;)I", ordinal = 0),
        argsOnly = true,
        ordinal = 0,
        remap = false
    )
    private String comAppendPingToNametag(String str) {
        if (!ComRuntime.isModuleEnabled("ping") || comCurrentLabelEntity == null) return str;
        ModuleConfigs.PingConfig pc = ComRuntime.getModuleConfigs().ping;
        if (!pc.pingNametag || !pc.renderPingAboveNames || str == null) return str;
        try {
            ensureRefs();
            Object mc = mMcGet.invoke(null);
            int ping = lookupPlayerPing(mc, comCurrentLabelEntity);
            if (ping >= 0) {
                String col = ping < 65 ? "\u00a7a" : (ping < 120 ? "\u00a7e" : (ping < 250 ? "\u00a7c" : "\u00a74"));
                return str + " " + col + ping + "ms";
            }
        } catch (Throwable ignored) {
        }
        return str;
    }

    @Inject(method = "a(Lsa;Ljava/lang/String;DDDI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comNametagHead(@Coerce Object entity, String str, double x, double y, double z, int maxDist, CallbackInfo ci) {
        comCurrentLabelEntity = entity;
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
            Object mc = mMcGet.invoke(null);
            comLabelIsLocal = mc != null && (entity == fMcPlayer.get(mc));
        } catch (Throwable ignored) {
            comLabelIsLocal = false;
        }
    }

    @Redirect(
        method = "a(Lsa;Ljava/lang/String;DDDI)V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V"),
        remap = false
    )
    private void comFixFrontViewPitch(float angle, float x, float y, float z) {
        float out = angle;
        if (x == 1.0f && y == 0.0f && z == 0.0f) {
            try {
                ensureRefs();
                Object mc = mMcGet.invoke(null);
                Object gs = mc != null ? fMcSettings.get(mc) : null;
                if (gs != null && fThirdPerson.getInt(gs) == 2) {
                    out = -angle;
                }
            } catch (Throwable ignored) {
            }
        }
        GL11.glRotatef(out, x, y, z);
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

    @Inject(method = "c(Lsa;DDDFF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comEntityShadow(@Coerce Object entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        if (dev.elistrr.com.module.runtime.OverlayState.hideEntityShadow()) {
            ci.cancel();
        }
    }
}