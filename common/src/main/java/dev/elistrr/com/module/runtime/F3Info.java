package dev.elistrr.com.module.runtime;

import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.render.ComGL;
import dev.elistrr.com.render.VanillaFont;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.Locale;

public final class F3Info {
    private static final Object[] XYZ = {int.class, int.class, int.class};
    private static final Mc.M LIGHT = Mc.m("adm.b", "ahb.b", Mc.V18 ? new Object[]{"ads", "cj"} : new Object[]{"ahn", int.class, int.class, int.class});
    private static final Mc.F SKY = Mc.f("ads.a", "ahn.a");
    private static final Mc.F BLOCK = Mc.f("ads.b", "ahn.b");
    private static final Mc.F ENTITIES = Mc.f("adm.f", "ahb.e");
    private static final Mc.M ENTITY_INFO = Mc.m("bfr.g", "bma.e");
    private static final Mc.F HIT_ENTITY = Mc.f("auh.d", "azu.g");
    private static final Mc.F HIT_TYPE = Mc.f("auh.a", "azu.a");
    private static final Mc.F HIT_POS = Mc.f("auh.e", "azu.b");
    private static final Mc.F HIT_X = Mc.f("auh.a", "azu.b");
    private static final Mc.F HIT_Y = Mc.f("auh.a", "azu.c");
    private static final Mc.F HIT_Z = Mc.f("auh.a", "azu.d");
    private static final Mc.M POS_X = Mc.m("df.n", "azu.b");
    private static final Mc.M POS_Y = Mc.m("df.o", "azu.b");
    private static final Mc.M POS_Z = Mc.m("df.p", "azu.b");
    private static final Mc.M STATE_AT = Mc.m("adm.p", "ahb.a", Mc.V18 ? new Object[]{"cj"} : XYZ);
    private static final Mc.M STATE_BLOCK = Mc.m("alz.c", "aji.F");
    private static final Mc.M BLOCK_NAME = Mc.m("afh.f", "aji.F");
    private static final Mc.M ENTITY_NAME = Mc.m("pk.e_", "sa.b_");
    private static final Mc.F PROFILER = Mc.f("ave.A", "bao.z");
    private static final Mc.F PROFILER_ON = Mc.f("nt.a", "qi.a");
    private static final Mc.F SECTION = Mc.f("ave.aR", "bao.aD");
    private static final Mc.M DATA = Mc.m("nt.b", "qi.b", String.class);
    private static final Mc.F PART_PCT = Mc.f("nt$a.a", "qj.a");
    private static final Mc.F TOTAL_PCT = Mc.f("nt$a.b", "qj.b");
    private static final Mc.F PART_NAME = Mc.f("nt$a.c", "qj.c");
    private static final Mc.M PART_COLOR = Mc.m("nt$a.a", "qj.a");
    private static String gpu = null;
    private static long updatedMs = 0L;
    private static String light = "";
    private static String entities = "";
    private static String target = "";

    private F3Info() {
    }

    public static void addPlayer(List<String> lines, boolean preview) {
        refresh();
        lines.add("Light: " + (preview && light.isEmpty() ? "12 (15 sky, 12 block)" : light));
    }

    public static void addChunk(List<String> lines) {
        int x = (int) Math.floor(ModuleSnapshots.posX);
        int y = (int) Math.floor(ModuleSnapshots.posY);
        int z = (int) Math.floor(ModuleSnapshots.posZ);
        lines.add("Chunk: " + (x & 15) + " " + (y & 15) + " " + (z & 15) + " in " + (x >> 4) + " " + (y >> 4) + " " + (z >> 4));
    }

    public static void addEntities(List<String> lines, boolean preview) {
        refresh();
        lines.add("Entities: " + (preview && entities.isEmpty() ? "12/40" : entities));
    }

    public static void addDisplay(List<String> lines) {
        if (gpu == null) {
            String raw = GL11.glGetString(GL11.GL_RENDERER);
            int slash = raw == null ? -1 : raw.indexOf('/');
            gpu = raw == null ? "unknown" : slash > 0 ? raw.substring(0, slash).trim() : raw;
        }
        lines.add("Display: " + Display.getWidth() + "x" + Display.getHeight());
        lines.add("GPU: " + gpu);
    }

    public static void addTarget(List<String> lines, boolean preview) {
        refresh();
        if (!target.isEmpty()) {
            lines.add("Looking at: " + target);
        } else if (preview) {
            lines.add("Looking at: Grass Block (10, 63, -4)");
        }
    }

    private static void refresh() {
        long now = System.currentTimeMillis();
        if (now - updatedMs < 100L) {
            return;
        }
        updatedMs = now;
        light = "";
        entities = "";
        target = "";
        Object mc = Mc.instance();
        Object world = Mc.WORLD.get(mc);
        if (world == null || Mc.PLAYER.get(mc) == null) {
            return;
        }
        int x = (int) Math.floor(ModuleSnapshots.posX);
        int y = Math.max(0, Math.min(255, (int) Math.floor(ModuleSnapshots.posY)));
        int z = (int) Math.floor(ModuleSnapshots.posZ);
        int sky = lightAt(world, SKY.get(null), x, y, z);
        int block = lightAt(world, BLOCK.get(null), x, y, z);
        light = Math.max(sky, block) + " (" + sky + " sky, " + block + " block)";

        List<?> loaded = (List<?>) ENTITIES.get(world);
        String info = ENTITY_INFO.callString(Mc.RENDER_GLOBAL.get(mc));
        int slash = info.indexOf('/');
        String shown = slash > 3 ? info.substring(3, slash).trim() : "";
        entities = (shown.isEmpty() ? "" : shown + "/") + (loaded == null ? 0 : loaded.size());

        Object hit = Mc.MOUSE_OVER.get(mc);
        if (hit == null) {
            return;
        }
        Object entity = HIT_ENTITY.get(hit);
        if (entity != null) {
            target = NickHiderState.transformText(ENTITY_NAME.callString(entity));
            return;
        }
        Object type = HIT_TYPE.get(hit);
        if (!(type instanceof Enum) || !isBlockHit((Enum<?>) type)) {
            return;
        }
        Object found;
        int bx;
        int by;
        int bz;
        if (Mc.V18) {
            Object pos = HIT_POS.get(hit);
            if (pos == null) {
                return;
            }
            bx = POS_X.callInt(pos);
            by = POS_Y.callInt(pos);
            bz = POS_Z.callInt(pos);
            found = STATE_BLOCK.call(STATE_AT.call(world, pos));
        } else {
            bx = HIT_X.getInt(hit);
            by = HIT_Y.getInt(hit);
            bz = HIT_Z.getInt(hit);
            found = STATE_AT.call(world, Integer.valueOf(bx), Integer.valueOf(by), Integer.valueOf(bz));
        }
        if (found != null) {
            target = BLOCK_NAME.callString(found) + " (" + bx + ", " + by + ", " + bz + ")";
        }
    }

    private static boolean isBlockHit(Enum<?> type) {
        return type.ordinal() == 1;
    }

    private static int lightAt(Object world, Object kind, int x, int y, int z) {
        if (Mc.V18) {
            return LIGHT.callInt(world, kind, Mc.create("cj", "cj", XYZ, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z)));
        }
        return LIGHT.callInt(world, kind, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(z));
    }

    public static boolean replacesPieChart() {
        return F3DisplayState.isEnabled();
    }

    public static void renderPieChart(Object mc) {
        ModuleConfigs.F3DisplayConfig cfg = F3DisplayState.cfg();
        Object profiler = PROFILER.get(mc);
        if (!cfg.pieChart || profiler == null || !PROFILER_ON.getBool(profiler)) {
            return;
        }
        List<?> data = (List<?>) DATA.call(profiler, String.valueOf(SECTION.get(mc)));
        if (data == null || data.isEmpty()) {
            return;
        }
        int dw = Mc.DISPLAY_W.getInt(mc);
        int dh = Mc.DISPLAY_H.getInt(mc);
        float s = cfg.pieChartScale * 2.0f;
        float vw = dw * 0.5f;
        float vh = dh * 0.5f;
        float radius = 60.0f * s;
        float textScale = Math.max(0.4f, s);
        float lineH = 9.0f * textScale;
        List<?> parts = data.subList(1, data.size());
        float textH = (parts.size() + 1) * lineH;
        float boxW = Math.max(radius * 2.0f, 150.0f * textScale) + 12.0f;
        float x = vw - boxW - 6.0f;
        float cy = vh - textH - radius - 14.0f;
        float cx = x + boxW * 0.5f;
        ComGL.beginOverlayF(vw, vh, dw, dh);
        try {
            if (cfg.showBackground) {
                ComGL.drawRect(x, cy - radius - 6.0f, boxW, radius * 2.0f + textH + 16.0f, 0x70000000);
            }
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            double start = 0.0;
            for (int i = 0; i < parts.size(); i++) {
                Object part = parts.get(i);
                double pct = PART_PCT.getDouble(part);
                int steps = Math.max(1, (int) (pct / 2.0));
                ComGL.color(0xFF000000 | PART_COLOR.callInt(part));
                GL11.glBegin(GL11.GL_TRIANGLE_FAN);
                GL11.glVertex2f(cx, cy);
                for (int k = steps; k >= 0; k--) {
                    double a = (start + pct * k / steps) * Math.PI * 2.0 / 100.0;
                    GL11.glVertex2f(cx + (float) Math.sin(a) * radius, cy - (float) Math.cos(a) * radius);
                }
                GL11.glEnd();
                start += pct;
            }
            int label = HudRenderer.parseArgb(cfg.labelColor, 0xFFFFFFFF);
            float ty = cy + radius + 6.0f;
            Object root = data.get(0);
            drawPieRow(String.valueOf(PART_NAME.get(root)), root, x + 6.0f, x + boxW - 6.0f, ty, textScale, label, cfg);
            for (int i = 0; i < parts.size(); i++) {
                Object part = parts.get(i);
                ty += lineH;
                String name = String.valueOf(PART_NAME.get(part));
                String prefix = "unspecified".equals(name) ? "[?] " : "[" + (i + 1) + "] ";
                int col = cfg.pieUseLabelColor ? label : 0xFF000000 | PART_COLOR.callInt(part);
                drawPieRow(prefix + name, part, x + 6.0f, x + boxW - 6.0f, ty, textScale, col, cfg);
            }
        } finally {
            ComGL.endOverlay();
        }
    }

    private static void drawPieRow(String name, Object part, float left, float right, float y, float scale, int argb, ModuleConfigs.F3DisplayConfig cfg) {
        VanillaFont.drawString(name, left, y, scale, argb, cfg.textShadow);
        String pct = String.format(Locale.US, "%.1f%%", Double.valueOf(PART_PCT.getDouble(part)));
        if (cfg.showGlobalPct) {
            pct += String.format(Locale.US, " / %.1f%%", Double.valueOf(TOTAL_PCT.getDouble(part)));
        }
        VanillaFont.drawString(pct, right - VanillaFont.getWidth(pct, scale), y, scale, argb, cfg.textShadow);
    }
}