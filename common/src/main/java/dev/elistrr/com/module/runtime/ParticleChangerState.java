package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class ParticleChangerState {
    private static final ThreadLocal<Boolean> SPAWNING_EXTRA = new ThreadLocal<Boolean>();

    private ParticleChangerState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("particle_changer");
    }

    public static ModuleConfigs.ParticleChangerConfig cfg() {
        return ComRuntime.getModuleConfigs().particleChanger;
    }

    public static boolean isSpawningExtra() {
        return Boolean.TRUE.equals(SPAWNING_EXTRA.get());
    }

    public static void setSpawningExtra(boolean val) {
        SPAWNING_EXTRA.set(val ? Boolean.TRUE : Boolean.FALSE);
    }

    public static String mapParticleKey18(int id) {
        switch (id) {
            case 9: return "crit";
            case 10: return "sharpness";
            case 13:
            case 14:
            case 15:
            case 16: return "potion";
            case 26: return "flame";
            case 11:
            case 12: return "smoke";
            case 0:
            case 1:
            case 2: return "explosion";
            case 34: return "heart";
            case 37:
            case 38: return "block_break";
            default: return "";
        }
    }

    public static String mapParticleKey17(String name) {
        if (name == null) return "";
        if ("crit".equals(name)) return "crit";
        if ("magicCrit".equals(name)) return "sharpness";
        if ("spell".equals(name) || "mobSpell".equals(name) || "mobSpellAmbient".equals(name) || "instantSpell".equals(name)) return "potion";
        if ("flame".equals(name)) return "flame";
        if ("smoke".equals(name) || "largesmoke".equals(name)) return "smoke";
        if ("explode".equals(name) || "largeexplode".equals(name) || "hugeexplosion".equals(name)) return "explosion";
        if ("heart".equals(name)) return "heart";
        if (name.startsWith("blockcrack_") || name.startsWith("blockdust_") || name.startsWith("iconcrack_")) return "block_break";
        return "";
    }

    public static ModuleConfigs.ParticleEntry getEntry(String key) {
        if (key == null || key.isEmpty()) {
            return null;
        }
        ModuleConfigs.ParticleChangerConfig c = cfg();
        if ("crit".equals(key)) return c.crit;
        if ("sharpness".equals(key)) return c.sharpness;
        if ("potion".equals(key)) return c.potion;
        if ("flame".equals(key)) return c.flame;
        if ("smoke".equals(key)) return c.smoke;
        if ("explosion".equals(key)) return c.explosion;
        if ("heart".equals(key)) return c.heart;
        if ("block_break".equals(key)) return c.blockBreak;
        return null;
    }

    public static boolean shouldCancel(String key, boolean isBlockBreak, boolean isFirstPersonEmitter) {
        if (!isEnabled()) {
            return false;
        }
        ModuleConfigs.ParticleChangerConfig c = cfg();
        if (c.hideAllParticles) {
            return true;
        }
        if (isBlockBreak && c.hideBlockBreakParticles) {
            return true;
        }
        if (isFirstPersonEmitter && c.hideFirstPersonParticles) {
            return true;
        }
        ModuleConfigs.ParticleEntry e = getEntry(key);
        return e != null && e.hidden;
    }

    public static int getExtraSpawnCount(String key) {
        if (!isEnabled() || isSpawningExtra()) {
            return 0;
        }
        ModuleConfigs.ParticleEntry e = getEntry(key);
        if (e == null || e.hidden) {
            return 0;
        }
        int total = Math.max(1, Math.min(10, Math.round(e.multiplier)));
        return total - 1;
    }

    public static float getScaleMul(String key) {
        if (!isEnabled()) {
            return 1.0f;
        }
        ModuleConfigs.ParticleEntry e = getEntry(key);
        return e == null ? 1.0f : Math.max(0.25f, Math.min(2.0f, e.scale));
    }

    public static int getCustomColorArgb(String key) {
        if (!isEnabled()) {
            return 0;
        }
        ModuleConfigs.ParticleEntry e = getEntry(key);
        if (e == null || !e.customColor) {
            return 0;
        }
        return HudRenderer.parseArgb(e.color, 0xFFFFFFFF) | 0xFF000000;
    }
}