package dev.elistrr.com.render;

import org.lwjgl.input.Keyboard;

public final class TextInput {
    private TextInput() {
    }

    public static boolean isCtrlDown() {
        return Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
    }

    public static boolean isSelectAll(int keyCode) {
        return keyCode == Keyboard.KEY_A && isCtrlDown();
    }

    public static String erase(String text) {
        return erase(text, isCtrlDown());
    }

    static String erase(String text, boolean wholeWord) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        int end = text.length();
        if (!wholeWord) {
            return text.substring(0, end - 1);
        }
        while (end > 0 && text.charAt(end - 1) == ' ') {
            end--;
        }
        if (end > 0) {
            boolean word = isWordChar(text.charAt(end - 1));
            while (end > 0 && text.charAt(end - 1) != ' ' && isWordChar(text.charAt(end - 1)) == word) {
                end--;
            }
        }
        return text.substring(0, end);
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }
}