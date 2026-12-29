package dev.elistrr.com.hud;

public class HudElement {
    public static final float UNSET = -1.0f;
    private static final float CENTER_TOLERANCE = 1.5f;
    private static boolean anchorsAdopted = false;
    private final String moduleId;
    private final String label;
    private final String[] previewLines;
    private float nx;
    private float ny;
    private float anchorX = UNSET;
    private float anchorY = UNSET;
    private final float defaultNx;
    private final float defaultNy;
    private float scale;
    private final float baseW;
    private final float baseH;
    private boolean hasRenderBounds = false;
    private long renderedMs = 0L;
    private float renderX;
    private float renderY;
    private float renderW;
    private float renderH;
    private float renderScale = 1.0f;

    public HudElement(String moduleId, String label, String[] previewLines, float nx, float ny, float baseW, float baseH) {
        this.moduleId = moduleId;
        this.label = label;
        this.previewLines = previewLines;
        this.nx = nx;
        this.ny = ny;
        this.defaultNx = nx;
        this.defaultNy = ny;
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

    public static boolean consumeAnchorsAdopted() {
        boolean adopted = anchorsAdopted;
        anchorsAdopted = false;
        return adopted;
    }

    public float getAnchorX() {
        return anchorX;
    }

    public float getAnchorY() {
        return anchorY;
    }

    public void restorePosition(float nx, float ny, float anchorX, float anchorY) {
        this.nx = clamp(nx, 0.0f, 1.0f);
        this.ny = clamp(ny, 0.0f, 1.0f);
        this.anchorX = anchorX;
        this.anchorY = anchorY;
        this.hasRenderBounds = false;
    }

    public void resetPosition() {
        restorePosition(defaultNx, defaultNy, UNSET, UNSET);
    }

    public void setRenderedBounds(float x, float y, float w, float h) {
        this.hasRenderBounds = true;
        this.renderedMs = System.currentTimeMillis();
        this.renderX = x;
        this.renderY = y;
        this.renderW = Math.max(8.0f, w);
        this.renderH = Math.max(8.0f, h);
        this.renderScale = scale;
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
        return getX(scaledW, getRenderW());
    }

    public float getY(int scaledH) {
        return getY(scaledH, getRenderH());
    }

    public float getX(int scaledW, float w) {
        if (anchorX < 0.0f && hasRenderBounds && scaledW > 0) {
            anchorsAdopted = true;
            anchorHorizontally(clamp(nx * scaledW, 0.0f, Math.max(0.0f, scaledW - w)), w, scaledW);
        }
        return clamp(nx * scaledW - Math.max(0.0f, anchorX) * w, 0.0f, Math.max(0.0f, scaledW - w));
    }

    public float getY(int scaledH, float h) {
        if (anchorY < 0.0f && hasRenderBounds && scaledH > 0) {
            anchorsAdopted = true;
            anchorVertically(clamp(ny * scaledH, 0.0f, Math.max(0.0f, scaledH - h)), h, scaledH);
        }
        return clamp(ny * scaledH - Math.max(0.0f, anchorY) * h, 0.0f, Math.max(0.0f, scaledH - h));
    }

    public void setPosition(float x, float y, int scaledW, int scaledH) {
        if (scaledW <= 0 || scaledH <= 0) {
            return;
        }
        float w = getScaledRenderW();
        float h = getScaledRenderH();
        float cx = clamp(x, 0.0f, Math.max(0.0f, scaledW - w));
        float cy = clamp(y, 0.0f, Math.max(0.0f, scaledH - h));
        anchorHorizontally(cx, w, scaledW);
        anchorVertically(cy, h, scaledH);
        if (hasRenderBounds) {
            this.renderX = cx;
            this.renderY = cy;
        }
    }

    public float getScaledRenderW() {
        return hasRenderBounds ? renderW * scale / renderScale : getWidth();
    }

    public float getScaledRenderH() {
        return hasRenderBounds ? renderH * scale / renderScale : getHeight();
    }

    private void anchorHorizontally(float x, float w, int scaledW) {
        float center = x + w * 0.5f;
        float middle = scaledW * 0.5f;
        this.anchorX = Math.abs(center - middle) <= CENTER_TOLERANCE ? 0.5f : (center < middle ? 0.0f : 1.0f);
        this.nx = (x + w * anchorX) / scaledW;
    }

    private void anchorVertically(float y, float h, int scaledH) {
        this.anchorY = y + h * 0.5f > scaledH * 2.0f / 3.0f ? 1.0f : 0.0f;
        this.ny = (y + h * anchorY) / scaledH;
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