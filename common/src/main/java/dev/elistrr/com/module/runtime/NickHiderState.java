package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

import java.util.LinkedHashMap;
import java.util.Map;

public final class NickHiderState {
    private static volatile String localPlayerName = "";
    private static volatile boolean inComGui = false;
    private static volatile String lastSuffix = "Player";
    private static final Map<String, String> OTHER_NAME_MAP = new LinkedHashMap<String, String>();

    private NickHiderState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("nick_hider");
    }

    public static ModuleConfigs.NickHiderConfig cfg() {
        return ComRuntime.getModuleConfigs().nickHider;
    }

    public static void setLocalPlayerName(String name) {
        if (name != null && !name.isEmpty()) {
            localPlayerName = name;
        }
    }

    public static String getLocalPlayerName() {
        return localPlayerName;
    }

    public static void setInComGui(boolean open) {
        inComGui = open;
    }

    public static void registerOtherPlayer(String name) {
        if (name == null || name.isEmpty() || name.equalsIgnoreCase(localPlayerName)) {
            return;
        }
        String suffix = cfg().customSuffix == null || cfg().customSuffix.trim().isEmpty() ? "Player" : cfg().customSuffix.trim();
        synchronized (OTHER_NAME_MAP) {
            if (!suffix.equals(lastSuffix)) {
                OTHER_NAME_MAP.clear();
                lastSuffix = suffix;
            }
            if (!OTHER_NAME_MAP.containsKey(name)) {
                if (OTHER_NAME_MAP.size() > 200) {
                    OTHER_NAME_MAP.clear();
                }
                OTHER_NAME_MAP.put(name, suffix + (OTHER_NAME_MAP.size() + 1));
            }
        }
    }

    public static void clearOthers() {
        synchronized (OTHER_NAME_MAP) {
            OTHER_NAME_MAP.clear();
        }
    }

    public static String transformText(String text) {
        if (inComGui || !isEnabled() || text == null || text.isEmpty()) {
            return text;
        }
        ModuleConfigs.NickHiderConfig c = cfg();
        String out = text;
        if (c.hideName && !localPlayerName.isEmpty()) {
            String nick = (c.nickname == null || c.nickname.isEmpty()) ? "You" : c.nickname;
            if (containsIgnoreCase(out, localPlayerName)) {
                out = replaceIgnoreCase(out, localPlayerName, nick);
            }
        }
        if (c.hideOthersNames && !OTHER_NAME_MAP.isEmpty()) {
            String suffix = c.customSuffix == null || c.customSuffix.trim().isEmpty() ? "Player" : c.customSuffix.trim();
            synchronized (OTHER_NAME_MAP) {
                if (!suffix.equals(lastSuffix)) {
                    int idx = 1;
                    for (Map.Entry<String, String> e : OTHER_NAME_MAP.entrySet()) {
                        e.setValue(suffix + idx++);
                    }
                    lastSuffix = suffix;
                }
                for (Map.Entry<String, String> e : OTHER_NAME_MAP.entrySet()) {
                    String orig = e.getKey();
                    if (orig.length() >= 3 && containsIgnoreCase(out, orig)) {
                        out = replaceIgnoreCase(out, orig, e.getValue());
                    }
                }
            }
        }
        return out;
    }

    public static boolean shouldHideSkin(boolean isLocalPlayer) {
        if (!isEnabled()) {
            return false;
        }
        ModuleConfigs.NickHiderConfig c = cfg();
        return isLocalPlayer ? c.hideOwnSkin : c.hideOthersSkins;
    }

    private static boolean containsIgnoreCase(String hay, String needle) {
        int nl = needle.length();
        int max = hay.length() - nl;
        for (int i = 0; i <= max; i++) {
            if (hay.regionMatches(true, i, needle, 0, nl)) {
                return true;
            }
        }
        return false;
    }

    private static String replaceIgnoreCase(String hay, String needle, String replacement) {
        StringBuilder sb = null;
        int nl = needle.length();
        int len = hay.length();
        int i = 0;
        while (i <= len - nl) {
            if (hay.regionMatches(true, i, needle, 0, nl)) {
                boolean leftIsMcFormat = i >= 2 && hay.charAt(i - 2) == '\u00a7';
                boolean leftOk = i == 0 || leftIsMcFormat || !isIdentChar(hay.charAt(i - 1));
                boolean rightOk = i + nl == len || !isIdentChar(hay.charAt(i + nl));
                if (leftOk && rightOk) {
                    if (sb == null) {
                        sb = new StringBuilder(len + 8);
                        sb.append(hay, 0, i);
                    }
                    sb.append(replacement);
                    i += nl;
                    continue;
                }
            }
            if (sb != null) {
                sb.append(hay.charAt(i));
            }
            i++;
        }
        if (sb == null) {
            return hay;
        }
        sb.append(hay, i, len);
        return sb.toString();
    }

    private static boolean isIdentChar(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_';
    }
}