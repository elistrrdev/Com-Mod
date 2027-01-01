package dev.elistrr.com.render;

import dev.elistrr.com.module.runtime.Mc;

public final class PotionIcons {
    private static final String PATH = "textures/gui/container/inventory.png";
    private static final int COLUMNS = 8;
    private static final float CELL = 18.0f / 256.0f;
    private static final float TOP = 198.0f / 256.0f;
    private static final Mc.C LOCATION = Mc.c("jy", "bqx", String.class);
    private static final Mc.M FIND = Mc.m("bmj.b", "bqf.b", "jy|bqx");
    private static final Mc.M LOAD = Mc.m("bmj.a", "bqf.a", "jy|bqx");
    private static final Mc.M ID = Mc.m("bmk.b", "bqh.b");
    private static Object location = null;

    private PotionIcons() {
    }

    public static boolean draw(int icon, float x, float y, float size) {
        if (icon < 0 || icon >= COLUMNS * 3) {
            return false;
        }
        int texture = texture();
        if (texture <= 0) {
            return false;
        }
        float u = (icon % COLUMNS) * CELL;
        float v = TOP + (icon / COLUMNS) * CELL;
        ClientAssets.drawTexture(texture, x, y, size, size, u, v, u + CELL, v + CELL, 1.0f);
        return true;
    }

    private static int texture() {
        Object mc = Mc.instance();
        Object manager = mc == null ? null : Mc.TEXTURE_MANAGER.call(mc);
        if (location == null) {
            location = LOCATION.create(PATH);
        }
        if (manager != null && location != null) {
            Object found = FIND.call(manager, location);
            if (found == null) {
                LOAD.call(manager, location);
                found = FIND.call(manager, location);
            }
            Object id = found == null ? null : ID.call(found);
            if (id instanceof Integer) {
                return ((Integer) id).intValue();
            }
        }
        return ClientAssets.texture("assets/minecraft/" + PATH);
    }
}