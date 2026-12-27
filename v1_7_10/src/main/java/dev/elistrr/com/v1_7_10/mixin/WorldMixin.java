package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.TimeChangerState;
import dev.elistrr.com.module.runtime.WeatherChangerState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "ahb", remap = false)
public abstract class WorldMixin {
    private static Field fIsRemote;
    private static Field fProvider;
    private static Method mCalcAngle;

    private static boolean isClientWorld(Object self) {
        try {
            if (fIsRemote == null) {
                Class<?> wc = Class.forName("ahb");
                fIsRemote = wc.getField("E");
                fProvider = wc.getField("t");
                mCalcAngle = Class.forName("aqo").getMethod("a", long.class, float.class);
            }
            return fIsRemote.getBoolean(self);
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Inject(method = "J()J", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOverrideWorldTime(CallbackInfoReturnable<Long> cir) {
        if (TimeChangerState.isEnabled() && isClientWorld(this)) {
            cir.setReturnValue(Long.valueOf(TimeChangerState.getEffectiveMcTime(0L)));
        }
    }

    @Inject(method = "c(F)F", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOverrideCelestialAngle(float partialTicks, CallbackInfoReturnable<Float> cir) {
        if (TimeChangerState.isEnabled() && isClientWorld(this)) {
            try {
                Object prov = fProvider.get(this);
                if (prov != null) {
                    long t = TimeChangerState.getEffectiveMcTime(0L);
                    cir.setReturnValue(Float.valueOf(((Float) mCalcAngle.invoke(prov, Long.valueOf(t), Float.valueOf(partialTicks))).floatValue()));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    @Inject(method = "U()D", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOverrideHorizon(CallbackInfoReturnable<Double> cir) {
        if (TimeChangerState.isEnabled() && isClientWorld(this)) {
            cir.setReturnValue(Double.valueOf(TimeChangerState.getHorizonY(63.0)));
        }
    }

    @Inject(method = "j(F)F", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOverrideRain(float delta, CallbackInfoReturnable<Float> cir) {
        if (WeatherChangerState.isEnabled() && isClientWorld(this) && !"Natural".equalsIgnoreCase(WeatherChangerState.cfg().weatherMode)) {
            cir.setReturnValue(Float.valueOf(WeatherChangerState.getRainStrength(0.0f)));
        }
    }

    @Inject(method = "h(F)F", at = @At("HEAD"), cancellable = true, remap = false)
    private void comOverrideThunder(float delta, CallbackInfoReturnable<Float> cir) {
        if (WeatherChangerState.isEnabled() && isClientWorld(this) && (WeatherChangerState.cfg().thunder || !"Natural".equalsIgnoreCase(WeatherChangerState.cfg().weatherMode))) {
            cir.setReturnValue(Float.valueOf(WeatherChangerState.getThunderStrength(0.0f)));
        }
    }
}