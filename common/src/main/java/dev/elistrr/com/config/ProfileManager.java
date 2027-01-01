package dev.elistrr.com.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class ProfileManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final List<ProfileData> profiles = new ArrayList<ProfileData>();
    private int activeIndex = 0;
    private volatile ProfileData active = null;

    public ProfileManager() {
        loadDefaultStore();
        ensureAtLeastOne();
    }

    private File getStoreFile() {
        String appdata = System.getenv("APPDATA");
        if (appdata == null || appdata.trim().isEmpty()) {
            return new File("com-profiles.json");
        }
        return new File(new File(new File(appdata, "Com-Client"), "game"), "com-profiles.json");
    }

    private synchronized void ensureAtLeastOne() {
        if (profiles.isEmpty()) {
            ProfileData def = new ProfileData();
            def.name = "Default";
            profiles.add(def);
            activeIndex = 0;
            saveDefaultStore();
        }
    }

    private synchronized void loadDefaultStore() {
        StoreData store = SafeStore.load(getStoreFile(), new SafeStore.Parser<StoreData>() {
            @Override
            public StoreData parse(Reader reader) {
                StoreData data = GSON.fromJson(reader, StoreData.class);
                if (data == null || data.profiles == null) {
                    return null;
                }
                data.profiles.removeAll(java.util.Collections.singleton(null));
                return data.profiles.isEmpty() ? null : data;
            }
        });
        if (store == null) {
            return;
        }
        profiles.clear();
        for (ProfileData p : store.profiles) {
            normalizeProfile(p);
            profiles.add(p);
        }
        activeIndex = Math.max(0, Math.min(profiles.size() - 1, store.activeIndex));
    }

    public synchronized void saveDefaultStore() {
        StoreData store = new StoreData();
        store.activeIndex = activeIndex;
        store.profiles = new ArrayList<ProfileData>(profiles);
        SafeStore.save(getStoreFile(), GSON.toJson(store));
    }

    private static void normalizeProfile(ProfileData p) {
        if (p.name == null || p.name.trim().isEmpty()) {
            p.name = "Default";
        }
        if (p.favorites == null) {
            p.favorites = new ArrayList<String>();
        }
        if (p.moduleOrder == null) {
            p.moduleOrder = new ArrayList<String>();
        }
        if (p.moduleEnabled == null) {
            p.moduleEnabled = new LinkedHashMap<String, Boolean>();
        }
        if (p.hudPositions == null) {
            p.hudPositions = new LinkedHashMap<String, ProfileData.HudPos>();
        }
        if (p.settings == null) {
            p.settings = new ComSettings();
        }
        if (p.moduleConfigs == null) {
            p.moduleConfigs = new ModuleConfigs();
        } else {
            p.moduleConfigs.normalize();
        }
    }

    public synchronized List<ProfileData> getProfiles() {
        ensureAtLeastOne();
        return new ArrayList<ProfileData>(profiles);
    }

    public ProfileData getActiveProfile() {
        ProfileData known = active;
        return known == null ? findActiveProfile() : known;
    }

    private synchronized ProfileData findActiveProfile() {
        ensureAtLeastOne();
        if (activeIndex < 0 || activeIndex >= profiles.size()) {
            activeIndex = 0;
        }
        active = profiles.get(activeIndex);
        return active;
    }

    public synchronized void setActiveIndex(int index) {
        if (index >= 0 && index < profiles.size()) {
            this.activeIndex = index;
            active = null;
            dev.elistrr.com.module.runtime.ToggleSprintSneakController.loadFromProfile();
            saveDefaultStore();
        }
    }

    public synchronized ProfileData copyActiveProfile() {
        ProfileData next = GSON.fromJson(GSON.toJson(getActiveProfile()), ProfileData.class);
        normalizeProfile(next);
        int number = profiles.size() + 1;
        while (hasProfile("Profile " + number)) {
            number++;
        }
        next.name = "Profile " + number;
        profiles.add(next);
        activeIndex = profiles.size() - 1;
        active = null;
        saveDefaultStore();
        return next;
    }

    private boolean hasProfile(String name) {
        for (ProfileData p : profiles) {
            if (name.equalsIgnoreCase(p.name)) {
                return true;
            }
        }
        return false;
    }

    public synchronized boolean deleteProfile(int index) {
        if (profiles.size() <= 1 || index < 0 || index >= profiles.size()) {
            return false;
        }
        profiles.remove(index);
        active = null;
        if (activeIndex >= profiles.size()) {
            activeIndex = profiles.size() - 1;
        } else if (activeIndex > index) {
            activeIndex--;
        }
        saveDefaultStore();
        return true;
    }

    private static final class StoreData {
        int activeIndex = 0;
        List<ProfileData> profiles = new ArrayList<ProfileData>();
    }

    public void exportProfile(ProfileData profile, File target) throws IOException {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(target), StandardCharsets.UTF_8)) {
            GSON.toJson(profile, writer);
        }
    }

    public ProfileData importProfile(File source) throws IOException {
        try (Reader reader = new InputStreamReader(new FileInputStream(source), StandardCharsets.UTF_8)) {
            ProfileData loaded = GSON.fromJson(reader, ProfileData.class);
            if (loaded == null) {
                throw new IOException("Empty profile file");
            }
            if (loaded.name == null || loaded.name.trim().isEmpty()) {
                loaded.name = "Imported Profile";
            }
            normalizeProfile(loaded);
            synchronized (this) {
                profiles.add(loaded);
                activeIndex = profiles.size() - 1;
                active = null;
                saveDefaultStore();
            }
            dev.elistrr.com.ComRuntime.getHud().loadPositionsFromProfile();
            return loaded;
        }
    }
}