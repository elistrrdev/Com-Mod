package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.render.ClientAssets;
import dev.elistrr.com.render.ComGL;
import dev.elistrr.com.render.VanillaFont;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GLContext;

import java.util.List;

public final class WaypointRenderer {
    private static final double BEAM_GONE = 6.0;
    private static final double BEAM_FULL = 24.0;
    private static final double LABEL_GONE = 4.0;
    private static final double LABEL_FULL = 14.0;
    private static final double BLOCK_FULL = 130.0;
    private static final double BLOCK_GONE = 160.0;
    private static final double FADE_MS = 130.0;
    private static final String BEAM_TEXTURE = "assets/minecraft/textures/entity/beacon_beam.png";
    private static final double[][] CORNERS = {{-1, -1}, {-1, 1}, {1, 1}, {1, -1}, {-1, -1}};
    private static final long START = System.nanoTime();
    private static long lastFrame = 0L;
    private static Boolean depthClamp = null;

    private WaypointRenderer() {
    }

    public static float ramp(double value, double from, double to) {
        double t = Math.max(0.0, Math.min(1.0, (value - from) / (to - from)));
        return (float) (t * t * t * (t * (t * 6.0 - 15.0) + 10.0));
    }

    private static float approach(float shown, float target, float step) {
        float next = shown + (target - shown) * step;
        return Math.abs(target - next) < 0.004f ? target : next;
    }

    private static float nextStep() {
        long now = System.nanoTime();
        double ms = Math.max(0.0, Math.min(100.0, (now - lastFrame) / 1000000.0));
        lastFrame = now;
        return (float) (1.0 - Math.exp(-ms / FADE_MS));
    }

    public static void renderWorld(double viewerX, double viewerY, double viewerZ, float viewerYaw, float viewerPitch, int thirdPersonView) {
        if (!ComRuntime.isModuleEnabled("waypoints") || !WaypointManager.isDisplayVisible()) {
            return;
        }
        List<WaypointManager.Waypoint> list = WaypointManager.getRenderable();
        if (list.isEmpty()) {
            return;
        }
        ModuleConfigs.WaypointsConfig cfg = ComRuntime.getModuleConfigs().waypoints;
        double lookRadYaw = Math.toRadians(viewerYaw);
        double lookRadPitch = Math.toRadians(viewerPitch);
        double lookX = -Math.sin(lookRadYaw) * Math.cos(lookRadPitch);
        double lookY = -Math.sin(lookRadPitch);
        double lookZ = Math.cos(lookRadYaw) * Math.cos(lookRadPitch);
        float step = nextStep();

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        try {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_FOG);
            GL11.glDisable(GL11.GL_CULL_FACE);

            for (int i = 0; i < list.size(); i++) {
                WaypointManager.Waypoint wp = list.get(i);
                int rgb = HudRenderer.parseArgb(wp.color, 0xFF55AAFF);
                float r = ((rgb >>> 16) & 0xFF) / 255.0f;
                float g = ((rgb >>> 8) & 0xFF) / 255.0f;
                float b = (rgb & 0xFF) / 255.0f;

                double wx = wp.x + 0.5 - viewerX;
                double wy = wp.y - viewerY;
                double wz = wp.z + 0.5 - viewerZ;
                double dist = Math.sqrt(wx * wx + wy * wy + wz * wz);

                double flat = Math.sqrt(wx * wx + wz * wz);

                wp.beamShown = approach(wp.beamShown, cfg.beams && wp.showBeam ? ramp(flat, BEAM_GONE, BEAM_FULL) : 0.0f, step);
                if (wp.beamShown > 0.0f) {
                    drawBeam(wx, wy, wz, Math.max(0.001, flat), r, g, b, wp.beamShown);
                }

                wp.blockShown = approach(wp.blockShown, cfg.highlightBlock && wp.highlightBlock ? 1.0f - ramp(dist, BLOCK_FULL, BLOCK_GONE) : 0.0f, step);
                if (wp.blockShown > 0.0f) {
                    drawBlockHighlight(wp.x - viewerX, wp.y - viewerY, wp.z - viewerZ, r, g, b, cfg.blockHighlightLineWidth, wp.blockShown);
                }

                boolean label = wp.showText;
                if (label && cfg.onlyShowWhenLookingNear && dist > 1.0) {
                    label = (wx * lookX + (wy + 1.0) * lookY + wz * lookZ) / dist >= 0.94;
                }
                wp.labelShown = approach(wp.labelShown, label ? ramp(dist, LABEL_GONE, LABEL_FULL) : 0.0f, step);
                if (wp.labelShown > 0.0f) {
                    drawLabel(wp, wx, wy + 1.5, wz, dist, viewerYaw, viewerPitch, thirdPersonView, cfg, rgb, wp.labelShown);
                }
            }
        } finally {
            GL11.glDepthMask(true);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    private static void drawBeam(double x, double baseY, double z, double flat, float r, float g, float b, float fade) {
        double ticks = (System.nanoTime() - START) / 50000000.0;
        double wide = Math.max(1.0, flat / 100.0);
        double height = Math.max(256.0, flat * 2.0);
        double scroll = -(ticks * 0.2 % 1.0);
        int texture = ClientAssets.texture(BEAM_TEXTURE);
        boolean clamp = canClampDepth();
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glCullFace(GL11.GL_BACK);
        if (texture > 0) {
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
        } else {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
        }
        if (clamp) {
            GL11.glEnable(GL32.GL_DEPTH_CLAMP);
        }
        GL11.glPushMatrix();
        GL11.glTranslated(x, baseY, z);
        GL11.glPushMatrix();
        GL11.glRotated(ticks * 2.15 % 360.0, 0.0, 1.0, 0.0);
        GL11.glColor4f(r, g, b, fade);
        drawColumn(0.14 * wide, height, scroll, height * 2.5 / wide);
        GL11.glPopMatrix();
        GL11.glColor4f(r, g, b, 0.22f * fade);
        drawColumn(0.3 * wide, height, scroll, height / wide);
        GL11.glPopMatrix();
        if (clamp) {
            GL11.glDisable(GL32.GL_DEPTH_CLAMP);
        }
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDepthMask(true);
    }

    private static void drawColumn(double half, double height, double scroll, double repeats) {
        GL11.glBegin(GL11.GL_QUADS);
        for (int i = 0; i + 1 < CORNERS.length; i++) {
            double[] from = CORNERS[i];
            double[] to = CORNERS[i + 1];
            GL11.glTexCoord2d(0.0, scroll);
            GL11.glVertex3d(from[0] * half, 0.0, from[1] * half);
            GL11.glTexCoord2d(1.0, scroll);
            GL11.glVertex3d(to[0] * half, 0.0, to[1] * half);
            GL11.glTexCoord2d(1.0, scroll + repeats);
            GL11.glVertex3d(to[0] * half, height, to[1] * half);
            GL11.glTexCoord2d(0.0, scroll + repeats);
            GL11.glVertex3d(from[0] * half, height, from[1] * half);
        }
        GL11.glEnd();
    }

    private static boolean canClampDepth() {
        if (depthClamp == null) {
            ContextCapabilities caps = GLContext.getCapabilities();
            depthClamp = Boolean.valueOf(caps.OpenGL32 || caps.GL_ARB_depth_clamp);
        }
        return depthClamp.booleanValue();
    }

    private static void drawBlockHighlight(double x, double y, double z, float r, float g, float b, float lineW, float fade) {
        double pad = 0.004;
        double x0 = x - pad;
        double y0 = y - pad;
        double z0 = z - pad;
        double x1 = x + 1.0 + pad;
        double y1 = y + 1.0 + pad;
        double z1 = z + 1.0 + pad;

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);

        GL11.glColor4f(r, g, b, 0.16f * fade);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex3d(x0, y0, z0); GL11.glVertex3d(x1, y0, z0); GL11.glVertex3d(x1, y0, z1); GL11.glVertex3d(x0, y0, z1);
        GL11.glVertex3d(x0, y1, z0); GL11.glVertex3d(x0, y1, z1); GL11.glVertex3d(x1, y1, z1); GL11.glVertex3d(x1, y1, z0);
        GL11.glVertex3d(x0, y0, z0); GL11.glVertex3d(x0, y1, z0); GL11.glVertex3d(x1, y1, z0); GL11.glVertex3d(x1, y0, z0);
        GL11.glVertex3d(x0, y0, z1); GL11.glVertex3d(x1, y0, z1); GL11.glVertex3d(x1, y1, z1); GL11.glVertex3d(x0, y1, z1);
        GL11.glVertex3d(x0, y0, z0); GL11.glVertex3d(x0, y0, z1); GL11.glVertex3d(x0, y1, z1); GL11.glVertex3d(x0, y1, z0);
        GL11.glVertex3d(x1, y0, z0); GL11.glVertex3d(x1, y1, z0); GL11.glVertex3d(x1, y1, z1); GL11.glVertex3d(x1, y0, z1);
        GL11.glEnd();

        GL11.glLineWidth(Math.max(1.0f, Math.min(8.0f, lineW * 0.6f)));
        GL11.glColor4f(r, g, b, 0.9f * fade);
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex3d(x0, y0, z0); GL11.glVertex3d(x1, y0, z0);
        GL11.glVertex3d(x1, y0, z0); GL11.glVertex3d(x1, y0, z1);
        GL11.glVertex3d(x1, y0, z1); GL11.glVertex3d(x0, y0, z1);
        GL11.glVertex3d(x0, y0, z1); GL11.glVertex3d(x0, y0, z0);

        GL11.glVertex3d(x0, y1, z0); GL11.glVertex3d(x1, y1, z0);
        GL11.glVertex3d(x1, y1, z0); GL11.glVertex3d(x1, y1, z1);
        GL11.glVertex3d(x1, y1, z1); GL11.glVertex3d(x0, y1, z1);
        GL11.glVertex3d(x0, y1, z1); GL11.glVertex3d(x0, y1, z0);

        GL11.glVertex3d(x0, y0, z0); GL11.glVertex3d(x0, y1, z0);
        GL11.glVertex3d(x1, y0, z0); GL11.glVertex3d(x1, y1, z0);
        GL11.glVertex3d(x1, y0, z1); GL11.glVertex3d(x1, y1, z1);
        GL11.glVertex3d(x0, y0, z1); GL11.glVertex3d(x0, y1, z1);
        GL11.glEnd();
        GL11.glDepthMask(true);
    }

    private static void drawLabel(WaypointManager.Waypoint wp, double dx, double dy, double dz, double dist, float yaw, float pitch, int thirdPerson, ModuleConfigs.WaypointsConfig cfg, int argb, float fade) {
        double maxD = 96.0;
        double rx = dx;
        double ry = dy;
        double rz = dz;
        double renderDist = dist;
        if (dist > maxD) {
            double s = maxD / dist;
            rx *= s;
            ry *= s;
            rz *= s;
            renderDist = maxD;
        }
        String text = (cfg.showDistance && wp.showDistance) ? (wp.name + " [" + Math.round(dist) + "m]") : wp.name;
        float textW = VanillaFont.getWidth(text, 1.0f);
        float textH = VanillaFont.getLineHeight(1.0f);
        float pad = Math.max(1.0f, cfg.boxPadding);
        float iconSpace = cfg.showIcons ? (6.0f * cfg.textIconScale) : 0.0f;
        float boxW = textW + pad * 2.0f + iconSpace;
        float boxH = textH + pad * 1.4f;
        float scale = (float) (Math.max(0.018, renderDist * 0.0024) * cfg.labelScale);

        int bgAlpha = Math.round(0x80 * fade);
        int borderAlpha = Math.round(0xCC * fade);
        int textAlpha = Math.round(0xFF * fade);
        if (textAlpha <= 5) {
            return;
        }

        GL11.glPushMatrix();
        GL11.glTranslated(rx, ry, rz);
        GL11.glRotatef(-yaw, 0.0f, 1.0f, 0.0f);
        GL11.glRotatef(thirdPerson == 2 ? -pitch : pitch, 1.0f, 0.0f, 0.0f);
        GL11.glScalef(-scale, -scale, scale);

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_ALPHA_TEST);

        float x0 = -boxW * 0.5f;
        float y0 = -boxH * 0.5f;
        ComGL.drawRect(x0, y0, boxW, boxH, (bgAlpha << 24) | 0x10141A);
        if (cfg.boxBorders) {
            int borderCol = (borderAlpha << 24) | (argb & 0x00FFFFFF);
            ComGL.drawRoundedOutline(x0, y0, boxW, boxH, 0.0f, 0.7f, borderCol);
        }
        float tx = x0 + pad + iconSpace;
        float ty = y0 + (boxH - textH) * 0.5f;
        if (cfg.showIcons) {
            float ix = x0 + pad + iconSpace * 0.35f;
            float iy = y0 + boxH * 0.5f;
            float is = 2.0f * cfg.textIconScale;
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glColor4f(((argb >>> 16) & 0xFF) / 255.0f, ((argb >>> 8) & 0xFF) / 255.0f, (argb & 0xFF) / 255.0f, fade);
            GL11.glBegin(GL11.GL_QUADS);
            GL11.glVertex2f(ix, iy - is);
            GL11.glVertex2f(ix + is, iy);
            GL11.glVertex2f(ix, iy + is);
            GL11.glVertex2f(ix - is, iy);
            GL11.glEnd();
        }
        VanillaFont.drawString(text, tx, ty, 1.0f, (textAlpha << 24) | 0xFFFFFF, cfg.textShadow);
        GL11.glPopMatrix();
    }
}