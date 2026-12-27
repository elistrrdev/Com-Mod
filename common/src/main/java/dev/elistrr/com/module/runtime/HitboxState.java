package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.opengl.GL11;

public final class HitboxState {
    private HitboxState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("hitbox");
    }

    public static ModuleConfigs.HitboxConfig cfg() {
        return ComRuntime.getModuleConfigs().hitbox;
    }

    public static void renderCustomHitbox(
        ModuleConfigs.HitboxEntry entry,
        double minX, double minY, double minZ,
        double maxX, double maxY, double maxZ,
        double eyeX, double eyeY, double eyeZ,
        double lookX, double lookY, double lookZ,
        double distSq,
        boolean hittable,
        boolean damaged
    ) {
        if (entry == null || !entry.enabled) {
            return;
        }
        ModuleConfigs.HitboxConfig c = cfg();
        if (c.maxDistanceEnabled && distSq > (double) (c.maxDistance * c.maxDistance)) {
            return;
        }
        if (entry.onlyShowWhenHittable && !hittable) {
            return;
        }
        int argb = HudRenderer.parseArgb(entry.lineColor, 0xFFFFFFFF);
        if (entry.showDamagedColor && damaged) {
            argb = HudRenderer.parseArgb(entry.damagedColor, 0xFFFF0000);
        } else if (entry.showHittableColor && hittable) {
            argb = HudRenderer.parseArgb(entry.hittableColor, 0xFF00FF00);
        }
        float a = ((argb >>> 24) & 0xFF) / 255.0f;
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT);
        try {
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glLineWidth(Math.max(0.5f, entry.lineWidth));
            if ("DASHED".equalsIgnoreCase(c.linePattern)) {
                GL11.glEnable(GL11.GL_LINE_STIPPLE);
                GL11.glLineStipple(2, (short) 0x00FF);
            } else if ("DOTTED".equalsIgnoreCase(c.linePattern)) {
                GL11.glEnable(GL11.GL_LINE_STIPPLE);
                GL11.glLineStipple(1, (short) 0x0101);
            }
            GL11.glColor4f(r, g, b, a);
            GL11.glBegin(GL11.GL_LINES);
            GL11.glVertex3d(minX, minY, minZ); GL11.glVertex3d(maxX, minY, minZ);
            GL11.glVertex3d(maxX, minY, minZ); GL11.glVertex3d(maxX, minY, maxZ);
            GL11.glVertex3d(maxX, minY, maxZ); GL11.glVertex3d(minX, minY, maxZ);
            GL11.glVertex3d(minX, minY, maxZ); GL11.glVertex3d(minX, minY, minZ);
            GL11.glVertex3d(minX, maxY, minZ); GL11.glVertex3d(maxX, maxY, minZ);
            GL11.glVertex3d(maxX, maxY, minZ); GL11.glVertex3d(maxX, maxY, maxZ);
            GL11.glVertex3d(maxX, maxY, maxZ); GL11.glVertex3d(minX, maxY, maxZ);
            GL11.glVertex3d(minX, maxY, maxZ); GL11.glVertex3d(minX, maxY, minZ);
            GL11.glVertex3d(minX, minY, minZ); GL11.glVertex3d(minX, maxY, minZ);
            GL11.glVertex3d(maxX, minY, minZ); GL11.glVertex3d(maxX, maxY, minZ);
            GL11.glVertex3d(maxX, minY, maxZ); GL11.glVertex3d(maxX, maxY, maxZ);
            GL11.glVertex3d(minX, minY, maxZ); GL11.glVertex3d(minX, maxY, maxZ);
            GL11.glEnd();

            if (entry.showLookVector) {
                GL11.glDisable(GL11.GL_LINE_STIPPLE);
                GL11.glColor4f(1.0f, 0.0f, 0.0f, 1.0f);
                GL11.glBegin(GL11.GL_LINES);
                GL11.glVertex3d(minX, eyeY, minZ); GL11.glVertex3d(maxX, eyeY, minZ);
                GL11.glVertex3d(maxX, eyeY, minZ); GL11.glVertex3d(maxX, eyeY, maxZ);
                GL11.glVertex3d(maxX, eyeY, maxZ); GL11.glVertex3d(minX, eyeY, maxZ);
                GL11.glVertex3d(minX, eyeY, maxZ); GL11.glVertex3d(minX, eyeY, minZ);
                GL11.glEnd();
                GL11.glColor4f(0.0f, 0.0f, 1.0f, 1.0f);
                GL11.glBegin(GL11.GL_LINES);
                GL11.glVertex3d(eyeX, eyeY, eyeZ);
                GL11.glVertex3d(eyeX + lookX * 2.0, eyeY + lookY * 2.0, eyeZ + lookZ * 2.0);
                GL11.glEnd();
            }
        } finally {
            GL11.glPopAttrib();
        }
    }
}