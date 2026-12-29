package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.hud.HudElement;
import dev.elistrr.com.render.ClientAssets;
import dev.elistrr.com.render.ComGL;
import dev.elistrr.com.render.VanillaFont;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TabPreview {
    private static final String[] NAMES = {"Alex", "Casey", "Jamie", "Jordan", "Morgan", "Quinn", "Riley", "Robin", "Sam", "Taylor"};
    private static final int[] PINGS = {38, 118, 186, 52, 95, 224, 142, 310, 64, 79};
    private static final String HEADER = "Com Client";
    private static final String FOOTER = "Example Tab List";
    private static final int OWN_PING = 24;
    private static final int COLUMNS_17 = 3;
    private static final int ROWS_17 = 5;
    private static final int COLUMN_W_17 = 100;

    private TabPreview() {
    }

    public static void render(HudElement el, int scaledW, int scaledH) {
        ModuleConfigs.TabEditorConfig cfg = TabEditorState.cfg();
        el.setScale(cfg.scale);
        float s = cfg.scale;
        float grow = Math.max(1.0f, VanillaFont.fit(s) / s);
        boolean is17 = cfg.use1710Design || "1.7.10".equals(ComRuntime.getMcVersion());
        String own = NickHiderState.getLocalPlayerName();
        if (own == null || own.isEmpty()) {
            own = "Steve";
        }
        List<String> names = playerNames(own, cfg.moveSelfToTop);

        float maxNameW = 0.0f;
        for (String name : names) {
            maxNameW = Math.max(maxNameW, layoutWidth(name, s, grow));
        }
        boolean heads = !is17 && cfg.displayPlayerHead;
        boolean header = !is17 && !cfg.disableHeader;
        boolean footer = !is17 && !cfg.disableFooter;
        float pingW = cfg.hidePing ? 4.0f : (cfg.displayPingAsNumber ? 28.0f * grow : 13.0f);
        int cols = is17 ? COLUMNS_17 : 1;
        int rows = is17 ? ROWS_17 : names.size();
        float colW = is17 ? COLUMN_W_17 : maxNameW + (heads ? 9.0f : 0.0f) + pingW;
        if (header) {
            colW = Math.max(colW, layoutWidth(HEADER, s, grow));
        }
        if (footer) {
            colW = Math.max(colW, layoutWidth(FOOTER, s, grow));
        }
        float boxW = cols * colW;
        float boxH = rows * 9.0f + 1.0f + (header ? 10.0f : 0.0f) + (footer ? 10.0f : 0.0f);

        float x = cfg.lockToVanillaPosition ? (scaledW - boxW * s) * 0.5f : el.getX(scaledW, boxW * s);
        float y = cfg.lockToVanillaPosition ? 10.0f : el.getY(scaledH, boxH * s);
        x = Math.max(0.0f, Math.min(x, scaledW - boxW * s));
        y = Math.max(0.0f, Math.min(y, scaledH - boxH * s));
        el.setRenderedBounds(x, y, boxW * s, boxH * s);

        GL11.glPushMatrix();
        GL11.glTranslatef(ComGL.snapPx(x), ComGL.snapPx(y), 0.0f);
        float pixelScale = ComGL.beginScaled(s);
        try {
            float top = 0.0f;
            if (header) {
                drawLine(HEADER, top, boxW, TabEditorState.parseArgb(cfg.headerColor, 0x80000000), 0xFF9BB4E8);
                top += 10.0f;
            }
            ComGL.drawRect(-1.0f, top - 1.0f, boxW + 2.0f, rows * 9.0f + 1.0f, TabEditorState.parseArgb(cfg.backgroundColor, 0x80000000));
            for (int i = 0; i < cols * rows; i++) {
                float sx = (i % cols) * colW;
                float sy = top + (i / cols) * 9.0f;
                String name = i < names.size() ? names.get(i) : null;
                drawSlot(cfg, name, name != null && name.equals(own), sx, sy, colW, is17, heads);
            }
            if (footer) {
                drawLine(FOOTER, top + rows * 9.0f + 1.0f, boxW, TabEditorState.parseArgb(cfg.footerColor, 0x80000000), 0xFFAAAAAA);
            }
        } finally {
            ComGL.endScaled(pixelScale);
            GL11.glPopMatrix();
        }
    }

    private static float layoutWidth(String text, float s, float grow) {
        return VanillaFont.getWidth(text, s) / VanillaFont.fit(s) * grow;
    }

    private static List<String> playerNames(String own, boolean ownFirst) {
        List<String> names = new ArrayList<String>();
        for (String name : NAMES) {
            if (!name.equals(own)) {
                names.add(name);
            }
        }
        if (!ownFirst) {
            names.add(own);
        }
        Collections.sort(names);
        if (ownFirst) {
            names.add(0, own);
        }
        return names;
    }

    private static int pingOf(String name) {
        for (int i = 0; i < NAMES.length; i++) {
            if (NAMES[i].equals(name)) {
                return PINGS[i];
            }
        }
        return OWN_PING;
    }

    private static void drawLine(String text, float y, float boxW, int bg, int color) {
        ComGL.drawRect(-1.0f, y - 1.0f, boxW + 2.0f, 10.0f, bg);
        VanillaFont.drawString(text, (boxW - VanillaFont.getWidth(text, 1.0f)) * 0.5f, y + VanillaFont.centered(1.0f), 1.0f, color, true);
    }

    private static void drawSlot(ModuleConfigs.TabEditorConfig cfg, String name, boolean own, float x, float y, float w, boolean is17, boolean heads) {
        int ping = own ? OWN_PING : pingOf(name);
        boolean highlight = own && cfg.highlightOwnName;
        int ownCol = TabEditorState.parseArgb(cfg.ownNameColor, 0xFFFF0000);
        int row = TabEditorState.parseArgb(cfg.rowColor, 0x20FFFFFF);
        if (highlight) {
            row = (ownCol >>> 24) > 200 ? (0x66000000 | (ownCol & 0x00FFFFFF)) : ownCol;
        } else if (name != null && cfg.usePingColorForRow) {
            row = TabEditorState.getPingRowTint(ping);
        }
        ComGL.drawRect(x, y, is17 ? w - 1.0f : w, 8.0f, row);
        if (name == null) {
            return;
        }
        float tx = x;
        if (heads) {
            ClientAssets.drawHead((name.hashCode() & 1) != 0, tx, y, 8.0f, 1.0f);
            tx += 9.0f;
        }
        VanillaFont.drawString(name, tx, y + VanillaFont.centered(1.0f), 1.0f, highlight ? (0xFF000000 | ownCol) : 0xFFFFFFFF, cfg.addShadowForName);
        if (cfg.hidePing || (cfg.hidePingIfOver500 && ping > 500)) {
            return;
        }
        float right = x + w - (is17 ? 1.0f : 0.0f);
        if (cfg.displayPingAsNumber) {
            String text = String.valueOf(ping);
            VanillaFont.drawString(text, right - VanillaFont.getWidth(text, 1.0f) - 1.0f, y + VanillaFont.centered(1.0f), 1.0f, TabEditorState.getPingColor(ping), cfg.pingNumberShadow);
        } else {
            drawPingBars(right - 11.0f, y, ping);
        }
    }

    public static void drawPingBars(float x, float y, int ping) {
        int row = ping < 0 ? 5 : (ping < 150 ? 0 : (ping < 300 ? 1 : (ping < 600 ? 2 : (ping < 1000 ? 3 : 4))));
        int tex = ClientAssets.texture("assets/minecraft/textures/gui/icons.png");
        if (tex > 0) {
            float v = (176.0f + row * 8.0f) / 256.0f;
            ClientAssets.drawTexture(tex, x, y, 10.0f, 8.0f, 0.0f, v, 10.0f / 256.0f, v + 8.0f / 256.0f, 1.0f);
        }
    }
}