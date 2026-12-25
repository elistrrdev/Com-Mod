package dev.elistrr.com.hud;

public class HudElement {
    private final String moduleId;
    private final String label;
    private final String[] previewLines;
    private float nx;
    private float ny;
    private float scale;
    private final float baseW;
    private final float baseH;

    public HudElement(String moduleId, String label, String[] previewLines, float nx, float ny, float baseW, float baseH) {
        this.moduleId = moduleId;
        this.label = label;
        this.previewLines = previewLines;
        this.nx = nx;
        this.ny = ny;
        this.scale = 1.0f;
        this.baseW = baseW;
        this.baseH = baseH;
    }

    public String getModuleId() {
        return moduleId;
    }

    public String getLabel() {
        return label;
    }

    public String[] getPreviewLines() {
        return previewLines;
    }

    public float getScale() {
        return scale;
    }

    public void setScale(float scale) {
        this.scale = Math.max(0.5f, Math.min(3.0f, scale));
    }

    public float getWidth() {
        return baseW * scale;
    }

    public float getHeight() {
        return baseH * scale;
    }

    public float getX(int scaledW) {
        float maxX = Math.max(0.0f, scaledW - getWidth());
        return clamp(nx * scaledW, 0.0f, maxX);
    }

    public float getY(int scaledH) {
        float maxY = Math.max(0.0f, scaledH - getHeight());
        return clamp(ny * scaledH, 0.0f, maxY);
    }

    public void setPosition(float x, float y, int scaledW, int scaledH) {
        float maxX = Math.max(0.0f, scaledW - getWidth());
        float maxY = Math.max(0.0f, scaledH - getHeight());
        float cx = clamp(x, 0.0f, maxX);
        float cy = clamp(y, 0.0f, maxY);
        this.nx = scaledW > 0 ? cx / scaledW : 0.0f;
        this.ny = scaledH > 0 ? cy / scaledH : 0.0f;
    }

    public boolean hit(int mx, int my, int scaledW, int scaledH) {
        float x = getX(scaledW);
        float y = getY(scaledH);
        return mx >= x && mx <= x + getWidth() && my >= y && my <= y + getHeight();
    }

    private static float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }
}