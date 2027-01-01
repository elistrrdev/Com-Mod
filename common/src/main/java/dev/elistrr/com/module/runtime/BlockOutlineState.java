package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.opengl.GL11;

import java.awt.Color;

public final class BlockOutlineState {
    private static boolean rainbow = false;
    private static boolean blend = false;
    private static boolean blendAlpha = false;
    private static boolean colorSet = false;
    private static int startColor = 0;
    private static int endColor = 0;
    private static long paintMs = 0L;

    private BlockOutlineState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("block_outline");
    }

    public static ModuleConfigs.BlockOutlineConfig cfg() {
        return ComRuntime.getModuleConfigs().blockOutline;
    }

    private static void paint(String mode, String startHex, String endHex, boolean interpAlpha) {
        rainbow = "Rainbow".equalsIgnoreCase(mode);
        blend = "Blend".equalsIgnoreCase(mode);
        startColor = HudRenderer.parseArgb(startHex, 0x66000000);
        endColor = HudRenderer.parseArgb(endHex, startColor);
        blendAlpha = interpAlpha;
        paintMs = System.currentTimeMillis();
        colorSet = false;
    }

    private static void color(int phaseOffsetMs) {
        if (rainbow || blend) {
            glColor(resolveColor(phaseOffsetMs));
        } else if (!colorSet) {
            colorSet = true;
            glColor(startColor);
        }
    }

    private static int resolveColor(int phaseOffsetMs) {
        int c1 = startColor;
        if (rainbow) {
            int a = (c1 >>> 24) & 0xFF;
            if (a == 0) a = 180;
            float hue = ((paintMs + phaseOffsetMs) % 4000L) / 4000.0f;
            return (a << 24) | Color.HSBtoRGB(hue, 0.9f, 1.0f) & 0x00FFFFFF;
        }
        int c2 = endColor;
        float raw = ((paintMs + phaseOffsetMs) % 3000L) / 3000.0f;
        float t = (float) (0.5 - 0.5 * Math.cos(raw * Math.PI * 2.0));
        int a1 = (c1 >>> 24) & 0xFF;
        int a2 = (c2 >>> 24) & 0xFF;
        int a = blendAlpha ? Math.round(a1 + (a2 - a1) * t) : a1;
        int r = Math.round(((c1 >>> 16) & 0xFF) + (((c2 >>> 16) & 0xFF) - ((c1 >>> 16) & 0xFF)) * t);
        int g = Math.round(((c1 >>> 8) & 0xFF) + (((c2 >>> 8) & 0xFF) - ((c1 >>> 8) & 0xFF)) * t);
        int b = Math.round((c1 & 0xFF) + ((c2 & 0xFF) - (c1 & 0xFF)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static void glColor(int argb) {
        GL11.glColor4f(
            ((argb >>> 16) & 0xFF) / 255.0f,
            ((argb >>> 8) & 0xFF) / 255.0f,
            (argb & 0xFF) / 255.0f,
            ((argb >>> 24) & 0xFF) / 255.0f
        );
    }

    public static void render(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int sideHit) {
        ModuleConfigs.BlockOutlineConfig c = cfg();
        double pad = 0.0020000000949949026;
        double x1 = minX - pad;
        double y1 = minY - pad;
        double z1 = minZ - pad;
        double x2 = maxX + pad;
        double y2 = maxY + pad;
        double z2 = maxZ + pad;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT);
        try {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glDepthMask(false);

            if (c.blockOverlay) {
                boolean inverted = "Inverted".equalsIgnoreCase(c.overlayMode);
                boolean darken = "Darken".equalsIgnoreCase(c.overlayMode);
                GL11.glDisable(GL11.GL_CULL_FACE);
                if (inverted) {
                    GL11.glBlendFunc(GL11.GL_ONE_MINUS_DST_COLOR, GL11.GL_ZERO);
                    GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                } else if (darken) {
                    GL11.glBlendFunc(GL11.GL_DST_COLOR, GL11.GL_ZERO);
                    GL11.glColor4f(0.45f, 0.45f, 0.45f, 1.0f);
                } else {
                    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                }
                int speed = Math.max(1, c.overlayTraversalSpeed);
                boolean trav = c.overlayTraversal && ("Rainbow".equalsIgnoreCase(c.overlayMode) || "Blend".equalsIgnoreCase(c.overlayMode));
                int step = trav ? (220 * speed) : 0;
                paint(c.overlayMode, c.overlayColor, c.overlayColorEnd, c.overlayInterpolateAlpha);
                drawFaces(x1, y1, z1, x2, y2, z2, c.side ? sideHit : -1, inverted || darken, step);
            }

            if (c.blockOutline) {
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                GL11.glLineWidth(Math.max(0.5f, c.outlineWidth));
                int speed = Math.max(1, c.outlineTraversalSpeed);
                boolean trav = c.outlineTraversal && ("Rainbow".equalsIgnoreCase(c.outlineMode) || "Blend".equalsIgnoreCase(c.outlineMode));
                int step = trav ? (180 * speed) : 0;
                paint(c.outlineMode, c.outlineColor, c.outlineColorEnd, c.outlineInterpolateAlpha);
                drawOutlineEdges(x1, y1, z1, x2, y2, z2, c.side ? sideHit : -1, step);
            }
        } finally {
            GL11.glPopAttrib();
        }
    }

    private static void drawFaces(double x1, double y1, double z1, double x2, double y2, double z2, int side,
                                  boolean flatColor, int step) {
        GL11.glBegin(GL11.GL_QUADS);
        if (side < 0 || side == 0) emitQuad(flatColor, 0, step, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        if (side < 0 || side == 1) emitQuad(flatColor, step, step, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
        if (side < 0 || side == 2) emitQuad(flatColor, step * 2, step, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1);
        if (side < 0 || side == 3) emitQuad(flatColor, step * 3, step, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        if (side < 0 || side == 4) emitQuad(flatColor, step * 4, step, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        if (side < 0 || side == 5) emitQuad(flatColor, step * 5, step, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2);
        GL11.glEnd();
    }

    private static void emitQuad(boolean flat, int baseOff, int step,
                                 double x1, double y1, double z1, double x2, double y2, double z2,
                                 double x3, double y3, double z3, double x4, double y4, double z4) {
        if (!flat) color(baseOff);
        GL11.glVertex3d(x1, y1, z1);
        if (!flat && step > 0) color(baseOff + step / 2);
        GL11.glVertex3d(x2, y2, z2);
        if (!flat && step > 0) color(baseOff + step);
        GL11.glVertex3d(x3, y3, z3);
        if (!flat && step > 0) color(baseOff + step / 2);
        GL11.glVertex3d(x4, y4, z4);
    }

    private static void drawOutlineEdges(double x1, double y1, double z1, double x2, double y2, double z2, int side,
                                         int step) {
        GL11.glBegin(GL11.GL_LINES);
        if (side == 0) {
            emitLoop(step, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        } else if (side == 1) {
            emitLoop(step, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2);
        } else if (side == 2) {
            emitLoop(step, x1, y1, z1, x2, y1, z1, x2, y2, z1, x1, y2, z1);
        } else if (side == 3) {
            emitLoop(step, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        } else if (side == 4) {
            emitLoop(step, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        } else if (side == 5) {
            emitLoop(step, x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1);
        } else {
            emitEdge(0, step, x1, y1, z1, x2, y1, z1);
            emitEdge(step, step, x2, y1, z1, x2, y1, z2);
            emitEdge(step * 2, step, x2, y1, z2, x1, y1, z2);
            emitEdge(step * 3, step, x1, y1, z2, x1, y1, z1);
            emitEdge(step, step, x1, y2, z1, x2, y2, z1);
            emitEdge(step * 2, step, x2, y2, z1, x2, y2, z2);
            emitEdge(step * 3, step, x2, y2, z2, x1, y2, z2);
            emitEdge(step * 4, step, x1, y2, z2, x1, y2, z1);
            emitEdge(0, step, x1, y1, z1, x1, y2, z1);
            emitEdge(step, step, x2, y1, z1, x2, y2, z1);
            emitEdge(step * 2, step, x2, y1, z2, x2, y2, z2);
            emitEdge(step * 3, step, x1, y1, z2, x1, y2, z2);
        }
        GL11.glEnd();
    }

    private static void emitLoop(int step,
                                 double x1, double y1, double z1, double x2, double y2, double z2,
                                 double x3, double y3, double z3, double x4, double y4, double z4) {
        emitEdge(0, step, x1, y1, z1, x2, y2, z2);
        emitEdge(step, step, x2, y2, z2, x3, y3, z3);
        emitEdge(step * 2, step, x3, y3, z3, x4, y4, z4);
        emitEdge(step * 3, step, x4, y4, z4, x1, y1, z1);
    }

    private static void emitEdge(int off, int step,
                                 double x1, double y1, double z1, double x2, double y2, double z2) {
        color(off);
        GL11.glVertex3d(x1, y1, z1);
        color(off + step);
        GL11.glVertex3d(x2, y2, z2);
    }
}