package dev.elistrr.com.render;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import javax.imageio.ImageIO;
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

    private ComGL() {
    }

    public static void color(int argb) {
        float a = ((argb >>> 24) & 0xFF) / 255.0f;
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;
        GL11.glColor4f(r, g, b, a);
    }

    public static void beginOverlay(int scaledWidth, int scaledHeight) {
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, scaledWidth, scaledHeight, 0.0, -1000.0, 1000.0);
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
        if (displayWidth <= 0 || displayHeight <= 0 || scaledWidth <= 0 || scaledHeight <= 0) {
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
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
        GL11.glReadPixels(0, 0, displayWidth, displayHeight, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, blurScreenBuf);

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
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, copyW, copyH, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, blurSmallBuf);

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
        float r = Math.min(radius, Math.min(w, h) * 0.5f);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        color(argb);
        if (r <= 0.5f) {
            drawRect(x, y, w, h, argb);
            return;
        }
        int seg = 10;
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        GL11.glVertex2f(x + w * 0.5f, y + h * 0.5f);
        addCorner(x + w - r, y + r, r, -90.0f, 0.0f, seg);
        addCorner(x + w - r, y + h - r, r, 0.0f, 90.0f, seg);
        addCorner(x + r, y + h - r, r, 90.0f, 180.0f, seg);
        addCorner(x + r, y + r, r, 180.0f, 270.0f, seg);
        GL11.glVertex2f(x + w - r, y);
        GL11.glEnd();
    }

    public static void drawRoundedOutline(float x, float y, float w, float h, float radius, float lineWidth, int argb) {
        float r = Math.min(radius, Math.min(w, h) * 0.5f);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glLineWidth(lineWidth);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        color(argb);
        int seg = 10;
        GL11.glBegin(GL11.GL_LINE_LOOP);
        addCorner(x + w - r, y + r, r, -90.0f, 0.0f, seg);
        addCorner(x + w - r, y + h - r, r, 0.0f, 90.0f, seg);
        addCorner(x + r, y + h - r, r, 90.0f, 180.0f, seg);
        addCorner(x + r, y + r, r, 180.0f, 270.0f, seg);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    private static void addCorner(float cx, float cy, float r, float startDeg, float endDeg, int seg) {
        for (int i = 0; i <= seg; i++) {
            double rad = Math.toRadians(startDeg + (endDeg - startDeg) * i / seg);
            GL11.glVertex2f((float) (cx + Math.cos(rad) * r), (float) (cy + Math.sin(rad) * r));
        }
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
        int steps = Math.max(16, (int) (Math.abs(sweepDeg) * 0.6f));
        float inner = radius - thickness * 0.5f;
        float outer = radius + thickness * 0.5f;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        color(argb);
        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= steps; i++) {
            double rad = Math.toRadians(startDeg + sweepDeg * i / steps);
            float cos = (float) Math.cos(rad);
            float sin = (float) Math.sin(rad);
            GL11.glVertex2f(cx + cos * outer, cy + sin * outer);
            GL11.glVertex2f(cx + cos * inner, cy + sin * inner);
        }
        GL11.glEnd();
    }

    public static void drawCloseIcon(float cx, float cy, float halfSize, float thickness, int argb) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glLineWidth(thickness);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        color(argb);
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex2f(cx - halfSize, cy - halfSize);
        GL11.glVertex2f(cx + halfSize, cy + halfSize);
        GL11.glVertex2f(cx + halfSize, cy - halfSize);
        GL11.glVertex2f(cx - halfSize, cy + halfSize);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void drawGearIcon(float cx, float cy, float outerRadius, int argb) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        color(argb);
        int teeth = 8;
        float innerR = outerRadius * 0.68f;
        float holeR = outerRadius * 0.32f;
        GL11.glBegin(GL11.GL_QUADS);
        for (int i = 0; i < teeth; i++) {
            double a0 = Math.toRadians(i * (360.0 / teeth) - 10.0);
            double a1 = Math.toRadians(i * (360.0 / teeth) + 10.0);
            GL11.glVertex2f((float) (cx + Math.cos(a0) * innerR), (float) (cy + Math.sin(a0) * innerR));
            GL11.glVertex2f((float) (cx + Math.cos(a0) * outerRadius), (float) (cy + Math.sin(a0) * outerRadius));
            GL11.glVertex2f((float) (cx + Math.cos(a1) * outerRadius), (float) (cy + Math.sin(a1) * outerRadius));
            GL11.glVertex2f((float) (cx + Math.cos(a1) * innerR), (float) (cy + Math.sin(a1) * innerR));
        }
        GL11.glEnd();
        drawArc(cx, cy, (innerR + holeR) * 0.5f, innerR - holeR, 0.0f, 360.0f, argb);
    }

    public static void drawStarIcon(float cx, float cy, float outerR, boolean filled, int argb) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        color(argb);
        float innerR = outerR * 0.44f;
        int points = 10;
        if (filled) {
            GL11.glBegin(GL11.GL_TRIANGLE_FAN);
            GL11.glVertex2f(cx, cy);
            for (int i = 0; i <= points; i++) {
                float r = (i % 2 == 0) ? outerR : innerR;
                double rad = Math.toRadians(-90.0 + i * 36.0);
                GL11.glVertex2f((float) (cx + Math.cos(rad) * r), (float) (cy + Math.sin(rad) * r));
            }
            GL11.glEnd();
        } else {
            GL11.glLineWidth(1.0f);
            GL11.glEnable(GL11.GL_LINE_SMOOTH);
            GL11.glBegin(GL11.GL_LINE_LOOP);
            for (int i = 0; i < points; i++) {
                float r = (i % 2 == 0) ? outerR : innerR;
                double rad = Math.toRadians(-90.0 + i * 36.0);
                GL11.glVertex2f((float) (cx + Math.cos(rad) * r), (float) (cy + Math.sin(rad) * r));
            }
            GL11.glEnd();
            GL11.glDisable(GL11.GL_LINE_SMOOTH);
        }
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
        drawArc(cx, cy, radius, 1.0f, -60.0f, 290.0f, argb);
        double tipRad = Math.toRadians(-60.0);
        float tx = cx + (float) Math.cos(tipRad) * radius;
        float ty = cy + (float) Math.sin(tipRad) * radius;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glLineWidth(1.0f);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        color(argb);
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex2f(tx, ty);
        GL11.glVertex2f(tx - radius * 0.85f, ty - radius * 0.25f);
        GL11.glVertex2f(tx, ty);
        GL11.glVertex2f(tx - radius * 0.1f, ty - radius * 0.9f);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void drawModuleBadgeIcon(float cx, float cy, float radius, int argb) {
        drawArc(cx, cy, radius * 0.78f, 1.4f, -150.0f, 300.0f, argb);
        drawRect(cx - 1.2f, cy - 1.2f, 2.4f, 2.4f, argb);
    }

    public static void enableScissor(float x, float y, float w, float h, int scaledW, int scaledH, int displayW, int displayH) {
        if (scaledW <= 0 || scaledH <= 0 || displayW <= 0 || displayH <= 0) {
            return;
        }
        float sx = displayW / (float) scaledW;
        float sy = displayH / (float) scaledH;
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
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, 8, 8, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, rgba);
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
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        for (int i = 0; i < pixels.length; i++) {
            int p = pixels[i];
            buf.put((byte) ((p >>> 16) & 0xFF));
            buf.put((byte) ((p >>> 8) & 0xFF));
            buf.put((byte) (p & 0xFF));
            buf.put((byte) ((p >>> 24) & 0xFF));
        }
        buf.flip();
        int tex = GL11.glGenTextures();
        int filter = linear ? GL11.GL_LINEAR : GL11.GL_NEAREST;
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
        return tex;
    }
}