package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.ParticleChangerState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bma", remap = false)
public abstract class RenderGlobalParticleMixin {
    private static Field fScale;
    private static Field fRed;
    private static Field fGreen;
    private static Field fBlue;
    private static Method mSpawn;

    private static void ensureFx() throws Exception {
        if (fScale != null) return;
        Class<?> bkm = Class.forName("bkm");
        fScale = bkm.getDeclaredField("h");
        fScale.setAccessible(true);
        fRed = bkm.getDeclaredField("at");
        fRed.setAccessible(true);
        fGreen = bkm.getDeclaredField("au");
        fGreen.setAccessible(true);
        fBlue = bkm.getDeclaredField("av");
        fBlue.setAccessible(true);
        mSpawn = Class.forName("bma").getMethod("b", String.class, double.class, double.class, double.class, double.class, double.class, double.class);
    }

    @Inject(method = "b(Ljava/lang/String;DDDDDD)Lbkm;", at = @At("HEAD"), cancellable = true, remap = false)
    private void comCancelParticle(String name, double x, double y, double z, double vx, double vy, double vz, CallbackInfoReturnable<Object> cir) {
        if (!ParticleChangerState.isEnabled()) return;
        String key = ParticleChangerState.mapParticleKey17(name);
        boolean isBlockBreak = "block_break".equals(key);
        boolean isFp = "mobSpellAmbient".equals(name);
        if (ParticleChangerState.shouldCancel(key, isBlockBreak, isFp)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "b(Ljava/lang/String;DDDDDD)Lbkm;", at = @At("RETURN"), remap = false)
    private void comModifyParticle(String name, double x, double y, double z, double vx, double vy, double vz, CallbackInfoReturnable<Object> cir) {
        if (!ParticleChangerState.isEnabled()) return;
        Object fx = cir.getReturnValue();
        if (fx == null) return;
        String key = ParticleChangerState.mapParticleKey17(name);
        if (key.isEmpty()) return;
        try {
            ensureFx();
            float mul = ParticleChangerState.getScaleMul(key);
            if (Math.abs(mul - 1.0f) > 0.01f) {
                fScale.setFloat(fx, fScale.getFloat(fx) * mul);
            }
            int col = ParticleChangerState.getCustomColorArgb(key);
            if (col != 0) {
                fRed.setFloat(fx, ((col >>> 16) & 0xFF) / 255.0f);
                fGreen.setFloat(fx, ((col >>> 8) & 0xFF) / 255.0f);
                fBlue.setFloat(fx, (col & 0xFF) / 255.0f);
            }
            int extra = ParticleChangerState.getExtraSpawnCount(key);
            if (extra > 0) {
                ParticleChangerState.setSpawningExtra(true);
                try {
                    for (int i = 0; i < extra; i++) {
                        double jx = (Math.random() - 0.5) * 0.25;
                        double jy = (Math.random() - 0.5) * 0.25;
                        double jz = (Math.random() - 0.5) * 0.25;
                        mSpawn.invoke(this, name,
                            Double.valueOf(x + jx), Double.valueOf(y + jy), Double.valueOf(z + jz),
                            Double.valueOf(vx), Double.valueOf(vy), Double.valueOf(vz));
                    }
                } finally {
                    ParticleChangerState.setSpawningExtra(false);
                }
            }
        } catch (Throwable ignored) {
        }
    }
}