package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.module.runtime.HudRenderer;
import dev.elistrr.com.module.runtime.ModuleSnapshots;
import dev.elistrr.com.module.runtime.Visuals17State;
import dev.elistrr.com.render.ComGuiState;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "avo", remap = false)
public abstract class GuiIngameMixin {
    private static boolean comIngameInit = false;
    private static Field fMc;
    private static Field fDisplayW;
    private static Field fDisplayH;
    private static Field fGameSettings;
    private static Field fHideGui;
    private static Field fShowDebug;
    private static Field fThirdPerson;
    private static Field fHealthHighlightTick;
    private static Field fTitleText;
    private static Field fSubtitleText;
    private static Field fTitleTimer;
    private static Field fTitleFadeIn;
    private static Field fTitleStay;
    private static Field fTitleFadeOut;
    private static Field fPlayer;
    private static Field fWorld;
    private static Field fRenderGlobal;
    private static Field fCurrentScreen;
    private static Field fObjectMouseOver;
    private static Field fEntityHit;
    private static Field fInventory;
    private static Field fMainInv;
    private static Field fArmorArr;
    private static Method mItemRegId;
    private static Object itemRegistry;
    private static Class<?> cItemStack;
    private static Class<?> cItemClass;
    private static Class<?> cItemPotion;
    private static java.lang.reflect.Constructor<?> cStackFromItem;
    private static java.lang.reflect.Constructor<?> cStackFromItemDmg;
    private static Field fStackSize;
    private static Field fPosX;
    private static Field fPosY;
    private static Field fPosZ;
    private static Field fYaw;
    private static Field fPitch;
    private static Field fBiomeName;
    private static Constructor<?> cScaledRes;
    private static Constructor<?> cBlockPos;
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
    private static Method mHasEffect;
    private static Method mGetTotalArmor;
    private static Method mGetEnchLevel;
    private static Method mGetHealth;
    private static Method mGetMaxHealth;
    private static Method mGetUseCount;
    private static Method mGetSwing;
    private static Method mIsSpectator;
    private static Method mGetTotalTime;
    private static Method mGetDayTime;
    private static Method mGetBiome;
    private static Method mGetDebugRenders;
    private static Method mGetRenderItem;
    private static Method mRenderItemGui;
    private static Method mRenderItemNoGlint;
    private static Method mEnableGuiLight;
    private static Method mDisableGuiLight;
    private static Method mBflEnableTex;
    private static Method mBflDisableTex;
    private static Method mBflEnableDepth;
    private static Method mBflDisableDepth;
    private static Method mBflEnableBlend;
    private static Method mBflDisableBlend;
    private static Method mBflEnableAlpha;
    private static Method mBflDisableLight;
    private static Method mBflColor;
    private static Method mBflBindTex;
    private static Method mBflBlendSep;
    private static Method mPlaySound;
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
    private static Method mGetFontRenderer;
    private static Method mFrWidth;
    private static Method mFrDraw;
    private static Field fFrHeight;
    private static Method mGetHeldItem;
    private static Field fUpdateCounter;
    private static Method mGetTexMgr;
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
    private static int comSavedTitleTimer = 0;
    private static boolean comTitleTimerSuppressed = false;
    private static Class<?> cGuiChat;
    private static Class<?> cGuiInventory;
    private static Class<?> cIMob;
    private static Class<?> cAnimal;
    private static Class<?> cVillager;
    private static Class<?> cPlayer;
    private static Class<?> cBow;
    private static Object cachedMc = null;

    private static void ensureReflect() throws Exception {
        if (comIngameInit) {
            return;
        }
        Class<?> ingame = Class.forName("avo");
        Class<?> mcClass = Class.forName("ave");
        Class<?> gsClass = Class.forName("avh");
        Class<?> srClass = Class.forName("avr");
        Class<?> playerClass = Class.forName("wn");
        Class<?> livingClass = Class.forName("pr");
        Class<?> entityClass = Class.forName("pk");
        Class<?> invClass = Class.forName("wm");
        Class<?> stackClass = Class.forName("zx");
        Class<?> nbtClass = Class.forName("dn");
        Class<?> worldClass = Class.forName("adm");
        Class<?> bpClass = Class.forName("cj");
        Class<?> biomeClass = Class.forName("ady");
        Class<?> rgClass = Class.forName("bfr");
        Class<?> mopClass = Class.forName("auh");
        Class<?> riClass = Class.forName("bjh");
        Class<?> rhClass = Class.forName("avc");
        Class<?> enchClass = Class.forName("ack");
        cGuiChat = Class.forName("awv");
        cGuiInventory = Class.forName("azc");
        cIMob = Class.forName("vq");
        cAnimal = Class.forName("tm");
        cVillager = Class.forName("wi");
        cPlayer = playerClass;
        cBow = Class.forName("yt");

        fMc = ingame.getDeclaredField("j");
        fMc.setAccessible(true);
        fHealthHighlightTick = ingame.getDeclaredField("F");
        fHealthHighlightTick.setAccessible(true);
        fTitleText = ingame.getDeclaredField("x");
        fTitleText.setAccessible(true);
        fSubtitleText = ingame.getDeclaredField("y");
        fSubtitleText.setAccessible(true);
        fTitleTimer = ingame.getDeclaredField("z");
        fTitleTimer.setAccessible(true);
        fTitleFadeIn = ingame.getDeclaredField("A");
        fTitleFadeIn.setAccessible(true);
        fTitleStay = ingame.getDeclaredField("B");
        fTitleStay.setAccessible(true);
        fTitleFadeOut = ingame.getDeclaredField("C");
        fTitleFadeOut.setAccessible(true);
        fDisplayW = mcClass.getField("d");
        fDisplayH = mcClass.getField("e");
        fGameSettings = mcClass.getField("t");
        fHideGui = gsClass.getField("aA");
        fShowDebug = gsClass.getField("aC");
        fThirdPerson = gsClass.getField("aB");
        fPlayer = mcClass.getField("h");
        fWorld = mcClass.getField("f");
        fRenderGlobal = mcClass.getField("g");
        fCurrentScreen = mcClass.getField("m");
        fObjectMouseOver = mcClass.getField("s");
        fEntityHit = mopClass.getField("d");
        fInventory = playerClass.getField("bi");
        fMainInv = invClass.getField("a");
        fArmorArr = invClass.getField("b");
        cItemStack = stackClass;
        cItemClass = Class.forName("zw");
        cItemPotion = Class.forName("aai");
        itemRegistry = cItemClass.getField("e").get(null);
        mItemRegId = Class.forName("cx").getMethod("c", Object.class);
        cStackFromItem = stackClass.getConstructor(cItemClass);
        cStackFromItemDmg = stackClass.getConstructor(cItemClass, int.class, int.class);
        fStackSize = stackClass.getField("b");
        fPosX = entityClass.getField("s");
        fPosY = entityClass.getField("t");
        fPosZ = entityClass.getField("u");
        fYaw = entityClass.getField("y");
        fPitch = entityClass.getField("z");
        fBiomeName = biomeClass.getField("ah");

        cScaledRes = srClass.getConstructor(mcClass);
        cBlockPos = bpClass.getConstructor(int.class, int.class, int.class);
        mGetScaledW = srClass.getMethod("a");
        mGetScaledH = srClass.getMethod("b");
        mGetCurrentItem = invClass.getMethod("h");
        mIsDamageable = stackClass.getMethod("e");
        mGetDamage = stackClass.getMethod("h");
        mGetMaxDamage = stackClass.getMethod("j");
        mGetDisplayName = stackClass.getMethod("q");
        mHasTag = stackClass.getMethod("n");
        mGetTag = stackClass.getMethod("o");
        mTagHasKey = nbtClass.getMethod("n", String.class);
        mTagGetByte = nbtClass.getMethod("d", String.class);
        mHasEffect = stackClass.getMethod("f");
        mGetStackItem = stackClass.getMethod("b");
        mGetMaxUseDuration = stackClass.getMethod("l");
        mGetTotalArmor = playerClass.getMethod("br");
        mGetEnchLevel = enchClass.getMethod("a", int.class, stackClass);
        mGetHealth = livingClass.getMethod("bn");
        mGetMaxHealth = livingClass.getMethod("bu");
        mGetUseCount = playerClass.getMethod("bR");
        mGetSwing = livingClass.getMethod("l", float.class);
        mIsSpectator = playerClass.getMethod("v");
        mGetTotalTime = worldClass.getMethod("K");
        mGetDayTime = worldClass.getMethod("L");
        mGetBiome = worldClass.getMethod("b", bpClass);
        mGetDebugRenders = rgClass.getMethod("f");
        mGetRenderItem = mcClass.getMethod("ag");
        mRenderItemGui = riClass.getMethod("b", stackClass, int.class, int.class);
        mRenderItemNoGlint = riClass.getMethod("a", stackClass, int.class, int.class);
        mEnableGuiLight = rhClass.getMethod("c");
        mDisableGuiLight = rhClass.getMethod("a");
        Class<?> bflClass = Class.forName("bfl");
        mBflEnableTex = bflClass.getMethod("w");
        mBflDisableTex = bflClass.getMethod("x");
        mBflEnableDepth = bflClass.getMethod("j");
        mBflDisableDepth = bflClass.getMethod("i");
        mBflEnableBlend = bflClass.getMethod("l");
        mBflDisableBlend = bflClass.getMethod("k");
        mBflEnableAlpha = bflClass.getMethod("d");
        mBflDisableLight = bflClass.getMethod("f");
        mBflColor = bflClass.getMethod("c", float.class, float.class, float.class, float.class);
        mBflBindTex = bflClass.getMethod("i", int.class);
        mBflBlendSep = bflClass.getMethod("a", int.class, int.class, int.class, int.class);
        dev.elistrr.com.render.ComGL.afterOverlayHook = new Runnable() {
            @Override
            public void run() {
                syncBflForGui();
            }
        };
        mPlaySound = entityClass.getMethod("a", String.class, float.class, float.class);
        mGetActivePotions = livingClass.getMethod("bl");
        Class<?> pfClass = Class.forName("pf");
        Class<?> peClass = Class.forName("pe");
        mPotId = pfClass.getMethod("a");
        mPotDur = pfClass.getMethod("b");
        mPotAmp = pfClass.getMethod("c");
        mPotNameKey = peClass.getMethod("a");
        mPotIsBad = peClass.getMethod("g");
        mPotColor = peClass.getMethod("k");
        arrPotions = (Object[]) peClass.getField("a").get(null);
        mI18nFormat = Class.forName("bnq").getMethod("a", String.class, Object[].class);
        Class<?> aukClass = Class.forName("auk");
        Class<?> auoClass = Class.forName("auo");
        Class<?> aumClass = Class.forName("aum");
        Class<?> aulClass = Class.forName("aul");
        Class<?> auqClass = Class.forName("auq");
        mObjScoreboard = aukClass.getMethod("a");
        mObjDisplay = aukClass.getMethod("d");
        mWorldScoreboard = worldClass.getMethod("Z");
        mSbObjectiveInSlot = auoClass.getMethod("a", int.class);
        mSbScores = auoClass.getMethod("i", aukClass);
        mSbPlayerTeam = auoClass.getMethod("h", String.class);
        mScoreName = aumClass.getMethod("e");
        mScoreVal = aumClass.getMethod("c");
        mTeamFormat = aulClass.getMethod("a", auqClass, String.class);
        mGetFontRenderer = ingame.getMethod("f");
        Class<?> frClass = Class.forName("avn");
        mFrWidth = frClass.getMethod("a", String.class);
        mFrDraw = frClass.getMethod("a", String.class, float.class, float.class, int.class, boolean.class);
        fFrHeight = frClass.getField("a");
        mGetHeldItem = livingClass.getMethod("bA");
        fUpdateCounter = ingame.getDeclaredField("n");
        fUpdateCounter.setAccessible(true);
        mGetTexMgr = mcClass.getMethod("P");
        mBindResource = Class.forName("bmj").getMethod("a", Class.forName("jy"));
        valIconsRes = Class.forName("avp").getField("d").get(null);
        mGetFoodStats = playerClass.getMethod("cl");
        Class<?> fsClass = Class.forName("xg");
        fFoodLevel = fsClass.getDeclaredField("a");
        fFoodLevel.setAccessible(true);
        fSatLevel = fsClass.getDeclaredField("b");
        fSatLevel.setAccessible(true);
        fCapabilities = playerClass.getField("bA");
        fCreative = Class.forName("wl").getField("d");
        fRiding = entityClass.getField("m");
        cLivingBase = livingClass;
        cItemFood = Class.forName("zs");
        mFoodHeal = cItemFood.getMethod("h", stackClass);
        mFoodSat = cItemFood.getMethod("i", stackClass);
        Class<?> bsClass = Class.forName("bfc");
        fBossName = bsClass.getField("c");
        fBossHealth = bsClass.getField("a");
        fBossTimer = bsClass.getField("b");
        valGlintRes = Class.forName("jy").getConstructor(String.class).newInstance("textures/misc/enchanted_item_glint.png");
        mPotionColor = cItemPotion.getMethod("a", stackClass, int.class);
        dev.elistrr.com.module.runtime.SaturationState.bindIconsTexture = new Runnable() {
            @Override
            public void run() {
                if (cachedMc == null) return;
                try {
                    Object tm = mGetTexMgr.invoke(cachedMc);
                    if (tm != null && valIconsRes != null) {
                        mBindResource.invoke(tm, valIconsRes);
                    }
                } catch (Throwable ignored) {
                }
            }
        };

        ModuleSnapshots.itemIconDrawer = new ModuleSnapshots.ItemIconDrawer() {
            @Override
            public void draw(Object nativeStack, float x, float y, float scale, boolean showGlint) {
                if (cachedMc == null || nativeStack == null) return;
                GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
                GL11.glPushMatrix();
                try {
                    Object ri = mGetRenderItem.invoke(cachedMc);
                    GL11.glTranslatef(x, y, 200.0f);
                    GL11.glScalef(scale, scale, 1.0f);
                    GL11.glEnable(GL11.GL_TEXTURE_2D);
                    GL11.glEnable(GL11.GL_ALPHA_TEST);
                    GL11.glAlphaFunc(GL11.GL_GREATER, 0.1f);
                    GL11.glEnable(GL11.GL_DEPTH_TEST);
                    GL11.glEnable(GL11.GL_BLEND);
                    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                    GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                    mBflEnableTex.invoke(null);
                    mBflEnableAlpha.invoke(null);
                    mBflEnableDepth.invoke(null);
                    mBflEnableBlend.invoke(null);
                    mBflBindTex.invoke(null, Integer.valueOf(0));
                    GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
                    mBflColor.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
                    mEnableGuiLight.invoke(null);
                    if (showGlint) {
                        mRenderItemGui.invoke(ri, nativeStack, Integer.valueOf(0), Integer.valueOf(0));
                    } else {
                        mRenderItemNoGlint.invoke(ri, nativeStack, Integer.valueOf(0), Integer.valueOf(0));
                    }
                } catch (Throwable ignored) {
                } finally {
                    try {
                        mDisableGuiLight.invoke(null);
                        mBflDisableLight.invoke(null);
                        mBflDisableDepth.invoke(null);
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
                        Object heldStack = mGetHeldItem.invoke(player);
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
            dev.elistrr.com.module.runtime.NickHiderState.clearOthers();
            return;
        }
        try {
            Object selfName = player.getClass().getMethod("e_").invoke(player);
            if (selfName != null) {
                dev.elistrr.com.module.runtime.NickHiderState.setLocalPlayerName(selfName.toString());
            }
            if (dev.elistrr.com.module.runtime.NickHiderState.isEnabled() && dev.elistrr.com.module.runtime.NickHiderState.cfg().hideOthersNames) {
                java.util.List<?> pe = (java.util.List<?>) Class.forName("adm").getField("j").get(world);
                if (pe != null) {
                    for (int i = 0; i < pe.size(); i++) {
                        Object p = pe.get(i);
                        if (p != null && p != player) {
                            Object pn = p.getClass().getMethod("e_").invoke(p);
                            if (pn != null) dev.elistrr.com.module.runtime.NickHiderState.registerOtherPlayer(pn.toString());
                        }
                    }
                }
                Object nh = Class.forName("ave").getMethod("u").invoke(mc);
                if (nh != null) {
                    java.util.Collection<?> infoMap = (java.util.Collection<?>) Class.forName("bcy").getMethod("d").invoke(nh);
                    if (infoMap != null) {
                        for (Object info : infoMap) {
                            if (info == null) continue;
                            Object gp = Class.forName("bdc").getMethod("a").invoke(info);
                            if (gp != null) {
                                Object gn = gp.getClass().getMethod("getName").invoke(gp);
                                if (gn != null) dev.elistrr.com.module.runtime.NickHiderState.registerOtherPlayer(gn.toString());
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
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
        ModuleSnapshots.yaw = fYaw.getFloat(player);
        ModuleSnapshots.pitch = fPitch.getFloat(player);
        ModuleSnapshots.playerHealth = ((Float) mGetHealth.invoke(player)).floatValue();
        ModuleSnapshots.playerMaxHealth = ((Float) mGetMaxHealth.invoke(player)).floatValue();
        ModuleSnapshots.swingProgress = ((Float) mGetSwing.invoke(player, Float.valueOf(partialTicks))).floatValue();
        ModuleSnapshots.isSpectator = Boolean.TRUE.equals(mIsSpectator.invoke(player));
        ModuleSnapshots.totalArmor = ((Integer) mGetTotalArmor.invoke(player)).intValue();

        long totalT = ((Long) mGetTotalTime.invoke(world)).longValue();
        long dayT = ((Long) mGetDayTime.invoke(world)).longValue();
        ModuleSnapshots.updateDayRollover(totalT, dayT);

        Object bp = cBlockPos.newInstance(
            Integer.valueOf((int) Math.floor(ModuleSnapshots.posX)),
            Integer.valueOf((int) Math.floor(ModuleSnapshots.posY)),
            Integer.valueOf((int) Math.floor(ModuleSnapshots.posZ))
        );
        Object biome = mGetBiome.invoke(world, bp);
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
                Object potItem = Class.forName("zy").getField("bz").get(null);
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
                ComDebug.log("1.8.9 ItemCatalog loaded count=" + dev.elistrr.com.module.runtime.ItemCatalog.CATALOG.size() + " ok=" + ok + " fail=" + fail);
            } catch (Throwable ex) {
                ComDebug.log("1.8.9 ItemCatalog load error: " + ex);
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

        ModuleSnapshots.ItemSlot held = ModuleSnapshots.ARMOR_SLOTS[0];
        int useCount = ((Integer) mGetUseCount.invoke(player)).intValue();
        if (useCount > 0 && held.nativeStack != null && cBow.isInstance(mGetStackItem.invoke(held.nativeStack))) {
            int maxUse = ((Integer) mGetMaxUseDuration.invoke(held.nativeStack)).intValue();
            float pull = (maxUse - useCount) / 20.0f;
            ModuleSnapshots.bowPull = Math.max(0.0f, Math.min(1.0f, pull));
        } else {
            ModuleSnapshots.bowPull = 0.0f;
        }

        lastPartialTicks = partialTicks;
        try {
            Object fs = mGetFoodStats.invoke(player);
            if (fs != null) {
                dev.elistrr.com.module.runtime.SaturationState.foodLevel = fFoodLevel.getInt(fs);
                dev.elistrr.com.module.runtime.SaturationState.saturationLevel = fSatLevel.getFloat(fs);
            }
            Object caps = fCapabilities.get(player);
            boolean creative = caps != null && fCreative.getBoolean(caps);
            boolean spec = ModuleSnapshots.isSpectator;
            Object riding = fRiding.get(player);
            dev.elistrr.com.module.runtime.SaturationState.showFoodBar = !creative && !spec && !(riding != null && cLivingBase.isInstance(riding));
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
            for (Object pf : pots) {
                if (pf == null) continue;
                int id = ((Integer) mPotId.invoke(pf)).intValue();
                int dur = ((Integer) mPotDur.invoke(pf)).intValue();
                int amp = ((Integer) mPotAmp.invoke(pf)).intValue();
                if (id < 0 || id >= arrPotions.length || arrPotions[id] == null) continue;
                Object pe = arrPotions[id];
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
                String key = String.valueOf(mPotNameKey.invoke(pe));
                entry.name = String.valueOf(mI18nFormat.invoke(null, key, new Object[0]));
                entry.isBad = Boolean.TRUE.equals(mPotIsBad.invoke(pe));
                entry.liquidColor = ((Integer) mPotColor.invoke(pe)).intValue();
                ModuleSnapshots.ACTIVE_POTIONS.add(entry);
            }
        }
    }

    private static void syncBflForGui() {
        try {
            mBflBindTex.invoke(null, Integer.valueOf(0));
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
            mBflDisableTex.invoke(null);
            mBflEnableTex.invoke(null);
            mBflDisableBlend.invoke(null);
            mBflEnableBlend.invoke(null);
            mBflEnableAlpha.invoke(null);
            mBflBlendSep.invoke(null, Integer.valueOf(770), Integer.valueOf(771), Integer.valueOf(1), Integer.valueOf(0));
            mBflColor.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
        } catch (Throwable ignored) {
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
        out.hasGlint = Boolean.TRUE.equals(mHasEffect.invoke(stack));
        boolean unb = false;
        if (Boolean.TRUE.equals(mHasTag.invoke(stack))) {
            Object tag = mGetTag.invoke(stack);
            if (tag != null && Boolean.TRUE.equals(mTagHasKey.invoke(tag, "Unbreakable"))) {
                unb = ((Byte) mTagGetByte.invoke(tag, "Unbreakable")).byteValue() != 0;
            }
        }
        out.unbreakable = unb;
    }

    @Inject(method = "b()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void comShowCrosshair(CallbackInfoReturnable<Boolean> cir) {
        if (ComGuiState.isAnyOpen() || ComGuiState.isSuppressCrosshair() || ComRuntime.isModuleEnabled("crosshair") || dev.elistrr.com.module.runtime.CrosshairRenderer.hiddenInThirdPerson()) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Inject(method = "d(Lavr;)V", at = @At("HEAD"), remap = false)
    private void comSuppressHealthFlash(CallbackInfo ci) {
        if (!Visuals17State.oldHealthFlashing()) {
            return;
        }
        try {
            ensureReflect();
            fHealthHighlightTick.setLong(this, 0L);
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(Lauk;Lavr;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comCaptureScoreboard(@Coerce Object objective, @Coerce Object scaledRes, CallbackInfo ci) {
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
            if (cfg.hideScoreboard || ModuleSnapshots.scoreboardHiddenByKey || filtered.isEmpty()) {
                return;
            }
            final Object fr = mGetFontRenderer.invoke(this);
            if (fr == null) {
                return;
            }
            final Object board = sb;
            final java.util.List<Object> rows = filtered;
            final int sw = ((Integer) mGetScaledW.invoke(scaledRes)).intValue();
            final int sh = ((Integer) mGetScaledH.invoke(scaledRes)).intValue();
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
            ComDebug.log("1.8.9 scoreboard error: " + ex);
        }
    }

    private static void comDrawScoreboard(Object fr, Object sb, java.util.List<Object> filtered, int sw, int sh) {
        try {
            dev.elistrr.com.config.ModuleConfigs.ScoreboardConfig cfg = ComRuntime.getModuleConfigs().scoreboard;
            int fontH = fFrHeight.getInt(fr);
            String title = ModuleSnapshots.scoreboardTitle;
            int maxW = ((Integer) mFrWidth.invoke(fr, title)).intValue();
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
                int w = ((Integer) mFrWidth.invoke(fr, cfg.hideNumbers ? left : (left + ": " + right))).intValue();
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
                drawX = sw - boxW - 1.0f;
                drawY = sh * 0.5f + bodyH / 3.0f - boxH;
                if (el != null) {
                    el.setScale(s);
                    el.setRenderedBounds(drawX, drawY, boxW * s, boxH * s);
                }
            } else {
                drawX = el.getX(sw);
                drawY = el.getY(sh);
                if (drawX + boxW * s > sw) drawX = Math.max(0.0f, sw - boxW * s);
                if (drawY + boxH * s > sh) drawY = Math.max(0.0f, sh - boxH * s);
                el.setScale(s);
                el.setRenderedBounds(drawX, drawY, boxW * s, boxH * s);
            }
            float r = cfg.roundedCorners ? 3.0f : 0.0f;
            int hdrCol = HudRenderer.parseArgb(cfg.headerColor, 0x60000000);
            int bgCol = HudRenderer.parseArgb(cfg.backgroundColor, 0x50000000);
            GL11.glPushMatrix();
            try {
                GL11.glTranslatef(drawX, drawY, 0.0f);
                GL11.glScalef(s, s, 1.0f);
                mBflDisableBlend.invoke(null);
                mBflEnableBlend.invoke(null);
                mBflBlendSep.invoke(null, Integer.valueOf(770), Integer.valueOf(771), Integer.valueOf(1), Integer.valueOf(0));
                mBflEnableTex.invoke(null);
                mBflDisableTex.invoke(null);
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
                mBflBindTex.invoke(null, Integer.valueOf(0));
                mBflEnableTex.invoke(null);
                mBflEnableBlend.invoke(null);
                mBflEnableAlpha.invoke(null);
                mBflColor.invoke(null, Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f), Float.valueOf(1.0f));
                int titleW = ((Integer) mFrWidth.invoke(fr, title)).intValue();
                mFrDraw.invoke(fr, title, Float.valueOf(2.0f + (maxW - titleW) * 0.5f), Float.valueOf(1.0f), Integer.valueOf(0xFFFFFFFF), Boolean.valueOf(cfg.textShadow));
                for (int i = 0; i < filtered.size(); i++) {
                    int rowIdx = filtered.size() - 1 - i;
                    float ry = hdrH + rowIdx * fontH;
                    String left = lineNames.get(i);
                    String right = lineScores.get(i);
                    mFrDraw.invoke(fr, left, Float.valueOf(2.0f), Float.valueOf(ry), Integer.valueOf(0xFFFFFFFF), Boolean.valueOf(cfg.textShadow));
                    if (!cfg.hideNumbers && !right.isEmpty()) {
                        int rw = ((Integer) mFrWidth.invoke(fr, right)).intValue();
                        mFrDraw.invoke(fr, right, Float.valueOf(boxW - rw - 1.0f), Float.valueOf(ry), Integer.valueOf(0xFFFFFFFF), Boolean.valueOf(cfg.textShadow));
                    }
                }
            } finally {
                GL11.glPopMatrix();
                syncBflForGui();
            }
        } catch (Throwable ex) {
            ComDebug.log("1.8.9 scoreboard error: " + ex);
        }
    }

    @Inject(method = "a(F)V", at = @At("HEAD"), remap = false)
    private void comCaptureTitlesHead(float partialTicks, CallbackInfo ci) {
        if (!ComRuntime.isModuleEnabled("titles")) {
            return;
        }
        try {
            ensureReflect();
            int timer = fTitleTimer.getInt(this);
            if (timer > 0) {
                int fadeIn = fTitleFadeIn.getInt(this);
                int stay = fTitleStay.getInt(this);
                int fadeOut = fTitleFadeOut.getInt(this);
                float t = timer - partialTicks;
                float alpha = 1.0f;
                if (timer > fadeOut + stay) {
                    alpha = 1.0f - (t - (fadeOut + stay)) / Math.max(1.0f, fadeIn);
                } else if (timer <= fadeOut) {
                    alpha = t / Math.max(1.0f, fadeOut);
                }
                ModuleSnapshots.activeTitleAlpha = Math.max(0.0f, Math.min(1.0f, alpha));
                ModuleSnapshots.activeTitle = String.valueOf(fTitleText.get(this));
                ModuleSnapshots.activeSubtitle = String.valueOf(fSubtitleText.get(this));
                comSavedTitleTimer = timer;
                comTitleTimerSuppressed = true;
                fTitleTimer.setInt(this, 0);
            } else {
                ModuleSnapshots.activeTitleAlpha = 0.0f;
                ModuleSnapshots.activeTitle = "";
                ModuleSnapshots.activeSubtitle = "";
                comTitleTimerSuppressed = false;
            }
        } catch (Throwable ignored) {
            comTitleTimerSuppressed = false;
        }
    }

    private static int comSavedAbTime = -1;

    @Inject(method = "a(F)V", at = @At("HEAD"), remap = false)
    private void comActionBarHead(float partialTicks, CallbackInfo ci) {
        comSavedAbTime = -1;
        if (!dev.elistrr.com.module.runtime.ActionBarState.isEnabled()) {
            return;
        }
        try {
            if (comAbText == null) {
                comAbText = Class.forName("avo").getDeclaredField("o");
                comAbText.setAccessible(true);
                comAbTime = Class.forName("avo").getDeclaredField("p");
                comAbTime.setAccessible(true);
                comAbPlay = Class.forName("avo").getDeclaredField("q");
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

    @Inject(method = "a(F)V", at = @At("RETURN"), remap = false)
    private void comRenderHud(float partialTicks, CallbackInfo ci) {
        if (comSavedAbTime > 0 && comAbTime != null) {
            try {
                comAbTime.setInt(this, comSavedAbTime);
            } catch (Throwable ignored) {
            }
            comSavedAbTime = -1;
        }
        if (comTitleTimerSuppressed) {
            comTitleTimerSuppressed = false;
            try {
                fTitleTimer.setInt(this, comSavedTitleTimer);
            } catch (Throwable ignored) {
            }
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
            if (ComRuntime.isModuleEnabled("titles")) {
                ModuleSnapshots.activeTitleAlpha = Math.max(0.0f, ModuleSnapshots.activeTitleAlpha);
            }
            populateSnapshots(mc, partialTicks);
            Object gs = fGameSettings.get(mc);
            boolean hideGui = gs != null && fHideGui.getBoolean(gs);
            boolean debugOpen = gs != null && fShowDebug.getBoolean(gs);
            Object sr = cScaledRes.newInstance(mc);
            int sw = ((Integer) mGetScaledW.invoke(sr)).intValue();
            int sh = ((Integer) mGetScaledH.invoke(sr)).intValue();
            int dw = fDisplayW.getInt(mc);
            int dh = fDisplayH.getInt(mc);
            dev.elistrr.com.module.runtime.SaturationState.updateCounter = fUpdateCounter.getInt(this);
            dev.elistrr.com.module.runtime.SaturationState.renderHungerOverlay(sw, sh, hideGui);
            dev.elistrr.com.module.runtime.DamageTintState.renderVignette(sw, sh, hideGui);
            dev.elistrr.com.module.runtime.F3DisplayState.debugScreenOpen = debugOpen;
            if (!dev.elistrr.com.module.runtime.ActionBarState.isEnabled()) {
                try {
                    if (comAbText == null) {
                        comAbText = Class.forName("avo").getDeclaredField("o");
                        comAbText.setAccessible(true);
                        comAbTime = Class.forName("avo").getDeclaredField("p");
                        comAbTime.setAccessible(true);
                        comAbPlay = Class.forName("avo").getDeclaredField("q");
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
                final Object tmObj = mGetTexMgr.invoke(mc);
                if (mainArr != null && tmObj != null) {
                    int hxBase = sw / 2 - 90;
                    int hyBase = sh - 19;
                    for (int hi = 0; hi < 9 && hi < mainArr.length; hi++) {
                        Object st = mainArr[hi];
                        if (st != null && cItemPotion.isInstance(mGetStackItem.invoke(st))) {
                            int pCol = ((Integer) mPotionColor.invoke(mGetStackItem.invoke(st), st, Integer.valueOf(0))).intValue();
                            final int prevTex = org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
                            dev.elistrr.com.module.runtime.ShinyPotsState.drawSlotGlint(hxBase + hi * 20, hyBase, 16.0f, 16.0f, pCol, new Runnable() {
                                @Override
                                public void run() {
                                    try { mBindResource.invoke(tmObj, valGlintRes); } catch (Throwable ignored) {}
                                }
                            }, new Runnable() {
                                @Override
                                public void run() {
                                    org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, prevTex);
                                }
                            });
                        }
                    }
                }
            }
            syncBflForGui();
            HudRenderer.renderIngame(sw, sh, dw, dh, hideGui, debugOpen);
        } catch (Throwable ex) {
            ComDebug.log("1.8.9 GuiIngame HUD error: " + ex);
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

    @Inject(method = "j()V", at = @At("HEAD"), cancellable = true, remap = false)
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

    @Inject(method = "d(Lavr;)V", at = @At("HEAD"), remap = false)
    private void comIconTintBegin(@Coerce Object res, CallbackInfo ci) {
        dev.elistrr.com.module.runtime.IconTint.begin();
    }

    @Inject(method = "d(Lavr;)V", at = @At("RETURN"), remap = false)
    private void comIconTintEnd(@Coerce Object res, CallbackInfo ci) {
        dev.elistrr.com.module.runtime.IconTint.end();
    }

    @org.spongepowered.asm.mixin.injection.ModifyConstant(method = "b(Lavr;I)V", constant = @org.spongepowered.asm.mixin.injection.Constant(intValue = 8453920), remap = false)
    private int comXpTextColor(int color) {
        return dev.elistrr.com.module.runtime.OverlayState.xpTextColor(color);
    }

    @Inject(method = "e(Lavr;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comPumpkinHidden(@Coerce Object res, CallbackInfo ci) {
        if (dev.elistrr.com.module.runtime.OverlayState.pumpkinOverlayAlpha() <= 0.01f) {
            ci.cancel();
        }
    }

    @org.spongepowered.asm.mixin.injection.ModifyArg(method = "e(Lavr;)V", at = @At(value = "INVOKE", target = "Lbfl;c(FFFF)V", ordinal = 0), index = 3, remap = false)
    private float comPumpkinAlpha(float alpha) {
        return alpha * dev.elistrr.com.module.runtime.OverlayState.pumpkinOverlayAlpha();
    }
}