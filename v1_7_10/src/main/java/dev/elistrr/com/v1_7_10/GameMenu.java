package dev.elistrr.com.v1_7_10;

import dev.elistrr.com.render.ComBackground;
import org.lwjgl.opengl.GL11;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class GameMenu {
    private static final double TICK_MS = 50.0;
    private static final long START = System.nanoTime();

    private GameMenu() {
    }

    public static void providePanorama() throws Exception {
        Class<?> screen = Class.forName("bdw");
        Class<?> menu = Class.forName("bee");
        final Field width = screen.getField("l");
        final Field height = screen.getField("m");
        final Field timer = menu.getDeclaredField("s");
        timer.setAccessible(true);
        final Method skybox = menu.getDeclaredMethod("c", int.class, int.class, float.class);
        skybox.setAccessible(true);
        ComBackground.setPanorama(new ComBackground.Panorama() {
            @Override
            public void draw(Object mainMenu, int scaledW, int scaledH) throws Exception {
                double ticks = (System.nanoTime() - START) / 1000000.0 / TICK_MS;
                width.setInt(mainMenu, scaledW);
                height.setInt(mainMenu, scaledH);
                timer.setInt(mainMenu, (int) ticks);
                GL11.glDisable(GL11.GL_ALPHA_TEST);
                try {
                    skybox.invoke(mainMenu, Integer.valueOf(0), Integer.valueOf(0), Float.valueOf((float) (ticks - (int) ticks)));
                } finally {
                    GL11.glEnable(GL11.GL_ALPHA_TEST);
                }
            }
        });
    }
}