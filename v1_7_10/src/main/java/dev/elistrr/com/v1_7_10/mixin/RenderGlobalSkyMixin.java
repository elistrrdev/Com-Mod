package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.BlockOutlineState;
import dev.elistrr.com.module.runtime.TimeChangerState;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bma", remap = false)
public abstract class RenderGlobalSkyMixin {
    private static boolean comSkyInit;
    private static Field fMc;
    private static Field fWorld;
    private static Field fProvider;
    private static Field fDimId;
    private static Field fEndSkyTex;
    private static Field fTexMgr;
    private static Method mBindTex;

    private static void ensureSkyReflect() throws Exception {
        if (comSkyInit) return;
        Class<?> rg = Class.forName("bma");
        fMc = rg.getDeclaredField("A");
        fMc.setAccessible(true);
        fWorld = Class.forName("bao").getField("f");
        fProvider = Class.forName("ahb").getField("t");
        fDimId = Class.forName("aqo").getField("i");
        fEndSkyTex = rg.getDeclaredField("q");
        fEndSkyTex.setAccessible(true);
        fTexMgr = rg.getDeclaredField("s");
        fTexMgr.setAccessible(true);
        mBindTex = Class.forName("bqf").getMethod("a", Class.forName("bqx"));
        comSkyInit = true;
    }

    @Inject(method = "a(F)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOverrideOverworldSky(float partialTicks, CallbackInfo ci) {
        if (!TimeChangerState.isEnabled()) {
            return;
        }
        String mode = TimeChangerState.getOverworldSkyMode();
        if ("DEFAULT".equalsIgnoreCase(mode)) {
            return;
        }
        try {
            ensureSkyReflect();
            Object mc = fMc.get(this);
            Object world = mc == null ? null : fWorld.get(mc);
            if (world == null) return;
            Object prov = fProvider.get(world);
            if (prov == null || fDimId.getInt(prov) != 0) {
                return;
            }
            if ("END".equalsIgnoreCase(mode)) {
                renderEndSkyFallback();
                ci.cancel();
            } else if ("NETHER".equalsIgnoreCase(mode)) {
                ci.cancel();
            }
        } catch (Throwable ignored) {
        }
    }

    private void renderEndSkyFallback() throws Exception {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_TEXTURE_BIT);
        try {
            GL11.glDisable(GL11.GL_FOG);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            mBindTex.invoke(fTexMgr.get(this), fEndSkyTex.get(null));
            for (int i = 0; i < 6; i++) {
                GL11.glPushMatrix();
                if (i == 1) GL11.glRotatef(90.0f, 1.0f, 0.0f, 0.0f);
                if (i == 2) GL11.glRotatef(-90.0f, 1.0f, 0.0f, 0.0f);
                if (i == 3) GL11.glRotatef(180.0f, 1.0f, 0.0f, 0.0f);
                if (i == 4) GL11.glRotatef(90.0f, 0.0f, 0.0f, 1.0f);
                if (i == 5) GL11.glRotatef(-90.0f, 0.0f, 0.0f, 1.0f);
                GL11.glColor4f(40.0f / 255.0f, 40.0f / 255.0f, 40.0f / 255.0f, 1.0f);
                GL11.glBegin(GL11.GL_QUADS);
                GL11.glTexCoord2f(0.0f, 0.0f); GL11.glVertex3d(-100.0, -100.0, -100.0);
                GL11.glTexCoord2f(0.0f, 16.0f); GL11.glVertex3d(-100.0, -100.0, 100.0);
                GL11.glTexCoord2f(16.0f, 16.0f); GL11.glVertex3d(100.0, -100.0, 100.0);
                GL11.glTexCoord2f(16.0f, 0.0f); GL11.glVertex3d(100.0, -100.0, -100.0);
                GL11.glEnd();
                GL11.glPopMatrix();
            }
            GL11.glDepthMask(true);
        } finally {
            GL11.glPopAttrib();
        }
    }

    private static boolean comBoInit;
    private static Field fMopType;
    private static Object valMopBlock;
    private static Field fMopX, fMopY, fMopZ, fMopSide;
    private static Method mWorldGetBlock;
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
        Class<?> mop = Class.forName("azu");
        fMopType = mop.getField("a");
        valMopBlock = Class.forName("azv").getField("b").get(null);
        fMopX = mop.getField("b");
        fMopY = mop.getField("c");
        fMopZ = mop.getField("d");
        fMopSide = mop.getField("e");
        Class<?> world = Class.forName("ahb");
        mWorldGetBlock = world.getMethod("a", int.class, int.class, int.class);
        Class<?> blk = Class.forName("aji");
        mBlockGetMat = blk.getMethod("o");
        Class<?> mat = Class.forName("awt");
        valMatAir = mat.getField("a").get(null);
        valMatPlants = mat.getField("k").get(null);
        valMatVine = mat.getField("l").get(null);
        mBlockSetBounds = blk.getMethod("a", Class.forName("ahl"), int.class, int.class, int.class);
        mBlockSelBox = blk.getMethod("g", world, int.class, int.class, int.class);
        Class<?> aabb = Class.forName("azt");
        fBbMinX = aabb.getField("a");
        fBbMinY = aabb.getField("b");
        fBbMinZ = aabb.getField("c");
        fBbMaxX = aabb.getField("d");
        fBbMaxY = aabb.getField("e");
        fBbMaxZ = aabb.getField("f");
        Class<?> ent = Class.forName("sa");
        fEntPX = ent.getField("S");
        fEntPY = ent.getField("T");
        fEntPZ = ent.getField("U");
        fEntX = ent.getField("s");
        fEntY = ent.getField("t");
        fEntZ = ent.getField("u");
        comBoInit = true;
    }

    @Inject(method = "a(Lyz;Lazu;IF)V", at = @At("HEAD"), cancellable = true, remap = false)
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
            Object mc = fMc.get(this);
            Object world = mc == null ? null : fWorld.get(mc);
            if (world == null) return;
            int bx = fMopX.getInt(mop);
            int by = fMopY.getInt(mop);
            int bz = fMopZ.getInt(mop);
            Object block = mWorldGetBlock.invoke(world, Integer.valueOf(bx), Integer.valueOf(by), Integer.valueOf(bz));
            if (block == null) return;
            Object mat = mBlockGetMat.invoke(block);
            if (mat == valMatAir) return;
            if (!BlockOutlineState.cfg().showHiddenFoliage && (mat == valMatPlants || mat == valMatVine)) {
                return;
            }
            mBlockSetBounds.invoke(block, world, Integer.valueOf(bx), Integer.valueOf(by), Integer.valueOf(bz));
            Object bb = mBlockSelBox.invoke(block, world, Integer.valueOf(bx), Integer.valueOf(by), Integer.valueOf(bz));
            if (bb == null) return;
            double ox = fEntPX.getDouble(player) + (fEntX.getDouble(player) - fEntPX.getDouble(player)) * partialTicks;
            double oy = fEntPY.getDouble(player) + (fEntY.getDouble(player) - fEntPY.getDouble(player)) * partialTicks;
            double oz = fEntPZ.getDouble(player) + (fEntZ.getDouble(player) - fEntPZ.getDouble(player)) * partialTicks;
            BlockOutlineState.render(
                fBbMinX.getDouble(bb) - ox,
                fBbMinY.getDouble(bb) - oy,
                fBbMinZ.getDouble(bb) - oz,
                fBbMaxX.getDouble(bb) - ox,
                fBbMaxY.getDouble(bb) - oy,
                fBbMaxZ.getDouble(bb) - oz,
                fMopSide.getInt(mop)
            );
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(Lsv;Lbmv;F)V", at = @At("HEAD"), remap = false)
    private void comEntitiesBegin(@Coerce Object viewer, @Coerce Object camera, float partialTicks, CallbackInfo ci) {
        dev.elistrr.com.module.runtime.HitboxState.beginEntities();
    }

    @Inject(method = "a(Lsv;Lbmv;F)V", at = @At("RETURN"), remap = false)
    private void comEntitiesEnd(@Coerce Object viewer, @Coerce Object camera, float partialTicks, CallbackInfo ci) {
        dev.elistrr.com.module.runtime.HitboxState.endEntities();
    }
}