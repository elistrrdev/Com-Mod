package dev.elistrr.com.cosmetics;

import dev.elistrr.com.account.AccountSkin;
import dev.elistrr.com.module.runtime.Mc;
import dev.elistrr.com.module.runtime.NickHiderState;
import dev.elistrr.com.render.ClientAssets;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.awt.image.BufferedImage;
import java.nio.FloatBuffer;

public final class CosmeticPreview {
    private static final Mc.M SESSION = Mc.m("ave.L", "bao.M");
    private static final Mc.M PLAYER_ID = Mc.m("avm.b", "bbs.b");
    private static final float PREVIEW_FOLD = 12.0f;
    private static final FloatBuffer LIGHT = BufferUtils.createFloatBuffer(4);
    private static final CosmeticRenderer.Flap FLAP = new CosmeticRenderer.Flap();
    private static BufferedImage shownSkin = null;
    private static int skinTexture = 0;
    private static boolean skinHasHat = false;
    private static BufferedImage steve = null;

    private CosmeticPreview() {
    }

    public static float fitting(float width, Cosmetics.Item wings) {
        return width / (250.0f * CosmeticModels.WING_SCALE * Math.max(1.0f, Cosmetics.value(wings)));
    }

    public static void draw(float x, float y, float pixel, float yaw, float pitch, float alpha, Cosmetics.Item hat, Cosmetics.Item wings) {
        AccountSkin account = NickHiderState.isEnabled() && NickHiderState.shouldHideSkin(true) ? null : AccountSkin.of(PLAYER_ID.callString(SESSION.call(Mc.instance())));
        BufferedImage skin = account == null ? defaultSkin() : account.image;
        boolean slim = account != null && account.slim;
        double time = System.currentTimeMillis() % 1000000L / 1000.0;
        float breath = (float) Math.sin(time * 1.7);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        try {
            lights();
            CosmeticRenderer.prepare(alpha);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
            GL11.glDepthMask(true);
            GL11.glClearDepth(1.0);
            GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
            GL11.glTranslatef(x, y, 0.0f);
            GL11.glScalef(pixel, pixel, -pixel);
            GL11.glRotatef(pitch, 1.0f, 0.0f, 0.0f);
            GL11.glRotatef(yaw, 0.0f, 1.0f, 0.0f);
            GL11.glTranslatef(0.0f, -8.0f, 0.0f);
            if (skin != null) {
                bindSkin(skin);
                player(skin, slim, breath);
            }
            Cosmetics.Item cape = Cosmetics.worn(Cosmetics.CAPES);
            if (cape != null && CosmeticTextures.bind(cape)) {
                GL11.glPushMatrix();
                GL11.glTranslatef(0.0f, 0.0f, 2.0f);
                GL11.glRotatef(7.0f + breath, 1.0f, 0.0f, 0.0f);
                GL11.glRotatef(180.0f, 0.0f, 1.0f, 0.0f);
                CosmeticModels.drawCape();
                GL11.glPopMatrix();
            }
            if (hat != null && CosmeticTextures.bind(hat)) {
                CosmeticRenderer.drawHat(hat);
            }
            if (wings != null && CosmeticTextures.bind(wings)) {
                FLAP.move(0.0);
                CosmeticModels.drawWings(Cosmetics.value(wings), FLAP.fold() + PREVIEW_FOLD, FLAP.tip(), 0.0f);
            }
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    private static BufferedImage defaultSkin() {
        if (steve == null) {
            steve = ClientAssets.image("assets/minecraft/textures/entity/steve.png");
        }
        return steve;
    }

    private static void bindSkin(BufferedImage skin) {
        if (skin != shownSkin) {
            if (skinTexture > 0) {
                GL11.glDeleteTextures(skinTexture);
            }
            int w = skin.getWidth();
            int h = skin.getHeight();
            int[] argb = skin.getRGB(0, 0, w, h, null, 0, w);
            skinTexture = CosmeticTextures.upload(CosmeticTextures.levels(argb, w, h), w, h, true, false);
            skinHasHat = false;
            for (int y = 0; y < w / 4; y++) {
                for (int i = w / 2; i < w; i++) {
                    skinHasHat |= (argb[y * w + i] >>> 24) < 128;
                }
            }
            shownSkin = skin;
        }
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, skinTexture);
    }

    private static void lights() {
        GL11.glEnable(GL11.GL_LIGHTING);
        for (int i = 0; i < 8; i++) {
            GL11.glDisable(GL11.GL_LIGHT0 + i);
        }
        GL11.glLightModel(GL11.GL_LIGHT_MODEL_AMBIENT, values(0.5f, 0.5f, 0.5f, 1.0f));
        light(GL11.GL_LIGHT0, 0.3f, -0.9f, 0.7f);
        light(GL11.GL_LIGHT1, -0.5f, -0.3f, 0.8f);
        GL11.glEnable(GL11.GL_COLOR_MATERIAL);
        GL11.glColorMaterial(GL11.GL_FRONT_AND_BACK, GL11.GL_AMBIENT_AND_DIFFUSE);
    }

    private static void light(int id, float x, float y, float z) {
        float length = (float) Math.sqrt(x * x + y * y + z * z);
        GL11.glEnable(id);
        GL11.glLight(id, GL11.GL_POSITION, values(x / length, y / length, z / length, 0.0f));
        GL11.glLight(id, GL11.GL_DIFFUSE, values(0.45f, 0.45f, 0.45f, 1.0f));
        GL11.glLight(id, GL11.GL_AMBIENT, values(0.0f, 0.0f, 0.0f, 1.0f));
        GL11.glLight(id, GL11.GL_SPECULAR, values(0.0f, 0.0f, 0.0f, 1.0f));
    }

    private static FloatBuffer values(float a, float b, float c, float d) {
        LIGHT.clear();
        LIGHT.put(a).put(b).put(c).put(d).flip();
        return LIGHT;
    }

    private static void player(BufferedImage skin, boolean slim, float breath) {
        boolean old = skin.getHeight() * 2 == skin.getWidth();
        float texH = old ? 32.0f : 64.0f;
        float armW = slim ? 3.0f : 4.0f;
        float armX = slim ? -2.0f : -3.0f;
        part(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, 0.0f, 0.0f, texH, 0.0f);
        part(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, 16.0f, 16.0f, texH, 0.0f);
        for (int layer = 0; layer < (old ? 1 : 2); layer++) {
            float grow = layer * 0.25f;
            float shift = layer * 16.0f;
            limb(-5.0f, 2.0f, -6.0f, 3.0f + breath, armX, -2.0f, armW, 40.0f, 16.0f + shift, texH, grow, false);
            limb(-2.0f, 12.0f, 6.0f, 0.0f, -2.0f, 0.0f, 4.0f, 0.0f, 16.0f + shift, texH, grow, false);
            if (old) {
                limb(-5.0f, 2.0f, 6.0f, 3.0f + breath, armX, -2.0f, armW, 40.0f, 16.0f, texH, grow, true);
                limb(-2.0f, 12.0f, -6.0f, 0.0f, -2.0f, 0.0f, 4.0f, 0.0f, 16.0f, texH, grow, true);
            } else {
                limb(5.0f, 2.0f, 6.0f, -3.0f - breath, -1.0f, -2.0f, armW, 32.0f + shift, 48.0f, texH, grow, false);
                limb(2.0f, 12.0f, -6.0f, 0.0f, -2.0f, 0.0f, 4.0f, layer == 0 ? 16.0f : 0.0f, 48.0f, texH, grow, false);
            }
        }
        if (!old) {
            part(-4.0f, 0.0f, -2.0f, 8.0f, 12.0f, 4.0f, 16.0f, 32.0f, texH, 0.25f);
        }
        if (skinHasHat) {
            part(-4.0f, -8.0f, -4.0f, 8.0f, 8.0f, 8.0f, 32.0f, 0.0f, texH, 0.5f);
        }
    }

    private static void limb(float pivotX, float pivotY, float swing, float spread, float x, float y, float w, float u, float v, float texH, float grow, boolean mirror) {
        GL11.glPushMatrix();
        if (mirror) {
            GL11.glScalef(-1.0f, 1.0f, 1.0f);
        }
        GL11.glTranslatef(pivotX, pivotY, 0.0f);
        GL11.glRotatef(spread, 0.0f, 0.0f, 1.0f);
        GL11.glRotatef(swing, 1.0f, 0.0f, 0.0f);
        part(x, y, -2.0f, w, 12.0f, 4.0f, u, v, texH, grow);
        GL11.glPopMatrix();
    }

    private static void part(float x, float y, float z, float w, float h, float d, float u, float v, float texH, float grow) {
        GL11.glBegin(GL11.GL_QUADS);
        CosmeticModels.box(x, y, z, w, h, d, u, v, 64.0f, texH, grow);
        GL11.glEnd();
    }
}