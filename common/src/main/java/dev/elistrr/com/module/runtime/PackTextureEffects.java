package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComDebug;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

public final class PackTextureEffects {
    private static final class SpriteSlot {
        final String name;
        final int ox;
        final int oy;
        final int w;
        final int h;
        final byte[] origRgba;

        SpriteSlot(String name, int ox, int oy, int w, int h, byte[] origRgba) {
            this.name = name;
            this.ox = ox;
            this.oy = oy;
            this.w = w;
            this.h = h;
            this.origRgba = origRgba;
        }
    }

    private static int activeAtlasTexId = -1;
    private static int activeAtlasW = 0;
    private static int activeAtlasH = 0;
    private static final Map<String, SpriteSlot> GLASS_SLOTS = new HashMap<String, SpriteSlot>();
    private static final Map<String, SpriteSlot> STRING_SLOTS = new HashMap<String, SpriteSlot>();

    private PackTextureEffects() {
    }

    public static void captureFromAtlas(int texId, Map<String, int[]> spriteBounds) {
        activeAtlasTexId = texId;
        GLASS_SLOTS.clear();
        STRING_SLOTS.clear();
        if (texId <= 0 || spriteBounds == null || spriteBounds.isEmpty()) {
            return;
        }
        int prevTex = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texId);
        int aw = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int ah = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        if (aw <= 0 || ah <= 0) {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevTex);
            return;
        }
        activeAtlasW = aw;
        activeAtlasH = ah;
        ByteBuffer full = BufferUtils.createByteBuffer(aw * ah * 4);
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
        GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, full);
        byte[] allBytes = new byte[aw * ah * 4];
        full.get(allBytes);

        for (Map.Entry<String, int[]> e : spriteBounds.entrySet()) {
            String name = e.getKey();
            int[] b = e.getValue();
            if (b == null || b.length < 4) continue;
            int ox = b[0];
            int oy = b[1];
            int w = b[2];
            int h = b[3];
            if (w <= 0 || h <= 0 || ox < 0 || oy < 0 || ox + w > aw || oy + h > ah) continue;
            boolean isGlass = isClearGlassSprite(name);
            boolean isString = isColoredStringSprite(name);
            if (!isGlass && !isString) continue;
            byte[] copy = new byte[w * h * 4];
            for (int row = 0; row < h; row++) {
                int srcOff = ((oy + row) * aw + ox) * 4;
                System.arraycopy(allBytes, srcOff, copy, row * w * 4, w * 4);
            }
            SpriteSlot slot = new SpriteSlot(name, ox, oy, w, h, copy);
            if (isGlass) GLASS_SLOTS.put(name, slot);
            if (isString) STRING_SLOTS.put(name, slot);
        }

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevTex);
        applyAll();
        ComDebug.log("PackTextureEffects captured tex=" + texId + " " + aw + "x" + ah + " glass=" + GLASS_SLOTS.size() + " string=" + STRING_SLOTS.size());
    }

    public static void applyAll() {
        if (activeAtlasTexId <= 0 || activeAtlasW <= 0 || activeAtlasH <= 0) {
            return;
        }
        boolean enabled = PackOrganizerState.isEnabled();
        boolean clearGlass = enabled && PackOrganizerState.cfg().clearGlass;
        boolean coloredString = enabled && PackOrganizerState.cfg().coloredString;
        int prevTex = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int prevUnpack = GL11.glGetInteger(GL11.GL_UNPACK_ALIGNMENT);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, activeAtlasTexId);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);

        for (SpriteSlot s : GLASS_SLOTS.values()) {
            byte[] out = clearGlass ? makeClearGlass(s) : s.origRgba;
            uploadSlot(s, out);
        }
        for (SpriteSlot s : STRING_SLOTS.values()) {
            byte[] out = coloredString ? makeRedString(s) : s.origRgba;
            uploadSlot(s, out);
        }

        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, prevUnpack);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevTex);
    }

    private static void uploadSlot(SpriteSlot s, byte[] rgba) {
        ByteBuffer buf = BufferUtils.createByteBuffer(rgba.length);
        buf.put(rgba).flip();
        GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, s.ox, s.oy, s.w, s.h, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
    }

    private static byte[] makeClearGlass(SpriteSlot s) {
        byte[] out = new byte[s.origRgba.length];
        System.arraycopy(s.origRgba, 0, out, 0, out.length);
        for (int y = 1; y < s.h - 1; y++) {
            for (int x = 1; x < s.w - 1; x++) {
                int idx = (y * s.w + x) * 4;
                out[idx] = 0;
                out[idx + 1] = 0;
                out[idx + 2] = 0;
                out[idx + 3] = 0;
            }
        }
        return out;
    }

    private static byte[] makeRedString(SpriteSlot s) {
        boolean isWire = s.name != null && s.name.toLowerCase().contains("trip_wire");
        byte[] out = new byte[s.origRgba.length];
        for (int y = 0; y < s.h; y++) {
            for (int x = 0; x < s.w; x++) {
                int i = (y * s.w + x) * 4;
                int a = s.origRgba[i + 3] & 0xFF;
                if (a == 0) {
                    continue;
                }
                if (isWire) {
                    int yStart = Math.max(0, y - 1);
                    int yEnd = Math.min(s.h - 1, y + 1);
                    for (int dy = yStart; dy <= yEnd; dy++) {
                        int di = (dy * s.w + x) * 4;
                        out[di] = (byte) 255;
                        out[di + 1] = (byte) 0;
                        out[di + 2] = (byte) 0;
                        out[di + 3] = (byte) 255;
                    }
                } else {
                    int r = s.origRgba[i] & 0xFF;
                    int g = s.origRgba[i + 1] & 0xFF;
                    int b = s.origRgba[i + 2] & 0xFF;
                    int lum = (r * 30 + g * 59 + b * 11) / 100;
                    int shade = Math.min(255, Math.max(150, lum));
                    out[i] = (byte) 255;
                    out[i + 1] = (byte) (shade > 210 ? 28 : 0);
                    out[i + 2] = (byte) (shade > 210 ? 28 : 0);
                    out[i + 3] = (byte) 255;
                }
            }
        }
        return out;
    }

    public static boolean isClearGlassSprite(String name) {
        if (name == null) return false;
        String n = name.toLowerCase();
        return n.equals("glass") || n.endsWith("blocks/glass")
            || ((n.startsWith("glass_") || n.contains("blocks/glass_")) && !n.contains("pane_top"));
    }

    public static boolean isColoredStringSprite(String name) {
        if (name == null) return false;
        String n = name.toLowerCase();
        return n.equals("string") || n.endsWith("items/string")
            || n.equals("trip_wire") || n.endsWith("blocks/trip_wire");
    }
}