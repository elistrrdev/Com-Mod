package dev.elistrr.com.module.runtime;

import java.util.ArrayList;
import java.util.List;

public final class ScoreRows {
    private static final long LIFE_MS = 50L;

    public static final List<Row> ROWS = new ArrayList<Row>();
    public static int titleWidth = 0;
    public static int width = 0;

    private static Object source = null;
    private static boolean withoutNumbers = false;
    private static long builtMs = 0L;

    private ScoreRows() {
    }

    static void forgetWorld() {
        source = null;
        builtMs = 0L;
    }

    public static boolean isFresh(Object objective, boolean hideNumbers) {
        long now = System.currentTimeMillis();
        if (objective == source && hideNumbers == withoutNumbers && now >= builtMs && now - builtMs < LIFE_MS) {
            return true;
        }
        source = objective;
        withoutNumbers = hideNumbers;
        builtMs = now;
        ROWS.clear();
        return false;
    }

    public static final class Row {
        public String name = "";
        public String score = "";
        public int scoreWidth;
    }
}