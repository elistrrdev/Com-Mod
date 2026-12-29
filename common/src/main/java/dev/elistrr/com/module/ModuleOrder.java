package dev.elistrr.com.module;

import dev.elistrr.com.ComRuntime;

import java.util.ArrayList;
import java.util.List;

public final class ModuleOrder {
    private ModuleOrder() {
    }

    public static List<ModuleMeta> all() {
        List<String> saved = ComRuntime.getProfiles().getActiveProfile().moduleOrder;
        return saved.isEmpty() ? favoritesFirst() : fromSaved(saved);
    }

    public static void move(String id, String previousId, String nextId) {
        List<String> ids = ids(all());
        ids.remove(id);
        if (nextId != null) {
            ids.add(ids.indexOf(nextId), id);
        } else {
            ids.add(ids.indexOf(previousId) + 1, id);
        }
        save(ids);
    }

    public static void favoriteChanged(String id) {
        if (ComRuntime.getProfiles().getActiveProfile().moduleOrder.isEmpty()) {
            return;
        }
        List<String> ids = ids(all());
        ids.remove(id);
        int at = 0;
        while (at < ids.size() && ComRuntime.isFavorite(ids.get(at))) {
            at++;
        }
        ids.add(at, id);
        save(ids);
    }

    private static List<ModuleMeta> favoritesFirst() {
        List<ModuleMeta> out = new ArrayList<ModuleMeta>();
        int favorites = 0;
        for (ModuleMeta meta : ModuleRegistry.getAll()) {
            if (ComRuntime.isFavorite(meta.getId())) {
                out.add(favorites++, meta);
            } else {
                out.add(meta);
            }
        }
        return out;
    }

    private static List<ModuleMeta> fromSaved(List<String> saved) {
        List<ModuleMeta> out = new ArrayList<ModuleMeta>();
        for (String id : saved) {
            ModuleMeta meta = ModuleRegistry.findById(id);
            if (meta != null && !out.contains(meta)) {
                out.add(meta);
            }
        }
        ModuleMeta previous = null;
        for (ModuleMeta meta : ModuleRegistry.getAll()) {
            if (!out.contains(meta)) {
                out.add(out.indexOf(previous) + 1, meta);
            }
            previous = meta;
        }
        return out;
    }

    private static List<String> ids(List<ModuleMeta> modules) {
        List<String> ids = new ArrayList<String>();
        for (ModuleMeta meta : modules) {
            ids.add(meta.getId());
        }
        return ids;
    }

    private static void save(List<String> ids) {
        ComRuntime.getProfiles().getActiveProfile().moduleOrder = ids;
        ComRuntime.getProfiles().saveDefaultStore();
    }
}