package dev.elistrr.com.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProfileData {
    public String name = "Default";
    public boolean compactView = false;
    public List<String> favorites = new ArrayList<String>();
    public List<String> moduleOrder = new ArrayList<String>();
    public Map<String, Boolean> moduleEnabled = new LinkedHashMap<String, Boolean>();
    public Map<String, HudPos> hudPositions = new LinkedHashMap<String, HudPos>();
    public ComSettings settings = new ComSettings();
    public ModuleConfigs moduleConfigs = new ModuleConfigs();

    public static class HudPos {
        public float nx;
        public float ny;
        public float anchorX = -1.0f;
        public float anchorY = -1.0f;
        public float scale = 1.0f;

        public HudPos() {
        }

        public HudPos(float nx, float ny, float anchorX, float anchorY, float scale) {
            this.nx = nx;
            this.ny = ny;
            this.anchorX = anchorX;
            this.anchorY = anchorY;
            this.scale = scale;
        }
    }
}