package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

public final class HitboxState {
    private static final List<Box> BOXES = new ArrayList<Box>();
    private static boolean collecting = false;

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
        Box box = new Box();
        box.minX = minX;
        box.minY = minY;
        box.minZ = minZ;
        box.maxX = maxX;
        box.maxY = maxY;
        box.maxZ = maxZ;
        box.argb = argb;
        box.lineWidth = Math.max(0.5f, entry.lineWidth);
        box.look = entry.showLookVector;
        box.eyeX = eyeX;
        box.eyeY = eyeY;
        box.eyeZ = eyeZ;
        box.endX = eyeX + lookX * 2.0;
        box.endY = eyeY + lookY * 2.0;
        box.endZ = eyeZ + lookZ * 2.0;
        BOXES.add(box);
        if (!collecting) {
            drawAll(c);
        }
    }

    public static void beginEntities() {
        BOXES.clear();
        collecting = isEnabled();
    }

    public static void endEntities() {
        if (!collecting) {
            return;
        }
        collecting = false;
        if (!BOXES.isEmpty()) {
            drawAll(cfg());
        }
    }

    private static void drawAll(ModuleConfigs.HitboxConfig c) {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT | GL11.GL_CURRENT_BIT);
        try {
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            if ("DASHED".equalsIgnoreCase(c.linePattern)) {
                GL11.glEnable(GL11.GL_LINE_STIPPLE);
                GL11.glLineStipple(2, (short) 0x00FF);
            } else if ("DOTTED".equalsIgnoreCase(c.linePattern)) {
                GL11.glEnable(GL11.GL_LINE_STIPPLE);
                GL11.glLineStipple(1, (short) 0x0101);
            }
            float width = 0.0f;
            for (int i = 0; i < BOXES.size(); i++) {
                Box b = BOXES.get(i);
                if (b.lineWidth != width) {
                    if (i > 0) {
                        GL11.glEnd();
                    }
                    width = b.lineWidth;
                    GL11.glLineWidth(width);
                    GL11.glBegin(GL11.GL_LINES);
                }
                GL11.glColor4f(((b.argb >>> 16) & 0xFF) / 255.0f, ((b.argb >>> 8) & 0xFF) / 255.0f, (b.argb & 0xFF) / 255.0f, ((b.argb >>> 24) & 0xFF) / 255.0f);
                ring(b, b.minY);
                ring(b, b.maxY);
                GL11.glVertex3d(b.minX, b.minY, b.minZ); GL11.glVertex3d(b.minX, b.maxY, b.minZ);
                GL11.glVertex3d(b.maxX, b.minY, b.minZ); GL11.glVertex3d(b.maxX, b.maxY, b.minZ);
                GL11.glVertex3d(b.maxX, b.minY, b.maxZ); GL11.glVertex3d(b.maxX, b.maxY, b.maxZ);
                GL11.glVertex3d(b.minX, b.minY, b.maxZ); GL11.glVertex3d(b.minX, b.maxY, b.maxZ);
            }
            GL11.glEnd();
            GL11.glDisable(GL11.GL_LINE_STIPPLE);
            for (int i = 0; i < BOXES.size(); i++) {
                Box b = BOXES.get(i);
                if (!b.look) {
                    continue;
                }
                GL11.glLineWidth(b.lineWidth);
                GL11.glBegin(GL11.GL_LINES);
                GL11.glColor4f(1.0f, 0.0f, 0.0f, 1.0f);
                ring(b, b.eyeY);
                GL11.glColor4f(0.0f, 0.0f, 1.0f, 1.0f);
                GL11.glVertex3d(b.eyeX, b.eyeY, b.eyeZ);
                GL11.glVertex3d(b.endX, b.endY, b.endZ);
                GL11.glEnd();
            }
        } finally {
            BOXES.clear();
            GL11.glPopAttrib();
        }
    }

    private static void ring(Box b, double y) {
        GL11.glVertex3d(b.minX, y, b.minZ); GL11.glVertex3d(b.maxX, y, b.minZ);
        GL11.glVertex3d(b.maxX, y, b.minZ); GL11.glVertex3d(b.maxX, y, b.maxZ);
        GL11.glVertex3d(b.maxX, y, b.maxZ); GL11.glVertex3d(b.minX, y, b.maxZ);
        GL11.glVertex3d(b.minX, y, b.maxZ); GL11.glVertex3d(b.minX, y, b.minZ);
    }

    private static final class Box {
        double minX, minY, minZ, maxX, maxY, maxZ;
        double eyeX, eyeY, eyeZ, endX, endY, endZ;
        int argb;
        float lineWidth;
        boolean look;
    }
}