package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.BlockOutlineState;
import dev.elistrr.com.module.runtime.TimeChangerState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bfr", remap = false)
public abstract class RenderGlobalSkyMixin {
    private static boolean comSkyInit;
    private static Field fWorld;
    private static Field fProvider;
    private static Method mGetDimId;
    private static Method mRenderEndSky;

    private static void ensureSkyReflect() throws Exception {
        if (comSkyInit) return;
        Class<?> rg = Class.forName("bfr");
        fWorld = rg.getDeclaredField("k");
        fWorld.setAccessible(true);
        fProvider = Class.forName("adm").getField("t");
        mGetDimId = Class.forName("anm").getMethod("q");
        mRenderEndSky = rg.getDeclaredMethod("r");
        mRenderEndSky.setAccessible(true);
        comSkyInit = true;
    }

    @Inject(method = "a(FI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOverrideOverworldSky(float partialTicks, int pass, CallbackInfo ci) {
        if (!TimeChangerState.isEnabled()) {
            return;
        }
        String mode = TimeChangerState.getOverworldSkyMode();
        if ("DEFAULT".equalsIgnoreCase(mode)) {
            return;
        }
        try {
            ensureSkyReflect();
            Object world = fWorld.get(this);
            if (world == null) return;
            Object prov = fProvider.get(world);
            if (prov == null || ((Integer) mGetDimId.invoke(prov)).intValue() != 0) {
                return;
            }
            if ("END".equalsIgnoreCase(mode)) {
                mRenderEndSky.invoke(this);
                ci.cancel();
            } else if ("NETHER".equalsIgnoreCase(mode)) {
                ci.cancel();
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean comBoInit;
    private static Field fMopType;
    private static Object valMopBlock;
    private static Method mMopPos;
    private static Field fMopSide;
    private static Method mFacingIdx;
    private static Method mWorldGetState;
    private static Method mStateGetBlock;
    private static Method mBlockGetMat;
    private static Object valMatAir;
    private static Object valMatPlants;
    private static Object valMatVine;
    private static Method mBlockSetBounds;
    private static Method mBlockSelBox;
    private static Field fBbMinX, fBbMinY, fBbMinZ, fBbMaxX, fBbMaxY, fBbMaxZ;
    private static Field fEntPX, fEntPY, fEntPZ, fEntX, fEntY, fEntZ;

    private static void ensureBoReflect() throws Exception {
        if (comBoInit) return;
        Class<?> mop = Class.forName("auh");
        fMopType = mop.getField("a");
        valMopBlock = Class.forName("auh$a").getField("b").get(null);
        mMopPos = mop.getMethod("a");
        fMopSide = mop.getField("b");
        mFacingIdx = Class.forName("cq").getMethod("a");
        Class<?> world = Class.forName("adm");
        Class<?> bp = Class.forName("cj");
        mWorldGetState = world.getMethod("p", bp);
        mStateGetBlock = Class.forName("alz").getMethod("c");
        Class<?> blk = Class.forName("afh");
        mBlockGetMat = blk.getMethod("t");
        Class<?> mat = Class.forName("arm");
        valMatAir = mat.getField("a").get(null);
        valMatPlants = mat.getField("l").get(null);
        valMatVine = mat.getField("k").get(null);
        mBlockSetBounds = blk.getMethod("a", Class.forName("adq"), bp);
        mBlockSelBox = blk.getMethod("b", world, bp);
        Class<?> aabb = Class.forName("aug");
        fBbMinX = aabb.getField("a");
        fBbMinY = aabb.getField("b");
        fBbMinZ = aabb.getField("c");
        fBbMaxX = aabb.getField("d");
        fBbMaxY = aabb.getField("e");
        fBbMaxZ = aabb.getField("f");
        Class<?> ent = Class.forName("pk");
        fEntPX = ent.getField("P");
        fEntPY = ent.getField("Q");
        fEntPZ = ent.getField("R");
        fEntX = ent.getField("s");
        fEntY = ent.getField("t");
        fEntZ = ent.getField("u");
        comBoInit = true;
    }

    @Inject(method = "a(Lwn;Lauh;IF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comDrawSelectionBox(@Coerce Object player, @Coerce Object mop, int execute, float partialTicks, CallbackInfo ci) {
        if (!BlockOutlineState.isEnabled()) {
            return;
        }
        ci.cancel();
        if (execute != 0 || mop == null || player == null) {
            return;
        }
        try {
            ensureSkyReflect();
            ensureBoReflect();
            if (fMopType.get(mop) != valMopBlock) {
                return;
            }
            Object world = fWorld.get(this);
            Object pos = mMopPos.invoke(mop);
            if (world == null || pos == null) return;
            Object state = mWorldGetState.invoke(world, pos);
            Object block = state == null ? null : mStateGetBlock.invoke(state);
            if (block == null) return;
            Object mat = mBlockGetMat.invoke(block);
            if (mat == valMatAir) return;
            if (!BlockOutlineState.cfg().showHiddenFoliage && (mat == valMatPlants || mat == valMatVine)) {
                return;
            }
            mBlockSetBounds.invoke(block, world, pos);
            Object bb = mBlockSelBox.invoke(block, world, pos);
            if (bb == null) return;
            double ox = fEntPX.getDouble(player) + (fEntX.getDouble(player) - fEntPX.getDouble(player)) * partialTicks;
            double oy = fEntPY.getDouble(player) + (fEntY.getDouble(player) - fEntPY.getDouble(player)) * partialTicks;
            double oz = fEntPZ.getDouble(player) + (fEntZ.getDouble(player) - fEntPZ.getDouble(player)) * partialTicks;
            Object side = fMopSide.get(mop);
            int sideIdx = side == null ? -1 : ((Integer) mFacingIdx.invoke(side)).intValue();
            BlockOutlineState.render(
                fBbMinX.getDouble(bb) - ox,
                fBbMinY.getDouble(bb) - oy,
                fBbMinZ.getDouble(bb) - oz,
                fBbMaxX.getDouble(bb) - ox,
                fBbMaxY.getDouble(bb) - oy,
                fBbMaxZ.getDouble(bb) - oz,
                sideIdx
            );
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(Lpk;Lbia;F)V", at = @At("HEAD"), remap = false)
    private void comEntitiesBegin(@Coerce Object viewer, @Coerce Object camera, float partialTicks, CallbackInfo ci) {
        dev.elistrr.com.module.runtime.HitboxState.beginEntities();
    }

    @Inject(method = "a(Lpk;Lbia;F)V", at = @At("RETURN"), remap = false)
    private void comEntitiesEnd(@Coerce Object viewer, @Coerce Object camera, float partialTicks, CallbackInfo ci) {
        dev.elistrr.com.module.runtime.HitboxState.endEntities();
    }
}