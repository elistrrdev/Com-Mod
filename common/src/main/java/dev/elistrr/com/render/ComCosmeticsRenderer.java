package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.cosmetics.CosmeticPreview;
import dev.elistrr.com.cosmetics.CosmeticTextures;
import dev.elistrr.com.cosmetics.Cosmetics;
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
    private static float yaw = BACK_YAW;
    private static float pitch = PITCH;

    private ComCosmeticsRenderer() {
    }

    static int getTab() {
        return tab;
    }

    static void setTab(int next) {
        if (tab == next) {
            return;
        }
        tab = next;
        scrollY = 0.0f;
        SCROLL.stop();
        yaw = next == Cosmetics.HATS ? FRONT_YAW : (next == Cosmetics.WINGS ? WINGS_YAW : BACK_YAW);
        pitch = PITCH;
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
        mouseReleased();
        SCROLL.stop();
    }

    static void mouseReleased() {
        draggingBar = false;
        turning = false;
    }

    static void handleWheel(int wheel) {
        scrollY = SCROLL.wheel(scrollY, wheel, 40.0f, maxScrollY);
    }

    static void renderPreview(float x, float y, float w, float h, float scaledW, float scaledH, int displayW, int displayH, int mx, int my) {
        if (turning) {
            yaw += (mx - turnX) * 1.4f;
            pitch = ComModGuiRenderer.clamp(pitch + (my - turnY) * 0.7f, -35.0f, 50.0f);
            turnX = mx;
            turnY = my;
        }
        overPreview = ComCursor.hover(turning || inside(mx, my, x, y, w, h));
        float shownYaw = Motion.follow("cosmetics yaw", yaw, !turning);
        float shownPitch = Motion.follow("cosmetics pitch", pitch, !turning);
        ComGL.enableScissorF(x, y, w, h, scaledW, scaledH, displayW, displayH);
        float size = Motion.follow("cosmetics size", Cosmetics.worn(Cosmetics.WINGS) == null ? 5.0f : 3.1f);
        CosmeticPreview.draw(x + w * 0.5f, y + h * 0.5f + (Cosmetics.worn(Cosmetics.HATS) == null ? 0.0f : 4.0f), size, shownYaw, shownPitch, ComGL.getFade());
        ComGL.disableScissor();
    }

    static void render(float x, float y, float w, float h, float scaledW, float scaledH, int displayW, int displayH, int mx, int my) {
        ComUi.searchField(mx, my, x, y, w - BAR_SPACE, SEARCH_H, searchText, searchFocused, searchSelectedAll, "search...", 7.2f);

        List<Cosmetics.Item> items = Cosmetics.find(tab, searchText);
        float listY = y + SEARCH_H + GAP;
        float listH = h - SEARCH_H - GAP;
        float tileW = tileWidth(w);
        float tileH = tileHeight(tileW);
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

    static void clickPreview(int mx, int my) {
        turning = true;
        turnX = mx;
        turnY = my;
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
        if (!inside(mx, my, x, listY, w - BAR_SPACE, listH)) {
            return true;
        }
        float tileW = tileWidth(w);
        float tileH = tileHeight(tileW);
        List<Cosmetics.Item> items = Cosmetics.find(tab, searchText);
        for (int i = 0; i < items.size(); i++) {
            if (inside(mx, my, x + i % COLUMNS * (tileW + GAP), listY + i / COLUMNS * (tileH + GAP) - scrollY, tileW, tileH)) {
                Cosmetics.toggle(items.get(i));
                return true;
            }
        }
        return true;
    }

    static boolean handleKeyTyped(char typedChar, int keyCode) {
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