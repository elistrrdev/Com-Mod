package dev.elistrr.com.render;

import dev.elistrr.com.ComDebug;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.security.CodeSource;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class VanillaFont {
    private static boolean loaded = false;
    private static int textureId = -1;
    private static final int[] CHAR_WIDTH = new int[256];
    private static final String[] MC_MAIN_CLASSES = {"ave", "bao"};

    private VanillaFont() {
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        BufferedImage img = loadVanillaAsciiImage();
        if (img == null) {
            for (int i = 0; i < 256; i++) {
                CHAR_WIDTH[i] = 6;
            }
            CHAR_WIDTH[32] = 4;
            ComDebug.log("VanillaFont fallback: ascii.png not found");
            return;
        }
        computeCharWidths(img);
        textureId = ComGL.uploadRgbaImage(img, false);
        ComDebug.log("VanillaFont loaded from client jar texId=" + textureId + " size=" + img.getWidth() + "x" + img.getHeight());
    }

    private static BufferedImage loadVanillaAsciiImage() {
        for (int i = 0; i < MC_MAIN_CLASSES.length; i++) {
            try {
                Class<?> cls = Class.forName(MC_MAIN_CLASSES[i], false, VanillaFont.class.getClassLoader());
                CodeSource cs = cls.getProtectionDomain() != null ? cls.getProtectionDomain().getCodeSource() : null;
                URL url = cs != null ? cs.getLocation() : null;
                if (url != null) {
                    URI uri = url.toURI();
                    File jarFile = new File(uri);
                    if (jarFile.isFile()) {
                        try (ZipFile zf = new ZipFile(jarFile)) {
                            ZipEntry entry = zf.getEntry("assets/minecraft/textures/font/ascii.png");
                            if (entry != null) {
                                try (InputStream in = zf.getInputStream(entry)) {
                                    BufferedImage img = ImageIO.read(in);
                                    if (img != null) {
                                        return img;
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        String cp = System.getProperty("java.class.path", "");
        String[] entries = cp.split(File.pathSeparator);
        for (int i = 0; i < entries.length; i++) {
            String path = entries[i];
            if (!path.endsWith(".jar")) {
                continue;
            }
            File f = new File(path);
            if (!f.isFile()) {
                continue;
            }
            String name = f.getName().toLowerCase();
            if (!name.contains("1.8.9") && !name.contains("1.7.10")) {
                continue;
            }
            try (ZipFile zf = new ZipFile(f)) {
                ZipEntry entry = zf.getEntry("assets/minecraft/textures/font/ascii.png");
                if (entry != null) {
                    try (InputStream in = zf.getInputStream(entry)) {
                        BufferedImage img = ImageIO.read(in);
                        if (img != null) {
                            return img;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        try (InputStream in = VanillaFont.class.getResourceAsStream("/assets/minecraft/textures/font/ascii.png")) {
            if (in != null) {
                return ImageIO.read(in);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void computeCharWidths(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        int[] pixels = new int[w * h];
        img.getRGB(0, 0, w, h, pixels, 0, w);
        int cellW = w / 16;
        int cellH = h / 16;
        for (int ch = 0; ch < 256; ch++) {
            int cx = ch % 16;
            int cy = ch / 16;
            if (ch == 32) {
                CHAR_WIDTH[ch] = 4;
                continue;
            }
            int col;
            for (col = cellW - 1; col >= 0; col--) {
                int px = cx * cellW + col;
                boolean empty = true;
                for (int row = 0; row < cellH; row++) {
                    int py = cy * cellH + row;
                    int alpha = (pixels[py * w + px] >>> 24) & 0xFF;
                    if (alpha > 16) {
                        empty = false;
                        break;
                    }
                }
                if (!empty) {
                    break;
                }
            }
            col++;
            float scale = 8.0f / Math.max(1, cellW);
            CHAR_WIDTH[ch] = Math.max(2, (int) (col * scale + 0.5f) + 1);
        }
    }

    public static float getWidth(String text, float scale) {
        if (text == null || text.isEmpty()) {
            return 0.0f;
        }
        ensureLoaded();
        float total = 0.0f;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 256) {
                total += CHAR_WIDTH[c];
            } else {
                total += 6;
            }
        }
        return total * scale;
    }

    public static float getLineHeight(float scale) {
        return 8.0f * scale;
    }

    public static void drawString(String text, float x, float y, float scale, int argb, boolean shadow) {
        if (text == null || text.isEmpty()) {
            return;
        }
        ensureLoaded();
        if (textureId <= 0) {
            return;
        }
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);

        if (shadow) {
            int alpha = (argb >>> 24) & 0xFF;
            int shRgb = ((argb & 0x00FCFCFC) >> 2);
            int shCol = (alpha << 24) | shRgb;
            drawPass(text, x + 1.0f * scale, y + 1.0f * scale, scale, shCol);
        }
        drawPass(text, x, y, scale, argb);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }

    private static void drawPass(String text, float x, float y, float scale, int argb) {
        ComGL.color(argb);
        float penX = x;
        float glyphSize = 8.0f * scale;
        float uvStep = 1.0f / 16.0f;
        GL11.glBegin(GL11.GL_QUADS);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int idx = c < 256 ? c : '?';
            if (idx != 32) {
                int col = idx % 16;
                int row = idx / 16;
                float u0 = col * uvStep;
                float v0 = row * uvStep;
                float u1 = u0 + uvStep - 0.0005f;
                float v1 = v0 + uvStep - 0.0005f;
                GL11.glTexCoord2f(u0, v0);
                GL11.glVertex2f(penX, y);
                GL11.glTexCoord2f(u0, v1);
                GL11.glVertex2f(penX, y + glyphSize);
                GL11.glTexCoord2f(u1, v1);
                GL11.glVertex2f(penX + glyphSize, y + glyphSize);
                GL11.glTexCoord2f(u1, v0);
                GL11.glVertex2f(penX + glyphSize, y);
            }
            penX += CHAR_WIDTH[idx] * scale;
        }
        GL11.glEnd();
    }
}