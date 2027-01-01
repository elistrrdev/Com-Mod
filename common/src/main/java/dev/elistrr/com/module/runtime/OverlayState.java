package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

public final class OverlayState {
    private OverlayState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("overlay");
    }

    public static ModuleConfigs.OverlayConfig cfg() {
        return ComRuntime.getModuleConfigs().overlay;
    }

    public static boolean allowGlint(boolean inInventory) {
        if (!isEnabled()) {
            return true;
        }
        String mode = cfg().enchantmentGlint;
        if ("None".equalsIgnoreCase(mode)) {
            return false;
        }
        if ("Inventory Only".equalsIgnoreCase(mode)) {
            return inInventory;
        }
        return true;
    }

    public static boolean minimalViewBobbing() {
        return isEnabled() && cfg().minimalViewBobbing;
    }

    public static boolean noMapBobbing() {
        return isEnabled() && cfg().noMapBobbing;
    }

    public static float fireOverlayHeight() {
        return isEnabled() ? cfg().fireOverlayHeight : 1.0f;
    }

    public static float fireBlockHeight() {
        return isEnabled() ? cfg().fireBlockHeight : 1.0f;
    }

    public static float pumpkinOverlayAlpha() {
        return isEnabled() ? cfg().pumpkinOverlay : 1.0f;
    }

    public static boolean hideArmorSlot(int armorType, boolean isSelf) {
        if (!isEnabled()) {
            return false;
        }
        ModuleConfigs.OverlayConfig c = cfg();
        if (c.onlyHideForSelf && !isSelf) {
            return false;
        }
        if (armorType == 0) return c.hideBoots;
        if (armorType == 1) return c.hideLeggings;
        if (armorType == 2) return c.hideChestplate;
        if (armorType == 3) return c.hideHelmet;
        return false;
    }

    public static boolean hideEntityShadow() {
        return isEnabled() && !cfg().entityShadows;
    }

    public static boolean hideFireOverlay() {
        return isEnabled() && cfg().disableFireOverlay;
    }

    public static boolean hideDamageOverlay() {
        return isEnabled() && cfg().disableDamageOverlay;
    }

    private static final Mc.M BLOCK_BY_ID = Mc.m("afh.c", "aji.e", int.class);
    private static final int[] FOLIAGE_IDS = {31, 32, 37, 38, 175};
    private static final Object[] FOLIAGE = new Object[FOLIAGE_IDS.length];
    private static final Mc.F RIDER = Mc.f("pk.l", "sa.l");
    private static final Mc.F DEATH_TIME = Mc.f("pr.ax", "sv.aA");
    private static final Mc.F HURT_TIME = Mc.f("pr.au", "sv.ax");
    private static final Mc.F IN_GROUND = Mc.f("wq.i", "zc.i");
    private static final Mc.M STATE_BLOCK = Mc.m("alz.c", "aji.F");
    private static final Mc.M POS_Y = Mc.m("df.o", "aji.F");
    private static final Mc.F TESSELLATOR = Mc.f("bfd.b", "bmh.a");
    private static final Mc.F INTS = Mc.f("bfd.b", "bmh.f");
    private static final Mc.F USED = Mc.f("bfd.e", "bmh.p");
    private static final Mc.F FORMAT = Mc.f("bfd.m", "bmh.p");
    private static final Mc.M FORMAT_INTS = Mc.m("bmu.f", "bmh.a");
    private static final ThreadLocal<int[]> BLOCK_START = new ThreadLocal<int[]>() {
        @Override
        protected int[] initialValue() {
            return new int[]{-1};
        }
    };
    private static final Mc.F MODEL_HIDDEN = Mc.f("bct.k", "bix.k");
    private static final Mc.F[] HORSE_HEAD = horseHead();
    private static final Mc.M ITEM_IN_HAND = Mc.m("pr.bA", "sv.be");
    private static final Mc.M ITEM_OF_STACK = Mc.m("zx.b", "add.b");
    private static volatile Object fireBlock;
    private static volatile boolean foliageHidden = false;
    private static volatile float fireScale = 1.0f;
    private static volatile java.util.IdentityHashMap<Object, Object> stateBlocks = new java.util.IdentityHashMap<Object, Object>();
    private static boolean chunkHide = false;
    private static float chunkFire = 1.0f;
    private static boolean horseHidden = false;
    public static boolean allNametagsHidden = false;

    private static Mc.F[] horseHead() {
        String names = "abcdefghijPQRS";
        Mc.F[] out = new Mc.F[names.length()];
        for (int i = 0; i < out.length; i++) {
            out[i] = Mc.f("bbh." + names.charAt(i), "bhs." + names.charAt(i));
        }
        return out;
    }

    public static boolean refreshChunkOptions() {
        boolean hide = isEnabled() && cfg().hideFoliage;
        float fire = fireBlockHeight();
        if (FOLIAGE[0] == null) {
            for (int i = 0; i < FOLIAGE.length; i++) {
                FOLIAGE[i] = BLOCK_BY_ID.call(null, Integer.valueOf(FOLIAGE_IDS[i]));
            }
            fireBlock = BLOCK_BY_ID.call(null, Integer.valueOf(51));
        }
        foliageHidden = hide;
        fireScale = fire;
        boolean changed = hide != chunkHide || fire != chunkFire;
        chunkHide = hide;
        chunkFire = fire;
        return changed;
    }

    private static Object blockOf(Object state) {
        Object block = stateBlocks.get(state);
        if (block != null || state == null) {
            return block;
        }
        block = STATE_BLOCK.call(state);
        synchronized (FOLIAGE) {
            java.util.IdentityHashMap<Object, Object> next = new java.util.IdentityHashMap<Object, Object>(stateBlocks);
            next.put(state, block);
            stateBlocks = next;
        }
        return block;
    }

    public static boolean beginBlock(Object stateOrBlock, Object buffer) {
        Object block = Mc.V18 ? blockOf(stateOrBlock) : stateOrBlock;
        int[] start = BLOCK_START.get();
        start[0] = -1;
        if (hidesBlock(block)) {
            return true;
        }
        if (resizesBlock(block)) {
            start[0] = USED.getInt(Mc.V18 ? buffer : TESSELLATOR.get(null));
        }
        return false;
    }

    public static int blockY(Object pos) {
        return BLOCK_START.get()[0] < 0 ? 0 : POS_Y.callInt(pos);
    }

    public static void endBlock(Object stateOrBlock, Object buffer, int blockY) {
        int[] start = BLOCK_START.get();
        int from = start[0];
        start[0] = -1;
        if (from < 0) {
            return;
        }
        if (Mc.V18) {
            java.nio.IntBuffer ints = (java.nio.IntBuffer) INTS.get(buffer);
            int size = FORMAT_INTS.callInt(FORMAT.get(buffer));
            for (int v = from; v < USED.getInt(buffer); v++) {
                int i = v * size + 1;
                ints.put(i, Float.floatToRawIntBits(resizeY(Float.intBitsToFloat(ints.get(i)), blockY)));
            }
            return;
        }
        Object tessellator = TESSELLATOR.get(null);
        int[] ints = (int[]) INTS.get(tessellator);
        for (int i = from + 1; ints != null && i < USED.getInt(tessellator); i += 8) {
            ints[i] = Float.floatToRawIntBits(resizeY(Float.intBitsToFloat(ints[i]), blockY));
        }
    }

    private static boolean hidesBlock(Object block) {
        if (!foliageHidden || block == null) {
            return false;
        }
        for (int i = 0; i < FOLIAGE.length; i++) {
            if (FOLIAGE[i] == block) {
                return true;
            }
        }
        return false;
    }

    private static boolean resizesBlock(Object block) {
        return fireScale != 1.0f && block != null && block == fireBlock;
    }

    private static float resizeY(float y, int blockY) {
        int base = blockY & 15;
        return base + (y - base) * fireScale;
    }

    public static boolean usesChunkHooks() {
        return foliageHidden || fireScale != 1.0f;
    }

    public static boolean hidesGroundArrow(Object arrow) {
        return isEnabled() && !cfg().showGroundArrows && IN_GROUND.getBool(arrow);
    }

    public static boolean showsAchievements() {
        return ComRuntime.getProfiles().getActiveProfile().settings.showAchievements;
    }

    public static boolean isHurt(Object entity) {
        return HURT_TIME.getInt(entity) > 0 || DEATH_TIME.getInt(entity) > 0;
    }

    public static boolean hidesStuckArrows() {
        return isEnabled() && !cfg().showStuckArrows;
    }

    public static boolean hidesTileEntity(Object te) {
        if (!isEnabled()) {
            return false;
        }
        ModuleConfigs.OverlayConfig c = cfg();
        return c.hidePlacedSkulls && Mc.is(te, "alo", "apn")
            || c.hideSpawnerMobs && Mc.is(te, "all", "apj")
            || "Always".equalsIgnoreCase(c.hideEndportals) && Mc.is(te, "alp", "apo");
    }

    public static boolean skipsDeadEntity(Object entity) {
        return isEnabled() && cfg().disableDeathAnimation && DEATH_TIME.getInt(entity) > 0 && entity != Mc.PLAYER.get(Mc.instance());
    }

    public static boolean holdsMap() {
        Object player = Mc.PLAYER.get(Mc.instance());
        Object stack = player == null ? null : ITEM_IN_HAND.call(player);
        return stack != null && Mc.is(ITEM_OF_STACK.call(stack), "aab", "adh");
    }

    public static void beginHorse(Object model, Object horse) {
        horseHidden = isEnabled() && cfg().headlessHorse && RIDER.get(horse) != null && RIDER.get(horse) == Mc.PLAYER.get(Mc.instance());
        if (horseHidden) {
            setHorseHead(model, Boolean.TRUE);
        }
    }

    public static void endHorse(Object model) {
        if (horseHidden) {
            horseHidden = false;
            setHorseHead(model, Boolean.FALSE);
        }
    }

    private static void setHorseHead(Object model, Boolean hidden) {
        for (int i = 0; i < HORSE_HEAD.length; i++) {
            Object part = HORSE_HEAD[i].get(model);
            if (part != null) {
                MODEL_HIDDEN.set(part, hidden);
            }
        }
    }

    public static int xpTextColor(int vanilla) {
        return isEnabled() && cfg().customXpColor ? HudRenderer.parseArgb(cfg().xpTextColor, vanilla) & 0xFFFFFF : vanilla;
    }

    public static boolean customXpOrbs() {
        return isEnabled() && cfg().customXpColor;
    }

    public static int xpOrbColor() {
        return HudRenderer.parseArgb(cfg().xpOrbColor, 0x8080FF20);
    }

    public static int fishingLineColor(int vanilla) {
        return isEnabled() && cfg().customFishingLine ? HudRenderer.parseArgb(cfg().fishingLineColor, 0xFF000000) & 0xFFFFFF : vanilla;
    }
}