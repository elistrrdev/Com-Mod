package dev.elistrr.com.render;

import dev.elistrr.com.ComDebug;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;

public final class VanillaFont {
    private static boolean loaded = false;
    private static final int CELL = 10;
    private static final float ROUND_UP = 0.4f;
    private static final char FORMAT = '\u00a7';
    private static final String CODES = "0123456789abcdef";
    private static int textureId = -1;
    private static int smallTexture = -1;
    private static BufferedImage source = null;
    private static final int[] CHAR_WIDTH = new int[256];

    private VanillaFont() {
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        BufferedImage img = ClientAssets.image("assets/minecraft/textures/font/ascii.png");
        if (img == null) {
            for (int i = 0; i < 256; i++) {
                CHAR_WIDTH[i] = 6;
            }
            CHAR_WIDTH[32] = 4;
            ComDebug.log("VanillaFont fallback: ascii.png not found");
            return;
        }
        source = img;
        computeCharWidths(img);
        textureId = ComGL.uploadRgbaImage(img, false);
        ComDebug.log("VanillaFont loaded from client jar texId=" + textureId + " size=" + img.getWidth() + "x" + img.getHeight());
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

    public static float fit(float scale) {
        return ComGL.isOverlayActive() ? fit(scale, ComGL.getPixelScale()) : scale;
    }

    public static float fit(float scale, float pixelScale) {
        float whole = (float) Math.floor(scale * pixelScale + ROUND_UP);
        return whole < 1.0f ? scale : whole / pixelScale;
    }

    public static float centered(float scale) {
        return (scale - fit(scale)) * 4.0f;
    }

    public static float getWidth(String text, float scale) {
        if (text == null || text.isEmpty()) {
            return 0.0f;
        }
        ensureLoaded();
        float total = 0.0f;
        boolean bold = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == FORMAT && i + 1 < text.length()) {
                bold = isBold(text.charAt(++i), bold);
                continue;
            }
            if (bold) {
                total += 1.0f;
            }
            if (c < 256) {
                total += CHAR_WIDTH[c];
            } else {
                total += 6;
            }
        }
        return total * fit(scale);
    }

    private static boolean isBold(char code, boolean bold) {
        char c = Character.toLowerCase(code);
        return c == 'l' || bold && c != 'r' && CODES.indexOf(c) < 0;
    }

    private static void format(char code, int argb, boolean shadow) {
        char c = Character.toLowerCase(code);
        int index = CODES.indexOf(c);
        if (c == 'r') {
            ComGL.color(argb);
        } else if (index >= 0) {
            int base = (index >> 3 & 1) * 85;
            int red = (index >> 2 & 1) * 170 + base + (index == 6 ? 85 : 0);
            int green = (index >> 1 & 1) * 170 + base;
            int blue = (index & 1) * 170 + base;
            int rgb = red << 16 | green << 8 | blue;
            ComGL.color(argb & 0xFF000000 | (shadow ? (rgb & 0x00FCFCFC) >> 2 : rgb));
        }
    }

    public static float getLineHeight(float scale) {
        return 8.0f * fit(scale);
    }

    public static void drawString(String text, float x, float y, float scale, int argb, boolean shadow) {
        if (text == null || text.isEmpty()) {
            return;
        }
        ensureLoaded();
        if (textureId <= 0) {
            return;
        }
        if (ComGL.isOverlayActive()) {
            float ps = ComGL.getPixelScale();
            if (scale * ps + ROUND_UP < 1.0f) {
                drawSmall(text, x, y, scale, argb, shadow);
                return;
            }
            scale = fit(scale, ps);
            x = Math.round(x * ps) / ps;
            y = Math.round(y * ps) / ps;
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
            drawPass(text, x + 1.0f * scale, y + 1.0f * scale, scale, shCol, true);
        }
        drawPass(text, x, y, scale, argb, false);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }

    private static void drawSmall(String text, float x, float y, float scale, int argb, boolean shadow) {
        float ps = ComGL.getPixelScale();
        float px = scale * ps;
        if (smallTexture <= 0) {
            smallTexture = bake();
        }
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, smallTexture);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        int startX = Math.round(x * ps);
        int startY = Math.round(y * ps);
        if (shadow) {
            drawSmallPass(text, startX + px, startY + px, px, ps, (argb & 0xFF000000) | ((argb & 0x00FCFCFC) >> 2), true);
        }
        drawSmallPass(text, startX, startY, px, ps, argb, false);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }

    private static void drawSmallPass(String text, float x, float y, float px, float ps, int argb, boolean shadow) {
        ComGL.color(argb);
        float size = CELL * px / ps;
        float top = (y - px) / ps;
        float pen = x - px;
        float step = 1.0f / 16.0f;
        GL11.glBegin(GL11.GL_QUADS);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == FORMAT && i + 1 < text.length()) {
                format(text.charAt(++i), argb, shadow);
                continue;
            }
            int idx = c < 256 ? c : '?';
            if (idx != 32) {
                float u = (idx % 16) * step;
                float v = (idx / 16) * step;
                float left = pen / ps;
                GL11.glTexCoord2f(u, v);
                GL11.glVertex2f(left, top);
                GL11.glTexCoord2f(u, v + step);
                GL11.glVertex2f(left, top + size);
                GL11.glTexCoord2f(u + step, v + step);
                GL11.glVertex2f(left + size, top + size);
                GL11.glTexCoord2f(u + step, v);
                GL11.glVertex2f(left + size, top);
            }
            pen += CHAR_WIDTH[idx] * px;
        }
        GL11.glEnd();
    }

    private static int bake() {
        int size = 16 * CELL;
        int cellW = source.getWidth() / 16;
        int cellH = source.getHeight() / 16;
        ByteBuffer alpha = BufferUtils.createByteBuffer(size * size);
        for (int y = 0; y < size; y++) {
            int fy = y % CELL - 1;
            for (int x = 0; x < size; x++) {
                int fx = x % CELL - 1;
                boolean inside = fx >= 0 && fx < 8 && fy >= 0 && fy < 8;
                int argb = inside ? source.getRGB((x / CELL) * cellW + fx * cellW / 8, (y / CELL) * cellH + fy * cellH / 8) : 0;
                alpha.put((byte) (argb >>> 24));
            }
        }
        alpha.flip();
        int texture = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glPushClientAttrib(GL11.GL_CLIENT_PIXEL_STORE_BIT);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        GL11.glPixelStorei(GL11.GL_UNPACK_ROW_LENGTH, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_ROWS, 0);
        GL11.glPixelStorei(GL11.GL_UNPACK_SKIP_PIXELS, 0);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_ALPHA, size, size, 0, GL11.GL_ALPHA, GL11.GL_UNSIGNED_BYTE, alpha);
        GL11.glPopClientAttrib();
        return texture;
    }

    private static void drawPass(String text, float x, float y, float scale, int argb, boolean shadow) {
        ComGL.color(argb);
        Object key = text.indexOf(FORMAT) < 0 ? text : text + (shadow ? "\u0001" : "\u0002") + argb + "/" + ComGL.getFade();
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 0.0f);
        GL11.glScalef(scale, scale, 1.0f);
        if (!DrawLists.call(key)) {
            boolean recorded = DrawLists.begin(key);
            drawGlyphs(text, argb, shadow);
            if (recorded) {
                DrawLists.end();
            }
        }
        GL11.glPopMatrix();
    }

    private static void drawGlyphs(String text, int argb, boolean shadow) {
        int pen = 0;
        boolean bold = false;
        GL11.glBegin(GL11.GL_QUADS);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == FORMAT && i + 1 < text.length()) {
                char code = text.charAt(++i);
                format(code, argb, shadow);
                bold = isBold(code, bold);
                continue;
            }
            int idx = c < 256 ? c : '?';
            if (idx != 32) {
                drawGlyph(idx, pen);
                if (bold) {
                    drawGlyph(idx, pen + 1);
                }
            }
            pen += CHAR_WIDTH[idx] + (bold ? 1 : 0);
        }
        GL11.glEnd();
    }

    private static void drawGlyph(int idx, int x) {
        float step = 1.0f / 16.0f;
        float u0 = (idx % 16) * step;
        float v0 = (idx / 16) * step;
        float u1 = u0 + step - 0.0005f;
        float v1 = v0 + step - 0.0005f;
        GL11.glTexCoord2f(u0, v0);
        GL11.glVertex2f(x, 0.0f);
        GL11.glTexCoord2f(u0, v1);
        GL11.glVertex2f(x, 8.0f);
        GL11.glTexCoord2f(u1, v1);
        GL11.glVertex2f(x + 8.0f, 8.0f);
        GL11.glTexCoord2f(u1, v0);
        GL11.glVertex2f(x + 8.0f, 0.0f);
    }
}