package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.List;
import java.util.Locale;

public final class SaturationState {
    public static int foodLevel = 20;
    public static float saturationLevel = 5.0f;
    public static int heldFoodValue = 0;
    public static float heldFoodSatMod = 0.0f;
    public static int updateCounter = 0;
    public static boolean showFoodBar = false;
    public static Runnable bindIconsTexture = null;

    private static int cachedIconsGlId = -1;
    private static int cachedIconsW = 0;
    private static int cachedIconsH = 0;
    private static int cachedColorArg = 0;
    private static int cachedPixelHash = 0;
    private static long lastHashCheckMs = 0L;
    private static int satOutlineTex = -1;
    private static int foodFullTex = -1;
    private static int foodHalfTex = -1;

    private SaturationState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("saturation");
    }

    public static ModuleConfigs.SaturationConfig cfg() {
        return ComRuntime.getModuleConfigs().saturation;
    }

    public static void invalidateCache() {
        cachedIconsGlId = -1;
        cachedPixelHash = 0;
        lastHashCheckMs = 0L;
    }

    public static void appendFoodTooltip(List<String> lines, int foodVal, float satMod) {
        if (!isEnabled() || !cfg().showTooltipInfo || foodVal <= 0) {
            return;
        }
        float satGain = foodVal * satMod * 2.0f;
        lines.add("\u00a77Hunger: \u00a76+" + foodVal);
        lines.add("\u00a77Saturation: \u00a7e+" + String.format(Locale.US, "%.1f", Float.valueOf(satGain)));
    }

    public static void renderHungerOverlay(int scaledW, int scaledH, boolean hideGui) {
        if (hideGui || !isEnabled() || !showFoodBar || bindIconsTexture == null) {
            return;
        }
        ModuleConfigs.SaturationConfig c = cfg();
        boolean doCurSat = c.showSaturationOverlay && saturationLevel > 0.0f;
        boolean doPotHunger = c.showPotentialHunger && heldFoodValue > 0 && foodLevel < 20;
        boolean doPotSat = c.showPotentialSaturation && heldFoodValue > 0;
        if (!doCurSat && !doPotHunger && !doPotSat) {
            return;
        }

        int baseCol = HudRenderer.parseArgb(c.saturationColor, 0xFFFFC600);
        int drawCol = c.useInverseColor ? ((baseCol & 0xFF000000) | (~baseCol & 0x00FFFFFF)) : baseCol;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_TEXTURE_BIT);
        try {
            bindIconsTexture.run();
            int glId = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            if (glId <= 0) {
                return;
            }
            int texW = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
            int texH = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
            if (texW < 64 || texH < 64) {
                return;
            }
            long now = System.currentTimeMillis();
            boolean needRebuild = glId != cachedIconsGlId
                || texW != cachedIconsW
                || texH != cachedIconsH
                || drawCol != cachedColorArg
                || satOutlineTex <= 0;
            if (!needRebuild && (now - lastHashCheckMs) > 1500L) {
                lastHashCheckMs = now;
                int h = sampleSpriteHash(texW, texH);
                if (h != cachedPixelHash) {
                    needRebuild = true;
                }
            }
            if (needRebuild) {
                lastHashCheckMs = now;
                rebuildOverlayTextures(glId, texW, texH, drawCol);
            }
            if (satOutlineTex <= 0) {
                return;
            }

            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_ALPHA_TEST);

            int right = scaledW / 2 + 91;
            int top = scaledH - 39;

            float pulseAlpha = (float) (0.5 + 0.5 * Math.sin(now / 180.0)) * 0.85f;

            if (doPotHunger && foodFullTex > 0 && foodHalfTex > 0) {
                int newFood = Math.min(20, foodLevel + heldFoodValue);
                GL11.glColor4f(1.0f, 1.0f, 1.0f, pulseAlpha);
                for (int i = foodLevel / 2; i < 10; i++) {
                    int idx = i * 2 + 1;
                    if (idx > newFood) break;
                    int x = right - i * 8 - 9;
                    if (idx < newFood) {
                        drawFullQuad(foodFullTex, x, top, 9.0f, 9.0f, 0.0f, 1.0f);
                    } else {
                        drawFullQuad(foodHalfTex, x, top, 9.0f, 9.0f, 0.0f, 1.0f);
                    }
                }
            }

            if (doCurSat) {
                GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                drawSaturationBars(right, top, saturationLevel);
            }

            if (doPotSat) {
                int newFood = Math.min(20, foodLevel + heldFoodValue);
                float potSat = Math.min(newFood, saturationLevel + heldFoodValue * heldFoodSatMod * 2.0f);
                if (potSat > saturationLevel + 0.01f) {
                    GL11.glColor4f(1.0f, 1.0f, 1.0f, pulseAlpha);
                    drawSaturationBars(right, top, potSat);
                }
            }
        } catch (Throwable ignored) {
        } finally {
            GL11.glPopAttrib();
        }
    }

    private static void drawSaturationBars(int right, int top, float satValue) {
        int endBar = (int) Math.ceil(Math.min(20.0f, satValue) / 2.0f);
        for (int i = 0; i < endBar && i < 10; i++) {
            float barSat = satValue / 2.0f - i;
            if (barSat <= 0.0f) continue;
            float u0;
            if (barSat >= 0.999f) {
                u0 = 0.0f;
            } else if (barSat >= 0.74f) {
                u0 = 0.22f;
            } else if (barSat >= 0.49f) {
                u0 = 0.44f;
            } else if (barSat >= 0.24f) {
                u0 = 0.66f;
            } else {
                continue;
            }
            int x = right - i * 8 - 9;
            float qx = x + u0 * 9.0f;
            float qw = (1.0f - u0) * 9.0f;
            drawFullQuad(satOutlineTex, qx, top, qw, 9.0f, u0, 1.0f);
        }
    }

    private static void drawFullQuad(int texId, float x, float y, float w, float h, float u0, float u1) {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texId);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(u0, 0.0f); GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(u0, 1.0f); GL11.glVertex2f(x, y + h);
        GL11.glTexCoord2f(u1, 1.0f); GL11.glVertex2f(x + w, y + h);
        GL11.glTexCoord2f(u1, 0.0f); GL11.glVertex2f(x + w, y);
        GL11.glEnd();
    }

    private static int sampleSpriteHash(int texW, int texH) {
        IntBuffer buf = BufferUtils.createIntBuffer(texW * texH);
        GL11.glPushClientAttrib(GL11.GL_CLIENT_PIXEL_STORE_BIT);
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
        GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, buf);
        GL11.glPopClientAttrib();
        int sx = Math.max(1, (16 * texW) / 256);
        int sy = Math.max(1, (27 * texH) / 256);
        int sw = Math.max(1, (9 * texW) / 256);
        int sh = Math.max(1, (9 * texH) / 256);
        int h = texW * 31 + texH;
        for (int y = 0; y < sh; y++) {
            for (int x = 0; x < sw; x++) {
                h = h * 31 + buf.get((sy + y) * texW + (sx + x));
            }
        }
        return h;
    }

    private static void rebuildOverlayTextures(int glId, int texW, int texH, int drawCol) {
        IntBuffer all = BufferUtils.createIntBuffer(texW * texH);
        GL11.glPushClientAttrib(GL11.GL_CLIENT_PIXEL_STORE_BIT);
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
        GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, all);
        GL11.glPopClientAttrib();

        int sw = Math.max(9, (9 * texW) / 256);
        int sh = Math.max(9, (9 * texH) / 256);
        int bgX = (16 * texW) / 256;
        int fullX = (52 * texW) / 256;
        int halfX = (61 * texW) / 256;
        int sprY = (27 * texH) / 256;

        int[] bgPx = extractSprite(all, texW, texH, bgX, sprY, sw, sh);
        int[] fullPx = extractSprite(all, texW, texH, fullX, sprY, sw, sh);
        int[] halfPx = extractSprite(all, texW, texH, halfX, sprY, sw, sh);

        int hash = texW * 31 + texH;
        for (int i = 0; i < bgPx.length; i++) {
            hash = hash * 31 + bgPx[i];
        }

        int cr = (drawCol >>> 16) & 0xFF;
        int cg = (drawCol >>> 8) & 0xFF;
        int cb = drawCol & 0xFF;
        int ca = (drawCol >>> 24) & 0xFF;
        if (ca == 0) ca = 255;

        int borderR = Math.max(1, sw / 18);
        int[] outlinePx = new int[sw * sh];
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int y = 0; y < sh; y++) {
            for (int x = 0; x < sw; x++) {
                int idx = y * sw + x;
                boolean opaque = (((bgPx[idx] >>> 24) & 0xFF) > 16) || (((fullPx[idx] >>> 24) & 0xFF) > 16);
                if (!opaque) {
                    continue;
                }
                boolean nearEmpty = false;
                for (int d = 0; d < dirs.length && !nearEmpty; d++) {
                    for (int step = 1; step <= borderR; step++) {
                        int nx = x + dirs[d][0] * step;
                        int ny = y + dirs[d][1] * step;
                        if (nx < 0 || ny < 0 || nx >= sw || ny >= sh) {
                            nearEmpty = true;
                            break;
                        }
                        int nIdx = ny * sw + nx;
                        boolean nOpaque = (((bgPx[nIdx] >>> 24) & 0xFF) > 16) || (((fullPx[nIdx] >>> 24) & 0xFF) > 16);
                        if (!nOpaque) {
                            nearEmpty = true;
                            break;
                        }
                    }
                }
                if (nearEmpty) {
                    float diag = ((float) x / Math.max(1, sw - 1) + (float) y / Math.max(1, sh - 1)) * 0.5f;
                    float shade = 1.0f - 0.22f * diag;
                    int rr = clamp255(Math.round(cr * shade));
                    int gg = clamp255(Math.round(cg * shade));
                    int bb = clamp255(Math.round(cb * shade));
                    outlinePx[idx] = (ca << 24) | (rr << 16) | (gg << 8) | bb;
                }
            }
        }

        satOutlineTex = uploadNearest(satOutlineTex, outlinePx, sw, sh);
        foodFullTex = uploadNearest(foodFullTex, fullPx, sw, sh);
        foodHalfTex = uploadNearest(foodHalfTex, halfPx, sw, sh);

        cachedIconsGlId = glId;
        cachedIconsW = texW;
        cachedIconsH = texH;
        cachedColorArg = drawCol;
        cachedPixelHash = hash;
    }

    private static int[] extractSprite(IntBuffer all, int texW, int texH, int ox, int oy, int sw, int sh) {
        int[] out = new int[sw * sh];
        for (int y = 0; y < sh; y++) {
            int sy = Math.min(texH - 1, Math.max(0, oy + y));
            for (int x = 0; x < sw; x++) {
                int sx = Math.min(texW - 1, Math.max(0, ox + x));
                out[y * sw + x] = all.get(sy * texW + sx);
            }
        }
        return out;
    }

    private static int uploadNearest(int existing, int[] argb, int w, int h) {
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        for (int i = 0; i < argb.length; i++) {
            int p = argb[i];
            buf.put((byte) ((p >>> 16) & 0xFF));
            buf.put((byte) ((p >>> 8) & 0xFF));
            buf.put((byte) (p & 0xFF));
            buf.put((byte) ((p >>> 24) & 0xFF));
        }
        buf.flip();
        int id = existing > 0 ? existing : GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glPushClientAttrib(GL11.GL_CLIENT_PIXEL_STORE_BIT);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
        GL11.glPopClientAttrib();
        return id;
    }

    private static int clamp255(int v) {
        return v < 0 ? 0 : (v > 255 ? 255 : v);
    }
}