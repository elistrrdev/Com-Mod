package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.module.runtime.EntityLook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "pr", remap = false)
public abstract class EntityLivingBaseMixin {
    @Inject(method = "d(F)Laui;", at = @At("HEAD"), cancellable = true, remap = false)
    private void comLook(float partialTicks, CallbackInfoReturnable<Object> cir) {
        Object look = EntityLook.get(this, partialTicks);
        if (look != null) {
            cir.setReturnValue(look);
        }
    }
}