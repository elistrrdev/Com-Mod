package dev.elistrr.com.module.runtime;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.nio.ByteBuffer;
import java.util.Base64;

public final class ServerAddressState {
    private static String address = "";
    private static String lastBase64 = null;
    private static int iconTexId = -1;
    private static boolean pendingDecode = false;
    private static String pendingBase64 = null;

    private ServerAddressState() {
    }

    public static void update(String nextAddress, String iconBase64) {
        address = nextAddress == null ? "" : nextAddress;
        String clean = (iconBase64 == null || iconBase64.isEmpty()) ? null : iconBase64;
        if (clean == null) {
            lastBase64 = null;
            pendingBase64 = null;
            pendingDecode = false;
            return;
        }
        if (!clean.equals(lastBase64)) {
            lastBase64 = clean;
            pendingBase64 = clean;
            pendingDecode = true;
        }
    }

    public static String getDisplayAddress(boolean preview) {
        if (address != null && !address.isEmpty()) {
            return address;
        }
        return preview ? "play.example.net" : "Singleplayer";
    }

    public static int getIconTextureId() {
        if (pendingDecode && pendingBase64 != null) {
            String b64 = pendingBase64;
            pendingDecode = false;
            pendingBase64 = null;
            decodeIconTexture(b64);
        }
        if (lastBase64 == null) {
            return -1;
        }
        return iconTexId;
    }

    private static void decodeIconTexture(String base64) {
        try {
            byte[] bytes = Base64.getDecoder().decode(base64.replaceAll("\\s+", ""));
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img == null || img.getWidth() <= 0 || img.getHeight() <= 0) {
                return;
            }
            int w = img.getWidth();
            int h = img.getHeight();
            int[] px = new int[w * h];
            img.getRGB(0, 0, w, h, px, 0, w);
            ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
            for (int i = 0; i < px.length; i++) {
                int p = px[i];
                buf.put((byte) ((p >>> 16) & 0xFF));
                buf.put((byte) ((p >>> 8) & 0xFF));
                buf.put((byte) (p & 0xFF));
                buf.put((byte) ((p >>> 24) & 0xFF));
            }
            buf.flip();
            if (iconTexId > 0) {
                GL11.glDeleteTextures(iconTexId);
            }
            iconTexId = GL11.glGenTextures();
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, iconTexId);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GL11.glPushClientAttrib(GL11.GL_CLIENT_PIXEL_STORE_BIT);
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
            GL11.glPopClientAttrib();
        } catch (Throwable ignored) {
            iconTexId = -1;
        }
    }
}