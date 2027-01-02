package dev.elistrr.com.cosmetics;

import dev.elistrr.com.module.runtime.Mc;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

public final class CosmeticRenderer {
    private static final float PIXEL = 0.0625f;
    private static final float SNEAK_LIFT = 25.0f;
    private static final float HELMET_GROW = 1.27f;
    private static final float CHESTPLATE = 1.1f;
    private static final Mc.F RENDERER = Mc.V18 ? Mc.f("bkt.a", "") : null;
    private static final Mc.F MODEL = Mc.f("bjl.f", "boh.i");
    private static final Mc.F HEAD = Mc.f("bbj.e", "bhm.c");
    private static final Mc.F BODY = Mc.f("bbj.g", "bhm.e");
    private static final Mc.F BEND = Mc.f("bct.f", "bix.f");
    private static final Mc.F CAPE_RENDERER = Mc.V18 ? Mc.f("bkp.a", "") : null;
    private static final Mc.M ATTACH = Mc.m("bct.c", "bix.c", float.class);
    private static final Mc.M INVISIBLE = Mc.m("pk.ax", "sa.ap");
    private static final Mc.M SNEAKING = Mc.m("pk.av", "sa.an");
    private static final Mc.M SPRINTING = Mc.m("pk.aw", "sa.ao");
    private static final Mc.F ON_GROUND = Mc.f("pk.C", "sa.D");
    private static final Mc.F INVENTORY = Mc.f("wn.bi", "yz.bm");
    private static final Mc.M ARMOR = Mc.m("wm.e", "yx.d", int.class);
    private static final Mc.F[] CHASE_FROM = {Mc.f("wn.bq", "yz.bu"), Mc.f("wn.br", "yz.bv"), Mc.f("wn.bs", "yz.bw")};
    private static final Mc.F[] CHASE_TO = {Mc.f("wn.bt", "yz.bx"), Mc.f("wn.bu", "yz.by"), Mc.f("wn.bv", "yz.bz")};
    private static final Mc.F[] POS_FROM = {Mc.f("pk.p", "sa.p"), Mc.f("pk.q", "sa.q"), Mc.f("pk.r", "sa.r")};
    private static final Mc.F[] POS_TO = {Mc.X, Mc.Y, Mc.Z};
    private static final Mc.F YAW_FROM = Mc.f("pr.aJ", "sv.aN");
    private static final Mc.F YAW_TO = Mc.f("pr.aI", "sv.aM");
    private static final Mc.F BOB_FROM = Mc.f("wn.bn", "yz.br");
    private static final Mc.F BOB_TO = Mc.f("wn.bo", "yz.bs");
    private static final Mc.F WALK_FROM = Mc.f("pk.L", "sa.O");
    private static final Mc.F WALK_TO = Mc.f("pk.M", "sa.P");
    private static final Flap FLAP = new Flap();

    static final class Flap {
        private double phase = 0.0;
        private double effort = 0.0;
        private long lastMs = 0L;

        void move(double wanted) {
            long now = System.currentTimeMillis();
            double dt = Math.min(0.1, (now - lastMs) / 1000.0);
            lastMs = now;
            effort += (wanted - effort) * Math.min(1.0, dt * 6.0);
            phase += dt * (1.6 + effort * 9.0);
        }

        float fold() {
            return (float) (Math.sin(phase) * (5.0 + effort * 13.0));
        }

        float tip() {
            return (float) (Math.sin(phase - 0.9) * (4.0 + effort * 9.0));
        }
    }

    private CosmeticRenderer() {
    }

    public static boolean hidesCape(Object player) {
        return Cosmetics.worn(Cosmetics.CAPES) != null && isSelf(player);
    }

    public static void holdVanillaCape(Object layer, Object player) {
        if (SNEAKING.callBool(player)) {
            GL11.glTranslatef(0.0f, 0.0f, -0.125f);
            bend(MODEL.get(CAPE_RENDERER.get(layer)));
            GL11.glTranslatef(0.0f, 0.0f, 0.125f);
            GL11.glRotatef(-SNEAK_LIFT, 1.0f, 0.0f, 0.0f);
        }
    }

    public static void dropVanillaPivot(Object player) {
        if (SNEAKING.callBool(player)) {
            GL11.glTranslatef(0.0f, -0.125f, 0.0f);
        }
    }

    private static void bend(Object model) {
        GL11.glTranslatef(0.0f, 0.2f, 0.0f);
        GL11.glRotatef((float) Math.toDegrees(BEND.getDouble(BODY.get(model))), 1.0f, 0.0f, 0.0f);
        GL11.glTranslatef(0.0f, PIXEL, 0.0f);
    }

    public static void render(Object source, Object player, float partial) {
        if (isSelf(player) && isWearing()) {
            draw(player, MODEL.get(Mc.V18 ? RENDERER.get(source) : source), partial);
        }
    }

    private static boolean isSelf(Object player) {
        return player != null && player == Mc.PLAYER.get(Mc.instance());
    }

    private static boolean isWearing() {
        return Cosmetics.worn(Cosmetics.CAPES) != null || Cosmetics.worn(Cosmetics.WINGS) != null || Cosmetics.worn(Cosmetics.HATS) != null;
    }

    private static void draw(Object player, Object model, float partial) {
        if (model == null || INVISIBLE.callBool(player)) {
            return;
        }
        boolean sneaking = SNEAKING.callBool(player);
        Object inventory = INVENTORY.get(player);
        boolean helmet = ARMOR.call(inventory, 3) != null;
        float back = ARMOR.call(inventory, 2) != null ? CHESTPLATE : 0.0f;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_POLYGON_BIT);
        try {
            GL13.glActiveTexture(GL13.GL_TEXTURE0);
            prepare(1.0f);
            Cosmetics.Item cape = Cosmetics.worn(Cosmetics.CAPES);
            if (cape != null && CosmeticTextures.bind(cape)) {
                GL11.glPushMatrix();
                if (sneaking && Mc.V18) {
                    bend(model);
                }
                GL11.glScalef(PIXEL, PIXEL, PIXEL);
                GL11.glTranslatef(0.0f, 0.0f, 2.0f + back);
                swing(player, partial, sneaking && !Mc.V18);
                CosmeticModels.drawCape();
                GL11.glPopMatrix();
            }
            if (sneaking && Mc.V18) {
                GL11.glPushMatrix();
                GL11.glTranslatef(0.0f, 0.2f, 0.0f);
            }
            Cosmetics.Item hat = Cosmetics.worn(Cosmetics.HATS);
            if (hat != null && CosmeticTextures.bind(hat)) {
                GL11.glPushMatrix();
                ATTACH.call(HEAD.get(model), PIXEL);
                GL11.glScalef(PIXEL, PIXEL, PIXEL);
                if (helmet) {
                    GL11.glTranslatef(0.0f, -4.0f, 0.0f);
                    GL11.glScalef(HELMET_GROW, HELMET_GROW, HELMET_GROW);
                    GL11.glTranslatef(0.0f, 4.0f, 0.0f);
                }
                drawHat(hat);
                GL11.glPopMatrix();
            }
            Cosmetics.Item wings = Cosmetics.worn(Cosmetics.WINGS);
            if (wings != null && CosmeticTextures.bind(wings)) {
                FLAP.move(ON_GROUND.getBool(player) ? (SPRINTING.callBool(player) ? 0.35 : 0.0) : 1.0);
                GL11.glPushMatrix();
                ATTACH.call(BODY.get(model), PIXEL);
                GL11.glScalef(PIXEL, PIXEL, PIXEL);
                CosmeticModels.drawWings(Cosmetics.value(wings), FLAP.fold(), FLAP.tip(), back);
                GL11.glPopMatrix();
            }
            if (sneaking && Mc.V18) {
                GL11.glPopMatrix();
            }
        } finally {
            GL11.glPopAttrib();
        }
    }

    static void prepare(float alpha) {
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.02f);
        GL11.glEnable(GL11.GL_NORMALIZE);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, alpha);
    }

    static void drawHat(Cosmetics.Item hat) {
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0f, -Cosmetics.value(hat), 0.0f);
        GL11.glEnable(GL11.GL_CULL_FACE);
        CosmeticModels.drawHat(hat);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }

    private static void swing(Object player, float partial, boolean sneaking) {
        double dx = mix(CHASE_FROM[0], CHASE_TO[0], player, partial) - mix(POS_FROM[0], POS_TO[0], player, partial);
        double dy = mix(CHASE_FROM[1], CHASE_TO[1], player, partial) - mix(POS_FROM[1], POS_TO[1], player, partial);
        double dz = mix(CHASE_FROM[2], CHASE_TO[2], player, partial) - mix(POS_FROM[2], POS_TO[2], player, partial);
        double yaw = Math.toRadians(mix(YAW_FROM, YAW_TO, player, partial));
        double sin = Math.sin(yaw);
        double cos = -Math.cos(yaw);
        double lift = Math.max(-6.0, Math.min(32.0, dy * 10.0));
        double forward = Math.max(0.0, Math.min(150.0, (dx * sin + dz * cos) * 100.0));
        double side = (dx * cos - dz * sin) * 100.0;
        lift += Math.sin(mix(WALK_FROM, WALK_TO, player, partial) * 6.0) * 32.0 * mix(BOB_FROM, BOB_TO, player, partial);
        if (sneaking) {
            lift += SNEAK_LIFT;
        }
        GL11.glRotatef((float) (6.0 + forward * 0.5 + lift), 1.0f, 0.0f, 0.0f);
        GL11.glRotatef((float) (side * 0.5), 0.0f, 0.0f, 1.0f);
        GL11.glRotatef((float) (side * -0.5), 0.0f, 1.0f, 0.0f);
        GL11.glRotatef(180.0f, 0.0f, 1.0f, 0.0f);
    }

    private static double mix(Mc.F from, Mc.F to, Object player, float partial) {
        double a = from.getDouble(player);
        return a + (to.getDouble(player) - a) * partial;
    }
}