package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class PackTextureEffects {
    private enum Kind {
        GLASS,
        COLORED_GLASS,
        PANE_EDGE,
        STRING,
        WIRE,
        ORE,
        COBWEB
    }

    private static final class SpriteSlot {
        final Kind kind;
        final String name;
        final int ox;
        final int oy;
        final int w;
        final int h;
        final List<byte[]> levels = new ArrayList<byte[]>();
        String applied = "";

        SpriteSlot(Kind kind, String name, int ox, int oy, int w, int h) {
            this.kind = kind;
            this.name = name;
            this.ox = ox;
            this.oy = oy;
            this.w = w;
            this.h = h;
        }
    }

    private static final String[][] ORE_COLORS = {
        {"diamond_ore", "FF5DECF5"},
        {"emerald_ore", "FF17DD62"},
        {"gold_ore", "FFFCEE4B"},
        {"iron_ore", "FFD8AF93"},
        {"lapis_ore", "FF2F63DB"},
        {"redstone_ore", "FFFF2020"},
        {"quartz_ore", "FFFFF7EE"},
        {"coal_ore", "FF1E1E1E"}
    };

    private static int activeAtlasTexId = -1;
    private static long usedOptions = -1L;
    private static String usedString = null;
    private static final List<SpriteSlot> SLOTS = new ArrayList<SpriteSlot>();

    private PackTextureEffects() {
    }

    private static Kind kindOf(String rawName) {
        if (rawName == null) return null;
        String n = rawName.toLowerCase();
        int slash = n.lastIndexOf('/');
        if (slash >= 0) n = n.substring(slash + 1);
        int colon = n.lastIndexOf(':');
        if (colon >= 0) n = n.substring(colon + 1);
        if (n.equals("glass")) return Kind.GLASS;
        if (n.startsWith("glass_pane_top")) return Kind.PANE_EDGE;
        if (n.startsWith("glass_")) return Kind.COLORED_GLASS;
        if (n.equals("string")) return Kind.STRING;
        if (n.equals("trip_wire")) return Kind.WIRE;
        if (n.equals("web")) return Kind.COBWEB;
        for (int i = 0; i < ORE_COLORS.length; i++) {
            if (n.equals(ORE_COLORS[i][0])) return Kind.ORE;
        }
        return null;
    }

    public static boolean isTracked(String name) {
        return kindOf(name) != null;
    }

    public static void captureFromAtlas(int texId, Map<String, int[]> spriteBounds) {
        activeAtlasTexId = texId;
        SLOTS.clear();
        if (texId <= 0 || spriteBounds == null || spriteBounds.isEmpty()) {
            return;
        }
        int prevTex = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int prevPack = GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texId);
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
        int atlasW = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int atlasH = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        for (Map.Entry<String, int[]> e : spriteBounds.entrySet()) {
            int[] b = e.getValue();
            Kind kind = kindOf(e.getKey());
            if (kind == null || b == null || b.length < 4) continue;
            if (b[2] <= 0 || b[3] <= 0 || b[0] < 0 || b[1] < 0 || b[0] + b[2] > atlasW || b[1] + b[3] > atlasH) continue;
            SLOTS.add(new SpriteSlot(kind, e.getKey().toLowerCase(), b[0], b[1], b[2], b[3]));
        }
        for (int level = 0; level <= 4 && !SLOTS.isEmpty(); level++) {
            int aw = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, level, GL11.GL_TEXTURE_WIDTH);
            int ah = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, level, GL11.GL_TEXTURE_HEIGHT);
            if (aw != atlasW >> level || ah != atlasH >> level || aw <= 0 || ah <= 0) {
                break;
            }
            ByteBuffer full = BufferUtils.createByteBuffer(aw * ah * 4);
            GL11.glGetTexImage(GL11.GL_TEXTURE_2D, level, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, full);
            for (SpriteSlot s : SLOTS) {
                int w = s.w >> level;
                int h = s.h >> level;
                if (w < 1 || h < 1 || s.levels.size() != level) continue;
                byte[] copy = new byte[w * h * 4];
                for (int row = 0; row < h; row++) {
                    full.position((((s.oy >> level) + row) * aw + (s.ox >> level)) * 4);
                    full.get(copy, row * w * 4, w * 4);
                }
                s.levels.add(copy);
            }
        }
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, prevPack);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevTex);
        IconTint.reset();
        SaturationState.invalidateCache();
        usedOptions = -1L;
        applyAll();
        ComDebug.log("PackTextureEffects captured tex=" + texId + " " + atlasW + "x" + atlasH + " sprites=" + SLOTS.size());
    }

    public static void applyAll() {
        if (activeAtlasTexId <= 0 || SLOTS.isEmpty()) {
            return;
        }
        long options = options();
        String string = OverlayState.cfg().stringColor;
        if (options == usedOptions && (string == null ? usedString == null : string.equals(usedString))) {
            return;
        }
        usedOptions = options;
        usedString = string;
        boolean bound = false;
        int prevTex = 0;
        int prevUnpack = 4;
        for (SpriteSlot s : SLOTS) {
            String wanted = effectKey(s);
            if (s.levels.isEmpty() || wanted.equals(s.applied)) {
                continue;
            }
            if (!bound) {
                bound = true;
                prevTex = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
                prevUnpack = GL11.glGetInteger(GL11.GL_UNPACK_ALIGNMENT);
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, activeAtlasTexId);
                GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
            }
            s.applied = wanted;
            if (wanted.isEmpty()) {
                for (int level = 0; level < s.levels.size(); level++) {
                    upload(s, level, s.levels.get(level));
                }
                continue;
            }
            byte[] pixels = build(s);
            for (int level = 0; level < s.levels.size(); level++) {
                upload(s, level, pixels);
                pixels = halve(pixels, s.w >> level, s.h >> level);
            }
        }
        if (bound) {
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, prevUnpack);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevTex);
        }
    }

    private static long options() {
        ModuleConfigs.OverlayConfig c = OverlayState.cfg();
        ModuleConfigs.PackOrganizerConfig p = PackOrganizerState.cfg();
        boolean[] flags = {
            overlay(), c.clearGlass, c.clearColoredGlass, c.clearGlassOutlines, c.coloredString, c.boldString,
            c.oreOutlines, c.cobwebOutline, PackOrganizerState.isEnabled(), p.clearGlass, p.coloredString
        };
        long bits = 0L;
        for (int i = 0; i < flags.length; i++) {
            bits = bits << 1 | (flags[i] ? 1L : 0L);
        }
        return bits << 32 | Float.floatToIntBits(c.clearGlassTransparency) & 0xFFFFFFFFL;
    }

    private static boolean overlay() {
        return OverlayState.isEnabled();
    }

    private static String effectKey(SpriteSlot s) {
        ModuleConfigs.OverlayConfig c = OverlayState.cfg();
        boolean packClear = PackOrganizerState.isEnabled() && PackOrganizerState.cfg().clearGlass;
        boolean packString = PackOrganizerState.isEnabled() && PackOrganizerState.cfg().coloredString;
        boolean overlayClear = overlay() && c.clearGlass;
        switch (s.kind) {
            case GLASS:
                return overlayClear ? "o" + c.clearGlassTransparency + c.clearGlassOutlines : packClear ? "p" : "";
            case COLORED_GLASS:
                return overlayClear && c.clearColoredGlass ? "o" + c.clearGlassTransparency + c.clearGlassOutlines : packClear ? "p" : "";
            case PANE_EDGE:
                return overlayClear && c.clearGlassOutlines && (c.clearColoredGlass || s.name.endsWith("glass_pane_top")) ? "o" : "";
            case STRING:
            case WIRE:
                return overlay() && c.coloredString ? "o" + c.stringColor + c.boldString : packString ? "p" : "";
            case ORE:
                return overlay() && c.oreOutlines ? "o" : "";
            case COBWEB:
                return overlay() && c.cobwebOutline ? "o" : "";
            default:
                return "";
        }
    }

    private static byte[] build(SpriteSlot s) {
        ModuleConfigs.OverlayConfig c = OverlayState.cfg();
        boolean fromOverlay = s.applied.startsWith("o");
        switch (s.kind) {
            case GLASS:
            case COLORED_GLASS:
                return clearGlass(s, fromOverlay ? c.clearGlassTransparency : 0.0f, fromOverlay && c.clearGlassOutlines);
            case PANE_EDGE:
                return new byte[s.w * s.h * 4];
            case STRING:
                return tint(s, fromOverlay ? HudRenderer.parseArgb(c.stringColor, 0xFFFF0000) : 0xFFFF0000, fromOverlay && c.boldString, false);
            case WIRE:
                return tint(s, fromOverlay ? HudRenderer.parseArgb(c.stringColor, 0xFFFF0000) : 0xFFFF0000, !fromOverlay || c.boldString, true);
            case COBWEB:
                return outline(s, 0xFFFFFFFF);
            default:
                return outline(s, oreColor(s.name));
        }
    }

    private static int oreColor(String name) {
        for (int i = 0; i < ORE_COLORS.length; i++) {
            if (name.endsWith(ORE_COLORS[i][0])) {
                return (int) Long.parseLong(ORE_COLORS[i][1], 16);
            }
        }
        return 0xFFFFFFFF;
    }

    private static void upload(SpriteSlot s, int level, byte[] rgba) {
        ByteBuffer buf = BufferUtils.createByteBuffer(rgba.length);
        buf.put(rgba).flip();
        GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, level, s.ox >> level, s.oy >> level, s.w >> level, s.h >> level, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
    }

    static byte[] halve(byte[] src, int w, int h) {
        int nw = w >> 1;
        int nh = h >> 1;
        if (nw < 1 || nh < 1) {
            return src;
        }
        byte[] out = new byte[nw * nh * 4];
        for (int y = 0; y < nh; y++) {
            for (int x = 0; x < nw; x++) {
                int[] sum = new int[4];
                for (int k = 0; k < 4; k++) {
                    int i = ((y * 2 + (k >> 1)) * w + x * 2 + (k & 1)) * 4;
                    int a = src[i + 3] & 0xFF;
                    sum[0] += (src[i] & 0xFF) * a;
                    sum[1] += (src[i + 1] & 0xFF) * a;
                    sum[2] += (src[i + 2] & 0xFF) * a;
                    sum[3] += a;
                }
                int o = (y * nw + x) * 4;
                if (sum[3] > 0) {
                    out[o] = (byte) (sum[0] / sum[3]);
                    out[o + 1] = (byte) (sum[1] / sum[3]);
                    out[o + 2] = (byte) (sum[2] / sum[3]);
                    out[o + 3] = (byte) (sum[3] / 4);
                }
            }
        }
        return out;
    }

    private static int pixel(byte[] data, int i) {
        return (data[i] & 0xFF) << 24 | (data[i + 1] & 0xFF) << 16 | (data[i + 2] & 0xFF) << 8 | data[i + 3] & 0xFF;
    }

    private static int innerColor(byte[] src, int w, int h) {
        Map<Integer, Integer> counts = new HashMap<Integer, Integer>();
        int best = 0;
        int most = 0;
        for (int y = 1; y < h - 1; y++) {
            for (int x = 1; x < w - 1; x++) {
                Integer c = Integer.valueOf(pixel(src, (y * w + x) * 4));
                Integer old = counts.get(c);
                int now = old == null ? 1 : old.intValue() + 1;
                counts.put(c, Integer.valueOf(now));
                if (now > most) {
                    most = now;
                    best = c.intValue();
                }
            }
        }
        return best;
    }

    private static byte[] clearGlass(SpriteSlot s, float visibility, boolean clearBorder) {
        byte[] src = s.levels.get(0);
        byte[] out = src.clone();
        int edge = clearBorder ? 0 : Math.max(1, s.w / 16);
        int inner = innerColor(src, s.w, s.h);
        for (int y = 0; y < s.h; y++) {
            for (int x = 0; x < s.w; x++) {
                int i = (y * s.w + x) * 4;
                boolean border = x < edge || y < edge || x >= s.w - edge || y >= s.h - edge;
                if (border && pixel(src, i) != inner) {
                    continue;
                }
                if (s.kind == Kind.COLORED_GLASS) {
                    out[i + 3] = (byte) Math.round((src[i + 3] & 0xFF) * visibility);
                } else if (((x * 73 + y * 151) & 0xFF) >= visibility * 256.0f) {
                    out[i + 3] = 0;
                }
            }
        }
        return out;
    }

    private static byte[] tint(SpriteSlot s, int argb, boolean bold, boolean verticalOnly) {
        byte[] src = s.levels.get(0);
        byte[] out = new byte[src.length];
        int grow = bold ? Math.max(1, s.w / 16) : 0;
        for (int y = 0; y < s.h; y++) {
            for (int x = 0; x < s.w; x++) {
                int i = (y * s.w + x) * 4;
                if ((src[i + 3] & 0xFF) == 0) {
                    continue;
                }
                int lum = Math.max(src[i] & 0xFF, Math.max(src[i + 1] & 0xFF, src[i + 2] & 0xFF));
                float shade = verticalOnly ? 1.0f : 0.65f + 0.35f * lum / 255.0f;
                int growX = verticalOnly ? 0 : grow;
                for (int dy = Math.max(0, y - grow); dy <= Math.min(s.h - 1, y + grow); dy++) {
                    for (int dx = Math.max(0, x - growX); dx <= Math.min(s.w - 1, x + growX); dx++) {
                        int o = (dy * s.w + dx) * 4;
                        if (out[o + 3] != 0 && (dx != x || dy != y)) {
                            continue;
                        }
                        put(out, o, argb, shade);
                    }
                }
            }
        }
        return out;
    }

    private static byte[] outline(SpriteSlot s, int argb) {
        byte[] out = s.levels.get(0).clone();
        int edge = Math.max(1, s.w / 16);
        for (int y = 0; y < s.h; y++) {
            for (int x = 0; x < s.w; x++) {
                if (x < edge || y < edge || x >= s.w - edge || y >= s.h - edge) {
                    put(out, (y * s.w + x) * 4, argb, 1.0f);
                }
            }
        }
        return out;
    }

    private static void put(byte[] out, int i, int argb, float shade) {
        out[i] = (byte) (((argb >>> 16) & 0xFF) * shade);
        out[i + 1] = (byte) (((argb >>> 8) & 0xFF) * shade);
        out[i + 2] = (byte) ((argb & 0xFF) * shade);
        out[i + 3] = (byte) 255;
    }
}