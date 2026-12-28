package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.input.Keyboard;

import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public final class ChatState {
    public static boolean searchOpen = false;
    public static String searchQuery = "";
    public static boolean searchFocused = false;
    public static boolean searchSelectedAll = false;
    public static boolean peekHeld = false;

    private static boolean toggleKeyWasDown = false;
    private static boolean searchKeyWasDown = false;

    private static String lastMessagePlain = null;
    private static int lastMessageCount = 1;
    private static long lastMessageTimeMs = 0L;
    public static int lastMessageLineId = -91000;
    public static long lastChatLineArrivalMs = 0L;
    public static int lastAddedLineSeq = 0;

    private static final String[] LOW_WORDS = {"fuck", "shit", "bitch", "asshole", "bastard"};
    private static final String[] MED_WORDS = {"fuck", "shit", "bitch", "asshole", "bastard", "damn", "crap", "dick", "piss", "stfu"};
    private static final String[] HIGH_WORDS = {"fuck", "shit", "bitch", "asshole", "bastard", "damn", "crap", "dick", "piss", "stfu", "idiot", "stupid", "moron", "hell", "wtf", "loser"};

    private static final Map<String, String> COLOR_CODES = new HashMap<String, String>();

    static {
        COLOR_CODES.put("Black", "\u00a70");
        COLOR_CODES.put("Dark Blue", "\u00a71");
        COLOR_CODES.put("Dark Green", "\u00a72");
        COLOR_CODES.put("Dark Aqua", "\u00a73");
        COLOR_CODES.put("Dark Red", "\u00a74");
        COLOR_CODES.put("Dark Purple", "\u00a75");
        COLOR_CODES.put("Gold", "\u00a76");
        COLOR_CODES.put("Gray", "\u00a77");
        COLOR_CODES.put("Dark Gray", "\u00a78");
        COLOR_CODES.put("Blue", "\u00a79");
        COLOR_CODES.put("Green", "\u00a7a");
        COLOR_CODES.put("Aqua", "\u00a7b");
        COLOR_CODES.put("Red", "\u00a7c");
        COLOR_CODES.put("Light Purple", "\u00a7d");
        COLOR_CODES.put("Yellow", "\u00a7e");
        COLOR_CODES.put("White", "\u00a7f");
    }

    private ChatState() {
    }

    public static boolean isEnabled() {
        return ComRuntime.isModuleEnabled("chat");
    }

    public static ModuleConfigs.ChatConfig cfg() {
        return ComRuntime.getModuleConfigs().chat;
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

    public static String getColorCode(String colorName) {
        if (colorName == null || "Off".equalsIgnoreCase(colorName)) {
            return "";
        }
        String code = COLOR_CODES.get(colorName);
        return code == null ? "\u00a77" : code;
    }

    public static String formatTimestamp() {
        ModuleConfigs.ChatConfig c = cfg();
        StringBuilder fmt = new StringBuilder();
        fmt.append(c.twelveHourClock ? "h:mm" : "HH:mm");
        if (c.showSeconds) fmt.append(":ss");
        if (c.twelveHourClock && c.showAmPm) fmt.append(" a");
        String ts = new SimpleDateFormat(fmt.toString()).format(new Date());
        StringBuilder prefix = new StringBuilder();
        prefix.append(getColorCode(c.timestampColor));
        if (c.timestampBold) prefix.append("\u00a7l");
        if (c.timestampItalics) prefix.append("\u00a7o");
        String inner = c.timestampBrackets ? ("[" + ts + "]") : ts;
        return prefix.toString() + inner + "\u00a7r ";
    }

    public static boolean shouldFilterDrop(String plain) {
        if (!isEnabled()) return false;
        ModuleConfigs.ChatConfig c = cfg();
        if ("OFF".equalsIgnoreCase(c.profanityFilterLevel) || !c.hideFilteredMessages) {
            return false;
        }
        String lower = plain.toLowerCase();
        String[] words = "HIGH".equalsIgnoreCase(c.profanityFilterLevel) ? HIGH_WORDS
            : ("MEDIUM".equalsIgnoreCase(c.profanityFilterLevel) ? MED_WORDS : LOW_WORDS);
        for (String w : words) {
            if (containsWord(lower, w)) {
                return true;
            }
        }
        return false;
    }

    public static String applyProfanityFilter(String formatted) {
        if (!isEnabled()) return formatted;
        ModuleConfigs.ChatConfig c = cfg();
        if ("OFF".equalsIgnoreCase(c.profanityFilterLevel) || c.hideFilteredMessages) {
            return formatted;
        }
        String[] words = "HIGH".equalsIgnoreCase(c.profanityFilterLevel) ? HIGH_WORDS
            : ("MEDIUM".equalsIgnoreCase(c.profanityFilterLevel) ? MED_WORDS : LOW_WORDS);
        String out = formatted;
        for (String w : words) {
            out = maskWord(out, w);
        }
        return out;
    }

    private static boolean containsWord(String text, String word) {
        int idx = 0;
        while ((idx = text.indexOf(word, idx)) >= 0) {
            boolean leftOk = idx == 0 || !Character.isLetterOrDigit(text.charAt(idx - 1));
            int end = idx + word.length();
            boolean rightOk = end >= text.length() || !Character.isLetterOrDigit(text.charAt(end));
            if (leftOk && rightOk) return true;
            idx += word.length();
        }
        return false;
    }

    private static String maskWord(String text, String word) {
        String lower = text.toLowerCase();
        StringBuilder sb = null;
        int last = 0;
        int idx = 0;
        while ((idx = lower.indexOf(word, idx)) >= 0) {
            boolean leftOk = idx == 0 || !Character.isLetterOrDigit(lower.charAt(idx - 1));
            int end = idx + word.length();
            boolean rightOk = end >= lower.length() || !Character.isLetterOrDigit(lower.charAt(end));
            if (leftOk && rightOk) {
                if (sb == null) sb = new StringBuilder(text.length());
                sb.append(text, last, idx);
                for (int k = 0; k < word.length(); k++) sb.append('*');
                last = end;
            }
            idx = end;
        }
        if (sb == null) return text;
        sb.append(text, last, text.length());
        return sb.toString();
    }

    public static String applyNameHighlight(String formatted, String playerName) {
        if (!isEnabled() || playerName == null || playerName.isEmpty()) {
            return formatted;
        }
        ModuleConfigs.ChatConfig c = cfg();
        String code = getColorCode(c.highlightedNameColor);
        StringBuilder fmt = new StringBuilder(code);
        if (c.highlightNameBold) fmt.append("\u00a7l");
        if (c.highlightNameItalic) fmt.append("\u00a7o");
        if (c.highlightNameUnderline) fmt.append("\u00a7n");
        if (c.highlightNameStrikethrough) fmt.append("\u00a7m");
        if (c.highlightNameObfuscated) fmt.append("\u00a7k");
        if (fmt.length() == 0) {
            return formatted;
        }
        String lower = formatted.toLowerCase();
        String needle = playerName.toLowerCase();
        int idx = 0;
        StringBuilder sb = null;
        int last = 0;
        while ((idx = lower.indexOf(needle, idx)) >= 0) {
            boolean leftOk = idx == 0 || !Character.isLetterOrDigit(lower.charAt(idx - 1));
            int end = idx + needle.length();
            boolean rightOk = end >= lower.length() || !Character.isLetterOrDigit(lower.charAt(end));
            if (leftOk && rightOk) {
                if (sb == null) sb = new StringBuilder(formatted.length() + 16);
                sb.append(formatted, last, idx);
                sb.append(fmt).append(formatted, idx, end).append("\u00a7r");
                last = end;
            }
            idx = end;
        }
        if (sb == null) return formatted;
        sb.append(formatted, last, formatted.length());
        return sb.toString();
    }

    public static boolean checkMention(String plain, String playerName) {
        if (!isEnabled() || !cfg().mentionPing || playerName == null || playerName.isEmpty() || plain == null) {
            return false;
        }
        String clean = stripColors(plain).trim();
        if (clean.isEmpty()) {
            return false;
        }
        String needle = playerName.toLowerCase();
        String lower = clean.toLowerCase();
        if (clean.startsWith("[") && lower.startsWith("[" + needle + ":")) {
            return false;
        }
        int sepIdx = -1;
        String[] seps = {": ", "\u00bb ", "> "};
        for (String sep : seps) {
            int i = clean.indexOf(sep);
            if (i >= 0 && (sepIdx < 0 || i < sepIdx)) {
                sepIdx = i;
            }
        }
        if (sepIdx >= 0) {
            String sender = lower.substring(0, sepIdx);
            String body = lower.substring(sepIdx + 1);
            if (containsWord(sender, needle)) {
                return false;
            }
            if (cfg().pingExactMatch) {
                return containsWord(body, needle);
            }
            return body.contains(needle);
        }
        if (lower.startsWith(needle + " ")) {
            return false;
        }
        if (cfg().pingExactMatch) {
            return containsWord(lower, needle);
        }
        return lower.contains(needle);
    }

    public static int checkSpamStack(String plain) {
        if (!isEnabled() || !cfg().stackSpamMessages) {
            lastMessagePlain = plain;
            lastMessageCount = 1;
            lastMessageTimeMs = System.currentTimeMillis();
            return 1;
        }
        ModuleConfigs.ChatConfig c = cfg();
        String key = c.ignoreLineBreaks ? plain.replace("\n", " ").replace("\r", " ") : plain;
        if (c.ignoreBlankMessages && key.trim().isEmpty()) {
            return 1;
        }
        long now = System.currentTimeMillis();
        boolean withinTime = !c.timeBasedStacking || (now - lastMessageTimeMs) <= (c.stackTimeframeSec * 1000L);
        if (lastMessagePlain != null && lastMessagePlain.equals(key) && withinTime) {
            lastMessageCount++;
            lastMessageTimeMs = now;
            return lastMessageCount;
        }
        lastMessagePlain = key;
        lastMessageCount = 1;
        lastMessageTimeMs = now;
        return 1;
    }

    public static void updateKeys(boolean inWorldNoGui, boolean chatOpen) {
        if (!isEnabled()) {
            peekHeld = false;
            toggleKeyWasDown = false;
            searchKeyWasDown = false;
            return;
        }
        ModuleConfigs.ChatConfig c = cfg();
        if (inWorldNoGui && c.toggleChatVisibilityKey != null && !"NONE".equalsIgnoreCase(c.toggleChatVisibilityKey)) {
            int code = Keyboard.getKeyIndex(c.toggleChatVisibilityKey.toUpperCase());
            boolean down = code > 0 && Keyboard.isKeyDown(code);
            if (down && !toggleKeyWasDown) {
                c.chatVisible = !c.chatVisible;
                ComRuntime.getProfiles().saveDefaultStore();
            }
            toggleKeyWasDown = down;
        } else {
            toggleKeyWasDown = false;
        }

        if (inWorldNoGui && c.chatPeekKey != null && !"NONE".equalsIgnoreCase(c.chatPeekKey)) {
            int code = Keyboard.getKeyIndex(c.chatPeekKey.toUpperCase());
            peekHeld = code > 0 && Keyboard.isKeyDown(code);
        } else {
            peekHeld = false;
        }
        ChatExtras.updateKeysAndPopups(inWorldNoGui, chatOpen, null);

        if (c.chatSearch && c.chatSearchKey != null && !"NONE".equalsIgnoreCase(c.chatSearchKey)) {
            boolean ctrl = Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
            int code = Keyboard.getKeyIndex(c.chatSearchKey.toUpperCase());
            boolean down = ctrl && code > 0 && Keyboard.isKeyDown(code);
            if (down && !searchKeyWasDown && (chatOpen || (inWorldNoGui && c.searchOutsideChat))) {
                searchOpen = !searchOpen;
                searchFocused = searchOpen;
                searchSelectedAll = false;
            }
            searchKeyWasDown = down;
        } else {
            searchKeyWasDown = false;
        }
    }

    public static boolean typeSearch(char typedChar, int keyCode) {
        if (dev.elistrr.com.render.TextInput.isSelectAll(keyCode)) {
            searchSelectedAll = !searchQuery.isEmpty();
            return true;
        }
        if (keyCode == Keyboard.KEY_BACK || keyCode == Keyboard.KEY_DELETE) {
            searchQuery = searchSelectedAll ? "" : dev.elistrr.com.render.TextInput.erase(searchQuery);
            searchSelectedAll = false;
            return true;
        }
        if (typedChar >= 32 && typedChar <= 126 && (searchSelectedAll || searchQuery.length() < 64)) {
            searchQuery = searchSelectedAll ? String.valueOf(typedChar) : (searchQuery + typedChar);
            searchSelectedAll = false;
            return true;
        }
        return false;
    }

    public static void copyToClipboard(String text) {
        if (text == null || text.isEmpty()) return;
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(stripColors(text)), null);
        } catch (Throwable ignored) {
        }
    }

    public static float getSmoothOffsetY() {
        if (!isEnabled() || !cfg().smoothChat) {
            return 0.0f;
        }
        long elapsed = System.currentTimeMillis() - lastChatLineArrivalMs;
        long durMs = Math.max(40L, 260L - cfg().smoothChatSpeed * 20L);
        if (elapsed < 0L || elapsed >= durMs) {
            return 0.0f;
        }
        float t = elapsed / (float) durMs;
        float inv = 1.0f - t;
        return 9.0f * inv * inv;
    }

    public static boolean matchesSearch(String plain) {
        if (!isEnabled() || !cfg().chatSearch || !searchOpen || searchQuery == null || searchQuery.isEmpty()) {
            return true;
        }
        return ChatExtras.matchesSearchWithOperators(plain, searchQuery, cfg().caseSensitiveSearch, cfg().searchOperators);
    }

    public static int getAlphaScaledColor(int argb, float opacityScale) {
        int a = (argb >>> 24) & 0xFF;
        int na = Math.max(0, Math.min(255, Math.round(a * opacityScale)));
        return (na << 24) | (argb & 0x00FFFFFF);
    }
}