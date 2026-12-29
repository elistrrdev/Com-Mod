package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.module.runtime.HudRenderer;
import dev.elistrr.com.module.runtime.ModuleSnapshots;
import dev.elistrr.com.render.ComGuiState;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bbv", remap = false)
public abstract class GuiIngameMixin {
    private static Method comDrawModalRect = null;
    private static boolean comIngameInit = false;
    private static Field fMc;
    private static Field fDisplayW;
    private static Field fDisplayH;
    private static Field fGameSettings;
    private static Field fHideGui;
    private static Field fShowDebug;
    private static Field fThirdPerson;
    private static Field fPlayer;
    private static Field fWorld;
    private static Field fRenderGlobal;
    private static Field fCurrentScreen;
    private static Field fObjectMouseOver;
    private static Field fEntityHit;
    private static Field fInventory;
    private static Field fMainInv;
    private static Field fArmorArr;
    private static Object itemRegistry;
    private static Method mItemRegId;
    private static Class<?> cItemClass;
    private static Class<?> cItemPotion;
    private static Constructor<?> cStackFromItem;
    private static Constructor<?> cStackFromItemDmg;
    private static Field fStackSize;
    private static Field fPosX;
    private static Field fPosY;
    private static Field fPosZ;
    private static Field fYaw;
    private static Field fPitch;
    private static Field fBiomeName;
    private static Field fFontRenderer;
    private static Constructor<?> cScaledRes;
    private static Method mGetScaledW;
    private static Method mGetScaledH;
    private static Method mGetCurrentItem;
    private static Method mIsDamageable;
    private static Method mGetDamage;
    private static Method mGetMaxDamage;
    private static Method mGetDisplayName;
    private static Method mHasTag;
    private static Method mGetTag;
    private static Method mTagHasKey;
    private static Method mTagGetByte;
    private static Method mGetTotalArmor;
    private static Method mGetEnchLevel;
    private static Method mGetHealth;
    private static Method mGetMaxHealth;
    private static Method mGetTotalTime;
    private static Method mGetDayTime;
    private static Method mGetBiome;
    private static Method mGetDebugRenders;
    private static Method mGetTextureManager;
    private static Method mRenderItemGui;
    private static Method mEnableGuiLight;
    private static Method mDisableGuiLight;
    private static Method mPlaySound;
    private static Method mGetSwing;
    private static Method mGetUseCount;
    private static Method mGetStackItem;
    private static Method mGetMaxUseDuration;
    private static Method mGetActivePotions;
    private static Method mPotId;
    private static Method mPotDur;
    private static Method mPotAmp;
    private static Method mPotNameKey;
    private static Method mPotIsBad;
    private static Method mPotColor;
    private static Method mI18nFormat;
    private static Object[] arrPotions;
    private static Method mObjScoreboard;
    private static Method mObjDisplay;
    private static Method mWorldScoreboard;
    private static Method mSbObjectiveInSlot;
    private static Method mSbScores;
    private static Method mSbPlayerTeam;
    private static Method mScoreName;
    private static Method mScoreVal;
    private static Method mTeamFormat;
    private static Method mFrWidth;
    private static Method mFrDraw;
    private static Field fFrHeight;
    private static Class<?> cBow;
    private static Field fUpdateCounter;
    private static Method mBindResource;
    private static Object valIconsRes;
    private static Method mGetFoodStats;
    private static Field fFoodLevel;
    private static Field fSatLevel;
    private static Field fCapabilities;
    private static Field fCreative;
    private static Field fRiding;
    private static Class<?> cLivingBase;
    private static Class<?> cItemFood;
    private static Method mFoodHeal;
    private static Method mFoodSat;
    private static Field fBossName;
    private static Field fBossHealth;
    private static Field fBossTimer;
    private static Object valGlintRes;
    private static Method mPotionColor;
    private static float lastPartialTicks = 0.0f;
    private static Class<?> cGuiChat;
    private static Class<?> cGuiInventory;
    private static Class<?> cIMob;
    private static Class<?> cAnimal;
    private static Class<?> cVillager;
    private static Class<?> cPlayer;
    private static Object cachedMc = null;
    private static Object cachedRenderItem = null;

    private static void ensureReflect() throws Exception {
        if (comIngameInit) {
            return;
        }
        Class<?> ingame = Class.forName("bbv");
        Class<?> mcClass = Class.forName("bao");
        Class<?> gsClass = Class.forName("bbj");
        Class<?> srClass = Class.forName("bca");
        Class<?> playerClass = Class.forName("yz");
        Class<?> livingClass = Class.forName("sv");
        Class<?> entityClass = Class.forName("sa");
        Class<?> invClass = Class.forName("yx");
        Class<?> stackClass = Class.forName("add");
        Class<?> nbtClass = Class.forName("dh");
        Class<?> worldClass = Class.forName("ahb");
        Class<?> biomeClass = Class.forName("ahu");
        Class<?> rgClass = Class.forName("bma");
        Class<?> mopClass = Class.forName("azu");
        Class<?> riClass = Class.forName("bny");
        Class<?> frClass = Class.forName("bbu");
        Class<?> tmClass = Class.forName("bqf");
        Class<?> rhClass = Class.forName("bam");
        Class<?> enchClass = Class.forName("afv");
        cGuiChat = Class.forName("bct");
        cGuiInventory = Class.forName("bfu");
        cIMob = Class.forName("yb");
        cAnimal = Class.forName("wf");
        cVillager = Class.forName("yv");
        cPlayer = playerClass;

        fMc = ingame.getDeclaredField("k");
        fMc.setAccessible(true);
        fDisplayW = mcClass.getField("d");
        fDisplayH = mcClass.getField("e");
        fGameSettings = mcClass.getField("u");
        fHideGui = gsClass.getField("av");
        fShowDebug = gsClass.getField("ax");
        fThirdPerson = gsClass.getField("aw");
        fPlayer = mcClass.getField("h");
        fWorld = mcClass.getField("f");
        fRenderGlobal = mcClass.getField("g");
        fCurrentScreen = mcClass.getField("n");
        fObjectMouseOver = mcClass.getField("t");
        fEntityHit = mopClass.getField("g");
        fFontRenderer = mcClass.getField("l");
        fInventory = playerClass.getField("bm");
        fMainInv = invClass.getField("a");
        fArmorArr = invClass.getField("b");
        cItemClass = Class.forName("adb");
        cItemPotion = Class.forName("adp");
        itemRegistry = cItemClass.getField("e").get(null);
        mItemRegId = Class.forName("cw").getMethod("c", Object.class);
        cStackFromItem = stackClass.getConstructor(cItemClass);
        cStackFromItemDmg = stackClass.getConstructor(cItemClass, int.class, int.class);
        fStackSize = stackClass.getField("b");
        fPosX = entityClass.getField("s");
        fPosY = entityClass.getField("t");
        fPosZ = entityClass.getField("u");
        fYaw = entityClass.getField("y");
        fPitch = entityClass.getField("z");
        fBiomeName = biomeClass.getField("af");

        cScaledRes = srClass.getConstructor(mcClass, int.class, int.class);
        mGetScaledW = srClass.getMethod("a");
        mGetScaledH = srClass.getMethod("b");
        mGetCurrentItem = invClass.getMethod("h");
        mIsDamageable = stackClass.getMethod("g");
        mGetDamage = stackClass.getMethod("j");
        mGetMaxDamage = stackClass.getMethod("l");
        mGetDisplayName = stackClass.getMethod("s");
        mHasTag = stackClass.getMethod("p");
        mGetTag = stackClass.getMethod("q");
        mTagHasKey = nbtClass.getMethod("n", String.class);
        mTagGetByte = nbtClass.getMethod("d", String.class);
        mGetTotalArmor = playerClass.getMethod("aV");
        mGetEnchLevel = enchClass.getMethod("a", int.class, stackClass);
        mGetHealth = livingClass.getMethod("aS");
        mGetMaxHealth = livingClass.getMethod("aY");
        mGetSwing = livingClass.getMethod("k", float.class);
        mGetUseCount = playerClass.getMethod("bx");
        mGetStackItem = stackClass.getMethod("b");
        mGetMaxUseDuration = stackClass.getMethod("n");
        cBow = Class.forName("abm");
        mGetActivePotions = livingClass.getMethod("aQ");
        Class<?> rwClass = Class.forName("rw");
        Class<?> rvClass = Class.forName("rv");
        mPotId = rwClass.getMethod("a");
        mPotDur = rwClass.getMethod("b");
        mPotAmp = rwClass.getMethod("c");
        mPotNameKey = rvClass.getMethod("a");
        mPotIsBad = rvClass.getMethod("f");
        mPotColor = rvClass.getMethod("j");
        arrPotions = (Object[]) rvClass.getField("a").get(null);
        mI18nFormat = Class.forName("brp").getMethod("a", String.class, Object[].class);
        Class<?> azxClass = Class.forName("azx");
        Class<?> bacClass = Class.forName("bac");
        Class<?> azzClass = Class.forName("azz");
        Class<?> azyClass = Class.forName("azy");
        Class<?> baeClass = Class.forName("bae");
        mObjScoreboard = azxClass.getMethod("a");
        mObjDisplay = azxClass.getMethod("d");
        mWorldScoreboard = worldClass.getMethod("W");
        mSbObjectiveInSlot = bacClass.getMethod("a", int.class);
        mSbScores = bacClass.getMethod("i", azxClass);
        mSbPlayerTeam = bacClass.getMethod("i", String.class);
        mScoreName = azzClass.getMethod("e");
        mScoreVal = azzClass.getMethod("c");
        mTeamFormat = azyClass.getMethod("a", baeClass, String.class);
        mFrWidth = frClass.getMethod("a", String.class);
        mFrDraw = frClass.getMethod("a", String.class, int.class, int.class, int.class, boolean.class);
        fFrHeight = frClass.getField("a");
        mGetTotalTime = worldClass.getMethod("I");
        mGetDayTime = worldClass.getMethod("J");
        mGetBiome = worldClass.getMethod("a", int.class, int.class);
        mGetDebugRenders = rgClass.getMethod("d");
        mGetTextureManager = mcClass.getMethod("P");
        mRenderItemGui = riClass.getMethod("b", frClass, tmClass, stackClass, int.class, int.class);
        mEnableGuiLight = rhClass.getMethod("c");
        mDisableGuiLight = rhClass.getMethod("a");
        mPlaySound = entityClass.getMethod("a", String.class, float.class, float.class);
        fUpdateCounter = ingame.getDeclaredField("n");
        fUpdateCounter.setAccessible(true);
        mBindResource = tmClass.getMethod("a", Class.forName("bqx"));
        valIconsRes = Class.forName("bbw").getField("d").get(null);
        mGetFoodStats = playerClass.getMethod("bQ");
        Class<?> fsClass = Class.forName("zr");
        fFoodLevel = fsClass.getDeclaredField("a");
        fFoodLevel.setAccessible(true);
        fSatLevel = fsClass.getDeclaredField("b");
        fSatLevel.setAccessible(true);
        fCapabilities = playerClass.getField("bE");
        fCreative = Class.forName("yw").getField("d");
        fRiding = entityClass.getField("m");
        cLivingBase = livingClass;
        cItemFood = Class.forName("acx");
        mFoodHeal = cItemFood.getMethod("g", stackClass);
        mFoodSat = cItemFood.getMethod("h", stackClass);
        Class<?> bsClass = Class.forName("bln");
        fBossName = bsClass.getField("c");
        fBossHealth = bsClass.getField("a");
        fBossTimer = bsClass.getField("b");
        valGlintRes = Class.forName("bqx").getConstructor(String.class).newInstance("textures/misc/enchanted_item_glint.png");
        mPotionColor = cItemPotion.getMethod("a", stackClass, int.class);
        dev.elistrr.com.module.runtime.SaturationState.bindIconsTexture = new Runnable() {
            @Override
            public void run() {
                if (cachedMc == null) return;
                try {
                    Object tm = mGetTextureManager.invoke(cachedMc);
                    if (tm != null && valIconsRes != null) {
                        mBindResource.invoke(tm, valIconsRes);
                    }
                } catch (Throwable ignored) {
                }
            }
        };
        cachedRenderItem = riClass.getConstructor().newInstance();

        ModuleSnapshots.itemIconDrawer = new ModuleSnapshots.ItemIconDrawer() {
            @Override
            public void draw(Object nativeStack, float x, float y, float scale, boolean showGlint) {
                if (cachedMc == null || cachedRenderItem == null || nativeStack == null) return;
                GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
                GL11.glPushMatrix();
                try {
                    Object fr = fFontRenderer.get(cachedMc);
                    Object tm = mGetTextureManager.invoke(cachedMc);
                    GL11.glTranslatef(x, y, 200.0f);
                    GL11.glScalef(scale, scale, 1.0f);
                    GL11.glEnable(GL11.GL_TEXTURE_2D);
                    GL11.glEnable(GL11.GL_ALPHA_TEST);
                    GL11.glAlphaFunc(GL11.GL_GREATER, 0.1f);
                    GL11.glEnable(GL11.GL_DEPTH_TEST);
                    GL11.glEnable(GL11.GL_BLEND);
                    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                    GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                    mEnableGuiLight.invoke(null);
                    mRenderItemGui.invoke(cachedRenderItem, fr, tm, nativeStack, Integer.valueOf(0), Integer.valueOf(0));
                } catch (Throwable ignored) {
                } finally {
                    try {
                        mDisableGuiLight.invoke(null);
                    } catch (Throwable ignored) {
                    }
                    GL11.glPopMatrix();
                    GL11.glPopAttrib();
                }
            }
        };
        ModuleSnapshots.soundPlayer = new ModuleSnapshots.SoundPlayer() {
            @Override
            public void play(String soundName, float volume) {
                if (cachedMc == null) return;
                try {
                    Object player = fPlayer.get(cachedMc);
                    if (player != null) {
                        mPlaySound.invoke(player, soundName, Float.valueOf(volume), Float.valueOf(1.0f));
                    }
                } catch (Throwable ignored) {
                }
            }
        };
        ModuleSnapshots.liveCrosshairUpdater = new ModuleSnapshots.LiveCrosshairUpdater() {
            @Override
            public void update() {
                if (cachedMc == null) return;
                try {
                    Object gs = fGameSettings.get(cachedMc);
                    if (gs != null) {
                        ModuleSnapshots.thirdPersonView = fThirdPerson.getInt(gs);
                    }
                    Object player = fPlayer.get(cachedMc);
                    if (player != null) {
                        ModuleSnapshots.swingProgress = ((Float) mGetSwing.invoke(player, Float.valueOf(lastPartialTicks))).floatValue();
                        Object inv = fInventory.get(player);
                        Object heldStack = inv == null ? null : mGetCurrentItem.invoke(inv);
                        int useCount = ((Integer) mGetUseCount.invoke(player)).intValue();
                        if (useCount > 0 && heldStack != null && cBow.isInstance(mGetStackItem.invoke(heldStack))) {
                            int maxUse = ((Integer) mGetMaxUseDuration.invoke(heldStack)).intValue();
                            ModuleSnapshots.bowPull = Math.max(0.0f, Math.min(1.0f, (maxUse - useCount) / 20.0f));
                        } else {
                            ModuleSnapshots.bowPull = 0.0f;
                        }
                    }
                    Object mop = fObjectMouseOver.get(cachedMc);
                    Object hitEnt = mop == null ? null : fEntityHit.get(mop);
                    if (hitEnt == null) {
                        ModuleSnapshots.targetKind = 0;
                    } else if (cIMob.isInstance(hitEnt)) {
                        ModuleSnapshots.targetKind = 2;
                    } else if (cAnimal.isInstance(hitEnt) || cVillager.isInstance(hitEnt) || cPlayer.isInstance(hitEnt)) {
                        ModuleSnapshots.targetKind = 1;
                    } else {
                        ModuleSnapshots.targetKind = 0;
                    }
                } catch (Throwable ignored) {
                }
            }
        };
        comIngameInit = true;
    }

    private static void populateSnapshots(Object mc, float partialTicks) throws Exception {
        cachedMc = mc;
        Object gs = fGameSettings.get(mc);
        ModuleSnapshots.thirdPersonView = gs == null ? 0 : fThirdPerson.getInt(gs);
        Object screen = fCurrentScreen.get(mc);
        ModuleSnapshots.chatOpen = screen != null && cGuiChat.isInstance(screen);
        ModuleSnapshots.inventoryOpen = screen != null && cGuiInventory.isInstance(screen);

        Object player = fPlayer.get(mc);
        Object world = fWorld.get(mc);
        if (player == null || world == null) {
            ModuleSnapshots.SCOREBOARD_LINES.clear();
            ModuleSnapshots.scoreboardTitle = "";
            return;
        }
        try {
            Object sb = mWorldScoreboard.invoke(world);
            if (sb == null || mSbObjectiveInSlot.invoke(sb, Integer.valueOf(1)) == null) {
                ModuleSnapshots.SCOREBOARD_LINES.clear();
                ModuleSnapshots.scoreboardTitle = "";
            }
        } catch (Throwable ignored) {
        }
        ModuleSnapshots.posX = fPosX.getDouble(player);
        ModuleSnapshots.posY = fPosY.getDouble(player);
        ModuleSnapshots.posZ = fPosZ.getDouble(player);
        try {
            Object selfName = player.getClass().getMethod("b_").invoke(player);
            if (selfName != null) {
                dev.elistrr.com.module.runtime.NickHiderState.setLocalPlayerName(selfName.toString());
            }
            if (dev.elistrr.com.module.runtime.NickHiderState.isEnabled() && dev.elistrr.com.module.runtime.NickHiderState.cfg().hideOthersNames) {
                java.util.List<?> pe = (java.util.List<?>) Class.forName("ahb").getField("h").get(world);
                if (pe != null) {
                    for (int i = 0; i < pe.size(); i++) {
                        Object p = pe.get(i);
                        if (p != null && p != player) {
                            Object pn = p.getClass().getMethod("b_").invoke(p);
                            if (pn != null) dev.elistrr.com.module.runtime.NickHiderState.registerOtherPlayer(pn.toString());
                        }
                    }
                }
                Object nh = Class.forName("bao").getMethod("v").invoke(mc);
                if (nh != null) {
                    java.util.List<?> infoList = (java.util.List<?>) Class.forName("bjb").getField("b").get(nh);
                    if (infoList != null) {
                        for (int i = 0; i < infoList.size(); i++) {
                            Object info = infoList.get(i);
                            if (info == null) continue;
                            Object name = Class.forName("bgu").getField("a").get(info);
                            if (name != null) dev.elistrr.com.module.runtime.NickHiderState.registerOtherPlayer(name.toString());
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        ModuleSnapshots.yaw = fYaw.getFloat(player);
        ModuleSnapshots.pitch = fPitch.getFloat(player);
        ModuleSnapshots.playerHealth = ((Float) mGetHealth.invoke(player)).floatValue();
        ModuleSnapshots.playerMaxHealth = ((Float) mGetMaxHealth.invoke(player)).floatValue();
        ModuleSnapshots.swingProgress = ((Float) mGetSwing.invoke(player, Float.valueOf(partialTicks))).floatValue();
        ModuleSnapshots.isSpectator = false;
        ModuleSnapshots.totalArmor = ((Integer) mGetTotalArmor.invoke(player)).intValue();

        long totalT = ((Long) mGetTotalTime.invoke(world)).longValue();
        long dayT = ((Long) mGetDayTime.invoke(world)).longValue();
        ModuleSnapshots.updateDayRollover(totalT, dayT);

        Object biome = mGetBiome.invoke(world, Integer.valueOf((int) Math.floor(ModuleSnapshots.posX)), Integer.valueOf((int) Math.floor(ModuleSnapshots.posZ)));
        if (biome != null) {
            Object bn = fBiomeName.get(biome);
            ModuleSnapshots.biomeName = bn == null ? "Plains" : bn.toString();
        }
        Object rg = fRenderGlobal.get(mc);
        if (rg != null) {
            String raw = String.valueOf(mGetDebugRenders.invoke(rg));
            int sp = raw.indexOf(' ');
            int sl = raw.indexOf('/');
            if (sl > 0) {
                int start = raw.startsWith("C: ") ? 3 : 0;
                int end = sp > start && sp > sl ? sp : raw.length();
                if (end > start) {
                    ModuleSnapshots.cRenderers = raw.substring(start, Math.min(end, raw.length()));
                }
            }
        }

        Object mop = fObjectMouseOver.get(mc);
        Object hitEnt = mop == null ? null : fEntityHit.get(mop);
        if (hitEnt == null) {
            ModuleSnapshots.targetKind = 0;
        } else if (cIMob.isInstance(hitEnt)) {
            ModuleSnapshots.targetKind = 2;
        } else if (cAnimal.isInstance(hitEnt) || cVillager.isInstance(hitEnt) || cPlayer.isInstance(hitEnt)) {
            ModuleSnapshots.targetKind = 1;
        } else {
            ModuleSnapshots.targetKind = 0;
        }

        Object inv = fInventory.get(player);
        int protSum = 0;
        if (inv != null) {
            fillSlot(ModuleSnapshots.ARMOR_SLOTS[0], mGetCurrentItem.invoke(inv));
            Object[] armor = (Object[]) fArmorArr.get(inv);
            for (int i = 0; i < 4; i++) {
                Object st = (armor != null && i < armor.length) ? armor[i] : null;
                fillSlot(ModuleSnapshots.ARMOR_SLOTS[i + 1], st);
                if (st != null) {
                    protSum += ((Integer) mGetEnchLevel.invoke(null, Integer.valueOf(0), st)).intValue();
                }
            }
        }
        ModuleSnapshots.protectionLevel = protSum;

        if (!dev.elistrr.com.module.runtime.ItemCatalog.isCatalogLoaded()) {
            try {
                Object potItem = Class.forName("ade").getField("bn").get(null);
                if (potItem != null) {
                    dev.elistrr.com.module.runtime.ItemCatalog.sampleHealingPotionStack = cStackFromItemDmg.newInstance(potItem, Integer.valueOf(1), Integer.valueOf(16421));
                }
                int ok = 0;
                int fail = 0;
                for (Object itemObj : (Iterable<?>) itemRegistry) {
                    if (itemObj == null) continue;
                    try {
                        Object regKey = mItemRegId.invoke(itemRegistry, itemObj);
                        String idStr = regKey == null ? "" : regKey.toString();
                        Object sample = cStackFromItem.newInstance(itemObj);
                        String disp = String.valueOf(mGetDisplayName.invoke(sample));
                        if (disp != null && !disp.isEmpty()) {
                            dev.elistrr.com.module.runtime.ItemCatalog.register(idStr, disp, sample);
                            ok++;
                        }
                    } catch (Throwable ignored) {
                        fail++;
                    }
                }
                dev.elistrr.com.module.runtime.ItemCatalog.finishCatalogLoad();
                ComDebug.log("1.7.10 ItemCatalog loaded count=" + dev.elistrr.com.module.runtime.ItemCatalog.CATALOG.size() + " ok=" + ok + " fail=" + fail);
            } catch (Throwable ex) {
                ComDebug.log("1.7.10 ItemCatalog load error: " + ex);
            }
        }
        dev.elistrr.com.module.runtime.ItemCatalog.INVENTORY_COUNTS.clear();
        int potCount = 0;
        int soupCnt = 0;
        if (inv != null) {
            Object[] main = (Object[]) fMainInv.get(inv);
            if (main != null) {
                for (int i = 0; i < main.length; i++) {
                    Object st = main[i];
                    if (st == null) continue;
                    int sz = fStackSize.getInt(st);
                    Object itemObj = mGetStackItem.invoke(st);
                    if (itemObj == null) continue;
                    Object regKey = mItemRegId.invoke(itemRegistry, itemObj);
                    String idStr = regKey == null ? "" : regKey.toString().toLowerCase();
                    if (!idStr.isEmpty()) {
                        Integer prev = dev.elistrr.com.module.runtime.ItemCatalog.INVENTORY_COUNTS.get(idStr);
                        dev.elistrr.com.module.runtime.ItemCatalog.INVENTORY_COUNTS.put(idStr, Integer.valueOf((prev == null ? 0 : prev.intValue()) + sz));
                    }
                    if ("minecraft:mushroom_stew".equals(idStr) || "mushroom_stew".equals(idStr)) {
                        soupCnt += sz;
                    } else if (cItemPotion.isInstance(itemObj)) {
                        int meta = ((Integer) mGetDamage.invoke(st)).intValue();
                        if ((meta & 0x4000) != 0 && ((meta & 0xF) == 5)) {
                            potCount += sz;
                        }
                    }
                }
            }
        }
        dev.elistrr.com.module.runtime.ItemCatalog.healingPotionCount = potCount;
        dev.elistrr.com.module.runtime.ItemCatalog.soupCount = soupCnt;
        lastPartialTicks = partialTicks;
        ModuleSnapshots.ItemSlot held = ModuleSnapshots.ARMOR_SLOTS[0];
        int useCount = ((Integer) mGetUseCount.invoke(player)).intValue();
        if (useCount > 0 && held.nativeStack != null && cBow.isInstance(mGetStackItem.invoke(held.nativeStack))) {
            int maxUse = ((Integer) mGetMaxUseDuration.invoke(held.nativeStack)).intValue();
            ModuleSnapshots.bowPull = Math.max(0.0f, Math.min(1.0f, (maxUse - useCount) / 20.0f));
        } else {
            ModuleSnapshots.bowPull = 0.0f;
        }
        try {
            Object fs = mGetFoodStats.invoke(player);
            if (fs != null) {
                dev.elistrr.com.module.runtime.SaturationState.foodLevel = fFoodLevel.getInt(fs);
                dev.elistrr.com.module.runtime.SaturationState.saturationLevel = fSatLevel.getFloat(fs);
            }
            Object caps = fCapabilities.get(player);
            boolean creative = caps != null && fCreative.getBoolean(caps);
            Object riding = fRiding.get(player);
            dev.elistrr.com.module.runtime.SaturationState.showFoodBar = !creative && !(riding != null && cLivingBase.isInstance(riding));
            Object invObj = fInventory.get(player);
            Object heldFood = invObj == null ? null : mGetCurrentItem.invoke(invObj);
            if (heldFood != null && cItemFood.isInstance(mGetStackItem.invoke(heldFood))) {
                Object it = mGetStackItem.invoke(heldFood);
                dev.elistrr.com.module.runtime.SaturationState.heldFoodValue = ((Integer) mFoodHeal.invoke(it, heldFood)).intValue();
                dev.elistrr.com.module.runtime.SaturationState.heldFoodSatMod = ((Float) mFoodSat.invoke(it, heldFood)).floatValue();
            } else {
                dev.elistrr.com.module.runtime.SaturationState.heldFoodValue = 0;
                dev.elistrr.com.module.runtime.SaturationState.heldFoodSatMod = 0.0f;
            }
        } catch (Throwable ignored) {
        }
        ModuleSnapshots.checkBreakAlerts();
        ModuleSnapshots.ACTIVE_POTIONS.clear();
        java.util.Collection<?> pots = (java.util.Collection<?>) mGetActivePotions.invoke(player);
        if (pots != null) {
            for (Object rw : pots) {
                if (rw == null) continue;
                int id = ((Integer) mPotId.invoke(rw)).intValue();
                int dur = ((Integer) mPotDur.invoke(rw)).intValue();
                int amp = ((Integer) mPotAmp.invoke(rw)).intValue();
                if (id < 0 || id >= arrPotions.length || arrPotions[id] == null) continue;
                Object rv = arrPotions[id];
                ModuleSnapshots.PotionEntry entry = new ModuleSnapshots.PotionEntry();
                entry.id = id;
                entry.durationTicks = dur;
                entry.amplifier = amp;
                entry.permanent = dur > 30000;
                Integer prevMax = ModuleSnapshots.POTION_MAX_DURATIONS.get(Integer.valueOf(id));
                if (prevMax == null || dur > prevMax.intValue()) {
                    ModuleSnapshots.POTION_MAX_DURATIONS.put(Integer.valueOf(id), Integer.valueOf(dur));
                    entry.maxDurationTicks = dur;
                } else {
                    entry.maxDurationTicks = prevMax.intValue();
                }
                String key = String.valueOf(mPotNameKey.invoke(rv));
                entry.name = String.valueOf(mI18nFormat.invoke(null, key, new Object[0]));
                entry.isBad = Boolean.TRUE.equals(mPotIsBad.invoke(rv));
                entry.liquidColor = ((Integer) mPotColor.invoke(rv)).intValue();
                ModuleSnapshots.ACTIVE_POTIONS.add(entry);
            }
        }
    }

    private static void fillSlot(ModuleSnapshots.ItemSlot out, Object stack) throws Exception {
        if (stack == null) {
            out.present = false;
            out.nativeStack = null;
            return;
        }
        out.present = true;
        out.nativeStack = stack;
        out.count = fStackSize.getInt(stack);
        out.name = String.valueOf(mGetDisplayName.invoke(stack));
        out.damageable = Boolean.TRUE.equals(mIsDamageable.invoke(stack));
        out.damage = ((Integer) mGetDamage.invoke(stack)).intValue();
        out.maxDamage = ((Integer) mGetMaxDamage.invoke(stack)).intValue();
        out.hasGlint = false;
        boolean unb = false;
        if (Boolean.TRUE.equals(mHasTag.invoke(stack))) {
            Object tag = mGetTag.invoke(stack);
            if (tag != null && Boolean.TRUE.equals(mTagHasKey.invoke(tag, "Unbreakable"))) {
                unb = ((Byte) mTagGetByte.invoke(tag, "Unbreakable")).byteValue() != 0;
            }
        }
        out.unbreakable = unb;
    }

    @Redirect(
        method = "a(FZII)V",
        at = @At(value = "INVOKE", target = "Lbbv;b(IIIIII)V", ordinal = 2),
        remap = false
    )
    private void comRedirectCrosshair(@Coerce Object self, int x, int y, int u, int v, int w, int h) {
        if ((ComGuiState.isAnyOpen() || ComGuiState.isSuppressCrosshair() || ComRuntime.isModuleEnabled("crosshair") || dev.elistrr.com.module.runtime.CrosshairRenderer.hiddenInThirdPerson()) && u == 0 && v == 0 && w == 16 && h == 16) {
            return;
        }
        try {
            if (comDrawModalRect == null) {
                comDrawModalRect = Class.forName("bbv").getMethod("b", int.class, int.class, int.class, int.class, int.class, int.class);
            }
            comDrawModalRect.invoke(self, Integer.valueOf(x), Integer.valueOf(y), Integer.valueOf(u), Integer.valueOf(v), Integer.valueOf(w), Integer.valueOf(h));
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(Lazx;IILbbu;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comCaptureScoreboard(@Coerce Object objective, int height, int width, @Coerce Object fontRenderer, CallbackInfo ci) {
        ModuleSnapshots.menuScoreboard = null;
        try {
            ensureReflect();
            ModuleSnapshots.SCOREBOARD_LINES.clear();
            if (objective == null) {
                ModuleSnapshots.scoreboardTitle = "";
                return;
            }
            ModuleSnapshots.scoreboardTitle = String.valueOf(mObjDisplay.invoke(objective));
            Object sb = mObjScoreboard.invoke(objective);
            java.util.Collection<?> scores = (java.util.Collection<?>) mSbScores.invoke(sb, objective);
            java.util.List<Object> filtered = new java.util.ArrayList<Object>();
            if (scores != null) {
                for (Object sc : scores) {
                    if (sc == null) continue;
                    String pName = String.valueOf(mScoreName.invoke(sc));
                    if (pName != null && !pName.startsWith("#")) {
                        filtered.add(sc);
                    }
                }
                if (filtered.size() > 15) {
                    filtered = new java.util.ArrayList<Object>(filtered.subList(filtered.size() - 15, filtered.size()));
                }
                for (int i = filtered.size() - 1; i >= 0; i--) {
                    Object sc = filtered.get(i);
                    String pName = String.valueOf(mScoreName.invoke(sc));
                    Object team = mSbPlayerTeam.invoke(sb, pName);
                    String formatted = String.valueOf(mTeamFormat.invoke(null, team, pName));
                    ModuleSnapshots.ScoreboardLine ln = new ModuleSnapshots.ScoreboardLine();
                    ln.text = formatted;
                    ln.score = ((Integer) mScoreVal.invoke(sc)).intValue();
                    ModuleSnapshots.SCOREBOARD_LINES.add(ln);
                }
            }
            if (!ComRuntime.isModuleEnabled("scoreboard")) {
                return;
            }
            ci.cancel();
            dev.elistrr.com.config.ModuleConfigs.ScoreboardConfig cfg = ComRuntime.getModuleConfigs().scoreboard;
            if (cfg.hideScoreboard || ModuleSnapshots.scoreboardHiddenByKey || filtered.isEmpty() || fontRenderer == null) {
                return;
            }
            final Object fr = fontRenderer;
            final Object board = sb;
            final java.util.List<Object> rows = filtered;
            final int sw = width;
            final int sh = height;
            if (ComGuiState.isMenuOpen()) {
                ModuleSnapshots.menuScoreboard = new Runnable() {
                    @Override
                    public void run() {
                        comDrawScoreboard(fr, board, rows, sw, sh);
                    }
                };
                return;
            }
            comDrawScoreboard(fr, board, rows, sw, sh);
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 scoreboard error: " + ex);
        }
    }

    private static void comEnableBlend() {
        GL11.glEnable(GL11.GL_BLEND);
        org.lwjgl.opengl.GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    private static String comTabName(Object scoreboard, String name) {
        try {
            Object team = scoreboard == null ? null : mSbPlayerTeam.invoke(scoreboard, name);
            return team == null ? name : String.valueOf(mTeamFormat.invoke(null, team, name));
        } catch (Throwable ignored) {
            return name;
        }
    }

    private static boolean comIsBlank(String text) {
        return text.replaceAll("\u00a7.", "").trim().isEmpty();
    }

    private static void comDrawScoreboard(Object fontRenderer, Object sb, java.util.List<Object> filtered, int width, int height) {
        try {
            dev.elistrr.com.config.ModuleConfigs.ScoreboardConfig cfg = ComRuntime.getModuleConfigs().scoreboard;
            int fontH = fFrHeight.getInt(fontRenderer);
            String title = ModuleSnapshots.scoreboardTitle;
            int maxW = ((Integer) mFrWidth.invoke(fontRenderer, title)).intValue();
            java.util.List<String> lineNames = new java.util.ArrayList<String>(filtered.size());
            java.util.List<String> lineScores = new java.util.ArrayList<String>(filtered.size());
            for (int i = 0; i < filtered.size(); i++) {
                Object sc = filtered.get(i);
                String pName = String.valueOf(mScoreName.invoke(sc));
                Object team = mSbPlayerTeam.invoke(sb, pName);
                String left = String.valueOf(mTeamFormat.invoke(null, team, pName));
                String right = cfg.hideNumbers ? "" : ("\u00a7c" + ((Integer) mScoreVal.invoke(sc)).intValue());
                lineNames.add(left);
                lineScores.add(right);
                int w = ((Integer) mFrWidth.invoke(fontRenderer, cfg.hideNumbers ? left : (left + ": " + right))).intValue();
                if (w > maxW) maxW = w;
            }
            float s = cfg.useMcGuiScale ? 1.0f : cfg.scale;
            float boxW = maxW + 4.0f;
            float hdrH = fontH + 2.0f;
            float bodyH = filtered.size() * fontH;
            float boxH = hdrH + bodyH;
            dev.elistrr.com.hud.HudElement el = HudRenderer.findElement("scoreboard");
            float drawX;
            float drawY;
            if (cfg.lockToVanillaPosition || el == null) {
                drawX = width - boxW * s - 1.0f;
                drawY = height * 0.5f + (bodyH / 3.0f - boxH) * s;
                if (el != null) {
                    el.setScale(s);
                    el.setRenderedBounds(drawX, drawY, boxW * s, boxH * s);
                }
            } else {
                el.setScale(s);
                drawX = el.getX(width, boxW * s);
                drawY = el.getY(height, boxH * s);
                el.setRenderedBounds(drawX, drawY, boxW * s, boxH * s);
            }
            float r = cfg.roundedCorners ? 3.0f : 0.0f;
            int hdrCol = HudRenderer.parseArgb(cfg.headerColor, 0x60000000);
            int bgCol = HudRenderer.parseArgb(cfg.backgroundColor, 0x50000000);
            GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_TEXTURE_BIT);
            GL11.glPushMatrix();
            try {
                GL11.glTranslatef(drawX, drawY, 0.0f);
                GL11.glScalef(s, s, 1.0f);
                comEnableBlend();
                if (r > 0.1f) {
                    dev.elistrr.com.render.ComGL.drawRoundedRectCorners(0.0f, 0.0f, boxW, hdrH, r, r, 0.0f, 0.0f, hdrCol);
                    dev.elistrr.com.render.ComGL.drawRoundedRectCorners(0.0f, hdrH, boxW, bodyH, 0.0f, 0.0f, r, r, bgCol);
                } else {
                    dev.elistrr.com.render.ComGL.drawRect(0.0f, 0.0f, boxW, hdrH, hdrCol);
                    dev.elistrr.com.render.ComGL.drawRect(0.0f, hdrH, boxW, bodyH, bgCol);
                }
                if (cfg.border && cfg.borderThickness > 0.01f) {
                    dev.elistrr.com.render.ComGL.drawRoundedOutline(0.0f, 0.0f, boxW, boxH, r, cfg.borderThickness, HudRenderer.parseArgb(cfg.borderColor, 0x9F000000));
                }
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                int titleW = ((Integer) mFrWidth.invoke(fontRenderer, title)).intValue();
                mFrDraw.invoke(fontRenderer, title, Integer.valueOf(2 + (maxW - titleW) / 2), Integer.valueOf(1), Integer.valueOf(0xFFFFFFFF), Boolean.valueOf(cfg.textShadow));
                for (int i = 0; i < filtered.size(); i++) {
                    int rowIdx = filtered.size() - 1 - i;
                    int ry = (int) (hdrH + rowIdx * fontH);
                    String left = lineNames.get(i);
                    String right = lineScores.get(i);
                    mFrDraw.invoke(fontRenderer, left, Integer.valueOf(2), Integer.valueOf(ry), Integer.valueOf(0xFFFFFFFF), Boolean.valueOf(cfg.textShadow));
                    if (!cfg.hideNumbers && !right.isEmpty()) {
                        int rw = ((Integer) mFrWidth.invoke(fontRenderer, right)).intValue();
                        mFrDraw.invoke(fontRenderer, right, Integer.valueOf((int) (boxW - rw - 1.0f)), Integer.valueOf(ry), Integer.valueOf(0xFFFFFFFF), Boolean.valueOf(cfg.textShadow));
                    }
                }
            } finally {
                GL11.glPopMatrix();
                GL11.glPopAttrib();
            }
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 scoreboard error: " + ex);
        }
    }

    @Redirect(
        method = "a(FZII)V",
        at = @At(value = "INVOKE", target = "Lbal;d()Z"),
        remap = false
    )
    private boolean comRedirectTabKey(@Coerce Object kb) {
        if (dev.elistrr.com.module.runtime.TabEditorState.isEnabled()) {
            return false;
        }
        try {
            return ((Boolean) Class.forName("bal").getMethod("d").invoke(kb)).booleanValue();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int comSavedAbTime = -1;

    @Inject(method = "a(FZII)V", at = @At("HEAD"), remap = false)
    private void comActionBarHead(float partialTicks, boolean hasScreen, int mouseX, int mouseY, CallbackInfo ci) {
        comSavedAbTime = -1;
        if (!dev.elistrr.com.module.runtime.ActionBarState.isEnabled()) {
            return;
        }
        try {
            if (comAbText == null) {
                comAbText = Class.forName("bbv").getDeclaredField("o");
                comAbText.setAccessible(true);
                comAbTime = Class.forName("bbv").getDeclaredField("p");
                comAbTime.setAccessible(true);
                comAbPlay = Class.forName("bbv").getDeclaredField("q");
                comAbPlay.setAccessible(true);
            }
            String abTxt = (String) comAbText.get(this);
            int abT = comAbTime.getInt(this);
            dev.elistrr.com.module.runtime.ActionBarState.currentText = abTxt == null ? "" : abTxt;
            dev.elistrr.com.module.runtime.ActionBarState.timeLeft = abT;
            dev.elistrr.com.module.runtime.ActionBarState.isPlaying = comAbPlay.getBoolean(this);
            if (abT > 0) {
                comSavedAbTime = abT;
                comAbTime.setInt(this, 0);
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(FZII)V", at = @At("RETURN"), remap = false)
    private void comRenderHud(float partialTicks, boolean hasScreen, int mouseX, int mouseY, CallbackInfo ci) {
        if (comSavedAbTime > 0 && comAbTime != null) {
            try {
                comAbTime.setInt(this, comSavedAbTime);
            } catch (Throwable ignored) {
            }
            comSavedAbTime = -1;
        }
        if (ComGuiState.isAnyOpen()) {
            return;
        }
        try {
            ensureReflect();
            Object mc = fMc.get(this);
            if (mc == null) {
                return;
            }
            populateSnapshots(mc, partialTicks);
            Object gs = fGameSettings.get(mc);
            boolean hideGui = gs != null && fHideGui.getBoolean(gs);
            boolean debugOpen = gs != null && fShowDebug.getBoolean(gs);
            int dw = fDisplayW.getInt(mc);
            int dh = fDisplayH.getInt(mc);
            Object sr = cScaledRes.newInstance(mc, Integer.valueOf(dw), Integer.valueOf(dh));
            int sw = ((Integer) mGetScaledW.invoke(sr)).intValue();
            int sh = ((Integer) mGetScaledH.invoke(sr)).intValue();
            dev.elistrr.com.module.runtime.SaturationState.updateCounter = fUpdateCounter.getInt(this);
            dev.elistrr.com.module.runtime.SaturationState.renderHungerOverlay(sw, sh, hideGui);
            dev.elistrr.com.module.runtime.DamageTintState.renderVignette(sw, sh, hideGui);
            dev.elistrr.com.module.runtime.F3DisplayState.debugScreenOpen = debugOpen;
            if (!dev.elistrr.com.module.runtime.ActionBarState.isEnabled()) {
                try {
                    if (comAbText == null) {
                        comAbText = Class.forName("bbv").getDeclaredField("o");
                        comAbText.setAccessible(true);
                        comAbTime = Class.forName("bbv").getDeclaredField("p");
                        comAbTime.setAccessible(true);
                        comAbPlay = Class.forName("bbv").getDeclaredField("q");
                        comAbPlay.setAccessible(true);
                    }
                    String abTxt = (String) comAbText.get(this);
                    dev.elistrr.com.module.runtime.ActionBarState.currentText = abTxt == null ? "" : abTxt;
                    dev.elistrr.com.module.runtime.ActionBarState.timeLeft = comAbTime.getInt(this);
                    dev.elistrr.com.module.runtime.ActionBarState.isPlaying = comAbPlay.getBoolean(this);
                } catch (Throwable ignored) {
                }
            }
            if (!hideGui && dev.elistrr.com.module.runtime.ShinyPotsState.isEnabled() && dev.elistrr.com.module.runtime.ShinyPotsState.cfg().renderGlintOverEntireSlot) {
                Object pl = fPlayer.get(mc);
                Object invObj = pl == null ? null : fInventory.get(pl);
                Object[] mainArr = invObj == null ? null : (Object[]) fMainInv.get(invObj);
                final Object tmObj = mGetTextureManager.invoke(mc);
                if (mainArr != null && tmObj != null) {
                    int hxBase = sw / 2 - 90;
                    int hyBase = sh - 19;
                    for (int hi = 0; hi < 9 && hi < mainArr.length; hi++) {
                        Object st = mainArr[hi];
                        if (st != null && cItemPotion.isInstance(mGetStackItem.invoke(st))) {
                            int pCol = ((Integer) mPotionColor.invoke(mGetStackItem.invoke(st), st, Integer.valueOf(0))).intValue();
                            dev.elistrr.com.module.runtime.ShinyPotsState.drawSlotGlint(hxBase + hi * 20, hyBase, 16.0f, 16.0f, pCol, new Runnable() {
                                @Override
                                public void run() {
                                    try { mBindResource.invoke(tmObj, valGlintRes); } catch (Throwable ignored) {}
                                }
                            });
                        }
                    }
                }
            }
            HudRenderer.renderIngame(sw, sh, dw, dh, hideGui, debugOpen);
            if (!hideGui && dev.elistrr.com.module.runtime.TabEditorState.isEnabled() && (ModuleSnapshots.tabListOpen || dev.elistrr.com.module.runtime.TabEditorState.toggleTabActive)) {
                render1710CustomTab(mc, sw, sh);
            }
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 GuiIngame HUD error: " + ex + " at " + (ex.getStackTrace().length > 0 ? ex.getStackTrace()[0] : "none"));
        }
    }

    private static Field comAbText;
    private static Field comAbTime;
    private static Field comAbPlay;

    @Inject(method = "a(Ljava/lang/String;Z)V", at = @At("RETURN"), remap = false)
    private void comCaptureActionBar(String msg, boolean animate, CallbackInfo ci) {
        dev.elistrr.com.module.runtime.ActionBarState.currentText = msg == null ? "" : msg;
        dev.elistrr.com.module.runtime.ActionBarState.timeLeft = 60;
        dev.elistrr.com.module.runtime.ActionBarState.isPlaying = animate;
    }

    @Inject(method = "d()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comBossBar(CallbackInfo ci) {
        try {
            ensureReflect();
            String bn = (String) fBossName.get(null);
            int bt = fBossTimer.getInt(null);
            if (bn != null && bt > 0) {
                float bh = fBossHealth.getFloat(null);
                dev.elistrr.com.module.runtime.BossBarState.update(bn, bh, true);
                if (dev.elistrr.com.module.runtime.BossBarState.isEnabled()) {
                    fBossTimer.setInt(null, bt - 1);
                    ci.cancel();
                }
            } else {
                dev.elistrr.com.module.runtime.BossBarState.update("", 0.0f, false);
            }
        } catch (Throwable ignored) {
        }
    }

    private void render1710CustomTab(Object mc, int sw, int sh) {
        try {
            dev.elistrr.com.config.ModuleConfigs.TabEditorConfig cfg = dev.elistrr.com.module.runtime.TabEditorState.cfg();
            Object player = fPlayer.get(mc);
            Object fr = fFontRenderer.get(mc);
            if (player == null || fr == null) return;
            Object nh = Class.forName("bjk").getField("a").get(player);
            if (nh == null) return;
            java.util.List<?> rawList = (java.util.List<?>) Class.forName("bjb").getField("b").get(nh);
            int maxPlayers = Class.forName("bjb").getField("c").getInt(nh);
            String selfName = String.valueOf(Class.forName("yz").getMethod("b_").invoke(player));
            Field fName = Class.forName("bjl").getField("a");
            Field fPing = Class.forName("bjl").getField("b");
            Object world = fWorld.get(mc);
            Object scoreboard = world == null ? null : Class.forName("ahb").getMethod("W").invoke(world);

            java.util.List<Object> list = new java.util.ArrayList<Object>();
            java.util.List<Object> selfList = new java.util.ArrayList<Object>();
            if (rawList != null) {
                for (Object info : rawList) {
                    if (info == null) continue;
                    String nm = String.valueOf(fName.get(info));
                    if (cfg.hideHypixelNpc && dev.elistrr.com.module.runtime.TabEditorState.isHypixelNpc(nm, nm, null)) continue;
                    if (cfg.moveSelfToTop && nm.equalsIgnoreCase(selfName)) selfList.add(info);
                    else list.add(info);
                }
            }
            list.addAll(0, selfList);
            int totalSlots = Math.max(list.size(), Math.min(80, Math.max(1, maxPlayers)));
            int rows = totalSlots;
            int cols = 1;
            while (rows > 20) {
                cols++;
                rows = (totalSlots + cols - 1) / cols;
            }
            int colW = Math.min(150, 300 / cols);
            int boxW = cols * colW + 1;
            int boxH = rows * 9 + 1;
            float s = cfg.scale;
            float drawX = (sw - boxW * s) * 0.5f;
            float drawY = 10.0f;
            dev.elistrr.com.hud.HudElement el = HudRenderer.findElement("tab_editor");
            if (el != null) {
                el.setScale(s);
                if (!cfg.lockToVanillaPosition) {
                    drawX = el.getX(sw, boxW * s);
                    drawY = el.getY(sh, boxH * s);
                }
                el.setRenderedBounds(drawX, drawY, boxW * s, boxH * s);
            }
            int bgCol = dev.elistrr.com.module.runtime.TabEditorState.parseArgb(cfg.backgroundColor, 0x80000000);
            int baseRowCol = dev.elistrr.com.module.runtime.TabEditorState.parseArgb(cfg.rowColor, 0x20FFFFFF);
            GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
            GL11.glPushMatrix();
            try {
                GL11.glTranslatef(drawX, drawY, 0.0f);
                GL11.glScalef(s, s, 1.0f);
                GL11.glDisable(GL11.GL_DEPTH_TEST);
                GL11.glDisable(GL11.GL_LIGHTING);
                comEnableBlend();
                dev.elistrr.com.render.ComGL.drawRect(-1.0f, -1.0f, cols * colW + 1.0f, rows * 9.0f + 1.0f, bgCol);
                for (int i = 0; i < totalSlots; i++) {
                    int sx = (i % cols) * colW;
                    int sy = (i / cols) * 9;
                    Object info = i < list.size() ? list.get(i) : null;
                    int ping = info == null ? 0 : fPing.getInt(info);
                    String nm = info == null ? "" : String.valueOf(fName.get(info));
                    boolean isSelf = info != null && nm.equalsIgnoreCase(selfName);
                    int rCol;
                    if (isSelf && cfg.highlightOwnName) {
                        int ownC = dev.elistrr.com.module.runtime.TabEditorState.parseArgb(cfg.ownNameColor, 0x66FF0000);
                        int oa = (ownC >>> 24) & 0xFF;
                        rCol = oa > 200 ? ((0x66 << 24) | (ownC & 0x00FFFFFF)) : ownC;
                    } else if (info != null && cfg.usePingColorForRow) {
                        rCol = dev.elistrr.com.module.runtime.TabEditorState.getPingRowTint(ping);
                    } else {
                        rCol = baseRowCol;
                    }
                    comEnableBlend();
                    dev.elistrr.com.render.ComGL.drawRect(sx, sy, colW - 1.0f, 8.0f, rCol);
                    if (info == null) continue;
                    int nameCol = (isSelf && cfg.highlightOwnName) ? (dev.elistrr.com.module.runtime.TabEditorState.parseArgb(cfg.ownNameColor, 0xFFFF0000) | 0xFF000000) : 0xFFFFFFFF;
                    GL11.glEnable(GL11.GL_TEXTURE_2D);
                    GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                    String shown = comTabName(scoreboard, nm);
                    if (comIsBlank(shown)) continue;
                    mFrDraw.invoke(fr, shown, Integer.valueOf(sx), Integer.valueOf(sy), Integer.valueOf(nameCol), Boolean.valueOf(cfg.addShadowForName));
                    if (!cfg.hidePing && (!cfg.hidePingIfOver500 || ping <= 500)) {
                        if (cfg.displayPingAsNumber) {
                            String pStr = String.valueOf(Math.max(0, ping));
                            int pw = ((Integer) mFrWidth.invoke(fr, pStr)).intValue();
                            mFrDraw.invoke(fr, pStr, Integer.valueOf(sx + colW - pw - 2), Integer.valueOf(sy), Integer.valueOf(dev.elistrr.com.module.runtime.TabEditorState.getPingColor(ping)), Boolean.valueOf(cfg.pingNumberShadow));
                        } else {
                            dev.elistrr.com.module.runtime.TabPreview.drawPingBars(sx + colW - 12, sy, ping);
                        }
                    }
                }
            } finally {
                GL11.glPopMatrix();
                GL11.glPopAttrib();
            }
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 tab editor error: " + ex);
        }
    }

    @Inject(method = "a(II)V", at = @At("HEAD"), remap = false)
    private void comIconTintBegin(int width, int height, CallbackInfo ci) {
        dev.elistrr.com.module.runtime.IconTint.begin();
    }

    @Inject(method = "a(II)V", at = @At("RETURN"), remap = false)
    private void comIconTintEnd(int width, int height, CallbackInfo ci) {
        dev.elistrr.com.module.runtime.IconTint.end();
    }

    @org.spongepowered.asm.mixin.injection.ModifyConstant(method = "a(FZII)V", constant = @org.spongepowered.asm.mixin.injection.Constant(intValue = 8453920), remap = false)
    private int comXpTextColor(int color) {
        return dev.elistrr.com.module.runtime.OverlayState.xpTextColor(color);
    }

    @Inject(method = "b(II)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comPumpkinHidden(int width, int height, CallbackInfo ci) {
        if (dev.elistrr.com.module.runtime.OverlayState.pumpkinOverlayAlpha() <= 0.01f) {
            ci.cancel();
        }
    }

    @org.spongepowered.asm.mixin.injection.ModifyArg(method = "b(II)V", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 0), index = 3, remap = false)
    private float comPumpkinAlpha(float alpha) {
        return alpha * dev.elistrr.com.module.runtime.OverlayState.pumpkinOverlayAlpha();
    }
}