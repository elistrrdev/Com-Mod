package dev.elistrr.com.render;

import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.security.CodeSource;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class ClientAssets {
    private static final String[] MC_MAIN_CLASSES = {"ave", "bao"};
    private static final String[] VERSIONS = {"1.8.9", "1.7.10"};
    private static final Map<String, Integer> TEXTURES = new HashMap<String, Integer>();

    private ClientAssets() {
    }

    public static BufferedImage image(String path) {
        for (File jar : clientJars()) {
            try (ZipFile zf = new ZipFile(jar)) {
                ZipEntry entry = zf.getEntry(path);
                if (entry == null) {
                    continue;
                }
                try (InputStream in = zf.getInputStream(entry)) {
                    BufferedImage img = ImageIO.read(in);
                    if (img != null) {
                        return img;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    public static int texture(String path) {
        Integer cached = TEXTURES.get(path);
        if (cached == null) {
            BufferedImage img = image(path);
            cached = Integer.valueOf(img == null ? -1 : ComGL.uploadRgbaImage(img, false));
            TEXTURES.put(path, cached);
        }
        return cached.intValue();
    }

    public static boolean drawHead(boolean alex, float x, float y, float size, float alpha) {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
        try {
            int tex = headTexture(alex);
            if (tex <= 0) {
                return false;
            }
            drawTexture(tex, x, y, size, size, 0.0f, 0.0f, 1.0f, 1.0f, alpha);
            return true;
        } finally {
            GL11.glPopAttrib();
        }
    }

    public static void drawTexture(int tex, float x, float y, float w, float h, float u0, float v0, float u1, float v1, float alpha) {
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, alpha * ComGL.getFade());
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(u0, v0);
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(u0, v1);
        GL11.glVertex2f(x, y + h);
        GL11.glTexCoord2f(u1, v1);
        GL11.glVertex2f(x + w, y + h);
        GL11.glTexCoord2f(u1, v0);
        GL11.glVertex2f(x + w, y);
        GL11.glEnd();
    }

    private static int headTexture(boolean alex) {
        String key = alex ? "head:alex" : "head:steve";
        Integer cached = TEXTURES.get(key);
        if (cached == null) {
            BufferedImage skin = image("assets/minecraft/textures/entity/" + (alex ? "alex" : "steve") + ".png");
            if (skin == null && alex) {
                return headTexture(false);
            }
            cached = Integer.valueOf(skin == null || skin.getWidth() < 64 || skin.getHeight() < 32 ? -1 : ComGL.uploadRgbaImage(cropHead(skin), false));
            TEXTURES.put(key, cached);
        }
        return cached.intValue();
    }

    private static BufferedImage cropHead(BufferedImage skin) {
        BufferedImage head = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                int hat = skin.getRGB(40 + x, 8 + y);
                head.setRGB(x, y, 0xFF000000 | ((hat >>> 24) > 128 ? hat : skin.getRGB(8 + x, 8 + y)));
            }
        }
        return head;
    }

    private static Set<File> clientJars() {
        Set<File> jars = new LinkedHashSet<File>();
        for (String name : MC_MAIN_CLASSES) {
            try {
                Class<?> cls = Class.forName(name, false, ClientAssets.class.getClassLoader());
                CodeSource cs = cls.getProtectionDomain() == null ? null : cls.getProtectionDomain().getCodeSource();
                if (cs != null && cs.getLocation() != null) {
                    addJar(jars, new File(cs.getLocation().toURI()));
                }
            } catch (Throwable ignored) {
            }
        }
        for (String entry : System.getProperty("java.class.path", "").split(File.pathSeparator)) {
            File f = new File(entry);
            for (String version : VERSIONS) {
                if (!f.getName().equals(version + ".jar")) {
                    continue;
                }
                addJar(jars, f);
                File versionsDir = f.getParentFile() == null ? null : f.getParentFile().getParentFile();
                for (String other : VERSIONS) {
                    addJar(jars, new File(versionsDir, other + File.separator + other + ".jar"));
                }
            }
        }
        return jars;
    }

    private static void addJar(Set<File> jars, File f) {
        if (f.isFile()) {
            jars.add(f);
        }
    }
}