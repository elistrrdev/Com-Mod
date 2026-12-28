package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.module.runtime.PackOrganizerState;
import dev.elistrr.com.module.runtime.PackPreviewRenderer;
import dev.elistrr.com.module.runtime.PackTextureEffects;
import dev.elistrr.com.render.ComGL;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.io.FileFilter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

@Mixin(targets = "azo", remap = false)
public abstract class GuiScreenResourcePacksMixin {
    private static boolean comRpInit = false;
    private static Field fMc;
    private static Field fWidth;
    private static Field fHeight;
    private static Field fFont;
    private static Field fWorld;
    private static Field fAvail;
    private static Field fSel;
    private static Field fAvailList;
    private static Method mGetRepo;
    private static Method mGetDir;
    private static Method mGetEntries;
    private static Method mEntryGetName;
    private static Method mEntryGetDesc;
    private static Method mEntryGetFormat;
    private static Method mUpdateRepo;
    private static Method mFrDraw;
    private static Method mFrWidth;
    private static Method mDrawRect;
    private static Method mDrawBackground;
    private static List<Object> comFullAvail = new ArrayList<Object>();
    private static List<File> comSubFolders = new ArrayList<File>();
    private static boolean comRebuilding = false;

    private static void ensureReflect() throws Exception {
        if (comRpInit) {
            return;
        }
        Class<?> azo = Class.forName("azo");
        Class<?> axu = Class.forName("axu");
        Class<?> ave = Class.forName("ave");
        Class<?> avp = Class.forName("avp");
        Class<?> avn = Class.forName("avn");
        Class<?> bnm = Class.forName("bnm");
        Class<?> bnmA = Class.forName("bnm$a");
        Class<?> azr = Class.forName("azr");
        Class<?> azt = Class.forName("azt");
        fMc = axu.getDeclaredField("j");
        fMc.setAccessible(true);
        fWidth = axu.getField("l");
        fHeight = axu.getField("m");
        fFont = ave.getField("k");
        fWorld = ave.getField("f");
        fAvail = azo.getDeclaredField("g");
        fAvail.setAccessible(true);
        fSel = azo.getDeclaredField("h");
        fSel.setAccessible(true);
        fAvailList = azo.getDeclaredField("i");
        fAvailList.setAccessible(true);
        mGetRepo = ave.getMethod("R");
        mGetDir = bnm.getMethod("d");
        mGetEntries = bnm.getMethod("b");
        mUpdateRepo = bnm.getMethod("a");
        mEntryGetName = bnmA.getMethod("d");
        mEntryGetDesc = bnmA.getMethod("e");
        mEntryGetFormat = bnmA.getMethod("f");
        mFrDraw = avn.getMethod("a", String.class, float.class, float.class, int.class, boolean.class);
        mFrWidth = avn.getMethod("a", String.class);
        mDrawRect = avp.getMethod("a", int.class, int.class, int.class, int.class, int.class);
        mDrawBackground = axu.getMethod("c", int.class);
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
            ComDebug.log("1.8.9 pack organizer init error: " + ex);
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
            boolean showIncompat = PackOrganizerState.cfg().showIncompatiblePacks;
            Class<?> azr = Class.forName("azr");
            Method mGetEntry = azr.getMethod("j");
            for (Object entry : comFullAvail) {
                if (entry == null) continue;
                String name = "";
                String desc = "";
                int fmt = 1;
                if (azr.isInstance(entry)) {
                    Object re = mGetEntry.invoke(entry);
                    if (re != null) {
                        name = String.valueOf(mEntryGetName.invoke(re));
                        desc = String.valueOf(mEntryGetDesc.invoke(re));
                        fmt = ((Integer) mEntryGetFormat.invoke(re)).intValue();
                    }
                }
                if (!showIncompat && fmt != 1 && fmt != 0) {
                    continue;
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
        at = @At(value = "INVOKE", target = "Lazo;c(I)V"),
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
            mFrDraw.invoke(fr, qTxt, Float.valueOf(sx + 4.0f), Float.valueOf(sy + 3.0f), Integer.valueOf(0xFFFFFFFF), Boolean.TRUE);

            String[] labels = {"Clear Glass", "Show Incompatible Packs", "Colored String", "Transparent Background", "Pack Previews"};
            boolean[] vals = {cfg.clearGlass, cfg.showIncompatiblePacks, cfg.coloredString, cfg.transparentBackground, cfg.packPreviews};
            int tx = sw / 2 + 4;
            int baseTy = sh - 108;
            for (int i = 0; i < labels.length; i++) {
                int ty = baseTy + i * 12;
                int px = tx;
                int pw = 24;
                int ph = 9;
                int bg = 0xFF2B3038;
                int knob = vals[i] ? 0xFF39C16C : 0xFFCF3A55;
                int kx = vals[i] ? (px + 10) : px;
                mDrawRect.invoke(null, Integer.valueOf(px), Integer.valueOf(ty), Integer.valueOf(px + pw), Integer.valueOf(ty + ph), Integer.valueOf(bg));
                mDrawRect.invoke(null, Integer.valueOf(kx), Integer.valueOf(ty), Integer.valueOf(kx + 14), Integer.valueOf(ty + ph), Integer.valueOf(knob));
                String pt = vals[i] ? "ON" : "OFF";
                mFrDraw.invoke(fr, pt, Float.valueOf(kx + 2.0f), Float.valueOf(ty + 1.0f), Integer.valueOf(0xFFFFFFFF), Boolean.FALSE);
                mFrDraw.invoke(fr, labels[i], Float.valueOf(px + pw + 5.0f), Float.valueOf(ty + 1.0f), Integer.valueOf(0xFFDDDDDD), Boolean.TRUE);
            }

            if (!comSubFolders.isEmpty() || !PackOrganizerState.currentFolder.isEmpty()) {
                int fy = 36;
                int fx = sw / 2 - 204;
                if (!PackOrganizerState.currentFolder.isEmpty()) {
                    mDrawRect.invoke(null, Integer.valueOf(fx), Integer.valueOf(fy), Integer.valueOf(fx + 190), Integer.valueOf(fy + 14), Integer.valueOf(0xAA20242A));
                    mFrDraw.invoke(fr, "\u00a7e.. \u00a77Back to resourcepacks", Float.valueOf(fx + 4.0f), Float.valueOf(fy + 3.0f), Integer.valueOf(0xFFFFFFFF), Boolean.TRUE);
                    fy += 16;
                }
                for (int i = 0; i < Math.min(4, comSubFolders.size()); i++) {
                    File d = comSubFolders.get(i);
                    int[] counts = PackOrganizerState.countFolderContents(d);
                    mDrawRect.invoke(null, Integer.valueOf(fx), Integer.valueOf(fy), Integer.valueOf(fx + 190), Integer.valueOf(fy + 14), Integer.valueOf(0xAA20242A));
                    mFrDraw.invoke(fr, "\u00a7e[DIR] \u00a7f" + d.getName() + " \u00a77(" + counts[0] + "F/" + counts[1] + "P)", Float.valueOf(fx + 4.0f), Float.valueOf(fy + 3.0f), Integer.valueOf(0xFFFFFFFF), Boolean.TRUE);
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
            Object availList = fAvailList.get(this);
            if (availList == null) return;
            Class<?> awi = Class.forName("awi");
            Field fLeft = awi.getDeclaredField("g");
            Field fRight = awi.getDeclaredField("f");
            Field fTop = awi.getDeclaredField("d");
            Field fBot = awi.getDeclaredField("e");
            Field fSlotH = awi.getDeclaredField("h");
            Field fScroll = awi.getDeclaredField("n");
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
            Field fHeaderPad = awi.getDeclaredField("t");
            fHeaderPad.setAccessible(true);
            int headerPad = fHeaderPad.getInt(availList);
            int relY = mouseY - top - headerPad + (int) scroll - 4;
            if (relY < 0) return;
            int idx = relY / slotH;
            List<Object> list = (List<Object>) fAvail.get(this);
            if (list == null || idx < 0 || idx >= list.size()) return;
            Object entry = list.get(idx);
            Class<?> azr = Class.forName("azr");
            if (!azr.isInstance(entry)) return;
            Object re = azr.getMethod("j").invoke(entry);
            if (re == null) return;
            Field fFile = Class.forName("bnm$a").getDeclaredField("b");
            fFile.setAccessible(true);
            File packFile = (File) fFile.get(re);
            if (packFile == null || !packFile.exists()) return;
            int dw = Class.forName("ave").getField("d").getInt(mc);
            int dh = Class.forName("ave").getField("e").getInt(mc);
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
            Object sh = Class.forName("ave").getMethod("W").invoke(mc);
            Object loc = Class.forName("jy").getConstructor(String.class).newInstance("gui.button.press");
            Object rec = Class.forName("bpf").getMethod("a", Class.forName("jy"), float.class).invoke(null, loc, Float.valueOf(1.0f));
            Class.forName("bpz").getMethod("a", Class.forName("bpj")).invoke(sh, rec);
        } catch (Throwable ex) {
            ComDebug.log("1.8.9 pack organizer sound error: " + ex);
        }
    }

    private static void reloadChunks(Object mc) {
        if (mc == null) return;
        try {
            Object rg = Class.forName("ave").getField("g").get(mc);
            if (rg != null) {
                Class.forName("bfr").getMethod("a").invoke(rg);
            }
        } catch (Throwable ex) {
            ComDebug.log("1.8.9 pack organizer chunk reload error: " + ex);
        }
    }

    protected void keyTyped(char typedChar, int keyCode) {
    }
}