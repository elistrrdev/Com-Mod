package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import org.lwjgl.opengl.GL11;

import java.awt.Color;

public final class ComColorPicker {
    private static final float POP_W = 132.0f;
    private static final float POP_H = 128.0f;
    private static final float PAD = 7.0f;
    private static final float SV_S = 82.0f;
    private static final float HUE_W = 10.0f;
    private static final float ALPHA_H = 8.0f;

    public interface Callback {
        void onColorChanged(String hexArgb);
    }

    private static boolean open = false;
    private static String ownerId = null;
    private static Callback callback = null;
    private static float anchorX = 0.0f;
    private static float anchorY = 0.0f;
    private static float hue = 0.0f;
    private static float sat = 1.0f;
    private static float val = 1.0f;
    private static float alpha = 1.0f;
    private static int dragMode = 0;

    private ComColorPicker() {
    }

    public static boolean isOpen() {
        return open;
    }

    public static String getOwnerId() {
        return ownerId;
    }

    public static void close() {
        open = false;
        ownerId = null;
        callback = null;
        dragMode = 0;
    }

    public static void open(String id, String hexArgb, float x, float y, Callback cb) {
        if (open && id != null && id.equals(ownerId)) {
            close();
            return;
        }
        ownerId = id;
        callback = cb;
        anchorX = x;
        anchorY = y;
        setFromHex(hexArgb);
        dragMode = 0;
        open = true;
    }

    public static void setFromHex(String hexArgb) {
        int argb = dev.elistrr.com.module.runtime.HudRenderer.parseArgb(hexArgb, 0xFFFFFFFF);
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        float[] hsb = Color.RGBtoHSB(r, g, b, null);
        hue = hsb[0];
        sat = hsb[1];
        val = hsb[2];
        alpha = a / 255.0f;
    }

    public static String toHex() {
        int rgb = Color.HSBtoRGB(hue, sat, val) & 0x00FFFFFF;
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0f)));
        return String.format("#%02x%06x", Integer.valueOf(a), Integer.valueOf(rgb));
    }

    private static float popX(float viewW) {
        float x = anchorX;
        if (x + POP_W > viewW - 8.0f) x = viewW - POP_W - 8.0f;
        return Math.max(8.0f, x);
    }

    private static float popY(float viewH) {
        float y = anchorY;
        if (y + POP_H > viewH - 8.0f) y = anchorY - POP_H - 18.0f;
        return Math.max(8.0f, y);
    }

    public static void render(float viewW, float viewH, int mx, int my) {
        if (!open) {
            return;
        }
        if (dragMode != 0) {
            applyDrag(viewW, viewH, mx, my);
        }
        float x = popX(viewW);
        float y = popY(viewH);

        ComGL.drawRoundedRect(x, y, POP_W, POP_H, 5.0f, 0xF51A1E24);
        ComGL.drawRoundedOutline(x, y, POP_W, POP_H, 5.0f, 0.9f, 0x60FFFFFF);

        float svX = x + PAD;
        float svY = y + PAD;
        int hueRgb = Color.HSBtoRGB(hue, 1.0f, 1.0f) | 0xFF000000;
        drawSvQuad(svX, svY, SV_S, SV_S, hueRgb);
        ComGL.drawRoundedOutline(svX, svY, SV_S, SV_S, 0.0f, 0.6f, 0x55FFFFFF);

        float svDotX = svX + sat * SV_S;
        float svDotY = svY + (1.0f - val) * SV_S;
        ComGL.drawRoundedOutline(svDotX - 3.0f, svDotY - 3.0f, 6.0f, 6.0f, 3.0f, 1.1f, 0xFFFFFFFF);
        ComGL.drawRoundedOutline(svDotX - 2.0f, svDotY - 2.0f, 4.0f, 4.0f, 2.0f, 0.6f, 0xAA000000);

        float hueX = svX + SV_S + 8.0f;
        float hueY = svY;
        float hueBarW = HUE_W;
        int steps = 6;
        float segH = SV_S / steps;
        for (int i = 0; i < steps; i++) {
            int c0 = Color.HSBtoRGB(i / (float) steps, 1.0f, 1.0f) | 0xFF000000;
            int c1 = Color.HSBtoRGB((i + 1) / (float) steps, 1.0f, 1.0f) | 0xFF000000;
            drawVGrad(hueX, hueY + i * segH, hueBarW, segH + 0.5f, c0, c1);
        }
        ComGL.drawRoundedOutline(hueX, hueY, hueBarW, SV_S, 0.0f, 0.6f, 0x55FFFFFF);
        float hy = hueY + hue * SV_S;
        ComGL.drawRect(hueX - 1.5f, hy - 1.2f, hueBarW + 3.0f, 2.4f, 0xFFFFFFFF);

        float alphaX = svX;
        float alphaY = svY + SV_S + 7.0f;
        float alphaW = POP_W - PAD * 2.0f;
        drawChecker(alphaX, alphaY, alphaW, ALPHA_H, 4.0f);
        int solidRgb = Color.HSBtoRGB(hue, sat, val) & 0x00FFFFFF;
        drawHGrad(alphaX, alphaY, alphaW, ALPHA_H, solidRgb, 0xFF000000 | solidRgb);
        ComGL.drawRoundedOutline(alphaX, alphaY, alphaW, ALPHA_H, 0.0f, 0.6f, 0x55FFFFFF);
        float ax = alphaX + alpha * alphaW;
        ComGL.drawRect(ax - 1.2f, alphaY - 1.2f, 2.4f, ALPHA_H + 2.4f, 0xFFFFFFFF);

        float footY = alphaY + ALPHA_H + 6.0f;
        drawChecker(svX, footY, 18.0f, 12.0f, 3.0f);
        int previewArgb = (Math.round(alpha * 255.0f) << 24) | solidRgb;
        ComGL.drawRect(svX, footY, 18.0f, 12.0f, previewArgb);
        ComGL.drawRoundedOutline(svX, footY, 18.0f, 12.0f, 0.0f, 0.6f, 0x60FFFFFF);

        ComFont.medium().drawString(toHex(), svX + 24.0f, footY + 2.2f, 6.4f, 0xFFE6EAF0);
        boolean hoverDone = hit(mx, my, x + POP_W - PAD - 28.0f, footY, 28.0f, 12.0f);
        ComGL.drawRoundedRect(x + POP_W - PAD - 28.0f, footY, 28.0f, 12.0f, 2.5f, hoverDone ? ComConstants.COLOR_ACCENT : 0xFF343A44);
        ComFont.semibold().drawCenteredString("OK", x + POP_W - PAD - 14.0f, footY + 2.5f, 6.0f, 0xFFFFFFFF);
    }

    public static boolean mouseClicked(float viewW, float viewH, int mx, int my, int button) {
        if (!open || button != 0) {
            return false;
        }
        float x = popX(viewW);
        float y = popY(viewH);
        if (!hit(mx, my, x, y, POP_W, POP_H)) {
            close();
            return false;
        }
        float svX = x + PAD;
        float svY = y + PAD;
        if (hit(mx, my, svX, svY, SV_S, SV_S)) {
            dragMode = 1;
            applyDrag(viewW, viewH, mx, my);
            return true;
        }
        float hueX = svX + SV_S + 8.0f;
        if (hit(mx, my, hueX - 2.0f, svY, HUE_W + 4.0f, SV_S)) {
            dragMode = 2;
            applyDrag(viewW, viewH, mx, my);
            return true;
        }
        float alphaY = svY + SV_S + 7.0f;
        float alphaW = POP_W - PAD * 2.0f;
        if (hit(mx, my, svX, alphaY - 2.0f, alphaW, ALPHA_H + 4.0f)) {
            dragMode = 3;
            applyDrag(viewW, viewH, mx, my);
            return true;
        }
        float footY = alphaY + ALPHA_H + 6.0f;
        if (hit(mx, my, x + POP_W - PAD - 28.0f, footY, 28.0f, 12.0f)) {
            emit();
            close();
            return true;
        }
        return true;
    }

    public static void mouseReleased() {
        dragMode = 0;
    }

    private static void applyDrag(float viewW, float viewH, int mx, int my) {
        float x = popX(viewW);
        float y = popY(viewH);
        float svX = x + PAD;
        float svY = y + PAD;
        if (dragMode == 1) {
            sat = clamp((mx - svX) / SV_S, 0.0f, 1.0f);
            val = 1.0f - clamp((my - svY) / SV_S, 0.0f, 1.0f);
            emit();
        } else if (dragMode == 2) {
            hue = clamp((my - svY) / SV_S, 0.0f, 1.0f);
            emit();
        } else if (dragMode == 3) {
            float alphaW = POP_W - PAD * 2.0f;
            alpha = clamp((mx - svX) / alphaW, 0.0f, 1.0f);
            emit();
        }
    }

    private static void emit() {
        if (callback != null) {
            callback.onColorChanged(toHex());
        }
    }

    private static void drawSvQuad(float x, float y, float w, float h, int hueCol) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glBegin(GL11.GL_QUADS);
        ComGL.color(0xFFFFFFFF);
        GL11.glVertex2f(x, y);
        ComGL.color(0xFFFFFFFF);
        GL11.glVertex2f(x, y + h);
        ComGL.color(hueCol);
        GL11.glVertex2f(x + w, y + h);
        ComGL.color(hueCol);
        GL11.glVertex2f(x + w, y);
        GL11.glEnd();
        GL11.glBegin(GL11.GL_QUADS);
        ComGL.color(0x00000000);
        GL11.glVertex2f(x, y);
        ComGL.color(0xFF000000);
        GL11.glVertex2f(x, y + h);
        ComGL.color(0xFF000000);
        GL11.glVertex2f(x + w, y + h);
        ComGL.color(0x00000000);
        GL11.glVertex2f(x + w, y);
        GL11.glEnd();
    }

    private static void drawVGrad(float x, float y, float w, float h, int topCol, int botCol) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glBegin(GL11.GL_QUADS);
        ComGL.color(topCol);
        GL11.glVertex2f(x, y);
        ComGL.color(botCol);
        GL11.glVertex2f(x, y + h);
        ComGL.color(botCol);
        GL11.glVertex2f(x + w, y + h);
        ComGL.color(topCol);
        GL11.glVertex2f(x + w, y);
        GL11.glEnd();
    }

    private static void drawHGrad(float x, float y, float w, float h, int leftCol, int rightCol) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glBegin(GL11.GL_QUADS);
        ComGL.color(leftCol);
        GL11.glVertex2f(x, y);
        ComGL.color(leftCol);
        GL11.glVertex2f(x, y + h);
        ComGL.color(rightCol);
        GL11.glVertex2f(x + w, y + h);
        ComGL.color(rightCol);
        GL11.glVertex2f(x + w, y);
        GL11.glEnd();
    }

    private static void drawChecker(float x, float y, float w, float h, float cell) {
        for (float cy = 0; cy < h; cy += cell) {
            for (float cx = 0; cx < w; cx += cell) {
                boolean dark = (((int) (cx / cell) + (int) (cy / cell)) & 1) == 1;
                float cw = Math.min(cell, w - cx);
                float ch = Math.min(cell, h - cy);
                ComGL.drawRect(x + cx, y + cy, cw, ch, dark ? 0xFF555B66 : 0xFF8C94A2);
            }
        }
    }

    private static boolean hit(int mx, int my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}