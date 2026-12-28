package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.render.ComGL;
import dev.elistrr.com.render.ComGuiState;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

public final class CrosshairRenderer {
    public static final String[] SHAPES = {"Cross", "Dot", "Circle", "Square", "Chevron", "T-Shape"};
    private static final int[][][] PRESETS = buildPresets();

    private CrosshairRenderer() {
    }

    public static void renderIngame(int scaledW, int scaledH, int displayW, int displayH) {
        if (ComGuiState.isSuppressCrosshair()) {
            return;
        }
        renderCrosshairInternal(scaledW, scaledH, displayW, displayH);
    }

    public static void renderOverlayOnly(int scaledW, int scaledH, int displayW, int displayH) {
        renderCrosshairInternal(scaledW, scaledH, displayW, displayH);
    }

    public static boolean hiddenInThirdPerson() {
        return ModuleSnapshots.thirdPersonView > 0 && !ComRuntime.getProfiles().getActiveProfile().settings.showCrosshairInThirdPerson;
    }

    private static void renderCrosshairInternal(int scaledW, int scaledH, int displayW, int displayH) {
        if (hiddenInThirdPerson()) {
            return;
        }
        if (!ComRuntime.isModuleEnabled("crosshair")) {
            return;
        }
        if (ModuleSnapshots.liveCrosshairUpdater != null) {
            ModuleSnapshots.liveCrosshairUpdater.update();
        }
        ModuleConfigs.CrosshairConfig cfg = ComRuntime.getModuleConfigs().crosshair;
        if (ModuleSnapshots.thirdPersonView > 0 && !cfg.showInThirdPerson) {
            return;
        }

        ModuleConfigs.CrosshairStyle style = null;
        if (ModuleSnapshots.targetKind == 1 && cfg.friendlyEnabled) {
            style = cfg.friendly;
        } else if (ModuleSnapshots.targetKind == 2 && cfg.enemyEnabled) {
            style = cfg.enemy;
        } else if (cfg.normalEnabled) {
            style = cfg.normal;
        }
        if (style == null) {
            return;
        }
        if (ModuleSnapshots.isSpectator && !style.visibleInSpectator) {
            return;
        }

        ComGL.beginOverlayF(scaledW, scaledH, displayW, displayH);
        try {
            float cx = scaledW * 0.5f;
            float cy = scaledH * 0.5f;
            renderStyle(style, cx, cy, 1.0f, true);
        } finally {
            ComGL.endOverlay();
        }
    }

    public static void renderStyle(ModuleConfigs.CrosshairStyle st, float cx, float cy, float previewMul, boolean liveDynamics) {
        float sc = (st.useCustomScale ? st.customScale : 1.0f) * previewMul;
        int mainColor = HudRenderer.parseArgb(st.color, 0xFFFFFFFF);
        if (liveDynamics && st.healthColorShift && ModuleSnapshots.playerMaxHealth > 0.0f) {
            float hp = Math.max(0.0f, Math.min(1.0f, ModuleSnapshots.playerHealth / ModuleSnapshots.playerMaxHealth));
            int r = (int) (255.0f * (1.0f - hp * 0.8f));
            int g = (int) (255.0f * hp);
            int b = (int) (80.0f * hp);
            mainColor = (0xFF << 24) | (r << 16) | (g << 8) | b;
        }

        float dynGap = 0.0f;
        if (liveDynamics) {
            if (st.dynamicBow && ModuleSnapshots.bowPull > 0.0f) {
                dynGap += (1.0f - ModuleSnapshots.bowPull) * 8.0f;
            }
            if (st.dynamicAttack && ModuleSnapshots.swingProgress > 0.0f) {
                dynGap += (float) Math.sin(ModuleSnapshots.swingProgress * Math.PI) * 3.5f;
            }
        }

        boolean blendInvert = liveDynamics && st.vanillaBlending;
        if (blendInvert) {
            try {
                GL14.glBlendFuncSeparate(GL11.GL_ONE_MINUS_DST_COLOR, GL11.GL_ONE_MINUS_SRC_COLOR, GL11.GL_ONE, GL11.GL_ZERO);
            } catch (Throwable ignored) {
                GL11.glBlendFunc(GL11.GL_ONE_MINUS_DST_COLOR, GL11.GL_ONE_MINUS_SRC_COLOR);
            }
        }

        try {
            if (st.tab == 1) {
                float dynScale = sc * (1.0f + dynGap * 0.08f);
                renderPreset(st.presetIndex, cx, cy, dynScale, mainColor, st.outline, st.outlineThickness * sc, HudRenderer.parseArgb(st.outlineColor, 0xFF000000));
            } else if (st.tab == 2) {
                float dynScale = sc * (1.0f + dynGap * 0.08f);
                renderCustomGrid(st.customGrid, cx, cy, dynScale, mainColor, st.outline, st.outlineThickness * sc, HudRenderer.parseArgb(st.outlineColor, 0xFF000000));
            } else {
                renderSimple(st, cx, cy, sc, dynGap, mainColor);
            }
        } finally {
            if (blendInvert) {
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            }
        }
    }

    private static void renderSimple(ModuleConfigs.CrosshairStyle st, float cx, float cy, float sc, float dynGap, int mainCol) {
        float gap = (st.gap + dynGap) * sc;
        float t = Math.max(0.5f, st.thickness * sc);
        float w = Math.max(1.0f, st.width * sc);
        float h = Math.max(1.0f, st.height * sc);
        float ot = st.outline ? Math.max(0.5f, st.outlineThickness * sc) : 0.0f;
        int oCol = HudRenderer.parseArgb(st.outlineColor, 0xFF000000);

        String shape = st.shape == null ? "Cross" : st.shape;
        if ("Circle".equalsIgnoreCase(shape)) {
            float r = Math.max(2.0f, gap + w * 0.65f);
            if (st.outline) {
                ComGL.drawArc(cx, cy, r, t + ot * 2.0f, 0.0f, 360.0f, oCol);
            }
            ComGL.drawArc(cx, cy, r, t, 0.0f, 360.0f, mainCol);
        } else if ("Square".equalsIgnoreCase(shape)) {
            float hw = Math.max(2.0f, gap + w * 0.7f);
            float hh = Math.max(2.0f, gap + h * 0.7f);
            if (st.outline) {
                drawBox(cx - hw - ot, cy - hh - ot, t + ot * 2.0f, hh * 2.0f + ot * 2.0f, oCol);
                drawBox(cx + hw - t - ot, cy - hh - ot, t + ot * 2.0f, hh * 2.0f + ot * 2.0f, oCol);
                drawBox(cx - hw - ot, cy - hh - ot, hw * 2.0f + ot * 2.0f, t + ot * 2.0f, oCol);
                drawBox(cx - hw - ot, cy + hh - t - ot, hw * 2.0f + ot * 2.0f, t + ot * 2.0f, oCol);
            }
            drawBox(cx - hw, cy - hh, t, hh * 2.0f, mainCol);
            drawBox(cx + hw - t, cy - hh, t, hh * 2.0f, mainCol);
            drawBox(cx - hw, cy - hh, hw * 2.0f, t, mainCol);
            drawBox(cx - hw, cy + hh - t, hw * 2.0f, t, mainCol);
        } else if ("Chevron".equalsIgnoreCase(shape)) {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glLineWidth(Math.max(1.0f, t + (st.outline ? ot * 2.0f : 0.0f)));
            if (st.outline) {
                ComGL.color(oCol);
                GL11.glBegin(GL11.GL_LINE_STRIP);
                GL11.glVertex2f(cx - w, cy + gap + h * 0.7f);
                GL11.glVertex2f(cx, cy + gap);
                GL11.glVertex2f(cx + w, cy + gap + h * 0.7f);
                GL11.glEnd();
            }
            GL11.glLineWidth(Math.max(1.0f, t));
            ComGL.color(mainCol);
            GL11.glBegin(GL11.GL_LINE_STRIP);
            GL11.glVertex2f(cx - w, cy + gap + h * 0.7f);
            GL11.glVertex2f(cx, cy + gap);
            GL11.glVertex2f(cx + w, cy + gap + h * 0.7f);
            GL11.glEnd();
        } else if (!"Dot".equalsIgnoreCase(shape)) {
            boolean drawTop = !"T-Shape".equalsIgnoreCase(shape);
            if (st.outline) {
                drawOutlinedRect(cx - gap - w, cy - t * 0.5f, w, t, ot, oCol, mainCol);
                drawOutlinedRect(cx + gap, cy - t * 0.5f, w, t, ot, oCol, mainCol);
                if (drawTop) {
                    drawOutlinedRect(cx - t * 0.5f, cy - gap - h, t, h, ot, oCol, mainCol);
                }
                drawOutlinedRect(cx - t * 0.5f, cy + gap, t, h, ot, oCol, mainCol);
            } else {
                drawBox(cx - gap - w, cy - t * 0.5f, w, t, mainCol);
                drawBox(cx + gap, cy - t * 0.5f, w, t, mainCol);
                if (drawTop) {
                    drawBox(cx - t * 0.5f, cy - gap - h, t, h, mainCol);
                }
                drawBox(cx - t * 0.5f, cy + gap, t, h, mainCol);
            }
        }

        if (st.crosshairDot || "Dot".equalsIgnoreCase(shape)) {
            float ds = Math.max(1.0f, st.dotSize * sc);
            int dCol = HudRenderer.parseArgb(st.dotColor, mainCol);
            if (st.outline) {
                drawOutlinedRect(cx - ds * 0.5f, cy - ds * 0.5f, ds, ds, ot, oCol, dCol);
            } else {
                drawBox(cx - ds * 0.5f, cy - ds * 0.5f, ds, ds, dCol);
            }
        }
    }

    public static void renderPreset(int idx, float cx, float cy, float sc, int color, boolean outline, float ot, int oCol) {
        int safe = Math.max(0, Math.min(PRESETS.length - 1, idx));
        int[][] pts = PRESETS[safe];
        float px = Math.max(0.75f, 1.0f * sc);
        if (outline) {
            for (int i = 0; i < pts.length; i++) {
                drawBox(cx + pts[i][0] * px - ot, cy + pts[i][1] * px - ot, px + ot * 2.0f, px + ot * 2.0f, oCol);
            }
        }
        for (int i = 0; i < pts.length; i++) {
            drawBox(cx + pts[i][0] * px, cy + pts[i][1] * px, px, px, color);
        }
    }

    public static void renderCustomGrid(String grid, float cx, float cy, float sc, int color, boolean outline, float ot, int oCol) {
        if (grid == null || grid.length() != 225) {
            return;
        }
        float px = Math.max(0.75f, 1.0f * sc);
        float off = 7.5f * px;
        if (outline) {
            for (int r = 0; r < 15; r++) {
                for (int c = 0; c < 15; c++) {
                    if (grid.charAt(r * 15 + c) == '1') {
                        drawBox(cx - off + c * px - ot, cy - off + r * px - ot, px + ot * 2.0f, px + ot * 2.0f, oCol);
                    }
                }
            }
        }
        for (int r = 0; r < 15; r++) {
            for (int c = 0; c < 15; c++) {
                if (grid.charAt(r * 15 + c) == '1') {
                    drawBox(cx - off + c * px, cy - off + r * px, px, px, color);
                }
            }
        }
    }

    private static void drawOutlinedRect(float x, float y, float w, float h, float ot, int oCol, int fCol) {
        drawBox(x - ot, y - ot, w + ot * 2.0f, h + ot * 2.0f, oCol);
        drawBox(x, y, w, h, fCol);
    }

    private static void drawBox(float x, float y, float w, float h, int argb) {
        ComGL.drawRect(x, y, w, h, argb);
    }

    public static int getPresetCount() {
        return PRESETS.length;
    }

    private static int[][][] buildPresets() {
        return new int[][][]{
            {{-4,0},{-3,0},{-2,0},{-1,0},{0,0},{1,0},{2,0},{3,0},{4,0},{0,-4},{0,-3},{0,-2},{0,-1},{0,1},{0,2},{0,3},{0,4}},
            {{-4,0},{-3,0},{-2,0},{2,0},{3,0},{4,0},{0,-4},{0,-3},{0,-2},{0,2},{0,3},{0,4},{-4,-1},{-4,1},{4,-1},{4,1},{-1,-4},{1,-4},{-1,4},{1,4}},
            {{-3,2},{-2,1},{-1,0},{0,-1},{1,0},{2,1},{3,2}},
            {{-1,-1},{0,-1},{-1,0},{0,0}},
            {{-2,-3},{-1,-3},{0,-3},{1,-3},{2,-3},{-3,-2},{3,-2},{-3,-1},{3,-1},{-3,0},{0,0},{3,0},{-3,1},{3,1},{-3,2},{3,2},{-2,3},{-1,3},{0,3},{1,3},{2,3}},
            {{-2,-2},{-1,-2},{0,-2},{1,-2},{2,-2},{-2,2},{-1,2},{0,2},{1,2},{2,2},{-2,-1},{-2,0},{-2,1},{2,-1},{2,0},{2,1},{0,0}},
            {{-4,0},{-3,0},{-2,0},{2,0},{3,0},{4,0},{0,-4},{0,-3},{0,-2},{0,2},{0,3},{0,4},{-1,0},{1,0},{0,-1},{0,1}},
            {{-3,-3},{-2,-2},{-1,-1},{0,0},{1,1},{2,2},{3,3},{3,-3},{2,-2},{1,-1},{-1,1},{-2,2},{-3,3}},
            {{-5,0},{-4,0},{-3,0},{3,0},{4,0},{5,0},{0,-3},{0,-2},{0,2},{0,3},{0,0}},
            {{-3,0},{-2,0},{2,0},{3,0},{0,-3},{0,-2},{0,2},{0,3}},
            {{-4,-4},{-3,-4},{-4,-3},{4,-4},{3,-4},{4,-3},{-4,4},{-3,4},{-4,3},{4,4},{3,4},{4,3},{0,0}},
            {{-2,0},{-1,0},{0,0},{1,0},{2,0},{0,1},{0,2}}
        };
    }
}