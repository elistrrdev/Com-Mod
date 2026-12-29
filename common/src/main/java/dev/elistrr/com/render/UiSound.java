package dev.elistrr.com.render;

import dev.elistrr.com.module.runtime.Mc;

public final class UiSound {
    private static final Mc.M CLICK = Mc.m("bpf.a", "bso.a", "jy|bqx", float.class);
    private static final Mc.M SOUNDS = Mc.m("ave.W", "bao.X");
    private static final Mc.M PLAY = Mc.m("bpz.a", "btp.a", "bpj|bst");

    private UiSound() {
    }

    public static void click() {
        Object mc = Mc.instance();
        if (mc == null) {
            return;
        }
        Object name = Mc.create("jy", "bqx", new Object[]{String.class}, "gui.button.press");
        PLAY.call(SOUNDS.call(mc), CLICK.call(null, name, Float.valueOf(1.0f)));
    }
}