package dev.elistrr.com.module;

public enum ModuleCategory {
    ALL("ALL"),
    HUD("HUD"),
    SERVER("SERVER"),
    MECHANIC("MECHANIC");

    private final String label;

    ModuleCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}