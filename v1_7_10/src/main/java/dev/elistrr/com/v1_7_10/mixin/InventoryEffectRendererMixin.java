package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.module.runtime.HudRenderer;
import dev.elistrr.com.module.runtime.ModuleSnapshots;
import dev.elistrr.com.render.ComGL;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.util.List;

@Mixin(targets = "bfo", remap = false)
public abstract class InventoryEffectRendererMixin {
    @Shadow
    private boolean u;

    @Inject(method = "b()V", at = @At("RETURN"), remap = false)
    private void comHidePotionShift(CallbackInfo ci) {
        if (ComRuntime.isModuleEnabled("potion_effects") && ComRuntime.getModuleConfigs().potionEffects.hidePotionStatus) {
            this.u = false;
            return;
        }
        if (ComRuntime.getProfiles().getActiveProfile().settings.keepInventoryCentered) {
            try {
                Class<?> bex = Class.forName("bex");
                Class<?> bdw = Class.forName("bdw");
                int sw = bdw.getField("l").getInt(this);
                Field fXSize = bex.getDeclaredField("f");
                Field fGuiLeft = bex.getDeclaredField("i");
                fXSize.setAccessible(true);
                fGuiLeft.setAccessible(true);
                fGuiLeft.setInt(this, (sw - fXSize.getInt(this)) / 2);
            } catch (Throwable ignored) {
            }
        }
    }

    @Inject(method = "a()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comHidePotionList(CallbackInfo ci) {
        if (ComRuntime.isModuleEnabled("potion_effects") && ComRuntime.getModuleConfigs().potionEffects.hidePotionStatus) {
            ci.cancel();
        }
    }

    @Inject(method = "a()V", at = @At("RETURN"), remap = false)
    private void comDrawInventoryPotionBars(CallbackInfo ci) {
        if (!ComRuntime.isModuleEnabled("potion_effects")) return;
        ModuleConfigs.PotionEffectsConfig cfg = ComRuntime.getModuleConfigs().potionEffects;
        if (cfg.hidePotionStatus || !cfg.durationBars || !cfg.barShowInInventory) return;
        List<ModuleSnapshots.PotionEntry> list = ModuleSnapshots.ACTIVE_POTIONS;
        if (list.isEmpty()) return;
        try {
            Class<?> bex = Class.forName("bex");
            Field fGuiLeft = bex.getDeclaredField("i");
            Field fGuiTop = bex.getDeclaredField("r");
            fGuiLeft.setAccessible(true);
            fGuiTop.setAccessible(true);
            int x = fGuiLeft.getInt(this) - 124;
            int y = fGuiTop.getInt(this);
            int step = list.size() > 5 ? (132 / (list.size() - 1)) : 33;
            boolean top = "Top".equalsIgnoreCase(cfg.barPosition);
            for (int i = 0; i < list.size(); i++) {
                ModuleSnapshots.PotionEntry e = list.get(i);
                if (e.permanent || e.maxDurationTicks <= 0) continue;
                float pct = Math.max(0.0f, Math.min(1.0f, e.durationTicks / (float) e.maxDurationTicks));
                float bx = x + 4.0f;
                float by = y + i * step + (top ? 2.0f : 28.0f);
                float bw = 112.0f;
                float bh = 2.0f;
                int fill = cfg.barCustomColor ? HudRenderer.parseArgb(cfg.barColor, 0xFF759EE5)
                    : (cfg.barGradient ? (pct > 0.5f ? 0xFF55FF55 : (pct > 0.25f ? 0xFFFFFF55 : 0xFFFF5555)) : (e.liquidColor | 0xFF000000));
                ComGL.drawRect(bx, by, bw, bh, 0xAA000000);
                ComGL.drawRect(bx, by, bw * pct, bh, fill);
            }
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
            org.lwjgl.opengl.GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        } catch (Throwable ignored) {
        }
    }
}