package dev.elistrr.com.v1_8_9;

import dev.elistrr.com.render.ComBackground;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class GameMenu {
    private static final double TICK_MS = 50.0;
    private static final long START = System.nanoTime();

    private GameMenu() {
    }

    public static void providePanorama() throws Exception {
        Class<?> screen = Class.forName("axu");
        Class<?> menu = Class.forName("aya");
        final Field width = screen.getField("l");
        final Field height = screen.getField("m");
        final Field timer = menu.getDeclaredField("t");
        timer.setAccessible(true);
        final Method skybox = menu.getDeclaredMethod("c", int.class, int.class, float.class);
        skybox.setAccessible(true);
        Class<?> state = Class.forName("bfl");
        final Method alphaOff = state.getMethod("c");
        final Method alphaOn = state.getMethod("d");
        ComBackground.setPanorama(new ComBackground.Panorama() {
            @Override
            public void draw(Object mainMenu, int scaledW, int scaledH) throws Exception {
                double ticks = (System.nanoTime() - START) / 1000000.0 / TICK_MS;
                width.setInt(mainMenu, scaledW);
                height.setInt(mainMenu, scaledH);
                timer.setInt(mainMenu, (int) ticks);
                alphaOff.invoke(null);
                try {
                    skybox.invoke(mainMenu, Integer.valueOf(0), Integer.valueOf(0), Float.valueOf((float) (ticks - (int) ticks)));
                } finally {
                    alphaOn.invoke(null);
                }
            }
        });
    }
}