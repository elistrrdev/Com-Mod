package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.opengl.GL11;

import java.util.Locale;

public final class ComboReachState {
    private static final long COMBO_TIMEOUT_MS = 3000L;
    private static final long CONFIRM_MS = 1000L;
    private static final Mc.F HURT_TIME = Mc.f("pr.au", "sv.ax");
    private static final long REACH_TIMEOUT_MS = 2500L;

    private static int comboCount = 0;
    private static int lastTargetId = Integer.MIN_VALUE;
    private static long lastComboHitMs = 0L;
    private static int lastPlayerHurtTime = 0;
    private static Object attacked = null;
    private static int attackedId = Integer.MIN_VALUE;
    private static int attackedHurtTime = 0;
    private static long attackedMs = 0L;
    private static long shownReach = -1L;
    private static String shownReachText = "";

    private static double lastReach = 0.0;
    private static long lastReachMs = 0L;

    private static boolean hasHighlightPlayer = false;
    private static double hlMinX, hlMinY, hlMinZ, hlMaxX, hlMaxY, hlMaxZ;

    private ComboReachState() {
    }

    public static void recordAttack(Object target, int targetId, double reachDist) {
        long now = System.currentTimeMillis();
        if (reachDist > 0.0 && reachDist < 12.0) {
            lastReach = reachDist;
            lastReachMs = now;
        }
        if (target != attacked) {
            attacked = target;
            attackedId = targetId;
            attackedHurtTime = HURT_TIME.getInt(target);
        }
        attackedMs = now;
    }

    static void forgetWorld() {
        attacked = null;
    }

    private static void confirmHit() {
        if (attacked == null) {
            return;
        }
        long now = System.currentTimeMillis();
        int hurtTime = HURT_TIME.getInt(attacked);
        if (hurtTime > attackedHurtTime && now - attackedMs <= CONFIRM_MS) {
            comboCount = attackedId == lastTargetId && now - lastComboHitMs <= COMBO_TIMEOUT_MS ? comboCount + 1 : 1;
            lastTargetId = attackedId;
            lastComboHitMs = now;
        }
        attackedHurtTime = hurtTime;
        if (now - attackedMs > COMBO_TIMEOUT_MS) {
            attacked = null;
        }
    }

    public static void updateHurtTime(int hurtTime) {
        confirmHit();
        if (hurtTime > lastPlayerHurtTime) {
            comboCount = 0;
            lastTargetId = Integer.MIN_VALUE;
            lastComboHitMs = 0L;
        }
        lastPlayerHurtTime = hurtTime;
    }

    public static void tickTimeout() {
        long now = System.currentTimeMillis();
        if (comboCount > 0 && (now - lastComboHitMs) > COMBO_TIMEOUT_MS) {
            comboCount = 0;
            lastTargetId = Integer.MIN_VALUE;
        }
        if (lastReach > 0.0 && (now - lastReachMs) > REACH_TIMEOUT_MS) {
            lastReach = 0.0;
        }
    }

    public static void clearHighlight() {
        hasHighlightPlayer = false;
    }

    public static void setHighlightBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        hasHighlightPlayer = true;
        hlMinX = minX;
        hlMinY = minY;
        hlMinZ = minZ;
        hlMaxX = maxX;
        hlMaxY = maxY;
        hlMaxZ = maxZ;
    }

    public static int getComboCount(boolean preview) {
        tickTimeout();
        if (preview && comboCount == 0) {
            return 3;
        }
        return comboCount;
    }

    public static String getComboText(boolean preview) {
        int c = getComboCount(preview);
        if (c == 0) {
            return "0 hits";
        }
        return c == 1 ? "1 hit" : (c + " hits");
    }

    public static double getReach(boolean preview) {
        tickTimeout();
        if (preview && lastReach <= 0.0001) {
            return 2.94;
        }
        return lastReach;
    }

    public static String getReachText(boolean preview) {
        ModuleConfigs.ReachDisplayConfig cfg = ComRuntime.getModuleConfigs().reachDisplay;
        double r = getReach(preview);
        long wanted = Math.round(r * 100.0) * 2L + (cfg.reverseOrder ? 1L : 0L);
        if (wanted != shownReach) {
            shownReach = wanted;
            String num = String.format(Locale.US, "%.2f", Double.valueOf(r));
            shownReachText = cfg.reverseOrder ? ("blocks " + num) : (num + " blocks");
        }
        return shownReachText;
    }

    public static boolean shouldHideReach(boolean preview) {
        if (preview) {
            return false;
        }
        return ComRuntime.getModuleConfigs().reachDisplay.hideZeroBlocks && getReach(false) <= 0.0001;
    }

    public static void renderHighlightWorld(double camX, double camY, double camZ) {
        if (!hasHighlightPlayer || !ComRuntime.isModuleEnabled("reach_display")) {
            return;
        }
        ModuleConfigs.ReachDisplayConfig cfg = ComRuntime.getModuleConfigs().reachDisplay;
        if (!cfg.highlightPlayersInRange) {
            return;
        }
        int argb = HudRenderer.parseArgb(cfg.highlightColor, 0x4D00FF00);
        float a = ((argb >>> 24) & 0xFF) / 255.0f;
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;
        if (a <= 0.01f) {
            return;
        }
        double x1 = hlMinX - camX - 0.02;
        double y1 = hlMinY - camY - 0.02;
        double z1 = hlMinZ - camZ - 0.02;
        double x2 = hlMaxX - camX + 0.02;
        double y2 = hlMaxY - camY + 0.02;
        double z2 = hlMaxZ - camZ + 0.02;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);
        GL11.glColor4f(r, g, b, a);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex3d(x1, y1, z1); GL11.glVertex3d(x2, y1, z1); GL11.glVertex3d(x2, y1, z2); GL11.glVertex3d(x1, y1, z2);
        GL11.glVertex3d(x1, y2, z1); GL11.glVertex3d(x1, y2, z2); GL11.glVertex3d(x2, y2, z2); GL11.glVertex3d(x2, y2, z1);
        GL11.glVertex3d(x1, y1, z1); GL11.glVertex3d(x1, y2, z1); GL11.glVertex3d(x2, y2, z1); GL11.glVertex3d(x2, y1, z1);
        GL11.glVertex3d(x1, y1, z2); GL11.glVertex3d(x2, y1, z2); GL11.glVertex3d(x2, y2, z2); GL11.glVertex3d(x1, y2, z2);
        GL11.glVertex3d(x1, y1, z1); GL11.glVertex3d(x1, y1, z2); GL11.glVertex3d(x1, y2, z2); GL11.glVertex3d(x1, y2, z1);
        GL11.glVertex3d(x2, y1, z1); GL11.glVertex3d(x2, y2, z1); GL11.glVertex3d(x2, y2, z2); GL11.glVertex3d(x2, y1, z2);
        GL11.glEnd();
        GL11.glPopAttrib();
    }
}