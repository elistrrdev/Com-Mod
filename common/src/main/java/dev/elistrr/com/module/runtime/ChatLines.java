package dev.elistrr.com.module.runtime;

import dev.elistrr.com.config.ModuleConfigs;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChatLines {
    public static final float HEIGHT_FIX = 12.0f;
    private static final int MAX_LINES = 2048;
    private static final int MAX_TIMES = 16384;
    private static final Pattern TIME_PREFIX = Pattern.compile("^\\[?\\d{1,2}:\\d{2}(?::\\d{2})?(?: [AaPp]\\.?[Mm]\\.?)?\\]?\\s+");
    private static final Pattern TOKEN = Pattern.compile("(-?\"[^\"]+\"|-?\\S+)");
    private static final Mc.F MC_OF = Mc.f("avt.f", "bcc.f");
    private static final Mc.F MESSAGES = Mc.f("avt.h", "bcc.h");
    private static final Mc.F DRAWN = Mc.f("avt.i", "bcc.i");
    private static final Mc.F SCROLL = Mc.f("avt.j", "bcc.j");
    private static final Mc.M OPEN = Mc.m("avt.e", "bcc.e");
    private static final Mc.M WIDTH = Mc.m("avt.f", "bcc.f");
    private static final Mc.M SCALE = Mc.m("avt.h", "bcc.h");
    private static final Mc.M VISIBLE = Mc.m("avt.i", "bcc.i");
    private static final Mc.M LINE_TEXT = Mc.m("ava.a", "bak.a");
    private static final Mc.M LINE_TICK = Mc.m("ava.b", "bak.b");
    private static final Mc.M PLAIN = Mc.m("eu.c", "fj.c");
    private static final Mc.C RESOLUTION = Mc.V18 ? Mc.c("avr", null, "ave|bao") : Mc.c(null, "bca", "ave|bao", int.class, int.class);
    private static final Mc.M FACTOR = Mc.m("avr.e", "bca.e");

    private static final Map<String, Line> LINES = new LinkedHashMap<String, Line>(256, 0.75f, true) {
        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Line> eldest) {
            return size() > MAX_LINES;
        }
    };
    private static final Map<Integer, Long> TIMES = new LinkedHashMap<Integer, Long>() {
        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, Long> eldest) {
            return size() > MAX_TIMES;
        }
    };
    private static Query query = new Query("", false, false);

    private ChatLines() {
    }

    public static final class Line {
        public final String plain;
        public final String sender;
        final String tab;
        private String lower;
        private Query checked;
        private boolean match;
        public int from = -1;
        public int to = -1;

        Line(String text) {
            plain = ChatState.stripColors(text);
            String body = TIME_PREFIX.matcher(plain).replaceFirst("");
            sender = ChatExtras.extractSender(body);
            tab = ChatExtras.classifyLineTab(body);
        }
    }

    private static final class Query {
        final String text;
        final boolean exactCase;
        final boolean operators;
        final List<List<String>> wanted = new ArrayList<List<String>>();
        final List<List<String>> unwanted = new ArrayList<List<String>>();

        Query(String text, boolean exactCase, boolean operators) {
            this.text = exactCase ? text : text.toLowerCase(Locale.ROOT);
            this.exactCase = exactCase;
            this.operators = operators;
            if (!operators) {
                return;
            }
            for (String group : this.text.split(exactCase ? "\\s+(?i:or)\\s+" : "\\s+or\\s+")) {
                List<String> yes = new ArrayList<String>();
                List<String> no = new ArrayList<String>();
                Matcher m = TOKEN.matcher(group.trim());
                while (m.find()) {
                    String token = m.group(1);
                    boolean without = token.startsWith("-");
                    if (without) {
                        token = token.substring(1);
                    }
                    if (token.length() >= 2 && token.startsWith("\"") && token.endsWith("\"")) {
                        token = token.substring(1, token.length() - 1);
                    }
                    if (!token.isEmpty()) {
                        (without ? no : yes).add(token);
                    }
                }
                wanted.add(yes);
                unwanted.add(no);
            }
        }
    }

    public static Line of(String text) {
        Line line = LINES.get(text);
        if (line == null) {
            line = new Line(text);
            LINES.put(text, line);
        }
        return line;
    }

    public static boolean isSearching() {
        return ChatState.cfg().chatSearch && ChatState.searchOpen && !ChatState.searchQuery.isEmpty();
    }

    public static boolean matches(Line line) {
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        String text = ChatState.searchQuery;
        if (query.exactCase != c.caseSensitiveSearch || query.operators != c.searchOperators
            || !(query.exactCase ? query.text.equals(text) : query.text.equals(text.toLowerCase(Locale.ROOT)))) {
            query = new Query(text, c.caseSensitiveSearch, c.searchOperators);
        }
        if (line.checked != query) {
            line.checked = query;
            check(line, query);
        }
        return line.match;
    }

    private static void check(Line line, Query q) {
        if (!q.exactCase && line.lower == null) {
            line.lower = line.plain.toLowerCase(Locale.ROOT);
        }
        String hay = q.exactCase ? line.plain : line.lower;
        line.from = hay.indexOf(q.text);
        line.to = line.from + q.text.length();
        if (!q.operators) {
            line.match = line.from >= 0;
            return;
        }
        line.match = false;
        for (int i = 0; i < q.wanted.size() && !line.match; i++) {
            List<String> yes = q.wanted.get(i);
            if (containsAll(hay, yes) && containsNone(hay, q.unwanted.get(i))) {
                line.match = true;
                if (line.from < 0 && !yes.isEmpty()) {
                    line.from = hay.indexOf(yes.get(0));
                    line.to = line.from + yes.get(0).length();
                }
            }
        }
        if (line.to > line.plain.length()) {
            line.from = -1;
        }
    }

    private static boolean containsAll(String hay, List<String> tokens) {
        for (int i = 0; i < tokens.size(); i++) {
            if (!hay.contains(tokens.get(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean containsNone(String hay, List<String> tokens) {
        for (int i = 0; i < tokens.size(); i++) {
            if (hay.contains(tokens.get(i))) {
                return false;
            }
        }
        return true;
    }

    public static void arrived(int tick) {
        TIMES.put(Integer.valueOf(tick), Long.valueOf(System.currentTimeMillis()));
    }

    public static long timeOf(Object line) {
        Long time = line == null ? null : TIMES.get(Integer.valueOf(tickOf(line)));
        return time == null ? 0L : time.longValue();
    }

    private static int tickOf(Object line) {
        Object tick = LINE_TICK.call(line);
        return tick instanceof Integer ? ((Integer) tick).intValue() : Integer.MIN_VALUE;
    }

    private static String plainOf(Object line) {
        Object text = LINE_TEXT.call(line);
        Object plain = text == null ? null : PLAIN.call(text);
        return plain == null ? "" : ChatState.stripColors(plain.toString());
    }

    private static int factor(Object chat) {
        Object mc = MC_OF.get(chat);
        Object resolution = mc == null ? null : Mc.V18 ? RESOLUTION.create(mc)
            : RESOLUTION.create(mc, Integer.valueOf(Mc.DISPLAY_W.getInt(mc)), Integer.valueOf(Mc.DISPLAY_H.getInt(mc)));
        Object factor = resolution == null ? null : FACTOR.call(resolution);
        return factor instanceof Integer ? Math.max(1, ((Integer) factor).intValue()) : 1;
    }

    public static int shiftMouse(Object chat, int mouseY) {
        return ChatState.isEnabled() && ChatState.cfg().chatHeightFix ? mouseY - Math.round(HEIGHT_FIX * factor(chat)) : mouseY;
    }

    public static Object lineAt(Object chat, int rawX, int rawY) {
        if (chat == null || !OPEN.callBool(chat)) {
            return null;
        }
        Object scaleValue = SCALE.call(chat);
        Object shownValue = VISIBLE.call(chat);
        Object widthValue = WIDTH.call(chat);
        Object drawn = DRAWN.get(chat);
        if (!(scaleValue instanceof Float) || !(shownValue instanceof Integer) || !(widthValue instanceof Integer) || !(drawn instanceof List)) {
            return null;
        }
        int factor = factor(chat);
        float scale = ((Float) scaleValue).floatValue();
        int x = (int) Math.floor((rawX / factor - 3) / scale);
        int y = (int) Math.floor((shiftMouse(chat, rawY) / factor - 27) / scale);
        List<?> lines = (List<?>) drawn;
        int shown = Math.min(((Integer) shownValue).intValue(), lines.size());
        if (x < 0 || y < 0 || x > ((Integer) widthValue).intValue() / scale || y >= 9 * shown) {
            return null;
        }
        int index = y / 9 + SCROLL.getInt(chat);
        return index >= 0 && index < lines.size() ? lines.get(index) : null;
    }

    public static String messageOf(Object chat, Object line) {
        String part = plainOf(line);
        int tick = tickOf(line);
        Object messages = MESSAGES.get(chat);
        if (messages instanceof List && !part.trim().isEmpty()) {
            for (Object message : (List<?>) messages) {
                if (tickOf(message) == tick) {
                    String whole = plainOf(message);
                    if (whole.contains(part.trim())) {
                        return whole;
                    }
                }
            }
        }
        return part;
    }
}