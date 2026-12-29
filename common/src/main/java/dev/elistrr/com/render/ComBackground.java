package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.ComDebug;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;

final class ComBackground {
    private static final float[] STOPS = {0.0f, 0.24f, 0.60f, 1.0f};
    private static final int[] SHADE = {0xB80E1218, 0x850F1622, 0x780F1622, 0xD00E1014};
    private static boolean attempted = false;
    private static int texture = -1;
    private static float imageW = 1.0f;
    private static float imageH = 1.0f;

    private ComBackground() {
    }

    static void draw(float w, float h) {
        load();
        ComGL.drawRect(0.0f, 0.0f, w, h, ComConstants.COLOR_BG_BASE);
        if (texture > 0) {
            float scale = Math.max(w / imageW, h / imageH);
            float drawW = imageW * scale;
            float drawH = imageH * scale;
            ComGL.drawImage(texture, (w - drawW) * 0.5f, (h - drawH) * 0.5f, drawW, drawH);
        }
        for (int i = 0; i + 1 < STOPS.length; i++) {
            ComGL.drawVerticalGradient(0.0f, STOPS[i] * h, w, (STOPS[i + 1] - STOPS[i]) * h, SHADE[i], SHADE[i + 1]);
        }
    }

    private static void load() {
        if (attempted) {
            return;
        }
        attempted = true;
        try (InputStream in = ComBackground.class.getResourceAsStream("/assets/com/wallpaper.jpg")) {
            BufferedImage img = in == null ? null : ImageIO.read(in);
            if (img == null) {
                ComDebug.log("wallpaper not found");
                return;
            }
            imageW = img.getWidth();
            imageH = img.getHeight();
            texture = ComGL.uploadRgbaImage(img, true);
        } catch (Throwable ex) {
            ComDebug.log("wallpaper failed: " + ex);
        }
    }
}