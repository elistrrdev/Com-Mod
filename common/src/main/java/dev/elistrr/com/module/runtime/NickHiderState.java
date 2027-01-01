package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class NickHiderState {
    private static volatile String localPlayerName = "";
    private static volatile boolean inComGui = false;
    private static final int MAX_NAMES = 2000;
    private static final int MAX_TEXTS = 4096;
    private static final Map<String, Integer> OTHER_NAMES = new LinkedHashMap<String, Integer>();
    private static final Map<String, String> TEXTS = new HashMap<String, String>();
    private static int nextNumber = 1;
    private static long listSignature = 0L;
    private static String usedName = "";
    private static String usedNick = "";
    private static String usedSuffix = "";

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

    public static boolean listChanged(Collection<?> players, Collection<?> infos) {
        long signature = add(add(1L, players), infos);
        if (signature == listSignature) {
            return false;
        }
        listSignature = signature;
        return true;
    }

    private static long add(long signature, Collection<?> list) {
        if (list == null) {
            return signature * 31L;
        }
        for (Object o : list) {
            signature = signature * 31L + System.identityHashCode(o);
        }
        return signature * 31L + list.size();
    }

    public static void registerOtherPlayer(String name) {
        if (name == null || name.length() < 3 || name.equalsIgnoreCase(localPlayerName)) {
            return;
        }
        for (int i = 0; i < name.length(); i++) {
            if (!isIdentChar(name.charAt(i))) {
                return;
            }
        }
        String key = name.toLowerCase(Locale.ROOT);
        synchronized (TEXTS) {
            if (OTHER_NAMES.containsKey(key)) {
                return;
            }
            if (OTHER_NAMES.size() >= MAX_NAMES) {
                OTHER_NAMES.remove(OTHER_NAMES.keySet().iterator().next());
            }
            OTHER_NAMES.put(key, Integer.valueOf(nextNumber++));
            TEXTS.clear();
        }
    }

    public static void clearOthers() {
        synchronized (TEXTS) {
            if (OTHER_NAMES.isEmpty() && listSignature == 0L) {
                return;
            }
            OTHER_NAMES.clear();
            TEXTS.clear();
            nextNumber = 1;
            listSignature = 0L;
        }
    }

    public static String transformText(String text) {
        if (text == null || text.isEmpty() || !isEnabled()) {
            return text;
        }
        ModuleConfigs.NickHiderConfig c = cfg();
        String name = c.hideName ? localPlayerName : "";
        String nick = c.nickname == null || c.nickname.isEmpty() ? "You" : c.nickname;
        String suffix = !c.hideOthersNames ? "" : c.customSuffix == null || c.customSuffix.trim().isEmpty() ? "Player" : c.customSuffix.trim();
        synchronized (TEXTS) {
            if (!name.equals(usedName) || !nick.equals(usedNick) || !suffix.equals(usedSuffix)) {
                usedName = name;
                usedNick = nick;
                usedSuffix = suffix;
                TEXTS.clear();
            }
            if (name.isEmpty() && (suffix.isEmpty() || OTHER_NAMES.isEmpty())) {
                return text;
            }
            String out = TEXTS.get(text);
            if (out == null) {
                out = replaceNames(text, name, nick, suffix);
                if (TEXTS.size() >= MAX_TEXTS) {
                    TEXTS.clear();
                }
                TEXTS.put(text, out);
            }
            return out;
        }
    }

    private static String replaceNames(String text, String name, String nick, String suffix) {
        StringBuilder sb = null;
        int len = text.length();
        int copied = 0;
        int i = 0;
        while (i < len) {
            char ch = text.charAt(i);
            if (ch == '\u00a7') {
                i += 2;
                continue;
            }
            if (!isIdentChar(ch)) {
                i++;
                continue;
            }
            int end = i + 1;
            while (end < len && isIdentChar(text.charAt(end))) {
                end++;
            }
            String replacement = null;
            if (end - i == name.length() && text.regionMatches(true, i, name, 0, name.length())) {
                replacement = nick;
            } else if (!suffix.isEmpty() && end - i >= 3) {
                Integer number = OTHER_NAMES.get(text.substring(i, end).toLowerCase(Locale.ROOT));
                replacement = number == null ? null : suffix + number;
            }
            if (replacement != null) {
                if (sb == null) {
                    sb = new StringBuilder(len + 8);
                }
                sb.append(text, copied, i).append(replacement);
                copied = end;
            }
            i = end;
        }
        return sb == null ? text : sb.append(text, copied, len).toString();
    }

    public static boolean shouldHideSkin(boolean isLocalPlayer) {
        if (!isEnabled()) {
            return false;
        }
        ModuleConfigs.NickHiderConfig c = cfg();
        return isLocalPlayer ? c.hideOwnSkin : c.hideOthersSkins;
    }

    private static boolean isIdentChar(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_';
    }
}