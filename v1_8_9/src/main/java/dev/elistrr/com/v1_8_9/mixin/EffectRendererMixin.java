package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.ParticleChangerState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bec", remap = false)
public abstract class EffectRendererMixin {
    private static Field fScale;
    private static Field fRed;
    private static Field fGreen;
    private static Field fBlue;
    private static Method mSpawn;

    private static void ensureFx() throws Exception {
        if (fScale != null) return;
        Class<?> beb = Class.forName("beb");
        fScale = beb.getDeclaredField("h");
        fScale.setAccessible(true);
        fRed = beb.getDeclaredField("ar");
        fRed.setAccessible(true);
        fGreen = beb.getDeclaredField("as");
        fGreen.setAccessible(true);
        fBlue = beb.getDeclaredField("at");
        fBlue.setAccessible(true);
        mSpawn = Class.forName("bec").getMethod("a", int.class, double.class, double.class, double.class, double.class, double.class, double.class, int[].class);
    }

    @Inject(method = "a(IDDDDDD[I)Lbeb;", at = @At("HEAD"), cancellable = true, remap = false)
    private void comCancelParticle(int id, double x, double y, double z, double vx, double vy, double vz, int[] params, CallbackInfoReturnable<Object> cir) {
        if (!ParticleChangerState.isEnabled()) return;
        String key = ParticleChangerState.mapParticleKey18(id);
        boolean isBlockBreak = (id == 37 || id == 38);
        boolean isFp = (id == 15 || id == 16);
        if (ParticleChangerState.shouldCancel(key, isBlockBreak, isFp)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "a(IDDDDDD[I)Lbeb;", at = @At("RETURN"), remap = false)
    private void comModifyParticle(int id, double x, double y, double z, double vx, double vy, double vz, int[] params, CallbackInfoReturnable<Object> cir) {
        if (!ParticleChangerState.isEnabled()) return;
        Object fx = cir.getReturnValue();
        if (fx == null) return;
        String key = ParticleChangerState.mapParticleKey18(id);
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
                        mSpawn.invoke(this, Integer.valueOf(id),
                            Double.valueOf(x + jx), Double.valueOf(y + jy), Double.valueOf(z + jz),
                            Double.valueOf(vx), Double.valueOf(vy), Double.valueOf(vz), params);
                    }
                } finally {
                    ParticleChangerState.setSpawningExtra(false);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(Lcj;Lalz;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comHideBlockBreak1(@Coerce Object pos, @Coerce Object state, CallbackInfo ci) {
        if (ParticleChangerState.shouldCancel("block_break", true, false)) {
            ci.cancel();
        }
    }
}