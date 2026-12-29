package dev.elistrr.com.v1_7_10;

import dev.elistrr.com.render.SharpText;

import java.lang.reflect.Method;

public final class GameFont implements SharpText.Font {
    private final Object fontRenderer;
    private final Method draw;

    public GameFont(Object fontRenderer, Method draw) {
        this.fontRenderer = fontRenderer;
        this.draw = draw;
    }

    @Override
    public void draw(String text, float x, float y, int color, boolean shadow) throws Exception {
        draw.invoke(fontRenderer, text, Integer.valueOf(Math.round(x)), Integer.valueOf(Math.round(y)), Integer.valueOf(color), Boolean.valueOf(shadow));
    }
}