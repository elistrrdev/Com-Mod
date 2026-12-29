package dev.elistrr.com.v1_8_9.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "ayl", remap = false)
public abstract class GuiContainerMixin {
    @Inject(method = "a(IIF)V", at = @At(value = "INVOKE", target = "Layl;a(FII)V"), remap = false)
    private void comGuiTintBegin(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        dev.elistrr.com.module.runtime.GuiTint.begin();
    }

    @Inject(method = "a(IIF)V", at = @At(value = "INVOKE", target = "Layl;a(FII)V", shift = At.Shift.AFTER), remap = false)
    private void comGuiTintEnd(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        dev.elistrr.com.module.runtime.GuiTint.end();
    }

    @org.spongepowered.asm.mixin.injection.Redirect(method = "a(CI)V", at = @At(value = "INVOKE", target = "Layl;q()Z"), remap = false)
    private boolean comDropStackKey() {
        return dev.elistrr.com.module.runtime.KeyHandling.isDropStackDown();
    }
}