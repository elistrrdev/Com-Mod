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
    private static Field fPlayer;
    private static Field fWorld;
    private static Field fRenderGlobal;
    private static Field fCurrentScreen;
    private static Field fObjectMouseOver;
    private static Field fEntityHit;
    private static Field fInventory;
    private static Field fArmorArr;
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
    private static Method mBflEnableDepth;
    private static Method mBflDisableDepth;
    private static Method mBflEnableBlend;
    private static Method mBflEnableAlpha;
    private static Method mBflDisableLight;
    private static Method mBflColor;
    private static Method mPlaySound;
    private static Method mGetStackItem;
    private static Method mGetMaxUseDuration;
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
        fArmorArr = invClass.getField("b");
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
        mBflEnableDepth = bflClass.getMethod("j");
        mBflDisableDepth = bflClass.getMethod("i");
        mBflEnableBlend = bflClass.getMethod("l");
        mBflEnableAlpha = bflClass.getMethod("d");
        mBflDisableLight = bflClass.getMethod("f");
        mBflColor = bflClass.getMethod("c", float.class, float.class, float.class, float.class);
        mPlaySound = entityClass.getMethod("a", String.class, float.class, float.class);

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
            return;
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

        ModuleSnapshots.ItemSlot held = ModuleSnapshots.ARMOR_SLOTS[0];
        int useCount = ((Integer) mGetUseCount.invoke(player)).intValue();
        if (useCount > 0 && held.nativeStack != null && cBow.isInstance(mGetStackItem.invoke(held.nativeStack))) {
            int maxUse = ((Integer) mGetMaxUseDuration.invoke(held.nativeStack)).intValue();
            float pull = (maxUse - useCount) / 20.0f;
            ModuleSnapshots.bowPull = Math.max(0.0f, Math.min(1.0f, pull));
        } else {
            ModuleSnapshots.bowPull = 0.0f;
        }

        ModuleSnapshots.checkBreakAlerts();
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
        if (ComGuiState.isAnyOpen() || ComGuiState.isSuppressCrosshair() || ComRuntime.isModuleEnabled("crosshair")) {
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

    @Inject(method = "a(F)V", at = @At("RETURN"), remap = false)
    private void comRenderHud(float partialTicks, CallbackInfo ci) {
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
            Object sr = cScaledRes.newInstance(mc);
            int sw = ((Integer) mGetScaledW.invoke(sr)).intValue();
            int sh = ((Integer) mGetScaledH.invoke(sr)).intValue();
            int dw = fDisplayW.getInt(mc);
            int dh = fDisplayH.getInt(mc);
            HudRenderer.renderIngame(sw, sh, dw, dh, hideGui, debugOpen);
        } catch (Throwable ex) {
            ComDebug.log("1.8.9 GuiIngame HUD error: " + ex);
        }
    }
}