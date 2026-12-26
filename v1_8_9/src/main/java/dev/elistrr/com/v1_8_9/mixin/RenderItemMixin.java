package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.Visuals17State;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "bjh", remap = false)
public abstract class RenderItemMixin {
    @ModifyArg(
        method = "a(Lboq;)V",
        at = @At(value = "INVOKE", target = "Lbjh;a(Lboq;I)V"),
        index = 1,
        remap = false
    )
    private int comOldGlintColor(int origColor) {
        if (Visuals17State.oldGlint()) {
            return -10397848;
        }
        return origColor;
    }
}