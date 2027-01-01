package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class KeyHandling {
    private static final Mc.F ALL = Mc.f("avb.a", "bal.a");
    private static final Mc.F CODE = Mc.f("avb.g", "bal.g");
    private static final Mc.F PRESSED = Mc.f("avb.h", "bal.h");
    private static final Mc.F PRESS_TIME = Mc.f("avb.i", "bal.i");
    private static final Mc.F HASH = Mc.f("avb.b", "bal.b");
    private static final Mc.M LOOKUP = Mc.m("nm.a", "pz.a", int.class);
    private static final Mc.F FORWARD = Mc.f("avh.Y", "bbj.U");
    private static final Mc.F SNEAK = Mc.f("avh.ad", "bbj.Z");
    private static final Mc.F SPRINT = Mc.f("avh.ae", "bbj.af");
    private static final Mc.F[] MOVEMENT = {
        FORWARD,
        Mc.f("avh.Z", "bbj.V"),
        Mc.f("avh.aa", "bbj.W"),
        Mc.f("avh.ab", "bbj.X"),
        Mc.f("avh.ac", "bbj.Y"),
        SNEAK,
        SPRINT
    };

    private static final int MOUSE_OFFSET = 100;
    private static final Map<String, Integer> CODES = new ConcurrentHashMap<String, Integer>();

    private KeyHandling() {
    }

    public static boolean isModern() {
        return ComRuntime.getProfiles().getActiveProfile().settings.modernKeybindHandling;
    }

    public static boolean setState(int code, boolean pressed) {
        List<?> all = (List<?>) ALL.get(null);
        if (code == 0 || all == null || !isModern()) {
            return false;
        }
        for (int i = 0; i < all.size(); i++) {
            Object kb = all.get(i);
            if (CODE.getInt(kb) == code) {
                PRESSED.set(kb, Boolean.valueOf(pressed));
            }
        }
        return true;
    }

    public static boolean click(int code) {
        List<?> all = (List<?>) ALL.get(null);
        if (code == 0 || all == null || !isModern()) {
            return false;
        }
        for (int i = 0; i < all.size(); i++) {
            Object kb = all.get(i);
            if (CODE.getInt(kb) == code) {
                PRESS_TIME.set(kb, Integer.valueOf(PRESS_TIME.getInt(kb) + 1));
            }
        }
        return true;
    }

    public static void resumeMovement(Object mc) {
        Object settings = Mc.SETTINGS.get(mc);
        if (settings == null || Mc.SCREEN.get(mc) != null || Mc.WORLD.get(mc) == null) {
            return;
        }
        for (Mc.F movement : MOVEMENT) {
            Object kb = movement.get(settings);
            int code = CODE.getInt(kb);
            if (code != 0 && (isModern() || LOOKUP.call(HASH.get(null), Integer.valueOf(code)) == kb)) {
                PRESSED.set(kb, Boolean.valueOf(isHeld(code)));
            }
        }
        ToggleSprintSneakController.resumeHeldKeys(
            PRESSED.getBool(SPRINT.get(settings)),
            PRESSED.getBool(SNEAK.get(settings)),
            PRESSED.getBool(FORWARD.get(settings))
        );
    }

    private static boolean isHeld(int code) {
        if (code < 0) {
            int button = code + MOUSE_OFFSET;
            return Mouse.isCreated() && button >= 0 && button < Mouse.getButtonCount() && Mouse.isButtonDown(button);
        }
        return code > 0 && code < Keyboard.KEYBOARD_SIZE && Keyboard.isCreated() && Keyboard.isKeyDown(code);
    }

    public static int codeOf(String name) {
        if (name == null) {
            return 0;
        }
        Integer known = CODES.get(name);
        if (known == null) {
            known = Integer.valueOf(findCode(name.trim().toUpperCase(Locale.ROOT)));
            CODES.put(name, known);
        }
        return known.intValue();
    }

    private static int findCode(String key) {
        if (key.isEmpty() || "NONE".equals(key)) {
            return 0;
        }
        if (key.startsWith("MOUSE") || key.startsWith("BUTTON")) {
            try {
                return Integer.parseInt(key.replaceAll("[^0-9]", "")) - MOUSE_OFFSET;
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return Keyboard.getKeyIndex(key);
    }

    public static String mouseName(int button) {
        return "BUTTON" + button;
    }

    public static boolean isMouse(String name, int button) {
        return codeOf(name) == button - MOUSE_OFFSET;
    }

    public static String label(String name) {
        int code = codeOf(name);
        return code < 0 ? "MOUSE " + (code + MOUSE_OFFSET + 1) : name;
    }

    public static boolean isBindDown(String name) {
        return isHeld(codeOf(name));
    }

    public static boolean isDropStackDown() {
        return isBindDown(ComRuntime.getProfiles().getActiveProfile().settings.keyDropStack);
    }
}