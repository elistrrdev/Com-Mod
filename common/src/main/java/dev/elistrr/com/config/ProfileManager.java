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
        profiles.add(new ProfileData());
    }

    public synchronized List<ProfileData> getProfiles() {
        return new ArrayList<ProfileData>(profiles);
    }

    public synchronized ProfileData getActiveProfile() {
        if (profiles.isEmpty()) {
            profiles.add(new ProfileData());
            activeIndex = 0;
        }
        if (activeIndex < 0 || activeIndex >= profiles.size()) {
            activeIndex = 0;
        }
        return profiles.get(activeIndex);
    }

    public synchronized void setActiveIndex(int index) {
        if (index >= 0 && index < profiles.size()) {
            this.activeIndex = index;
        }
    }

    public synchronized ProfileData createProfile(String name) {
        ProfileData next = new ProfileData();
        next.name = name == null || name.trim().isEmpty() ? "Profile " + (profiles.size() + 1) : name.trim();
        profiles.add(next);
        activeIndex = profiles.size() - 1;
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
        return true;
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
            synchronized (this) {
                profiles.add(loaded);
                activeIndex = profiles.size() - 1;
            }
            return loaded;
        }
    }
}