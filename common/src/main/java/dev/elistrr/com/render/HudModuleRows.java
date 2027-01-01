package dev.elistrr.com.render;

import dev.elistrr.com.config.ModuleConfigs;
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

final class HudModuleRows {
    private HudModuleRows() {
    }

    static void buildFpsRows(List<Row> r, final ModuleConfigs.FpsConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("fps_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("fps", v); } },
            0
        ));
        r.add(Row.togglePair(
            "Show FPS Text", false, new BoolGet() { public boolean get() { return c.showFpsText; } }, new BoolSet() { public void set(boolean v) { c.showFpsText = v; } },
            "Reverse Order", false, new BoolGet() { public boolean get() { return c.reverseOrder; } }, new BoolSet() { public void set(boolean v) { c.reverseOrder = v; } },
            0
        ));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Background", false, new BoolGet() { public boolean get() { return st.showBackground; } }, new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return st.bgExpanded; } }, new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } },
            0
        ));
        if (st.bgExpanded) {
            appendBackgroundRows(r, "fps", st, 1);
        }
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("fps_textCol", "Text Color", "#ffffffff",
            new StrGet() { public String get() { return st.textColor; } },
            new StrSet() { public void set(String v) { st.textColor = v; } },
            0
        ));
    }

    static void buildCpsRows(List<Row> r, final ModuleConfigs.CpsConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("cps_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("cps", v); } },
            0
        ));
        r.add(Row.section("SETTINGS", 0));
        r.add(Row.togglePairExp(
            "Right Click CPS", false, new BoolGet() { public boolean get() { return c.rightClickCps; } }, new BoolSet() { public void set(boolean v) { c.rightClickCps = v; } },
            false, new BoolGet() { public boolean get() { return c.rightClickExpanded; } }, new BoolSet() { public void set(boolean v) { c.rightClickExpanded = v; } },
            "Show CPS Text", false, new BoolGet() { public boolean get() { return c.showCpsText; } }, new BoolSet() { public void set(boolean v) { c.showCpsText = v; } },
            false, null, null,
            0
        ));
        if (c.rightClickExpanded) {
            r.add(Row.color("cps_lineCol", "Line Color", "#ffffffff",
                new StrGet() { public String get() { return c.lineColor; } },
                new StrSet() { public void set(String v) { c.lineColor = v; } },
                1
            ));
        }
        r.add(Row.togglePair(
            "Reverse Text", false, new BoolGet() { public boolean get() { return c.reverseText; } }, new BoolSet() { public void set(boolean v) { c.reverseText = v; } },
            "Ignore Cancelled Clicks", false, new BoolGet() { public boolean get() { return c.ignoreCancelledClicks; } }, new BoolSet() { public void set(boolean v) { c.ignoreCancelledClicks = v; } },
            0
        ));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Brackets", false, new BoolGet() { public boolean get() { return st.showBrackets; } }, new BoolSet() { public void set(boolean v) { st.showBrackets = v; } },
            false, new BoolGet() { public boolean get() { return st.bracketsExpanded; } }, new BoolSet() { public void set(boolean v) { st.bracketsExpanded = v; } },
            0
        ));
        if (st.bracketsExpanded) {
            r.add(Row.color("cps_bracketCol", "Bracket Color", "#ffffffff",
                new StrGet() { public String get() { return st.bracketColor; } },
                new StrSet() { public void set(String v) { st.bracketColor = v; } },
                1
            ));
        }
        r.add(Row.toggleSingleExp("Show Background", false,
            new BoolGet() { public boolean get() { return st.showBackground; } },
            new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return st.bgExpanded; } },
            new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } },
            0
        ));
        if (st.bgExpanded) {
            appendBackgroundRows(r, "cps", st, 1);
        }
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("cps_textCol", "Text Color", "#ffffffff",
            new StrGet() { public String get() { return st.textColor; } },
            new StrSet() { public void set(String v) { st.textColor = v; } },
            0
        ));
    }

    static void buildPotionEffectsRows(List<Row> r, final ModuleConfigs.PotionEffectsConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.selector("pe_mode", "Mode", new String[]{"Normal", "Minimal", "Vanilla"}, "Normal",
            new StrGet() { public String get() { return c.mode; } },
            new StrSet() { public void set(String v) { c.mode = v; } },
            0
        ));
        if ("Normal".equalsIgnoreCase(c.mode)) {
            r.add(Row.togglePair(
                "Show Effect Name", false, new BoolGet() { public boolean get() { return c.showEffectName; } }, new BoolSet() { public void set(boolean v) { c.showEffectName = v; } },
                "Show Effect Duration", false, new BoolGet() { public boolean get() { return c.showEffectDuration; } }, new BoolSet() { public void set(boolean v) { c.showEffectDuration = v; } },
                0
            ));
            r.add(Row.togglePair(
                "Show Effect Amplifier", false, new BoolGet() { public boolean get() { return c.showEffectAmplifier; } }, new BoolSet() { public void set(boolean v) { c.showEffectAmplifier = v; } },
                "Formatted Durations", false, new BoolGet() { public boolean get() { return c.formattedDurations; } }, new BoolSet() { public void set(boolean v) { c.formattedDurations = v; } },
                0
            ));
            r.add(Row.togglePair(
                "Uppercase Potion Names", false, new BoolGet() { public boolean get() { return c.uppercaseNames; } }, new BoolSet() { public void set(boolean v) { c.uppercaseNames = v; } },
                "Reversed Text", false, new BoolGet() { public boolean get() { return c.reversedText; } }, new BoolSet() { public void set(boolean v) { c.reversedText = v; } },
                0
            ));
            r.add(Row.togglePairExp(
                "Show While Typing", false, new BoolGet() { public boolean get() { return c.showWhileTyping; } }, new BoolSet() { public void set(boolean v) { c.showWhileTyping = v; } },
                false, null, null,
                "Blink", false, new BoolGet() { public boolean get() { return c.blink; } }, new BoolSet() { public void set(boolean v) { c.blink = v; } },
                false, new BoolGet() { public boolean get() { return c.blinkExpanded; } }, new BoolSet() { public void set(boolean v) { c.blinkExpanded = v; } },
                0
            ));
        } else if ("Minimal".equalsIgnoreCase(c.mode)) {
            r.add(Row.toggleSingle("Horizontal", false, new BoolGet() { public boolean get() { return c.horizontal; } }, new BoolSet() { public void set(boolean v) { c.horizontal = v; } }, 0));
            r.add(Row.intSlider("pe_tpl", "Tiles Per Line", 1, 10, 4, new IntGet() { public int get() { return c.tilesPerLine; } }, new IntSet() { public void set(int v) { c.tilesPerLine = v; } }, 0));
            r.add(Row.togglePair(
                "Show Effect Duration", false, new BoolGet() { public boolean get() { return c.showEffectDuration; } }, new BoolSet() { public void set(boolean v) { c.showEffectDuration = v; } },
                "Formatted Durations", false, new BoolGet() { public boolean get() { return c.formattedDurations; } }, new BoolSet() { public void set(boolean v) { c.formattedDurations = v; } },
                0
            ));
            r.add(Row.togglePairExp(
                "Show While Typing", false, new BoolGet() { public boolean get() { return c.showWhileTyping; } }, new BoolSet() { public void set(boolean v) { c.showWhileTyping = v; } },
                false, null, null,
                "Blink", false, new BoolGet() { public boolean get() { return c.blink; } }, new BoolSet() { public void set(boolean v) { c.blink = v; } },
                false, new BoolGet() { public boolean get() { return c.blinkExpanded; } }, new BoolSet() { public void set(boolean v) { c.blinkExpanded = v; } },
                0
            ));
        } else {
            r.add(Row.togglePair(
                "Group Good and Bad Effects", false, new BoolGet() { public boolean get() { return c.groupGoodAndBad; } }, new BoolSet() { public void set(boolean v) { c.groupGoodAndBad = v; } },
                "Horizontal", false, new BoolGet() { public boolean get() { return c.horizontal; } }, new BoolSet() { public void set(boolean v) { c.horizontal = v; } },
                0
            ));
            r.add(Row.intSlider("pe_tpl", "Tiles Per Line", 1, 10, 10, new IntGet() { public int get() { return c.tilesPerLine; } }, new IntSet() { public void set(int v) { c.tilesPerLine = v; } }, 0));
            r.add(Row.toggleSingle("Use Vanilla Spacing", false, new BoolGet() { public boolean get() { return c.useVanillaSpacing; } }, new BoolSet() { public void set(boolean v) { c.useVanillaSpacing = v; } }, 0));
            r.add(Row.togglePair(
                "Show Effect Duration", false, new BoolGet() { public boolean get() { return c.showEffectDuration; } }, new BoolSet() { public void set(boolean v) { c.showEffectDuration = v; } },
                "Show Effect Amplifier", false, new BoolGet() { public boolean get() { return c.showEffectAmplifier; } }, new BoolSet() { public void set(boolean v) { c.showEffectAmplifier = v; } },
                0
            ));
            r.add(Row.togglePairExp(
                "Show While Typing", false, new BoolGet() { public boolean get() { return c.showWhileTyping; } }, new BoolSet() { public void set(boolean v) { c.showWhileTyping = v; } },
                false, null, null,
                "Blink", false, new BoolGet() { public boolean get() { return c.blink; } }, new BoolSet() { public void set(boolean v) { c.blink = v; } },
                false, new BoolGet() { public boolean get() { return c.blinkExpanded; } }, new BoolSet() { public void set(boolean v) { c.blinkExpanded = v; } },
                0
            ));
        }
        if (c.blinkExpanded) {
            r.add(Row.intSlider("pe_blinkDur", "Blink Duration (s)", 1, 30, 10, new IntGet() { public int get() { return c.blinkDuration; } }, new IntSet() { public void set(int v) { c.blinkDuration = v; } }, 1));
        }
        r.add(Row.toggleSingle("Show In Inventory", false, new BoolGet() { public boolean get() { return c.showInInventory; } }, new BoolSet() { public void set(boolean v) { c.showInInventory = v; } }, 0));
        r.add(Row.toggleSingle("Hide Potion Status", false, new BoolGet() { public boolean get() { return c.hidePotionStatus; } }, new BoolSet() { public void set(boolean v) { c.hidePotionStatus = v; } }, 0));
        r.add(Row.toggleSingleExp("Effect Duration Bars", false, new BoolGet() { public boolean get() { return c.durationBars; } }, new BoolSet() { public void set(boolean v) { c.durationBars = v; } }, false, new BoolGet() { public boolean get() { return c.durationBarsExpanded; } }, new BoolSet() { public void set(boolean v) { c.durationBarsExpanded = v; } }, 0));
        if (c.durationBarsExpanded) {
            r.add(Row.selector("pe_barPos", "Position", new String[]{"Bottom", "Top", "Left", "Right"}, "Bottom",
                new StrGet() { public String get() { return c.barPosition; } },
                new StrSet() { public void set(String v) { c.barPosition = v; } },
                1
            ));
            r.add(Row.togglePair(
                "Show on HUD Potion Icons", false, new BoolGet() { public boolean get() { return c.barShowOnHudIcons; } }, new BoolSet() { public void set(boolean v) { c.barShowOnHudIcons = v; } },
                "Show in Inventory", false, new BoolGet() { public boolean get() { return c.barShowInInventory; } }, new BoolSet() { public void set(boolean v) { c.barShowInInventory = v; } },
                1
            ));
            r.add(Row.togglePair(
                "Show on Com Hud", false, new BoolGet() { public boolean get() { return c.barShowOnComHud; } }, new BoolSet() { public void set(boolean v) { c.barShowOnComHud = v; } },
                "Gradient", false, new BoolGet() { public boolean get() { return c.barGradient; } }, new BoolSet() { public void set(boolean v) { c.barGradient = v; } },
                1
            ));
            r.add(Row.toggleSingleExp("Custom Color", false, new BoolGet() { public boolean get() { return c.barCustomColor; } }, new BoolSet() { public void set(boolean v) { c.barCustomColor = v; } }, false, new BoolGet() { public boolean get() { return c.barCustomColorExpanded; } }, new BoolSet() { public void set(boolean v) { c.barCustomColorExpanded = v; } }, 1));
            if (c.barCustomColorExpanded) {
                r.add(Row.color("pe_barCol", "Bar Color", "#ff759ee5", new StrGet() { public String get() { return c.barColor; } }, new StrSet() { public void set(String v) { c.barColor = v; } }, 2));
            }
        }
        r.add(Row.section("HUD OPTIONS", 0));
        if ("Vanilla".equalsIgnoreCase(c.mode)) {
            r.add(Row.selector("pe_durPos", "Duration Position", new String[]{"Bottom Left", "Bottom Right", "Top Left", "Top Right", "Bottom", "Top"}, "Bottom Left",
                new StrGet() { public String get() { return c.durationPosition; } },
                new StrSet() { public void set(String v) { c.durationPosition = v; } },
                0
            ));
            r.add(Row.selector("pe_ampPos", "Amplifier Position", new String[]{"Top Right", "Top Left", "Bottom Right", "Bottom Left"}, "Top Right",
                new StrGet() { public String get() { return c.amplifierPosition; } },
                new StrSet() { public void set(String v) { c.amplifierPosition = v; } },
                0
            ));
        }
        r.add(Row.togglePairExp(
            "Show Background", false, new BoolGet() { public boolean get() { return c.style.showBackground; } }, new BoolSet() { public void set(boolean v) { c.style.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return c.style.bgExpanded; } }, new BoolSet() { public void set(boolean v) { c.style.bgExpanded = v; } },
            "Border", false, new BoolGet() { public boolean get() { return c.style.border; } }, new BoolSet() { public void set(boolean v) { c.style.border = v; } },
            false, new BoolGet() { public boolean get() { return c.style.borderExpanded; } }, new BoolSet() { public void set(boolean v) { c.style.borderExpanded = v; } },
            0
        ));
        if (c.style.bgExpanded) {
            appendBackgroundRows(r, "pe", c.style, 1);
        } else if (c.style.borderExpanded) {
            r.add(Row.floatSlider("pe_bThick", "Border Thickness", 0.0f, 3.0f, 0.5f, new FloatGet() { public float get() { return c.style.borderThickness; } }, new FloatSet() { public void set(float v) { c.style.borderThickness = v; } }, 1));
            r.add(Row.color("pe_bCol", "Border Color", "#9f000000", new StrGet() { public String get() { return c.style.borderColor; } }, new StrSet() { public void set(String v) { c.style.borderColor = v; } }, 1));
        }
        r.add(Row.togglePair(
            "Rounded Corners", false, new BoolGet() { public boolean get() { return c.style.roundedCorners; } }, new BoolSet() { public void set(boolean v) { c.style.roundedCorners = v; } },
            "Text Shadow", false, new BoolGet() { public boolean get() { return c.style.textShadow; } }, new BoolSet() { public void set(boolean v) { c.style.textShadow = v; } },
            0
        ));
        if ("Normal".equalsIgnoreCase(c.mode)) {
            r.add(Row.togglePair(
                "Color Name Based on Effect", false, new BoolGet() { public boolean get() { return c.colorNameBasedOnEffect; } }, new BoolSet() { public void set(boolean v) { c.colorNameBasedOnEffect = v; } },
                "Color Info Based on Effect", false, new BoolGet() { public boolean get() { return c.colorInfoBasedOnEffect; } }, new BoolSet() { public void set(boolean v) { c.colorInfoBasedOnEffect = v; } },
                0
            ));
            r.add(Row.color("pe_txtCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.style.textColor; } }, new StrSet() { public void set(String v) { c.style.textColor = v; } }, 0));
        } else {
            r.add(Row.toggleSingle("Color Info Based on Effect", false, new BoolGet() { public boolean get() { return c.colorInfoBasedOnEffect; } }, new BoolSet() { public void set(boolean v) { c.colorInfoBasedOnEffect = v; } }, 0));
        }
        r.add(Row.color("pe_infoCol", "Info Color", "#ffffffff", new StrGet() { public String get() { return c.infoColor; } }, new StrSet() { public void set(String v) { c.infoColor = v; } }, 0));
        r.add(Row.floatSlider("pe_scale", "Scale", 0.5f, 2.0f, 1.0f, new FloatGet() { public float get() { return c.style.scale; } }, new FloatSet() { public void set(float v) { c.style.scale = v; syncScaleToHud("potion_effects", v); } }, 0));

        r.add(Row.section("EXCLUDE POTION EFFECTS", 0));
        r.add(Row.toggleSingle("Permanent Effects", false, new BoolGet() { public boolean get() { return c.excludePermanent; } }, new BoolSet() { public void set(boolean v) { c.excludePermanent = v; } }, 0));
        String[] exNames = {
            "Absorption", "Blindness", "Fire Resistance", "Haste",
            "Health Boost", "Hunger", "Instant Damage", "Instant Health",
            "Invisibility", "Jump Boost", "Mining Fatigue", "Nausea",
            "Night Vision", "Poison", "Regeneration", "Resistance",
            "Saturation", "Slowness", "Speed", "Strength",
            "Water Breathing", "Weakness", "Wither"
        };
        int[] exIds = {22, 15, 12, 3, 21, 17, 7, 6, 14, 8, 4, 9, 16, 19, 10, 11, 23, 2, 1, 5, 13, 18, 20};
        for (int i = 0; i < exIds.length; i += 2) {
            final int idL = exIds[i];
            if (i + 1 < exIds.length) {
                final int idR = exIds[i + 1];
                r.add(Row.togglePair(
                    exNames[i], false, new BoolGet() { public boolean get() { return c.isExcluded(idL); } }, new BoolSet() { public void set(boolean v) { c.setExcluded(idL, v); } },
                    exNames[i + 1], false, new BoolGet() { public boolean get() { return c.isExcluded(idR); } }, new BoolSet() { public void set(boolean v) { c.setExcluded(idR, v); } },
                    0
                ));
            } else {
                r.add(Row.toggleSingle(exNames[i], false, new BoolGet() { public boolean get() { return c.isExcluded(idL); } }, new BoolSet() { public void set(boolean v) { c.setExcluded(idL, v); } }, 0));
            }
        }
    }

    static void buildDirectionHudRows(List<Row> r, final ModuleConfigs.DirectionHudConfig c) {
        r.add(Row.floatSlider("dh_scale", "Scale", 0.5f, 2.0f, 1.0f, new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; c.style.scale = v; syncScaleToHud("direction_hud", v); } }, 0));
        r.add(Row.section("GENERAL", 0));
        if ("Normal".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.intSlider("dh_width", "Width", 120, 400, 280, new IntGet() { public int get() { return c.width; } }, new IntSet() { public void set(int v) { c.width = v; } }, 0));
            r.add(Row.togglePair(
                "Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; c.style.textShadow = v; } },
                "Bold", false, new BoolGet() { public boolean get() { return c.bold; } }, new BoolSet() { public void set(boolean v) { c.bold = v; } },
                0
            ));
        } else if ("Simple".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.toggleSingle("Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; c.style.textShadow = v; } }, 0));
        }
        if (!"Legacy".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.toggleSingleExp("Show Background", false, new BoolGet() { public boolean get() { return c.style.showBackground; } }, new BoolSet() { public void set(boolean v) { c.style.showBackground = v; } }, false, new BoolGet() { public boolean get() { return c.style.bgExpanded; } }, new BoolSet() { public void set(boolean v) { c.style.bgExpanded = v; } }, 0));
            if (c.style.bgExpanded) {
                appendBackgroundRows(r, "dh", c.style, 1);
            }
        }
        r.add(Row.section("RENDER", 0));
        r.add(Row.selector("dh_style", "HUD Style", new String[]{"Normal", "Legacy", "Simple", "Real Compass"}, "Normal",
            new StrGet() { public String get() { return c.hudStyle; } },
            new StrSet() { public void set(String v) { c.hudStyle = v; } },
            0
        ));
        if ("Normal".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.togglePair(
                "Show With Tab", false, new BoolGet() { public boolean get() { return c.showWithTab; } }, new BoolSet() { public void set(boolean v) { c.showWithTab = v; } },
                "Show Marker", false, new BoolGet() { public boolean get() { return c.showMarker; } }, new BoolSet() { public void set(boolean v) { c.showMarker = v; } },
                0
            ));
            r.add(Row.toggleSingle("Show Marker Value", false, new BoolGet() { public boolean get() { return c.showMarkerValue; } }, new BoolSet() { public void set(boolean v) { c.showMarkerValue = v; } }, 0));
            r.add(Row.selector("dh_wp", "Waypoints", new String[]{"ABOVE", "BELOW", "OFF"}, "ABOVE", new StrGet() { public String get() { return c.waypointsMode; } }, new StrSet() { public void set(String v) { c.waypointsMode = v; } }, 0));
            r.add(Row.selector("dh_tm", "Teammates", new String[]{"ABOVE", "BELOW", "OFF"}, "ABOVE", new StrGet() { public String get() { return c.teammatesMode; } }, new StrSet() { public void set(String v) { c.teammatesMode = v; } }, 0));
        } else if ("Legacy".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.togglePair(
                "Show With Tab", false, new BoolGet() { public boolean get() { return c.showWithTab; } }, new BoolSet() { public void set(boolean v) { c.showWithTab = v; } },
                "Show Marker", false, new BoolGet() { public boolean get() { return c.showMarker; } }, new BoolSet() { public void set(boolean v) { c.showMarker = v; } },
                0
            ));
        } else if ("Simple".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.toggleSingle("Show With Tab", false, new BoolGet() { public boolean get() { return c.showWithTab; } }, new BoolSet() { public void set(boolean v) { c.showWithTab = v; } }, 0));
        } else {
            r.add(Row.toggleSingle("Show With Tab", false, new BoolGet() { public boolean get() { return c.showWithTab; } }, new BoolSet() { public void set(boolean v) { c.showWithTab = v; } }, 0));
            r.add(Row.selector("dh_wp", "Waypoints", new String[]{"ABOVE", "BELOW", "OFF"}, "ABOVE", new StrGet() { public String get() { return c.waypointsMode; } }, new StrSet() { public void set(String v) { c.waypointsMode = v; } }, 0));
            r.add(Row.selector("dh_tm", "Teammates", new String[]{"ABOVE", "BELOW", "OFF"}, "ABOVE", new StrGet() { public String get() { return c.teammatesMode; } }, new StrSet() { public void set(String v) { c.teammatesMode = v; } }, 0));
        }
        r.add(Row.section("COLOR", 0));
        if (!"Legacy".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.color("dh_bgCol", "Background Color", "#6f000000", new StrGet() { public String get() { return c.style.bgColor; } }, new StrSet() { public void set(String v) { c.style.bgColor = v; } }, 0));
            r.add(Row.color("dh_bCol", "Border Color", "#9f000000", new StrGet() { public String get() { return c.style.borderColor; } }, new StrSet() { public void set(String v) { c.style.borderColor = v; } }, 0));
        }
        if ("Normal".equalsIgnoreCase(c.hudStyle) || "Legacy".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.color("dh_mCol", "Marker Color", "#ffffffff", new StrGet() { public String get() { return c.markerColor; } }, new StrSet() { public void set(String v) { c.markerColor = v; } }, 0));
        }
        if ("Legacy".equalsIgnoreCase(c.hudStyle) || "Simple".equalsIgnoreCase(c.hudStyle)) {
            r.add(Row.color("dh_dCol", "Direction Color", "#ffffffff", new StrGet() { public String get() { return c.directionColor; } }, new StrSet() { public void set(String v) { c.directionColor = v; } }, 0));
        }
    }

    static void buildScoreboardRows(List<Row> r, final ModuleConfigs.ScoreboardConfig c) {
        r.add(Row.floatSlider("sb_scale", "Scale", 0.5f, 2.0f, 1.0f, new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("scoreboard", v); } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Hide Numbers", false, new BoolGet() { public boolean get() { return c.hideNumbers; } }, new BoolSet() { public void set(boolean v) { c.hideNumbers = v; } },
            "Hide Scoreboard", false, new BoolGet() { public boolean get() { return c.hideScoreboard; } }, new BoolSet() { public void set(boolean v) { c.hideScoreboard = v; } },
            0
        ));
        r.add(Row.toggleSingle("Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } }, 0));
        r.add(Row.floatSlider("sb_bThick", "Border Thickness", 0.1f, 4.0f, 0.5f, new FloatGet() { public float get() { return c.borderThickness; } }, new FloatSet() { public void set(float v) { c.borderThickness = v; } }, 0));
        r.add(Row.togglePair(
            "Border", false, new BoolGet() { public boolean get() { return c.border; } }, new BoolSet() { public void set(boolean v) { c.border = v; } },
            "Rounded Corners", false, new BoolGet() { public boolean get() { return c.roundedCorners; } }, new BoolSet() { public void set(boolean v) { c.roundedCorners = v; } },
            0
        ));
        r.add(Row.togglePair(
            "Lock to Vanilla Position", false, new BoolGet() { public boolean get() { return c.lockToVanillaPosition; } }, new BoolSet() { public void set(boolean v) { c.lockToVanillaPosition = v; } },
            "Use Minecraft GUI Scale", false, new BoolGet() { public boolean get() { return c.useMcGuiScale; } }, new BoolSet() { public void set(boolean v) { c.useMcGuiScale = v; } },
            0
        ));
        r.add(Row.section("TOGGLE", 0));
        r.add(Row.keybind("sb_toggleKey", "Toggle Scoreboard", new StrGet() { public String get() { return c.toggleKey; } }, new StrSet() { public void set(String v) { c.toggleKey = v; } }, 0));
        r.add(Row.toggleSingle("Display Toggle Message", false, new BoolGet() { public boolean get() { return c.displayToggleMessage; } }, new BoolSet() { public void set(boolean v) { c.displayToggleMessage = v; } }, 0));
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("sb_bgCol", "Background Color", "#50000000", new StrGet() { public String get() { return c.backgroundColor; } }, new StrSet() { public void set(String v) { c.backgroundColor = v; } }, 0));
        r.add(Row.color("sb_hdrCol", "Header Color", "#50000000", new StrGet() { public String get() { return c.headerColor; } }, new StrSet() { public void set(String v) { c.headerColor = v; } }, 0));
        r.add(Row.color("sb_bCol", "Border Color", "#9f000000", new StrGet() { public String get() { return c.borderColor; } }, new StrSet() { public void set(String v) { c.borderColor = v; } }, 0));
    }

    static void buildTitlesRows(List<Row> r, final ModuleConfigs.TitlesConfig c) {
        r.add(Row.floatSlider("ti_scale", "Scale", 0.5f, 2.0f, 1.0f, new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("titles", v); } }, 0));
        r.add(Row.togglePairExp(
            "Show in Hud Editor", false, new BoolGet() { public boolean get() { return c.showInHudEditor; } }, new BoolSet() { public void set(boolean v) { c.showInHudEditor = v; } },
            false, new BoolGet() { public boolean get() { return c.previewExpanded; } }, new BoolSet() { public void set(boolean v) { c.previewExpanded = v; } },
            "Keep Title Centered", false, new BoolGet() { public boolean get() { return c.keepTitleCentered; } }, new BoolSet() { public void set(boolean v) { c.keepTitleCentered = v; } },
            false, null, null,
            0
        ));
        if (c.previewExpanded) {
            r.add(Row.textInput("ti_title", "Title", "BED DESTROYED!", new StrGet() { public String get() { return c.previewTitle; } }, new StrSet() { public void set(String v) { c.previewTitle = v; } }, 1));
            r.add(Row.color("ti_titleCol", "Title Color", "#ffff5555", new StrGet() { public String get() { return c.previewTitleColor; } }, new StrSet() { public void set(String v) { c.previewTitleColor = v; } }, 1));
            r.add(Row.textInput("ti_sub", "Subtitle", "You will no longer respawn", new StrGet() { public String get() { return c.previewSubtitle; } }, new StrSet() { public void set(String v) { c.previewSubtitle = v; } }, 1));
            r.add(Row.color("ti_subCol", "Subtitle Color", "#ffffffff", new StrGet() { public String get() { return c.previewSubtitleColor; } }, new StrSet() { public void set(String v) { c.previewSubtitleColor = v; } }, 1));
        }
        r.add(Row.togglePair(
            "Show Title", false, new BoolGet() { public boolean get() { return c.showTitle; } }, new BoolSet() { public void set(boolean v) { c.showTitle = v; } },
            "Show Subtitle", false, new BoolGet() { public boolean get() { return c.showSubtitle; } }, new BoolSet() { public void set(boolean v) { c.showSubtitle = v; } },
            0
        ));
        r.add(Row.togglePair(
            "Lock to Vanilla Position", false, new BoolGet() { public boolean get() { return c.lockToVanillaPosition; } }, new BoolSet() { public void set(boolean v) { c.lockToVanillaPosition = v; } },
            "Use Minecraft GUI Scale", false, new BoolGet() { public boolean get() { return c.useMcGuiScale; } }, new BoolSet() { public void set(boolean v) { c.useMcGuiScale = v; } },
            0
        ));
    }

    static void buildPingRows(List<Row> r, final ModuleConfigs.PingConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Ping Hud", false, new BoolGet() { public boolean get() { return c.pingHud; } }, new BoolSet() { public void set(boolean v) { c.pingHud = v; } },
            true, new BoolGet() { public boolean get() { return c.pingHudExpanded; } }, new BoolSet() { public void set(boolean v) { c.pingHudExpanded = v; } },
            "Ping Nametag", false, new BoolGet() { public boolean get() { return c.pingNametag; } }, new BoolSet() { public void set(boolean v) { c.pingNametag = v; } },
            true, new BoolGet() { public boolean get() { return c.pingNametagExpanded; } }, new BoolSet() { public void set(boolean v) { c.pingNametagExpanded = v; } },
            0
        ));
        if (c.pingHudExpanded) {
            r.add(Row.floatSlider("pg_scale", "Scale", 0.5f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; c.style.scale = v; syncScaleToHud("ping", v); } }, 1));
            r.add(Row.toggleSingleExp(
                "Icon Mode", false, new BoolGet() { public boolean get() { return c.iconMode; } }, new BoolSet() { public void set(boolean v) { c.iconMode = v; } },
                false, new BoolGet() { public boolean get() { return c.iconModeExpanded; } }, new BoolSet() { public void set(boolean v) { c.iconModeExpanded = v; } },
                1
            ));
            if (c.iconModeExpanded) {
                r.add(Row.toggleSingle("Icon Shadow", false, new BoolGet() { public boolean get() { return c.iconShadow; } }, new BoolSet() { public void set(boolean v) { c.iconShadow = v; } }, 2));
                r.add(Row.color("pg_icCol", "Icon Color", "#ff00ff1b", new StrGet() { public String get() { return c.iconColor; } }, new StrSet() { public void set(String v) { c.iconColor = v; } }, 2));
                r.add(Row.color("pg_icBg", "Icon Background Color", "#ff606060", new StrGet() { public String get() { return c.iconBackgroundColor; } }, new StrSet() { public void set(String v) { c.iconBackgroundColor = v; } }, 2));
                r.add(Row.toggleSingle("Dynamic Icon Color", false, new BoolGet() { public boolean get() { return c.dynamicIconColor; } }, new BoolSet() { public void set(boolean v) { c.dynamicIconColor = v; } }, 2));
            }
            r.add(Row.togglePairExp(
                "Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } },
                false, null, null,
                "Show Background", false, new BoolGet() { public boolean get() { return c.showBackground; } }, new BoolSet() { public void set(boolean v) { c.showBackground = v; } },
                false, new BoolGet() { public boolean get() { return c.bgExpanded; } }, new BoolSet() { public void set(boolean v) { c.bgExpanded = v; } },
                1
            ));
            if (c.bgExpanded) {
                appendBackgroundRows(r, "pg", c.style, 2);
            }
            r.add(Row.toggleSingleExp(
                "Override Ping Text Color", false, new BoolGet() { public boolean get() { return c.overridePingTextColor; } }, new BoolSet() { public void set(boolean v) { c.overridePingTextColor = v; } },
                false, new BoolGet() { public boolean get() { return c.overrideExpanded; } }, new BoolSet() { public void set(boolean v) { c.overrideExpanded = v; } },
                1
            ));
            if (c.overrideExpanded) {
                r.add(Row.color("pg_txCol", "Ping Text Color", "#ffffffff", new StrGet() { public String get() { return c.pingTextColor; } }, new StrSet() { public void set(String v) { c.pingTextColor = v; } }, 2));
                r.add(Row.color("pg_prCol", "Ping Prefix Color", "#ffffffff", new StrGet() { public String get() { return c.pingPrefixColor; } }, new StrSet() { public void set(String v) { c.pingPrefixColor = v; } }, 2));
            }
        }
        if (c.pingNametagExpanded) {
            r.add(Row.toggleSingle("Render Ping Above Names", false, new BoolGet() { public boolean get() { return c.renderPingAboveNames; } }, new BoolSet() { public void set(boolean v) { c.renderPingAboveNames = v; } }, 1));
        }

        r.add(Row.intSlider("pg_int", "Update Interval (sec)", 1, 30, 5, new IntGet() { public int get() { return c.updateIntervalSec; } }, new IntSet() { public void set(int v) { c.updateIntervalSec = v; } }, 0));
        r.add(Row.selector("pg_mode", "Ping Mode", new String[]{"Latest", "Averaged"}, "Latest", new StrGet() { public String get() { return c.pingMode; } }, new StrSet() { public void set(String v) { c.pingMode = v; } }, 0));
        if ("Averaged".equalsIgnoreCase(c.pingMode)) {
            r.add(Row.intSlider("pg_avg", "Averaging Updates", 2, 10, 3, new IntGet() { public int get() { return c.averagingUpdates; } }, new IntSet() { public void set(int v) { c.averagingUpdates = v; } }, 1));
        }
        r.add(Row.toggleSingleExp(
            "Detect Ping Spikes", false, new BoolGet() { public boolean get() { return c.detectPingSpikes; } }, new BoolSet() { public void set(boolean v) { c.detectPingSpikes = v; } },
            false, new BoolGet() { public boolean get() { return c.spikesExpanded; } }, new BoolSet() { public void set(boolean v) { c.spikesExpanded = v; } },
            0
        ));
        if (c.spikesExpanded) {
            r.add(Row.intSlider("pg_mThr", "Medium Threshold (%)", 5, 200, 20, new IntGet() { public int get() { return c.mediumThresholdPct; } }, new IntSet() { public void set(int v) { c.mediumThresholdPct = v; } }, 1));
            r.add(Row.color("pg_mSpk", "Medium Spike Color", "#ffff9100", new StrGet() { public String get() { return c.mediumSpikeColor; } }, new StrSet() { public void set(String v) { c.mediumSpikeColor = v; } }, 1));
            r.add(Row.intSlider("pg_lThr", "Large Threshold (%)", 10, 300, 50, new IntGet() { public int get() { return c.largeThresholdPct; } }, new IntSet() { public void set(int v) { c.largeThresholdPct = v; } }, 1));
            r.add(Row.color("pg_lSpk", "Large Spike Color", "#ffff0000", new StrGet() { public String get() { return c.largeSpikeColor; } }, new StrSet() { public void set(String v) { c.largeSpikeColor = v; } }, 1));
        }

        r.add(Row.section("DISPLAY", 0));
        r.add(Row.togglePairExp(
            "Show Ms", false, new BoolGet() { public boolean get() { return c.showMs; } }, new BoolSet() { public void set(boolean v) { c.showMs = v; } },
            false, null, null,
            "Show Ping Prefix", false, new BoolGet() { public boolean get() { return c.showPingPrefix; } }, new BoolSet() { public void set(boolean v) { c.showPingPrefix = v; } },
            false, new BoolGet() { public boolean get() { return c.prefixExpanded; } }, new BoolSet() { public void set(boolean v) { c.prefixExpanded = v; } },
            0
        ));
        if (c.prefixExpanded) {
            r.add(Row.textInput("pg_pref", "Ping Prefix", "Ping:", new StrGet() { public String get() { return c.pingPrefix; } }, new StrSet() { public void set(String v) { c.pingPrefix = v; } }, 1));
            r.add(Row.color("pg_prefCol", "Ping Prefix Color", "#ffffffff", new StrGet() { public String get() { return c.pingPrefixColor; } }, new StrSet() { public void set(String v) { c.pingPrefixColor = v; } }, 1));
        }
        r.add(Row.toggleSingle("Dynamic Ping Number Color", false, new BoolGet() { public boolean get() { return c.dynamicPingNumberColor; } }, new BoolSet() { public void set(boolean v) { c.dynamicPingNumberColor = v; } }, 0));
        r.add(Row.color("pg_low", "Low Ping Color (< 65)", "#ff55ff55", new StrGet() { public String get() { return c.lowPingColor; } }, new StrSet() { public void set(String v) { c.lowPingColor = v; } }, 0));
        r.add(Row.color("pg_med", "Medium Ping Color (> 65)", "#ffffff55", new StrGet() { public String get() { return c.mediumPingColor; } }, new StrSet() { public void set(String v) { c.mediumPingColor = v; } }, 0));
        r.add(Row.color("pg_hi", "High Ping Color (> 120)", "#ffff5555", new StrGet() { public String get() { return c.highPingColor; } }, new StrSet() { public void set(String v) { c.highPingColor = v; } }, 0));
        r.add(Row.color("pg_ex", "Extremely High Ping Color (> 250)", "#ffaa0000", new StrGet() { public String get() { return c.extremelyHighPingColor; } }, new StrSet() { public void set(String v) { c.extremelyHighPingColor = v; } }, 0));
    }

    static void buildItemCounterRows(List<Row> r, final ModuleConfigs.ItemCounterConfig c) {
        r.add(Row.floatSlider("ic_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } },
            new FloatSet() { public void set(float v) { c.scale = v; c.style.scale = v; syncScaleToHud("item_counter", v); } }, 0));
        r.add(Row.toggleSingle("Grouped", false,
            new BoolGet() { public boolean get() { return c.grouped; } },
            new BoolSet() { public void set(boolean v) { c.grouped = v; } }, 0));
        Row picker = new Row();
        picker.type = RowType.ITEM_PICKER;
        picker.id = "ic_picker";
        picker.label = "Add or remove items";
        r.add(picker);
        if (c.selectedItems.isEmpty()) {
            r.add(Row.note("Click '+ Add or remove items...' above to choose items to count."));
        }
        r.add(Row.togglePairExp(
            "Show Background", false, new BoolGet() { public boolean get() { return c.style.showBackground; } }, new BoolSet() { public void set(boolean v) { c.style.showBackground = v; } },
            false, null, null,
            "Border", false, new BoolGet() { public boolean get() { return c.style.border; } }, new BoolSet() { public void set(boolean v) { c.style.border = v; } },
            false, null, null, 0
        ));
        r.add(Row.color("ic_bg", "Background Color", "#6f000000", new StrGet() { public String get() { return c.style.bgColor; } }, new StrSet() { public void set(String v) { c.style.bgColor = v; } }, 0));
        r.add(Row.color("ic_bcol", "Border Color", "#6f000000", new StrGet() { public String get() { return c.style.borderColor; } }, new StrSet() { public void set(String v) { c.style.borderColor = v; } }, 0));
        r.add(Row.floatSlider("ic_bth", "Border Thickness", 0.0f, 3.0f, 0.5f, new FloatGet() { public float get() { return c.style.borderThickness; } }, new FloatSet() { public void set(float v) { c.style.borderThickness = v; } }, 0));
        r.add(Row.toggleSingle("Rounded Corners", false, new BoolGet() { public boolean get() { return c.style.roundedCorners; } }, new BoolSet() { public void set(boolean v) { c.style.roundedCorners = v; } }, 0));
    }

    static void buildPotionCounterRows(List<Row> r, final ModuleConfigs.PotionCounterConfig c) {
        r.add(Row.floatSlider("pc_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } },
            new FloatSet() { public void set(float v) { c.scale = v; c.style.scale = v; syncScaleToHud("potion_counter", v); } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.selector("pc_type", "Healing Type", new String[]{"Potion", "Soup"}, "Potion",
            new StrGet() { public String get() { return c.healingType; } },
            new StrSet() { public void set(String v) { c.healingType = v; } }, 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return c.style.textShadow; } }, new BoolSet() { public void set(boolean v) { c.style.textShadow = v; } },
            false, null, null,
            "Show Background", false, new BoolGet() { public boolean get() { return c.style.showBackground; } }, new BoolSet() { public void set(boolean v) { c.style.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return c.style.bgExpanded; } }, new BoolSet() { public void set(boolean v) { c.style.bgExpanded = v; } }, 0
        ));
        if (c.style.bgExpanded) {
            r.add(Row.color("pc_bg", "Background Color", "#6f000000", new StrGet() { public String get() { return c.style.bgColor; } }, new StrSet() { public void set(String v) { c.style.bgColor = v; } }, 1));
            r.add(Row.toggleSingle("Border", false, new BoolGet() { public boolean get() { return c.style.border; } }, new BoolSet() { public void set(boolean v) { c.style.border = v; } }, 1));
            r.add(Row.floatSlider("pc_bth", "Border Thickness", 0.0f, 3.0f, 0.5f, new FloatGet() { public float get() { return c.style.borderThickness; } }, new FloatSet() { public void set(float v) { c.style.borderThickness = v; } }, 1));
            r.add(Row.color("pc_bcol", "Border Color", "#9f000000", new StrGet() { public String get() { return c.style.borderColor; } }, new StrSet() { public void set(String v) { c.style.borderColor = v; } }, 1));
            r.add(Row.toggleSingle("Rounded Corners", false, new BoolGet() { public boolean get() { return c.style.roundedCorners; } }, new BoolSet() { public void set(boolean v) { c.style.roundedCorners = v; } }, 1));
        }
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("pc_txt", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.style.textColor; } }, new StrSet() { public void set(String v) { c.style.textColor = v; } }, 0));
    }

    static void buildClockRows(List<Row> r, final ModuleConfigs.ClockConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("clk_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("clock", v); } }, 0));
        r.add(Row.section("FORMAT", 0));
        r.add(Row.togglePair(
            "Military Time", false, new BoolGet() { public boolean get() { return c.militaryTime; } }, new BoolSet() { public void set(boolean v) { c.militaryTime = v; } },
            "Show AM/PM", false, new BoolGet() { public boolean get() { return c.showAmPm; } }, new BoolSet() { public void set(boolean v) { c.showAmPm = v; } }, 0
        ));
        r.add(Row.toggleSingle("Show Seconds", false,
            new BoolGet() { public boolean get() { return c.showSeconds; } },
            new BoolSet() { public void set(boolean v) { c.showSeconds = v; } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Brackets", false, new BoolGet() { public boolean get() { return st.showBrackets; } }, new BoolSet() { public void set(boolean v) { st.showBrackets = v; } },
            false, new BoolGet() { public boolean get() { return st.bracketsExpanded; } }, new BoolSet() { public void set(boolean v) { st.bracketsExpanded = v; } }, 0
        ));
        if (st.bracketsExpanded) {
            r.add(Row.color("clk_brCol", "Bracket Color", "#ffffffff", new StrGet() { public String get() { return st.bracketColor; } }, new StrSet() { public void set(String v) { st.bracketColor = v; } }, 1));
        }
        r.add(Row.toggleSingleExp("Show Background", false,
            new BoolGet() { public boolean get() { return st.showBackground; } },
            new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false,
            new BoolGet() { public boolean get() { return st.bgExpanded; } },
            new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 0));
        if (st.bgExpanded) appendBackgroundRows(r, "clk", st, 1);
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("clk_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 0));
    }

    static void buildMemoryUsageRows(List<Row> r, final ModuleConfigs.MemoryUsageConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("mem_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("memory_usage", v); } }, 0));
        r.add(Row.section("COLOR", 0));
        r.add(Row.toggleSingle("Color Based on Usage", false,
            new BoolGet() { public boolean get() { return c.colorBasedOnUsage; } },
            new BoolSet() { public void set(boolean v) { c.colorBasedOnUsage = v; } }, 0));
        if (c.colorBasedOnUsage) {
            r.add(Row.color("mem_low", "Low Mem Color", "#ff55ff55", new StrGet() { public String get() { return c.lowMemColor; } }, new StrSet() { public void set(String v) { c.lowMemColor = v; } }, 0));
            r.add(Row.color("mem_med", "Med Mem Color", "#ffffff55", new StrGet() { public String get() { return c.medMemColor; } }, new StrSet() { public void set(String v) { c.medMemColor = v; } }, 0));
            r.add(Row.color("mem_high", "High Mem Color", "#ffff5555", new StrGet() { public String get() { return c.highMemColor; } }, new StrSet() { public void set(String v) { c.highMemColor = v; } }, 0));
        } else {
            r.add(Row.color("mem_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 0));
        }
        r.add(Row.section("GENERAL", 0));
        r.add(Row.toggleSingle("Show in MB", false,
            new BoolGet() { public boolean get() { return c.showInMb; } },
            new BoolSet() { public void set(boolean v) { c.showInMb = v; } }, 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Brackets", false, new BoolGet() { public boolean get() { return st.showBrackets; } }, new BoolSet() { public void set(boolean v) { st.showBrackets = v; } },
            false, new BoolGet() { public boolean get() { return st.bracketsExpanded; } }, new BoolSet() { public void set(boolean v) { st.bracketsExpanded = v; } }, 0
        ));
        if (st.bracketsExpanded) {
            r.add(Row.color("mem_brCol", "Bracket Color", "#ffffffff", new StrGet() { public String get() { return st.bracketColor; } }, new StrSet() { public void set(String v) { st.bracketColor = v; } }, 1));
        }
        r.add(Row.toggleSingleExp("Show Background", false,
            new BoolGet() { public boolean get() { return st.showBackground; } },
            new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false,
            new BoolGet() { public boolean get() { return st.bgExpanded; } },
            new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 0));
        if (st.bgExpanded) appendBackgroundRows(r, "mem", st, 1);
    }

    static void buildComboCounterRows(List<Row> r, final ModuleConfigs.ComboCounterConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("cmb_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("combo_counter", v); } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Background", false, new BoolGet() { public boolean get() { return st.showBackground; } }, new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return st.bgExpanded; } }, new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 0
        ));
        if (st.bgExpanded) appendBackgroundRows(r, "cmb", st, 1);
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("cmb_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 0));
    }

    static void buildReachDisplayRows(List<Row> r, final ModuleConfigs.ReachDisplayConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("rch_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("reach_display", v); } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Reverse Order", false, new BoolGet() { public boolean get() { return c.reverseOrder; } }, new BoolSet() { public void set(boolean v) { c.reverseOrder = v; } },
            "Hide 0 Blocks", false, new BoolGet() { public boolean get() { return c.hideZeroBlocks; } }, new BoolSet() { public void set(boolean v) { c.hideZeroBlocks = v; } }, 0
        ));
        r.add(Row.togglePairExp(
            "Highlight Players in Range", false, new BoolGet() { public boolean get() { return c.highlightPlayersInRange; } }, new BoolSet() { public void set(boolean v) { c.highlightPlayersInRange = v; } },
            false, new BoolGet() { public boolean get() { return c.highlightExpanded; } }, new BoolSet() { public void set(boolean v) { c.highlightExpanded = v; } },
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null, 0
        ));
        if (c.highlightExpanded) {
            r.add(Row.color("rch_hlCol", "Highlight Color", "#4d00ff00", new StrGet() { public String get() { return c.highlightColor; } }, new StrSet() { public void set(String v) { c.highlightColor = v; } }, 1));
        }
        r.add(Row.toggleSingleExp("Show Background", false,
            new BoolGet() { public boolean get() { return st.showBackground; } },
            new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false,
            new BoolGet() { public boolean get() { return st.bgExpanded; } },
            new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 0));
        if (st.bgExpanded) appendBackgroundRows(r, "rch", st, 1);
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("rch_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 0));
    }

    static void buildServerAddressRows(List<Row> r, final ModuleConfigs.ServerAddressConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("srv_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } },
            new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("server_address", v); } }, 0));
        r.add(Row.section("SETTINGS", 0));
        r.add(Row.toggleSingle("Display Server Icon", false,
            new BoolGet() { public boolean get() { return c.displayServerIcon; } },
            new BoolSet() { public void set(boolean v) { c.displayServerIcon = v; } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Background", false, new BoolGet() { public boolean get() { return st.showBackground; } }, new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return st.bgExpanded; } }, new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 0
        ));
        if (st.bgExpanded) appendBackgroundRows(r, "srv", st, 1);
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("srv_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 0));
    }

    static void buildSaturationRows(List<Row> r, final ModuleConfigs.SaturationConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.toggleSingleExp("Saturation HUD", false,
            new BoolGet() { public boolean get() { return c.saturationHud; } },
            new BoolSet() { public void set(boolean v) { c.saturationHud = v; } },
            true,
            new BoolGet() { public boolean get() { return c.saturationHudExpanded; } },
            new BoolSet() { public void set(boolean v) { c.saturationHudExpanded = v; } }, 0));
        if (c.saturationHudExpanded) {
            r.add(Row.floatSlider("sat_scale", "Scale", 0.5f, 3.0f, 1.0f,
                new FloatGet() { public float get() { return st.scale; } },
                new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("saturation", v); } }, 1));
            r.add(Row.section("GENERAL", 1));
            r.add(Row.togglePairExp(
                "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
                false, null, null,
                "Show Background", false, new BoolGet() { public boolean get() { return st.showBackground; } }, new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
                false, new BoolGet() { public boolean get() { return st.bgExpanded; } }, new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 1
            ));
            if (st.bgExpanded) appendBackgroundRows(r, "sat", st, 2);
            r.add(Row.section("COLOR", 1));
            r.add(Row.color("sat_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 1));
        }
        r.add(Row.section("OVERLAY", 0));
        r.add(Row.togglePair(
            "Show Saturation Overlay", false, new BoolGet() { public boolean get() { return c.showSaturationOverlay; } }, new BoolSet() { public void set(boolean v) { c.showSaturationOverlay = v; } },
            "Show Potential Hunger", false, new BoolGet() { public boolean get() { return c.showPotentialHunger; } }, new BoolSet() { public void set(boolean v) { c.showPotentialHunger = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Show Potential Saturation", false, new BoolGet() { public boolean get() { return c.showPotentialSaturation; } }, new BoolSet() { public void set(boolean v) { c.showPotentialSaturation = v; } },
            "Show Tooltip Info", false, new BoolGet() { public boolean get() { return c.showTooltipInfo; } }, new BoolSet() { public void set(boolean v) { c.showTooltipInfo = v; } }, 0
        ));
        r.add(Row.toggleSingle("Use Inverse Color", false,
            new BoolGet() { public boolean get() { return c.useInverseColor; } },
            new BoolSet() { public void set(boolean v) { c.useInverseColor = v; } }, 0));
        r.add(Row.color("sat_col", "Saturation Color", "#ffffc600",
            new StrGet() { public String get() { return c.saturationColor; } },
            new StrSet() { public void set(String v) { c.saturationColor = v; } }, 0));
    }

    static void buildBossBarRows(List<Row> r, final ModuleConfigs.BossBarConfig c) {
        r.add(Row.floatSlider("bb_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } },
            new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("boss_bar", v); } }, 0));
        r.add(Row.togglePair(
            "Render Health", false, new BoolGet() { public boolean get() { return c.renderHealth; } }, new BoolSet() { public void set(boolean v) { c.renderHealth = v; } },
            "Render Text", false, new BoolGet() { public boolean get() { return c.renderText; } }, new BoolSet() { public void set(boolean v) { c.renderText = v; } }, 0
        ));
        r.add(Row.togglePairExp(
            "Use Custom Boss Bar", false, new BoolGet() { public boolean get() { return c.useCustomBossBar; } }, new BoolSet() { public void set(boolean v) { c.useCustomBossBar = v; } },
            false, new BoolGet() { public boolean get() { return c.customBarExpanded; } }, new BoolSet() { public void set(boolean v) { c.customBarExpanded = v; } },
            "Lock to Vanilla Position", false, new BoolGet() { public boolean get() { return c.lockToVanillaPosition; } }, new BoolSet() { public void set(boolean v) { c.lockToVanillaPosition = v; } },
            false, null, null, 0
        ));
        if (c.customBarExpanded) {
            r.add(Row.color("bb_col", "Boss Bar Color", "#fff249f2",
                new StrGet() { public String get() { return c.bossBarColor; } },
                new StrSet() { public void set(String v) { c.bossBarColor = v; } }, 1));
        }
        r.add(Row.toggleSingle("Use Minecraft GUI Scale", false,
            new BoolGet() { public boolean get() { return c.useMcGuiScale; } },
            new BoolSet() { public void set(boolean v) { c.useMcGuiScale = v; } }, 0));
    }

    static void buildActionBarRows(List<Row> r, final ModuleConfigs.ActionBarConfig c) {
        r.add(Row.floatSlider("ab_scale", "Scale", 0.50f, 3.00f, 1.00f,
            new FloatGet() { public float get() { return c.scale; } },
            new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("action_bar", v); } }, 0));
        r.add(Row.togglePair(
            "Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } },
            "Lock to Vanilla Position", false, new BoolGet() { public boolean get() { return c.lockToVanillaPosition; } }, new BoolSet() { public void set(boolean v) { c.lockToVanillaPosition = v; } }, 0
        ));
        if (!c.lockToVanillaPosition) {
            r.add(Row.toggleSingle("Use Minecraft GUI Scale", false,
                new BoolGet() { public boolean get() { return c.useMinecraftGuiScale; } },
                new BoolSet() { public void set(boolean v) { c.useMinecraftGuiScale = v; } }, 0));
        }
    }

    static void buildF3DisplayRows(List<Row> r, final ModuleConfigs.F3DisplayConfig c) {
        r.add(Row.floatSlider("f3_in", "Enter Animation", 0.0f, 1.0f, 0.25f,
            new FloatGet() { public float get() { return c.enterAnimation; } },
            new FloatSet() { public void set(float v) { c.enterAnimation = v; } }, 0));
        r.add(Row.floatSlider("f3_out", "Exit Animation", 0.0f, 1.0f, 0.05f,
            new FloatGet() { public float get() { return c.exitAnimation; } },
            new FloatSet() { public void set(float v) { c.exitAnimation = v; } }, 0));
        r.add(Row.toggleSingle("Only Show in HUD Editor While F3 Is Open", false,
            new BoolGet() { public boolean get() { return c.f3OnlyHudConfig; } },
            new BoolSet() { public void set(boolean v) { c.f3OnlyHudConfig = v; } }, 0));
        r.add(Row.section("GLOBAL DISPLAY OPTIONS", 0));
        r.add(Row.floatSlider("f3_scale", "Scale", 0.50f, 2.00f, 1.00f,
            new FloatGet() { public float get() { return c.scale; } },
            new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("f3_display", v); } }, 0));
        r.add(Row.togglePair(
            "Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } },
            "Show Background", false, new BoolGet() { public boolean get() { return c.showBackground; } }, new BoolSet() { public void set(boolean v) { c.showBackground = v; } }, 0
        ));
        r.add(Row.color("f3_lc", "Label Color", "#ffffffff",
            new StrGet() { public String get() { return c.labelColor; } },
            new StrSet() { public void set(String v) { c.labelColor = v; } }, 0));
        r.add(Row.color("f3_vc", "Value Color", "#ffffffff",
            new StrGet() { public String get() { return c.valueColor; } },
            new StrSet() { public void set(String v) { c.valueColor = v; } }, 0));
        r.add(Row.section("MODULES", 0));
        r.add(Row.togglePairExp(
            "Game Info", false, new BoolGet() { public boolean get() { return c.gameInfo; } }, new BoolSet() { public void set(boolean v) { c.gameInfo = v; } },
            false, new BoolGet() { public boolean get() { return c.gameInfoExpanded; } }, new BoolSet() { public void set(boolean v) { c.gameInfoExpanded = v; } },
            "Player Info", false, new BoolGet() { public boolean get() { return c.playerInfo; } }, new BoolSet() { public void set(boolean v) { c.playerInfo = v; } },
            false, new BoolGet() { public boolean get() { return c.playerInfoExpanded; } }, new BoolSet() { public void set(boolean v) { c.playerInfoExpanded = v; } }, 0
        ));
        if (c.gameInfoExpanded) {
            r.add(Row.togglePair(
                "FPS", false, new BoolGet() { public boolean get() { return c.showFps; } }, new BoolSet() { public void set(boolean v) { c.showFps = v; } },
                "Minecraft Version", false, new BoolGet() { public boolean get() { return c.showMcVersion; } }, new BoolSet() { public void set(boolean v) { c.showMcVersion = v; } }, 1
            ));
            r.add(Row.togglePair(
                "Show Client Brand", false, new BoolGet() { public boolean get() { return c.showClientBrand; } }, new BoolSet() { public void set(boolean v) { c.showClientBrand = v; } },
                "Server Info", false, new BoolGet() { public boolean get() { return c.showServerInfo; } }, new BoolSet() { public void set(boolean v) { c.showServerInfo = v; } }, 1
            ));
        }
        if (c.playerInfoExpanded) {
            r.add(Row.togglePair(
                "Coordinates", false, new BoolGet() { public boolean get() { return c.showCoords; } }, new BoolSet() { public void set(boolean v) { c.showCoords = v; } },
                "Facing", false, new BoolGet() { public boolean get() { return c.showFacing; } }, new BoolSet() { public void set(boolean v) { c.showFacing = v; } }, 1
            ));
            r.add(Row.toggleSingle("Light Level", false,
                new BoolGet() { public boolean get() { return c.showLight; } },
                new BoolSet() { public void set(boolean v) { c.showLight = v; } }, 1));
        }
        r.add(Row.togglePairExp(
            "World Info", false, new BoolGet() { public boolean get() { return c.worldInfo; } }, new BoolSet() { public void set(boolean v) { c.worldInfo = v; } },
            false, new BoolGet() { public boolean get() { return c.worldInfoExpanded; } }, new BoolSet() { public void set(boolean v) { c.worldInfoExpanded = v; } },
            "System Specs", false, new BoolGet() { public boolean get() { return c.systemSpecs; } }, new BoolSet() { public void set(boolean v) { c.systemSpecs = v; } },
            false, new BoolGet() { public boolean get() { return c.systemSpecsExpanded; } }, new BoolSet() { public void set(boolean v) { c.systemSpecsExpanded = v; } }, 0
        ));
        if (c.worldInfoExpanded) {
            r.add(Row.togglePair(
                "Chunk", false, new BoolGet() { public boolean get() { return c.showChunk; } }, new BoolSet() { public void set(boolean v) { c.showChunk = v; } },
                "Biome", false, new BoolGet() { public boolean get() { return c.showBiome; } }, new BoolSet() { public void set(boolean v) { c.showBiome = v; } }, 1
            ));
            r.add(Row.togglePair(
                "Day", false, new BoolGet() { public boolean get() { return c.showDay; } }, new BoolSet() { public void set(boolean v) { c.showDay = v; } },
                "Entities", false, new BoolGet() { public boolean get() { return c.showEntities; } }, new BoolSet() { public void set(boolean v) { c.showEntities = v; } }, 1
            ));
        }
        if (c.systemSpecsExpanded) {
            r.add(Row.togglePair(
                "Java", false, new BoolGet() { public boolean get() { return c.showJava; } }, new BoolSet() { public void set(boolean v) { c.showJava = v; } },
                "Memory", false, new BoolGet() { public boolean get() { return c.showMemory; } }, new BoolSet() { public void set(boolean v) { c.showMemory = v; } }, 1
            ));
            r.add(Row.toggleSingle("Display", false,
                new BoolGet() { public boolean get() { return c.showDisplay; } },
                new BoolSet() { public void set(boolean v) { c.showDisplay = v; } }, 1));
        }
        r.add(Row.togglePairExp(
            "Target Info", false, new BoolGet() { public boolean get() { return c.targetInfo; } }, new BoolSet() { public void set(boolean v) { c.targetInfo = v; } },
            false, new BoolGet() { public boolean get() { return c.targetInfoExpanded; } }, new BoolSet() { public void set(boolean v) { c.targetInfoExpanded = v; } },
            "Pie Chart", false, new BoolGet() { public boolean get() { return c.pieChart; } }, new BoolSet() { public void set(boolean v) { c.pieChart = v; } },
            false, new BoolGet() { public boolean get() { return c.pieChartExpanded; } }, new BoolSet() { public void set(boolean v) { c.pieChartExpanded = v; } }, 0
        ));
        if (c.pieChartExpanded) {
            r.add(Row.floatSlider("f3_ps", "Scale", 0.25f, 1.50f, 0.50f,
                new FloatGet() { public float get() { return c.pieChartScale; } },
                new FloatSet() { public void set(float v) { c.pieChartScale = v; } }, 1));
            r.add(Row.togglePair(
                "Show Global %", false, new BoolGet() { public boolean get() { return c.showGlobalPct; } }, new BoolSet() { public void set(boolean v) { c.showGlobalPct = v; } },
                "Use Label Color", false, new BoolGet() { public boolean get() { return c.pieUseLabelColor; } }, new BoolSet() { public void set(boolean v) { c.pieUseLabelColor = v; } }, 1
            ));
        }
    }

    static void buildArmorStatusRows(List<Row> r, final ModuleConfigs.ArmorStatusConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Protection", false, new BoolGet() { public boolean get() { return c.protection; } }, new BoolSet() { public void set(boolean v) { c.protection = v; } },
            true, new BoolGet() { public boolean get() { return c.protectionExpanded; } }, new BoolSet() { public void set(boolean v) { c.protectionExpanded = v; } },
            "Armor Bars", false, new BoolGet() { public boolean get() { return c.armorBars; } }, new BoolSet() { public void set(boolean v) { c.armorBars = v; } },
            true, new BoolGet() { public boolean get() { return c.armorBarsExpanded; } }, new BoolSet() { public void set(boolean v) { c.armorBarsExpanded = v; } },
            0
        ));
        if (c.protectionExpanded) {
            r.add(Row.floatSlider("as_pScale", "Scale", 0.5f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.protectionScale; } }, new FloatSet() { public void set(float v) { c.protectionScale = v; } }, 1));
            r.add(Row.toggleSingle("Only Show In Inventory", false, new BoolGet() { public boolean get() { return c.onlyShowInInventory; } }, new BoolSet() { public void set(boolean v) { c.onlyShowInInventory = v; } }, 1));
            r.add(Row.togglePair("Text Shadow", false, new BoolGet() { public boolean get() { return c.protectionShadow; } }, new BoolSet() { public void set(boolean v) { c.protectionShadow = v; } },
                "Show Background", false, new BoolGet() { public boolean get() { return c.protectionBg; } }, new BoolSet() { public void set(boolean v) { c.protectionBg = v; } }, 1));
            r.add(Row.color("as_pCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.protectionTextColor; } }, new StrSet() { public void set(String v) { c.protectionTextColor = v; } }, 1));
        }
        if (c.armorBarsExpanded) {
            r.add(Row.togglePair("Smart Armor Colors", false, new BoolGet() { public boolean get() { return c.smartArmorColors; } }, new BoolSet() { public void set(boolean v) { c.smartArmorColors = v; } },
                "Show Glint", false, new BoolGet() { public boolean get() { return c.showGlint; } }, new BoolSet() { public void set(boolean v) { c.showGlint = v; } }, 1));
            r.add(Row.toggleSingle("Low Durability Indicator", false, new BoolGet() { public boolean get() { return c.lowDurabilityIndicator; } }, new BoolSet() { public void set(boolean v) { c.lowDurabilityIndicator = v; } }, 1));
        }
        r.add(Row.section("HUD OPTIONS", 0));
        r.add(Row.togglePair("Show Held Item", false, new BoolGet() { public boolean get() { return c.showHeldItem; } }, new BoolSet() { public void set(boolean v) { c.showHeldItem = v; } },
            "Show Helmet", false, new BoolGet() { public boolean get() { return c.showHelmet; } }, new BoolSet() { public void set(boolean v) { c.showHelmet = v; } }, 0));
        r.add(Row.togglePair("Show Chestplate", false, new BoolGet() { public boolean get() { return c.showChestplate; } }, new BoolSet() { public void set(boolean v) { c.showChestplate = v; } },
            "Show Leggings", false, new BoolGet() { public boolean get() { return c.showLeggings; } }, new BoolSet() { public void set(boolean v) { c.showLeggings = v; } }, 0));
        r.add(Row.toggleSingle("Show Boots", false, new BoolGet() { public boolean get() { return c.showBoots; } }, new BoolSet() { public void set(boolean v) { c.showBoots = v; } }, 0));
        r.add(Row.toggleSingle("Move Armor Pieces Individually", false, new BoolGet() { public boolean get() { return c.movePiecesIndividually; } }, new BoolSet() { public void set(boolean v) { c.movePiecesIndividually = v; } }, 0));
        r.add(Row.toggleSingle("Vanilla Mode", false, new BoolGet() { public boolean get() { return c.vanillaMode; } }, new BoolSet() { public void set(boolean v) { c.vanillaMode = v; } }, 0));
        r.add(Row.selector("as_listMode", "List Mode", new String[]{"Vertical", "Horizontal"}, "Vertical",
            new StrGet() { public String get() { return c.listMode; } }, new StrSet() { public void set(String v) { c.listMode = v; } }, 0));
        r.add(Row.togglePair("Item Name", false, new BoolGet() { public boolean get() { return c.itemName; } }, new BoolSet() { public void set(boolean v) { c.itemName = v; } },
            "Item Count", false, new BoolGet() { public boolean get() { return c.itemCount; } }, new BoolSet() { public void set(boolean v) { c.itemCount = v; } }, 0));
        r.add(Row.togglePair("Show While Typing", false, new BoolGet() { public boolean get() { return c.showWhileTyping; } }, new BoolSet() { public void set(boolean v) { c.showWhileTyping = v; } },
            "Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } }, 0));
        r.add(Row.toggleSingleExp("Show Background", false, new BoolGet() { public boolean get() { return c.style.showBackground; } }, new BoolSet() { public void set(boolean v) { c.style.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return c.style.bgExpanded; } }, new BoolSet() { public void set(boolean v) { c.style.bgExpanded = v; } }, 0));
        if (c.style.bgExpanded) appendBackgroundRows(r, "as", c.style, 1);
        r.add(Row.floatSlider("as_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("armor_status", v); } }, 0));

        r.add(Row.section("DAMAGE OPTIONS", 0));
        r.add(Row.selector("as_dmgType", "Damage Display Type", new String[]{"Value", "Percent", "None"}, "Value",
            new StrGet() { public String get() { return c.damageDisplayType; } }, new StrSet() { public void set(String v) { c.damageDisplayType = v; } }, 0));
        r.add(Row.selector("as_dmgPos", "Damage Position", new String[]{"Auto", "Top", "Bottom", "Right", "Left"}, "Auto",
            new StrGet() { public String get() { return c.damagePosition; } }, new StrSet() { public void set(String v) { c.damagePosition = v; } }, 0));
        r.add(Row.togglePair("Show Durability Bar", false, new BoolGet() { public boolean get() { return c.showDurabilityBar; } }, new BoolSet() { public void set(boolean v) { c.showDurabilityBar = v; } },
            "Show Item Damage", false, new BoolGet() { public boolean get() { return c.showItemDamage; } }, new BoolSet() { public void set(boolean v) { c.showItemDamage = v; } }, 0));
        r.add(Row.togglePair("Show Armor Damage", false, new BoolGet() { public boolean get() { return c.showArmorDamage; } }, new BoolSet() { public void set(boolean v) { c.showArmorDamage = v; } },
            "Show Max Damage", false, new BoolGet() { public boolean get() { return c.showMaxDamage; } }, new BoolSet() { public void set(boolean v) { c.showMaxDamage = v; } }, 0));
        r.add(Row.toggleSingle("Hide Unbreakable Damage", false, new BoolGet() { public boolean get() { return c.hideUnbreakableDamage; } }, new BoolSet() { public void set(boolean v) { c.hideUnbreakableDamage = v; } }, 0));
        r.add(Row.selector("as_alertSound", "Break Alert Sound", new String[]{"None", "random.anvil_break", "random.break", "note.pling", "mob.blaze.hit", "random.orb", "random.pop", "ambient.weather.thunder"}, "None",
            new StrGet() { public String get() { return c.breakAlertSound; } }, new StrSet() { public void set(String v) { c.breakAlertSound = v; } }, 0));
        r.add(Row.intSlider("as_alertVol", "Volume", 0, 100, 80,
            new IntGet() { public int get() { return c.breakAlertVolume; } }, new IntSet() { public void set(int v) { c.breakAlertVolume = v; } }, 0));
        r.add(Row.toggleSingleExp("Break Alert Subtitle", false, new BoolGet() { public boolean get() { return c.breakAlertSubtitle; } }, new BoolSet() { public void set(boolean v) { c.breakAlertSubtitle = v; } },
            false, new BoolGet() { public boolean get() { return c.breakAlertSubtitleExpanded; } }, new BoolSet() { public void set(boolean v) { c.breakAlertSubtitleExpanded = v; } }, 0));
        if (c.breakAlertSubtitleExpanded) {
            r.add(Row.textInput("as_alertTxt", "Break Alert Text", "Armor Low!", new StrGet() { public String get() { return c.breakAlertText; } }, new StrSet() { public void set(String v) { c.breakAlertText = v; } }, 1));
            r.add(Row.floatSlider("as_alertDur", "Break Alert Duration", 0.5f, 5.0f, 2.0f, new FloatGet() { public float get() { return c.breakAlertDuration; } }, new FloatSet() { public void set(float v) { c.breakAlertDuration = v; } }, 1));
            r.add(Row.floatSlider("as_alertScale", "Break Alert Scale", 0.5f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.breakAlertScale; } }, new FloatSet() { public void set(float v) { c.breakAlertScale = v; } }, 1));
            r.add(Row.color("as_alertCol", "Break Alert Color", "#ffffff55", new StrGet() { public String get() { return c.breakAlertColor; } }, new StrSet() { public void set(String v) { c.breakAlertColor = v; } }, 1));
        }
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("as_cDef", "Default Damage Value", "#ffffffff", new StrGet() { public String get() { return c.defaultDamageColor; } }, new StrSet() { public void set(String v) { c.defaultDamageColor = v; } }, 0));
        r.add(Row.color("as_cHi", "High Damage Value", "#ff55ff55", new StrGet() { public String get() { return c.highDamageColor; } }, new StrSet() { public void set(String v) { c.highDamageColor = v; } }, 0));
        r.add(Row.color("as_cMed", "Medium Damage Value", "#ffffff55", new StrGet() { public String get() { return c.mediumDamageColor; } }, new StrSet() { public void set(String v) { c.mediumDamageColor = v; } }, 0));
        r.add(Row.color("as_cMedL", "Medium Low Damage Value", "#ffffaa00", new StrGet() { public String get() { return c.mediumLowDamageColor; } }, new StrSet() { public void set(String v) { c.mediumLowDamageColor = v; } }, 0));
        r.add(Row.color("as_cLo", "Low Damage Value", "#ffff5555", new StrGet() { public String get() { return c.lowDamageColor; } }, new StrSet() { public void set(String v) { c.lowDamageColor = v; } }, 0));
        r.add(Row.color("as_cLowest", "Lowest Damage Value", "#ffaa0000", new StrGet() { public String get() { return c.lowestDamageColor; } }, new StrSet() { public void set(String v) { c.lowestDamageColor = v; } }, 0));
        r.add(Row.toggleSingle("Static Damage Colors", false, new BoolGet() { public boolean get() { return c.staticDamageColors; } }, new BoolSet() { public void set(boolean v) { c.staticDamageColors = v; } }, 0));
    }

    static void buildKeyStrokesRows(List<Row> r, final ModuleConfigs.KeyStrokesConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.selector("ks_mode", "Mode", new String[]{"Grouped", "Individual"}, "Grouped",
            new StrGet() { public String get() { return c.mode; } }, new StrSet() { public void set(String v) { c.mode = v; } }, 0));
        r.add(Row.floatSlider("ks_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("key_strokes", v); } }, 0));
        r.add(Row.togglePairExp(
            "Show Clicks", false, new BoolGet() { public boolean get() { return c.showClicks; } }, new BoolSet() { public void set(boolean v) { c.showClicks = v; } },
            false, new BoolGet() { public boolean get() { return c.showClicksExpanded; } }, new BoolSet() { public void set(boolean v) { c.showClicksExpanded = v; } },
            "Replace Names With Arrows", false, new BoolGet() { public boolean get() { return c.replaceNamesWithArrows; } }, new BoolSet() { public void set(boolean v) { c.replaceNamesWithArrows = v; } },
            false, null, null, 0
        ));
        if (c.showClicksExpanded) {
            r.add(Row.togglePair("Show LMB CPS", false, new BoolGet() { public boolean get() { return c.showLmbCps; } }, new BoolSet() { public void set(boolean v) { c.showLmbCps = v; } },
                "Show RMB CPS", false, new BoolGet() { public boolean get() { return c.showRmbCps; } }, new BoolSet() { public void set(boolean v) { c.showRmbCps = v; } }, 1));
            r.add(Row.toggleSingle("Show Click Counts Only", false, new BoolGet() { public boolean get() { return c.showClickCountsOnly; } }, new BoolSet() { public void set(boolean v) { c.showClickCountsOnly = v; } }, 1));
        }
        r.add(Row.togglePair("Show Movement Keys", false, new BoolGet() { public boolean get() { return c.showMovementKeys; } }, new BoolSet() { public void set(boolean v) { c.showMovementKeys = v; } },
            "Show Space Bar", false, new BoolGet() { public boolean get() { return c.showSpaceBar; } }, new BoolSet() { public void set(boolean v) { c.showSpaceBar = v; } }, 0));
        r.add(Row.togglePairExp(
            "Show Mouse Tracker", false, new BoolGet() { public boolean get() { return c.showMouseTracker; } }, new BoolSet() { public void set(boolean v) { c.showMouseTracker = v; } },
            false, new BoolGet() { public boolean get() { return c.mouseTrackerExpanded; } }, new BoolSet() { public void set(boolean v) { c.mouseTrackerExpanded = v; } },
            "Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } },
            false, null, null, 0
        ));
        if (c.mouseTrackerExpanded) {
            r.add(Row.selector("ks_mtStyle", "Mouse Tracker Style", new String[]{"Compact", "Half", "Full"}, "Compact",
                new StrGet() { public String get() { return c.mouseTrackerStyle; } }, new StrSet() { public void set(String v) { c.mouseTrackerStyle = v; } }, 1));
            r.add(Row.color("ks_mtCol", "Mouse Tracker Color", "#ffffffff", new StrGet() { public String get() { return c.mouseTrackerColor; } }, new StrSet() { public void set(String v) { c.mouseTrackerColor = v; } }, 1));
            r.add(Row.floatSlider("ks_mtDot", "Mouse Tracker Dot Size", 0.5f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.mouseTrackerDotSize; } }, new FloatSet() { public void set(float v) { c.mouseTrackerDotSize = v; } }, 1));
            r.add(Row.floatSlider("ks_mtSens", "Mouse Tracker Sensitivity", 0.25f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.mouseTrackerSensitivity; } }, new FloatSet() { public void set(float v) { c.mouseTrackerSensitivity = v; } }, 1));
            r.add(Row.toggleSingle("Track in Menus", false, new BoolGet() { public boolean get() { return c.trackInMenus; } }, new BoolSet() { public void set(boolean v) { c.trackInMenus = v; } }, 1));
        }
        r.add(Row.togglePair("Border", false, new BoolGet() { public boolean get() { return c.border; } }, new BoolSet() { public void set(boolean v) { c.border = v; } },
            "Rounded Corners", false, new BoolGet() { public boolean get() { return c.roundedCorners; } }, new BoolSet() { public void set(boolean v) { c.roundedCorners = v; } }, 0));
        r.add(Row.toggleSingleExp("Animate", false, new BoolGet() { public boolean get() { return c.animate; } }, new BoolSet() { public void set(boolean v) { c.animate = v; } },
            false, new BoolGet() { public boolean get() { return c.animateExpanded; } }, new BoolSet() { public void set(boolean v) { c.animateExpanded = v; } }, 0));
        if (c.animateExpanded) {
            r.add(Row.selector("ks_animType", "Animation Type", new String[]{"Stacked", "Replace"}, "Stacked", new StrGet() { public String get() { return c.animationType; } }, new StrSet() { public void set(String v) { c.animationType = v; } }, 1));
            r.add(Row.floatSlider("ks_animDur", "Animation Duration", 0.1f, 2.0f, 0.5f, new FloatGet() { public float get() { return c.animationDuration; } }, new FloatSet() { public void set(float v) { c.animationDuration = v; } }, 1));
        }
        r.add(Row.floatSlider("ks_bThick", "Border Thickness", 0.0f, 3.0f, 1.0f, new FloatGet() { public float get() { return c.borderThickness; } }, new FloatSet() { public void set(float v) { c.borderThickness = v; } }, 0));
        r.add(Row.floatSlider("ks_boxSz", "Box Size", 12.0f, 30.0f, 18.0f, new FloatGet() { public float get() { return c.boxSize; } }, new FloatSet() { public void set(float v) { c.boxSize = v; } }, 0));
        r.add(Row.color("ks_bCol", "Border Color", "#ffffffff", new StrGet() { public String get() { return c.borderColor; } }, new StrSet() { public void set(String v) { c.borderColor = v; } }, 0));
        r.add(Row.color("ks_tCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.textColor; } }, new StrSet() { public void set(String v) { c.textColor = v; } }, 0));
        r.add(Row.color("ks_tpCol", "Text Color (Pressed)", "#ff000000", new StrGet() { public String get() { return c.textColorPressed; } }, new StrSet() { public void set(String v) { c.textColorPressed = v; } }, 0));
        r.add(Row.color("ks_bgCol", "Background Color", "#6f000000", new StrGet() { public String get() { return c.bgColor; } }, new StrSet() { public void set(String v) { c.bgColor = v; } }, 0));
        r.add(Row.color("ks_bgpCol", "Background Color (Pressed)", "#6fffffff", new StrGet() { public String get() { return c.bgColorPressed; } }, new StrSet() { public void set(String v) { c.bgColorPressed = v; } }, 0));
        r.add(Row.intSlider("ks_fade", "Key Fade Delay", 0, 300, 75, new IntGet() { public int get() { return c.keyFadeDelay; } }, new IntSet() { public void set(int v) { c.keyFadeDelay = v; } }, 0));
        r.add(Row.floatSlider("ks_sbThick", "Spacebar Thickness", 0.5f, 2.5f, 1.0f, new FloatGet() { public float get() { return c.spacebarThickness; } }, new FloatSet() { public void set(float v) { c.spacebarThickness = v; } }, 0));
    }

    static void buildCoordinatesRows(List<Row> r, final ModuleConfigs.CoordinatesConfig c) {
        r.add(Row.floatSlider("co_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } }, new FloatSet() { public void set(float v) { c.scale = v; c.style.scale = v; syncScaleToHud("coordinates", v); } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "X Coordinate", false, new BoolGet() { public boolean get() { return c.showX; } }, new BoolSet() { public void set(boolean v) { c.showX = v; } },
            true, new BoolGet() { public boolean get() { return c.xExpanded; } }, new BoolSet() { public void set(boolean v) { c.xExpanded = v; } },
            "Y Coordinate", false, new BoolGet() { public boolean get() { return c.showY; } }, new BoolSet() { public void set(boolean v) { c.showY = v; } },
            true, new BoolGet() { public boolean get() { return c.yExpanded; } }, new BoolSet() { public void set(boolean v) { c.yExpanded = v; } }, 0
        ));
        if (c.xExpanded) {
            r.add(Row.toggleSingle("Show Label", false, new BoolGet() { public boolean get() { return c.xShowLabel; } }, new BoolSet() { public void set(boolean v) { c.xShowLabel = v; } }, 1));
            r.add(Row.color("co_xl", "Label Color", "#ffffffff", new StrGet() { public String get() { return c.xLabelColor; } }, new StrSet() { public void set(String v) { c.xLabelColor = v; } }, 1));
            r.add(Row.color("co_xt", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.xTextColor; } }, new StrSet() { public void set(String v) { c.xTextColor = v; } }, 1));
        }
        if (c.yExpanded) {
            r.add(Row.toggleSingle("Show Label", false, new BoolGet() { public boolean get() { return c.yShowLabel; } }, new BoolSet() { public void set(boolean v) { c.yShowLabel = v; } }, 1));
            r.add(Row.color("co_yl", "Label Color", "#ffffffff", new StrGet() { public String get() { return c.yLabelColor; } }, new StrSet() { public void set(String v) { c.yLabelColor = v; } }, 1));
            r.add(Row.color("co_yt", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.yTextColor; } }, new StrSet() { public void set(String v) { c.yTextColor = v; } }, 1));
        }
        r.add(Row.togglePairExp(
            "Z Coordinate", false, new BoolGet() { public boolean get() { return c.showZ; } }, new BoolSet() { public void set(boolean v) { c.showZ = v; } },
            true, new BoolGet() { public boolean get() { return c.zExpanded; } }, new BoolSet() { public void set(boolean v) { c.zExpanded = v; } },
            "C (Active Renderers)", false, new BoolGet() { public boolean get() { return c.showC; } }, new BoolSet() { public void set(boolean v) { c.showC = v; } },
            true, new BoolGet() { public boolean get() { return c.cExpanded; } }, new BoolSet() { public void set(boolean v) { c.cExpanded = v; } }, 0
        ));
        if (c.zExpanded) {
            r.add(Row.toggleSingle("Show Label", false, new BoolGet() { public boolean get() { return c.zShowLabel; } }, new BoolSet() { public void set(boolean v) { c.zShowLabel = v; } }, 1));
            r.add(Row.color("co_zl", "Label Color", "#ffffffff", new StrGet() { public String get() { return c.zLabelColor; } }, new StrSet() { public void set(String v) { c.zLabelColor = v; } }, 1));
            r.add(Row.color("co_zt", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.zTextColor; } }, new StrSet() { public void set(String v) { c.zTextColor = v; } }, 1));
        }
        if (c.cExpanded) {
            r.add(Row.toggleSingle("Show Label", false, new BoolGet() { public boolean get() { return c.cShowLabel; } }, new BoolSet() { public void set(boolean v) { c.cShowLabel = v; } }, 1));
            r.add(Row.color("co_cl", "Label Color", "#ffffffff", new StrGet() { public String get() { return c.cLabelColor; } }, new StrSet() { public void set(String v) { c.cLabelColor = v; } }, 1));
            r.add(Row.color("co_ct", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.cTextColor; } }, new StrSet() { public void set(String v) { c.cTextColor = v; } }, 1));
        }
        r.add(Row.togglePairExp(
            "Direction", false, new BoolGet() { public boolean get() { return c.showDirection; } }, new BoolSet() { public void set(boolean v) { c.showDirection = v; } },
            true, new BoolGet() { public boolean get() { return c.dirExpanded; } }, new BoolSet() { public void set(boolean v) { c.dirExpanded = v; } },
            "Biome", false, new BoolGet() { public boolean get() { return c.showBiome; } }, new BoolSet() { public void set(boolean v) { c.showBiome = v; } },
            true, new BoolGet() { public boolean get() { return c.biomeExpanded; } }, new BoolSet() { public void set(boolean v) { c.biomeExpanded = v; } }, 0
        ));
        if (c.dirExpanded) {
            r.add(Row.togglePair("Show Label", false, new BoolGet() { public boolean get() { return c.dirShowLabel; } }, new BoolSet() { public void set(boolean v) { c.dirShowLabel = v; } },
                "Show Cardinal Direction", false, new BoolGet() { public boolean get() { return c.dirShowCardinal; } }, new BoolSet() { public void set(boolean v) { c.dirShowCardinal = v; } }, 1));
            r.add(Row.toggleSingle("Show Direction Modification", false, new BoolGet() { public boolean get() { return c.dirShowMod; } }, new BoolSet() { public void set(boolean v) { c.dirShowMod = v; } }, 1));
            r.add(Row.color("co_dl", "Label Color", "#ffffffff", new StrGet() { public String get() { return c.dirLabelColor; } }, new StrSet() { public void set(String v) { c.dirLabelColor = v; } }, 1));
            r.add(Row.color("co_dt", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.dirTextColor; } }, new StrSet() { public void set(String v) { c.dirTextColor = v; } }, 1));
        }
        if (c.biomeExpanded) {
            r.add(Row.togglePair("Show Label", false, new BoolGet() { public boolean get() { return c.biomeShowLabel; } }, new BoolSet() { public void set(boolean v) { c.biomeShowLabel = v; } },
                "Use Preset Biome Colors", false, new BoolGet() { public boolean get() { return c.biomeUsePresetColors; } }, new BoolSet() { public void set(boolean v) { c.biomeUsePresetColors = v; } }, 1));
            r.add(Row.color("co_bl", "Label Color", "#ffffffff", new StrGet() { public String get() { return c.biomeLabelColor; } }, new StrSet() { public void set(String v) { c.biomeLabelColor = v; } }, 1));
            r.add(Row.color("co_bt", "Text Color", "#ffffffff", new StrGet() { public String get() { return c.biomeTextColor; } }, new StrSet() { public void set(String v) { c.biomeTextColor = v; } }, 1));
        }
        r.add(Row.selector("co_listMode", "List Mode", new String[]{"Horizontal", "Vertical"}, "Horizontal",
            new StrGet() { public String get() { return c.listMode; } }, new StrSet() { public void set(String v) { c.listMode = v; } }, 0));
        r.add(Row.togglePair("Text Shadow", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } },
            "Show While Typing", false, new BoolGet() { public boolean get() { return c.showWhileTyping; } }, new BoolSet() { public void set(boolean v) { c.showWhileTyping = v; } }, 0));
        r.add(Row.toggleSingleExp("Show Background", false, new BoolGet() { public boolean get() { return c.style.showBackground; } }, new BoolSet() { public void set(boolean v) { c.style.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return c.style.bgExpanded; } }, new BoolSet() { public void set(boolean v) { c.style.bgExpanded = v; } }, 0));
        if (c.style.bgExpanded) appendBackgroundRows(r, "co", c.style, 1);
        r.add(Row.keybind("co_copyKey", "Copy Coords To Clipboard", new StrGet() { public String get() { return c.copyKey; } }, new StrSet() { public void set(String v) { c.copyKey = v; } }, 0));
        r.add(Row.togglePairExp(
            "Decimal Coordinates", false, new BoolGet() { public boolean get() { return c.decimalCoords; } }, new BoolSet() { public void set(boolean v) { c.decimalCoords = v; } },
            false, new BoolGet() { public boolean get() { return c.decimalExpanded; } }, new BoolSet() { public void set(boolean v) { c.decimalExpanded = v; } },
            "Move each coordinate individually", false, new BoolGet() { public boolean get() { return c.moveIndividually; } }, new BoolSet() { public void set(boolean v) { c.moveIndividually = v; } },
            false, null, null, 0
        ));
        if (c.decimalExpanded) {
            r.add(Row.intSlider("co_decPl", "Decimal Places", 1, 4, 2, new IntGet() { public int get() { return c.decimalPlaces; } }, new IntSet() { public void set(int v) { c.decimalPlaces = v; } }, 1));
        }
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("co_bgCol", "Background Color", "#6f000000", new StrGet() { public String get() { return c.style.bgColor; } }, new StrSet() { public void set(String v) { c.style.bgColor = v; } }, 0));
        r.add(Row.color("co_bdCol", "Border Color", "#9f000000", new StrGet() { public String get() { return c.style.borderColor; } }, new StrSet() { public void set(String v) { c.style.borderColor = v; } }, 0));
    }

    static void buildDayCounterRows(List<Row> r, final ModuleConfigs.DayCounterConfig c) {
        final ModuleConfigs.HudStyleConfig st = c.style;
        r.add(Row.floatSlider("dc_scale", "Scale", 0.5f, 3.0f, 1.0f,
            new FloatGet() { public float get() { return st.scale; } }, new FloatSet() { public void set(float v) { st.scale = v; syncScaleToHud("day_counter", v); } }, 0));
        r.add(Row.section("SETTINGS", 0));
        r.add(Row.toggleSingle("Use Day Cycle Time", false, new BoolGet() { public boolean get() { return c.useDayCycleTime; } }, new BoolSet() { public void set(boolean v) { c.useDayCycleTime = v; } }, 0));
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePairExp(
            "Text Shadow", false, new BoolGet() { public boolean get() { return st.textShadow; } }, new BoolSet() { public void set(boolean v) { st.textShadow = v; } },
            false, null, null,
            "Show Background", false, new BoolGet() { public boolean get() { return st.showBackground; } }, new BoolSet() { public void set(boolean v) { st.showBackground = v; } },
            false, new BoolGet() { public boolean get() { return st.bgExpanded; } }, new BoolSet() { public void set(boolean v) { st.bgExpanded = v; } }, 0
        ));
        if (st.bgExpanded) appendBackgroundRows(r, "dc", st, 1);
        r.add(Row.section("COLOR", 0));
        r.add(Row.color("dc_textCol", "Text Color", "#ffffffff", new StrGet() { public String get() { return st.textColor; } }, new StrSet() { public void set(String v) { st.textColor = v; } }, 0));
    }
}