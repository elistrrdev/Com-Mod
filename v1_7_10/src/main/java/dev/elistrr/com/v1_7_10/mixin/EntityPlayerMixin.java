package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.ComboReachState;
import dev.elistrr.com.module.runtime.ParticleChangerState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "yz", remap = false)
public abstract class EntityPlayerMixin {
    private static Method mEnchantCrit;
    private static boolean comAtkInit;
    private static Method mGetMc;
    private static Field fMcPlayer;
    private static Field fObjMouseOver;
    private static Field fMopEntity;
    private static Field fMopHitVec;
    private static Method mGetEntityId;
    private static Field fAabb;
    private static Method mGetBorder;
    private static Field fPosX, fPosY, fPosZ;
    private static Class<?> cLiving;
    private static Field fMinX, fMinY, fMinZ, fMaxX, fMaxY, fMaxZ;
    private static Field fVecX, fVecY, fVecZ;

    private static void ensureAtkReflect() throws Exception {
        if (comAtkInit) return;
        Class<?> mcClass = Class.forName("bao");
        Class<?> entClass = Class.forName("sa");
        Class<?> mopClass = Class.forName("azu");
        Class<?> vecClass = Class.forName("azw");
        Class<?> aabbClass = Class.forName("azt");
        cLiving = Class.forName("sv");
        mGetMc = mcClass.getMethod("B");
        fMcPlayer = mcClass.getField("h");
        fObjMouseOver = mcClass.getField("t");
        fMopEntity = mopClass.getField("g");
        fMopHitVec = mopClass.getField("f");
        fPosX = entClass.getField("s");
        fPosY = entClass.getField("t");
        fPosZ = entClass.getField("u");
        mGetEntityId = entClass.getMethod("y");
        fAabb = entClass.getField("C");
        mGetBorder = entClass.getMethod("af");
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

    @Inject(method = "r(Lsa;)V", at = @At("HEAD"), remap = false)
    private void comAlwaysEnchantStrike(@Coerce Object target, CallbackInfo ci) {
        if (target != null) {
            try {
                ensureAtkReflect();
                Object mc = mGetMc.invoke(null);
                if (mc != null && this == fMcPlayer.get(mc) && cLiving.isInstance(target)) {
                    double dist = 0.0;
                    double ex = fPosX.getDouble(this);
                    double ey = fPosY.getDouble(this);
                    double ez = fPosZ.getDouble(this);
                    Object mop = fObjMouseOver.get(mc);
                    if (mop != null && fMopEntity.get(mop) == target && fMopHitVec.get(mop) != null) {
                        Object hv = fMopHitVec.get(mop);
                        double dx = ex - fVecX.getDouble(hv);
                        double dy = ey - fVecY.getDouble(hv);
                        double dz = ez - fVecZ.getDouble(hv);
                        dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    } else {
                        Object bb = fAabb.get(target);
                        double pad = ((Float) mGetBorder.invoke(target)).floatValue();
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
                mEnchantCrit = Class.forName("yz").getMethod("c", Class.forName("sa"));
            }
            mEnchantCrit.invoke(this, target);
        } catch (Throwable ignored) {
        }
    }
}