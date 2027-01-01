package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.render.DrawLists;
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
        boolean down = inWorldNoGui && KeyHandling.isBindDown(keyName);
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
        int middle = (((int) Math.floor(camY)) >> 4 << 4) + 8;
        int grid = HudRenderer.parseArgb(c.gridColor, 0xFFFFFF00);
        int inner = HudRenderer.parseArgb(c.innerColor, 0xFF0000FF);
        int outer = HudRenderer.parseArgb(c.outerColor, 0xFFFF0000);
        DrawLists.Key key = new DrawLists.Key(10, grid, c.grid ? 1.0f : 0.0f, c.innerCorners ? 1.0f : 0.0f, c.outerCorners ? 1.0f : 0.0f,
            c.gridSize, c.gridThickness, c.innerThickness, c.outerThickness, middle, inner >>> 16, inner & 0xFFFF, outer >>> 16, outer & 0xFFFF);

        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT);
        try {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDepthMask(false);

            GL11.glTranslated((cx << 4) - camX, -camY, (cz << 4) - camZ);
            if (!DrawLists.call(key)) {
                boolean recorded = DrawLists.begin(key);
                drawLines(c, middle, grid, inner, outer);
                if (recorded) {
                    DrawLists.end();
                }
            }
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    private static void drawLines(ModuleConfigs.ChunkBordersConfig c, int middle, int grid, int inner, int outer) {
        if (c.grid) {
            int step = Math.max(1, c.gridSize);
            GL11.glLineWidth(Math.max(1.0f, c.gridThickness));
            glColor(grid);
            GL11.glBegin(GL11.GL_LINES);
            for (int y = 0; y <= 256; y += step * 2) {
                double wy = y;
                if (Math.abs(y - middle) > 56) continue;
                GL11.glVertex3d(0.0, wy, 0.0); GL11.glVertex3d(16.0, wy, 0.0);
                GL11.glVertex3d(16.0, wy, 0.0); GL11.glVertex3d(16.0, wy, 16.0);
                GL11.glVertex3d(16.0, wy, 16.0); GL11.glVertex3d(0.0, wy, 16.0);
                GL11.glVertex3d(0.0, wy, 16.0); GL11.glVertex3d(0.0, wy, 0.0);
            }
            double vyMin = Math.max(0.0, middle - 40.0);
            double vyMax = Math.min(256.0, middle + 40.0);
            for (int i = step; i < 16; i += step) {
                GL11.glVertex3d(i, vyMin, 0.0); GL11.glVertex3d(i, vyMax, 0.0);
                GL11.glVertex3d(i, vyMin, 16.0); GL11.glVertex3d(i, vyMax, 16.0);
                GL11.glVertex3d(0.0, vyMin, i); GL11.glVertex3d(0.0, vyMax, i);
                GL11.glVertex3d(16.0, vyMin, i); GL11.glVertex3d(16.0, vyMax, i);
            }
            GL11.glEnd();
        }

        if (c.innerCorners) {
            GL11.glLineWidth(Math.max(1.0f, c.innerThickness));
            glColor(inner);
            GL11.glBegin(GL11.GL_LINES);
            for (int i = 0; i <= 16; i += 4) {
                if (i == 0 || i == 16) continue;
                GL11.glVertex3d(i, 0.0, 0.0); GL11.glVertex3d(i, 256.0, 0.0);
                GL11.glVertex3d(i, 0.0, 16.0); GL11.glVertex3d(i, 256.0, 16.0);
                GL11.glVertex3d(0.0, 0.0, i); GL11.glVertex3d(0.0, 256.0, i);
                GL11.glVertex3d(16.0, 0.0, i); GL11.glVertex3d(16.0, 256.0, i);
            }
            for (int y = 0; y <= 256; y += 16) {
                double wy = y;
                GL11.glVertex3d(0.0, wy, 0.0); GL11.glVertex3d(16.0, wy, 0.0);
                GL11.glVertex3d(16.0, wy, 0.0); GL11.glVertex3d(16.0, wy, 16.0);
                GL11.glVertex3d(16.0, wy, 16.0); GL11.glVertex3d(0.0, wy, 16.0);
                GL11.glVertex3d(0.0, wy, 16.0); GL11.glVertex3d(0.0, wy, 0.0);
            }
            GL11.glEnd();
        }

        if (c.outerCorners) {
            GL11.glLineWidth(Math.max(1.0f, c.outerThickness));
            glColor(outer);
            GL11.glBegin(GL11.GL_LINES);
            GL11.glVertex3d(0.0, 0.0, 0.0); GL11.glVertex3d(0.0, 256.0, 0.0);
            GL11.glVertex3d(16.0, 0.0, 0.0); GL11.glVertex3d(16.0, 256.0, 0.0);
            GL11.glVertex3d(0.0, 0.0, 16.0); GL11.glVertex3d(0.0, 256.0, 16.0);
            GL11.glVertex3d(16.0, 0.0, 16.0); GL11.glVertex3d(16.0, 256.0, 16.0);
            GL11.glEnd();
        }
    }
}