package dev.elistrr.com.render;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;

public final class ComGL {
    private static int logoTextureId = -1;
    private static boolean logoAttempted = false;
    private static int avatarTextureId = -1;
    private static boolean avatarAttempted = false;
    private static int blurTextureId = -1;
    private static int blurTexW = 0;
    private static int blurTexH = 0;
    private static ByteBuffer blurScreenBuf = null;
    private static ByteBuffer blurSmallBuf = null;
    private static ByteBuffer blurPassBuf = null;
    private static int blurScreenCap = 0;
    private static float currentPixelScale = 2.0f;
    private static int gearIconTex = -1;
    private static int starOutlineTex = -1;
    private static int starFilledTex = -1;
    private static int resetIconTex = -1;

    private ComGL() {
    }

    public static float getPixelScale() {
        return currentPixelScale;
    }

    private static float aaFeather() {
        return Math.max(0.25f, Math.min(1.25f, 1.0f / Math.max(0.5f, currentPixelScale)));
    }

    public static void color(int argb) {
        float a = ((argb >>> 24) & 0xFF) / 255.0f;
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;
        GL11.glColor4f(r, g, b, a);
    }

    private static void colorAlphaScale(int argb, float alphaMul) {
        float a = (((argb >>> 24) & 0xFF) / 255.0f) * alphaMul;
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;
        GL11.glColor4f(r, g, b, a);
    }

    public static void beginOverlay(int scaledWidth, int scaledHeight) {
        beginOverlayF(scaledWidth, scaledHeight, scaledWidth * 2, scaledHeight * 2);
    }

    public static void beginOverlayF(float orthoWidth, float orthoHeight, int displayWidth, int displayHeight) {
        currentPixelScale = (orthoWidth > 0.0f && displayWidth > 0) ? (displayWidth / orthoWidth) : 2.0f;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, orthoWidth, orthoHeight, 0.0, -1000.0, 1000.0);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glShadeModel(GL11.GL_SMOOTH);
    }

    public static void endOverlay() {
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    public static void blurCurrentFramebuffer(int displayWidth, int displayHeight, int scaledWidth, int scaledHeight) {
        blurCurrentFramebufferF(displayWidth, displayHeight, scaledWidth, scaledHeight);
    }

    public static void blurCurrentFramebufferF(int displayWidth, int displayHeight, float scaledWidth, float scaledHeight) {
        if (displayWidth <= 0 || displayHeight <= 0 || scaledWidth <= 0.0f || scaledHeight <= 0.0f) {
            return;
        }
        int copyW = Math.max(64, Math.min(256, displayWidth / 4));
        int copyH = Math.max(36, Math.min(144, displayHeight / 4));
        if (blurTextureId <= 0 || blurTexW != copyW || blurTexH != copyH) {
            if (blurTextureId > 0) {
                GL11.glDeleteTextures(blurTextureId);
            }
            blurTextureId = GL11.glGenTextures();
            blurTexW = copyW;
            blurTexH = copyH;
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, blurTextureId);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, copyW, copyH, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
        }

        int neededScreen = displayWidth * displayHeight * 4;
        if (blurScreenBuf == null || blurScreenCap < neededScreen) {
            blurScreenBuf = BufferUtils.createByteBuffer(neededScreen);
            blurScreenCap = neededScreen;
        }
        int neededSmall = copyW * copyH * 4;
        if (blurSmallBuf == null || blurSmallBuf.capacity() != neededSmall) {
            blurSmallBuf = BufferUtils.createByteBuffer(neededSmall);
            blurPassBuf = BufferUtils.createByteBuffer(neededSmall);
        }

        blurScreenBuf.clear();
        int boundFbo = GL11.glGetInteger(0x8CA6);
        GL11.glReadBuffer(boundFbo == 0 ? GL11.GL_BACK : 0x8CE0);
        GL11.glPushClientAttrib(GL11.GL_CLIENT_PIXEL_STORE_BIT);
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
        GL11.glReadPixels(0, 0, displayWidth, displayHeight, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, blurScreenBuf);
        GL11.glPopClientAttrib();

        for (int y = 0; y < copyH; y++) {
            int sy = (int) ((long) y * displayHeight / copyH);
            int sy1 = Math.min(displayHeight - 1, sy + Math.max(1, displayHeight / copyH / 2));
            for (int x = 0; x < copyW; x++) {
                int sx = (int) ((long) x * displayWidth / copyW);
                int sx1 = Math.min(displayWidth - 1, sx + Math.max(1, displayWidth / copyW / 2));
                int off0 = (sy * displayWidth + sx) * 4;
                int off1 = (sy * displayWidth + sx1) * 4;
                int off2 = (sy1 * displayWidth + sx) * 4;
                int off3 = (sy1 * displayWidth + sx1) * 4;
                int r = (blurScreenBuf.get(off0) & 0xFF) + (blurScreenBuf.get(off1) & 0xFF) + (blurScreenBuf.get(off2) & 0xFF) + (blurScreenBuf.get(off3) & 0xFF);
                int g = (blurScreenBuf.get(off0 + 1) & 0xFF) + (blurScreenBuf.get(off1 + 1) & 0xFF) + (blurScreenBuf.get(off2 + 1) & 0xFF) + (blurScreenBuf.get(off3 + 1) & 0xFF);
                int b = (blurScreenBuf.get(off0 + 2) & 0xFF) + (blurScreenBuf.get(off1 + 2) & 0xFF) + (blurScreenBuf.get(off2 + 2) & 0xFF) + (blurScreenBuf.get(off3 + 2) & 0xFF);
                int dst = (y * copyW + x) * 4;
                blurSmallBuf.put(dst, (byte) (r >>> 2));
                blurSmallBuf.put(dst + 1, (byte) (g >>> 2));
                blurSmallBuf.put(dst + 2, (byte) (b >>> 2));
                blurSmallBuf.put(dst + 3, (byte) 0xFF);
            }
        }
        blurSmallBuf.position(0);

        int radius = 3;
        boxBlurPass(blurSmallBuf, blurPassBuf, copyW, copyH, radius, true);
        boxBlurPass(blurPassBuf, blurSmallBuf, copyW, copyH, radius, false);
        boxBlurPass(blurSmallBuf, blurPassBuf, copyW, copyH, radius, true);
        boxBlurPass(blurPassBuf, blurSmallBuf, copyW, copyH, radius, false);

        blurSmallBuf.position(0);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, blurTextureId);
        GL11.glPushClientAttrib(GL11.GL_CLIENT_PIXEL_STORE_BIT);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, copyW, copyH, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, blurSmallBuf);
        GL11.glPopClientAttrib();

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex2f(0.0f, 0.0f);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(0.0f, scaledHeight);
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex2f(scaledWidth, scaledHeight);
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex2f(scaledWidth, 0.0f);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }

    private static void boxBlurPass(ByteBuffer src, ByteBuffer dst, int w, int h, int radius, boolean horizontal) {
        int window = radius * 2 + 1;
        if (horizontal) {
            for (int y = 0; y < h; y++) {
                int row = y * w;
                int sr = 0;
                int sg = 0;
                int sb = 0;
                for (int i = -radius; i <= radius; i++) {
                    int cx = Math.max(0, Math.min(w - 1, i));
                    int off = (row + cx) * 4;
                    sr += src.get(off) & 0xFF;
                    sg += src.get(off + 1) & 0xFF;
                    sb += src.get(off + 2) & 0xFF;
                }
                for (int x = 0; x < w; x++) {
                    int dstOff = (row + x) * 4;
                    dst.put(dstOff, (byte) (sr / window));
                    dst.put(dstOff + 1, (byte) (sg / window));
                    dst.put(dstOff + 2, (byte) (sb / window));
                    dst.put(dstOff + 3, (byte) 0xFF);
                    int subX = Math.max(0, x - radius);
                    int addX = Math.min(w - 1, x + radius + 1);
                    int subOff = (row + subX) * 4;
                    int addOff = (row + addX) * 4;
                    sr += (src.get(addOff) & 0xFF) - (src.get(subOff) & 0xFF);
                    sg += (src.get(addOff + 1) & 0xFF) - (src.get(subOff + 1) & 0xFF);
                    sb += (src.get(addOff + 2) & 0xFF) - (src.get(subOff + 2) & 0xFF);
                }
            }
        } else {
            for (int x = 0; x < w; x++) {
                int sr = 0;
                int sg = 0;
                int sb = 0;
                for (int i = -radius; i <= radius; i++) {
                    int cy = Math.max(0, Math.min(h - 1, i));
                    int off = (cy * w + x) * 4;
                    sr += src.get(off) & 0xFF;
                    sg += src.get(off + 1) & 0xFF;
                    sb += src.get(off + 2) & 0xFF;
                }
                for (int y = 0; y < h; y++) {
                    int dstOff = (y * w + x) * 4;
                    dst.put(dstOff, (byte) (sr / window));
                    dst.put(dstOff + 1, (byte) (sg / window));
                    dst.put(dstOff + 2, (byte) (sb / window));
                    dst.put(dstOff + 3, (byte) 0xFF);
                    int subY = Math.max(0, y - radius);
                    int addY = Math.min(h - 1, y + radius + 1);
                    int subOff = (subY * w + x) * 4;
                    int addOff = (addY * w + x) * 4;
                    sr += (src.get(addOff) & 0xFF) - (src.get(subOff) & 0xFF);
                    sg += (src.get(addOff + 1) & 0xFF) - (src.get(subOff + 1) & 0xFF);
                    sb += (src.get(addOff + 2) & 0xFF) - (src.get(subOff + 2) & 0xFF);
                }
            }
        }
    }

    public static void drawRect(float x, float y, float w, float h, int argb) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        color(argb);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x, y);
        GL11.glVertex2f(x, y + h);
        GL11.glVertex2f(x + w, y + h);
        GL11.glVertex2f(x + w, y);
        GL11.glEnd();
    }

    public static void drawRoundedRect(float x, float y, float w, float h, float radius, int argb) {
        if (w <= 0.0f || h <= 0.0f) {
            return;
        }
        float r = Math.min(radius, Math.min(w, h) * 0.5f);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        if (r <= 0.35f) {
            drawRect(x, y, w, h, argb);
            return;
        }
        float aa = aaFeather();
        int seg = Math.max(12, Math.min(24, (int) Math.ceil(r * currentPixelScale * 0.8f)));
        int count = (seg + 1) * 4;
        float[] px = new float[count];
        float[] py = new float[count];
        float[] nx = new float[count];
        float[] ny = new float[count];
        int idx = 0;
        idx = fillCornerPoints(px, py, nx, ny, idx, x + w - r, y + r, r, -90.0f, 0.0f, seg);
        idx = fillCornerPoints(px, py, nx, ny, idx, x + w - r, y + h - r, r, 0.0f, 90.0f, seg);
        idx = fillCornerPoints(px, py, nx, ny, idx, x + r, y + h - r, r, 90.0f, 180.0f, seg);
        fillCornerPoints(px, py, nx, ny, idx, x + r, y + r, r, 180.0f, 270.0f, seg);

        color(argb);
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        GL11.glVertex2f(x + w * 0.5f, y + h * 0.5f);
        for (int i = 0; i < count; i++) {
            GL11.glVertex2f(px[i], py[i]);
        }
        GL11.glVertex2f(px[0], py[0]);
        GL11.glEnd();

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= count; i++) {
            int k = i % count;
            color(argb);
            GL11.glVertex2f(px[k], py[k]);
            colorAlphaScale(argb, 0.0f);
            GL11.glVertex2f(px[k] + nx[k] * aa, py[k] + ny[k] * aa);
        }
        GL11.glEnd();
    }

    public static void drawRoundedOutline(float x, float y, float w, float h, float radius, float lineWidth, int argb) {
        if (w <= 0.0f || h <= 0.0f || lineWidth <= 0.0f) {
            return;
        }
        float r = Math.min(radius, Math.min(w, h) * 0.5f);
        float half = lineWidth * 0.5f;
        float aa = aaFeather();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        int seg = Math.max(10, Math.min(24, (int) Math.ceil(Math.max(1.0f, r) * currentPixelScale * 0.8f)));
        int count = (seg + 1) * 4;
        float[] px = new float[count];
        float[] py = new float[count];
        float[] nx = new float[count];
        float[] ny = new float[count];
        int idx = 0;
        idx = fillCornerPoints(px, py, nx, ny, idx, x + w - r, y + r, r, -90.0f, 0.0f, seg);
        idx = fillCornerPoints(px, py, nx, ny, idx, x + w - r, y + h - r, r, 0.0f, 90.0f, seg);
        idx = fillCornerPoints(px, py, nx, ny, idx, x + r, y + h - r, r, 90.0f, 180.0f, seg);
        fillCornerPoints(px, py, nx, ny, idx, x + r, y + r, r, 180.0f, 270.0f, seg);

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= count; i++) {
            int k = i % count;
            colorAlphaScale(argb, 0.0f);
            GL11.glVertex2f(px[k] + nx[k] * (half + aa), py[k] + ny[k] * (half + aa));
            color(argb);
            GL11.glVertex2f(px[k] + nx[k] * half, py[k] + ny[k] * half);
        }
        GL11.glEnd();

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= count; i++) {
            int k = i % count;
            color(argb);
            GL11.glVertex2f(px[k] + nx[k] * half, py[k] + ny[k] * half);
            GL11.glVertex2f(px[k] - nx[k] * half, py[k] - ny[k] * half);
        }
        GL11.glEnd();

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= count; i++) {
            int k = i % count;
            color(argb);
            GL11.glVertex2f(px[k] - nx[k] * half, py[k] - ny[k] * half);
            colorAlphaScale(argb, 0.0f);
            GL11.glVertex2f(px[k] - nx[k] * (half + aa), py[k] - ny[k] * (half + aa));
        }
        GL11.glEnd();
    }

    private static int fillCornerPoints(float[] px, float[] py, float[] nx, float[] ny, int idx, float cx, float cy, float r, float startDeg, float endDeg, int seg) {
        for (int i = 0; i <= seg; i++) {
            double rad = Math.toRadians(startDeg + (endDeg - startDeg) * i / seg);
            float cos = (float) Math.cos(rad);
            float sin = (float) Math.sin(rad);
            px[idx] = cx + cos * r;
            py[idx] = cy + sin * r;
            nx[idx] = cos;
            ny[idx] = sin;
            idx++;
        }
        return idx;
    }

    public static void drawOscillatingRing(float cx, float cy, float radius, float thickness, float gapCenterDeg, int argb) {
        float halfGap = 10.0f;
        float arcSpan = 180.0f - halfGap * 2.0f;
        float start1 = -90.0f + gapCenterDeg + halfGap;
        float start2 = start1 + 180.0f;
        drawArc(cx, cy, radius, thickness, start1, arcSpan, argb);
        drawArc(cx, cy, radius, thickness, start2, arcSpan, argb);
    }

    public static void drawArc(float cx, float cy, float radius, float thickness, float startDeg, float sweepDeg, int argb) {
        int steps = Math.max(48, (int) Math.ceil(Math.abs(sweepDeg) * 1.5f));
        float inner = Math.max(0.0f, radius - thickness * 0.5f);
        float outer = radius + thickness * 0.5f;
        float aa = aaFeather();
        float innerFade = Math.max(0.0f, inner - aa);
        float outerFade = outer + aa;
        GL11.glDisable(GL11.GL_TEXTURE_2D);

        float[] cos = new float[steps + 1];
        float[] sin = new float[steps + 1];
        for (int i = 0; i <= steps; i++) {
            double rad = Math.toRadians(startDeg + sweepDeg * i / steps);
            cos[i] = (float) Math.cos(rad);
            sin[i] = (float) Math.sin(rad);
        }

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= steps; i++) {
            colorAlphaScale(argb, 0.0f);
            GL11.glVertex2f(cx + cos[i] * outerFade, cy + sin[i] * outerFade);
            color(argb);
            GL11.glVertex2f(cx + cos[i] * outer, cy + sin[i] * outer);
        }
        GL11.glEnd();

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        color(argb);
        for (int i = 0; i <= steps; i++) {
            GL11.glVertex2f(cx + cos[i] * outer, cy + sin[i] * outer);
            GL11.glVertex2f(cx + cos[i] * inner, cy + sin[i] * inner);
        }
        GL11.glEnd();

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= steps; i++) {
            color(argb);
            GL11.glVertex2f(cx + cos[i] * inner, cy + sin[i] * inner);
            colorAlphaScale(argb, 0.0f);
            GL11.glVertex2f(cx + cos[i] * innerFade, cy + sin[i] * innerFade);
        }
        GL11.glEnd();
    }

    public static void drawCloseIcon(float cx, float cy, float halfSize, float thickness, int argb) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        float diag = (float) (halfSize * Math.sqrt(2.0));
        float halfT = Math.max(0.35f, thickness * 0.42f);
        drawRotatedBarAA(cx, cy, diag, halfT, 0.70710677f, 0.70710677f, argb);
        drawRotatedBarAA(cx, cy, diag, halfT, -0.70710677f, 0.70710677f, argb);
    }

    private static void drawRotatedBarAA(float cx, float cy, float halfLen, float halfThick, float ux, float uy, int argb) {
        float px = -uy;
        float py = ux;
        float aa = aaFeather() * 0.85f;
        float x0 = cx - ux * halfLen;
        float y0 = cy - uy * halfLen;
        float x1 = cx + ux * halfLen;
        float y1 = cy + uy * halfLen;

        color(argb);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x0 + px * halfThick, y0 + py * halfThick);
        GL11.glVertex2f(x1 + px * halfThick, y1 + py * halfThick);
        GL11.glVertex2f(x1 - px * halfThick, y1 - py * halfThick);
        GL11.glVertex2f(x0 - px * halfThick, y0 - py * halfThick);
        GL11.glEnd();

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        color(argb);
        GL11.glVertex2f(x0 + px * halfThick, y0 + py * halfThick);
        colorAlphaScale(argb, 0.0f);
        GL11.glVertex2f(x0 + px * (halfThick + aa), y0 + py * (halfThick + aa));
        color(argb);
        GL11.glVertex2f(x1 + px * halfThick, y1 + py * halfThick);
        colorAlphaScale(argb, 0.0f);
        GL11.glVertex2f(x1 + px * (halfThick + aa), y1 + py * (halfThick + aa));
        GL11.glEnd();

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        color(argb);
        GL11.glVertex2f(x0 - px * halfThick, y0 - py * halfThick);
        colorAlphaScale(argb, 0.0f);
        GL11.glVertex2f(x0 - px * (halfThick + aa), y0 - py * (halfThick + aa));
        color(argb);
        GL11.glVertex2f(x1 - px * halfThick, y1 - py * halfThick);
        colorAlphaScale(argb, 0.0f);
        GL11.glVertex2f(x1 - px * (halfThick + aa), y1 - py * (halfThick + aa));
        GL11.glEnd();
    }

    public static void drawGearIcon(float cx, float cy, float outerRadius, int argb) {
        if (gearIconTex <= 0) {
            gearIconTex = bakeGearTexture();
        }
        drawIconTex(gearIconTex, cx, cy, outerRadius * 2.15f, argb);
    }

    public static void drawStarIcon(float cx, float cy, float outerR, boolean filled, int argb) {
        int tex;
        if (filled) {
            if (starFilledTex <= 0) {
                starFilledTex = bakeStarTexture(true);
            }
            tex = starFilledTex;
        } else {
            if (starOutlineTex <= 0) {
                starOutlineTex = bakeStarTexture(false);
            }
            tex = starOutlineTex;
        }
        drawIconTex(tex, cx, cy, outerR * 2.25f, argb);
    }

    public static void drawSearchIcon(float cx, float cy, float r, int argb) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glLineWidth(1.1f);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        color(argb);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        for (int i = 0; i < 16; i++) {
            double rad = Math.PI * 2.0 * i / 16.0;
            GL11.glVertex2f((float) (cx + Math.cos(rad) * r), (float) (cy + Math.sin(rad) * r));
        }
        GL11.glEnd();
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex2f(cx + r * 0.7f, cy + r * 0.7f);
        GL11.glVertex2f(cx + r * 1.55f, cy + r * 1.55f);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void drawPencilIcon(float cx, float cy, float half, int argb) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glLineWidth(1.1f);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        color(argb);
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex2f(cx - half, cy + half);
        GL11.glVertex2f(cx + half * 0.7f, cy - half * 0.7f);
        GL11.glVertex2f(cx - half * 0.4f, cy + half);
        GL11.glVertex2f(cx + half, cy - half * 0.4f);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void drawBackArrow(float cx, float cy, float half, int argb) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glLineWidth(1.4f);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        color(argb);
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex2f(cx + half, cy);
        GL11.glVertex2f(cx - half, cy);
        GL11.glVertex2f(cx - half, cy);
        GL11.glVertex2f(cx - half * 0.1f, cy - half * 0.8f);
        GL11.glVertex2f(cx - half, cy);
        GL11.glVertex2f(cx - half * 0.1f, cy + half * 0.8f);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void drawChevron(float cx, float cy, float size, boolean right, int argb) {
        float dir = right ? 1.0f : -1.0f;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glLineWidth(1.2f);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        color(argb);
        GL11.glBegin(GL11.GL_LINE_STRIP);
        GL11.glVertex2f(cx - dir * size * 0.45f, cy - size);
        GL11.glVertex2f(cx + dir * size * 0.55f, cy);
        GL11.glVertex2f(cx - dir * size * 0.45f, cy + size);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void drawResetIcon(float cx, float cy, float radius, int argb) {
        if (resetIconTex <= 0) {
            resetIconTex = bakeResetTexture();
        }
        drawIconTex(resetIconTex, cx, cy, radius * 2.55f, argb);
    }

    private static void drawIconTex(int tex, float cx, float cy, float size, int argb) {
        if (tex <= 0) {
            return;
        }
        float half = size * 0.5f;
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        color(argb);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(cx - half, cy - half);
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex2f(cx - half, cy + half);
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex2f(cx + half, cy + half);
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex2f(cx + half, cy - half);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }

    private static Graphics2D createIconGraphics(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 0));
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(Color.WHITE);
        return g;
    }

    private static int bakeGearTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        double cx = s * 0.5;
        double cy = s * 0.5;
        double outerR = 40.0;
        double bodyR = 29.0;
        double holeR = 12.5;
        Area gear = new Area(new Ellipse2D.Double(cx - bodyR, cy - bodyR, bodyR * 2.0, bodyR * 2.0));
        int teeth = 8;
        for (int i = 0; i < teeth; i++) {
            double ang = Math.toRadians(i * (360.0 / teeth));
            double cos = Math.cos(ang);
            double sin = Math.sin(ang);
            double px = -sin;
            double py = cos;
            double baseHalf = 7.4;
            double tipHalf = 5.4;
            Path2D.Double tooth = new Path2D.Double();
            tooth.moveTo(cx + cos * (bodyR - 4.0) - px * baseHalf, cy + sin * (bodyR - 4.0) - py * baseHalf);
            tooth.lineTo(cx + cos * outerR - px * tipHalf, cy + sin * outerR - py * tipHalf);
            tooth.lineTo(cx + cos * outerR + px * tipHalf, cy + sin * outerR + py * tipHalf);
            tooth.lineTo(cx + cos * (bodyR - 4.0) + px * baseHalf, cy + sin * (bodyR - 4.0) + py * baseHalf);
            tooth.closePath();
            gear.add(new Area(tooth));
        }
        gear.subtract(new Area(new Ellipse2D.Double(cx - holeR, cy - holeR, holeR * 2.0, holeR * 2.0)));
        g.fill(gear);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeStarTexture(boolean filled) {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        double cx = s * 0.5;
        double cy = s * 0.52;
        double outerR = 38.0;
        double innerR = 16.5;
        Path2D.Double star = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? outerR : innerR;
            double rad = Math.toRadians(-90.0 + i * 36.0);
            double x = cx + Math.cos(rad) * r;
            double y = cy + Math.sin(rad) * r;
            if (i == 0) {
                star.moveTo(x, y);
            } else {
                star.lineTo(x, y);
            }
        }
        star.closePath();
        if (filled) {
            g.fill(star);
            g.setStroke(new BasicStroke(4.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(star);
        } else {
            g.setStroke(new BasicStroke(6.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(star);
        }
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeResetTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        double cx = s * 0.5;
        double cy = s * 0.5;
        double r = 29.0;
        g.setStroke(new BasicStroke(8.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(cx - r, cy - r, r * 2.0, r * 2.0, 128.0, 277.0, Arc2D.OPEN));
        double tipRad = Math.toRadians(45.0);
        double nx = Math.cos(tipRad);
        double ny = -Math.sin(tipRad);
        double txDir = -Math.sin(tipRad);
        double tyDir = -Math.cos(tipRad);
        double px = cx + nx * r;
        double py = cy + ny * r;
        Path2D.Double head = new Path2D.Double();
        head.moveTo(px + txDir * 14.0, py + tyDir * 14.0);
        head.lineTo(px - txDir * 5.0 + nx * 12.0, py - tyDir * 5.0 + ny * 12.0);
        head.lineTo(px - txDir * 5.0 - nx * 12.0, py - tyDir * 5.0 - ny * 12.0);
        head.closePath();
        g.fill(head);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    public static void drawModuleBadgeIcon(float cx, float cy, float radius, int argb) {
        drawArc(cx, cy, radius * 0.78f, 1.4f, -150.0f, 300.0f, argb);
        drawRect(cx - 1.2f, cy - 1.2f, 2.4f, 2.4f, argb);
    }

    public static void enableScissor(float x, float y, float w, float h, int scaledW, int scaledH, int displayW, int displayH) {
        enableScissorF(x, y, w, h, scaledW, scaledH, displayW, displayH);
    }

    public static void enableScissorF(float x, float y, float w, float h, float scaledW, float scaledH, int displayW, int displayH) {
        if (scaledW <= 0.0f || scaledH <= 0.0f || displayW <= 0 || displayH <= 0) {
            return;
        }
        float sx = displayW / scaledW;
        float sy = displayH / scaledH;
        int glX = Math.max(0, Math.round(x * sx));
        int glW = Math.max(0, Math.round(w * sx));
        int glH = Math.max(0, Math.round(h * sy));
        int glY = Math.max(0, displayH - Math.round((y + h) * sy));
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(glX, glY, glW, glH);
    }

    public static void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    public static void drawGlobeIcon(float cx, float cy, float radius, float thickness, int argb) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glLineWidth(thickness);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        color(argb);
        int seg = 28;
        GL11.glBegin(GL11.GL_LINE_LOOP);
        for (int i = 0; i < seg; i++) {
            double rad = Math.PI * 2.0 * i / seg;
            GL11.glVertex2f((float) (cx + Math.cos(rad) * radius), (float) (cy + Math.sin(rad) * radius));
        }
        GL11.glEnd();
        GL11.glBegin(GL11.GL_LINE_LOOP);
        for (int i = 0; i < seg; i++) {
            double rad = Math.PI * 2.0 * i / seg;
            GL11.glVertex2f((float) (cx + Math.cos(rad) * radius * 0.45f), (float) (cy + Math.sin(rad) * radius));
        }
        GL11.glEnd();
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex2f(cx - radius, cy);
        GL11.glVertex2f(cx + radius, cy);
        float lat = radius * 0.48f;
        float halfW = (float) Math.sqrt(Math.max(0.0f, radius * radius - lat * lat));
        GL11.glVertex2f(cx - halfW, cy - lat);
        GL11.glVertex2f(cx + halfW, cy - lat);
        GL11.glVertex2f(cx - halfW, cy + lat);
        GL11.glVertex2f(cx + halfW, cy + lat);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void drawLogo(float cx, float cy, float size, int tintArgb) {
        int tex = getLogoTexture();
        if (tex <= 0) {
            return;
        }
        float half = size * 0.5f;
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        color(tintArgb);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(cx - half, cy - half);
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex2f(cx - half, cy + half);
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex2f(cx + half, cy + half);
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex2f(cx + half, cy - half);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }

    public static boolean drawAvatar(float x, float y, float size) {
        int tex = getAvatarTexture();
        if (tex <= 0) {
            return false;
        }
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex2f(x, y + size);
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex2f(x + size, y + size);
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex2f(x + size, y);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        return true;
    }

    private static int getLogoTexture() {
        if (logoAttempted) {
            return logoTextureId;
        }
        logoAttempted = true;
        try (InputStream in = ComGL.class.getResourceAsStream("/assets/com/logo.png")) {
            if (in == null) {
                return -1;
            }
            BufferedImage img = ImageIO.read(in);
            if (img == null) {
                return -1;
            }
            logoTextureId = uploadRgbaImage(img, true);
        } catch (Throwable ignored) {
            logoTextureId = -1;
        }
        return logoTextureId;
    }

    private static int getAvatarTexture() {
        if (avatarAttempted) {
            return avatarTextureId;
        }
        avatarAttempted = true;
        String path = System.getProperty("com.avatar.path");
        if (path == null || path.trim().isEmpty()) {
            return -1;
        }
        File file = new File(path);
        if (!file.isFile() || file.length() != 256L) {
            return -1;
        }
        byte[] bgra = new byte[256];
        try (FileInputStream in = new FileInputStream(file)) {
            int offset = 0;
            while (offset < bgra.length) {
                int read = in.read(bgra, offset, bgra.length - offset);
                if (read < 0) {
                    return -1;
                }
                offset += read;
            }
            ByteBuffer rgba = BufferUtils.createByteBuffer(256);
            for (int i = 0; i < 256; i += 4) {
                rgba.put(bgra[i + 2]);
                rgba.put(bgra[i + 1]);
                rgba.put(bgra[i]);
                rgba.put(bgra[i + 3]);
            }
            rgba.flip();
            int tex = GL11.glGenTextures();
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GL11.glPushClientAttrib(GL11.GL_CLIENT_PIXEL_STORE_BIT);
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, 8, 8, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, rgba);
            GL11.glPopClientAttrib();
            avatarTextureId = tex;
        } catch (Throwable ignored) {
            avatarTextureId = -1;
        }
        return avatarTextureId;
    }

    static int uploadRgbaImage(BufferedImage img, boolean linear) {
        int w = img.getWidth();
        int h = img.getHeight();
        int[] pixels = new int[w * h];
        img.getRGB(0, 0, w, h, pixels, 0, w);
        int tex = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, linear ? GL11.GL_LINEAR : GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glPushClientAttrib(GL11.GL_CLIENT_PIXEL_STORE_BIT);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        if (linear && w >= 16 && h >= 16) {
            int lastLevel = 0;
            int cw = w;
            int ch = h;
            int[] cur = pixels;
            for (int level = 0; level <= 4 && cw >= 1 && ch >= 1; level++) {
                ByteBuffer buf = BufferUtils.createByteBuffer(cw * ch * 4);
                for (int i = 0; i < cur.length; i++) {
                    int p = cur[i];
                    buf.put((byte) ((p >>> 16) & 0xFF));
                    buf.put((byte) ((p >>> 8) & 0xFF));
                    buf.put((byte) (p & 0xFF));
                    buf.put((byte) ((p >>> 24) & 0xFF));
                }
                buf.flip();
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D, level, GL11.GL_RGBA, cw, ch, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
                lastLevel = level;
                if (cw == 1 && ch == 1) {
                    break;
                }
                int nw = Math.max(1, cw >>> 1);
                int nh = Math.max(1, ch >>> 1);
                cur = downsampleRgba(cur, cw, ch, nw, nh);
                cw = nw;
                ch = nh;
            }
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_BASE_LEVEL, 0);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, lastLevel);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
        } else {
            ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
            for (int i = 0; i < pixels.length; i++) {
                int p = pixels[i];
                buf.put((byte) ((p >>> 16) & 0xFF));
                buf.put((byte) ((p >>> 8) & 0xFF));
                buf.put((byte) (p & 0xFF));
                buf.put((byte) ((p >>> 24) & 0xFF));
            }
            buf.flip();
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, linear ? GL11.GL_LINEAR : GL11.GL_NEAREST);
        }
        GL11.glPopClientAttrib();
        return tex;
    }

    private static int[] downsampleRgba(int[] src, int sw, int sh, int dw, int dh) {
        int[] dst = new int[dw * dh];
        for (int y = 0; y < dh; y++) {
            int sy0 = Math.min(sh - 1, y * 2);
            int sy1 = Math.min(sh - 1, sy0 + 1);
            for (int x = 0; x < dw; x++) {
                int sx0 = Math.min(sw - 1, x * 2);
                int sx1 = Math.min(sw - 1, sx0 + 1);
                int p0 = src[sy0 * sw + sx0];
                int p1 = src[sy0 * sw + sx1];
                int p2 = src[sy1 * sw + sx0];
                int p3 = src[sy1 * sw + sx1];
                int a0 = (p0 >>> 24) & 0xFF;
                int a1 = (p1 >>> 24) & 0xFF;
                int a2 = (p2 >>> 24) & 0xFF;
                int a3 = (p3 >>> 24) & 0xFF;
                int aSum = a0 + a1 + a2 + a3;
                int aOut = (aSum + 2) >>> 2;
                int rOut = 0;
                int gOut = 0;
                int bOut = 0;
                if (aSum > 0) {
                    rOut = ((((p0 >>> 16) & 0xFF) * a0) + (((p1 >>> 16) & 0xFF) * a1) + (((p2 >>> 16) & 0xFF) * a2) + (((p3 >>> 16) & 0xFF) * a3) + (aSum >>> 1)) / aSum;
                    gOut = ((((p0 >>> 8) & 0xFF) * a0) + (((p1 >>> 8) & 0xFF) * a1) + (((p2 >>> 8) & 0xFF) * a2) + (((p3 >>> 8) & 0xFF) * a3) + (aSum >>> 1)) / aSum;
                    bOut = (((p0 & 0xFF) * a0) + ((p1 & 0xFF) * a1) + ((p2 & 0xFF) * a2) + ((p3 & 0xFF) * a3) + (aSum >>> 1)) / aSum;
                }
                dst[y * dw + x] = (aOut << 24) | (rOut << 16) | (gOut << 8) | bOut;
            }
        }
        return dst;
    }
}