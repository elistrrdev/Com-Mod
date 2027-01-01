package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.cosmetics.CosmeticPreview;
import dev.elistrr.com.cosmetics.CosmeticTextures;
import dev.elistrr.com.cosmetics.Cosmetics;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.List;

final class ComCosmeticsRenderer {
    static final String[] TABS = {"CAPES", "WINGS", "HATS"};
    static final float TAB_W = 46.0f;
    static final float PREVIEW_W = 140.0f;

    private static final int COLUMNS = 5;
    private static final float GAP = 5.0f;
    private static final float SEARCH_H = 14.0f;
    private static final float NAME_H = 12.0f;
    private static final float NAME_SIZE = 5.8f;
    private static final float BAR_SPACE = 6.0f;
    private static final float BACK_YAW = 152.0f;
    private static final float WINGS_YAW = 168.0f;
    private static final float FRONT_YAW = -28.0f;
    private static final float PITCH = 12.0f;
    private static final float MAX_PITCH = 80.0f;
    private static final float GRAB_RADIUS = 6.0f;
    private static final float POP_W = 158.0f;
    private static final float POP_H = 44.0f;
    private static final float TRACK_X = 56.0f;
    private static final float TRACK_W = 78.0f;
    private static final SmoothScroll SCROLL = new SmoothScroll();

    private static int tab = Cosmetics.CAPES;
    private static String searchText = "";
    private static boolean searchFocused = false;
    private static boolean searchSelectedAll = false;
    private static float scrollY = 0.0f;
    private static float maxScrollY = 0.0f;
    private static boolean draggingBar = false;
    private static float barOffset = 0.0f;
    private static float thumbY = 0.0f;
    private static float thumbH = 0.0f;
    private static boolean turning = false;
    private static boolean overPreview = false;
    private static int turnX = 0;
    private static int turnY = 0;
    private static Cosmetics.Item adjusted = null;
    private static boolean draggingValue = false;
    private static float yaw = BACK_YAW;
    private static float pitch = PITCH;
    private static float shownYaw = BACK_YAW;
    private static float shownPitch = PITCH;

    private ComCosmeticsRenderer() {
    }

    static int getTab() {
        return tab;
    }

    static void setTab(int next) {
        if (tab == next) {
            return;
        }
        closeAdjust();
        tab = next;
        scrollY = 0.0f;
        SCROLL.stop();
        float side = next == Cosmetics.HATS ? FRONT_YAW : (next == Cosmetics.WINGS ? WINGS_YAW : BACK_YAW);
        yaw = side + Math.round((yaw - side) / 360.0f) * 360.0f;
        pitch = PITCH;
    }

    static boolean isAdjusting() {
        return adjusted != null;
    }

    static boolean isOverPreview() {
        return overPreview;
    }

    static boolean isCapturingInput() {
        return searchFocused;
    }

    static void resetFocus() {
        searchFocused = false;
        searchSelectedAll = false;
        closeAdjust();
        mouseReleased();
        SCROLL.stop();
    }

    static void mouseReleased() {
        if (draggingValue) {
            draggingValue = false;
            Cosmetics.save();
        }
        draggingBar = false;
        turning = false;
    }

    static void handleWheel(int wheel) {
        if (adjusted == null) {
            scrollY = SCROLL.wheel(scrollY, wheel, 40.0f, maxScrollY);
        }
    }

    static void renderPreview(float x, float y, float w, float h, float scaledW, float scaledH, int displayW, int displayH, int mx, int my) {
        Cosmetics.Item hat = shown(Cosmetics.HATS);
        Cosmetics.Item wings = shown(Cosmetics.WINGS);
        float size = Motion.follow("cosmetics size", wings == null ? 5.0f : CosmeticPreview.fitting(w, wings));
        if (turning) {
            int nextX = Mouse.getX();
            int nextY = Mouse.getY();
            float degrees = (float) Math.toDegrees(scaledW / displayW / (size * GRAB_RADIUS));
            yaw -= (nextX - turnX) * degrees;
            pitch = ComModGuiRenderer.clamp(pitch - (nextY - turnY) * degrees, -MAX_PITCH, MAX_PITCH);
            turnX = nextX;
            turnY = nextY;
        }
        overPreview = ComCursor.hover(turning || inside(mx, my, x, y, w, h));
        shownYaw = Motion.follow("cosmetics yaw", yaw, !turning);
        shownPitch = Motion.follow("cosmetics pitch", pitch, !turning);
        ComGL.enableScissorF(x, y, w, h, scaledW, scaledH, displayW, displayH);
        CosmeticPreview.draw(x + w * 0.5f, y + h * 0.5f + (hat == null ? 0.0f : 4.0f), size, shownYaw, shownPitch, ComGL.getFade(), hat, wings);
        ComGL.disableScissor();
    }

    private static Cosmetics.Item shown(int kind) {
        return adjusted != null && adjusted.kind == kind ? adjusted : Cosmetics.worn(kind);
    }

    static void render(float x, float y, float w, float h, float scaledW, float scaledH, int displayW, int displayH, int mx, int my) {
        ComUi.searchField(mx, my, x, y, w - BAR_SPACE, SEARCH_H, searchText, searchFocused, searchSelectedAll, "search...", 7.2f);

        List<Cosmetics.Item> items = Cosmetics.find(tab, searchText);
        float listY = y + SEARCH_H + GAP;
        float listH = h - SEARCH_H - GAP;
        float tileW = tileWidth(w);
        float tileH = tileHeight(tileW);
        CosmeticTextures.fitThumbs(tileW * displayW / scaledW);
        int rows = (items.size() + COLUMNS - 1) / COLUMNS;
        float totalH = Math.max(0.0f, rows * (tileH + GAP) - GAP);
        maxScrollY = Math.max(0.0f, totalH - listH);
        scrollY = ComModGuiRenderer.clamp(SCROLL.update(scrollY, maxScrollY), 0.0f, maxScrollY);
        dragBar(listY, listH, totalH, my);

        ComGL.enableScissorF(x, listY, w - BAR_SPACE, listH, scaledW, scaledH, displayW, displayH);
        float away = Motion.enter("cosmetics tab", tab, false);
        float fade = ComGL.beginGroup(Motion.shown(away), away * ComUi.PAGE_SLIDE, 0.0f);
        try {
            if (items.isEmpty()) {
                ComFont.regular().drawCenteredString("No cosmetics match your search.", x + (w - BAR_SPACE) * 0.5f, listY + listH * 0.4f, 7.6f, 0xFF9CA6B8);
            }
            boolean overList = inside(mx, my, x, listY, w - BAR_SPACE, listH);
            int first = (int) (scrollY / (tileH + GAP)) * COLUMNS;
            for (int i = first; i < items.size(); i++) {
                float ty = listY + i / COLUMNS * (tileH + GAP) - scrollY;
                if (ty > listY + listH) {
                    break;
                }
                float tx = x + i % COLUMNS * (tileW + GAP);
                drawTile(items.get(i), tx, ty, tileW, tileH, ComCursor.hover(overList && inside(mx, my, tx, ty, tileW, tileH)));
            }
        } finally {
            ComGL.endGroup(fade);
        }
        ComGL.disableScissor();

        if (maxScrollY > 1.0f) {
            float barX = x + w - 2.5f;
            boolean hover = ComCursor.hover(inside(mx, my, barX - 3.0f, thumbY, 8.5f, thumbH));
            ComUi.scrollbar(barX, listY, listH, thumbY, thumbH, draggingBar || hover);
        }
    }

    private static void dragBar(float listY, float listH, float totalH, int my) {
        if (maxScrollY <= 1.0f) {
            draggingBar = false;
            thumbH = 0.0f;
            return;
        }
        thumbH = Math.max(18.0f, listH * listH / totalH);
        float travel = Math.max(1.0f, listH - thumbH);
        if (draggingBar) {
            scrollY = ComModGuiRenderer.clamp((my - barOffset - listY) / travel, 0.0f, 1.0f) * maxScrollY;
        }
        thumbY = listY + scrollY / maxScrollY * travel;
    }

    private static void drawTile(Cosmetics.Item item, float x, float y, float w, float h, boolean hover) {
        boolean worn = Cosmetics.isWorn(item);
        float pictureH = h - NAME_H;
        ComGL.drawRoundedRectCorners(x, y, w, pictureH, 3.0f, 3.0f, 0.0f, 0.0f, hover ? 0xFF39404B : 0xFF2A2F37);
        drawPicture(item, x, y, w, pictureH);
        int bar = worn ? (hover ? ComUi.ACCENT_HOVER : ComConstants.COLOR_ACCENT) : (hover ? ComUi.BUTTON_HOVER : ComUi.BUTTON);
        ComGL.drawRoundedRectCorners(x, y + pictureH, w, NAME_H, 0.0f, 0.0f, 3.0f, 3.0f, bar);
        int color = worn ? ComUi.TEXT_ON_ACCENT : (hover ? 0xFFFFFFFF : ComUi.BUTTON_TEXT);
        float size = Math.max(4.9f, Math.min(NAME_SIZE, NAME_SIZE * (w - 4.0f) / Math.max(1.0f, ComFont.semibold().getWidth(item.name, NAME_SIZE))));
        ComFont.semibold().drawCenteredString(ComUi.fit(ComFont.semibold(), item.name, w - 4.0f, size), x + w * 0.5f, y + pictureH + (NAME_H - size) * 0.5f, size, color);
    }

    private static void drawPicture(Cosmetics.Item item, float x, float y, float w, float h) {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        try {
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            CosmeticTextures.Texture texture = CosmeticTextures.bindThumb(item);
            if (texture == null) {
                return;
            }
            ComGL.color(0xFFFFFFFF);
            if (item.kind == Cosmetics.CAPES) {
                roundedPicture(x, y, w, h, 3.0f);
                return;
            }
            float scale = Math.min((w - 6.0f) / texture.width, (h - 6.0f) / texture.height);
            float pw = texture.width * scale;
            float ph = texture.height * scale;
            roundedPicture(x + (w - pw) * 0.5f, y + (h - ph) * 0.5f, pw, ph, 0.0f);
        } finally {
            GL11.glPopAttrib();
        }
    }

    private static void roundedPicture(float x, float y, float w, float h, float radius) {
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        corner(x, y, w, h, w * 0.5f, h * 0.5f);
        corner(x, y, w, h, 0.0f, h);
        for (int i = 0; i <= 6; i++) {
            double a = Math.PI * 0.5 * i / 6.0;
            corner(x, y, w, h, radius - radius * (float) Math.cos(a), radius - radius * (float) Math.sin(a));
        }
        for (int i = 6; i >= 0; i--) {
            double a = Math.PI * 0.5 * i / 6.0;
            corner(x, y, w, h, w - radius + radius * (float) Math.cos(a), radius - radius * (float) Math.sin(a));
        }
        corner(x, y, w, h, w, h);
        corner(x, y, w, h, 0.0f, h);
        GL11.glEnd();
    }

    private static void corner(float x, float y, float w, float h, float dx, float dy) {
        GL11.glTexCoord2f(dx / w, dy / h);
        GL11.glVertex2f(x + dx, y + dy);
    }

    static void clickPreview() {
        turning = true;
        turnX = Mouse.getX();
        turnY = Mouse.getY();
        yaw = shownYaw;
        pitch = shownPitch;
        searchFocused = false;
    }

    static boolean mouseClicked(float x, float y, float w, float h, int mx, int my) {
        searchFocused = inside(mx, my, x, y, w - BAR_SPACE, SEARCH_H);
        searchSelectedAll = false;
        if (searchFocused) {
            return true;
        }
        float listY = y + SEARCH_H + GAP;
        float listH = h - SEARCH_H - GAP;
        if (thumbH > 0.0f && inside(mx, my, x + w - 5.5f, listY, 8.5f, listH)) {
            if (my < thumbY || my > thumbY + thumbH) {
                barOffset = thumbH * 0.5f;
            } else {
                barOffset = my - thumbY;
            }
            draggingBar = true;
            SCROLL.stop();
            return true;
        }
        Cosmetics.Item item = itemAt(x, y, w, h, mx, my);
        if (item != null) {
            Cosmetics.toggle(item);
        }
        return true;
    }

    static void renderAdjust(float px, float py, float pw, float ph, int mx, int my) {
        if (adjusted == null) {
            return;
        }
        float away = Motion.enter("cosmetics adjust", adjusted.id.hashCode() & 0xFFFF, true);
        float shown = Motion.shown(away);
        float fade = ComGL.beginGroup(shown, 0.0f, 0.0f);
        ComGL.drawRoundedRectCorners(px + PREVIEW_W, py, pw - PREVIEW_W, ph, 0.0f, 0.0f, 6.0f, 0.0f, 0xA016191E);
        ComGL.endGroup(fade);
        fade = ComGL.beginGroup(shown, 0.0f, Math.abs(away) * 6.0f);
        try {
            drawAdjust(px + (pw - POP_W) * 0.5f, py + (ph - POP_H) * 0.5f, mx, my);
        } finally {
            ComGL.endGroup(fade);
        }
    }

    private static void drawAdjust(float x, float y, int mx, int my) {
        if (draggingValue) {
            slide(x, mx);
        }
        float value = Cosmetics.value(adjusted);
        float rowY = y + 24.0f;
        ComUi.popup(x, y, POP_W, POP_H);
        ComFont.semibold().drawString(ComUi.fit(ComFont.semibold(), adjusted.name, POP_W - 30.0f, 7.6f), x + 8.0f, y + 7.0f, 7.6f, 0xFFFFFFFF);
        boolean overClose = ComCursor.hover(inside(mx, my, x + POP_W - 17.0f, y + 4.0f, 13.0f, 13.0f));
        ComGL.drawCloseIcon(x + POP_W - 10.5f, y + 10.5f, 2.4f, 1.0f, overClose ? 0xFFFFFFFF : 0xFFB0B8C5);
        ComFont.medium().drawString(adjusted.kind == Cosmetics.WINGS ? "Size" : "Height", x + 8.0f, rowY + 2.0f, 6.9f, 0xFFE3E8F0);
        ComFont.medium().drawRightString(String.format("%.2f", value), x + TRACK_X - 7.0f, rowY + 2.4f, 6.4f, 0xFFB7C0CE);
        ComUi.slider(x + TRACK_X, rowY + 5.3f, TRACK_W, Cosmetics.share(adjusted));
        if (Cosmetics.isChanged(adjusted)) {
            boolean overReset = ComCursor.hover(inside(mx, my, x + POP_W - 17.0f, rowY, 13.0f, 13.0f));
            ComGL.drawResetIcon(x + POP_W - 10.5f, rowY + 6.4f, 3.6f, overReset ? 0xFFFFFFFF : 0xFFB0B8C5);
        }
    }

    private static void slide(float x, int mx) {
        Cosmetics.setShare(adjusted, ComModGuiRenderer.clamp((mx - x - TRACK_X) / TRACK_W, 0.0f, 1.0f));
    }

    static boolean clickAdjust(float px, float py, float pw, float ph, int mx, int my) {
        if (adjusted == null) {
            return false;
        }
        float x = px + (pw - POP_W) * 0.5f;
        float y = py + (ph - POP_H) * 0.5f;
        float rowY = y + 24.0f;
        if (!inside(mx, my, x, y, POP_W, POP_H)) {
            if (inside(mx, my, px, py, PREVIEW_W, ph)) {
                return false;
            }
            closeAdjust();
        } else if (inside(mx, my, x + POP_W - 17.0f, y + 4.0f, 13.0f, 13.0f)) {
            closeAdjust();
        } else if (Cosmetics.isChanged(adjusted) && inside(mx, my, x + POP_W - 17.0f, rowY, 13.0f, 13.0f)) {
            Cosmetics.reset(adjusted);
            Cosmetics.save();
        } else if (inside(mx, my, x + TRACK_X - 4.0f, rowY, TRACK_W + 8.0f, 13.0f)) {
            draggingValue = true;
            slide(x, mx);
        }
        return true;
    }

    private static void closeAdjust() {
        if (adjusted != null) {
            mouseReleased();
            Cosmetics.releaseUnworn(adjusted);
            adjusted = null;
        }
    }

    static void rightClicked(float x, float y, float w, float h, int mx, int my) {
        Cosmetics.Item item = adjusted == null && Cosmetics.isAdjustable(tab) ? itemAt(x, y, w, h, mx, my) : null;
        if (item != null) {
            UiSound.click();
            searchFocused = false;
            adjusted = item;
        }
    }

    private static Cosmetics.Item itemAt(float x, float y, float w, float h, int mx, int my) {
        float listY = y + SEARCH_H + GAP;
        if (!inside(mx, my, x, listY, w - BAR_SPACE, h - SEARCH_H - GAP)) {
            return null;
        }
        float tileW = tileWidth(w);
        float tileH = tileHeight(tileW);
        List<Cosmetics.Item> items = Cosmetics.find(tab, searchText);
        for (int i = 0; i < items.size(); i++) {
            if (inside(mx, my, x + i % COLUMNS * (tileW + GAP), listY + i / COLUMNS * (tileH + GAP) - scrollY, tileW, tileH)) {
                return items.get(i);
            }
        }
        return null;
    }

    static boolean handleKeyTyped(char typedChar, int keyCode) {
        if (adjusted != null && keyCode == 1) {
            closeAdjust();
            return true;
        }
        if (!searchFocused) {
            return false;
        }
        if (TextInput.isSelectAll(keyCode)) {
            searchSelectedAll = !searchText.isEmpty();
        } else if (keyCode == 1 || keyCode == 28 || keyCode == 156) {
            searchFocused = false;
            searchSelectedAll = false;
        } else if (keyCode == 14 || keyCode == 211) {
            search(searchSelectedAll ? "" : TextInput.erase(searchText));
        } else if (typedChar >= 32 && typedChar <= 126 && (searchSelectedAll || searchText.length() < 24)) {
            search(searchSelectedAll ? String.valueOf(typedChar) : searchText + typedChar);
        }
        return true;
    }

    private static void search(String text) {
        searchText = text;
        searchSelectedAll = false;
        scrollY = 0.0f;
        SCROLL.stop();
    }

    private static float tileWidth(float w) {
        return (w - BAR_SPACE - GAP * (COLUMNS - 1)) / COLUMNS;
    }

    private static float tileHeight(float tileW) {
        return (tab == Cosmetics.CAPES ? tileW * 1.6f : tileW * 0.84f) + NAME_H;
    }

    private static boolean inside(int mx, int my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}