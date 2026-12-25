package dev.elistrr.com.hud;

import dev.elistrr.com.ComRuntime;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HudLayoutManager {
    private static final float SNAP_THRESHOLD = 4.0f;
    private final List<HudElement> elements = new ArrayList<HudElement>();
    private float snapLineX = -1.0f;
    private float snapLineY = -1.0f;

    public HudLayoutManager() {
        elements.add(new HudElement("fps", "FPS", new String[]{"[144 FPS]"}, 0.01f, 0.02f, 62.0f, 16.0f));
        elements.add(new HudElement("cps", "CPS", new String[]{"[0 | 0 CPS]"}, 0.01f, 0.08f, 68.0f, 16.0f));
        elements.add(new HudElement("key_strokes", "Key Strokes", new String[]{"    W", "  A S D", "LMB  RMB"}, 0.01f, 0.16f, 64.0f, 44.0f));
        elements.add(new HudElement("potion_effects", "Potion Effects", new String[]{"Speed IV 1:00", "Strength IV 0:01"}, 0.01f, 0.44f, 88.0f, 36.0f));
        elements.add(new HudElement("coordinates", "Coordinates", new String[]{"(X: 500, Y: 62, Z: 250) N"}, 0.01f, 0.94f, 146.0f, 14.0f));
        elements.add(new HudElement("armor_status", "Armor Status", new String[]{"Diamond Chest", "Diamond Boots"}, 0.85f, 0.72f, 80.0f, 36.0f));
        elements.add(new HudElement("scoreboard", "Scoreboard", new String[]{"Com Client", "Player   0"}, 0.84f, 0.40f, 86.0f, 52.0f));
        elements.add(new HudElement("direction_hud", "Direction HUD", new String[]{"| NW  N  NE |"}, 0.42f, 0.02f, 82.0f, 14.0f));
        elements.add(new HudElement("ping", "Ping", new String[]{"[24 ms]"}, 0.90f, 0.02f, 54.0f, 16.0f));
        elements.add(new HudElement("clock", "Clock", new String[]{"12:00"}, 0.91f, 0.08f, 48.0f, 16.0f));
        elements.add(new HudElement("memory_usage", "Memory Usage", new String[]{"Mem: 34%"}, 0.87f, 0.14f, 64.0f, 16.0f));
        elements.add(new HudElement("boss_bar", "Boss Bar", new String[]{"Ender Dragon"}, 0.36f, 0.07f, 120.0f, 16.0f));
    }

    public List<HudElement> getAll() {
        return Collections.unmodifiableList(elements);
    }

    public List<HudElement> getVisibleElements() {
        List<HudElement> visible = new ArrayList<HudElement>();
        for (HudElement el : elements) {
            if (ComRuntime.isModuleEnabled(el.getModuleId())) {
                visible.add(el);
            }
        }
        return visible;
    }

    public void clearSnapLines() {
        snapLineX = -1.0f;
        snapLineY = -1.0f;
    }

    public float getSnapLineX() {
        return snapLineX;
    }

    public float getSnapLineY() {
        return snapLineY;
    }

    public void moveWithSnap(HudElement target, float rawX, float rawY, int scaledW, int scaledH) {
        clearSnapLines();
        float w = target.getWidth();
        float h = target.getHeight();
        float outX = rawX;
        float outY = rawY;

        float[] snapXs = {0.0f, scaledW * 0.5f, scaledW};
        for (float sx : snapXs) {
            if (Math.abs(rawX - sx) <= SNAP_THRESHOLD) {
                outX = sx;
                snapLineX = sx;
                break;
            }
            if (Math.abs(rawX + w * 0.5f - sx) <= SNAP_THRESHOLD) {
                outX = sx - w * 0.5f;
                snapLineX = sx;
                break;
            }
            if (Math.abs(rawX + w - sx) <= SNAP_THRESHOLD) {
                outX = sx - w;
                snapLineX = sx;
                break;
            }
        }

        float[] snapYs = {0.0f, scaledH * 0.5f, scaledH};
        for (float sy : snapYs) {
            if (Math.abs(rawY - sy) <= SNAP_THRESHOLD) {
                outY = sy;
                snapLineY = sy;
                break;
            }
            if (Math.abs(rawY + h * 0.5f - sy) <= SNAP_THRESHOLD) {
                outY = sy - h * 0.5f;
                snapLineY = sy;
                break;
            }
            if (Math.abs(rawY + h - sy) <= SNAP_THRESHOLD) {
                outY = sy - h;
                snapLineY = sy;
                break;
            }
        }

        target.setPosition(outX, outY, scaledW, scaledH);
    }
}