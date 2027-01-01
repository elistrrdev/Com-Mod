package dev.elistrr.com.module.runtime;

import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.opengl.GL11;

import java.util.Arrays;

public final class WorldOverlays {
    private static final int RADIUS = 20;
    private static final int HEIGHT = 10;
    private static final int SIZE = RADIUS * 2 + 1;
    private static final int LAYERS = HEIGHT * 2 + 1;
    private static final int TOTAL = SIZE * SIZE * LAYERS;
    private static final int PER_TICK = 3500;
    private static final int WATER = 0;
    private static final int LAVA = 1;
    private static final int BARRIER = 2;
    private static final Mc.M STATE_AT = Mc.m("adm.p", "ahb.a", Mc.V18 ? new Object[]{"cj"} : new Object[]{int.class, int.class, int.class});
    private static final Mc.M STATE_BLOCK = Mc.m("alz.c", "aji.F");
    private static final Mc.M STATE_META = Mc.m("afh.c", "ahb.e", Mc.V18 ? new Object[]{"alz"} : new Object[]{int.class, int.class, int.class});
    private static final Mc.M BLOCK_BY_ID = Mc.m("afh.c", "aji.e", int.class);

    private static final Mc.C POS = Mc.c("cj", "cj", int.class, int.class, int.class);

    private static final Object[] BLOCKS = new Object[5];
    private static final int[] LISTS = new int[3];
    private static final int[][] FOUND = new int[3][512];
    private static final int[] COUNT = new int[3];
    private static final int[] HASH = new int[3];
    private static final int[] SHOWN = new int[3];
    private static Object scanWorld;
    private static boolean ready = false;
    private static int cursor = TOTAL;
    private static final boolean[] WANTED = new boolean[3];
    private static int originX;
    private static int originY;
    private static int originZ;
    private static int listX;
    private static int listY;
    private static int listZ;

    private WorldOverlays() {
    }

    private static boolean wants(int type) {
        if (!OverlayState.isEnabled()) {
            return false;
        }
        ModuleConfigs.OverlayConfig c = OverlayState.cfg();
        return type == WATER ? c.waterSourceOutline : type == LAVA ? c.lavaSourceOutline : c.barrierOutlines && Mc.V18;
    }

    static void forgetWorld() {
        scanWorld = null;
        ready = false;
    }

    public static void tick(Object world, Object player) {
        for (int type = 0; type < WANTED.length; type++) {
            WANTED[type] = wants(type);
        }
        if (world == null || player == null || !(WANTED[WATER] || WANTED[LAVA] || WANTED[BARRIER])) {
            Arrays.fill(SHOWN, 0);
            Arrays.fill(HASH, 0);
            cursor = TOTAL;
            scanWorld = null;
            ready = false;
            return;
        }
        if (ready && scanWorld == world) {
            return;
        }
        if (BLOCKS[0] == null) {
            int[] ids = {8, 9, 10, 11, 166};
            for (int i = 0; i < ids.length; i++) {
                BLOCKS[i] = i == 4 && !Mc.V18 ? null : BLOCK_BY_ID.call(null, Integer.valueOf(ids[i]));
            }
        }
        if (cursor >= TOTAL || scanWorld != world) {
            if (scanWorld != world) {
                Arrays.fill(SHOWN, 0);
                Arrays.fill(HASH, 0);
            }
            scanWorld = world;
            ready = false;
            cursor = 0;
            Arrays.fill(COUNT, 0);
            originX = (int) Math.floor(Mc.X.getDouble(player));
            originY = (int) Math.floor(Mc.Y.getDouble(player));
            originZ = (int) Math.floor(Mc.Z.getDouble(player));
        }
        int end = Math.min(TOTAL, cursor + PER_TICK);
        for (; cursor < end; cursor++) {
            int dx = cursor % SIZE - RADIUS;
            int dz = cursor / SIZE % SIZE - RADIUS;
            int dy = cursor / (SIZE * SIZE) - HEIGHT;
            int y = originY + dy;
            if (y < 0 || y > 255) {
                continue;
            }
            int type = typeAt(world, originX + dx, y, originZ + dz);
            if (type < 0) {
                continue;
            }
            if (type != BARRIER && y < 255 && typeAt(world, originX + dx, y + 1, originZ + dz) == type) {
                continue;
            }
            if (COUNT[type] >= FOUND[type].length) {
                FOUND[type] = Arrays.copyOf(FOUND[type], FOUND[type].length * 2);
            }
            FOUND[type][COUNT[type]++] = ((dx + 64) << 16) | ((dy + 64) << 8) | (dz + 64);
        }
        ready = cursor >= TOTAL;
    }

    private static int typeAt(Object world, int x, int y, int z) {
        Object block;
        Object state = null;
        if (Mc.V18) {
            Object pos = POS.create(Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z));
            state = STATE_AT.call(world, pos);
            block = state == null ? null : STATE_BLOCK.call(state);
        } else {
            block = STATE_AT.call(world, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z));
        }
        if (block == null) {
            return -1;
        }
        int type = block == BLOCKS[0] || block == BLOCKS[1] ? WATER : block == BLOCKS[2] || block == BLOCKS[3] ? LAVA : block == BLOCKS[4] ? BARRIER : -1;
        if (type < 0 || !WANTED[type]) {
            return -1;
        }
        if (type == BARRIER) {
            return type;
        }
        int meta = Mc.V18 ? STATE_META.callInt(block, state) : STATE_META.callInt(world, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z));
        return meta == 0 ? type : -1;
    }

    private static void publish() {
        boolean moved = listX != originX || listY != originY || listZ != originZ;
        for (int type = 0; type < 3; type++) {
            int hash = COUNT[type] * 31 + 7;
            for (int i = 0; i < COUNT[type]; i++) {
                hash = hash * 31 + FOUND[type][i];
            }
            if (!moved && hash == HASH[type]) {
                continue;
            }
            HASH[type] = hash;
            SHOWN[type] = COUNT[type];
            if (LISTS[type] == 0) {
                LISTS[type] = GL11.glGenLists(1);
            }
            GL11.glNewList(LISTS[type], GL11.GL_COMPILE);
            GL11.glBegin(GL11.GL_LINES);
            for (int i = 0; i < COUNT[type]; i++) {
                int v = FOUND[type][i];
                drawBox((v >> 16) - 64, ((v >> 8) & 0xFF) - 64, (v & 0xFF) - 64, type == BARRIER ? 1.0f : 0.9f, type == BARRIER);
            }
            GL11.glEnd();
            GL11.glEndList();
        }
        listX = originX;
        listY = originY;
        listZ = originZ;
        ready = false;
    }

    private static void drawBox(float x, float y, float z, float top, boolean full) {
        float y1 = y + top;
        float x1 = x + 1.0f;
        float z1 = z + 1.0f;
        ring(x, y1, z, x1, z1);
        if (full) {
            ring(x, y, z, x1, z1);
            GL11.glVertex3f(x, y, z);
            GL11.glVertex3f(x, y1, z);
            GL11.glVertex3f(x1, y, z);
            GL11.glVertex3f(x1, y1, z);
            GL11.glVertex3f(x1, y, z1);
            GL11.glVertex3f(x1, y1, z1);
            GL11.glVertex3f(x, y, z1);
            GL11.glVertex3f(x, y1, z1);
        }
    }

    private static void ring(float x, float y, float z, float x1, float z1) {
        GL11.glVertex3f(x, y, z);
        GL11.glVertex3f(x1, y, z);
        GL11.glVertex3f(x1, y, z);
        GL11.glVertex3f(x1, y, z1);
        GL11.glVertex3f(x1, y, z1);
        GL11.glVertex3f(x, y, z1);
        GL11.glVertex3f(x, y, z1);
        GL11.glVertex3f(x, y, z);
    }

    public static void renderWorld(double camX, double camY, double camZ) {
        if (ready) {
            publish();
        }
        if (SHOWN[WATER] + SHOWN[LAVA] + SHOWN[BARRIER] == 0) {
            return;
        }
        ModuleConfigs.OverlayConfig c = OverlayState.cfg();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT | GL11.GL_CURRENT_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(listX - camX, listY - camY, listZ - camZ);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDepthMask(false);
            draw(WATER, c.waterOutlineThickness, HudRenderer.parseArgb(c.waterOutlineColor, 0xFF0000FF));
            draw(LAVA, c.lavaOutlineThickness, HudRenderer.parseArgb(c.lavaOutlineColor, 0xFFFF5500));
            draw(BARRIER, 2, 0xFFFF4040);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    private static void draw(int type, int thickness, int argb) {
        if (SHOWN[type] == 0 || !wants(type)) {
            return;
        }
        GL11.glLineWidth(thickness);
        GL11.glColor4f(((argb >>> 16) & 0xFF) / 255.0f, ((argb >>> 8) & 0xFF) / 255.0f, (argb & 0xFF) / 255.0f, ((argb >>> 24) & 0xFF) / 255.0f);
        GL11.glCallList(LISTS[type]);
    }
}