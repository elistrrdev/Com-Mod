package dev.elistrr.com.render;

import dev.elistrr.com.ComConstants;
import dev.elistrr.com.animation.RingAnimator;

public final class ComStartMenuRenderer {
    public enum Action {
        NONE,
        SINGLEPLAYER,
        MULTIPLAYER,
        OPTIONS,
        LANGUAGE,
        QUIT
    }

    private static final float TOP_BAR_H = 26.0f;

    private ComStartMenuRenderer() {
    }

    public static void render(
        int scaledW,
        int scaledH,
        int displayW,
        int displayH,
        int mouseX,
        int mouseY,
        String username
    ) {
        float uiScale = computeUiScale(displayH);
        float uiW = displayW > 0 ? (displayW / uiScale) : scaledW;
        float uiH = displayH > 0 ? (displayH / uiScale) : scaledH;
        float mx = scaledW > 0 ? (mouseX * uiW / scaledW) : mouseX;
        float my = scaledH > 0 ? (mouseY * uiH / scaledH) : mouseY;

        ComGL.beginOverlayF(uiW, uiH, displayW, displayH);
        ComGL.blurCurrentFramebufferF(displayW, displayH, uiW, uiH);
        ComGL.drawRect(0.0f, 0.0f, uiW, uiH, 0x380E1014);

        float gapDeg = RingAnimator.getGapAngleDegrees(System.currentTimeMillis());
        Layout l = computeLayout(uiW, uiH);

        ComGL.drawRect(0.0f, 0.0f, uiW, TOP_BAR_H, 0xBC101216);
        ComGL.drawRect(0.0f, TOP_BAR_H, uiW, 1.0f, 0x22FFFFFF);

        float smallCx = 16.0f;
        float smallCy = TOP_BAR_H * 0.5f;
        ComGL.drawOscillatingRing(smallCx, smallCy, 8.2f, 1.3f, 0.0f, ComConstants.COLOR_ACCENT);
        ComGL.drawLogo(smallCx, smallCy, 10.5f, ComConstants.COLOR_ACCENT);
        ComFont.semibold().drawString(ComConstants.NAME, 29.0f, (TOP_BAR_H - 12.0f) * 0.5f, 12.0f, 0xFFFFFFFF);

        boolean hoverOptions = hit(mx, my, l.optionsX, l.optionsY, l.optionsW, l.optionsH);
        if (hoverOptions) {
            ComGL.drawRoundedRect(l.optionsX, l.optionsY, l.optionsW, l.optionsH, 3.0f, 0x26FFFFFF);
        }
        ComFont.medium().drawCenteredString(
            "OPTIONS",
            l.optionsX + l.optionsW * 0.5f,
            l.optionsY + (l.optionsH - 8.5f) * 0.5f,
            8.5f,
            hoverOptions ? 0xFFFFFFFF : 0xCCD5D9E2
        );

        String displayName = (username == null || username.trim().isEmpty()) ? "Player" : username.trim();
        float nameW = ComFont.medium().getWidth(displayName, 8.5f);
        float badgeW = Math.max(76.0f, 22.0f + nameW + 10.0f);
        float badgeH = 16.0f;
        float badgeX = l.closeX - 5.0f - badgeW;
        float badgeY = (TOP_BAR_H - badgeH) * 0.5f;
        ComGL.drawRoundedRect(badgeX, badgeY, badgeW, badgeH, 2.5f, 0xC825282E);
        ComGL.drawRoundedOutline(badgeX, badgeY, badgeW, badgeH, 2.5f, 0.8f, 0x33FFFFFF);
        float avSize = 11.0f;
        float avX = badgeX + 3.0f;
        float avY = badgeY + (badgeH - avSize) * 0.5f;
        if (!ComGL.drawAvatar(avX, avY, avSize)) {
            ComGL.drawRoundedRect(avX, avY, avSize, avSize, 1.5f, ComConstants.COLOR_ACCENT_DARK);
            String initial = displayName.substring(0, 1).toUpperCase();
            ComFont.semibold().drawCenteredString(initial, avX + avSize * 0.5f, avY + 1.0f, 8.5f, 0xFFFFFFFF);
        }
        ComFont.medium().drawString(
            displayName,
            avX + avSize + 5.0f,
            badgeY + (badgeH - 8.5f) * 0.5f,
            8.5f,
            0xFFF0F2F5
        );

        boolean hoverClose = hit(mx, my, l.closeX, l.closeY, l.closeW, l.closeH);
        ComGL.drawRoundedRect(l.closeX, l.closeY, l.closeW, l.closeH, 2.5f, hoverClose ? 0xE6C23B52 : 0xC825282E);
        ComGL.drawRoundedOutline(l.closeX, l.closeY, l.closeW, l.closeH, 2.5f, 0.8f, hoverClose ? 0x80FFFFFF : 0x33FFFFFF);
        ComGL.drawCloseIcon(l.closeX + l.closeW * 0.5f, l.closeY + l.closeH * 0.5f, 3.2f, 1.25f, 0xFFFFFFFF);

        ComGL.drawRect(l.cardX, l.cardY, l.cardW, l.cardH, 0x521B1E23);

        float logoCx = l.cardX + l.cardW * 0.5f;
        float logoCy = l.cardY + 52.0f;
        ComGL.drawOscillatingRing(logoCx, logoCy, 32.0f, 3.0f, gapDeg, ComConstants.COLOR_ACCENT);
        ComGL.drawLogo(logoCx, logoCy, 42.0f, ComConstants.COLOR_ACCENT);

        drawCenterButton(l.spX, l.spY, l.spW, l.spH, "SINGLEPLAYER", hit(mx, my, l.spX, l.spY, l.spW, l.spH));
        drawCenterButton(l.mpX, l.mpY, l.mpW, l.mpH, "MULTIPLAYER", hit(mx, my, l.mpX, l.mpY, l.mpW, l.mpH));

        String modVer = System.getProperty("com.mod.version");
        if (modVer == null || modVer.trim().isEmpty()) {
            modVer = ComConstants.VERSION;
        }
        String leftFooter = ComConstants.NAME + " (" + modVer + ")";
        ComFont.medium().drawString(leftFooter, 6.0f, uiH - 13.0f, 9.0f, 0xE0FFFFFF);
        ComFont.medium().drawRightString(ComConstants.COPYRIGHT_LINE, uiW - 6.0f, uiH - 13.0f, 9.0f, 0xE0FFFFFF);

        boolean hoverLang = hit(mx, my, l.langX, l.langY, l.langW, l.langH);
        ComGL.drawRoundedRect(l.langX, l.langY, l.langW, l.langH, 2.5f, hoverLang ? 0xD8353941 : 0x80202329);
        ComGL.drawGlobeIcon(l.langX + l.langW * 0.5f, l.langY + l.langH * 0.5f, 5.2f, 1.0f, hoverLang ? 0xFFFFFFFF : 0xDDE5E8EE);

        ComGL.endOverlay();
    }

    private static void drawCenterButton(float x, float y, float w, float h, String label, boolean hover) {
        int bg = hover ? ComConstants.COLOR_BUTTON_HOVER : ComConstants.COLOR_BUTTON_DARK;
        int border = hover ? 0x45FFFFFF : 0x22FFFFFF;
        ComGL.drawRoundedRect(x, y, w, h, 3.0f, bg);
        ComGL.drawRoundedOutline(x, y, w, h, 3.0f, 0.7f, border);
        ComFont.medium().drawCenteredString(
            label,
            x + w * 0.5f,
            y + (h - 9.0f) * 0.5f,
            9.0f,
            hover ? 0xFFFFFFFF : 0xFFE5E8EE
        );
    }

    public static Action handleClick(int scaledW, int scaledH, int displayW, int displayH, int mouseX, int mouseY, int button) {
        if (button != 0) {
            return Action.NONE;
        }
        float uiScale = computeUiScale(displayH);
        float uiW = displayW > 0 ? (displayW / uiScale) : scaledW;
        float uiH = displayH > 0 ? (displayH / uiScale) : scaledH;
        float mx = scaledW > 0 ? (mouseX * uiW / scaledW) : mouseX;
        float my = scaledH > 0 ? (mouseY * uiH / scaledH) : mouseY;
        Layout l = computeLayout(uiW, uiH);
        if (hit(mx, my, l.spX, l.spY, l.spW, l.spH)) {
            return Action.SINGLEPLAYER;
        }
        if (hit(mx, my, l.mpX, l.mpY, l.mpW, l.mpH)) {
            return Action.MULTIPLAYER;
        }
        if (hit(mx, my, l.optionsX, l.optionsY, l.optionsW, l.optionsH)) {
            return Action.OPTIONS;
        }
        if (hit(mx, my, l.langX, l.langY, l.langW, l.langH)) {
            return Action.LANGUAGE;
        }
        if (hit(mx, my, l.closeX, l.closeY, l.closeW, l.closeH)) {
            return Action.QUIT;
        }
        return Action.NONE;
    }

    private static float computeUiScale(int displayH) {
        if (displayH >= 400) {
            return 2.0f;
        }
        return Math.max(1.0f, displayH / 360.0f);
    }

    private static boolean hit(float mx, float my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static Layout computeLayout(float scaledW, float scaledH) {
        float cardW = 166.0f;
        float cardH = 158.0f;
        float cardX = (scaledW - cardW) * 0.5f;
        float cardY = (scaledH - cardH) * 0.5f + 6.0f;

        float btnW = 120.0f;
        float btnH = 16.0f;
        float btnX = cardX + (cardW - btnW) * 0.5f;
        float spY = cardY + 102.0f;
        float mpY = spY + btnH + 7.0f;

        float optionsX = 29.0f + ComFont.semibold().getWidth(ComConstants.NAME, 12.0f) + 12.0f;
        float optionsW = 46.0f;
        float optionsH = 16.0f;
        float optionsY = (TOP_BAR_H - optionsH) * 0.5f;

        float closeW = 16.0f;
        float closeH = 16.0f;
        float closeX = scaledW - 6.0f - closeW;
        float closeY = (TOP_BAR_H - closeH) * 0.5f;

        float langW = 18.0f;
        float langH = 16.0f;
        float langX = (scaledW - langW) * 0.5f;
        float langY = scaledH - langH;

        return new Layout(cardX, cardY, cardW, cardH, btnX, spY, btnW, btnH, btnX, mpY, btnW, btnH, optionsX, optionsY, optionsW, optionsH, closeX, closeY, closeW, closeH, langX, langY, langW, langH);
    }

    private static final class Layout {
        final float cardX, cardY, cardW, cardH;
        final float spX, spY, spW, spH;
        final float mpX, mpY, mpW, mpH;
        final float optionsX, optionsY, optionsW, optionsH;
        final float closeX, closeY, closeW, closeH;
        final float langX, langY, langW, langH;

        Layout(
            float cardX, float cardY, float cardW, float cardH,
            float spX, float spY, float spW, float spH,
            float mpX, float mpY, float mpW, float mpH,
            float optionsX, float optionsY, float optionsW, float optionsH,
            float closeX, float closeY, float closeW, float closeH,
            float langX, float langY, float langW, float langH
        ) {
            this.cardX = cardX;
            this.cardY = cardY;
            this.cardW = cardW;
            this.cardH = cardH;
            this.spX = spX;
            this.spY = spY;
            this.spW = spW;
            this.spH = spH;
            this.mpX = mpX;
            this.mpY = mpY;
            this.mpW = mpW;
            this.mpH = mpH;
            this.optionsX = optionsX;
            this.optionsY = optionsY;
            this.optionsW = optionsW;
            this.optionsH = optionsH;
            this.closeX = closeX;
            this.closeY = closeY;
            this.closeW = closeW;
            this.closeH = closeH;
            this.langX = langX;
            this.langY = langY;
            this.langW = langW;
            this.langH = langH;
        }
    }
}