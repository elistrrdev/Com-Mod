package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.module.runtime.TntCountdownState;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "boy", remap = false)
public abstract class RenderTNTPrimedMixin {
    private static boolean comTntInit;
    private static Field fFuse;
    private static Field fHeight;
    private static Field fRm;
    private static Field fRmYaw;
    private static Field fRmPitch;
    private static Method mGetFr;
    private static Method mFrWidth;
    private static Method mFrDraw;

    private static void ensureReflect() throws Exception {
        if (comTntInit) return;
        fFuse = Class.forName("xw").getField("a");
        fHeight = Class.forName("sa").getField("N");
        fRm = Class.forName("bno").getDeclaredField("b");
        fRm.setAccessible(true);
        Class<?> rm = Class.forName("bnn");
        fRmYaw = rm.getField("j");
        fRmPitch = rm.getField("k");
        mGetFr = rm.getMethod("a");
        Class<?> fr = Class.forName("bbu");
        mFrWidth = fr.getMethod("a", String.class);
        mFrDraw = fr.getMethod("a", String.class, int.class, int.class, int.class, boolean.class);
        comTntInit = true;
    }

    @Inject(method = "a(Lxw;DDDFF)V", at = @At("RETURN"), remap = false)
    private void comRenderTntCountdown(@Coerce Object tnt, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        if (!TntCountdownState.isEnabled() || tnt == null) {
            return;
        }
        try {
            ensureReflect();
            int fuse = fFuse.getInt(tnt);
            ModuleConfigs.TntCountdownConfig cfg = TntCountdownState.cfg();
            if (fuse + cfg.adjustFuseTime <= 0) {
                return;
            }
            Object rm = fRm.get(this);
            Object fr = rm == null ? null : mGetFr.invoke(rm);
            if (fr == null) return;

            String prefix = cfg.textPrefix == null ? "" : cfg.textPrefix;
            String num = TntCountdownState.formatSeconds(fuse, partialTicks);
            int prefW = prefix.isEmpty() ? 0 : ((Integer) mFrWidth.invoke(fr, prefix)).intValue();
            int numW = ((Integer) mFrWidth.invoke(fr, num)).intValue();
            int totalW = prefW + numW;
            int halfW = totalW / 2;
            float viewYaw = fRmYaw.getFloat(rm);
            float viewPitch = fRmPitch.getFloat(rm);
            float h = fHeight.getFloat(tnt);

            GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
            GL11.glPushMatrix();
            try {
                GL11.glTranslated(x, y + h + 0.5, z);
                GL11.glNormal3f(0.0f, 1.0f, 0.0f);
                GL11.glRotatef(-viewYaw, 0.0f, 1.0f, 0.0f);
                GL11.glRotatef(viewPitch, 1.0f, 0.0f, 0.0f);
                GL11.glScalef(-0.02666667f, -0.02666667f, 0.02666667f);
                GL11.glDisable(GL11.GL_LIGHTING);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                if (cfg.showBackground) {
                    GL11.glDisable(GL11.GL_TEXTURE_2D);
                    GL11.glDepthMask(false);
                    GL11.glColor4f(0.0f, 0.0f, 0.0f, 0.25f);
                    GL11.glBegin(GL11.GL_QUADS);
                    GL11.glVertex3f(-halfW - 1.0f, -1.0f, 0.0f);
                    GL11.glVertex3f(-halfW - 1.0f, 8.0f, 0.0f);
                    GL11.glVertex3f(halfW + 1.0f, 8.0f, 0.0f);
                    GL11.glVertex3f(halfW + 1.0f, -1.0f, 0.0f);
                    GL11.glEnd();
                    GL11.glEnable(GL11.GL_TEXTURE_2D);
                    GL11.glDepthMask(true);
                }
                int numCol = TntCountdownState.getCountdownColor(fuse);
                int prefCol = TntCountdownState.getPrefixColor();
                if (!prefix.isEmpty()) {
                    mFrDraw.invoke(fr, prefix, Integer.valueOf(-halfW), Integer.valueOf(0), Integer.valueOf(prefCol), Boolean.valueOf(cfg.textShadow));
                }
                mFrDraw.invoke(fr, num, Integer.valueOf(-halfW + prefW), Integer.valueOf(0), Integer.valueOf(numCol), Boolean.valueOf(cfg.textShadow));
            } finally {
                GL11.glPopMatrix();
                GL11.glPopAttrib();
            }
        } catch (Throwable ignored) {
        }
    }
}