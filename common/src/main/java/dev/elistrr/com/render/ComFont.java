package dev.elistrr.com.render;

import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;

public final class ComFont {
    private static final int FIRST_CHAR = 32;
    private static final int LAST_CHAR = 126;
    private static final int ATLAS_WIDTH = 1024;
    private static final int ATLAS_HEIGHT = 1024;

    private static final ComFont REGULAR = new ComFont("/assets/com/fonts/DMSans-Regular.ttf", 52.0f);
    private static final ComFont MEDIUM = new ComFont("/assets/com/fonts/DMSans-Medium.ttf", 52.0f);
    private static final ComFont SEMIBOLD = new ComFont("/assets/com/fonts/DMSans-SemiBold.ttf", 56.0f);

    private final String resourcePath;
    private final float baseSize;
    private final Glyph[] glyphs = new Glyph[LAST_CHAR - FIRST_CHAR + 1];
    private int textureId = -1;
    private boolean initialized = false;
    private float lineHeight = 10.0f;

    private ComFont(String resourcePath, float baseSize) {
        this.resourcePath = resourcePath;
        this.baseSize = baseSize;
    }

    public static ComFont regular() {
        return REGULAR;
    }

    public static ComFont medium() {
        return MEDIUM;
    }

    public static ComFont semibold() {
        return SEMIBOLD;
    }

    private void ensureInit() {
        if (initialized) {
            return;
        }
        initialized = true;
        Font font;
        try (InputStream in = ComFont.class.getResourceAsStream(resourcePath)) {
            if (in != null) {
                font = Font.createFont(Font.TRUETYPE_FONT, in).deriveFont(Font.PLAIN, baseSize);
            } else {
                font = new Font(Font.SANS_SERIF, Font.PLAIN, (int) baseSize);
            }
        } catch (Throwable ignored) {
            font = new Font(Font.SANS_SERIF, Font.PLAIN, (int) baseSize);
        }

        BufferedImage img = new BufferedImage(ATLAS_WIDTH, ATLAS_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 0));
        g.fillRect(0, 0, ATLAS_WIDTH, ATLAS_HEIGHT);
        g.setFont(font);
        g.setColor(Color.WHITE);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        FontMetrics fm = g.getFontMetrics();
        int ascent = fm.getAscent();
        int charH = fm.getHeight();
        lineHeight = charH;

        int pad = 8;
        int curX = pad;
        int curY = pad;
        for (int c = FIRST_CHAR; c <= LAST_CHAR; c++) {
            String s = String.valueOf((char) c);
            int w = Math.max(1, fm.charWidth((char) c));
            if (curX + w + pad >= ATLAS_WIDTH) {
                curX = pad;
                curY += charH + pad;
            }
            g.drawString(s, curX, curY + ascent);
            glyphs[c - FIRST_CHAR] = new Glyph(
                curX / (float) ATLAS_WIDTH,
                curY / (float) ATLAS_HEIGHT,
                (curX + w) / (float) ATLAS_WIDTH,
                (curY + charH) / (float) ATLAS_HEIGHT,
                w,
                charH
            );
            curX += w + pad;
        }
        g.dispose();
        textureId = ComGL.uploadRgbaImage(img, true);
    }

    public float getWidth(String text, float pixelHeight) {
        if (text == null || text.isEmpty()) {
            return 0.0f;
        }
        ensureInit();
        float scale = pixelHeight / lineHeight;
        float total = 0.0f;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < FIRST_CHAR || c > LAST_CHAR) {
                c = '?';
            }
            total += glyphs[c - FIRST_CHAR].w * scale;
        }
        return total;
    }

    public void drawString(String text, float x, float y, float pixelHeight, int argb) {
        if (text == null || text.isEmpty()) {
            return;
        }
        ensureInit();
        if (textureId <= 0) {
            return;
        }
        float scale = pixelHeight / lineHeight;
        float ps = Math.max(1.0f, ComGL.getPixelScale());
        float penX = Math.round(x * ps) / ps;
        float drawY = Math.round(y * ps) / ps;
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
        ComGL.color(argb);
        GL11.glBegin(GL11.GL_QUADS);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < FIRST_CHAR || c > LAST_CHAR) {
                c = '?';
            }
            Glyph glyph = glyphs[c - FIRST_CHAR];
            float gw = glyph.w * scale;
            float gh = glyph.h * scale;
            GL11.glTexCoord2f(glyph.u0, glyph.v0);
            GL11.glVertex2f(penX, drawY);
            GL11.glTexCoord2f(glyph.u0, glyph.v1);
            GL11.glVertex2f(penX, drawY + gh);
            GL11.glTexCoord2f(glyph.u1, glyph.v1);
            GL11.glVertex2f(penX + gw, drawY + gh);
            GL11.glTexCoord2f(glyph.u1, glyph.v0);
            GL11.glVertex2f(penX + gw, drawY);
            penX += gw;
        }
        GL11.glEnd();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }

    public void drawCenteredString(String text, float cx, float y, float pixelHeight, int argb) {
        float w = getWidth(text, pixelHeight);
        drawString(text, cx - w * 0.5f, y, pixelHeight, argb);
    }

    public void drawRightString(String text, float rightX, float y, float pixelHeight, int argb) {
        float w = getWidth(text, pixelHeight);
        drawString(text, rightX - w, y, pixelHeight, argb);
    }

    private static final class Glyph {
        final float u0;
        final float v0;
        final float u1;
        final float v1;
        final float w;
        final float h;

        Glyph(float u0, float v0, float u1, float v1, float w, float h) {
            this.u0 = u0;
            this.v0 = v0;
            this.u1 = u1;
            this.v1 = v1;
            this.w = w;
            this.h = h;
        }
    }
}