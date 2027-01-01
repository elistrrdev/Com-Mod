package dev.elistrr.com.render;

import org.lwjgl.opengl.GL11;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DrawLists {
    private static final int MAX_LISTS = 2048;
    private static final Integer SEEN = Integer.valueOf(0);
    private static final Map<Object, Integer> LISTS = new LinkedHashMap<Object, Integer>(256, 0.75f, true) {
        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(Map.Entry<Object, Integer> eldest) {
            if (size() <= MAX_LISTS) {
                return false;
            }
            if (eldest.getValue().intValue() > 0) {
                GL11.glDeleteLists(eldest.getValue().intValue(), 1);
            }
            return true;
        }
    };
    private static int recording = 0;

    private DrawLists() {
    }

    public static boolean call(Object key) {
        Integer list = recording > 0 ? null : LISTS.get(key);
        if (list == null || list.intValue() == 0) {
            return false;
        }
        GL11.glCallList(list.intValue());
        return true;
    }

    public static boolean begin(Object key) {
        if (recording > 0) {
            return false;
        }
        if (!LISTS.containsKey(key)) {
            LISTS.put(key, SEEN);
            return false;
        }
        int list = GL11.glGenLists(1);
        if (list <= 0) {
            return false;
        }
        recording = list;
        LISTS.put(key, Integer.valueOf(list));
        GL11.glNewList(list, GL11.GL_COMPILE);
        return true;
    }

    public static void end() {
        GL11.glEndList();
        GL11.glCallList(recording);
        recording = 0;
    }

    public static final class Key {
        private final int kind;
        private final int color;
        private final int[] sizes;
        private final int hash;

        public Key(int kind, int color, float... sizes) {
            this.kind = kind;
            this.color = color;
            this.sizes = new int[sizes.length];
            for (int i = 0; i < sizes.length; i++) {
                this.sizes[i] = Math.round(sizes[i] * 512.0f);
            }
            this.hash = (Arrays.hashCode(this.sizes) * 31 + color) * 31 + kind;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Key)) {
                return false;
            }
            Key key = (Key) other;
            return hash == key.hash && kind == key.kind && color == key.color && Arrays.equals(sizes, key.sizes);
        }
    }
}