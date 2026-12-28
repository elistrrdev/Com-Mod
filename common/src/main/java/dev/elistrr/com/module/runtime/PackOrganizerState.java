package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

import java.io.File;
import java.io.FileFilter;

public final class PackOrganizerState {
    public static String currentFolder = "";
    public static String searchQuery = "";
    public static boolean searchFocused = false;
    public static boolean searchSelectedAll = false;
    public static Runnable onSearchChanged = null;

    private PackOrganizerState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("pack_organizer");
    }

    public static ModuleConfigs.PackOrganizerConfig cfg() {
        return ComRuntime.getModuleConfigs().packOrganizer;
    }

    public static boolean transparentBackground() {
        return isEnabled() ? cfg().transparentBackground : ComRuntime.getProfiles().getActiveProfile().settings.resourcePackTransparentBg;
    }

    public static boolean packPreviews() {
        return isEnabled() ? cfg().packPreviews : ComRuntime.getProfiles().getActiveProfile().settings.resourcePackPreviews;
    }

    public static void typeSearch(char typedChar, int keyCode) {
        if (dev.elistrr.com.render.TextInput.isSelectAll(keyCode)) {
            searchSelectedAll = !searchQuery.isEmpty();
            return;
        }
        String next = searchQuery;
        if (keyCode == org.lwjgl.input.Keyboard.KEY_BACK || keyCode == org.lwjgl.input.Keyboard.KEY_DELETE) {
            next = searchSelectedAll ? "" : dev.elistrr.com.render.TextInput.erase(searchQuery);
        } else if (typedChar >= 32 && typedChar <= 126 && (searchSelectedAll || searchQuery.length() < 48)) {
            next = searchSelectedAll ? String.valueOf(typedChar) : (searchQuery + typedChar);
        } else {
            return;
        }
        searchSelectedAll = false;
        if (!next.equals(searchQuery)) {
            searchQuery = next;
            if (onSearchChanged != null) {
                onSearchChanged.run();
            }
        }
    }

    public static void resetOnClose() {
        searchFocused = false;
        searchSelectedAll = false;
    }

    public static String stripColors(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\u00a7' && i + 1 < s.length()) {
                i++;
                continue;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    public static String formatText(String s) {
        if (s == null) return "";
        if (!isEnabled() || cfg().coloredString) {
            return s;
        }
        return stripColors(s);
    }

    public static boolean matchesSearch(String name, String desc) {
        String q = searchQuery == null ? "" : searchQuery.trim().toLowerCase();
        if (q.isEmpty()) {
            return true;
        }
        String n = stripColors(name).toLowerCase();
        String d = stripColors(desc).toLowerCase();
        return n.contains(q) || d.contains(q);
    }

    public static boolean isPackDir(File f) {
        return f != null && f.isDirectory() && new File(f, "pack.mcmeta").isFile();
    }

    public static boolean isPackZip(File f) {
        return f != null && f.isFile() && f.getName().toLowerCase().endsWith(".zip");
    }

    public static boolean isFolder(File f) {
        return f != null && f.isDirectory() && !isPackDir(f);
    }

    public static int[] countFolderContents(File dir) {
        int folders = 0;
        int packs = 0;
        if (dir != null && dir.isDirectory()) {
            File[] files = dir.listFiles(new FileFilter() {
                @Override
                public boolean accept(File f) {
                    return isFolder(f) || isPackDir(f) || isPackZip(f);
                }
            });
            if (files != null) {
                for (File f : files) {
                    if (isFolder(f)) {
                        folders++;
                    } else {
                        packs++;
                    }
                }
            }
        }
        return new int[]{folders, packs};
    }

    public static File getActiveDir(File rootPacksDir) {
        if (rootPacksDir == null) return null;
        if (currentFolder == null || currentFolder.isEmpty()) {
            return rootPacksDir;
        }
        File target = new File(rootPacksDir, currentFolder);
        if (!target.isDirectory()) {
            currentFolder = "";
            return rootPacksDir;
        }
        return target;
    }

    public static void goUp() {
        if (currentFolder == null || currentFolder.isEmpty()) {
            return;
        }
        int idx = currentFolder.lastIndexOf('/');
        if (idx < 0) {
            idx = currentFolder.lastIndexOf('\\');
        }
        currentFolder = idx < 0 ? "" : currentFolder.substring(0, idx);
    }

    public static void enterFolder(File rootPacksDir, File folder) {
        if (rootPacksDir == null || folder == null) return;
        String root = rootPacksDir.getAbsolutePath();
        String path = folder.getAbsolutePath();
        if (path.startsWith(root)) {
            String rel = path.substring(root.length());
            while (rel.startsWith("/") || rel.startsWith("\\")) {
                rel = rel.substring(1);
            }
            currentFolder = rel.replace('\\', '/');
        }
    }
}