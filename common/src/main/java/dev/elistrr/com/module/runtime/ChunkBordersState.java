package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public final class ChunkBordersState {
    private static boolean keyWasDown = false;

    private ChunkBordersState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("chunk_borders");
    }

    public static ModuleConfigs.ChunkBordersConfig cfg() {
        return ComRuntime.getModuleConfigs().chunkBorders;
    }

    public static void updateKeys(boolean inWorldNoGui) {
        String keyName = cfg().toggleKey;
        if (keyName == null || keyName.trim().isEmpty() || "NONE".equalsIgnoreCase(keyName.trim())) {
            keyWasDown = false;
            return;
        }
        int code = Keyboard.getKeyIndex(keyName.trim().toUpperCase());
        boolean down = inWorldNoGui && code > 0 && Keyboard.isKeyDown(code);
        if (down && !keyWasDown) {
            ComRuntime.setModuleEnabled("chunk_borders", !ComRuntime.isModuleEnabled("chunk_borders"));
        }
        keyWasDown = down;
    }

    private static void glColor(int argb) {
        GL11.glColor4f(
            ((argb >>> 16) & 0xFF) / 255.0f,
            ((argb >>> 8) & 0xFF) / 255.0f,
            (argb & 0xFF) / 255.0f,
            ((argb >>> 24) & 0xFF) / 255.0f
        );
    }

    public static void renderWorld(double camX, double camY, double camZ) {
        if (!isEnabled()) {
            return;
        }
        ModuleConfigs.ChunkBordersConfig c = cfg();
        if (!c.grid && !c.innerCorners && !c.outerCorners) {
            return;
        }
        int cx = ((int) Math.floor(camX)) >> 4;
        int cz = ((int) Math.floor(camZ)) >> 4;
        double x0 = (cx << 4) - camX;
        double z0 = (cz << 4) - camZ;
        double x1 = x0 + 16.0;
        double z1 = z0 + 16.0;
        double y0 = -camY;
        double y1 = 256.0 - camY;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT);
        try {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDepthMask(false);

            if (c.grid) {
                int step = Math.max(1, c.gridSize);
                GL11.glLineWidth(Math.max(1.0f, c.gridThickness));
                glColor(HudRenderer.parseArgb(c.gridColor, 0xFFFFFF00));
                GL11.glBegin(GL11.GL_LINES);
                for (int y = 0; y <= 256; y += step * 2) {
                    double wy = y - camY;
                    if (Math.abs(wy) > 48.0) continue;
                    GL11.glVertex3d(x0, wy, z0); GL11.glVertex3d(x1, wy, z0);
                    GL11.glVertex3d(x1, wy, z0); GL11.glVertex3d(x1, wy, z1);
                    GL11.glVertex3d(x1, wy, z1); GL11.glVertex3d(x0, wy, z1);
                    GL11.glVertex3d(x0, wy, z1); GL11.glVertex3d(x0, wy, z0);
                }
                double vyMin = Math.max(y0, -32.0);
                double vyMax = Math.min(y1, 32.0);
                for (int i = step; i < 16; i += step) {
                    GL11.glVertex3d(x0 + i, vyMin, z0); GL11.glVertex3d(x0 + i, vyMax, z0);
                    GL11.glVertex3d(x0 + i, vyMin, z1); GL11.glVertex3d(x0 + i, vyMax, z1);
                    GL11.glVertex3d(x0, vyMin, z0 + i); GL11.glVertex3d(x0, vyMax, z0 + i);
                    GL11.glVertex3d(x1, vyMin, z0 + i); GL11.glVertex3d(x1, vyMax, z0 + i);
                }
                GL11.glEnd();
            }

            if (c.innerCorners) {
                GL11.glLineWidth(Math.max(1.0f, c.innerThickness));
                glColor(HudRenderer.parseArgb(c.innerColor, 0xFF0000FF));
                GL11.glBegin(GL11.GL_LINES);
                for (int i = 0; i <= 16; i += 4) {
                    if (i == 0 || i == 16) continue;
                    GL11.glVertex3d(x0 + i, y0, z0); GL11.glVertex3d(x0 + i, y1, z0);
                    GL11.glVertex3d(x0 + i, y0, z1); GL11.glVertex3d(x0 + i, y1, z1);
                    GL11.glVertex3d(x0, y0, z0 + i); GL11.glVertex3d(x0, y1, z0 + i);
                    GL11.glVertex3d(x1, y0, z0 + i); GL11.glVertex3d(x1, y1, z0 + i);
                }
                for (int y = 0; y <= 256; y += 16) {
                    double wy = y - camY;
                    GL11.glVertex3d(x0, wy, z0); GL11.glVertex3d(x1, wy, z0);
                    GL11.glVertex3d(x1, wy, z0); GL11.glVertex3d(x1, wy, z1);
                    GL11.glVertex3d(x1, wy, z1); GL11.glVertex3d(x0, wy, z1);
                    GL11.glVertex3d(x0, wy, z1); GL11.glVertex3d(x0, wy, z0);
                }
                GL11.glEnd();
            }

            if (c.outerCorners) {
                GL11.glLineWidth(Math.max(1.0f, c.outerThickness));
                glColor(HudRenderer.parseArgb(c.outerColor, 0xFFFF0000));
                GL11.glBegin(GL11.GL_LINES);
                GL11.glVertex3d(x0, y0, z0); GL11.glVertex3d(x0, y1, z0);
                GL11.glVertex3d(x1, y0, z0); GL11.glVertex3d(x1, y1, z0);
                GL11.glVertex3d(x0, y0, z1); GL11.glVertex3d(x0, y1, z1);
                GL11.glVertex3d(x1, y0, z1); GL11.glVertex3d(x1, y1, z1);
                GL11.glEnd();
            }
        } finally {
            GL11.glPopAttrib();
        }
    }
}