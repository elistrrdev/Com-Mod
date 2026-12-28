package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.v1_7_10.SavesFolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(targets = "bsx", remap = false)
public abstract class IntegratedServerMixin {
    @ModifyConstant(method = "<init>", constant = @Constant(stringValue = "saves"), remap = false)
    private static String comSavesFolder(String original) {
        return SavesFolder.NAME;
    }
}