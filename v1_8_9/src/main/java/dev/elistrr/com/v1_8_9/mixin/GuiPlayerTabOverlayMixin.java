package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.hud.HudElement;
import dev.elistrr.com.module.runtime.HudRenderer;
import dev.elistrr.com.module.runtime.TabEditorState;
import dev.elistrr.com.module.runtime.TabRows;
import dev.elistrr.com.render.SharpText;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;

@Mixin(targets = "awh", remap = false)
public abstract class GuiPlayerTabOverlayMixin {
    private static boolean comTabInit = false;
    private static Field fMc;
    private static Object cachedMc = null;
    private static Field fHeader;
    private static Field fFooter;
    private static Field fPlayer;
    private static Field fFont;
    private static Field fSendQueue;
    private static Field fMaxPlayers;
    private static Method mGetPlayerMap;
    private static Method mGetProfile;
    private static Method mGpGetName;
    private static Method mGpGetId;
    private static Method mGetPing;
    private static Method mGetSkin;
    private static Method mGetDisplayName;
    private static Method mGetTexMgr;
    private static Method mBindTex;
    private static Method mFrWidth;
    private static Method mFrDraw;
    private static Method mFrSplit;
    private static Method mDrawRect;
    private static Method mDrawTextured;
    private static Method mDrawScaledCustom;
    private static Method mObjScoreboard;
    private static Method mSbValue;
    private static Method mScoreVal;
    private static Method mBflColor;
    private static Method mBflEnableAlpha;
    private static Method mBflEnableBlend;
    private static Method mBflBlendSep;
    private static Object iconsTex;
    private static Method mGetName;
    private static Field fIngame;
    private static Method mGetTabName;

    private static void ensureReflect() throws Exception {
        if (comTabInit) {
            return;
        }
        Class<?> awh = Class.forName("awh");
        Class<?> ave = Class.forName("ave");
        Class<?> avp = Class.forName("avp");
        Class<?> avn = Class.forName("avn");
        Class<?> bew = Class.forName("bew");
        Class<?> bcy = Class.forName("bcy");
        Class<?> bdc = Class.forName("bdc");
        Class<?> bmj = Class.forName("bmj");
        Class<?> jy = Class.forName("jy");
        Class<?> eu = Class.forName("eu");
        Class<?> auk = Class.forName("auk");
        Class<?> auo = Class.forName("auo");
        Class<?> aum = Class.forName("aum");
        Class<?> bfl = Class.forName("bfl");
        fMc = awh.getDeclaredField("f");
        fMc.setAccessible(true);
        fHeader = awh.getDeclaredField("i");
        fHeader.setAccessible(true);
        fFooter = awh.getDeclaredField("h");
        fFooter.setAccessible(true);
        fPlayer = ave.getField("h");
        fFont = ave.getField("k");
        fIngame = ave.getField("q");
        fSendQueue = bew.getField("a");
        fMaxPlayers = bcy.getField("a");
        mGetPlayerMap = bcy.getMethod("d");
        mGetProfile = bdc.getMethod("a");
        Class<?> gpCls = Class.forName("com.mojang.authlib.GameProfile");
        mGpGetName = gpCls.getMethod("getName");
        mGpGetId = gpCls.getMethod("getId");
        mGetPing = bdc.getMethod("c");
        mGetSkin = bdc.getMethod("g");
        mGetName = bew.getMethod("e_");
        mGetDisplayName = eu.getMethod("d");
        mGetTexMgr = ave.getMethod("P");
        mBindTex = bmj.getMethod("a", jy);
        mFrWidth = avn.getMethod("a", String.class);
        mFrDraw = avn.getMethod("a", String.class, float.class, float.class, int.class, boolean.class);
        mFrSplit = avn.getMethod("c", String.class, int.class);
        mDrawRect = avp.getMethod("a", int.class, int.class, int.class, int.class, int.class);
        mDrawTextured = avp.getMethod("b", int.class, int.class, int.class, int.class, int.class, int.class);
        mDrawScaledCustom = avp.getMethod("a", int.class, int.class, float.class, float.class, int.class, int.class, int.class, int.class, float.class, float.class);
        mObjScoreboard = auk.getMethod("a");
        mSbValue = auo.getMethod("c", String.class, auk);
        mScoreVal = aum.getMethod("c");
        mBflColor = bfl.getMethod("c", float.class, float.class, float.class, float.class);
        mBflEnableAlpha = bfl.getMethod("d");
        mBflEnableBlend = bfl.getMethod("l");
        mBflBlendSep = bfl.getMethod("a", int.class, int.class, int.class, int.class);
        Field fIcons = avp.getDeclaredField("d");
        fIcons.setAccessible(true);
        iconsTex = fIcons.get(null);
        mGetTabName = awh.getMethod("a", bdc);
        comTabInit = true;
    }

    @Inject(method = "a(ILauo;Lauk;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comRenderPlayerList(int width, @Coerce Object scoreboard, @Coerce Object objective, CallbackInfo ci) {
        if (!TabEditorState.isEnabled()) {
            return;
        }
        ci.cancel();
        renderTabInternal(this, width, scoreboard, objective);
    }

    private static void renderTabInternal(Object self, int width, Object scoreboard, Object objective) {
        try {
            ensureReflect();
            ModuleConfigs.TabEditorConfig cfg = TabEditorState.cfg();
            Object mc = fMc.get(self);
            cachedMc = mc;
            Object player = fPlayer.get(mc);
            Object fr = fFont.get(mc);
            if (player == null || fr == null) return;
            Object nh = fSendQueue.get(player);
            if (nh == null) return;
            Object header = cfg.use1710Design || cfg.disableHeader ? null : fHeader.get(self);
            Object footer = cfg.use1710Design || cfg.disableFooter ? null : fFooter.get(self);
            if (!TabRows.isFresh(player, objective, header, footer, Integer.valueOf(width))) {
                try {
                    fillRows(self, player, fr, nh, objective, cfg);
                    fillLines(TabRows.HEADER, header, fr, width);
                    fillLines(TabRows.FOOTER, footer, fr, width);
                } catch (Exception ex) {
                    TabRows.drop();
                    throw ex;
                }
            }
            List<TabRows.Row> list = TabRows.ROWS;

            int bgCol = TabEditorState.parseArgb(cfg.backgroundColor, 0x80000000);
            int hdrCol = TabEditorState.parseArgb(cfg.headerColor, 0x80000000);
            int ftrCol = TabEditorState.parseArgb(cfg.footerColor, 0x80000000);
            int baseRowCol = TabEditorState.parseArgb(cfg.rowColor, 0x20FFFFFF);

            int maxNameW = TabRows.nameWidth;
            int maxScoreW = TabRows.scoreWidth;

            float s = cfg.scale;
            float ratio = dev.elistrr.com.render.VanillaFont.fit(s, org.lwjgl.opengl.Display.getWidth() / (float) width) / s;
            float grow = Math.max(1.0f, ratio);
            boolean is17 = cfg.use1710Design;
            int count = list.size();
            int totalSlots;
            int rows;
            int cols;
            int colW;
            if (is17) {
                int srvMax = Math.max(1, fMaxPlayers.getInt(nh));
                totalSlots = Math.max(count, Math.min(80, srvMax));
                rows = totalSlots;
                cols = 1;
                while (rows > 20) {
                    cols++;
                    rows = (totalSlots + cols - 1) / cols;
                }
                colW = Math.min(150, 300 / cols);
            } else {
                totalSlots = count;
                rows = count;
                cols = 1;
                while (rows > 20) {
                    cols++;
                    rows = (count + cols - 1) / cols;
                }
                boolean heads = cfg.displayPlayerHead;
                int pingSpace = cfg.hidePing ? 4 : (cfg.displayPingAsNumber ? (int) Math.ceil(28 * grow) : 13);
                colW = Math.min((int) Math.ceil((maxNameW + maxScoreW) * grow) + (heads ? 9 : 0) + pingSpace, (width - 50) / cols);
            }

            List<TabRows.Line> headerLines = TabRows.HEADER;
            List<TabRows.Line> footerLines = TabRows.FOOTER;
            int hdrMaxW = (int) Math.ceil(TabRows.widest(headerLines) * grow);
            int ftrMaxW = (int) Math.ceil(TabRows.widest(footerLines) * grow);
            int gridW = cols * colW + (is17 ? 0 : (cols - 1) * 5);
            int boxW = Math.max(gridW, Math.max(hdrMaxW, ftrMaxW));
            int hdrH = headerLines.isEmpty() ? 0 : (headerLines.size() * 9 + 1);
            int bodyH = rows * 9 + 1;
            int ftrH = footerLines.isEmpty() ? 0 : (footerLines.size() * 9 + 1);
            int boxH = hdrH + bodyH + ftrH;

            HudElement el = HudRenderer.findElement("tab_editor");
            float drawX = (width - boxW * s) * 0.5f;
            float drawY = 10.0f;
            if (el != null) {
                el.setScale(cfg.scale);
                if (!cfg.lockToVanillaPosition) {
                    drawX = el.getX(width, boxW * s);
                    drawY = el.getY(heightFallback(width), boxH * s);
                }
                el.setRenderedBounds(drawX, drawY, boxW * s, boxH * s);
            }

            GL11.glPushMatrix();
            try {
                GL11.glTranslatef(drawX, drawY, 0.0f);
                GL11.glScalef(s, s, 1.0f);
                float px = SharpText.snapOrigin();
                SharpText text = new SharpText();
                mBflEnableBlend.invoke(null);
                mBflBlendSep.invoke(null, Integer.valueOf(770), Integer.valueOf(771), Integer.valueOf(1), Integer.valueOf(0));
                int curY = 0;
                if (!headerLines.isEmpty()) {
                    mDrawRect.invoke(null, Integer.valueOf(-1), Integer.valueOf(curY - 1), Integer.valueOf(boxW + 1), Integer.valueOf(curY + headerLines.size() * 9), Integer.valueOf(hdrCol));
                    for (int i = 0; i < headerLines.size(); i++) {
                        TabRows.Line line = headerLines.get(i);
                        text.add(line.text, (boxW - line.width * ratio) * 0.5f, curY + i * 9, 0xFFFFFFFF, true);
                    }
                    curY += headerLines.size() * 9 + 1;
                }

                int gridLeft = (boxW - gridW) / 2;
                mDrawRect.invoke(null, Integer.valueOf(gridLeft - 1), Integer.valueOf(curY - 1), Integer.valueOf(gridLeft + gridW + 1), Integer.valueOf(curY + rows * 9), Integer.valueOf(bgCol));

                Object tm = mGetTexMgr.invoke(mc);
                for (int i = 0; i < totalSlots; i++) {
                    int col = is17 ? (i % cols) : (i / rows);
                    int row = is17 ? (i / cols) : (i % rows);
                    int sx = gridLeft + col * (is17 ? colW : (colW + 5));
                    int sy = curY + row * 9;
                    TabRows.Row info = i < count ? list.get(i) : null;
                    int ping = info == null ? 0 : info.ping;
                    boolean isSelf = info != null && info.self;
                    int rCol;
                    if (isSelf && cfg.highlightOwnName) {
                        int ownC = TabEditorState.parseArgb(cfg.ownNameColor, 0x66FF0000);
                        int oa = (ownC >>> 24) & 0xFF;
                        rCol = oa > 200 ? ((0x66 << 24) | (ownC & 0x00FFFFFF)) : ownC;
                    } else if (info != null && cfg.usePingColorForRow) {
                        rCol = TabEditorState.getPingRowTint(ping);
                    } else {
                        rCol = baseRowCol;
                    }
                    mDrawRect.invoke(null, Integer.valueOf(sx), Integer.valueOf(sy), Integer.valueOf(sx + colW - (is17 ? 1 : 0)), Integer.valueOf(sy + 8), Integer.valueOf(rCol));

                    if (info == null) continue;
                    mBflColor.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
                    mBflEnableAlpha.invoke(null);
                    mBflEnableBlend.invoke(null);
                    mBflBlendSep.invoke(null, Integer.valueOf(770), Integer.valueOf(771), Integer.valueOf(1), Integer.valueOf(0));

                    int tx = sx;
                    if (!is17 && cfg.displayPlayerHead) {
                        Object skin = info.skin;
                        if (skin != null) {
                            mBindTex.invoke(tm, skin);
                            mDrawScaledCustom.invoke(null, Integer.valueOf(tx), Integer.valueOf(sy), Float.valueOf(8.0f), Float.valueOf(8.0f), Integer.valueOf(8), Integer.valueOf(8), Integer.valueOf(8), Integer.valueOf(8), Float.valueOf(64.0f), Float.valueOf(64.0f));
                            mDrawScaledCustom.invoke(null, Integer.valueOf(tx), Integer.valueOf(sy), Float.valueOf(40.0f), Float.valueOf(8.0f), Integer.valueOf(8), Integer.valueOf(8), Integer.valueOf(8), Integer.valueOf(8), Float.valueOf(64.0f), Float.valueOf(64.0f));
                        }
                        tx += 9;
                    }

                    int nameCol = 0xFFFFFFFF;
                    if (isSelf && cfg.highlightOwnName) {
                        nameCol = TabEditorState.parseArgb(cfg.ownNameColor, 0xFFFF0000) | 0xFF000000;
                    }
                    text.add(info.shown, tx, sy, nameCol, cfg.addShadowForName);

                    if (info.score != null) {
                        float rightPad = cfg.hidePing ? 2 : (cfg.displayPingAsNumber ? 26 * grow : 12);
                        text.add(info.score, sx + colW - rightPad - info.scoreWidth * ratio, sy, 0xFFFFFF, true);
                    }

                    if (!cfg.hidePing && (!cfg.hidePingIfOver500 || ping <= 500)) {
                        if (cfg.displayPingAsNumber) {
                            text.add(info.pingText, sx + colW - info.pingWidth * ratio - 1.0f, sy, TabEditorState.getPingColor(ping), cfg.pingNumberShadow);
                        } else {
                            int barIdx = ping < 0 ? 5 : (ping < 150 ? 0 : (ping < 300 ? 1 : (ping < 600 ? 2 : (ping < 1000 ? 3 : 4))));
                            mBflColor.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
                            mBindTex.invoke(tm, iconsTex);
                            mDrawTextured.invoke(self, Integer.valueOf(sx + colW - 11 - (is17 ? 1 : 0)), Integer.valueOf(sy), Integer.valueOf(0), Integer.valueOf(176 + barIdx * 8), Integer.valueOf(10), Integer.valueOf(8));
                        }
                    }
                }

                curY += rows * 9 + 1;
                if (!footerLines.isEmpty()) {
                    mDrawRect.invoke(null, Integer.valueOf(-1), Integer.valueOf(curY - 1), Integer.valueOf(boxW + 1), Integer.valueOf(curY + footerLines.size() * 9), Integer.valueOf(ftrCol));
                    for (int i = 0; i < footerLines.size(); i++) {
                        TabRows.Line line = footerLines.get(i);
                        text.add(line.text, (boxW - line.width * ratio) * 0.5f, curY + i * 9, 0xFFFFFFFF, true);
                    }
                }
                mBflColor.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
                mBflEnableAlpha.invoke(null);
                text.draw(new dev.elistrr.com.v1_8_9.GameFont(fr, mFrDraw), boxW, boxH, px);
            } finally {
                GL11.glPopMatrix();
            }
        } catch (Throwable ex) {
            ComDebug.log("1.8.9 tab editor error: " + ex);
        }
    }

    private static int widthOf(Object fr, String text) throws Exception {
        return ((Integer) mFrWidth.invoke(fr, text)).intValue();
    }

    private static void fillLines(List<TabRows.Line> out, Object component, Object fr, int width) throws Exception {
        if (component == null) {
            return;
        }
        String full = String.valueOf(mGetDisplayName.invoke(component));
        for (Object line : (List<?>) mFrSplit.invoke(fr, full, Integer.valueOf(width - 50))) {
            String text = String.valueOf(line);
            out.add(new TabRows.Line(text, widthOf(fr, text)));
        }
    }

    private static void fillRows(Object self, Object player, Object fr, Object nh, Object objective, ModuleConfigs.TabEditorConfig cfg) throws Exception {
        Collection<?> infos = (Collection<?>) mGetPlayerMap.invoke(nh);
        if (infos == null) {
            return;
        }
        String selfName = String.valueOf(mGetName.invoke(player));
        Object board = objective == null ? null : mObjScoreboard.invoke(objective);
        int top = 0;
        for (Object info : infos) {
            if (info == null) continue;
            Object profile = mGetProfile.invoke(info);
            Object name = profile == null ? null : mGpGetName.invoke(profile);
            TabRows.Row row = new TabRows.Row();
            row.name = name == null ? "" : String.valueOf(name);
            row.shown = String.valueOf(mGetTabName.invoke(self, info));
            if (cfg.hideHypixelNpc && TabEditorState.isHypixelNpc(row.name, row.shown, profile == null ? null : (java.util.UUID) mGpGetId.invoke(profile))) {
                continue;
            }
            row.self = row.name.equalsIgnoreCase(selfName);
            if (row.self && cfg.moveSelfToTop) {
                TabRows.ROWS.add(top++, row);
            } else if (TabRows.ROWS.size() < 80) {
                TabRows.ROWS.add(row);
            } else {
                continue;
            }
            row.ping = ((Integer) mGetPing.invoke(info)).intValue();
            row.pingText = String.valueOf(Math.max(0, row.ping));
            row.pingWidth = widthOf(fr, row.pingText);
            row.skin = mGetSkin.invoke(info);
            Object score = board == null || row.name.isEmpty() ? null : mSbValue.invoke(board, row.name, objective);
            if (score != null) {
                String value = String.valueOf(mScoreVal.invoke(score));
                row.score = "\u00a7e" + value;
                row.scoreWidth = widthOf(fr, row.score);
                TabRows.scoreWidth = Math.max(TabRows.scoreWidth, widthOf(fr, " " + value));
            }
            TabRows.nameWidth = Math.max(TabRows.nameWidth, widthOf(fr, row.shown));
        }
        while (TabRows.ROWS.size() > 80) {
            TabRows.ROWS.remove(TabRows.ROWS.size() - 1);
        }
    }

    private static int heightFallback(int scaledW) {
        try {
            if (cachedMc != null) {
                Object sr = Class.forName("avr").getConstructor(Class.forName("ave")).newInstance(cachedMc);
                return ((Integer) Class.forName("avr").getMethod("b").invoke(sr)).intValue();
            }
        } catch (Throwable ignored) {
        }
        return Math.max(240, scaledW * 9 / 16);
    }
}