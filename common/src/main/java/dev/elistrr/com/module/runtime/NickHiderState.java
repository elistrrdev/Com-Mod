package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

public final class NickHiderState {
    private static final Pattern LOBBY_ID_PATTERN = Pattern.compile("\\b(?:[mMsSlL]\\d{1,3}[A-Za-z]{1,2}|mini\\d{1,4}[A-Za-z]?|mega\\d{1,3}[A-Za-z]?)\\b");
    private static volatile String localPlayerName = "";
    private static volatile boolean inComGui = false;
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
        localPlayerName = name == null ? "" : name;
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
        synchronized (OTHER_NAME_MAP) {
            if (!OTHER_NAME_MAP.containsKey(name)) {
                if (OTHER_NAME_MAP.size() > 160) {
                    OTHER_NAME_MAP.clear();
                }
                String suffix = cfg().customSuffix == null || cfg().customSuffix.trim().isEmpty() ? "Player" : cfg().customSuffix.trim();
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
        if ((c.hideRealName || c.hideName) && !localPlayerName.isEmpty()) {
            String nick = (c.nickname == null || c.nickname.isEmpty()) ? "You" : c.nickname;
            if (containsIgnoreCase(out, localPlayerName)) {
                out = replaceIgnoreCase(out, localPlayerName, nick);
            }
        }
        if (c.hideOthersNames && !OTHER_NAME_MAP.isEmpty()) {
            synchronized (OTHER_NAME_MAP) {
                for (Map.Entry<String, String> e : OTHER_NAME_MAP.entrySet()) {
                    String orig = e.getKey();
                    if (orig.length() >= 3 && containsIgnoreCase(out, orig)) {
                        out = replaceIgnoreCase(out, orig, e.getValue());
                    }
                }
            }
        }
        if (c.hideLobbyId && out.length() >= 3) {
            out = LOBBY_ID_PATTERN.matcher(out).replaceAll("????");
        }
        return out;
    }

    public static boolean shouldHideSkin(boolean isLocalPlayer) {
        if (!isEnabled()) {
            return false;
        }
        ModuleConfigs.NickHiderConfig c = cfg();
        if (isLocalPlayer) {
            return c.hideOwnSkin && !c.useRealSkin;
        }
        return c.hideOthersSkins;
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
                boolean leftOk = i == 0 || !isIdentChar(hay.charAt(i - 1));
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