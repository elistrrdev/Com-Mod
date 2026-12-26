package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.render.ComGL;
import dev.elistrr.com.render.VanillaFont;
import org.lwjgl.opengl.GL11;

import java.util.List;

public final class WaypointRenderer {
    private WaypointRenderer() {
    }

    public static double beamFade(double dist) {
        if (dist >= 30.0) return 1.0;
        if (dist <= 18.0) return 0.0;
        return (dist - 18.0) / 12.0;
    }

    public static double labelFade(double dist) {
        if (dist >= 15.0) return 1.0;
        if (dist <= 6.0) return 0.0;
        return (dist - 6.0) / 9.0;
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

                if (cfg.beams && wp.showBeam) {
                    float bf = (float) beamFade(dist);
                    if (bf > 0.02f) {
                        drawBeam(wx, wy, wz, r, g, b, dist, bf);
                    }
                }

                if (cfg.highlightBlock && wp.highlightBlock && dist < 160.0) {
                    drawBlockHighlight(wp.x - viewerX, wp.y - viewerY, wp.z - viewerZ, r, g, b, cfg.blockHighlightLineWidth);
                }

                if (!wp.showText) {
                    continue;
                }
                if (cfg.onlyShowWhenLookingNear && dist > 1.0) {
                    double dot = (wx * lookX + (wy + 1.0) * lookY + wz * lookZ) / Math.max(0.001, dist);
                    if (dot < 0.94) {
                        continue;
                    }
                }
                float lf = (float) labelFade(dist);
                if (lf > 0.03f) {
                    drawLabel(wp, wx, wy + 1.5, wz, dist, viewerYaw, viewerPitch, thirdPersonView, cfg, rgb, lf);
                }
            }
        } finally {
            GL11.glDepthMask(true);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    private static void drawBeam(double dx, double baseY, double dz, float r, float g, float b, double dist, float fade) {
        double renderDist = Math.max(0.001, dist);
        double maxD = 128.0;
        double bx = dx;
        double bz = dz;
        if (renderDist > maxD) {
            double s = maxD / renderDist;
            bx *= s;
            bz *= s;
        }
        double half = Math.max(0.08, Math.min(0.45, Math.min(renderDist, maxD) * 0.0045));
        float alpha = 0.28f * fade;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glColor4f(r, g, b, alpha);
        double y0 = baseY;
        double y1 = baseY + 256.0;
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex3d(bx - half, y0, bz - half);
        GL11.glVertex3d(bx + half, y0, bz - half);
        GL11.glVertex3d(bx + half, y1, bz - half);
        GL11.glVertex3d(bx - half, y1, bz - half);

        GL11.glVertex3d(bx + half, y0, bz + half);
        GL11.glVertex3d(bx - half, y0, bz + half);
        GL11.glVertex3d(bx - half, y1, bz + half);
        GL11.glVertex3d(bx + half, y1, bz + half);

        GL11.glVertex3d(bx - half, y0, bz + half);
        GL11.glVertex3d(bx - half, y0, bz - half);
        GL11.glVertex3d(bx - half, y1, bz - half);
        GL11.glVertex3d(bx - half, y1, bz + half);

        GL11.glVertex3d(bx + half, y0, bz - half);
        GL11.glVertex3d(bx + half, y0, bz + half);
        GL11.glVertex3d(bx + half, y1, bz + half);
        GL11.glVertex3d(bx + half, y1, bz - half);
        GL11.glEnd();

        double inner = half * 0.45;
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 0.22f * fade);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex3d(bx - inner, y0, bz - inner);
        GL11.glVertex3d(bx + inner, y0, bz - inner);
        GL11.glVertex3d(bx + inner, y1, bz - inner);
        GL11.glVertex3d(bx - inner, y1, bz - inner);

        GL11.glVertex3d(bx + inner, y0, bz + inner);
        GL11.glVertex3d(bx - inner, y0, bz + inner);
        GL11.glVertex3d(bx - inner, y1, bz + inner);
        GL11.glVertex3d(bx + inner, y1, bz + inner);
        GL11.glEnd();
        GL11.glDepthMask(true);
    }

    private static void drawBlockHighlight(double x, double y, double z, float r, float g, float b, float lineW) {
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

        GL11.glColor4f(r, g, b, 0.16f);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex3d(x0, y0, z0); GL11.glVertex3d(x1, y0, z0); GL11.glVertex3d(x1, y0, z1); GL11.glVertex3d(x0, y0, z1);
        GL11.glVertex3d(x0, y1, z0); GL11.glVertex3d(x0, y1, z1); GL11.glVertex3d(x1, y1, z1); GL11.glVertex3d(x1, y1, z0);
        GL11.glVertex3d(x0, y0, z0); GL11.glVertex3d(x0, y1, z0); GL11.glVertex3d(x1, y1, z0); GL11.glVertex3d(x1, y0, z0);
        GL11.glVertex3d(x0, y0, z1); GL11.glVertex3d(x1, y0, z1); GL11.glVertex3d(x1, y1, z1); GL11.glVertex3d(x0, y1, z1);
        GL11.glVertex3d(x0, y0, z0); GL11.glVertex3d(x0, y0, z1); GL11.glVertex3d(x0, y1, z1); GL11.glVertex3d(x0, y1, z0);
        GL11.glVertex3d(x1, y0, z0); GL11.glVertex3d(x1, y1, z0); GL11.glVertex3d(x1, y1, z1); GL11.glVertex3d(x1, y0, z1);
        GL11.glEnd();

        GL11.glLineWidth(Math.max(1.0f, Math.min(8.0f, lineW * 0.6f)));
        GL11.glColor4f(r, g, b, 0.9f);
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