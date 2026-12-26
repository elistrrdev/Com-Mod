package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.module.runtime.PackTextureEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

@Mixin(targets = "bmh", remap = false)
public abstract class ClearGlassMixin {
    private static boolean comCgInit = false;
    private static Field fUploaded;
    private static Method mOriginX;
    private static Method mOriginY;
    private static Method mIconW;
    private static Method mIconH;
    private static Method mGetTexId;

    private static void ensureReflect() throws Exception {
        if (comCgInit) {
            return;
        }
        Class<?> bmh = Class.forName("bmh");
        Class<?> bmi = Class.forName("bmi");
        fUploaded = bmh.getDeclaredField("k");
        fUploaded.setAccessible(true);
        mOriginX = bmi.getMethod("a");
        mOriginY = bmi.getMethod("b");
        mIconW = bmi.getMethod("c");
        mIconH = bmi.getMethod("d");
        mGetTexId = Class.forName("bly").getMethod("b");
        comCgInit = true;
    }

    @Inject(method = "b(Lbni;)V", at = @At("RETURN"), remap = false)
    private void comCaptureAtlasForEffects(@Coerce Object rm, CallbackInfo ci) {
        try {
            ensureReflect();
            Map<?, ?> map = (Map<?, ?>) fUploaded.get(this);
            if (map == null || map.isEmpty()) return;
            int texId = ((Integer) mGetTexId.invoke(this)).intValue();
            Map<String, int[]> bounds = new HashMap<String, int[]>();
            for (Map.Entry<?, ?> e : map.entrySet()) {
                String name = String.valueOf(e.getKey());
                if (!PackTextureEffects.isClearGlassSprite(name) && !PackTextureEffects.isColoredStringSprite(name)) {
                    continue;
                }
                Object sprite = e.getValue();
                if (sprite == null) continue;
                int ox = ((Integer) mOriginX.invoke(sprite)).intValue();
                int oy = ((Integer) mOriginY.invoke(sprite)).intValue();
                int w = ((Integer) mIconW.invoke(sprite)).intValue();
                int h = ((Integer) mIconH.invoke(sprite)).intValue();
                bounds.put(name, new int[]{ox, oy, w, h});
            }
            PackTextureEffects.captureFromAtlas(texId, bounds);
        } catch (Throwable ex) {
            ComDebug.log("1.8.9 PackTextureEffects error: " + ex);
        }
    }
}