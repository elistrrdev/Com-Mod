package dev.elistrr.com.render;

import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.hud.HudElement;
import dev.elistrr.com.module.runtime.HudRenderer;

import java.util.List;

final class SettingRows {
    private SettingRows() {
    }

    enum RowType {
        SECTION,
        TOGGLE_SINGLE,
        TOGGLE_PAIR,
        SLIDER,
        COLOR,
        KEYBIND,
        TEXT_INPUT,
        SELECTOR,
        CROSSHAIR_PREVIEW,
        CROSSHAIR_TABS,
        CROSSHAIR_PRESETS,
        CROSSHAIR_GRID,
        ITEM_PICKER,
        NOTE
    }

    interface BoolGet {
        boolean get();
    }

    interface BoolSet {
        void set(boolean v);
    }

    interface IntGet {
        int get();
    }

    interface IntSet {
        void set(int v);
    }

    interface FloatGet {
        float get();
    }

    interface FloatSet {
        void set(float v);
    }

    interface StrGet {
        String get();
    }

    interface StrSet {
        void set(String v);
    }

    static void syncScaleToHud(String id, float scale) {
        HudElement el = HudRenderer.findElement(id);
        if (el != null) {
            el.setScale(scale);
        }
    }

    static void appendBackgroundRows(List<Row> r, String prefix, final ModuleConfigs.HudStyleConfig st, int indent) {
        r.add(Row.togglePair(
            "Static Background Width", false, new BoolGet() { public boolean get() { return st.staticWidth; } }, new BoolSet() { public void set(boolean v) { st.staticWidth = v; } },
            "Static Background Height", false, new BoolGet() { public boolean get() { return st.staticHeight; } }, new BoolSet() { public void set(boolean v) { st.staticHeight = v; } },
            indent
        ));
        r.add(Row.intSlider(prefix + "_bgW", "Background Width", 20, 120, 56,
            new IntGet() { public int get() { return st.bgWidth; } },
            new IntSet() { public void set(int v) { st.bgWidth = v; } },
            indent
        ));
        r.add(Row.intSlider(prefix + "_bgH", "Background Height", 8, 40, 18,
            new IntGet() { public int get() { return st.bgHeight; } },
            new IntSet() { public void set(int v) { st.bgHeight = v; } },
            indent
        ));
        r.add(Row.togglePairExp(
            "Border", false, new BoolGet() { public boolean get() { return st.border; } }, new BoolSet() { public void set(boolean v) { st.border = v; } },
            false, new BoolGet() { public boolean get() { return st.borderExpanded; } }, new BoolSet() { public void set(boolean v) { st.borderExpanded = v; } },
            "Rounded Corners", false, new BoolGet() { public boolean get() { return st.roundedCorners; } }, new BoolSet() { public void set(boolean v) { st.roundedCorners = v; } },
            false, null, null,
            indent
        ));
        if (st.borderExpanded) {
            r.add(Row.floatSlider(prefix + "_bThick", "Border Thickness", 0.0f, 3.0f, 0.5f,
                new FloatGet() { public float get() { return st.borderThickness; } },
                new FloatSet() { public void set(float v) { st.borderThickness = v; } },
                indent + 1
            ));
            r.add(Row.color(prefix + "_bCol", "Border Color", "#9f000000",
                new StrGet() { public String get() { return st.borderColor; } },
                new StrSet() { public void set(String v) { st.borderColor = v; } },
                indent + 1
            ));
        }
        r.add(Row.color(prefix + "_bgCol", "Background Color", "#6f000000",
            new StrGet() { public String get() { return st.bgColor; } },
            new StrSet() { public void set(String v) { st.bgColor = v; } },
            indent
        ));
    }

    static boolean hit(int mx, int my, float x, float y, float w, float h) {
        return ComCursor.hover(mx >= x && mx <= x + w && my >= y && my <= y + h);
    }

    static final class Row {
        RowType type;
        String id;
        String label;
        String rightLabel;
        String placeholder;
        int indent;
        boolean badge17;
        boolean rightBadge17;
        boolean expandGear;
        boolean rightExpandGear;
        BoolGet boolGet;
        BoolSet boolSet;
        BoolGet rightBoolGet;
        BoolSet rightBoolSet;
        BoolGet expandGet;
        BoolSet expandSet;
        BoolGet rightExpandGet;
        BoolSet rightExpandSet;
        IntGet intGet;
        IntSet intSet;
        FloatGet floatGet;
        FloatSet floatSet;
        StrGet strGet;
        StrSet strSet;
        String[] options;
        ModuleConfigs.CrosshairStyle crossStyle;
        float min;
        float max;
        boolean isFloat;
        int defaultInt;
        float defaultFloat;
        String defaultStr;

        static Row note(String text) {
            Row r = new Row();
            r.type = RowType.NOTE;
            r.label = text;
            return r;
        }

        static Row section(String title, int indent) {
            Row r = new Row();
            r.type = RowType.SECTION;
            r.label = title;
            r.indent = indent;
            return r;
        }

        static Row toggleSingle(String label, boolean badge17, BoolGet get, BoolSet set, int indent) {
            Row r = new Row();
            r.type = RowType.TOGGLE_SINGLE;
            r.label = label;
            r.badge17 = badge17;
            r.boolGet = get;
            r.boolSet = set;
            r.indent = indent;
            return r;
        }

        static Row toggleSingleExp(String label, boolean badge17, BoolGet get, BoolSet set, boolean gear, BoolGet expGet, BoolSet expSet, int indent) {
            Row r = toggleSingle(label, badge17, get, set, indent);
            r.expandGear = gear;
            r.expandGet = expGet;
            r.expandSet = expSet;
            return r;
        }

        static Row togglePair(String lLabel, boolean l17, BoolGet lGet, BoolSet lSet, String rLabel, boolean r17, BoolGet rGet, BoolSet rSet, int indent) {
            Row r = new Row();
            r.type = RowType.TOGGLE_PAIR;
            r.label = lLabel;
            r.badge17 = l17;
            r.boolGet = lGet;
            r.boolSet = lSet;
            r.rightLabel = rLabel;
            r.rightBadge17 = r17;
            r.rightBoolGet = rGet;
            r.rightBoolSet = rSet;
            r.indent = indent;
            return r;
        }

        static Row togglePairExp(
            String lLabel, boolean l17, BoolGet lGet, BoolSet lSet, boolean lGear, BoolGet lExpGet, BoolSet lExpSet,
            String rLabel, boolean r17, BoolGet rGet, BoolSet rSet, boolean rGear, BoolGet rExpGet, BoolSet rExpSet,
            int indent
        ) {
            Row r = togglePair(lLabel, l17, lGet, lSet, rLabel, r17, rGet, rSet, indent);
            r.expandGear = lGear;
            r.expandGet = lExpGet;
            r.expandSet = lExpSet;
            r.rightExpandGear = rGear;
            r.rightExpandGet = rExpGet;
            r.rightExpandSet = rExpSet;
            return r;
        }

        static Row intSlider(String id, String label, int min, int max, int def, IntGet get, IntSet set, int indent) {
            Row r = new Row();
            r.type = RowType.SLIDER;
            r.id = id;
            r.label = label;
            r.min = min;
            r.max = max;
            r.isFloat = false;
            r.defaultInt = def;
            r.intGet = get;
            r.intSet = set;
            r.indent = indent;
            return r;
        }

        static Row floatSlider(String id, String label, float min, float max, float def, FloatGet get, FloatSet set, int indent) {
            Row r = new Row();
            r.type = RowType.SLIDER;
            r.id = id;
            r.label = label;
            r.min = min;
            r.max = max;
            r.isFloat = true;
            r.defaultFloat = def;
            r.floatGet = get;
            r.floatSet = set;
            r.indent = indent;
            return r;
        }

        static Row color(String id, String label, String def, StrGet get, StrSet set, int indent) {
            Row r = new Row();
            r.type = RowType.COLOR;
            r.id = id;
            r.label = label;
            r.defaultStr = def;
            r.strGet = get;
            r.strSet = set;
            r.indent = indent;
            return r;
        }

        static Row keybind(String id, String label, StrGet get, StrSet set, int indent) {
            Row r = new Row();
            r.type = RowType.KEYBIND;
            r.id = id;
            r.label = label;
            r.strGet = get;
            r.strSet = set;
            r.indent = indent;
            return r;
        }

        static Row textInput(String id, String label, String placeholder, StrGet get, StrSet set, int indent) {
            Row r = new Row();
            r.type = RowType.TEXT_INPUT;
            r.id = id;
            r.label = label;
            r.placeholder = placeholder;
            r.strGet = get;
            r.strSet = set;
            r.indent = indent;
            return r;
        }

        static Row selector(String id, String label, String[] options, String def, StrGet get, StrSet set, int indent) {
            Row r = new Row();
            r.type = RowType.SELECTOR;
            r.id = id;
            r.label = label;
            r.options = options;
            r.defaultStr = def;
            r.strGet = get;
            r.strSet = set;
            r.indent = indent;
            return r;
        }

        static Row crosshair(RowType type, ModuleConfigs.CrosshairStyle style, int indent) {
            Row r = new Row();
            r.type = type;
            r.crossStyle = style;
            r.indent = indent;
            return r;
        }
    }
}