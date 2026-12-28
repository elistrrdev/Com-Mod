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
    private boolean hasRenderBounds = false;
    private long renderedMs = 0L;
    private float renderX;
    private float renderY;
    private float renderW;
    private float renderH;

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

    public float getNx() {
        return nx;
    }

    public float getNy() {
        return ny;
    }

    public void setNormalizedPos(float nx, float ny) {
        this.nx = clamp(nx, 0.0f, 1.0f);
        this.ny = clamp(ny, 0.0f, 1.0f);
    }

    public void setRenderedBounds(float x, float y, float w, float h) {
        this.hasRenderBounds = true;
        this.renderedMs = System.currentTimeMillis();
        this.renderX = x;
        this.renderY = y;
        this.renderW = Math.max(8.0f, w);
        this.renderH = Math.max(8.0f, h);
    }

    public void clearRenderedBounds() {
        this.hasRenderBounds = false;
    }

    public boolean wasRenderedRecently() {
        return hasRenderBounds && System.currentTimeMillis() - renderedMs < 1500L;
    }

    public boolean hasRenderedBounds() {
        return hasRenderBounds;
    }

    public float getRenderX(int scaledW) {
        return hasRenderBounds ? renderX : getX(scaledW);
    }

    public float getRenderY(int scaledH) {
        return hasRenderBounds ? renderY : getY(scaledH);
    }

    public float getRenderW() {
        return hasRenderBounds ? renderW : getWidth();
    }

    public float getRenderH() {
        return hasRenderBounds ? renderH : getHeight();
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
        float w = hasRenderBounds ? renderW : getWidth();
        float maxX = Math.max(0.0f, scaledW - w);
        return clamp(nx * scaledW, 0.0f, maxX);
    }

    public float getY(int scaledH) {
        float h = hasRenderBounds ? renderH : getHeight();
        float maxY = Math.max(0.0f, scaledH - h);
        return clamp(ny * scaledH, 0.0f, maxY);
    }

    public void setPosition(float x, float y, int scaledW, int scaledH) {
        float w = hasRenderBounds ? renderW : getWidth();
        float h = hasRenderBounds ? renderH : getHeight();
        float maxX = Math.max(0.0f, scaledW - w);
        float maxY = Math.max(0.0f, scaledH - h);
        float cx = clamp(x, 0.0f, maxX);
        float cy = clamp(y, 0.0f, maxY);
        this.nx = scaledW > 0 ? cx / scaledW : 0.0f;
        this.ny = scaledH > 0 ? cy / scaledH : 0.0f;
        if (hasRenderBounds) {
            this.renderX = cx;
            this.renderY = cy;
        }
    }

    public boolean hit(int mx, int my, int scaledW, int scaledH) {
        float x = getRenderX(scaledW);
        float y = getRenderY(scaledH);
        float w = getRenderW();
        float h = getRenderH();
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }
}