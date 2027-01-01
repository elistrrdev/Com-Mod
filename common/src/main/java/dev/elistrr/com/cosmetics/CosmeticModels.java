package dev.elistrr.com.cosmetics;

import dev.elistrr.com.ComDebug;
import org.lwjgl.opengl.GL11;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

final class CosmeticModels {
    private static final float WING_LENGTH = 56.0f;
    static final float WING_SCALE = 0.15f;
    static final float WING_TEX_H = 112.0f;
    static final float WING_GAP = 8.0f;
    private static final float WING_SHEET_W = 240.0f;
    private static final float WING_SHEET_H = WING_TEX_H + WING_GAP;
    private static final Map<Cosmetics.Item, Integer> HATS = new HashMap<Cosmetics.Item, Integer>();
    private static int cape = 0;
    private static int innerWing = 0;
    private static int outerWing = 0;

    private CosmeticModels() {
    }

    static void drawCape() {
        if (cape == 0) {
            cape = begin();
            box(-5.0f, 0.0f, -1.0f, 10.0f, 16.0f, 1.0f, 0.0f, 0.0f, 22.0f, 17.0f, 0.0f);
            end();
        }
        GL11.glCallList(cape);
    }

    static void drawWings(float size, float fold, float tip, float back) {
        if (outerWing == 0) {
            innerWing = begin();
            box(-WING_LENGTH, -4.0f, -4.0f, WING_LENGTH, 8.0f, 8.0f, 112.0f, 0.0f, WING_SHEET_W, WING_SHEET_H, 0.0f);
            membrane(0.0f);
            end();
            outerWing = begin();
            box(-WING_LENGTH, -2.0f, -2.0f, WING_LENGTH, 4.0f, 4.0f, 112.0f, 48.0f, WING_SHEET_W, WING_SHEET_H, 0.0f);
            membrane(WING_TEX_H * 0.5f + WING_GAP);
            end();
        }
        GL11.glDepthMask(true);
        GL11.glAlphaFunc(GL11.GL_GEQUAL, 0.9f);
        wingPair(size * WING_SCALE, fold, tip, back);
        GL11.glDepthMask(false);
        GL11.glAlphaFunc(GL11.GL_LESS, 0.9f);
        wingPair(size * WING_SCALE, fold, tip, back);
        GL11.glDepthMask(true);
    }

    private static void wingPair(float scale, float fold, float tip, float back) {
        for (int side = -1; side <= 1; side += 2) {
            GL11.glPushMatrix();
            GL11.glScalef(side, 1.0f, 1.0f);
            GL11.glTranslatef(-1.0f, 2.5f, 1.9f + scale * 4.0f + back);
            GL11.glScalef(scale, scale, scale);
            GL11.glRotatef(16.0f, 0.0f, 0.0f, 1.0f);
            GL11.glRotatef(24.0f + fold, 0.0f, 1.0f, 0.0f);
            GL11.glRotatef(-78.0f, 1.0f, 0.0f, 0.0f);
            GL11.glCallList(innerWing);
            GL11.glTranslatef(-WING_LENGTH, 0.0f, 0.0f);
            GL11.glRotatef(-26.0f + tip, 0.0f, 0.0f, 1.0f);
            GL11.glCallList(outerWing);
            GL11.glPopMatrix();
        }
    }

    static void drawHat(Cosmetics.Item item) {
        Integer list = HATS.get(item);
        if (list == null) {
            list = Integer.valueOf(loadHat(item));
            HATS.put(item, list);
        }
        if (list.intValue() > 0) {
            GL11.glCallList(list.intValue());
        }
    }

    static void release(Cosmetics.Item item) {
        Integer list = HATS.remove(item);
        if (list != null && list.intValue() > 0) {
            GL11.glDeleteLists(list.intValue(), 1);
        }
    }

    private static int loadHat(Cosmetics.Item item) {
        float[] v;
        try (InputStream in = CosmeticModels.class.getResourceAsStream(item.path() + ".bin");
             DataInputStream data = new DataInputStream(new BufferedInputStream(in))) {
            v = new float[data.readInt() * 20];
            for (int i = 0; i < v.length; i++) {
                v[i] = data.readFloat();
            }
        } catch (Throwable ex) {
            ComDebug.log("hat " + item.id + " could not be loaded: " + ex);
            return -1;
        }
        int list = begin();
        for (int i = 0; i < v.length; i += 20) {
            float ax = v[i + 5] - v[i];
            float ay = v[i + 6] - v[i + 1];
            float az = v[i + 7] - v[i + 2];
            float bx = v[i + 10] - v[i + 5];
            float by = v[i + 11] - v[i + 6];
            float bz = v[i + 12] - v[i + 7];
            float nx = ay * bz - az * by;
            float ny = az * bx - ax * bz;
            float nz = ax * by - ay * bx;
            float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            GL11.glNormal3f(nx / length, ny / length, nz / length);
            for (int k = i; k < i + 20; k += 5) {
                GL11.glTexCoord2f(v[k + 3], v[k + 4]);
                GL11.glVertex3f(v[k], v[k + 1], v[k + 2]);
            }
        }
        end();
        return list;
    }

    private static int begin() {
        int list = GL11.glGenLists(1);
        GL11.glNewList(list, GL11.GL_COMPILE);
        GL11.glBegin(GL11.GL_QUADS);
        return list;
    }

    private static void end() {
        GL11.glEnd();
        GL11.glEndList();
    }

    private static void membrane(float v) {
        GL11.glNormal3f(0.0f, -1.0f, 0.0f);
        corner(-WING_LENGTH, 0.0f, 58.0f, 0.0f, v / WING_SHEET_H);
        corner(0.0f, 0.0f, 58.0f, 56.0f / WING_SHEET_W, v / WING_SHEET_H);
        corner(0.0f, 0.0f, 2.0f, 56.0f / WING_SHEET_W, (v + 56.0f) / WING_SHEET_H);
        corner(-WING_LENGTH, 0.0f, 2.0f, 0.0f, (v + 56.0f) / WING_SHEET_H);
    }

    static void box(float x, float y, float z, float w, float h, float d, float u, float v, float texW, float texH, float grow) {
        float x0 = x - grow;
        float y0 = y - grow;
        float z0 = z - grow;
        float x1 = x + w + grow;
        float y1 = y + h + grow;
        float z1 = z + d + grow;
        float u0 = u / texW;
        float u1 = (u + d) / texW;
        float u2 = (u + d + w) / texW;
        float u3 = (u + d * 2.0f + w) / texW;
        float u4 = (u + d * 2.0f + w * 2.0f) / texW;
        float uTop = (u + d + w * 2.0f) / texW;
        float v0 = v / texH;
        float v1 = (v + d) / texH;
        float v2 = (v + d + h) / texH;
        GL11.glNormal3f(-1.0f, 0.0f, 0.0f);
        side(x0, z1, x0, z0, y0, y1, u0, u1, v1, v2);
        GL11.glNormal3f(0.0f, 0.0f, -1.0f);
        side(x0, z0, x1, z0, y0, y1, u1, u2, v1, v2);
        GL11.glNormal3f(1.0f, 0.0f, 0.0f);
        side(x1, z0, x1, z1, y0, y1, u2, u3, v1, v2);
        GL11.glNormal3f(0.0f, 0.0f, 1.0f);
        side(x1, z1, x0, z1, y0, y1, u3, u4, v1, v2);
        GL11.glNormal3f(0.0f, -1.0f, 0.0f);
        corner(x0, y0, z1, u1, v0);
        corner(x0, y0, z0, u1, v1);
        corner(x1, y0, z0, u2, v1);
        corner(x1, y0, z1, u2, v0);
        GL11.glNormal3f(0.0f, 1.0f, 0.0f);
        corner(x0, y1, z0, u2, v0);
        corner(x0, y1, z1, u2, v1);
        corner(x1, y1, z1, uTop, v1);
        corner(x1, y1, z0, uTop, v0);
    }

    private static void side(float xa, float za, float xb, float zb, float y0, float y1, float u0, float u1, float v0, float v1) {
        corner(xa, y0, za, u0, v0);
        corner(xa, y1, za, u0, v1);
        corner(xb, y1, zb, u1, v1);
        corner(xb, y0, zb, u1, v0);
    }

    private static void corner(float x, float y, float z, float u, float v) {
        GL11.glTexCoord2f(u, v);
        GL11.glVertex3f(x, y, z);
    }
}