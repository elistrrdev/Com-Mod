package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.module.runtime.OverlayState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "bly", remap = false)
public abstract class ItemRendererMixin {
    private static boolean comFirePushed = false;

    @Inject(method = "d(F)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comFireHeight(float partialTicks, CallbackInfo ci) {
        float height = OverlayState.fireOverlayHeight();
        comFirePushed = false;
        if (OverlayState.hideFireOverlay() || height <= 0.01f) {
            ci.cancel();
        } else if (height < 0.999f) {
            org.lwjgl.opengl.GL11.glPushMatrix();
            org.lwjgl.opengl.GL11.glTranslatef(0.0f, (height - 1.0f) * 0.45f, 0.0f);
            comFirePushed = true;
        }
    }

    @Inject(method = "d(F)V", at = @At("RETURN"), remap = false)
    private void comFireHeightEnd(float partialTicks, CallbackInfo ci) {
        if (comFirePushed) {
            comFirePushed = false;
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }
}