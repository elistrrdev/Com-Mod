package dev.elistrr.com.module;

public class ModuleMeta {
    private final String id;
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private final boolean implemented;
    private boolean enabled;
    private boolean favorite;

    public ModuleMeta(String id, String name, String description, ModuleCategory category, boolean implemented) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.implemented = implemented;
        this.enabled = false;
        this.favorite = false;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ModuleCategory getCategory() {
        return category;
    }

    public boolean isImplemented() {
        return implemented;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }
}