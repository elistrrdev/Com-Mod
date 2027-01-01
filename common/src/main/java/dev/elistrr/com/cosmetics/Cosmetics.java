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
    public static final float MAX_HEIGHT = 6.0f;

    private static final String[] KEYS = {"cape", "wings", "hat"};
    private static final String HEIGHTS = "hatHeights";
    private static final String[] FOLDERS = {"capes", "wings", "hats"};
    private static final List<List<Item>> ITEMS = new ArrayList<List<Item>>();
    private static final Item[] WORN = new Item[KEYS.length];
    private static boolean loaded = false;

    public static final class Item {
        public final int kind;
        public final String id;
        public final String name;
        private float height = 0.0f;
        final String type;
        final boolean pixelArt;
        private final String search;

        Item(int kind, String id, String type, boolean pixelArt, String name) {
            this.kind = kind;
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
        if (q.isEmpty()) {
            return ITEMS.get(kind);
        }
        List<Item> out = new ArrayList<Item>();
        for (Item item : ITEMS.get(kind)) {
            if (item.search.contains(q)) {
                out.add(item);
            }
        }
        return out;
    }

    public static Item worn(int kind) {
        load();
        return WORN[kind];
    }

    public static float height(Item item) {
        return item.height;
    }

    public static void setHeight(Item item, float height) {
        item.height = Math.max(-MAX_HEIGHT, Math.min(MAX_HEIGHT, height));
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
        JsonElement heights = saved == null ? null : saved.get(HEIGHTS);
        for (Item item : ITEMS.get(HATS)) {
            JsonElement height = heights != null && heights.isJsonObject() ? heights.getAsJsonObject().get(item.id) : null;
            if (height != null && height.isJsonPrimitive() && height.getAsJsonPrimitive().isNumber()) {
                setHeight(item, height.getAsFloat());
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
        JsonObject heights = new JsonObject();
        for (Item item : ITEMS.get(HATS)) {
            if (item.height != 0.0f) {
                heights.addProperty(item.id, Float.valueOf(item.height));
            }
        }
        out.add(HEIGHTS, heights);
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