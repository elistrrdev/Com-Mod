package dev.elistrr.com.render;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Cursor;
import org.lwjgl.input.Mouse;

import java.nio.IntBuffer;

public final class ComCursor {
    private static final int ARROW = 0;
    private static final int HAND = 1;
    private static final int TEXT = 2;
    private static final String[] HAND_ART = {
        "     XX         ",
        "    X..X        ",
        "    X..X        ",
        "    X..X        ",
        "    X..XXX      ",
        "    X..X..XXX   ",
        "    X..X..X..XX ",
        " XX X..X..X..X.X",
        "X..XX........X.X",
        "X...X..........X",
        " X..X..........X",
        "  X............X",
        "  X...........X ",
        "   X..........X ",
        "    X........X  ",
        "    XXXXXXXXXX  "
    };
    private static final String[] TEXT_ART = {
        " XXX XXX ",
        "X...X...X",
        " XXX.XXX ",
        "   X.X   ",
        "   X.X   ",
        "   X.X   ",
        "   X.X   ",
        "   X.X   ",
        "   X.X   ",
        "   X.X   ",
        "   X.X   ",
        "   X.X   ",
        "   X.X   ",
        " XXX.XXX ",
        "X...X...X",
        " XXX XXX "
    };
    private static final Cursor[] CURSORS = new Cursor[3];
    private static boolean collecting = false;
    private static boolean broken = false;
    private static int wanted = ARROW;
    private static int shown = ARROW;

    private ComCursor() {
    }

    public static void begin() {
        collecting = true;
        wanted = ARROW;
    }

    public static boolean hover(boolean inside) {
        if (inside && collecting && wanted == ARROW) {
            wanted = HAND;
        }
        return inside;
    }

    public static void text(int mx, int my, float x, float y, float w, float h) {
        if (collecting && mx >= x && mx <= x + w && my >= y && my <= y + h) {
            wanted = TEXT;
        }
    }

    static boolean isOverButton() {
        return wanted == HAND;
    }

    public static void end() {
        collecting = false;
        show(ComRuntime.getProfiles().getActiveProfile().settings.showAccessibilityCursors ? wanted : ARROW);
    }

    public static void reset() {
        collecting = false;
        show(ARROW);
    }

    private static void show(int type) {
        if (type == shown || broken || !Mouse.isCreated()) {
            return;
        }
        try {
            if (type != ARROW && CURSORS[type] == null) {
                CURSORS[type] = type == HAND ? build(HAND_ART, 5, 0) : build(TEXT_ART, 4, 8);
            }
            Mouse.setNativeCursor(CURSORS[type]);
            shown = type;
        } catch (Throwable ex) {
            broken = true;
            ComDebug.log("cursors unavailable: " + ex);
        }
    }

    private static Cursor build(String[] art, int hotX, int hotY) throws Exception {
        int size = Math.max(32, Cursor.getMinCursorSize());
        IntBuffer px = BufferUtils.createIntBuffer(size * size);
        for (int y = size - 1; y >= 0; y--) {
            for (int x = 0; x < size; x++) {
                char c = y < art.length && x < art[y].length() ? art[y].charAt(x) : ' ';
                px.put(c == 'X' ? 0xFF000000 : c == '.' ? 0xFFFFFFFF : 0);
            }
        }
        px.flip();
        return new Cursor(size, size, hotX, size - 1 - hotY, 1, px, null);
    }
}