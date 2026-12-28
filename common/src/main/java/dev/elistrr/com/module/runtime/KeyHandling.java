package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.List;

public final class KeyHandling {
    private static final Mc.F ALL = Mc.f("avb.a", "bal.a");
    private static final Mc.F CODE = Mc.f("avb.g", "bal.g");
    private static final Mc.F PRESSED = Mc.f("avb.h", "bal.h");
    private static final Mc.F PRESS_TIME = Mc.f("avb.i", "bal.i");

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

    public static void resyncHeldKeys() {
        List<?> all = (List<?>) ALL.get(null);
        if (all == null || !isModern()) {
            return;
        }
        for (int i = 0; i < all.size(); i++) {
            Object kb = all.get(i);
            int code = CODE.getInt(kb);
            if (code > 0 && code < Keyboard.KEYBOARD_SIZE) {
                PRESSED.set(kb, Boolean.valueOf(Keyboard.isKeyDown(code)));
            } else if (code < 0 && Mouse.isCreated()) {
                PRESSED.set(kb, Boolean.valueOf(Mouse.isButtonDown(code + 100)));
            }
        }
    }

    public static boolean isBindDown(String name) {
        if (name == null || name.trim().isEmpty() || "NONE".equalsIgnoreCase(name.trim())) {
            return false;
        }
        int code = Keyboard.getKeyIndex(name.trim().toUpperCase());
        return code > 0 && Keyboard.isKeyDown(code);
    }

    public static boolean isDropStackDown() {
        return isBindDown(ComRuntime.getProfiles().getActiveProfile().settings.keyDropStack);
    }
}