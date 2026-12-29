package dev.elistrr.com.render;

import dev.elistrr.com.ComDebug;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;

public final class SharpText {
    public interface Font {
        void draw(String text, float x, float y, int color, boolean shadow) throws Exception;
    }

    private static final int MAX_SIZE = 4096;
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);
    private static final IntBuffer VIEWPORT = BufferUtils.createIntBuffer(16);
    private static int fbo = 0;
    private static int texture = 0;
    private static int texW = 0;
    private static int texH = 0;
    private static boolean broken = false;

    private final List<Line> lines = new ArrayList<Line>();

    public void add(String text, float x, float y, int color, boolean shadow) {
        lines.add(new Line(text, x, y, color, shadow));
    }

    public static float snapOrigin() {
        float px = 1.0f;
        for (int axis = 0; axis < 2; axis++) {
            float projection = matrix(GL11.GL_PROJECTION_MATRIX, axis * 5);
            float projectionShift = matrix(GL11.GL_PROJECTION_MATRIX, 12 + axis);
            float scale = matrix(GL11.GL_MODELVIEW_MATRIX, axis * 5);
            float shift = matrix(GL11.GL_MODELVIEW_MATRIX, 12 + axis);
            GL11.glGetInteger(GL11.GL_VIEWPORT, VIEWPORT);
            float half = VIEWPORT.get(2 + axis) * 0.5f;
            float unit = projection * scale * half;
            if (unit == 0.0f) {
                continue;
            }
            float at = (shift * projection + projectionShift + 1.0f) * half;
            float fix = (Math.round(at) - at) / unit;
            GL11.glTranslatef(axis == 0 ? fix : 0.0f, axis == 1 ? fix : 0.0f, 0.0f);
            if (axis == 0) {
                px = Math.abs(unit);
            }
        }
        return px;
    }

    public void draw(Font font, float w, float h, float px) throws Exception {
        if (lines.isEmpty()) {
            return;
        }
        float ratio = VanillaFont.fit(1.0f, px);
        float textPx = ratio * px;
        if (broken || Math.abs(textPx - Math.round(textPx)) < 0.02f) {
            drawCrisp(font, ratio, px);
            return;
        }
        int detail = Math.max(1, Math.round(px * 2.0f));
        int tw = (int) Math.ceil(w + 2.0f) * detail;
        int th = (int) Math.ceil(h + 2.0f) * detail;
        while (detail > 1 && (tw > MAX_SIZE || th > MAX_SIZE)) {
            detail--;
            tw = (int) Math.ceil(w + 2.0f) * detail;
            th = (int) Math.ceil(h + 2.0f) * detail;
        }
        if (tw > MAX_SIZE || th > MAX_SIZE || !drawToTexture(font, tw, th, detail)) {
            drawLines(font);
            return;
        }
        drawTexture(tw / (float) detail, th / (float) detail, tw / (float) texW, th / (float) texH);
    }

    private void drawCrisp(Font font, float ratio, float px) throws Exception {
        for (Line line : lines) {
            GL11.glPushMatrix();
            try {
                GL11.glTranslatef(Math.round(line.x * px) / px, Math.round((line.y + (1.0f - ratio) * 4.0f) * px) / px, 0.0f);
                GL11.glScalef(ratio, ratio, 1.0f);
                font.draw(line.text, 0.0f, 0.0f, line.color, line.shadow);
            } finally {
                GL11.glPopMatrix();
            }
        }
    }

    private void drawLines(Font font) throws Exception {
        for (Line line : lines) {
            font.draw(line.text, line.x, line.y, line.color, line.shadow);
        }
    }

    private boolean drawToTexture(Font font, int tw, int th, int detail) throws Exception {
        int previousFbo;
        try {
            previousFbo = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
            if (!prepare(tw, th, previousFbo)) {
                return false;
            }
        } catch (Throwable ex) {
            broken = true;
            ComDebug.log("sharp text unavailable: " + ex);
            return false;
        }
        GL11.glGetInteger(GL11.GL_VIEWPORT, VIEWPORT);
        int vx = VIEWPORT.get(0);
        int vy = VIEWPORT.get(1);
        int vw = VIEWPORT.get(2);
        int vh = VIEWPORT.get(3);
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo);
            GL11.glViewport(0, 0, tw, th);
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
            GL11.glColorMask(true, true, true, true);
            GL11.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
            GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glLoadIdentity();
            GL11.glOrtho(-1.0, tw / (double) detail - 1.0, th / (double) detail - 1.0, -1.0, -1000.0, 3000.0);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glLoadIdentity();
            GL11.glEnable(GL11.GL_BLEND);
            GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
            drawLines(font);
        } finally {
            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glPopMatrix();
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, previousFbo);
            GL11.glPopAttrib();
            GL11.glViewport(vx, vy, vw, vh);
        }
        return true;
    }

    private static void drawTexture(float w, float h, float u, float v) {
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0f, v);
        GL11.glVertex2f(-1.0f, -1.0f);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(-1.0f, h - 1.0f);
        GL11.glTexCoord2f(u, 0.0f);
        GL11.glVertex2f(w - 1.0f, h - 1.0f);
        GL11.glTexCoord2f(u, v);
        GL11.glVertex2f(w - 1.0f, -1.0f);
        GL11.glEnd();
        GL11.glPopAttrib();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, previousTexture);
    }

    private static boolean prepare(int tw, int th, int previousFbo) {
        if (fbo > 0 && tw <= texW && th <= texH) {
            return true;
        }
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        if (fbo <= 0) {
            fbo = GL30.glGenFramebuffers();
            texture = GL11.glGenTextures();
        }
        texW = Math.min(MAX_SIZE, Math.max(texW, (tw + 255) / 256 * 256));
        texH = Math.min(MAX_SIZE, Math.max(texH, (th + 255) / 256 * 256));
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, texW, texH, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, texture, 0);
        boolean complete = GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER) == GL30.GL_FRAMEBUFFER_COMPLETE;
        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, previousFbo);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, previousTexture);
        if (!complete) {
            broken = true;
            ComDebug.log("sharp text unavailable: framebuffer incomplete");
        }
        return complete;
    }

    private static float matrix(int which, int index) {
        GL11.glGetFloat(which, MATRIX);
        return MATRIX.get(index);
    }

    private static final class Line {
        final String text;
        final float x;
        final float y;
        final int color;
        final boolean shadow;

        Line(String text, float x, float y, int color, boolean shadow) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.color = color;
            this.shadow = shadow;
        }
    }
}