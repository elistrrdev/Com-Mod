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
        File file = getStoreFile();
        if (!file.isFile()) {
            return;
        }
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            StoreData store = GSON.fromJson(reader, StoreData.class);
            if (store != null && store.profiles != null && !store.profiles.isEmpty()) {
                profiles.clear();
                for (ProfileData p : store.profiles) {
                    if (p == null) {
                        continue;
                    }
                    normalizeProfile(p);
                    profiles.add(p);
                }
                activeIndex = Math.max(0, Math.min(profiles.size() - 1, store.activeIndex));
            }
        } catch (Throwable ignored) {
        }
    }

    public synchronized void saveDefaultStore() {
        File file = getStoreFile();
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        StoreData store = new StoreData();
        store.activeIndex = activeIndex;
        store.profiles = new ArrayList<ProfileData>(profiles);
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            GSON.toJson(store, writer);
        } catch (Throwable ex) {
            dev.elistrr.com.ComDebug.log("ProfileManager save error: " + ex);
        }
    }

    private static void normalizeProfile(ProfileData p) {
        if (p.name == null || p.name.trim().isEmpty()) {
            p.name = "Default";
        }
        if (p.favorites == null) {
            p.favorites = new ArrayList<String>();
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

    public synchronized ProfileData getActiveProfile() {
        ensureAtLeastOne();
        if (activeIndex < 0 || activeIndex >= profiles.size()) {
            activeIndex = 0;
        }
        return profiles.get(activeIndex);
    }

    public synchronized void setActiveIndex(int index) {
        if (index >= 0 && index < profiles.size()) {
            this.activeIndex = index;
            dev.elistrr.com.module.runtime.ToggleSprintSneakController.loadFromProfile();
            saveDefaultStore();
        }
    }

    public synchronized ProfileData createProfile(String name) {
        ProfileData next = new ProfileData();
        next.name = name == null || name.trim().isEmpty() ? "Profile " + (profiles.size() + 1) : name.trim();
        profiles.add(next);
        activeIndex = profiles.size() - 1;
        saveDefaultStore();
        return next;
    }

    public synchronized boolean deleteProfile(int index) {
        if (profiles.size() <= 1 || index < 0 || index >= profiles.size()) {
            return false;
        }
        profiles.remove(index);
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
            if (loaded.favorites == null) {
                loaded.favorites = new ArrayList<String>();
            }
            if (loaded.moduleEnabled == null) {
                loaded.moduleEnabled = new LinkedHashMap<String, Boolean>();
            }
            if (loaded.settings == null) {
                loaded.settings = new ComSettings();
            }
            if (loaded.moduleConfigs == null) {
                loaded.moduleConfigs = new ModuleConfigs();
            } else {
                loaded.moduleConfigs.normalize();
            }
            if (loaded.hudPositions == null) {
                loaded.hudPositions = new LinkedHashMap<String, ProfileData.HudPos>();
            }
            synchronized (this) {
                profiles.add(loaded);
                activeIndex = profiles.size() - 1;
                saveDefaultStore();
            }
            dev.elistrr.com.ComRuntime.getHud().loadPositionsFromProfile();
            return loaded;
        }
    }
}