package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.render.ComGuiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.lang.reflect.Method;

@Mixin(targets = "bbv", remap = false)
public abstract class GuiIngameMixin {
    private static Method comDrawModalRect = null;

    @Redirect(
        method = "a(FZII)V",
        at = @At(value = "INVOKE", target = "Lbbv;b(IIIIII)V", ordinal = 2),
        remap = false
    )
    private void comRedirectCrosshair(@Coerce Object self, int x, int y, int u, int v, int w, int h) {
        if ((ComGuiState.isAnyOpen() || ComGuiState.isSuppressCrosshair()) && u == 0 && v == 0 && w == 16 && h == 16) {
            return;
        }
        try {
            if (comDrawModalRect == null) {
                comDrawModalRect = Class.forName("bbv").getMethod("b", int.class, int.class, int.class, int.class, int.class, int.class);
            }
            comDrawModalRect.invoke(self, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(u), Integer.valueOf(v), Integer.valueOf(w), Integer.valueOf(h));
        } catch (Throwable ignored) {
        }
    }
}