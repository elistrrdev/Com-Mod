package dev.elistrr.com.config;

public class ModuleConfigs {
    public Visuals17Config visuals17 = new Visuals17Config();
    public FpsConfig fps = new FpsConfig();
    public CpsConfig cps = new CpsConfig();
    public ToggleSprintSneakConfig toggleSprintSneak = new ToggleSprintSneakConfig();
    public ZoomConfig zoom = new ZoomConfig();

    public void normalize() {
        if (visuals17 == null) {
            visuals17 = new Visuals17Config();
        }
        if (fps == null) {
            fps = new FpsConfig();
        }
        fps.normalize();
        if (cps == null) {
            cps = new CpsConfig();
        }
        cps.normalize();
        if (toggleSprintSneak == null) {
            toggleSprintSneak = new ToggleSprintSneakConfig();
        }
        toggleSprintSneak.normalize();
        if (zoom == null) {
            zoom = new ZoomConfig();
        }
        zoom.normalize();
    }

    public static class Visuals17Config {
        public boolean animations = true;
        public boolean glintRendering = true;
        public boolean healthFlashing = true;
        public boolean hurtCameraShake = true;
        public boolean sneaking = true;
        public float sneakSpeed = 1.0f;

        public boolean items = true;
        public boolean blockHitting = true;
        public boolean itemTransforms = true;
        public boolean thirdPersonHeldItems = true;
        public boolean swords = true;
        public boolean bows = true;
        public boolean fishingRods = true;
        public boolean carpets = true;
        public boolean potions = true;
        public boolean food = true;

        public boolean useItemWhileDigging = true;
        public boolean alwaysSwing = true;

        public boolean animExpanded = false;
        public boolean itemsExpanded = false;
    }

    public static class HudStyleConfig {
        public float scale = 1.0f;
        public boolean textShadow = true;
        public boolean showBrackets = true;
        public String bracketColor = "#ffffffff";
        public boolean showBackground = true;
        public boolean staticWidth = true;
        public boolean staticHeight = true;
        public int bgWidth = 56;
        public int bgHeight = 18;
        public boolean border = false;
        public float borderThickness = 0.5f;
        public String borderColor = "#9f000000";
        public boolean roundedCorners = false;
        public String bgColor = "#6f000000";
        public String textColor = "#ffffffff";

        public boolean bgExpanded = false;
        public boolean borderExpanded = false;
        public boolean bracketsExpanded = false;

        public HudStyleConfig() {
        }

        public HudStyleConfig(boolean showBg, boolean showBrackets) {
            this.showBackground = showBg;
            this.showBrackets = showBrackets;
        }

        public void normalize() {
            scale = Math.max(0.5f, Math.min(3.0f, scale));
            bgWidth = Math.max(20, Math.min(120, bgWidth));
            bgHeight = Math.max(8, Math.min(40, bgHeight));
            borderThickness = Math.max(0.0f, Math.min(3.0f, borderThickness));
            if (bracketColor == null || bracketColor.trim().isEmpty()) {
                bracketColor = "#ffffffff";
            }
            if (borderColor == null || borderColor.trim().isEmpty()) {
                borderColor = "#9f000000";
            }
            if (bgColor == null || bgColor.trim().isEmpty()) {
                bgColor = "#6f000000";
            }
            if (textColor == null || textColor.trim().isEmpty()) {
                textColor = "#ffffffff";
            }
        }
    }

    public static class FpsConfig {
        public boolean showFpsText = true;
        public boolean reverseOrder = false;
        public HudStyleConfig style = new HudStyleConfig(true, false);

        public void normalize() {
            if (style == null) {
                style = new HudStyleConfig(true, false);
            }
            style.normalize();
        }
    }

    public static class CpsConfig {
        public boolean rightClickCps = true;
        public String lineColor = "#ffffffff";
        public boolean showCpsText = true;
        public boolean reverseText = false;
        public boolean ignoreCancelledClicks = false;
        public boolean rightClickExpanded = false;
        public HudStyleConfig style = new HudStyleConfig(false, true);

        public void normalize() {
            if (style == null) {
                style = new HudStyleConfig(false, true);
            }
            style.normalize();
            if (lineColor == null || lineColor.trim().isEmpty()) {
                lineColor = "#ffffffff";
            }
        }
    }

    public static class ToggleSprintSneakConfig {
        public boolean hudEnabled = false;
        public boolean hudExpanded = false;
        public HudStyleConfig style = new HudStyleConfig(false, true);
        public boolean iconMode = false;
        public String sprintingText = "";
        public String sneakingText = "";
        public String flyingText = "";
        public boolean showRidingText = true;
        public boolean showDescendingText = true;

        public boolean toggleSprint = true;
        public boolean toggleSprintExpanded = false;
        public boolean alwaysSprint = false;
        public boolean overrideSprintKey = false;
        public boolean overrideSprintKeyExpanded = false;
        public String sprintKey = "NONE";

        public boolean toggleSneak = false;
        public boolean toggleSneakExpanded = false;
        public boolean overrideSneakKey = false;
        public boolean overrideSneakKeyExpanded = false;
        public String sneakKey = "NONE";
        public boolean toggleSneakInContainer = false;

        public boolean doubleTap = false;

        public boolean flyBoost = true;
        public boolean flyBoostKeyEnabled = false;
        public boolean flyBoostKeyExpanded = false;
        public String flyBoostKey = "NONE";
        public boolean toggleFlyBoost = false;
        public int flyBoostAmount = 8;

        public void normalize() {
            if (style == null) {
                style = new HudStyleConfig(false, true);
            }
            style.normalize();
            if (sprintingText == null) {
                sprintingText = "";
            }
            if (sneakingText == null) {
                sneakingText = "";
            }
            if (flyingText == null) {
                flyingText = "";
            }
            if (sprintKey == null || sprintKey.trim().isEmpty()) {
                sprintKey = "NONE";
            }
            if (sneakKey == null || sneakKey.trim().isEmpty()) {
                sneakKey = "NONE";
            }
            if (flyBoostKey == null || flyBoostKey.trim().isEmpty()) {
                flyBoostKey = "NONE";
            }
            flyBoostAmount = Math.max(1, Math.min(8, flyBoostAmount));
        }
    }

    public static class ZoomConfig {
        public String zoomKey = "C";
        public boolean toggleZoom = false;
        public boolean smoothCameraMovement = true;
        public boolean smoothZoomInOut = true;
        public boolean scrollToZoom = false;
        public float scrollZoomSpeed = 1.0f;
        public int zoomLevel = 4;
        public float zoomedSensitivity = 1.0f;

        public void normalize() {
            if (zoomKey == null || zoomKey.trim().isEmpty()) {
                zoomKey = "C";
            }
            scrollZoomSpeed = Math.max(0.25f, Math.min(3.0f, scrollZoomSpeed));
            zoomLevel = Math.max(2, Math.min(10, zoomLevel));
            zoomedSensitivity = Math.max(0.1f, Math.min(2.0f, zoomedSensitivity));
        }
    }
}