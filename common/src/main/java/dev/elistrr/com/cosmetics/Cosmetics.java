package dev.elistrr.com.cosmetics;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.elistrr.com.ComDebug;
import dev.elistrr.com.config.SafeStore;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Cosmetics {
    public static final int CAPES = 0;
    public static final int WINGS = 1;
    public static final int HATS = 2;

    private static final String[] KEYS = {"cape", "wings", "hat"};
    private static final String[] ADJUSTED = {"", "wingSizes", "hatHeights"};
    private static final float[] NORMAL = {0.0f, 1.0f, 0.0f};
    private static final float[] LEAST = {0.0f, 0.5f, -6.0f};
    private static final float[] MOST = {0.0f, 2.0f, 6.0f};
    private static final float[] STEPS = {1.0f, 20.0f, 4.0f};
    private static final String[] FOLDERS = {"capes", "wings", "hats"};
    private static final List<List<Item>> ITEMS = new ArrayList<List<Item>>();
    private static final Item[] WORN = new Item[KEYS.length];
    private static boolean loaded = false;

    public static final class Item {
        public final int kind;
        public final String id;
        public final String name;
        private float value;
        final String type;
        final boolean pixelArt;
        private final String search;

        Item(int kind, String id, String type, boolean pixelArt, String name) {
            this.kind = kind;
            this.value = NORMAL[kind];
            this.id = id;
            this.type = type;
            this.pixelArt = pixelArt;
            this.name = name;
            this.search = (name + " " + id.replace('_', ' ')).toLowerCase(Locale.ROOT);
        }

        String path() {
            return "/assets/com/cosmetics/" + FOLDERS[kind] + "/" + id;
        }

        String thumbPath() {
            return "/assets/com/cosmetics/" + FOLDERS[kind] + "/thumbs/" + id + ".png";
        }
    }

    private Cosmetics() {
    }

    public static List<Item> find(int kind, String text) {
        load();
        String q = text.trim().toLowerCase(Locale.ROOT);
        Item first = WORN[kind];
        if (q.isEmpty() && first == null) {
            return ITEMS.get(kind);
        }
        List<Item> out = new ArrayList<Item>();
        if (first != null && first.search.contains(q)) {
            out.add(first);
        }
        for (Item item : ITEMS.get(kind)) {
            if (item != first && item.search.contains(q)) {
                out.add(item);
            }
        }
        return out;
    }

    public static Item worn(int kind) {
        load();
        return WORN[kind];
    }

    public static boolean isAdjustable(int kind) {
        return LEAST[kind] < MOST[kind];
    }

    public static float value(Item item) {
        return item.value;
    }

    public static float share(Item item) {
        return (item.value - LEAST[item.kind]) / (MOST[item.kind] - LEAST[item.kind]);
    }

    public static void setShare(Item item, float share) {
        float value = LEAST[item.kind] + share * (MOST[item.kind] - LEAST[item.kind]);
        setValue(item, Math.round(value * STEPS[item.kind]) / STEPS[item.kind]);
    }

    public static boolean isChanged(Item item) {
        return item.value != NORMAL[item.kind];
    }

    public static void reset(Item item) {
        item.value = NORMAL[item.kind];
    }

    private static void setValue(Item item, float value) {
        item.value = Math.max(LEAST[item.kind], Math.min(MOST[item.kind], value));
    }

    public static boolean isWorn(Item item) {
        return worn(item.kind) == item;
    }

    public static void toggle(Item item) {
        Item before = worn(item.kind);
        WORN[item.kind] = before == item ? null : item;
        if (before != null) {
            releaseUnworn(before);
        }
        save();
    }

    public static void releaseUnworn(Item item) {
        if (!isWorn(item)) {
            CosmeticTextures.release(item);
            CosmeticModels.release(item);
        }
    }

    private static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        for (int i = 0; i < KEYS.length; i++) {
            ITEMS.add(new ArrayList<Item>());
        }
        try (InputStream in = Cosmetics.class.getResourceAsStream("/assets/com/cosmetics/list.txt");
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(" ", 5);
                int kind = parts.length == 5 ? kindOf(parts[0]) : -1;
                if (kind >= 0) {
                    ITEMS.get(kind).add(new Item(kind, parts[1], parts[2], "1".equals(parts[3]), parts[4]));
                }
            }
        } catch (Throwable ex) {
            ComDebug.log("cosmetics list error: " + ex);
        }
        JsonObject saved = SafeStore.load(file(), reader -> new JsonParser().parse(reader).getAsJsonObject());
        for (int kind = 0; saved != null && kind < KEYS.length; kind++) {
            JsonElement id = saved.get(KEYS[kind]);
            for (Item item : ITEMS.get(kind)) {
                if (id != null && id.isJsonPrimitive() && item.id.equals(id.getAsString())) {
                    WORN[kind] = item;
                }
            }
        }
        for (int kind = 0; saved != null && kind < KEYS.length; kind++) {
            JsonElement values = saved.get(ADJUSTED[kind]);
            for (Item item : ITEMS.get(kind)) {
                JsonElement value = values != null && values.isJsonObject() ? values.getAsJsonObject().get(item.id) : null;
                if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
                    setValue(item, value.getAsFloat());
                }
            }
        }
    }

    private static int kindOf(String key) {
        for (int i = 0; i < KEYS.length; i++) {
            if (KEYS[i].equals(key)) {
                return i;
            }
        }
        return -1;
    }

    public static void save() {
        JsonObject out = new JsonObject();
        for (int kind = 0; kind < KEYS.length; kind++) {
            out.addProperty(KEYS[kind], WORN[kind] == null ? "" : WORN[kind].id);
        }
        for (int kind = 0; kind < KEYS.length; kind++) {
            if (!isAdjustable(kind)) {
                continue;
            }
            JsonObject values = new JsonObject();
            for (Item item : ITEMS.get(kind)) {
                if (isChanged(item)) {
                    values.addProperty(item.id, Float.valueOf(item.value));
                }
            }
            out.add(ADJUSTED[kind], values);
        }
        SafeStore.save(file(), out.toString());
    }

    private static File file() {
        String appdata = System.getenv("APPDATA");
        if (appdata == null || appdata.trim().isEmpty()) {
            return new File("com-cosmetics.json");
        }
        return new File(new File(new File(appdata, "Com-Client"), "game"), "com-cosmetics.json");
    }
}