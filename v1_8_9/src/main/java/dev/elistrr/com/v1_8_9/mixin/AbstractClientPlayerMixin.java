package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.NickHiderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

@Mixin(targets = "bet", remap = false)
public abstract class AbstractClientPlayerMixin {
    private static Object steveSkinLoc = null;
    private static Field fMcPlayer = null;
    private static Field fMcInstance = null;

    @Inject(method = "i()Ljy;", at = @At("HEAD"), cancellable = true, remap = false)
    private void comNickHiderSkin(CallbackInfoReturnable<Object> cir) {
        if (!NickHiderState.isEnabled()) {
            return;
        }
        try {
            if (fMcInstance == null) {
                Class<?> ave = Class.forName("ave");
                fMcInstance = ave.getDeclaredField("S");
                fMcInstance.setAccessible(true);
                fMcPlayer = ave.getField("h");
            }
            Object mc = fMcInstance.get(null);
            Object selfPlayer = mc != null ? fMcPlayer.get(mc) : null;
            boolean isLocal = (this == selfPlayer);
            if (NickHiderState.shouldHideSkin(isLocal)) {
                if (steveSkinLoc == null) {
                    Constructor<?> c = Class.forName("jy").getConstructor(String.class);
                    steveSkinLoc = c.newInstance("textures/entity/steve.png");
                }
                cir.setReturnValue(steveSkinLoc);
            }
        } catch (Throwable ignored) {
        }
    }
}