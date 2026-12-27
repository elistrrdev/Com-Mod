package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.module.runtime.HitboxState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bnn", remap = false)
public abstract class RenderManagerMixin {
    private static boolean comHbInit;
    private static boolean comHbErrLogged;
    private static Field fDebugBb;
    private static Method mGetMc;
    private static Field fObjMouseOver;
    private static Field fMopEntity;
    private static Field fHurtTime;
    private static Field fBb;
    private static Field fMinX, fMinY, fMinZ, fMaxX, fMaxY, fMaxZ;
    private static Field fPosX, fPosY, fPosZ;
    private static Field fHeight;
    private static Method mGetLook;
    private static Field fVecX, fVecY, fVecZ;
    private static Field fRmX, fRmY, fRmZ;
    private static Class<?> cPlayer, cItem, cXp, cFrame, cFirework, cWither, cSnowball, cFireball, cArrow, cProj, cMob, cPassive, cLiving;

    private static boolean comHbSwapped;
    private static boolean comHbPrevDebug;

    private static void ensureHbInit() throws Exception {
        if (comHbInit) return;
        Class<?> mc = Class.forName("bao");
        mGetMc = mc.getMethod("B");
        fObjMouseOver = mc.getField("t");
        fMopEntity = Class.forName("azu").getField("g");
        Class<?> ent = Class.forName("sa");
        fBb = ent.getField("C");
        Class<?> bb = Class.forName("azt");
        fMinX = bb.getField("a");
        fMinY = bb.getField("b");
        fMinZ = bb.getField("c");
        fMaxX = bb.getField("d");
        fMaxY = bb.getField("e");
        fMaxZ = bb.getField("f");
        fPosX = ent.getField("s");
        fPosY = ent.getField("t");
        fPosZ = ent.getField("u");
        fHeight = ent.getField("N");
        cLiving = Class.forName("sv");
        mGetLook = cLiving.getMethod("j", float.class);
        Class<?> vec = Class.forName("azw");
        fVecX = vec.getField("a");
        fVecY = vec.getField("b");
        fVecZ = vec.getField("c");
        Class<?> rm = Class.forName("bnn");
        fRmX = rm.getField("b");
        fRmY = rm.getField("c");
        fRmZ = rm.getField("d");
        fHurtTime = cLiving.getField("ax");
        cPlayer = Class.forName("yz");
        cItem = Class.forName("xk");
        cXp = Class.forName("sq");
        cFrame = Class.forName("st");
        cFirework = Class.forName("zd");
        cWither = Class.forName("zo");
        cSnowball = Class.forName("zj");
        cFireball = Class.forName("ze");
        cArrow = Class.forName("zc");
        cProj = Class.forName("zk");
        cMob = Class.forName("yb");
        cPassive = Class.forName("wf");
        comHbInit = true;
    }

    private static ModuleConfigs.HitboxEntry classify(Object ent, ModuleConfigs.HitboxConfig c) {
        if (cPlayer.isInstance(ent)) return c.players;
        if (cItem.isInstance(ent)) return c.items;
        if (cXp.isInstance(ent)) return c.expOrbs;
        if (cFrame.isInstance(ent)) return c.itemFrames;
        if (cFirework.isInstance(ent)) return c.fireworks;
        if (cWither.isInstance(ent)) return c.witherSkulls;
        if (cSnowball.isInstance(ent)) return c.snowballs;
        if (cFireball.isInstance(ent)) return c.fireballs;
        if (cArrow.isInstance(ent)) return c.arrows;
        if (cProj.isInstance(ent)) return c.projectiles;
        if (cMob.isInstance(ent)) return c.monsters;
        if (cPassive.isInstance(ent)) return c.passive;
        return c.other;
    }

    @Inject(method = "a(Lsa;DDDFFZ)Z", at = @At("HEAD"), remap = false)
    private void comForceDebugHitboxHead(@Coerce Object entity, double x, double y, double z, float yaw, float partialTicks, boolean hideDebugBox, CallbackInfoReturnable<Boolean> cir) {
        comHbSwapped = false;
        if (!HitboxState.isEnabled()) {
            return;
        }
        try {
            if (fDebugBb == null) {
                fDebugBb = Class.forName("bnn").getField("p");
            }
            comHbPrevDebug = fDebugBb.getBoolean(null);
            fDebugBb.setBoolean(null, true);
            comHbSwapped = true;
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(Lsa;DDDFFZ)Z", at = @At("RETURN"), remap = false)
    private void comForceDebugHitboxReturn(@Coerce Object entity, double x, double y, double z, float yaw, float partialTicks, boolean hideDebugBox, CallbackInfoReturnable<Boolean> cir) {
        if (!comHbSwapped) {
            return;
        }
        comHbSwapped = false;
        try {
            fDebugBb.setBoolean(null, comHbPrevDebug);
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "b(Lsa;DDDFF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comRenderHitbox(@Coerce Object entity, double x, double y, double z, float entityYaw, float partialTicks, CallbackInfo ci) {
        if (!HitboxState.isEnabled() || entity == null) {
            return;
        }
        ci.cancel();
        try {
            ensureHbInit();
            ModuleConfigs.HitboxEntry entry = classify(entity, HitboxState.cfg());
            Object bb = fBb.get(entity);
            double ex = fPosX.getDouble(entity);
            double ey = fPosY.getDouble(entity);
            double ez = fPosZ.getDouble(entity);
            double minX = fMinX.getDouble(bb) - ex + x;
            double minY = fMinY.getDouble(bb) - ey + y;
            double minZ = fMinZ.getDouble(bb) - ez + z;
            double maxX = fMaxX.getDouble(bb) - ex + x;
            double maxY = fMaxY.getDouble(bb) - ey + y;
            double maxZ = fMaxZ.getDouble(bb) - ez + z;
            double eyeY = y + fHeight.getFloat(entity) * 0.85;
            double lx = 0.0, ly = 0.0, lz = 1.0;
            if (cLiving.isInstance(entity)) {
                Object look = mGetLook.invoke(entity, Float.valueOf(partialTicks));
                lx = fVecX.getDouble(look);
                ly = fVecY.getDouble(look);
                lz = fVecZ.getDouble(look);
            }
            double dx = ex - fRmX.getDouble(null);
            double dy = ey - fRmY.getDouble(null);
            double dz = ez - fRmZ.getDouble(null);
            Object mc = mGetMc.invoke(null);
            Object mop = mc == null ? null : fObjMouseOver.get(mc);
            boolean hittable = mop != null && fMopEntity.get(mop) == entity;
            boolean damaged = cLiving.isInstance(entity) && fHurtTime.getInt(entity) > 0;
            HitboxState.renderCustomHitbox(
                entry, minX, minY, minZ, maxX, maxY, maxZ,
                x, eyeY, z, lx, ly, lz,
                dx * dx + dy * dy + dz * dz,
                hittable, damaged
            );
        } catch (Throwable t) {
            if (!comHbErrLogged) {
                comHbErrLogged = true;
                ComDebug.log("1.7.10 Hitbox error: " + t);
            }
        }
    }
}