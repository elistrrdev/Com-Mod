package dev.elistrr.com.render;

import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.module.runtime.CrosshairRenderer;
import dev.elistrr.com.render.SettingRows.BoolGet;
import dev.elistrr.com.render.SettingRows.BoolSet;
import dev.elistrr.com.render.SettingRows.FloatGet;
import dev.elistrr.com.render.SettingRows.FloatSet;
import dev.elistrr.com.render.SettingRows.IntGet;
import dev.elistrr.com.render.SettingRows.IntSet;
import dev.elistrr.com.render.SettingRows.Row;
import dev.elistrr.com.render.SettingRows.RowType;
import dev.elistrr.com.render.SettingRows.StrGet;
import dev.elistrr.com.render.SettingRows.StrSet;

import java.util.List;

import static dev.elistrr.com.render.SettingRows.appendBackgroundRows;
import static dev.elistrr.com.render.SettingRows.syncScaleToHud;

final class MechanicModuleRows {
    private MechanicModuleRows() {
    }

    static void build17VisualsRows(List<Row> r, final ModuleConfigs.Visuals17Config c) {
        r.add(Row.note("Note: these settings apply primarily on 1.8.9, while 1.7.10 already uses 1.7 visuals."));
        r.add(Row.togglePairExp(
            "Animations", false, new BoolGet() { public boolean get() { return c.animations; } }, new BoolSet() { public void set(boolean v) { c.animations = v; } },
            true, new BoolGet() { public boolean get() { return c.animExpanded; } }, new BoolSet() { public void set(boolean v) { c.animExpanded = v; } },
            "Items", false, new BoolGet() { public boolean get() { return c.items; } }, new BoolSet() { public void set(boolean v) { c.items = v; } },
            true, new BoolGet() { public boolean get() { return c.itemsExpanded; } }, new BoolSet() { public void set(boolean v) { c.itemsExpanded = v; } },
            0
        ));
        if (c.animExpanded) {
            r.add(Row.togglePair(
                "Glint Rendering", true, new BoolGet() { public boolean get() { return c.glintRendering; } }, new BoolSet() { public void set(boolean v) { c.glintRendering = v; } },
                "Health Flashing", true, new BoolGet() { public boolean get() { return c.healthFlashing; } }, new BoolSet() { public void set(boolean v) { c.healthFlashing = v; } },
                1
            ));
            r.add(Row.toggleSingle("Hurt Camera Shake", true, new BoolGet() { public boolean get() { return c.hurtCameraShake; } }, new BoolSet() { public void set(boolean v) { c.hurtCameraShake = v; } }, 1));
            r.add(Row.section("SNEAKING", 1));
            r.add(Row.toggleSingle("Sneaking", true, new BoolGet() { public boolean get() { return c.sneaking; } }, new BoolSet() { public void set(boolean v) { c.sneaking = v; } }, 1));
            r.add(Row.floatSlider("17_sneakSpeed", "Sneak Speed", 0.1f, 2.0f, 1.0f, new FloatGet() { public float get() { return c.sneakSpeed; } }, new FloatSet() { public void set(float v) { c.sneakSpeed = v; } }, 1));
        }
        if (c.itemsExpanded) {
            r.add(Row.section("GENERAL", 1));
            r.add(Row.togglePair(
                "Block Hitting", true, new BoolGet() { public boolean get() { return c.blockHitting; } }, new BoolSet() { public void set(boolean v) { c.blockHitting = v; } },
                "Item Transforms", true, new BoolGet() { public boolean get() { return c.itemTransforms; } }, new BoolSet() { public void set(boolean v) { c.itemTransforms = v; } },
                1
            ));
            r.add(Row.toggleSingle("Third Person Held Items", true, new BoolGet() { public boolean get() { return c.thirdPersonHeldItems; } }, new BoolSet() { public void set(boolean v) { c.thirdPersonHeldItems = v; } }, 1));
            r.add(Row.section("ITEM SPECIFIC TOGGLES", 1));
            r.add(Row.togglePair(
                "Swords", true, new BoolGet() { public boolean get() { return c.swords; } }, new BoolSet() { public void set(boolean v) { c.swords = v; } },
                "Bows", true, new BoolGet() { public boolean get() { return c.bows; } }, new BoolSet() { public void set(boolean v) { c.bows = v; } },
                1
            ));
            r.add(Row.togglePair(
                "Fishing Rods", true, new BoolGet() { public boolean get() { return c.fishingRods; } }, new BoolSet() { public void set(boolean v) { c.fishingRods = v; } },
                "Carpets", true, new BoolGet() { public boolean get() { return c.carpets; } }, new BoolSet() { public void set(boolean v) { c.carpets = v; } },
                1
            ));
            r.add(Row.togglePair(
                "Potions", true, new BoolGet() { public boolean get() { return c.potions; } }, new BoolSet() { public void set(boolean v) { c.potions = v; } },
                "Food", true, new BoolGet() { public boolean get() { return c.food; } }, new BoolSet() { public void set(boolean v) { c.food = v; } },
                1
            ));
        }
        r.add(Row.togglePair(
            "Use Item While Digging", true, new BoolGet() { public boolean get() { return c.useItemWhileDigging; } }, new BoolSet() { public void set(boolean v) { c.useItemWhileDigging = v; } },
            "Always Swing", false, new BoolGet() { public boolean get() { return c.alwaysSwing; } }, new BoolSet() { public void set(boolean v) { c.alwaysSwing = v; } },
            0
        ));
    }

    static void buildToggleSprintSneakRows(List<Row> r, final ModuleConfigs.ToggleSprintSneakConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Toggle Sprint/Sneak HUD", false, new BoolGet() { public boolean get() { return c.hudEnabled; } }, new BoolSet() { public void set(boolean v) { c.hudEnabled = v; } },
            true, new BoolGet() { public boolean get() { return c.hudExpanded; } }, new BoolSet() { public void set(boolean v) { c.hudExpanded = v; } },
            "Toggle Sprint", false, new BoolGet() { public boolean get() { return c.toggleSprint; } }, new BoolSet() { public void set(boolean v) { c.toggleSprint = v; } },
            false, new BoolGet() { public boolean get() { return c.toggleSprintExpanded; } }, new BoolSet() { public void set(boolean v) { c.toggleSprintExpanded = v; } },
            0
        ));
        if (c.hudExpanded) {
            r.add(Row.floatSlider("tss_scale", "Scale", 0.5f, 3.0f, 1.0f,
                new FloatGet() { public float get() { return st.scale; } },
                new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("toggle_sneak_sprint", v); } },
                1
            ));
            r.add(Row.section("GENERAL", 1));
            r.add(Row.toggleSingle("Icon Mode", false, new BoolGet() { public boolean get() { return c.iconMode; } }, new BoolSet() { public void set(boolean v) { c.iconMode = v; } }, 1));
            r.add(Row.textInput("tss_sprintTxt", "Sprinting Text Override", "Sprinting",
                new StrGet() { public String get() { return c.sprintingText; } },
                new StrSet() { public void set(String v) { c.sprintingText = v; } },
                1
            ));
            r.add(Row.textInput("tss_sneakTxt", "Sneaking Text Override", "Sneaking",
                new StrGet() { public String get() { return c.sneakingText; } },
                new StrSet() { public void set(String v) { c.sneakingText = v; } },
                1
            ));
            r.add(Row.textInput("tss_flyTxt", "Flying Text Override", "Flying",
                new StrGet() { public String get() { return c.flyingText; } },
                new StrSet() { public void set(String v) { c.flyingText = v; } },
                1
            ));
            r.add(Row.togglePair(
                "Show Riding Text", false, new BoolGet() { public boolean get() { return c.showRidingText; } }, new BoolSet() { public void set(boolean v) { c.showRidingText = v; } },
                "Show Descending Text", false, new BoolGet() { public boolean get() { return c.showDescendingText; } }, new BoolSet() { public void set(boolean v) { c.showDescendingText = v; } },
                1
            ));
            r.add(Row.togglePairExp(
                "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
                false, null, null,
                "Show Brackets", false, new BoolGet() { public boolean get() { return st.showBrackets; } }, new BoolSet() { public void set(boolean v) { st.showBrackets = v; } },
                false, new BoolGet() { public boolean get() { return st.bracketsExpanded; } }, new BoolSet() { public void set(boolean v) { st.bracketsExpanded = v; } },
                1
            ));
            if (st.bracketsExpanded) {
                r.add(Row.color("tss_bracketCol", "Bracket Color", "#ffffffff",
                    new StrGet() { public String get() { return st.bracketColor; } },
                    new StrSet() { public void set(String v) { st.bracketColor = v; } },
                    2
                ));
            }
            r.add(Row.toggleSingleExp("Show Background", false,
                new BoolGet() { public boolean get() { return st.showBackground; } },
                new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
                false, new BoolGet() { public boolean get() { return st.bgExpanded; } },
                new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } },
                1
            ));
            if (st.bgExpanded) {
                appendBackgroundRows(r, "tss", st, 2);
            }
            r.add(Row.section("COLOR", 1));
            r.add(Row.color("tss_textCol", "Text Color", "#ffffffff",
                new StrGet() { public String get() { return st.textColor; } },
                new StrSet() { public void set(String v) { st.textColor = v; } },
                1
            ));
        }
        if (c.toggleSprintExpanded) {
            r.add(Row.togglePairExp(
                "Always Sprint", false, new BoolGet() { public boolean get() { return c.alwaysSprint; } }, new BoolSet() { public void set(boolean v) { c.alwaysSprint = v; } },
                false, null, null,
                "Override Sprint Keybind", false, new BoolGet() { public boolean get() { return c.overrideSprintKey; } }, new BoolSet() { public void set(boolean v) { c.overrideSprintKey = v; } },
                false, new BoolGet() { public boolean get() { return c.overrideSprintKeyExpanded; } }, new BoolSet() { public void set(boolean v) { c.overrideSprintKeyExpanded = v; } },
                1
            ));
            if (c.overrideSprintKeyExpanded) {
                r.add(Row.keybind("tss_sprintKey", "Sprint Keybind",
                    new StrGet() { public String get() { return c.sprintKey; } },
                    new StrSet() { public void set(String v) { c.sprintKey = v; } },
                    2
                ));
            }
        }
        r.add(Row.togglePairExp(
            "Toggle Sneak", false, new BoolGet() { public boolean get() { return c.toggleSneak; } }, new BoolSet() { public void set(boolean v) { c.toggleSneak = v; } },
            false, new BoolGet() { public boolean get() { return c.toggleSneakExpanded; } }, new BoolSet() { public void set(boolean v) { c.toggleSneakExpanded = v; } },
            "Double Tap", false, new BoolGet() { public boolean get() { return c.doubleTap; } }, new BoolSet() { public void set(boolean v) { c.doubleTap = v; } },
            false, null, null,
            0
        ));
        if (c.toggleSneakExpanded) {
            r.add(Row.togglePairExp(
                "Override Sneak Keybind", false, new BoolGet() { public boolean get() { return c.overrideSneakKey; } }, new BoolSet() { public void set(boolean v) { c.overrideSneakKey = v; } },
                false, new BoolGet() { public boolean get() { return c.overrideSneakKeyExpanded; } }, new BoolSet() { public void set(boolean v) { c.overrideSneakKeyExpanded = v; } },
                "Toggle Sneak In Container", false, new BoolGet() { public boolean get() { return c.toggleSneakInContainer; } }, new BoolSet() { public void set(boolean v) { c.toggleSneakInContainer = v; } },
                false, null, null,
                1
            ));
            if (c.overrideSneakKeyExpanded) {
                r.add(Row.keybind("tss_sneakKey", "Sneak Keybind",
                    new StrGet() { public String get() { return c.sneakKey; } },
                    new StrSet() { public void set(String v) { c.sneakKey = v; } },
                    2
                ));
            }
        }
        r.add(Row.section("FLY BOOST OPTIONS", 0));
        r.add(Row.togglePairExp(
            "Fly Boost", false, new BoolGet() { public boolean get() { return c.flyBoost; } }, new BoolSet() { public void set(boolean v) { c.flyBoost = v; } },
            false, null, null,
            "Fly Boost Keybind", false, new BoolGet() { public boolean get() { return c.flyBoostKeyEnabled; } }, new BoolSet() { public void set(boolean v) { c.flyBoostKeyEnabled = v; } },
            false, new BoolGet() { public boolean get() { return c.flyBoostKeyExpanded; } }, new BoolSet() { public void set(boolean v) { c.flyBoostKeyExpanded = v; } },
            0
        ));
        if (c.flyBoostKeyExpanded) {
            r.add(Row.keybind("tss_flyKey", "Fly Boost",
                new StrGet() { public String get() { return c.flyBoostKey; } },
                new StrSet() { public void set(String v) { c.flyBoostKey = v; } },
                1
            ));
        }
        r.add(Row.toggleSingle("Toggle Fly Boost", false, new BoolGet() { public boolean get() { return c.toggleFlyBoost; } }, new BoolSet() { public void set(boolean v) { c.toggleFlyBoost = v; } }, 0));
        r.add(Row.intSlider("tss_flyAmt", "Fly Boost Amount", 1, 8, 8,
            new IntGet() { public int get() { return c.flyBoostAmount; } },
            new IntSet() { public void set(int v) { c.flyBoostAmount = v; } },
            0
        ));
    }

    static void buildZoomRows(List<Row> r, final ModuleConfigs.ZoomConfig c) {
        r.add(Row.keybind("zoom_key", "Zoom Key",
            new StrGet() { public String get() { return c.zoomKey; } },
            new StrSet() { public void set(String v) { c.zoomKey = v; } },
            0
        ));
        r.add(Row.togglePair(
            "Toggle Zoom", false, new BoolGet() { public boolean get() { return c.toggleZoom; } }, new BoolSet() { public void set(boolean v) { c.toggleZoom = v; } },
            "Smooth Camera Movement", false, new BoolGet() { public boolean get() { return c.smoothCameraMovement; } }, new BoolSet() { public void set(boolean v) { c.smoothCameraMovement = v; } },
            0
        ));
        r.add(Row.togglePair(
            "Smooth Zoom In/Out", false, new BoolGet() { public boolean get() { return c.smoothZoomInOut; } }, new BoolSet() { public void set(boolean v) { c.smoothZoomInOut = v; } },
            "Scroll to Zoom", false, new BoolGet() { public boolean get() { return c.scrollToZoom; } }, new BoolSet() { public void set(boolean v) { c.scrollToZoom = v; } },
            0
        ));
        r.add(Row.floatSlider("zoom_scrollSpd", "Scroll Zoom Speed", 0.25f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scrollZoomSpeed; } },
            new FloatSet() { public void set(float v) { c.scrollZoomSpeed = v; } },
            0
        ));
        r.add(Row.intSlider("zoom_level", "Zoom Level", 2, 10, 4,
            new IntGet() { public int get() { return c.zoomLevel; } },
            new IntSet() { public void set(int v) { c.zoomLevel = v; } },
            0
        ));
        r.add(Row.floatSlider("zoom_sens", "Zoomed Sensitivity", 0.1f, 2.0f, 1.0f,
            new FloatGet() { public float get() { return c.zoomedSensitivity; } },
            new FloatSet() { public void set(float v) { c.zoomedSensitivity = v; } },
            0
        ));
    }

    static void buildHitColorRows(List<Row> r, final ModuleConfigs.HitColorConfig c) {
        r.add(Row.color("hc_hitCol", "Hit Color", "#66ff0000", new StrGet() { public String get() { return c.hitColor; } }, new StrSet() { public void set(String v) { c.hitColor = v; } }, 0));
        r.add(Row.togglePairExp(
            "Should Color Armor", false, new BoolGet() { public boolean get() { return c.shouldColorArmor; } }, new BoolSet() { public void set(boolean v) { c.shouldColorArmor = v; } },
            false, new BoolGet() { public boolean get() { return c.armorExpanded; } }, new BoolSet() { public void set(boolean v) { c.armorExpanded = v; } },
            "Should Color Held Item", false, new BoolGet() { public boolean get() { return c.shouldColorHeldItem; } }, new BoolSet() { public void set(boolean v) { c.shouldColorHeldItem = v; } },
            false, new BoolGet() { public boolean get() { return c.heldItemExpanded; } }, new BoolSet() { public void set(boolean v) { c.heldItemExpanded = v; } },
            0
        ));
        if (c.armorExpanded) {
            r.add(Row.color("hc_armorCol", "Hit Armor Color", "#66990000", new StrGet() { public String get() { return c.armorColor; } }, new StrSet() { public void set(String v) { c.armorColor = v; } }, 1));
        }
        if (c.heldItemExpanded) {
            r.add(Row.color("hc_heldCol", "Held Item Hit Color", "#66990000", new StrGet() { public String get() { return c.heldItemColor; } }, new StrSet() { public void set(String v) { c.heldItemColor = v; } }, 1));
        }
    }

    static void buildWaypointsRows(List<Row> r, final ModuleConfigs.WaypointsConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Add from chat", false, new BoolGet() { public boolean get() { return c.addFromChat; } }, new BoolSet() { public void set(boolean v) { c.addFromChat = v; } },
            "Confirm Waypoint Deletion", false, new BoolGet() { public boolean get() { return c.confirmDeletion; } }, new BoolSet() { public void set(boolean v) { c.confirmDeletion = v; } },
            0
        ));
        r.add(Row.textInput("wp_fmt", "Quick Waypoints Name Format", "Waypoint ($X, $Y, $Z)", new StrGet() { public String get() { return c.quickNameFormat; } }, new StrSet() { public void set(String v) { c.quickNameFormat = v; } }, 0));
        r.add(Row.toggleSingleExp(
            "Death Waypoints", false, new BoolGet() { public boolean get() { return c.deathWaypoints; } }, new BoolSet() { public void set(boolean v) { c.deathWaypoints = v; } },
            false, new BoolGet() { public boolean get() { return c.deathWaypointsExpanded; } }, new BoolSet() { public void set(boolean v) { c.deathWaypointsExpanded = v; } },
            0
        ));
        if (c.deathWaypointsExpanded) {
            r.add(Row.toggleSingle("Limit Death Waypoints", false, new BoolGet() { public boolean get() { return c.limitDeathWaypoints; } }, new BoolSet() { public void set(boolean v) { c.limitDeathWaypoints = v; } }, 1));
            r.add(Row.intSlider("wp_maxDeath", "Maximum Death Waypoints", 1, 20, 3, new IntGet() { public int get() { return c.maxDeathWaypoints; } }, new IntSet() { public void set(int v) { c.maxDeathWaypoints = v; } }, 1));
        }

        r.add(Row.section("RENDER", 0));
        r.add(Row.togglePair(
            "Beams", false, new BoolGet() { public boolean get() { return c.beams; } }, new BoolSet() { public void set(boolean v) { c.beams = v; } },
            "Box Borders", false, new BoolGet() { public boolean get() { return c.boxBorders; } }, new BoolSet() { public void set(boolean v) { c.boxBorders = v; } },
            0
        ));
        r.add(Row.toggleSingle("Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } }, 0));
        r.add(Row.floatSlider("wp_pad", "Box Padding", 0.0f, 10.0f, 4.0f, new FloatGet() { public float get() { return c.boxPadding; } }, new FloatSet() { public void set(float v) { c.boxPadding = v; } }, 0));
        r.add(Row.toggleSingle("Show Icons", false, new BoolGet() { public boolean get() { return c.showIcons; } }, new BoolSet() { public void set(boolean v) { c.showIcons = v; } }, 0));
        r.add(Row.floatSlider("wp_lScale", "Label Scale", 0.5f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.labelScale; } }, new FloatSet() { public void set(float v) { c.labelScale = v; } }, 0));
        r.add(Row.floatSlider("wp_iScale", "Text Icon Scale", 0.5f, 3.0f, 1.5f, new FloatGet() { public float get() { return c.textIconScale; } }, new FloatSet() { public void set(float v) { c.textIconScale = v; } }, 0));
        r.add(Row.toggleSingle("Highlight Block", false, new BoolGet() { public boolean get() { return c.highlightBlock; } }, new BoolSet() { public void set(boolean v) { c.highlightBlock = v; } }, 0));
        r.add(Row.floatSlider("wp_lineW", "Block Highlight Line Width", 1.0f, 8.0f, 4.0f, new FloatGet() { public float get() { return c.blockHighlightLineWidth; } }, new FloatSet() { public void set(float v) { c.blockHighlightLineWidth = v; } }, 0));
        r.add(Row.togglePair(
            "Show Distance", false, new BoolGet() { public boolean get() { return c.showDistance; } }, new BoolSet() { public void set(boolean v) { c.showDistance = v; } },
            "Only Show When Looking Near", false, new BoolGet() { public boolean get() { return c.onlyShowWhenLookingNear; } }, new BoolSet() { public void set(boolean v) { c.onlyShowWhenLookingNear = v; } },
            0
        ));

        r.add(Row.section("CONTROLS", 0));
        r.add(Row.keybind("wp_kMenu", "Waypoint Menu", new StrGet() { public String get() { return c.keyMenu; } }, new StrSet() { public void set(String v) { c.keyMenu = v; } }, 0));
        r.add(Row.keybind("wp_kToggle", "Toggle Display of Waypoints", new StrGet() { public String get() { return c.keyToggleDisplay; } }, new StrSet() { public void set(String v) { c.keyToggleDisplay = v; } }, 0));
        r.add(Row.keybind("wp_kCreate", "Create Waypoint", new StrGet() { public String get() { return c.keyCreate; } }, new StrSet() { public void set(String v) { c.keyCreate = v; } }, 0));
        r.add(Row.keybind("wp_kQuick", "Quick-Create Waypoint", new StrGet() { public String get() { return c.keyQuickCreate; } }, new StrSet() { public void set(String v) { c.keyQuickCreate = v; } }, 0));
    }

    static void buildParticleChangerRows(List<Row> r, final ModuleConfigs.ParticleChangerConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Hide All Particles", false, new BoolGet() { public boolean get() { return c.hideAllParticles; } }, new BoolSet() { public void set(boolean v) { c.hideAllParticles = v; } },
            "Hide First Person Particles", false, new BoolGet() { public boolean get() { return c.hideFirstPersonParticles; } }, new BoolSet() { public void set(boolean v) { c.hideFirstPersonParticles = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Hide Block Break Particles", false, new BoolGet() { public boolean get() { return c.hideBlockBreakParticles; } }, new BoolSet() { public void set(boolean v) { c.hideBlockBreakParticles = v; } },
            "Always Enchant Strikes", false, new BoolGet() { public boolean get() { return c.alwaysEnchantStrikes; } }, new BoolSet() { public void set(boolean v) { c.alwaysEnchantStrikes = v; } }, 0
        ));
        r.add(Row.section("PARTICLES", 0));
        appendParticleRow(r, "pc_crit", "Crit", c.crit);
        appendParticleRow(r, "pc_sharp", "Sharpness", c.sharpness);
        appendParticleRow(r, "pc_pot", "Potion", c.potion);
        appendParticleRow(r, "pc_flame", "Flame", c.flame);
        appendParticleRow(r, "pc_smoke", "Smoke", c.smoke);
        appendParticleRow(r, "pc_exp", "Explosion", c.explosion);
        appendParticleRow(r, "pc_heart", "Heart", c.heart);
        appendParticleRow(r, "pc_blk", "Block Break", c.blockBreak);
    }

    static void appendParticleRow(List<Row> r, String prefix, String label, final ModuleConfigs.ParticleEntry e) {
        r.add(Row.toggleSingleExp(label, false,
            new BoolGet() { public boolean get() { return !e.hidden; } },
            new BoolSet() { public void set(boolean v) { e.hidden = !v; } },
            false,
            new BoolGet() { public boolean get() { return e.expanded; } },
            new BoolSet() { public void set(boolean v) { e.expanded = v; } }, 0));
        if (e.expanded) {
            r.add(Row.floatSlider(prefix + "_mul", "Particle Multiplier", 0.25f, 10.0f, 1.0f,
                new FloatGet() { public float get() { return e.multiplier; } },
                new FloatSet() { public void set(float v) { e.multiplier = v; } }, 1));
            r.add(Row.floatSlider(prefix + "_sc", "Scale", 0.25f, 2.0f, 1.0f,
                new FloatGet() { public float get() { return e.scale; } },
                new FloatSet() { public void set(float v) { e.scale = v; } }, 1));
            r.add(Row.toggleSingle("Custom Color", false,
                new BoolGet() { public boolean get() { return e.customColor; } },
                new BoolSet() { public void set(boolean v) { e.customColor = v; } }, 1));
            if (e.customColor) {
                r.add(Row.color(prefix + "_col", "Color", "#ffffffff",
                    new StrGet() { public String get() { return e.color; } },
                    new StrSet() { public void set(String v) { e.color = v; } }, 1));
            }
        }
    }

    static void buildTimeChangerRows(List<Row> r, final ModuleConfigs.TimeChangerConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.intSlider("tc_time", "Time", 0, 24000, 12000,
            new IntGet() { public int get() { return c.time; } },
            new IntSet() { public void set(int v) { c.time = v; } }, 0));
        r.add(Row.selector("tc_sky", "Overworld Sky", new String[]{"DEFAULT", "NETHER", "END"}, "DEFAULT",
            new StrGet() { public String get() { return c.overworldSky; } },
            new StrSet() { public void set(String v) { c.overworldSky = v; } }, 0));
        r.add(Row.intSlider("tc_horizon", "Horizon Y Level", 0, 63, 63,
            new IntGet() { public int get() { return c.horizonYLevel; } },
            new IntSet() { public void set(int v) { c.horizonYLevel = v; } }, 0));
        r.add(Row.toggleSingle("Use Real Current Time", false,
            new BoolGet() { public boolean get() { return c.useRealCurrentTime; } },
            new BoolSet() { public void set(boolean v) { c.useRealCurrentTime = v; } }, 0));
        r.add(Row.keybind("tc_inc", "Increase Time Keybind",
            new StrGet() { public String get() { return c.increaseTimeKey; } },
            new StrSet() { public void set(String v) { c.increaseTimeKey = v; } }, 0));
        r.add(Row.keybind("tc_dec", "Decrease Time Keybind",
            new StrGet() { public String get() { return c.decreaseTimeKey; } },
            new StrSet() { public void set(String v) { c.decreaseTimeKey = v; } }, 0));
        r.add(Row.toggleSingleExp("Time Passage", false,
            new BoolGet() { public boolean get() { return c.timePassage; } },
            new BoolSet() { public void set(boolean v) { c.timePassage = v; } },
            false,
            new BoolGet() { public boolean get() { return c.timePassageExpanded; } },
            new BoolSet() { public void set(boolean v) { c.timePassageExpanded = v; } }, 0));
        if (c.timePassageExpanded) {
            r.add(Row.intSlider("tc_speed", "Speed", 0, 20, 1,
                new IntGet() { public int get() { return c.timePassageSpeed; } },
                new IntSet() { public void set(int v) { c.timePassageSpeed = v; } }, 1));
        }
    }

    static void buildTntCountdownRows(List<Row> r, final ModuleConfigs.TntCountdownConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.intSlider("tnt_adj", "Adjust Tnt Fuse Time", -40, 40, 0,
            new IntGet() { public int get() { return c.adjustFuseTime; } },
            new IntSet() { public void set(int v) { c.adjustFuseTime = v; } }, 0));
        r.add(Row.section("EXTRA RENDER OPTIONS", 0));
        r.add(Row.toggleSingle("Show Background", false,
            new BoolGet() { public boolean get() { return c.showBackground; } },
            new BoolSet() { public void set(boolean v) { c.showBackground = v; } }, 0));
        r.add(Row.textInput("tnt_pref", "Text Prefix", "",
            new StrGet() { public String get() { return c.textPrefix; } },
            new StrSet() { public void set(String v) { c.textPrefix = v; } }, 0));
        r.add(Row.toggleSingle("Text Shadow", false,
            new BoolGet() { public boolean get() { return c.textShadow; } },
            new BoolSet() { public void set(boolean v) { c.textShadow = v; } }, 0));
        r.add(Row.section("COLOR", 0));
        r.add(Row.toggleSingleExp("Static Color", false,
            new BoolGet() { public boolean get() { return c.staticColor; } },
            new BoolSet() { public void set(boolean v) { c.staticColor = v; } },
            false,
            new BoolGet() { public boolean get() { return c.staticColorExpanded; } },
            new BoolSet() { public void set(boolean v) { c.staticColorExpanded = v; } }, 0));
        if (c.staticColorExpanded) {
            r.add(Row.color("tnt_col", "Color", "#ff00ff00",
                new StrGet() { public String get() { return c.color; } },
                new StrSet() { public void set(String v) { c.color = v; } }, 1));
        }
        r.add(Row.color("tnt_prefCol", "Prefix Color", "#ffffffff",
            new StrGet() { public String get() { return c.prefixColor; } },
            new StrSet() { public void set(String v) { c.prefixColor = v; } }, 0));
    }

    static void buildShinyPotsRows(List<Row> r, final ModuleConfigs.ShinyPotsConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Show Potion Color", false, new BoolGet() { public boolean get() { return c.showPotionColor; } }, new BoolSet() { public void set(boolean v) { c.showPotionColor = v; } },
            "Render Glint Behind Potion", false, new BoolGet() { public boolean get() { return c.glintBehindPotion; } }, new BoolSet() { public void set(boolean v) { c.glintBehindPotion = v; } }, 0
        ));
        r.add(Row.toggleSingle("Render Glint Over Entire Slot", false,
            new BoolGet() { public boolean get() { return c.renderGlintOverEntireSlot; } },
            new BoolSet() { public void set(boolean v) { c.renderGlintOverEntireSlot = v; } }, 0));
    }

    static void buildBlockOutlineRows(List<Row> r, final ModuleConfigs.BlockOutlineConfig c) {
        r.add(Row.section("OUTLINE", 0));
        r.add(Row.toggleSingleExp("Block Outline", false,
            new BoolGet() { public boolean get() { return c.blockOutline; } },
            new BoolSet() { public void set(boolean v) { c.blockOutline = v; } },
            false,
            new BoolGet() { public boolean get() { return c.outlineExpanded; } },
            new BoolSet() { public void set(boolean v) { c.outlineExpanded = v; } }, 0));
        if (c.outlineExpanded) {
            r.add(Row.floatSlider("bo_w", "Block Outline Width", 0.5f, 10.0f, 2.0f,
                new FloatGet() { public float get() { return c.outlineWidth; } },
                new FloatSet() { public void set(float v) { c.outlineWidth = v; } }, 1));
            r.add(Row.selector("bo_mode", "Block Outline Mode", new String[]{"Static", "Rainbow", "Blend"}, "Static",
                new StrGet() { public String get() { return c.outlineMode; } },
                new StrSet() { public void set(String v) { c.outlineMode = v; } }, 1));
            r.add(Row.color("bo_col", "Block Outline Color", "#66000000",
                new StrGet() { public String get() { return c.outlineColor; } },
                new StrSet() { public void set(String v) { c.outlineColor = v; } }, 1));
            if ("Blend".equalsIgnoreCase(c.outlineMode)) {
                r.add(Row.color("bo_col2", "Block Outline Color End", "#66000000",
                    new StrGet() { public String get() { return c.outlineColorEnd; } },
                    new StrSet() { public void set(String v) { c.outlineColorEnd = v; } }, 1));
            }
            boolean showOutTrav = "Rainbow".equalsIgnoreCase(c.outlineMode) || "Blend".equalsIgnoreCase(c.outlineMode);
            if (showOutTrav) {
                r.add(Row.togglePairExp(
                    "Interpolate Alpha", false, new BoolGet() { public boolean get() { return c.outlineInterpolateAlpha; } }, new BoolSet() { public void set(boolean v) { c.outlineInterpolateAlpha = v; } },
                    false, null, null,
                    "Traversal", false, new BoolGet() { public boolean get() { return c.outlineTraversal; } }, new BoolSet() { public void set(boolean v) { c.outlineTraversal = v; } },
                    false, new BoolGet() { public boolean get() { return c.outlineTraversalExpanded; } }, new BoolSet() { public void set(boolean v) { c.outlineTraversalExpanded = v; } }, 1
                ));
                if (c.outlineTraversalExpanded) {
                    r.add(Row.intSlider("bo_tspd", "Traversal Speed", 1, 10, 3,
                        new IntGet() { public int get() { return c.outlineTraversalSpeed; } },
                        new IntSet() { public void set(int v) { c.outlineTraversalSpeed = v; } }, 2));
                }
            } else {
                r.add(Row.toggleSingle("Interpolate Alpha", false,
                    new BoolGet() { public boolean get() { return c.outlineInterpolateAlpha; } },
                    new BoolSet() { public void set(boolean v) { c.outlineInterpolateAlpha = v; } }, 1));
            }
        }
        r.add(Row.section("OVERLAY", 0));
        r.add(Row.toggleSingleExp("Block Overlay", false,
            new BoolGet() { public boolean get() { return c.blockOverlay; } },
            new BoolSet() { public void set(boolean v) { c.blockOverlay = v; } },
            false,
            new BoolGet() { public boolean get() { return c.overlayExpanded; } },
            new BoolSet() { public void set(boolean v) { c.overlayExpanded = v; } }, 0));
        if (c.overlayExpanded) {
            r.add(Row.selector("bov_mode", "Block Overlay Mode", new String[]{"Static", "Rainbow", "Blend", "Inverted", "Darken"}, "Static",
                new StrGet() { public String get() { return c.overlayMode; } },
                new StrSet() { public void set(String v) { c.overlayMode = v; } }, 1));
            boolean isSpecial = "Inverted".equalsIgnoreCase(c.overlayMode) || "Darken".equalsIgnoreCase(c.overlayMode);
            if (!isSpecial) {
                r.add(Row.color("bov_col", "Block Overlay Color", "#1a000000",
                    new StrGet() { public String get() { return c.overlayColor; } },
                    new StrSet() { public void set(String v) { c.overlayColor = v; } }, 1));
                if ("Blend".equalsIgnoreCase(c.overlayMode)) {
                    r.add(Row.color("bov_col2", "Block Overlay Color End", "#1a000000",
                        new StrGet() { public String get() { return c.overlayColorEnd; } },
                        new StrSet() { public void set(String v) { c.overlayColorEnd = v; } }, 1));
                }
                boolean showOvTrav = "Rainbow".equalsIgnoreCase(c.overlayMode) || "Blend".equalsIgnoreCase(c.overlayMode);
                if (showOvTrav && "Blend".equalsIgnoreCase(c.overlayMode)) {
                    r.add(Row.togglePairExp(
                        "Interpolate Alpha", false, new BoolGet() { public boolean get() { return c.overlayInterpolateAlpha; } }, new BoolSet() { public void set(boolean v) { c.overlayInterpolateAlpha = v; } },
                        false, null, null,
                        "Traversal", false, new BoolGet() { public boolean get() { return c.overlayTraversal; } }, new BoolSet() { public void set(boolean v) { c.overlayTraversal = v; } },
                        false, new BoolGet() { public boolean get() { return c.overlayTraversalExpanded; } }, new BoolSet() { public void set(boolean v) { c.overlayTraversalExpanded = v; } }, 1
                    ));
                    if (c.overlayTraversalExpanded) {
                        r.add(Row.intSlider("bov_tspd", "Traversal Speed", 1, 10, 3,
                            new IntGet() { public int get() { return c.overlayTraversalSpeed; } },
                            new IntSet() { public void set(int v) { c.overlayTraversalSpeed = v; } }, 2));
                    }
                } else if (showOvTrav) {
                    r.add(Row.toggleSingleExp("Traversal", false,
                        new BoolGet() { public boolean get() { return c.overlayTraversal; } },
                        new BoolSet() { public void set(boolean v) { c.overlayTraversal = v; } },
                        false,
                        new BoolGet() { public boolean get() { return c.overlayTraversalExpanded; } },
                        new BoolSet() { public void set(boolean v) { c.overlayTraversalExpanded = v; } }, 1));
                    if (c.overlayTraversalExpanded) {
                        r.add(Row.intSlider("bov_tspd", "Traversal Speed", 1, 10, 3,
                            new IntGet() { public int get() { return c.overlayTraversalSpeed; } },
                            new IntSet() { public void set(int v) { c.overlayTraversalSpeed = v; } }, 2));
                    }
                }
            }
        }
        r.add(Row.section("EXTRA RENDER OPTIONS", 0));
        r.add(Row.togglePair(
            "Side", false, new BoolGet() { public boolean get() { return c.side; } }, new BoolSet() { public void set(boolean v) { c.side = v; } },
            "Show Hidden Foliage", false, new BoolGet() { public boolean get() { return c.showHiddenFoliage; } }, new BoolSet() { public void set(boolean v) { c.showHiddenFoliage = v; } }, 0
        ));
    }

    static void buildFreelookRows(List<Row> r, final ModuleConfigs.FreelookConfig c) {
        r.add(Row.selector("fl_mode", "List Mode", new String[]{"THIRD", "FORWARD", "FIRST"}, "THIRD",
            new StrGet() { public String get() { return c.listMode; } },
            new StrSet() { public void set(String v) { c.listMode = v; } }, 0));
        r.add(Row.togglePair(
            "Invert Pitch (Up and Down)", false, new BoolGet() { public boolean get() { return c.invertPitch; } }, new BoolSet() { public void set(boolean v) { c.invertPitch = v; } },
            "Invert Yaw (Left and Right)", false, new BoolGet() { public boolean get() { return c.invertYaw; } }, new BoolSet() { public void set(boolean v) { c.invertYaw = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Toggle Freelook", false, new BoolGet() { public boolean get() { return c.toggleFreelook; } }, new BoolSet() { public void set(boolean v) { c.toggleFreelook = v; } },
            "Smooth Camera Movement", false, new BoolGet() { public boolean get() { return c.smoothCameraMovement; } }, new BoolSet() { public void set(boolean v) { c.smoothCameraMovement = v; } }, 0
        ));
        r.add(Row.keybind("fl_key", "Freelook",
            new StrGet() { public String get() { return c.freelookKey; } },
            new StrSet() { public void set(String v) { c.freelookKey = v; } }, 0));
    }

    static void buildMenuBlurRows(List<Row> r, final ModuleConfigs.MenuBlurConfig c) {
        r.add(Row.intSlider("mb_str", "Blur Strength", 1, 10, 4,
            new IntGet() { public int get() { return c.blurStrength; } },
            new IntSet() { public void set(int v) { c.blurStrength = v; } }, 0));
        r.add(Row.toggleSingle("Show Com UI Blur", false,
            new BoolGet() { public boolean get() { return c.showComUiBlur; } },
            new BoolSet() { public void set(boolean v) { c.showComUiBlur = v; } }, 0));
        r.add(Row.color("mb_comBg", "Com UI Background Color", "#00000000",
            new StrGet() { public String get() { return c.comUiBgColor; } },
            new StrSet() { public void set(String v) { c.comUiBgColor = v; } }, 0));
        r.add(Row.toggleSingle("Show Inventory Blur", false,
            new BoolGet() { public boolean get() { return c.showInventoryBlur; } },
            new BoolSet() { public void set(boolean v) { c.showInventoryBlur = v; } }, 0));
        r.add(Row.color("mb_invBg", "Inventory Background Color", "#6f000000",
            new StrGet() { public String get() { return c.inventoryBgColor; } },
            new StrSet() { public void set(String v) { c.inventoryBgColor = v; } }, 0));
        r.add(Row.toggleSingle("Show Pause Screen Blur", false,
            new BoolGet() { public boolean get() { return c.showPauseScreenBlur; } },
            new BoolSet() { public void set(boolean v) { c.showPauseScreenBlur = v; } }, 0));
        r.add(Row.color("mb_psBg", "Pause Screen Background Color", "#6f000000",
            new StrGet() { public String get() { return c.pauseScreenBgColor; } },
            new StrSet() { public void set(String v) { c.pauseScreenBgColor = v; } }, 0));
    }

    static void buildHitboxRows(List<Row> r, final ModuleConfigs.HitboxConfig c) {
        r.add(Row.selector("hb_pat", "Line Pattern", new String[]{"SOLID", "DASHED", "DOTTED"}, "SOLID",
            new StrGet() { public String get() { return c.linePattern; } },
            new StrSet() { public void set(String v) { c.linePattern = v; } }, 0));
        r.add(Row.toggleSingleExp("Max Showable Distance", false,
            new BoolGet() { public boolean get() { return c.maxDistanceEnabled; } },
            new BoolSet() { public void set(boolean v) { c.maxDistanceEnabled = v; } },
            false,
            new BoolGet() { public boolean get() { return c.maxDistanceExpanded; } },
            new BoolSet() { public void set(boolean v) { c.maxDistanceExpanded = v; } }, 0));
        if (c.maxDistanceExpanded) {
            r.add(Row.intSlider("hb_dist", "Distance", 8, 128, 64,
                new IntGet() { public int get() { return c.maxDistance; } },
                new IntSet() { public void set(int v) { c.maxDistance = v; } }, 1));
        }
        appendHitboxCat(r, "hb_pl", "Players", c.players, true);
        appendHitboxCat(r, "hb_it", "Items", c.items, false);
        appendHitboxCat(r, "hb_xp", "Exp Orbs", c.expOrbs, false);
        appendHitboxCat(r, "hb_if", "Item Frames", c.itemFrames, false);
        appendHitboxCat(r, "hb_fw", "Fireworks", c.fireworks, false);
        appendHitboxCat(r, "hb_ws", "Wither Skulls", c.witherSkulls, false);
        appendHitboxCat(r, "hb_sb", "Snowballs", c.snowballs, false);
        appendHitboxCat(r, "hb_fb", "Fireballs", c.fireballs, false);
        appendHitboxCat(r, "hb_ar", "Arrows", c.arrows, false);
        appendHitboxCat(r, "hb_pr", "Projectiles", c.projectiles, false);
        appendHitboxCat(r, "hb_mn", "Monsters", c.monsters, true);
        appendHitboxCat(r, "hb_ps", "Passive", c.passive, true);
        appendHitboxCat(r, "hb_ot", "Other Entities", c.other, false);
    }

    static void appendHitboxCat(List<Row> r, String p, String label, final ModuleConfigs.HitboxEntry e, boolean living) {
        r.add(Row.toggleSingleExp(label, false,
            new BoolGet() { public boolean get() { return e.enabled; } },
            new BoolSet() { public void set(boolean v) { e.enabled = v; } },
            false,
            new BoolGet() { public boolean get() { return e.expanded; } },
            new BoolSet() { public void set(boolean v) { e.expanded = v; } }, 0));
        if (!e.expanded) return;
        r.add(Row.floatSlider(p + "_w", "Line Width", 0.5f, 6.0f, 1.0f,
            new FloatGet() { public float get() { return e.lineWidth; } },
            new FloatSet() { public void set(float v) { e.lineWidth = v; } }, 1));
        r.add(Row.color(p + "_col", "Line Color", "#ffffffff",
            new StrGet() { public String get() { return e.lineColor; } },
            new StrSet() { public void set(String v) { e.lineColor = v; } }, 1));
        if (living) {
            r.add(Row.togglePairExp(
                "Show Hittable Color", false, new BoolGet() { public boolean get() { return e.showHittableColor; } }, new BoolSet() { public void set(boolean v) { e.showHittableColor = v; } },
                false, new BoolGet() { public boolean get() { return e.hittableExpanded; } }, new BoolSet() { public void set(boolean v) { e.hittableExpanded = v; } },
                "Only Show When Hittable", false, new BoolGet() { public boolean get() { return e.onlyShowWhenHittable; } }, new BoolSet() { public void set(boolean v) { e.onlyShowWhenHittable = v; } },
                false, null, null, 1
            ));
            if (e.hittableExpanded) {
                r.add(Row.color(p + "_hcol", "Hittable Color", "#ff00ff00",
                    new StrGet() { public String get() { return e.hittableColor; } },
                    new StrSet() { public void set(String v) { e.hittableColor = v; } }, 2));
            }
            r.add(Row.togglePairExp(
                "Show Damaged Color", false, new BoolGet() { public boolean get() { return e.showDamagedColor; } }, new BoolSet() { public void set(boolean v) { e.showDamagedColor = v; } },
                false, new BoolGet() { public boolean get() { return e.damagedExpanded; } }, new BoolSet() { public void set(boolean v) { e.damagedExpanded = v; } },
                "Show Look Vector", false, new BoolGet() { public boolean get() { return e.showLookVector; } }, new BoolSet() { public void set(boolean v) { e.showLookVector = v; } },
                false, null, null, 1
            ));
            if (e.damagedExpanded) {
                r.add(Row.color(p + "_dcol", "Damaged Color", "#ffff0000",
                    new StrGet() { public String get() { return e.damagedColor; } },
                    new StrSet() { public void set(String v) { e.damagedColor = v; } }, 2));
            }
        } else {
            r.add(Row.toggleSingle("Show Look Vector", false,
                new BoolGet() { public boolean get() { return e.showLookVector; } },
                new BoolSet() { public void set(boolean v) { e.showLookVector = v; } }, 1));
        }
    }

    static void buildFullbrightRows(List<Row> r, final ModuleConfigs.FullbrightConfig c) {
        r.add(Row.section("PERFORMANCE", 0));
        r.add(Row.keybind("fb_key", "Full Bright Toggle",
            new StrGet() { public String get() { return c.toggleKey; } },
            new StrSet() { public void set(String v) { c.toggleKey = v; } }, 0));
        r.add(Row.section("BRIGHTNESS BOOST (1.0 = VANILLA BRIGHT, 10.0 = 10X BRIGHT)", 0));
        r.add(Row.floatSlider("fb_boost", "Boost Factor", 1.0f, 10.0f, 10.0f,
            new FloatGet() { public float get() { return c.boostFactor; } },
            new FloatSet() { public void set(float v) { c.boostFactor = v; } }, 0));
        r.add(Row.section("SERVERS", 0));
        r.add(Row.toggleSingle("Auto-Disable on Servers", false,
            new BoolGet() { public boolean get() { return c.autoDisableOnServers; } },
            new BoolSet() { public void set(boolean v) { c.autoDisableOnServers = v; } }, 0));
    }

    static void buildWeatherChangerRows(List<Row> r, final ModuleConfigs.WeatherChangerConfig c) {
        r.add(Row.selector("wc_mode", "Weather Mode", new String[]{"Clear", "Rain", "Snow", "Natural"}, "Clear",
            new StrGet() { public String get() { return c.weatherMode; } },
            new StrSet() { public void set(String v) { c.weatherMode = v; } }, 0));
        if (!"Clear".equalsIgnoreCase(c.weatherMode)) {
            r.add(Row.floatSlider("wc_str", "Rain/Snow Strength", 0.0f, 2.0f, 1.0f,
                new FloatGet() { public float get() { return c.rainSnowStrength; } },
                new FloatSet() { public void set(float v) { c.rainSnowStrength = v; } }, 0));
            r.add(Row.color("wc_col", "Rain/Snow Color", "#ffffffff",
                new StrGet() { public String get() { return c.rainSnowColor; } },
                new StrSet() { public void set(String v) { c.rainSnowColor = v; } }, 0));
        }
        r.add(Row.toggleSingleExp("Thunder", false,
            new BoolGet() { public boolean get() { return c.thunder; } },
            new BoolSet() { public void set(boolean v) { c.thunder = v; } },
            false,
            new BoolGet() { public boolean get() { return c.thunderExpanded; } },
            new BoolSet() { public void set(boolean v) { c.thunderExpanded = v; } }, 0));
        if (c.thunderExpanded) {
            r.add(Row.toggleSingle("Play Thunder Sounds", false,
                new BoolGet() { public boolean get() { return c.playThunderSounds; } },
                new BoolSet() { public void set(boolean v) { c.playThunderSounds = v; } }, 1));
            r.add(Row.floatSlider("wc_lfreq", "Lightning Frequency", 0.1f, 5.0f, 1.0f,
                new FloatGet() { public float get() { return c.lightningFrequency; } },
                new FloatSet() { public void set(float v) { c.lightningFrequency = v; } }, 1));
            r.add(Row.floatSlider("wc_lrad", "Lightning Radius", 16.0f, 256.0f, 128.0f,
                new FloatGet() { public float get() { return c.lightningRadius; } },
                new FloatSet() { public void set(float v) { c.lightningRadius = v; } }, 1));
            r.add(Row.floatSlider("wc_ly", "Lightning Y Offset", -64.0f, 64.0f, 0.0f,
                new FloatGet() { public float get() { return c.lightningYOffset; } },
                new FloatSet() { public void set(float v) { c.lightningYOffset = v; } }, 1));
        }
    }

    static void buildChunkBordersRows(List<Row> r, final ModuleConfigs.ChunkBordersConfig c) {
        r.add(Row.keybind("cb_key", "Toggle Chunk Borders",
            new StrGet() { public String get() { return c.toggleKey; } },
            new StrSet() { public void set(String v) { c.toggleKey = v; } }, 0));
        r.add(Row.togglePairExp(
            "Grid", false, new BoolGet() { public boolean get() { return c.grid; } }, new BoolSet() { public void set(boolean v) { c.grid = v; } },
            false, new BoolGet() { public boolean get() { return c.gridExpanded; } }, new BoolSet() { public void set(boolean v) { c.gridExpanded = v; } },
            "Inner Corners", false, new BoolGet() { public boolean get() { return c.innerCorners; } }, new BoolSet() { public void set(boolean v) { c.innerCorners = v; } },
            false, new BoolGet() { public boolean get() { return c.innerExpanded; } }, new BoolSet() { public void set(boolean v) { c.innerExpanded = v; } }, 0
        ));
        if (c.gridExpanded) {
            r.add(Row.intSlider("cb_gsz", "Grid Size", 1, 8, 1,
                new IntGet() { public int get() { return c.gridSize; } },
                new IntSet() { public void set(int v) { c.gridSize = v; } }, 1));
            r.add(Row.intSlider("cb_gth", "Line Thickness", 1, 5, 1,
                new IntGet() { public int get() { return c.gridThickness; } },
                new IntSet() { public void set(int v) { c.gridThickness = v; } }, 1));
            r.add(Row.color("cb_gcol", "Grid Color", "#ffffff00",
                new StrGet() { public String get() { return c.gridColor; } },
                new StrSet() { public void set(String v) { c.gridColor = v; } }, 1));
        }
        if (c.innerExpanded) {
            r.add(Row.intSlider("cb_ith", "Line Thickness", 1, 5, 1,
                new IntGet() { public int get() { return c.innerThickness; } },
                new IntSet() { public void set(int v) { c.innerThickness = v; } }, 1));
            r.add(Row.color("cb_icol", "Inner Chunk Corner Color", "#ff0000ff",
                new StrGet() { public String get() { return c.innerColor; } },
                new StrSet() { public void set(String v) { c.innerColor = v; } }, 1));
        }
        r.add(Row.toggleSingleExp("Outer Corners", false,
            new BoolGet() { public boolean get() { return c.outerCorners; } },
            new BoolSet() { public void set(boolean v) { c.outerCorners = v; } },
            false,
            new BoolGet() { public boolean get() { return c.outerExpanded; } },
            new BoolSet() { public void set(boolean v) { c.outerExpanded = v; } }, 0));
        if (c.outerExpanded) {
            r.add(Row.intSlider("cb_oth", "Line Thickness", 1, 5, 1,
                new IntGet() { public int get() { return c.outerThickness; } },
                new IntSet() { public void set(int v) { c.outerThickness = v; } }, 1));
            r.add(Row.color("cb_ocol", "Outer Chunk Corner Color", "#ffff0000",
                new StrGet() { public String get() { return c.outerColor; } },
                new StrSet() { public void set(String v) { c.outerColor = v; } }, 1));
        }
    }

    static void buildHurtCamRows(List<Row> r, final ModuleConfigs.HurtCamConfig c) {
        r.add(Row.toggleSingle("Disable Hurt Shake", false,
            new BoolGet() { public boolean get() { return c.disableHurtShake; } },
            new BoolSet() { public void set(boolean v) { c.disableHurtShake = v; } }, 0));
    }

    static void buildDamageTintRows(List<Row> r, final ModuleConfigs.DamageTintConfig c) {
        r.add(Row.color("dt_col", "Tint Color", "#ffff0000",
            new StrGet() { public String get() { return c.tintColor; } },
            new StrSet() { public void set(String v) { c.tintColor = v; } }, 0));
        r.add(Row.floatSlider("dt_int", "Intensity", 0.0f, 1.0f, 1.0f,
            new FloatGet() { public float get() { return c.intensity; } },
            new FloatSet() { public void set(float v) { c.intensity = v; } }, 0));
        r.add(Row.intSlider("dt_hp", "Show Below % Health", 0, 100, 100,
            new IntGet() { public int get() { return c.showBelowHealthPct; } },
            new IntSet() { public void set(int v) { c.showBelowHealthPct = v; } }, 0));
    }

    static void buildCrosshairRows(List<Row> r, final ModuleConfigs.CrosshairConfig c) {
        r.add(Row.togglePairExp(
            "Normal Crosshair", false, new BoolGet() { public boolean get() { return c.normalEnabled; } }, new BoolSet() { public void set(boolean v) { c.normalEnabled = v; } },
            true, new BoolGet() { public boolean get() { return c.normalExpanded; } }, new BoolSet() { public void set(boolean v) { c.normalExpanded = v; } },
            "Custom Friendly Crosshair", false, new BoolGet() { public boolean get() { return c.friendlyEnabled; } }, new BoolSet() { public void set(boolean v) { c.friendlyEnabled = v; } },
            true, new BoolGet() { public boolean get() { return c.friendlyExpanded; } }, new BoolSet() { public void set(boolean v) { c.friendlyExpanded = v; } }, 0
        ));
        if (c.normalExpanded) {
            appendCrosshairStyleRows(r, "ch_n", c.normal, 1);
        }
        if (c.friendlyExpanded) {
            appendCrosshairStyleRows(r, "ch_f", c.friendly, 1);
        }
        r.add(Row.togglePairExp(
            "Custom Enemy Crosshair", false, new BoolGet() { public boolean get() { return c.enemyEnabled; } }, new BoolSet() { public void set(boolean v) { c.enemyEnabled = v; } },
            true, new BoolGet() { public boolean get() { return c.enemyExpanded; } }, new BoolSet() { public void set(boolean v) { c.enemyExpanded = v; } },
            "Show Crosshair In Third Person", false, new BoolGet() { public boolean get() { return c.showInThirdPerson; } }, new BoolSet() { public void set(boolean v) { c.showInThirdPerson = v; } },
            false, null, null, 0
        ));
        if (c.enemyExpanded) {
            appendCrosshairStyleRows(r, "ch_e", c.enemy, 1);
        }
    }

    static void appendCrosshairStyleRows(List<Row> r, String p, final ModuleConfigs.CrosshairStyle s, int indent) {
        r.add(Row.section("PREVIEW", indent));
        r.add(Row.crosshair(RowType.CROSSHAIR_PREVIEW, s, indent));
        r.add(Row.section("GENERAL", indent));
        r.add(Row.crosshair(RowType.CROSSHAIR_TABS, s, indent));
        if (s.tab == 1) {
            r.add(Row.crosshair(RowType.CROSSHAIR_PRESETS, s, indent));
        } else if (s.tab == 2) {
            r.add(Row.crosshair(RowType.CROSSHAIR_GRID, s, indent));
        } else {
            r.add(Row.selector(p + "_shape", "Shape", CrosshairRenderer.SHAPES, "Cross",
                new StrGet() { public String get() { return s.shape; } }, new StrSet() { public void set(String v) { s.shape = v; } }, indent));
            r.add(Row.intSlider(p + "_gap", "Gap", 0, 10, 0, new IntGet() { public int get() { return s.gap; } }, new IntSet() { public void set(int v) { s.gap = v; } }, indent));
            r.add(Row.intSlider(p + "_th", "Thickness", 1, 5, 1, new IntGet() { public int get() { return s.thickness; } }, new IntSet() { public void set(int v) { s.thickness = v; } }, indent));
            r.add(Row.intSlider(p + "_w", "Width", 1, 16, 4, new IntGet() { public int get() { return s.width; } }, new IntSet() { public void set(int v) { s.width = v; } }, indent));
            r.add(Row.intSlider(p + "_h", "Height", 1, 16, 4, new IntGet() { public int get() { return s.height; } }, new IntSet() { public void set(int v) { s.height = v; } }, indent));
            r.add(Row.toggleSingleExp("Crosshair Dot", false, new BoolGet() { public boolean get() { return s.crosshairDot; } }, new BoolSet() { public void set(boolean v) { s.crosshairDot = v; } },
                false, new BoolGet() { public boolean get() { return s.dotExpanded; } }, new BoolSet() { public void set(boolean v) { s.dotExpanded = v; } }, indent));
            if (s.dotExpanded) {
                r.add(Row.intSlider(p + "_dotSz", "Dot Size", 1, 4, 1, new IntGet() { public int get() { return s.dotSize; } }, new IntSet() { public void set(int v) { s.dotSize = v; } }, indent + 1));
                r.add(Row.color(p + "_dotCol", "Dot Color", "#ffffffff", new StrGet() { public String get() { return s.dotColor; } }, new StrSet() { public void set(String v) { s.dotColor = v; } }, indent + 1));
            }
        }
        r.add(Row.color(p + "_col", "Crosshair Color", "#ffffffff", new StrGet() { public String get() { return s.color; } }, new StrSet() { public void set(String v) { s.color = v; } }, indent));
        r.add(Row.toggleSingleExp("Outline", false, new BoolGet() { public boolean get() { return s.outline; } }, new BoolSet() { public void set(boolean v) { s.outline = v; } },
            false, new BoolGet() { public boolean get() { return s.outlineExpanded; } }, new BoolSet() { public void set(boolean v) { s.outlineExpanded = v; } }, indent));
        if (s.outlineExpanded) {
            r.add(Row.intSlider(p + "_oTh", "Outline Thickness", 1, 3, 1, new IntGet() { public int get() { return s.outlineThickness; } }, new IntSet() { public void set(int v) { s.outlineThickness = v; } }, indent + 1));
            r.add(Row.color(p + "_oCol", "Outline Color", "#ff000000", new StrGet() { public String get() { return s.outlineColor; } }, new StrSet() { public void set(String v) { s.outlineColor = v; } }, indent + 1));
        }
        r.add(Row.section("EXTRA RENDER OPTIONS", indent));
        r.add(Row.togglePair("Vanilla Blending", false, new BoolGet() { public boolean get() { return s.vanillaBlending; } }, new BoolSet() { public void set(boolean v) { s.vanillaBlending = v; } },
            "Health Color Shift", false, new BoolGet() { public boolean get() { return s.healthColorShift; } }, new BoolSet() { public void set(boolean v) { s.healthColorShift = v; } }, indent));
        r.add(Row.togglePair("Dynamic Bow", false, new BoolGet() { public boolean get() { return s.dynamicBow; } }, new BoolSet() { public void set(boolean v) { s.dynamicBow = v; } },
            "Dynamic Attack", false, new BoolGet() { public boolean get() { return s.dynamicAttack; } }, new BoolSet() { public void set(boolean v) { s.dynamicAttack = v; } }, indent));
        r.add(Row.togglePair("Visible in Spectator", false, new BoolGet() { public boolean get() { return s.visibleInSpectator; } }, new BoolSet() { public void set(boolean v) { s.visibleInSpectator = v; } },
            "Use Custom Scale", false, new BoolGet() { public boolean get() { return s.useCustomScale; } }, new BoolSet() { public void set(boolean v) { s.useCustomScale = v; } }, indent));
        if (s.useCustomScale) {
            r.add(Row.floatSlider(p + "_cSc", "Custom Scale", 0.5f, 3.0f, 1.0f, new FloatGet() { public float get() { return s.customScale; } }, new FloatSet() { public void set(float v) { s.customScale = v; } }, indent + 1));
        }
    }
}