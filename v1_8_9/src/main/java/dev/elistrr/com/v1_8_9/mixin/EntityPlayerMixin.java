package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.ComboReachState;
import dev.elistrr.com.module.runtime.ParticleChangerState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "wn", remap = false)
public abstract class EntityPlayerMixin {
    private static Method mEnchantCrit;
    private static boolean comAtkInit;
    private static Method mGetMc;
    private static Field fMcPlayer;
    private static Field fObjMouseOver;
    private static Field fMopEntity;
    private static Field fMopHitVec;
    private static Method mGetEyePos;
    private static Method mVecDist;
    private static Method mGetEntityId;
    private static Method mGetAabb;
    private static Method mGetBorder;
    private static Class<?> cLiving;
    private static Field fMinX, fMinY, fMinZ, fMaxX, fMaxY, fMaxZ;
    private static Field fVecX, fVecY, fVecZ;

    private static void ensureAtkReflect() throws Exception {
        if (comAtkInit) return;
        Class<?> mcClass = Class.forName("ave");
        Class<?> entClass = Class.forName("pk");
        Class<?> mopClass = Class.forName("auh");
        Class<?> vecClass = Class.forName("aui");
        Class<?> aabbClass = Class.forName("aug");
        cLiving = Class.forName("pr");
        mGetMc = mcClass.getMethod("A");
        fMcPlayer = mcClass.getField("h");
        fObjMouseOver = mcClass.getField("s");
        fMopEntity = mopClass.getField("d");
        fMopHitVec = mopClass.getField("c");
        mGetEyePos = entClass.getMethod("e", float.class);
        mVecDist = vecClass.getMethod("f", vecClass);
        mGetEntityId = entClass.getMethod("F");
        mGetAabb = entClass.getMethod("aR");
        mGetBorder = entClass.getMethod("ao");
        fMinX = aabbClass.getField("a");
        fMinY = aabbClass.getField("b");
        fMinZ = aabbClass.getField("c");
        fMaxX = aabbClass.getField("d");
        fMaxY = aabbClass.getField("e");
        fMaxZ = aabbClass.getField("f");
        fVecX = vecClass.getField("a");
        fVecY = vecClass.getField("b");
        fVecZ = vecClass.getField("c");
        comAtkInit = true;
    }

    @Inject(method = "f(Lpk;)V", at = @At("HEAD"), remap = false)
    private void comAlwaysEnchantStrike(@Coerce Object target, CallbackInfo ci) {
        if (target != null) {
            try {
                ensureAtkReflect();
                Object mc = mGetMc.invoke(null);
                if (mc != null && this == fMcPlayer.get(mc) && cLiving.isInstance(target)) {
                    double dist = 0.0;
                    Object eye = mGetEyePos.invoke(this, Float.valueOf(1.0f));
                    Object mop = fObjMouseOver.get(mc);
                    if (mop != null && fMopEntity.get(mop) == target && fMopHitVec.get(mop) != null) {
                        dist = ((Double) mVecDist.invoke(eye, fMopHitVec.get(mop))).doubleValue();
                    } else {
                        Object bb = mGetAabb.invoke(target);
                        double pad = ((Float) mGetBorder.invoke(target)).floatValue();
                        double ex = fVecX.getDouble(eye);
                        double ey = fVecY.getDouble(eye);
                        double ez = fVecZ.getDouble(eye);
                        double cx = Math.max(fMinX.getDouble(bb) - pad, Math.min(ex, fMaxX.getDouble(bb) + pad));
                        double cy = Math.max(fMinY.getDouble(bb) - pad, Math.min(ey, fMaxY.getDouble(bb) + pad));
                        double cz = Math.max(fMinZ.getDouble(bb) - pad, Math.min(ez, fMaxZ.getDouble(bb) + pad));
                        double dx = ex - cx, dy = ey - cy, dz = ez - cz;
                        dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    }
                    int tid = ((Integer) mGetEntityId.invoke(target)).intValue();
                    ComboReachState.recordAttack(target, tid, dist);
                }
            } catch (Throwable ignored) {
            }
        }
        if (!ParticleChangerState.isEnabled() || !ParticleChangerState.cfg().alwaysEnchantStrikes) {
            return;
        }
        try {
            if (mEnchantCrit == null) {
                mEnchantCrit = Class.forName("wn").getMethod("c", Class.forName("pk"));
            }
            mEnchantCrit.invoke(this, target);
        } catch (Throwable ignored) {
        }
    }
}