package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.module.runtime.HitboxState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "biu", remap = false)
public abstract class RenderManagerMixin {
    private static boolean comHbInit;
    private static boolean comHbErrLogged;
    private static Method mGetMc;
    private static Field fObjMouseOver;
    private static Field fMopEntity;
    private static Field fHurtTime;
    private static Method mGetBb;
    private static Field fMinX, fMinY, fMinZ, fMaxX, fMaxY, fMaxZ;
    private static Field fPosX, fPosY, fPosZ;
    private static Method mGetEyeH;
    private static Method mGetLook;
    private static Field fVecX, fVecY, fVecZ;
    private static Field fRmX, fRmY, fRmZ;
    private static Class<?> cPlayer, cItem, cXp, cFrame, cFirework, cWither, cSnowball, cFireball, cArrow, cProj, cMob, cPassive, cLiving;

    private static void ensureInit() throws Exception {
        if (comHbInit) return;
        Class<?> mc = Class.forName("ave");
        mGetMc = mc.getMethod("A");
        fObjMouseOver = mc.getField("s");
        fMopEntity = Class.forName("auh").getField("d");
        Class<?> ent = Class.forName("pk");
        mGetBb = ent.getMethod("aR");
        Class<?> bb = Class.forName("aug");
        fMinX = bb.getField("a");
        fMinY = bb.getField("b");
        fMinZ = bb.getField("c");
        fMaxX = bb.getField("d");
        fMaxY = bb.getField("e");
        fMaxZ = bb.getField("f");
        fPosX = ent.getField("s");
        fPosY = ent.getField("t");
        fPosZ = ent.getField("u");
        mGetEyeH = ent.getMethod("aS");
        mGetLook = ent.getMethod("d", float.class);
        Class<?> vec = Class.forName("aui");
        fVecX = vec.getField("a");
        fVecY = vec.getField("b");
        fVecZ = vec.getField("c");
        Class<?> rm = Class.forName("biu");
        fRmX = rm.getField("h");
        fRmY = rm.getField("i");
        fRmZ = rm.getField("j");
        cLiving = Class.forName("pr");
        fHurtTime = cLiving.getField("ax");
        cPlayer = Class.forName("wn");
        cItem = Class.forName("uz");
        cXp = Class.forName("pp");
        cFrame = Class.forName("uo");
        cFirework = Class.forName("wt");
        cWither = Class.forName("xc");
        cSnowball = Class.forName("wx");
        cFireball = Class.forName("ws");
        cArrow = Class.forName("wq");
        cProj = Class.forName("wy");
        cMob = Class.forName("vq");
        cPassive = Class.forName("tm");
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

    @Redirect(
        method = "a(Lpk;DDDFFZ)Z",
        at = @At(value = "FIELD", target = "Lbiu;t:Z", opcode = Opcodes.GETFIELD),
        remap = false
    )
    private boolean comForceDebugHitbox(@Coerce Object self) {
        if (HitboxState.isEnabled()) {
            return true;
        }
        try {
            if (fDebugBb == null) {
                fDebugBb = Class.forName("biu").getDeclaredField("t");
                fDebugBb.setAccessible(true);
            }
            return fDebugBb.getBoolean(self);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Field fDebugBb;

    @Inject(method = "b(Lpk;DDDFF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comRenderHitbox(@Coerce Object entity, double x, double y, double z, float entityYaw, float partialTicks, CallbackInfo ci) {
        if (!HitboxState.isEnabled() || entity == null) {
            return;
        }
        ci.cancel();
        try {
            ensureInit();
            ModuleConfigs.HitboxEntry entry = classify(entity, HitboxState.cfg());
            Object bb = mGetBb.invoke(entity);
            double ex = fPosX.getDouble(entity);
            double ey = fPosY.getDouble(entity);
            double ez = fPosZ.getDouble(entity);
            double minX = fMinX.getDouble(bb) - ex + x;
            double minY = fMinY.getDouble(bb) - ey + y;
            double minZ = fMinZ.getDouble(bb) - ez + z;
            double maxX = fMaxX.getDouble(bb) - ex + x;
            double maxY = fMaxY.getDouble(bb) - ey + y;
            double maxZ = fMaxZ.getDouble(bb) - ez + z;
            double eyeY = y + ((Float) mGetEyeH.invoke(entity)).floatValue();
            Object look = mGetLook.invoke(entity, Float.valueOf(partialTicks));
            double dx = ex - fRmX.getDouble(this);
            double dy = ey - fRmY.getDouble(this);
            double dz = ez - fRmZ.getDouble(this);
            Object mc = mGetMc.invoke(null);
            Object mop = mc == null ? null : fObjMouseOver.get(mc);
            boolean hittable = mop != null && fMopEntity.get(mop) == entity;
            boolean damaged = cLiving.isInstance(entity) && fHurtTime.getInt(entity) > 0;
            HitboxState.renderCustomHitbox(
                entry, minX, minY, minZ, maxX, maxY, maxZ,
                x, eyeY, z,
                fVecX.getDouble(look), fVecY.getDouble(look), fVecZ.getDouble(look),
                dx * dx + dy * dy + dz * dz,
                hittable, damaged
            );
        } catch (Throwable t) {
            if (!comHbErrLogged) {
                comHbErrLogged = true;
                ComDebug.log("1.8.9 Hitbox error: " + t);
            }
        }
    }
}