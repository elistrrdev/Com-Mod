package dev.elistrr.com.module.runtime;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ItemCatalog {
    public static final class Entry {
        public final String id;
        public final String displayName;
        public final Object sampleStack;

        public Entry(String id, String displayName, Object sampleStack) {
            this.id = id;
            this.displayName = displayName;
            this.sampleStack = sampleStack;
        }
    }

    public static final List<Entry> CATALOG = new ArrayList<Entry>();
    public static final Map<String, Entry> BY_ID = new HashMap<String, Entry>();
    public static final Map<String, Integer> INVENTORY_COUNTS = new HashMap<String, Integer>();

    public static int healingPotionCount = 0;
    public static int soupCount = 0;
    public static Object sampleHealingPotionStack = null;
    public static Object sampleSoupStack = null;
    public static Object samplePearlStack = null;
    public static Object sampleGappleStack = null;

    private static boolean catalogLoaded = false;

    private ItemCatalog() {
    }

    public static boolean isCatalogLoaded() {
        return catalogLoaded;
    }

    public static void finishCatalogLoad() {
        Collections.sort(CATALOG, new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                return a.displayName.compareToIgnoreCase(b.displayName);
            }
        });
        catalogLoaded = !CATALOG.isEmpty();
    }

    public static void clearCatalog() {
        CATALOG.clear();
        BY_ID.clear();
        catalogLoaded = false;
    }

    public static void register(String id, String displayName, Object sampleStack) {
        if (id == null || id.isEmpty() || displayName == null || displayName.isEmpty()) {
            return;
        }
        String norm = id.toLowerCase();
        if (BY_ID.containsKey(norm)) {
            return;
        }
        Entry e = new Entry(norm, displayName, sampleStack);
        CATALOG.add(e);
        BY_ID.put(norm, e);
        if ("minecraft:ender_pearl".equals(norm) || "ender_pearl".equals(norm)) {
            samplePearlStack = sampleStack;
        } else if ("minecraft:golden_apple".equals(norm) || "golden_apple".equals(norm)) {
            sampleGappleStack = sampleStack;
        } else if ("minecraft:mushroom_stew".equals(norm) || "mushroom_stew".equals(norm)) {
            sampleSoupStack = sampleStack;
        }
    }

    public static int getCount(String id) {
        if (id == null) return 0;
        String key = id.toLowerCase();
        Integer v = INVENTORY_COUNTS.get(key);
        if (v != null) return v.intValue();
        if (key.startsWith("minecraft:")) {
            v = INVENTORY_COUNTS.get(key.substring(10));
        } else {
            v = INVENTORY_COUNTS.get("minecraft:" + key);
        }
        return v == null ? 0 : v.intValue();
    }

    public static Object getSampleStack(String id) {
        if (id == null) return null;
        String key = id.toLowerCase();
        Entry e = BY_ID.get(key);
        if (e == null) {
            e = key.startsWith("minecraft:") ? BY_ID.get(key.substring(10)) : BY_ID.get("minecraft:" + key);
        }
        return e == null ? null : e.sampleStack;
    }

    public static String getDisplayName(String id) {
        if (id == null) return "";
        String key = id.toLowerCase();
        Entry e = BY_ID.get(key);
        if (e == null) {
            e = key.startsWith("minecraft:") ? BY_ID.get(key.substring(10)) : BY_ID.get("minecraft:" + key);
        }
        return e == null ? id : e.displayName;
    }
}