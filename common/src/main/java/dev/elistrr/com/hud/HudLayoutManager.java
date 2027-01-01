package dev.elistrr.com.hud;

import dev.elistrr.com.ComRuntime;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HudLayoutManager {
    private static final float SNAP_THRESHOLD = 4.0f;
    private final List<HudElement> elements = new ArrayList<HudElement>();
    private final List<HudElement> shared = Collections.unmodifiableList(elements);
    private final java.util.Map<String, HudElement> byId = new java.util.HashMap<String, HudElement>();
    private float snapLineX = -1.0f;
    private float snapLineY = -1.0f;

    public HudLayoutManager() {
        elements.add(new HudElement("fps", "FPS", new String[]{"144 FPS"}, 0.01f, 0.02f, 56.0f, 18.0f));
        elements.add(new HudElement("cps", "CPS", new String[]{"[0 | 0 CPS]"}, 0.01f, 0.08f, 68.0f, 16.0f));
        elements.add(new HudElement("toggle_sneak_sprint", "Toggle Sprint/Sneak", new String[]{"[Sprinting (Toggled)]"}, 0.01f, 0.12f, 102.0f, 16.0f));
        elements.add(new HudElement("key_strokes", "Key Strokes", new String[]{"    W", "  A S D", "LMB  RMB"}, 0.01f, 0.16f, 64.0f, 44.0f));
        elements.add(new HudElement("day_counter", "Day Counter", new String[]{"Day 1"}, 0.01f, 0.28f, 48.0f, 14.0f));
        elements.add(new HudElement("f3_display", "F3 Display", new String[]{"F3: 144 FPS", "XYZ: 0 / 64 / 0"}, 0.01f, 0.34f, 84.0f, 24.0f));
        elements.add(new HudElement("potion_effects", "Potion Effects", new String[]{"Speed IV 1:00", "Strength IV 0:01"}, 0.01f, 0.44f, 88.0f, 36.0f));
        elements.add(new HudElement("item_counter", "Item Counter", new String[]{"Items: 64"}, 0.01f, 0.62f, 58.0f, 14.0f));
        elements.add(new HudElement("potion_counter", "Potion Counter", new String[]{"Pots: 12"}, 0.01f, 0.70f, 56.0f, 14.0f));
        elements.add(new HudElement("combo_counter", "Combo Counter", new String[]{"3 hits"}, 0.01f, 0.78f, 56.0f, 14.0f));
        elements.add(new HudElement("reach_display", "Reach Display", new String[]{"2.94 blocks"}, 0.01f, 0.86f, 68.0f, 14.0f));
        elements.add(new HudElement("saturation", "Saturation", new String[]{"Saturation: 5.0"}, 0.01f, 0.90f, 76.0f, 14.0f));
        elements.add(new HudElement("coordinates", "Coordinates", new String[]{"(X: 500, Y: 62, Z: 250) N"}, 0.01f, 0.94f, 146.0f, 14.0f));
        elements.add(new HudElement("armor_status", "Armor Status", new String[]{"Diamond Chest", "Diamond Boots"}, 0.85f, 0.72f, 80.0f, 36.0f));
        elements.add(new HudElement("scoreboard", "Scoreboard", new String[]{"Com Client", "Player   0"}, 0.84f, 0.40f, 86.0f, 52.0f));
        elements.add(new HudElement("tab_editor", "Tab Editor", new String[]{"Steve  18ms", "Alex   24ms"}, 0.28f, 0.02f, 228.0f, 88.0f));
        elements.add(new HudElement("direction_hud", "Direction HUD", new String[]{"| NW  N  NE |"}, 0.42f, 0.02f, 82.0f, 14.0f));
        elements.add(new HudElement("ping", "Ping", new String[]{"[24 ms]"}, 0.90f, 0.02f, 54.0f, 16.0f));
        elements.add(new HudElement("clock", "Clock", new String[]{"12:00"}, 0.91f, 0.08f, 48.0f, 16.0f));
        elements.add(new HudElement("memory_usage", "Memory Usage", new String[]{"Mem: 34%"}, 0.87f, 0.14f, 64.0f, 16.0f));
        elements.add(new HudElement("server_address", "Server Address", new String[]{"play.example.net"}, 0.80f, 0.22f, 88.0f, 14.0f));
        elements.add(new HudElement("boss_bar", "Boss Bar", new String[]{"Ender Dragon"}, 0.36f, 0.07f, 120.0f, 16.0f));
        elements.add(new HudElement("titles", "Titles", new String[]{"Title Preview"}, 0.39f, 0.22f, 88.0f, 18.0f));
        elements.add(new HudElement("action_bar", "Action Bar", new String[]{"Action Bar"}, 0.40f, 0.80f, 82.0f, 14.0f));
    }

    public void loadPositionsFromProfile() {
        java.util.Map<String, dev.elistrr.com.config.ProfileData.HudPos> saved = ComRuntime.getProfiles().getActiveProfile().hudPositions;
        for (HudElement el : elements) {
            dev.elistrr.com.config.ProfileData.HudPos pos = saved == null ? null : saved.get(el.getModuleId());
            if (pos == null) {
                el.resetPosition();
                continue;
            }
            el.restorePosition(pos.nx, pos.ny, pos.anchorX, pos.anchorY);
            el.setScale(pos.scale);
        }
        dev.elistrr.com.ComDebug.log("HUD loaded positions count=" + (saved == null ? 0 : saved.size()));
    }

    public void savePositionsToProfile() {
        dev.elistrr.com.config.ProfileData prof = ComRuntime.getProfiles().getActiveProfile();
        if (prof.hudPositions == null) {
            prof.hudPositions = new java.util.LinkedHashMap<String, dev.elistrr.com.config.ProfileData.HudPos>();
        }
        for (HudElement el : elements) {
            prof.hudPositions.put(el.getModuleId(), new dev.elistrr.com.config.ProfileData.HudPos(el.getNx(), el.getNy(), el.getAnchorX(), el.getAnchorY(), el.getScale()));
        }
        ComRuntime.getProfiles().saveDefaultStore();
    }

    public List<HudElement> getAll() {
        return shared;
    }

    public HudElement get(String id) {
        HudElement known = byId.get(id);
        if (known == null && byId.isEmpty()) {
            for (HudElement el : elements) {
                byId.put(el.getModuleId(), el);
            }
            known = byId.get(id);
        }
        return known;
    }

    public List<HudElement> getVisibleElements() {
        List<HudElement> visible = new ArrayList<HudElement>();
        for (HudElement el : elements) {
            if (!ComRuntime.isModuleEnabled(el.getModuleId())) {
                continue;
            }
            if ("toggle_sneak_sprint".equals(el.getModuleId()) && !ComRuntime.getModuleConfigs().toggleSprintSneak.hudEnabled) {
                continue;
            }
            if ("titles".equals(el.getModuleId()) && !ComRuntime.getModuleConfigs().titles.showInHudEditor) {
                continue;
            }
            if ("saturation".equals(el.getModuleId()) && !ComRuntime.getModuleConfigs().saturation.saturationHud) {
                continue;
            }
            if ("f3_display".equals(el.getModuleId()) && ComRuntime.getModuleConfigs().f3Display.f3OnlyHudConfig && !dev.elistrr.com.module.runtime.F3DisplayState.debugScreenOpen) {
                continue;
            }
            visible.add(el);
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

    public void moveFreely(HudElement target, float x, float y, int scaledW, int scaledH) {
        clearSnapLines();
        target.setPosition(x, y, scaledW, scaledH);
    }

    public void moveWithSnap(HudElement target, float rawX, float rawY, int scaledW, int scaledH) {
        clearSnapLines();
        float w = target.getRenderW();
        float h = target.getRenderH();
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