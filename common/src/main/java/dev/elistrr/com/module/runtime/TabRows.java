package dev.elistrr.com.module.runtime;

import java.util.ArrayList;
import java.util.List;

public final class TabRows {
    private static final long LIFE_MS = 100L;

    public static final List<Row> ROWS = new ArrayList<Row>();
    public static final List<Line> HEADER = new ArrayList<Line>();
    public static final List<Line> FOOTER = new ArrayList<Line>();
    public static int nameWidth = 0;
    public static int scoreWidth = 0;

    private static Object[] source = new Object[0];
    private static long builtMs = 0L;

    private TabRows() {
    }

    public static boolean isFresh(Object... wanted) {
        long now = System.currentTimeMillis();
        boolean same = wanted.length == source.length && now >= builtMs && now - builtMs < LIFE_MS;
        for (int i = 0; same && i < wanted.length; i++) {
            same = wanted[i] == source[i] || wanted[i] instanceof Number && wanted[i].equals(source[i]);
        }
        if (same) {
            return true;
        }
        source = wanted;
        builtMs = now;
        ROWS.clear();
        HEADER.clear();
        FOOTER.clear();
        nameWidth = 0;
        scoreWidth = 0;
        return false;
    }

    public static void drop() {
        source = new Object[0];
    }

    public static int widest(List<Line> lines) {
        int widest = 0;
        for (int i = 0; i < lines.size(); i++) {
            widest = Math.max(widest, lines.get(i).width);
        }
        return widest;
    }

    public static final class Row {
        public String name = "";
        public String shown = "";
        public boolean self;
        public int ping;
        public String pingText = "0";
        public int pingWidth;
        public Object skin;
        public String score;
        public int scoreWidth;
    }

    public static final class Line {
        public final String text;
        public final int width;

        public Line(String text, int width) {
            this.text = text;
            this.width = width;
        }
    }
}