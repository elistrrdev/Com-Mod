package dev.elistrr.com.render;

import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ComFont {
    private static final int FIRST_CHAR = 32;
    private static final int LAST_CHAR = 126;
    private static final int MAX_CACHED_ATLASES = 18;

    private static final ComFont REGULAR = new ComFont("/assets/com/fonts/Barlow-Regular.ttf");
    private static final ComFont MEDIUM = new ComFont("/assets/com/fonts/Barlow-Medium.ttf");
    private static final ComFont SEMIBOLD = new ComFont("/assets/com/fonts/Barlow-SemiBold.ttf");
    private static final ComFont BOLD = new ComFont("/assets/com/fonts/Barlow-Bold.ttf");
    private static final ComFont EXTRABOLD = new ComFont("/assets/com/fonts/Barlow-ExtraBold.ttf");

    private final String resourcePath;
    private Font baseFont = null;
    private boolean baseFontLoaded = false;
    private final Map<Integer, Atlas> atlases = new LinkedHashMap<Integer, Atlas>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, Atlas> eldest) {
            if (size() > MAX_CACHED_ATLASES) {
                Atlas old = eldest.getValue();
                if (old != null && old.textureId > 0) {
                    GL11.glDeleteTextures(old.textureId);
                }
                return true;
            }
            return false;
        }
    };

    private ComFont(String resourcePath) {
        this.resourcePath = resourcePath;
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

    public static ComFont bold() {
        return BOLD;
    }

    public static ComFont extrabold() {
        return EXTRABOLD;
    }

    private Font getBaseFont() {
        if (baseFontLoaded) {
            return baseFont;
        }
        baseFontLoaded = true;
        try (InputStream in = ComFont.class.getResourceAsStream(resourcePath)) {
            if (in != null) {
                baseFont = Font.createFont(Font.TRUETYPE_FONT, in);
            } else {
                baseFont = new Font(Font.SANS_SERIF, Font.PLAIN, 16);
            }
        } catch (Throwable ignored) {
            baseFont = new Font(Font.SANS_SERIF, Font.PLAIN, 16);
        }
        return baseFont;
    }

    private Atlas getAtlas(float pixelHeight) {
        float ps = Math.max(1.0f, ComGL.getPixelScale());
        int targetPx = Math.max(8, Math.min(96, Math.round(pixelHeight * ps)));
        Integer key = Integer.valueOf(targetPx);
        Atlas cached = atlases.get(key);
        if (cached != null) {
            return cached;
        }
        Atlas built = bakeAtlas(targetPx);
        atlases.put(key, built);
        return built;
    }

    private Atlas bakeAtlas(int targetLinePx) {
        Font root = getBaseFont();
        float fontSize = Math.max(7.0f, targetLinePx * 0.78f);
        Font font = root.deriveFont(Font.PLAIN, fontSize);

        BufferedImage probe = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D pg = probe.createGraphics();
        applyHints(pg);
        pg.setFont(font);
        FontMetrics pfm = pg.getFontMetrics();
        int ascent = pfm.getAscent();
        int charH = Math.max(1, pfm.getHeight());
        pg.dispose();

        if (charH != targetLinePx && charH > 0) {
            fontSize = Math.max(7.0f, fontSize * (targetLinePx / (float) charH));
            font = root.deriveFont(Font.PLAIN, fontSize);
            pg = probe.createGraphics();
            applyHints(pg);
            pg.setFont(font);
            pfm = pg.getFontMetrics();
            ascent = pfm.getAscent();
            charH = Math.max(1, pfm.getHeight());
            pg.dispose();
        }

        int pad = 2;
        int totalWidth = 0;
        int[] widths = new int[LAST_CHAR - FIRST_CHAR + 1];
        for (int c = FIRST_CHAR; c <= LAST_CHAR; c++) {
            int w = Math.max(1, pfm.charWidth((char) c));
            widths[c - FIRST_CHAR] = w;
            totalWidth += w + pad * 2;
        }

        int atlasW = 512;
        int rows = Math.max(1, (totalWidth + atlasW - 1) / atlasW);
        while (rows * (charH + pad * 2) > atlasW && atlasW < 2048) {
            atlasW <<= 1;
            rows = Math.max(1, (totalWidth + atlasW - 1) / atlasW);
        }
        int atlasH = nextPow2(Math.max(16, (rows + 1) * (charH + pad * 2)));

        BufferedImage img = new BufferedImage(atlasW, atlasH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 0));
        g.fillRect(0, 0, atlasW, atlasH);
        applyHints(g);
        g.setFont(font);
        g.setColor(Color.WHITE);

        Glyph[] glyphs = new Glyph[LAST_CHAR - FIRST_CHAR + 1];
        int curX = pad;
        int curY = pad;
        for (int c = FIRST_CHAR; c <= LAST_CHAR; c++) {
            int idx = c - FIRST_CHAR;
            int w = widths[idx];
            int boxW = w + 2;
            if (curX + boxW + pad >= atlasW) {
                curX = pad;
                curY += charH + pad * 2;
            }
            g.drawString(String.valueOf((char) c), curX, curY + ascent);
            glyphs[idx] = new Glyph(
                curX / (float) atlasW,
                curY / (float) atlasH,
                (curX + boxW) / (float) atlasW,
                (curY + charH) / (float) atlasH,
                boxW,
                charH,
                w
            );
            curX += boxW + pad;
        }
        g.dispose();

        int texId = ComGL.uploadRgbaImage(img, false);
        return new Atlas(texId, glyphs, charH);
    }

    private static void applyHints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    private static int nextPow2(int v) {
        int p = 1;
        while (p < v) {
            p <<= 1;
        }
        return p;
    }

    public float getWidth(String text, float pixelHeight) {
        if (text == null || text.isEmpty()) {
            return 0.0f;
        }
        float ps = Math.max(1.0f, ComGL.getPixelScale());
        Atlas atlas = getAtlas(pixelHeight);
        int totalPx = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < FIRST_CHAR || c > LAST_CHAR) {
                c = '?';
            }
            totalPx += atlas.glyphs[c - FIRST_CHAR].advPx;
        }
        return totalPx / ps;
    }

    public void drawString(String text, float x, float y, float pixelHeight, int argb) {
        if (text == null || text.isEmpty()) {
            return;
        }
        float ps = Math.max(1.0f, ComGL.getPixelScale());
        Atlas atlas = getAtlas(pixelHeight);
        if (atlas.textureId <= 0) {
            return;
        }
        float penX = Math.round(x * ps) / ps;
        float drawY = Math.round(y * ps) / ps;
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, atlas.textureId);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
        ComGL.color(argb);
        GL11.glBegin(GL11.GL_QUADS);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < FIRST_CHAR || c > LAST_CHAR) {
                c = '?';
            }
            Glyph glyph = atlas.glyphs[c - FIRST_CHAR];
            float gw = glyph.pixW / ps;
            float gh = glyph.pixH / ps;
            GL11.glTexCoord2f(glyph.u0, glyph.v0);
            GL11.glVertex2f(penX, drawY);
            GL11.glTexCoord2f(glyph.u0, glyph.v1);
            GL11.glVertex2f(penX, drawY + gh);
            GL11.glTexCoord2f(glyph.u1, glyph.v1);
            GL11.glVertex2f(penX + gw, drawY + gh);
            GL11.glTexCoord2f(glyph.u1, glyph.v0);
            GL11.glVertex2f(penX + gw, drawY);
            penX += glyph.advPx / ps;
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

    private static final class Atlas {
        final int textureId;
        final Glyph[] glyphs;
        final int linePx;

        Atlas(int textureId, Glyph[] glyphs, int linePx) {
            this.textureId = textureId;
            this.glyphs = glyphs;
            this.linePx = linePx;
        }
    }

    private static final class Glyph {
        final float u0;
        final float v0;
        final float u1;
        final float v1;
        final int pixW;
        final int pixH;
        final int advPx;

        Glyph(float u0, float v0, float u1, float v1, int pixW, int pixH, int advPx) {
            this.u0 = u0;
            this.v0 = v0;
            this.u1 = u1;
            this.v1 = v1;
            this.pixW = pixW;
            this.pixH = pixH;
            this.advPx = advPx;
        }
    }
}