package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.render.ComGL;
import dev.elistrr.com.render.VanillaFont;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class PackPreviewRenderer {
    private static final class CachedPack {
        final File file;
        final long lastMod;
        int iconTex = -1;
        final int[] stoneTex = new int[4];
        final int[] logTex = new int[4];
        final int[] plankTex = new int[4];
        final int[] oreTex = new int[4];
        final int[] bucketTex = new int[3];
        int gappleTex = -1;
        int pearlTex = -1;
        final int[] bowTex = new int[4];
        final int[] swordTex = new int[4];
        final int[] pickTex = new int[4];
        final int[] armorTex = new int[4];
        int flintTex = -1;
        int fullHeartTex = -1;
        int halfHeartTex = -1;
        int emptyHeartTex = -1;
        int critTex = -1;
        int sharpTex = -1;
        int arrowTex = -1;
        int resolution = 16;
        boolean hasAnimations = false;
        boolean hasLightmap = false;
        boolean hasSounds = false;

        CachedPack(File file, long lastMod) {
            this.file = file;
            this.lastMod = lastMod;
            fillNeg(stoneTex);
            fillNeg(logTex);
            fillNeg(plankTex);
            fillNeg(oreTex);
            fillNeg(bucketTex);
            fillNeg(bowTex);
            fillNeg(swordTex);
            fillNeg(pickTex);
            fillNeg(armorTex);
        }
    }

    private static final Map<String, CachedPack> CACHE = new HashMap<String, CachedPack>();
    private static File vanillaJar = null;

    private PackPreviewRenderer() {
    }

    private static void fillNeg(int[] arr) {
        for (int i = 0; i < arr.length; i++) arr[i] = -1;
    }

    private static File findVanillaJar() {
        if (vanillaJar != null && vanillaJar.isFile()) {
            return vanillaJar;
        }
        String cp = System.getProperty("java.class.path", "");
        String[] parts = cp.split(File.pathSeparator);
        for (String p : parts) {
            if (p.endsWith("1.8.9.jar") || p.endsWith("1.7.10.jar")) {
                File f = new File(p);
                if (f.isFile()) {
                    vanillaJar = f;
                    return f;
                }
            }
        }
        String appdata = System.getenv("APPDATA");
        if (appdata != null && !appdata.isEmpty()) {
            File f8 = new File(appdata, "Com-Client/versions/1.8.9/1.8.9.jar");
            if (f8.isFile()) {
                vanillaJar = f8;
                return f8;
            }
            File f7 = new File(appdata, "Com-Client/versions/1.7.10/1.7.10.jar");
            if (f7.isFile()) {
                vanillaJar = f7;
                return f7;
            }
        }
        return null;
    }

    public static void renderPreview(File packFile, float x, float y, float w, float h, int scaledW, int scaledH, int displayW, int displayH, int mouseX, int mouseY) {
        if (packFile == null || !packFile.exists()) {
            return;
        }
        CachedPack cp = getOrLoad(packFile);
        if (cp == null) {
            return;
        }
        long now = System.currentTimeMillis();
        int f4 = (int) ((now / 1500L) % 4L);
        int f3 = (int) ((now / 1500L) % 3L);

        ComGL.beginOverlayF(scaledW, scaledH, displayW, displayH);
        try {
            ComGL.drawRect(x, y, w, h, 0xFF141414);
            ComGL.drawRoundedOutline(x, y, w, h, 0.0f, 0.7f, 0x66FFFFFF);

            float iconS = 32.0f;
            float iconX = x + 2.0f;
            float iconY = y + (h - iconS) * 0.5f;
            drawTex(cp.iconTex, iconX, iconY, iconS, iconS);
            if (cp.arrowTex > 0) {
                ComGL.drawRect(iconX, iconY, iconS, iconS, 0xA0909090);
                boolean hoverIcon = mouseX >= iconX && mouseX < iconX + iconS && mouseY >= iconY && mouseY <= iconY + iconS;
                float v0 = hoverIcon ? (32.0f / 256.0f) : 0.0f;
                float v1 = v0 + (32.0f / 256.0f);
                drawTexUv(cp.arrowTex, iconX, iconY, iconS, iconS, 0.0f, v0, 32.0f / 256.0f, v1);
            }

            float gridX = iconX + iconS + 3.0f;
            float rightMetaW = 54.0f;
            float divPad = 3.0f;
            float availGridW = Math.max(60.0f, w - (gridX - x) - rightMetaW - divPad - 2.0f);
            float gap = 1.5f;
            float tile = Math.min(12.0f, (availGridW - gap * 7.0f) / 8.0f);
            float row1Y = y + (h - (tile * 2.0f + gap + 1.0f)) * 0.5f;
            float row2Y = row1Y + tile + gap + 1.0f;

            int[] row1 = {
                cp.stoneTex[f4],
                cp.logTex[f4],
                cp.plankTex[f4],
                cp.oreTex[f4],
                cp.bucketTex[f3],
                cp.gappleTex,
                cp.pearlTex,
                cp.bowTex[f4]
            };
            for (int i = 0; i < row1.length; i++) {
                drawTex(row1[i], gridX + i * (tile + gap), row1Y, tile, tile);
            }

            drawTex(cp.swordTex[f4], gridX + 0 * (tile + gap), row2Y, tile, tile);
            drawTex(cp.pickTex[f4], gridX + 1 * (tile + gap), row2Y, tile, tile);
            drawTex(cp.armorTex[f4], gridX + 2 * (tile + gap), row2Y, tile, tile);
            drawTex(cp.flintTex, gridX + 3 * (tile + gap), row2Y, tile, tile);

            float hSize = Math.min(8.5f, tile - 1.0f);
            float hGap = hSize + 1.0f;
            float hy = row2Y + (tile - hSize) * 0.5f;
            float hx0 = gridX + 4 * (tile + gap);
            drawTex(cp.emptyHeartTex, hx0, hy, hSize, hSize);
            drawTex(cp.fullHeartTex, hx0, hy, hSize, hSize);
            drawTex(cp.emptyHeartTex, hx0 + hGap, hy, hSize, hSize);
            drawTex(cp.halfHeartTex, hx0 + hGap, hy, hSize, hSize);
            drawTex(cp.emptyHeartTex, hx0 + hGap * 2.0f, hy, hSize, hSize);

            float px = hx0 + hGap * 3.0f + 1.5f;
            drawTex(cp.critTex, px, hy, hSize, hSize);
            drawTex(cp.sharpTex, px + hGap, hy, hSize, hSize);

            float divX = x + w - rightMetaW - 2.0f;
            ComGL.drawRect(divX, y + 3.0f, 1.0f, h - 6.0f, 0xCCFFFFFF);

            float mx = divX + 3.0f;
            float ts = 0.56f;
            float lh = 7.4f;
            float my = y + (h - lh * 4.0f) * 0.5f;
            VanillaFont.drawString("Res: ", mx, my, ts, 0xFFFFFFFF, true);
            VanillaFont.drawString(cp.resolution + "x", mx + VanillaFont.getWidth("Res: ", ts), my, ts, 0xFF55FF55, true);

            drawMetaBool("Animations: ", cp.hasAnimations, mx, my + lh, ts);
            drawMetaBool("Lightmap: ", cp.hasLightmap, mx, my + lh * 2.0f, ts);
            drawMetaBool("Sounds: ", cp.hasSounds, mx, my + lh * 3.0f, ts);
        } finally {
            ComGL.endOverlay();
        }
    }

    private static void drawMetaBool(String label, boolean ok, float x, float y, float s) {
        VanillaFont.drawString(label, x, y, s, 0xFFFFFFFF, true);
        float ox = x + VanillaFont.getWidth(label, s);
        if (ok) {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glLineWidth(1.5f);
            ComGL.color(0xFF55FF55);
            GL11.glBegin(GL11.GL_LINE_STRIP);
            GL11.glVertex2f(ox, y + 3.2f);
            GL11.glVertex2f(ox + 1.8f, y + 5.0f);
            GL11.glVertex2f(ox + 4.8f, y + 1.2f);
            GL11.glEnd();
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        } else {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glLineWidth(1.4f);
            ComGL.color(0xFFFF5555);
            GL11.glBegin(GL11.GL_LINES);
            GL11.glVertex2f(ox + 0.5f, y + 1.5f);
            GL11.glVertex2f(ox + 4.2f, y + 5.2f);
            GL11.glVertex2f(ox + 4.2f, y + 1.5f);
            GL11.glVertex2f(ox + 0.5f, y + 5.2f);
            GL11.glEnd();
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        }
    }

    private static void drawTex(int texId, float x, float y, float w, float h) {
        drawTexUv(texId, x, y, w, h, 0.0f, 0.0f, 1.0f, 1.0f);
    }

    private static void drawTexUv(int texId, float x, float y, float w, float h, float u0, float v0, float u1, float v1) {
        if (texId <= 0) return;
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texId);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(u0, v0); GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(u0, v1); GL11.glVertex2f(x, y + h);
        GL11.glTexCoord2f(u1, v1); GL11.glVertex2f(x + w, y + h);
        GL11.glTexCoord2f(u1, v0); GL11.glVertex2f(x + w, y);
        GL11.glEnd();
    }

    private static CachedPack getOrLoad(File file) {
        String key = file.getAbsolutePath();
        long lm = file.lastModified();
        CachedPack old = CACHE.get(key);
        if (old != null && old.lastMod == lm) {
            return old;
        }
        CachedPack cp = new CachedPack(file, lm);
        ZipFile packZip = null;
        ZipFile vanZip = null;
        try {
            if (file.isFile() && file.getName().toLowerCase().endsWith(".zip")) {
                packZip = new ZipFile(file);
                Enumeration<? extends ZipEntry> en = packZip.entries();
                while (en.hasMoreElements()) {
                    String n = en.nextElement().getName().toLowerCase();
                    if (n.endsWith(".png.mcmeta") && n.contains("textures/")) cp.hasAnimations = true;
                    if (n.contains("lightmap/") && n.endsWith(".png")) cp.hasLightmap = true;
                    if (n.contains("assets/minecraft/sounds/") && n.endsWith(".ogg")) cp.hasSounds = true;
                }
            } else if (file.isDirectory()) {
                scanDirFlags(file, cp);
            }
            File vj = findVanillaJar();
            if (vj != null) {
                vanZip = new ZipFile(vj);
            }

            cp.iconTex = uploadImg(readImg(packZip, file, vanZip, "pack.png", false));

            String[] stones = {"stone.png", "cobblestone.png", "stonebrick.png", "stonebrick_mossy.png"};
            for (int i = 0; i < 4; i++) {
                cp.stoneTex[i] = uploadImg(readImg(packZip, file, vanZip, "assets/minecraft/textures/blocks/" + stones[i], true));
            }
            String[] logs = {"grass_side.png", "log_spruce.png", "log_birch.png", "log_oak.png"};
            for (int i = 0; i < 4; i++) {
                cp.logTex[i] = uploadImg(readImg(packZip, file, vanZip, "assets/minecraft/textures/blocks/" + logs[i], true));
            }
            String[] planks = {"planks_acacia.png", "planks_spruce.png", "planks_birch.png", "planks_oak.png"};
            for (int i = 0; i < 4; i++) {
                cp.plankTex[i] = uploadImg(readImg(packZip, file, vanZip, "assets/minecraft/textures/blocks/" + planks[i], true));
            }
            String[] ores = {"iron_ore.png", "diamond_ore.png", "gold_ore.png", "lapis_ore.png"};
            for (int i = 0; i < 4; i++) {
                cp.oreTex[i] = uploadImg(readImg(packZip, file, vanZip, "assets/minecraft/textures/blocks/" + ores[i], true));
            }

            String[] buckets = {"bucket_water.png", "bucket_lava.png", "bucket_empty.png"};
            for (int i = 0; i < 3; i++) {
                cp.bucketTex[i] = uploadImg(readImg(packZip, file, vanZip, "assets/minecraft/textures/items/" + buckets[i], false));
            }
            cp.gappleTex = uploadImg(readImg(packZip, file, vanZip, "assets/minecraft/textures/items/apple_golden.png", false));
            cp.pearlTex = uploadImg(readImg(packZip, file, vanZip, "assets/minecraft/textures/items/ender_pearl.png", false));

            String[] bows = {"bow_standby.png", "bow_pulling_0.png", "bow_pulling_1.png", "bow_pulling_2.png"};
            for (int i = 0; i < 4; i++) {
                cp.bowTex[i] = uploadImg(readImg(packZip, file, vanZip, "assets/minecraft/textures/items/" + bows[i], false));
            }
            String[] swords = {"wood_sword.png", "stone_sword.png", "iron_sword.png", "diamond_sword.png"};
            for (int i = 0; i < 4; i++) {
                BufferedImage img = readImg(packZip, file, vanZip, "assets/minecraft/textures/items/" + swords[i], false);
                if (i == 3 && img != null) {
                    cp.resolution = Math.max(cp.resolution, img.getWidth());
                }
                cp.swordTex[i] = uploadImg(img);
            }
            String[] picks = {"wood_pickaxe.png", "stone_pickaxe.png", "iron_pickaxe.png", "diamond_pickaxe.png"};
            for (int i = 0; i < 4; i++) {
                cp.pickTex[i] = uploadImg(readImg(packZip, file, vanZip, "assets/minecraft/textures/items/" + picks[i], false));
            }
            String[] armors = {"iron_helmet.png", "diamond_chestplate.png", "chainmail_leggings.png", "gold_boots.png"};
            for (int i = 0; i < 4; i++) {
                BufferedImage aImg = readImg(packZip, file, vanZip, "assets/minecraft/textures/items/" + armors[i], false);
                if (i == 3 && (aImg == null || isFullyTransparent(aImg))) {
                    aImg = readImg(packZip, file, vanZip, "assets/minecraft/textures/items/golden_boots.png", false);
                }
                cp.armorTex[i] = uploadImg(aImg);
            }
            cp.flintTex = uploadImg(readImg(packZip, file, vanZip, "assets/minecraft/textures/items/flint_and_steel.png", false));
            cp.arrowTex = uploadImg(readImg(packZip, file, vanZip, "assets/minecraft/textures/gui/resource_packs.png", false));

            BufferedImage icons = readImg(packZip, file, vanZip, "assets/minecraft/textures/gui/icons.png", false);
            if (icons != null) {
                float sx = icons.getWidth() / 256.0f;
                float sy = icons.getHeight() / 256.0f;
                cp.emptyHeartTex = uploadSub(icons, Math.round(16 * sx), 0, Math.round(9 * sx), Math.round(9 * sy));
                cp.fullHeartTex = uploadSub(icons, Math.round(52 * sx), 0, Math.round(9 * sx), Math.round(9 * sy));
                cp.halfHeartTex = uploadSub(icons, Math.round(61 * sx), 0, Math.round(9 * sx), Math.round(9 * sy));
            }
            BufferedImage parts = readImg(packZip, file, vanZip, "assets/minecraft/textures/particle/particles.png", false);
            if (parts != null) {
                float sx = parts.getWidth() / 128.0f;
                float sy = parts.getHeight() / 128.0f;
                cp.critTex = uploadSub(parts, Math.round(8 * sx), Math.round(32 * sy), Math.round(8 * sx), Math.round(8 * sy));
                cp.sharpTex = uploadSub(parts, Math.round(16 * sx), Math.round(32 * sy), Math.round(8 * sx), Math.round(8 * sy));
            }

            CACHE.put(key, cp);
            return cp;
        } catch (Throwable ex) {
            ComDebug.log("PackPreview load error: " + ex);
            return null;
        } finally {
            try { if (packZip != null) packZip.close(); } catch (Throwable ignored) {}
            try { if (vanZip != null) vanZip.close(); } catch (Throwable ignored) {}
        }
    }

    private static void scanDirFlags(File dir, CachedPack cp) {
        File[] list = dir.listFiles();
        if (list == null) return;
        for (File f : list) {
            if (f.isDirectory()) {
                scanDirFlags(f, cp);
            } else {
                String p = f.getPath().replace('\\', '/').toLowerCase();
                if (p.endsWith(".png.mcmeta") && p.contains("textures/")) cp.hasAnimations = true;
                if (p.contains("lightmap/") && p.endsWith(".png")) cp.hasLightmap = true;
                if (p.contains("assets/minecraft/sounds/") && p.endsWith(".ogg")) cp.hasSounds = true;
            }
        }
    }

    private static BufferedImage readImg(ZipFile packZip, File packDir, ZipFile vanZip, String path, boolean cropSquareTop) {
        BufferedImage img = null;
        try {
            if (packZip != null) {
                ZipEntry e = packZip.getEntry(path);
                if (e != null) {
                    InputStream in = packZip.getInputStream(e);
                    try { img = ImageIO.read(in); } finally { in.close(); }
                }
            } else if (packDir != null && packDir.isDirectory()) {
                File f = new File(packDir, path);
                if (f.isFile()) {
                    FileInputStream in = new FileInputStream(f);
                    try { img = ImageIO.read(in); } finally { in.close(); }
                }
            }
            if (img == null && vanZip != null) {
                ZipEntry e = vanZip.getEntry(path);
                if (e != null) {
                    InputStream in = vanZip.getInputStream(e);
                    try { img = ImageIO.read(in); } finally { in.close(); }
                }
            }
            if (img != null && cropSquareTop && img.getHeight() > img.getWidth()) {
                img = img.getSubimage(0, 0, img.getWidth(), img.getWidth());
            }
        } catch (Throwable ignored) {
        }
        return img;
    }

    private static boolean isFullyTransparent(BufferedImage img) {
        if (img == null) return true;
        int w = img.getWidth();
        int h = img.getHeight();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (((img.getRGB(x, y) >>> 24) & 0xFF) != 0) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int uploadSub(BufferedImage sheet, int x, int y, int w, int h) {
        if (sheet == null || w <= 0 || h <= 0 || x < 0 || y < 0 || x + w > sheet.getWidth() || y + h > sheet.getHeight()) {
            return -1;
        }
        return uploadImg(sheet.getSubimage(x, y, w, h));
    }

    private static int uploadImg(BufferedImage img) {
        if (img == null) return -1;
        int w = img.getWidth();
        int h = img.getHeight();
        int[] pixels = new int[w * h];
        img.getRGB(0, 0, w, h, pixels, 0, w);
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        for (int p : pixels) {
            buf.put((byte) ((p >> 16) & 0xFF));
            buf.put((byte) ((p >> 8) & 0xFF));
            buf.put((byte) (p & 0xFF));
            buf.put((byte) ((p >> 24) & 0xFF));
        }
        buf.flip();
        int id = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
        return id;
    }
}