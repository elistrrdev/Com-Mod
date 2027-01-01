package dev.elistrr.com.cosmetics;

import dev.elistrr.com.ComDebug;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.EXTTextureFilterAnisotropic;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GLContext;

import javax.imageio.ImageIO;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.LinkedBlockingDeque;

public final class CosmeticTextures {
    private static final int LEVELS = 5;
    private static final int CAPE_UNITS_W = 22;
    private static final int FAINT = 26;
    private static final int THUMB_UNIT = 16;
    private static final int CAPE_WIDTH = 10;
    private static final float SHARPER = -0.5f;
    private static final Map<Cosmetics.Item, Texture> WORN = new HashMap<Cosmetics.Item, Texture>();
    private static final Map<Cosmetics.Item, Texture> THUMBS = new HashMap<Cosmetics.Item, Texture>();
    private static final LinkedBlockingDeque<Texture> QUEUE = new LinkedBlockingDeque<Texture>();
    private static boolean started = false;
    private static volatile boolean largeThumbs = false;
    private static float anisotropy = -1.0f;

    public static final class Texture {
        public int width;
        public int height;
        private final Cosmetics.Item item;
        private final boolean thumb;
        private int id;
        private volatile ByteBuffer[] pixels;
        private volatile boolean released;

        Texture(Cosmetics.Item item, boolean thumb) {
            this.item = item;
            this.thumb = thumb;
        }
    }

    private CosmeticTextures() {
    }

    static boolean bind(Cosmetics.Item item) {
        Texture texture = get(WORN, item, false);
        if (texture != null) {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture.id);
        }
        return texture != null;
    }

    public static void fitThumbs(float pixels) {
        boolean large = pixels > THUMB_UNIT * CAPE_WIDTH;
        if (large != largeThumbs) {
            releaseThumbs();
            largeThumbs = large;
        }
    }

    public static Texture bindThumb(Cosmetics.Item item) {
        Texture texture = get(THUMBS, item, true);
        if (texture != null) {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture.id);
        }
        return texture;
    }

    static void release(Cosmetics.Item item) {
        free(WORN.remove(item));
    }

    public static void releaseThumbs() {
        for (Texture texture : THUMBS.values()) {
            free(texture);
        }
        THUMBS.clear();
    }

    private static void free(Texture texture) {
        if (texture == null) {
            return;
        }
        texture.released = true;
        texture.pixels = null;
        if (texture.id > 0) {
            GL11.glDeleteTextures(texture.id);
        }
    }

    private static Texture get(Map<Cosmetics.Item, Texture> known, Cosmetics.Item item, boolean thumb) {
        Texture texture = known.get(item);
        if (texture == null) {
            texture = new Texture(item, thumb);
            known.put(item, texture);
            QUEUE.addFirst(texture);
            start();
        }
        ByteBuffer[] pixels = texture.pixels;
        if (texture.id == 0 && pixels != null) {
            upload(texture, pixels);
            texture.pixels = null;
        }
        return texture.id > 0 ? texture : null;
    }

    private static void start() {
        if (started) {
            return;
        }
        started = true;
        Thread loader = new Thread(CosmeticTextures::work, "Com Cosmetics");
        loader.setDaemon(true);
        loader.setPriority(Thread.MIN_PRIORITY);
        loader.start();
    }

    private static void work() {
        while (true) {
            Texture texture;
            try {
                texture = QUEUE.takeFirst();
            } catch (InterruptedException ex) {
                return;
            }
            if (texture.released) {
                continue;
            }
            try {
                prepare(texture);
            } catch (Throwable ex) {
                ComDebug.log("cosmetic " + texture.item.id + " could not be loaded: " + ex);
            }
        }
    }

    private static void prepare(Texture texture) throws Exception {
        Cosmetics.Item item = texture.item;
        BufferedImage image;
        int[] alpha = null;
        if (texture.thumb && item.kind != Cosmetics.CAPES) {
            image = read(item.thumbPath());
        } else if ("jpg+".equals(item.type)) {
            image = read(item.path() + ".jpg");
            BufferedImage mask = read(item.path() + ".alpha.png");
            alpha = mask.getRaster().getSamples(0, 0, mask.getWidth(), mask.getHeight(), 0, (int[]) null);
        } else {
            image = read(item.path() + "." + item.type);
        }
        int x = 0;
        int y = 0;
        int w = image.getWidth();
        int h = image.getHeight();
        if (texture.thumb && item.kind == Cosmetics.CAPES) {
            int unit = w / CAPE_UNITS_W;
            x = unit;
            y = unit;
            w = unit * CAPE_WIDTH;
            h = unit * 16;
        }
        int[] argb = image.getRGB(x, y, w, h, null, 0, w);
        for (int i = 0; alpha != null && i < argb.length; i++) {
            argb[i] = (argb[i] & 0xFFFFFF) | alpha[i] << 24;
        }
        if (item.kind == Cosmetics.WINGS && !texture.thumb) {
            argb = parted(argb, w, h);
            h = argb.length / w;
        }
        if (texture.thumb && item.kind == Cosmetics.CAPES && w > THUMB_UNIT * CAPE_WIDTH && !largeThumbs) {
            argb = half(argb, w, h);
            w >>= 1;
            h >>= 1;
        }
        texture.width = w;
        texture.height = h;
        texture.pixels = levels(argb, w, h);
    }

    private static int[] parted(int[] in, int w, int h) {
        int unit = w / 240;
        int edge = unit * 56 - 1 - unit / 2;
        int half = h / 2;
        int gap = Math.round(h * CosmeticModels.WING_GAP / CosmeticModels.WING_TEX_H);
        int[] out = new int[w * (h + gap)];
        for (int y = 0; y < h + gap; y++) {
            int from = y < half + gap / 2 ? Math.min(y, half - 1) : Math.max(y - gap, half);
            System.arraycopy(in, from * w, out, y * w, w);
            Arrays.fill(out, y * w + edge, y * w + unit * 108, out[y * w + edge]);
            Arrays.fill(out, y * w + unit * 108, y * w + unit * 112, out[y * w + unit * 112]);
        }
        for (int i = 0; i < out.length; i++) {
            out[i] = (out[i] >>> 24) < FAINT ? out[i] & 0xFFFFFF : out[i];
        }
        return out;
    }

    private static BufferedImage read(String path) throws Exception {
        try (InputStream in = CosmeticTextures.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new FileNotFoundException(path);
            }
            ImageInputStream stream = new MemoryCacheImageInputStream(in);
            BufferedImage image = ImageIO.read(stream);
            if (image == null) {
                throw new FileNotFoundException(path);
            }
            return image;
        }
    }

    static ByteBuffer[] levels(int[] argb, int width, int height) {
        int count = 1;
        while (count < LEVELS && (width >> count) > 0 && (height >> count) > 0) {
            count++;
        }
        ByteBuffer[] out = new ByteBuffer[count];
        int[] current = argb;
        int w = width;
        int h = height;
        for (int level = 0; level < count; level++) {
            if (level > 0) {
                current = half(current, w, h);
                w >>= 1;
                h >>= 1;
            }
            byte[] bytes = new byte[w * h * 4];
            for (int i = 0; i < w * h; i++) {
                int c = current[i];
                bytes[i * 4] = (byte) (c >> 16);
                bytes[i * 4 + 1] = (byte) (c >> 8);
                bytes[i * 4 + 2] = (byte) c;
                bytes[i * 4 + 3] = (byte) (c >>> 24);
            }
            out[level] = BufferUtils.createByteBuffer(bytes.length);
            out[level].put(bytes).flip();
        }
        return out;
    }

    private static int[] half(int[] in, int w, int h) {
        int nw = w >> 1;
        int nh = h >> 1;
        int[] out = new int[nw * nh];
        for (int y = 0; y < nh; y++) {
            for (int x = 0; x < nw; x++) {
                int a = 0;
                int r = 0;
                int g = 0;
                int b = 0;
                int plain = 0;
                for (int i = 0; i < 4; i++) {
                    int c = in[(y * 2 + (i >> 1)) * w + x * 2 + (i & 1)];
                    int ca = c >>> 24;
                    a += ca;
                    r += (c >> 16 & 255) * ca;
                    g += (c >> 8 & 255) * ca;
                    b += (c & 255) * ca;
                    plain = c & 0xFFFFFF;
                }
                out[y * nw + x] = a == 0 ? plain : (a + 2 >> 2) << 24 | r / a << 16 | g / a << 8 | b / a;
            }
        }
        return out;
    }

    private static void upload(Texture texture, ByteBuffer[] pixels) {
        boolean sharp = texture.item.pixelArt && (!texture.thumb || texture.item.kind == Cosmetics.CAPES);
        boolean flat = sharp && texture.item.kind == Cosmetics.HATS;
        texture.id = upload(pixels, texture.width, texture.height, sharp, !flat);
    }

    static int upload(ByteBuffer[] pixels, int width, int height, boolean sharp, boolean mipmaps) {
        int id = GL11.glGenTextures();
        GL11.glPushClientAttrib(GL11.GL_CLIENT_PIXEL_STORE_BIT);
        GL11.glPushAttrib(GL11.GL_TEXTURE_BIT);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS, 0);
        int count = mipmaps ? pixels.length : 1;
        for (int level = 0; level < count; level++) {
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, level, GL11.GL_RGBA8, width >> level, height >> level, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels[level]);
        }
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, count - 1);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, sharp ? GL11.GL_NEAREST : GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, mipmaps ? GL11.GL_LINEAR_MIPMAP_LINEAR : GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        if (!sharp) {
            GL11.glTexParameterf(GL11.GL_TEXTURE_2D, GL14.GL_TEXTURE_LOD_BIAS, SHARPER);
            if (anisotropy() > 1.0f) {
                GL11.glTexParameterf(GL11.GL_TEXTURE_2D, EXTTextureFilterAnisotropic.GL_TEXTURE_MAX_ANISOTROPY_EXT, anisotropy());
            }
        }
        GL11.glPopAttrib();
        GL11.glPopClientAttrib();
        return id;
    }

    private static float anisotropy() {
        if (anisotropy < 0.0f) {
            boolean known = GLContext.getCapabilities().GL_EXT_texture_filter_anisotropic;
            anisotropy = known ? Math.min(8.0f, GL11.glGetFloat(EXTTextureFilterAnisotropic.GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT)) : 0.0f;
        }
        return anisotropy;
    }
}