package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;

public final class IconTint {
    private static final Mc.F ICONS = Mc.f("avp.d", "bbw.d");
    private static final Mc.M RESOURCE = Mc.m("bni.a", "bqy.a", "jy|bqx");
    private static final Mc.M STREAM = Mc.m("bnh.b", "bqw.b");
    private static final Mc.M BIND = Mc.m("bmj.a", "bqf.a", "jy|bqx");
    private static final Mc.M BIND_ID = Mc.m("bfl.i", "bao.B", int.class);
    private static int texture = -1;
    private static boolean built = false;
    private static final Object[] BUILT_FOR = new Object[3];
    private static boolean builtHealth = false;
    private static boolean builtHunger = false;
    private static boolean bound = false;

    private IconTint() {
    }

    static void reset() {
        built = false;
    }

    public static void begin() {
        bound = false;
        if (!OverlayState.isEnabled()) {
            return;
        }
        ModuleConfigs.OverlayConfig c = OverlayState.cfg();
        if (!c.customHealthColor && !c.customHungerColor) {
            return;
        }
        if (!isBuilt(c)) {
            built = true;
            builtHealth = c.customHealthColor;
            builtHunger = c.customHungerColor;
            BUILT_FOR[0] = c.healthColor;
            BUILT_FOR[1] = c.healthColorMode;
            BUILT_FOR[2] = c.hungerColor;
            build(c);
        }
        if (texture > 0) {
            bind(texture);
            bound = true;
        }
    }

    private static boolean isBuilt(ModuleConfigs.OverlayConfig c) {
        return built && builtHealth == c.customHealthColor && builtHunger == c.customHungerColor
            && String.valueOf(c.healthColor).equals(BUILT_FOR[0]) && String.valueOf(c.healthColorMode).equals(BUILT_FOR[1]) && String.valueOf(c.hungerColor).equals(BUILT_FOR[2]);
    }

    public static void end() {
        if (!bound) {
            return;
        }
        bound = false;
        BIND.call(Mc.TEXTURE_MANAGER.call(Mc.instance()), ICONS.get(null));
    }

    private static void bind(int id) {
        if (Mc.V18) {
            BIND_ID.call(null, Integer.valueOf(id));
        }
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
    }

    private static void build(ModuleConfigs.OverlayConfig c) {
        try {
            Object res = RESOURCE.call(Mc.RESOURCE_MANAGER.call(Mc.instance()), ICONS.get(null));
            InputStream in = (InputStream) STREAM.call(res);
            BufferedImage img;
            try {
                img = ImageIO.read(in);
            } finally {
                in.close();
            }
            int w = img.getWidth();
            int h = img.getHeight();
            int[] px = img.getRGB(0, 0, w, h, null, 0, w);
            float unit = w / 256.0f;
            if (c.customHealthColor) {
                int col = HudRenderer.parseArgb(c.healthColor, 0xFFFF1313);
                boolean replace = "Replace".equalsIgnoreCase(c.healthColorMode);
                recolor(px, w, h, unit, 52, 0, 36, 9, col, replace);
                recolor(px, w, h, unit, 52, 45, 36, 9, col, replace);
            }
            if (c.customHungerColor) {
                recolor(px, w, h, unit, 52, 27, 36, 9, HudRenderer.parseArgb(c.hungerColor, 0xFFB88458), false);
            }
            ByteBuffer buf = BufferUtils.createByteBuffer(px.length * 4);
            for (int i = 0; i < px.length; i++) {
                buf.put((byte) (px[i] >>> 16)).put((byte) (px[i] >>> 8)).put((byte) px[i]).put((byte) (px[i] >>> 24));
            }
            buf.flip();
            if (texture <= 0) {
                texture = GL11.glGenTextures();
            }
            bind(texture);
            int prevUnpack = GL11.glGetInteger(GL11.GL_UNPACK_ALIGNMENT);
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, prevUnpack);
        } catch (Throwable ex) {
            ComDebug.log("icon colors failed: " + ex);
            texture = -1;
        }
    }

    static void recolor(int[] px, int w, int h, float unit, int ux, int uy, int uw, int uh, int argb, boolean replace) {
        int x1 = Math.min(w, Math.round((ux + uw) * unit));
        int y1 = Math.min(h, Math.round((uy + uh) * unit));
        int cr = (argb >>> 16) & 0xFF;
        int cg = (argb >>> 8) & 0xFF;
        int cb = argb & 0xFF;
        for (int y = Math.round(uy * unit); y < y1; y++) {
            for (int x = Math.round(ux * unit); x < x1; x++) {
                int p = px[y * w + x];
                int a = p >>> 24;
                int max = Math.max((p >>> 16) & 0xFF, Math.max((p >>> 8) & 0xFF, p & 0xFF));
                int min = Math.min((p >>> 16) & 0xFF, Math.min((p >>> 8) & 0xFF, p & 0xFF));
                if (a == 0 || (max < 24 && !replace)) {
                    continue;
                }
                float light = replace ? 1.0f : max / 255.0f;
                float white = replace || max == 0 ? 0.0f : (float) min / max * light;
                int r = Math.round(cr * light + (255 - cr * light) * white);
                int g = Math.round(cg * light + (255 - cg * light) * white);
                int b = Math.round(cb * light + (255 - cb * light) * white);
                px[y * w + x] = (a << 24) | (r << 16) | (g << 8) | b;
            }
        }
    }
}