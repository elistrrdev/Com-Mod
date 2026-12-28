package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.module.runtime.PackOrganizerState;
import dev.elistrr.com.module.runtime.PackPreviewRenderer;
import dev.elistrr.com.module.runtime.PackTextureEffects;
import dev.elistrr.com.render.ComGL;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.io.FileFilter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

@Mixin(targets = "bgf", remap = false)
public abstract class GuiScreenResourcePacksMixin {
    private static boolean comRpInit = false;
    private static Field fMc;
    private static Field fWidth;
    private static Field fHeight;
    private static Field fFont;
    private static Field fWorld;
    private static Field fAvail;
    private static Method mGetRepo;
    private static Method mGetDir;
    private static Method mEntryGetName;
    private static Method mEntryGetDesc;
    private static Method mFrDraw;
    private static Method mDrawRect;
    private static Method mDrawBackground;
    private static List<Object> comFullAvail = new ArrayList<Object>();
    private static List<File> comSubFolders = new ArrayList<File>();
    private static boolean comRebuilding = false;

    private static void ensureReflect() throws Exception {
        if (comRpInit) {
            return;
        }
        Class<?> bgf = Class.forName("bgf");
        Class<?> bdw = Class.forName("bdw");
        Class<?> bao = Class.forName("bao");
        Class<?> bbw = Class.forName("bbw");
        Class<?> bbu = Class.forName("bbu");
        Class<?> brc = Class.forName("brc");
        Class<?> brf = Class.forName("brf");
        fMc = bdw.getDeclaredField("k");
        fMc.setAccessible(true);
        fWidth = bdw.getField("l");
        fHeight = bdw.getField("m");
        fFont = bao.getField("l");
        fWorld = bao.getField("f");
        fAvail = bgf.getDeclaredField("g");
        fAvail.setAccessible(true);
        mGetRepo = bao.getMethod("R");
        mGetDir = brc.getMethod("d");
        mEntryGetName = brf.getMethod("d");
        mEntryGetDesc = brf.getMethod("e");
        mFrDraw = bbu.getMethod("a", String.class, int.class, int.class, int.class, boolean.class);
        mDrawRect = bbw.getMethod("a", int.class, int.class, int.class, int.class, int.class);
        mDrawBackground = bdw.getMethod("c", int.class);
        comRpInit = true;
    }

    @Inject(method = "b()V", at = @At("RETURN"), remap = false)
    private void comInitPackOrganizer(CallbackInfo ci) {
        if (!PackOrganizerState.isEnabled()) {
            return;
        }
        try {
            ensureReflect();
            comFullAvail.clear();
            PackOrganizerState.onSearchChanged = new Runnable() {
                @Override
                public void run() {
                    try {
                        applyFilter();
                    } catch (Throwable ignored) {
                    }
                }
            };
            applyFilter();
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 pack organizer init error: " + ex);
        }
    }

    @SuppressWarnings("unchecked")
    private void applyFilter() throws Exception {
        if (comRebuilding) return;
        comRebuilding = true;
        try {
            Object mc = fMc.get(this);
            Object repo = mGetRepo.invoke(mc);
            File rootDir = (File) mGetDir.invoke(repo);
            File activeDir = PackOrganizerState.getActiveDir(rootDir);
            List<Object> orig = (List<Object>) fAvail.get(this);
            if (comFullAvail.isEmpty() && orig != null && !orig.isEmpty()) {
                comFullAvail = new ArrayList<Object>(orig);
            }
            comSubFolders.clear();
            if (activeDir != null && activeDir.isDirectory()) {
                File[] dirs = activeDir.listFiles(new FileFilter() {
                    @Override
                    public boolean accept(File f) {
                        return PackOrganizerState.isFolder(f);
                    }
                });
                if (dirs != null) {
                    for (File d : dirs) {
                        if (PackOrganizerState.matchesSearch(d.getName(), "")) {
                            comSubFolders.add(d);
                        }
                    }
                }
            }
            List<Object> filtered = new ArrayList<Object>();
            Class<?> bgi = Class.forName("bgi");
            Method mGetEntry = bgi.getMethod("i");
            for (Object entry : comFullAvail) {
                if (entry == null) continue;
                String name = "";
                String desc = "";
                if (bgi.isInstance(entry)) {
                    Object re = mGetEntry.invoke(entry);
                    if (re != null) {
                        name = String.valueOf(mEntryGetName.invoke(re));
                        desc = String.valueOf(mEntryGetDesc.invoke(re));
                    }
                }
                if (!PackOrganizerState.matchesSearch(name, desc)) {
                    continue;
                }
                filtered.add(entry);
            }
            if (orig != null) {
                orig.clear();
                orig.addAll(filtered);
            }
        } finally {
            comRebuilding = false;
        }
    }

    @Redirect(
        method = "a(IIF)V",
        at = @At(value = "INVOKE", target = "Lbgf;c(I)V"),
        remap = false
    )
    private void comRedirectDrawBg(@Coerce Object self, int tint) {
        try {
            ensureReflect();
            if (PackOrganizerState.transparentBackground()) {
                Object mc = fMc.get(this);
                if (mc != null && fWorld.get(mc) != null) {
                    mDrawRect.invoke(null, Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(fWidth.getInt(this)), Integer.valueOf(fHeight.getInt(this)), Integer.valueOf(0x88000000));
                    return;
                }
            }
            mDrawBackground.invoke(self, Integer.valueOf(tint));
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(IIF)V", at = @At("RETURN"), remap = false)
    private void comDrawPackOrganizerOverlay(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!PackOrganizerState.isEnabled()) {
            if (PackOrganizerState.packPreviews()) {
                try {
                    ensureReflect();
                    renderHoveredPreview(fMc.get(this), mouseX, mouseY, fWidth.getInt(this), fHeight.getInt(this));
                } catch (Throwable ignored) {
                }
            }
            return;
        }
        try {
            ensureReflect();
            int sw = fWidth.getInt(this);
            int sh = fHeight.getInt(this);
            Object mc = fMc.get(this);
            Object fr = fFont.get(mc);
            if (fr == null) return;
            ModuleConfigs.PackOrganizerConfig cfg = PackOrganizerState.cfg();

            int sx = sw / 2 - 204;
            int sy = sh - 66;
            int sW = 196;
            int sH = 14;
            mDrawRect.invoke(null, Integer.valueOf(sx), Integer.valueOf(sy), Integer.valueOf(sx + sW), Integer.valueOf(sy + sH), Integer.valueOf(0xFF000000));
            ComGL.beginOverlay(sw, sh);
            try {
                ComGL.drawRoundedOutline(sx, sy, sW, sH, 0.0f, 0.8f, PackOrganizerState.searchFocused ? 0xFF759EE5 : 0xFFA0A0A0);
            } finally {
                ComGL.endOverlay();
            }
            String qTxt = PackOrganizerState.searchQuery.isEmpty()
                ? (PackOrganizerState.searchFocused ? "_" : "\u00a77Search...")
                : (PackOrganizerState.searchQuery + (PackOrganizerState.searchFocused && !PackOrganizerState.searchSelectedAll ? "_" : ""));
            if (PackOrganizerState.searchSelectedAll && PackOrganizerState.searchFocused) {
                int selW = Math.min(sW - 6, (int) dev.elistrr.com.render.VanillaFont.getWidth(PackOrganizerState.searchQuery, 1.0f) + 2);
                mDrawRect.invoke(null, Integer.valueOf(sx + 3), Integer.valueOf(sy + 2), Integer.valueOf(sx + 3 + selW), Integer.valueOf(sy + 12), Integer.valueOf(0x70759EE5));
            }
            mFrDraw.invoke(fr, qTxt, Integer.valueOf(sx + 4), Integer.valueOf(sy + 3), Integer.valueOf(0xFFFFFFFF), Boolean.TRUE);

            String[] labels = {"Clear Glass", "Show Incompatible Packs", "Colored String", "Transparent Background", "Pack Previews"};
            boolean[] vals = {cfg.clearGlass, cfg.showIncompatiblePacks, cfg.coloredString, cfg.transparentBackground, cfg.packPreviews};
            int tx = sw / 2 + 4;
            int baseTy = sh - 108;
            for (int i = 0; i < labels.length; i++) {
                int ty = baseTy + i * 12;
                int px = tx;
                int pw = 24;
                int ph = 9;
                int knob = vals[i] ? 0xFF39C16C : 0xFFCF3A55;
                int kx = vals[i] ? (px + 10) : px;
                mDrawRect.invoke(null, Integer.valueOf(px), Integer.valueOf(ty), Integer.valueOf(px + pw), Integer.valueOf(ty + ph), Integer.valueOf(0xFF2B3038));
                mDrawRect.invoke(null, Integer.valueOf(kx), Integer.valueOf(ty), Integer.valueOf(kx + 14), Integer.valueOf(ty + ph), Integer.valueOf(knob));
                String pt = vals[i] ? "ON" : "OFF";
                mFrDraw.invoke(fr, pt, Integer.valueOf(kx + 2), Integer.valueOf(ty + 1), Integer.valueOf(0xFFFFFFFF), Boolean.FALSE);
                mFrDraw.invoke(fr, labels[i], Integer.valueOf(px + pw + 5), Integer.valueOf(ty + 1), Integer.valueOf(0xFFDDDDDD), Boolean.TRUE);
            }

            if (!comSubFolders.isEmpty() || !PackOrganizerState.currentFolder.isEmpty()) {
                int fy = 36;
                int fx = sw / 2 - 204;
                if (!PackOrganizerState.currentFolder.isEmpty()) {
                    mDrawRect.invoke(null, Integer.valueOf(fx), Integer.valueOf(fy), Integer.valueOf(fx + 190), Integer.valueOf(fy + 14), Integer.valueOf(0xAA20242A));
                    mFrDraw.invoke(fr, "\u00a7e.. \u00a77Back to resourcepacks", Integer.valueOf(fx + 4), Integer.valueOf(fy + 3), Integer.valueOf(0xFFFFFFFF), Boolean.TRUE);
                    fy += 16;
                }
                for (int i = 0; i < Math.min(4, comSubFolders.size()); i++) {
                    File d = comSubFolders.get(i);
                    int[] counts = PackOrganizerState.countFolderContents(d);
                    mDrawRect.invoke(null, Integer.valueOf(fx), Integer.valueOf(fy), Integer.valueOf(fx + 190), Integer.valueOf(fy + 14), Integer.valueOf(0xAA20242A));
                    mFrDraw.invoke(fr, "\u00a7e[DIR] \u00a7f" + d.getName() + " \u00a77(" + counts[0] + "F/" + counts[1] + "P)", Integer.valueOf(fx + 4), Integer.valueOf(fy + 3), Integer.valueOf(0xFFFFFFFF), Boolean.TRUE);
                    fy += 16;
                }
            }

            if (cfg.packPreviews) {
                renderHoveredPreview(mc, mouseX, mouseY, sw, sh);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    private void renderHoveredPreview(Object mc, int mouseX, int mouseY, int sw, int sh) {
        try {
            Field fAvailList = Class.forName("bgf").getDeclaredField("i");
            fAvailList.setAccessible(true);
            Object availList = fAvailList.get(this);
            if (availList == null) return;
            Class<?> bcm = Class.forName("bcm");
            Field fLeft = bcm.getDeclaredField("e");
            Field fRight = bcm.getDeclaredField("d");
            Field fTop = bcm.getDeclaredField("b");
            Field fBot = bcm.getDeclaredField("c");
            Field fSlotH = bcm.getDeclaredField("f");
            Field fScroll = bcm.getDeclaredField("q");
            fLeft.setAccessible(true);
            fRight.setAccessible(true);
            fTop.setAccessible(true);
            fBot.setAccessible(true);
            fSlotH.setAccessible(true);
            fScroll.setAccessible(true);
            int left = fLeft.getInt(availList);
            int right = fRight.getInt(availList);
            int top = fTop.getInt(availList);
            int bot = fBot.getInt(availList);
            if (mouseX < left || mouseX > right || mouseY < top || mouseY > bot) return;
            int slotH = fSlotH.getInt(availList);
            float scroll = fScroll.getFloat(availList);
            int headerPad = 13;
            int relY = mouseY - top - headerPad + (int) scroll - 4;
            if (relY < 0) return;
            int idx = relY / slotH;
            List<Object> list = (List<Object>) fAvail.get(this);
            if (list == null || idx < 0 || idx >= list.size()) return;
            Object entry = list.get(idx);
            Class<?> bgi = Class.forName("bgi");
            if (!bgi.isInstance(entry)) return;
            Object re = bgi.getMethod("i").invoke(entry);
            if (re == null) return;
            Field fFile = Class.forName("brf").getDeclaredField("b");
            fFile.setAccessible(true);
            File packFile = (File) fFile.get(re);
            if (packFile == null || !packFile.exists()) return;
            int dw = Class.forName("bao").getField("d").getInt(mc);
            int dh = Class.forName("bao").getField("e").getInt(mc);
            float pw = Math.max(180.0f, right - left - 10.0f);
            float ph = slotH - 2.0f;
            float rowY = top + 4 - (int) scroll + idx * slotH + headerPad - 1.0f;
            float px = left + 2.0f;
            if (rowY < top || rowY + ph > bot + 2.0f) return;
            PackPreviewRenderer.renderPreview(packFile, px, rowY, pw, ph, sw, sh, dw, dh, mouseX, mouseY);
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(III)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comPackOrganizerClick(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (!PackOrganizerState.isEnabled() || button != 0) return;
        try {
            ensureReflect();
            int sw = fWidth.getInt(this);
            int sh = fHeight.getInt(this);
            int sx = sw / 2 - 204;
            int sy = sh - 66;
            if (mouseX >= sx && mouseX <= sx + 196 && mouseY >= sy && mouseY <= sy + 14) {
                PackOrganizerState.searchFocused = true;
                PackOrganizerState.searchSelectedAll = false;
                ci.cancel();
                return;
            }
            PackOrganizerState.searchFocused = false;
            PackOrganizerState.searchSelectedAll = false;

            ModuleConfigs.PackOrganizerConfig cfg = PackOrganizerState.cfg();
            int tx = sw / 2 + 4;
            int baseTy = sh - 108;
            for (int i = 0; i < 5; i++) {
                int ty = baseTy + i * 12;
                if (mouseX >= tx && mouseX <= tx + 160 && mouseY >= ty && mouseY <= ty + 10) {
                    playClickSound(fMc.get(this));
                    if (i == 0) {
                        cfg.clearGlass = !cfg.clearGlass;
                        PackTextureEffects.applyAll();
                        reloadChunks(fMc.get(this));
                    } else if (i == 1) {
                        cfg.showIncompatiblePacks = !cfg.showIncompatiblePacks;
                        applyFilter();
                    } else if (i == 2) {
                        cfg.coloredString = !cfg.coloredString;
                        PackTextureEffects.applyAll();
                        reloadChunks(fMc.get(this));
                    } else if (i == 3) {
                        cfg.transparentBackground = !cfg.transparentBackground;
                    } else if (i == 4) {
                        cfg.packPreviews = !cfg.packPreviews;
                    }
                    ComRuntime.getProfiles().saveDefaultStore();
                    ci.cancel();
                    return;
                }
            }

            if (!comSubFolders.isEmpty() || !PackOrganizerState.currentFolder.isEmpty()) {
                Object mc = fMc.get(this);
                File rootDir = (File) mGetDir.invoke(mGetRepo.invoke(mc));
                int fy = 36;
                int fx = sw / 2 - 204;
                if (!PackOrganizerState.currentFolder.isEmpty()) {
                    if (mouseX >= fx && mouseX <= fx + 190 && mouseY >= fy && mouseY <= fy + 14) {
                        PackOrganizerState.goUp();
                        applyFilter();
                        ci.cancel();
                        return;
                    }
                    fy += 16;
                }
                for (int i = 0; i < Math.min(4, comSubFolders.size()); i++) {
                    if (mouseX >= fx && mouseX <= fx + 190 && mouseY >= fy && mouseY <= fy + 14) {
                        PackOrganizerState.enterFolder(rootDir, comSubFolders.get(i));
                        applyFilter();
                        ci.cancel();
                        return;
                    }
                    fy += 16;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void playClickSound(Object mc) {
        if (mc == null) return;
        try {
            Object sh = Class.forName("bao").getMethod("X").invoke(mc);
            Object loc = Class.forName("bqx").getConstructor(String.class).newInstance("gui.button.press");
            Object rec = Class.forName("bso").getMethod("a", Class.forName("bqx"), float.class).invoke(null, loc, Float.valueOf(1.0f));
            Class.forName("btp").getMethod("a", Class.forName("bst")).invoke(sh, rec);
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 pack organizer sound error: " + ex);
        }
    }

    private static void reloadChunks(Object mc) {
        if (mc == null) return;
        try {
            Object rg = Class.forName("bao").getField("g").get(mc);
            if (rg != null) {
                Class.forName("bma").getMethod("a").invoke(rg);
            }
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 pack organizer chunk reload error: " + ex);
        }
    }
}