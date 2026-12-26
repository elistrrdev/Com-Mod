package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.NickHiderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "bbu", remap = false)
public abstract class FontRendererMixin {
    @ModifyVariable(method = "a(Ljava/lang/String;IIIZ)I", at = @At("HEAD"), argsOnly = true, remap = false)
    private String comNickHiderDraw(String text) {
        return NickHiderState.transformText(text);
    }

    @ModifyVariable(method = "a(Ljava/lang/String;)I", at = @At("HEAD"), argsOnly = true, remap = false)
    private String comNickHiderWidth(String text) {
        return NickHiderState.transformText(text);
    }
}