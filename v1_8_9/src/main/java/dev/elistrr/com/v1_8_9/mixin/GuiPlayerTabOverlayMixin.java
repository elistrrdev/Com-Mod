package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.hud.HudElement;
import dev.elistrr.com.module.runtime.HudRenderer;
import dev.elistrr.com.module.runtime.TabEditorState;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Mixin(targets = "awh", remap = false)
public abstract class GuiPlayerTabOverlayMixin {
    private static boolean comTabInit = false;
    private static Field fMc;
    private static Object cachedMc = null;
    private static Object cachedSelf = null;
    private static int cachedWidth = 0;
    private static Object cachedScoreboard = null;
    private static Object cachedObjective = null;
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
        cachedSelf = this;
        cachedWidth = width;
        cachedScoreboard = scoreboard;
        cachedObjective = objective;
        TabEditorState.hasLiveTablist = true;
        if (TabEditorState.liveEditorRenderer == null) {
            TabEditorState.liveEditorRenderer = new Runnable() {
                @Override
                public void run() {
                    if (cachedSelf != null && cachedMc != null) {
                        renderTabInternal(cachedSelf, cachedWidth, cachedScoreboard, cachedObjective);
                    }
                }
            };
        }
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
            Collection<?> rawCol = (Collection<?>) mGetPlayerMap.invoke(nh);
            if (rawCol == null) return;
            String selfName = String.valueOf(mGetName.invoke(player));

            List<Object> list = new ArrayList<Object>(rawCol.size());
            List<Object> selfEntries = new ArrayList<Object>();
            for (Object info : rawCol) {
                if (info == null) continue;
                Object gp = mGetProfile.invoke(info);
                Object gpNameObj = gp == null ? null : mGpGetName.invoke(gp);
                String rawName = gpNameObj == null ? "" : String.valueOf(gpNameObj);
                java.util.UUID gpId = gp == null ? null : (java.util.UUID) mGpGetId.invoke(gp);
                String disp = String.valueOf(mGetTabName.invoke(self, info));
                if (cfg.hideHypixelNpc && TabEditorState.isHypixelNpc(rawName, disp, gpId)) {
                    continue;
                }
                if (cfg.moveSelfToTop && rawName.equalsIgnoreCase(selfName)) {
                    selfEntries.add(info);
                } else {
                    list.add(info);
                }
            }
            if (!selfEntries.isEmpty()) {
                list.addAll(0, selfEntries);
            }
            if (list.size() > 80) {
                list = new ArrayList<Object>(list.subList(0, 80));
            }

            int bgCol = TabEditorState.parseArgb(cfg.backgroundColor, 0x80000000);
            int hdrCol = TabEditorState.parseArgb(cfg.headerColor, 0x80000000);
            int ftrCol = TabEditorState.parseArgb(cfg.footerColor, 0x80000000);
            int baseRowCol = TabEditorState.parseArgb(cfg.rowColor, 0x20FFFFFF);

            int maxNameW = 0;
            int maxScoreW = 0;
            for (Object info : list) {
                String disp = String.valueOf(mGetTabName.invoke(self, info));
                int w = ((Integer) mFrWidth.invoke(fr, disp)).intValue();
                if (w > maxNameW) maxNameW = w;
                if (objective != null) {
                    Object gp = mGetProfile.invoke(info);
                    Object gpNameObj = gp == null ? null : mGpGetName.invoke(gp);
                    if (gpNameObj != null) {
                        Object sb = mObjScoreboard.invoke(objective);
                        Object sc = mSbValue.invoke(sb, String.valueOf(gpNameObj), objective);
                        if (sc != null) {
                            int sw = ((Integer) mFrWidth.invoke(fr, " " + mScoreVal.invoke(sc))).intValue();
                            if (sw > maxScoreW) maxScoreW = sw;
                        }
                    }
                }
            }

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
                int pingSpace = cfg.hidePing ? 4 : (cfg.displayPingAsNumber ? 28 : 13);
                colW = Math.min(maxNameW + (heads ? 9 : 0) + maxScoreW + pingSpace, (width - 50) / cols);
            }

            List<?> headerLines = null;
            List<?> footerLines = null;
            int hdrMaxW = 0;
            int ftrMaxW = 0;
            if (!is17 && !cfg.disableHeader) {
                Object hdr = fHeader.get(self);
                if (hdr != null) {
                    String s = String.valueOf(mGetDisplayName.invoke(hdr));
                    headerLines = (List<?>) mFrSplit.invoke(fr, s, Integer.valueOf(width - 50));
                    for (Object l : headerLines) {
                        int lw = ((Integer) mFrWidth.invoke(fr, String.valueOf(l))).intValue();
                        if (lw > hdrMaxW) hdrMaxW = lw;
                    }
                }
            }
            if (!is17 && !cfg.disableFooter) {
                Object ftr = fFooter.get(self);
                if (ftr != null) {
                    String s = String.valueOf(mGetDisplayName.invoke(ftr));
                    footerLines = (List<?>) mFrSplit.invoke(fr, s, Integer.valueOf(width - 50));
                    for (Object l : footerLines) {
                        int lw = ((Integer) mFrWidth.invoke(fr, String.valueOf(l))).intValue();
                        if (lw > ftrMaxW) ftrMaxW = lw;
                    }
                }
            }

            int gridW = cols * colW + (is17 ? 0 : (cols - 1) * 5);
            int boxW = Math.max(gridW, Math.max(hdrMaxW, ftrMaxW));
            int hdrH = headerLines == null ? 0 : (headerLines.size() * 9 + 1);
            int bodyH = rows * 9 + 1;
            int ftrH = footerLines == null ? 0 : (footerLines.size() * 9 + 1);
            int boxH = hdrH + bodyH + ftrH;

            HudElement el = HudRenderer.findElement("tab_editor");
            float s = cfg.scale;
            float drawX = (width - boxW * s) * 0.5f;
            float drawY = 10.0f;
            if (el != null) {
                el.setScale(s);
                if (!cfg.lockToVanillaPosition) {
                    drawX = el.getX(width);
                    drawY = el.getY(heightFallback(width));
                }
                el.setRenderedBounds(drawX, drawY, boxW * s, boxH * s);
            }

            GL11.glPushMatrix();
            try {
                GL11.glTranslatef(drawX, drawY, 0.0f);
                GL11.glScalef(s, s, 1.0f);
                mBflEnableBlend.invoke(null);
                mBflBlendSep.invoke(null, Integer.valueOf(770), Integer.valueOf(771), Integer.valueOf(1), Integer.valueOf(0));
                int curY = 0;
                if (headerLines != null) {
                    mDrawRect.invoke(null, Integer.valueOf(-1), Integer.valueOf(curY - 1), Integer.valueOf(boxW + 1), Integer.valueOf(curY + headerLines.size() * 9), Integer.valueOf(hdrCol));
                    for (int i = 0; i < headerLines.size(); i++) {
                        String line = String.valueOf(headerLines.get(i));
                        int lw = ((Integer) mFrWidth.invoke(fr, line)).intValue();
                        mFrDraw.invoke(fr, line, Float.valueOf((boxW - lw) * 0.5f), Float.valueOf(curY + i * 9), Integer.valueOf(0xFFFFFFFF), Boolean.TRUE);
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
                    int ping = 0;
                    Object info = i < list.size() ? list.get(i) : null;
                    String rawName = "";
                    if (info != null) {
                        ping = ((Integer) mGetPing.invoke(info)).intValue();
                        Object gp = mGetProfile.invoke(info);
                        Object gpNameObj = gp == null ? null : mGpGetName.invoke(gp);
                        rawName = gpNameObj == null ? "" : String.valueOf(gpNameObj);
                    }
                    boolean isSelf = info != null && rawName.equalsIgnoreCase(selfName);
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
                        Object skin = mGetSkin.invoke(info);
                        if (skin != null) {
                            mBindTex.invoke(tm, skin);
                            mDrawScaledCustom.invoke(null, Integer.valueOf(tx), Integer.valueOf(sy), Float.valueOf(8.0f), Float.valueOf(8.0f), Integer.valueOf(8), Integer.valueOf(8), Integer.valueOf(8), Integer.valueOf(8), Float.valueOf(64.0f), Float.valueOf(64.0f));
                            mDrawScaledCustom.invoke(null, Integer.valueOf(tx), Integer.valueOf(sy), Float.valueOf(40.0f), Float.valueOf(8.0f), Integer.valueOf(8), Integer.valueOf(8), Integer.valueOf(8), Integer.valueOf(8), Float.valueOf(64.0f), Float.valueOf(64.0f));
                        }
                        tx += 9;
                    }

                    String disp = String.valueOf(mGetTabName.invoke(self, info));
                    int nameCol = 0xFFFFFFFF;
                    if (isSelf && cfg.highlightOwnName) {
                        nameCol = TabEditorState.parseArgb(cfg.ownNameColor, 0xFFFF0000) | 0xFF000000;
                    }
                    mFrDraw.invoke(fr, disp, Float.valueOf(tx), Float.valueOf(sy), Integer.valueOf(nameCol), Boolean.valueOf(cfg.addShadowForName));

                    if (objective != null && !rawName.isEmpty()) {
                        Object sb = mObjScoreboard.invoke(objective);
                        Object sc = mSbValue.invoke(sb, rawName, objective);
                        if (sc != null) {
                            String scoreTxt = "\u00a7e" + mScoreVal.invoke(sc);
                            int sw = ((Integer) mFrWidth.invoke(fr, scoreTxt)).intValue();
                            int rightPad = cfg.hidePing ? 2 : (cfg.displayPingAsNumber ? 26 : 12);
                            mFrDraw.invoke(fr, scoreTxt, Float.valueOf(sx + colW - rightPad - sw), Float.valueOf(sy), Integer.valueOf(0xFFFFFF), Boolean.TRUE);
                        }
                    }

                    if (!cfg.hidePing && (!cfg.hidePingIfOver500 || ping <= 500)) {
                        if (cfg.displayPingAsNumber) {
                            String pStr = String.valueOf(Math.max(0, ping));
                            int pw = ((Integer) mFrWidth.invoke(fr, pStr)).intValue();
                            mFrDraw.invoke(fr, pStr, Float.valueOf(sx + colW - pw - 1), Float.valueOf(sy), Integer.valueOf(TabEditorState.getPingColor(ping)), Boolean.valueOf(cfg.pingNumberShadow));
                        } else {
                            int barIdx = ping < 0 ? 5 : (ping < 150 ? 0 : (ping < 300 ? 1 : (ping < 600 ? 2 : (ping < 1000 ? 3 : 4))));
                            mBflColor.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
                            mBindTex.invoke(tm, iconsTex);
                            mDrawTextured.invoke(self, Integer.valueOf(sx + colW - 11 - (is17 ? 1 : 0)), Integer.valueOf(sy), Integer.valueOf(0), Integer.valueOf(176 + barIdx * 8), Integer.valueOf(10), Integer.valueOf(8));
                        }
                    }
                }

                curY += rows * 9 + 1;
                if (footerLines != null) {
                    mDrawRect.invoke(null, Integer.valueOf(-1), Integer.valueOf(curY - 1), Integer.valueOf(boxW + 1), Integer.valueOf(curY + footerLines.size() * 9), Integer.valueOf(ftrCol));
                    for (int i = 0; i < footerLines.size(); i++) {
                        String line = String.valueOf(footerLines.get(i));
                        int lw = ((Integer) mFrWidth.invoke(fr, line)).intValue();
                        mFrDraw.invoke(fr, line, Float.valueOf((boxW - lw) * 0.5f), Float.valueOf(curY + i * 9), Integer.valueOf(0xFFFFFFFF), Boolean.TRUE);
                    }
                }
            } finally {
                GL11.glPopMatrix();
            }
        } catch (Throwable ex) {
            ComDebug.log("1.8.9 tab editor error: " + ex);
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