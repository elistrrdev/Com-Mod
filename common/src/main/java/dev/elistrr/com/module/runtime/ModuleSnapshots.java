package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import org.lwjgl.input.Keyboard;

import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;
import java.util.List;

public final class ModuleSnapshots {
    public interface ItemIconDrawer {
        void draw(Object nativeStack, float x, float y, float scale, boolean showGlint);
    }

    public interface SoundPlayer {
        void play(String soundName, float volume);
    }

    public interface LiveCrosshairUpdater {
        void update();
    }

    public static final class PotionEntry {
        public int id;
        public String name = "";
        public int amplifier;
        public int durationTicks;
        public int maxDurationTicks;
        public int liquidColor = 0xFFFFFFFF;
        public boolean isBad;
        public boolean permanent;
    }

    public static final class ScoreboardLine {
        public String text = "";
        public int score;
    }

    public static final class ItemSlot {
        public boolean present;
        public String name = "";
        public int count;
        public boolean damageable;
        public int damage;
        public int maxDamage;
        public boolean unbreakable;
        public boolean hasGlint;
        public Object nativeStack;
        public String icon;
    }

    public static final ItemSlot[] ARMOR_SLOTS = new ItemSlot[]{
        new ItemSlot(), new ItemSlot(), new ItemSlot(), new ItemSlot(), new ItemSlot()
    };

    public static int totalArmor = 0;
    public static int protectionLevel = 0;
    public static boolean inventoryOpen = false;
    public static boolean chatOpen = false;

    public static double posX = 0.0;
    public static double posY = 64.0;
    public static double posZ = 0.0;
    public static float yaw = 0.0f;
    public static float pitch = 0.0f;
    public static String biomeName = "Plains";
    public static String cRenderers = "0/0";

    public static long totalWorldTime = 0L;
    public static long worldDayTime = 0L;
    private static long lastDayTime = -1L;
    private static int trackedCycleDays = 1;

    public static int targetKind = 0;
    public static float playerHealth = 20.0f;
    public static float playerMaxHealth = 20.0f;
    public static float bowPull = 0.0f;
    public static float swingProgress = 0.0f;
    public static boolean isSpectator = false;
    public static int thirdPersonView = 0;

    public static boolean keyW = false;
    public static boolean keyA = false;
    public static boolean keyS = false;
    public static boolean keyD = false;
    public static boolean keySpace = false;
    public static boolean keyLmb = false;
    public static boolean keyRmb = false;
    public static boolean lmbTapped = false;
    public static boolean rmbTapped = false;
    private static boolean lmbFromMenu = false;
    private static boolean rmbFromMenu = false;
    public static String labelW = "W";
    public static String labelA = "A";
    public static String labelS = "S";
    public static String labelD = "D";
    public static float mouseDotX = 0.0f;
    public static float mouseDotY = 0.0f;
    private static long lastMouseUpdateNanos = 0L;
    private static boolean hasLastAngles = false;
    private static float lastTrackYaw = 0.0f;
    private static float lastTrackPitch = 0.0f;

    public static float[] keyFade = new float[7];
    private static long lastKeyFadeNanos = 0L;

    public static ItemIconDrawer itemIconDrawer = null;
    public static SoundPlayer soundPlayer = null;
    public static LiveCrosshairUpdater liveCrosshairUpdater = null;

    public static final List<PotionEntry> ACTIVE_POTIONS = new ArrayList<PotionEntry>();
    public static final java.util.Map<Integer, Integer> POTION_MAX_DURATIONS = new java.util.HashMap<Integer, Integer>();
    public static final List<ScoreboardLine> SCOREBOARD_LINES = new ArrayList<ScoreboardLine>();
    public static String scoreboardTitle = "";
    public static Runnable menuScoreboard = null;
    public static boolean scoreboardHiddenByKey = false;
    private static boolean scoreboardToggleWasDown = false;
    public static long scoreboardNoticeUntilMs = 0L;
    public static String scoreboardNoticeText = "";

    public static String activeTitle = "";
    public static String activeSubtitle = "";
    public static float activeTitleAlpha = 0.0f;
    public static boolean tabListOpen = false;

    public static int rawPingMs = 0;
    public static int displayPingMs = 0;
    public static int pingSpikeLevel = 0;
    private static long lastPingSampleMs = 0L;
    private static final List<Integer> pingHistory = new ArrayList<Integer>();

    private static boolean copyKeyWasDown = false;
    private static final boolean[] lowAlertSent = new boolean[5];
    public static long breakAlertUntilMs = 0L;
    public static String breakAlertActiveText = "";

    private ModuleSnapshots() {
    }

    public static void updateDayRollover(long total, long dayTime) {
        totalWorldTime = total;
        if (lastDayTime >= 0L && dayTime < lastDayTime && (lastDayTime - dayTime) > 1000L) {
            trackedCycleDays++;
            ComDebug.log("day_counter rollover -> day " + trackedCycleDays);
        }
        lastDayTime = dayTime;
        worldDayTime = dayTime;
    }

    public static int getDisplayDay() {
        ModuleConfigs.DayCounterConfig cfg = ComRuntime.getModuleConfigs().dayCounter;
        if (cfg.useDayCycleTime) {
            return Math.max(1, trackedCycleDays);
        }
        return (int) (Math.max(0L, totalWorldTime) / 24000L) + 1;
    }

    public static void updateMouseTracker(int dx, int dy, boolean inGui) {
        ModuleConfigs.KeyStrokesConfig cfg = ComRuntime.getModuleConfigs().keyStrokes;
        long now = System.nanoTime();
        float dt = lastMouseUpdateNanos == 0L ? 0.016f : Math.min(0.1f, Math.max(0.001f, (now - lastMouseUpdateNanos) / 1_000_000_000.0f));
        lastMouseUpdateNanos = now;

        if (!inGui) {
            if (hasLastAngles) {
                float dYaw = yaw - lastTrackYaw;
                float dPitch = pitch - lastTrackPitch;
                float sens = 0.9f * cfg.mouseTrackerSensitivity;
                mouseDotX += dYaw * sens;
                mouseDotY += dPitch * sens;
            }
            lastTrackYaw = yaw;
            lastTrackPitch = pitch;
            hasLastAngles = true;
            if (dx != 0 || dy != 0) {
                float sens = 0.35f * cfg.mouseTrackerSensitivity;
                mouseDotX += dx * sens;
                mouseDotY -= dy * sens;
            }
        } else {
            hasLastAngles = false;
            if (cfg.trackInMenus) {
                float sens = 0.35f * cfg.mouseTrackerSensitivity;
                mouseDotX += dx * sens;
                mouseDotY -= dy * sens;
            }
        }
        float maxR = 14.0f;
        mouseDotX = Math.max(-maxR, Math.min(maxR, mouseDotX));
        mouseDotY = Math.max(-maxR, Math.min(maxR, mouseDotY));
        float decay = (float) Math.exp(-8.5f * dt);
        mouseDotX *= decay;
        mouseDotY *= decay;
        if (Math.abs(mouseDotX) < 0.05f) mouseDotX = 0.0f;
        if (Math.abs(mouseDotY) < 0.05f) mouseDotY = 0.0f;
    }

    public static void updateMouseButtons(boolean playing, boolean lmbDown, boolean rmbDown) {
        lmbFromMenu = lmbDown && (lmbFromMenu || !playing);
        rmbFromMenu = rmbDown && (rmbFromMenu || !playing);
        keyLmb = playing && !lmbFromMenu && (lmbDown || lmbTapped);
        keyRmb = playing && !rmbFromMenu && (rmbDown || rmbTapped);
        lmbTapped = false;
        rmbTapped = false;
    }

    public static void updateKeyFades() {
        long now = System.nanoTime();
        float dt = lastKeyFadeNanos == 0L ? 0.016f : Math.min(0.1f, Math.max(0.001f, (now - lastKeyFadeNanos) / 1_000_000_000.0f));
        lastKeyFadeNanos = now;
        int delayMs = ComRuntime.getModuleConfigs().keyStrokes.keyFadeDelay;
        float speed = delayMs <= 0 ? 100.0f : (1000.0f / delayMs);
        boolean[] down = {keyW, keyA, keyS, keyD, keySpace, keyLmb, keyRmb};
        for (int i = 0; i < 7; i++) {
            float target = down[i] ? 1.0f : 0.0f;
            float diff = target - keyFade[i];
            float step = speed * dt;
            if (Math.abs(diff) <= step) {
                keyFade[i] = target;
            } else {
                keyFade[i] += Math.signum(diff) * step;
            }
        }
    }

    public static void checkCopyCoordsKey(boolean inWorldNoGui) {
        if (!ComRuntime.isModuleEnabled("coordinates")) {
            copyKeyWasDown = false;
            return;
        }
        String keyName = ComRuntime.getModuleConfigs().coordinates.copyKey;
        if (keyName == null || keyName.trim().isEmpty() || "NONE".equalsIgnoreCase(keyName.trim())) {
            copyKeyWasDown = false;
            return;
        }
        int code = Keyboard.getKeyIndex(keyName.trim().toUpperCase());
        boolean down = inWorldNoGui && code > 0 && Keyboard.isKeyDown(code);
        if (down && !copyKeyWasDown) {
            ModuleConfigs.CoordinatesConfig cfg = ComRuntime.getModuleConfigs().coordinates;
            String text = cfg.decimalCoords
                ? String.format("%." + cfg.decimalPlaces + "f %." + cfg.decimalPlaces + "f %." + cfg.decimalPlaces + "f", Double.valueOf(posX), Double.valueOf(posY), Double.valueOf(posZ))
                : ((int) Math.floor(posX) + " " + (int) Math.floor(posY) + " " + (int) Math.floor(posZ));
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
                ComDebug.log("coordinates copied: " + text);
            } catch (Throwable ex) {
                ComDebug.log("coordinates copy error: " + ex);
            }
        }
        copyKeyWasDown = down;
    }

    public static void checkScoreboardToggleKey(boolean inWorldNoGui) {
        if (!ComRuntime.isModuleEnabled("scoreboard")) {
            scoreboardToggleWasDown = false;
            return;
        }
        ModuleConfigs.ScoreboardConfig cfg = ComRuntime.getModuleConfigs().scoreboard;
        String keyName = cfg.toggleKey;
        if (keyName == null || keyName.trim().isEmpty() || "NONE".equalsIgnoreCase(keyName.trim())) {
            scoreboardToggleWasDown = false;
            return;
        }
        int code = Keyboard.getKeyIndex(keyName.trim().toUpperCase());
        boolean down = inWorldNoGui && code > 0 && Keyboard.isKeyDown(code);
        if (down && !scoreboardToggleWasDown) {
            scoreboardHiddenByKey = !scoreboardHiddenByKey;
            ComDebug.log("scoreboard toggle key -> hidden=" + scoreboardHiddenByKey);
            if (cfg.displayToggleMessage) {
                scoreboardNoticeText = scoreboardHiddenByKey ? "Scoreboard Hidden" : "Scoreboard Shown";
                scoreboardNoticeUntilMs = System.currentTimeMillis() + 1800L;
            }
        }
        scoreboardToggleWasDown = down;
    }

    public static void checkBreakAlerts() {
        if (!ComRuntime.isModuleEnabled("armor_status")) {
            return;
        }
        ModuleConfigs.ArmorStatusConfig cfg = ComRuntime.getModuleConfigs().armorStatus;
        for (int i = 1; i < 5; i++) {
            ItemSlot slot = ARMOR_SLOTS[i];
            if (!slot.present || !slot.damageable || slot.unbreakable || slot.maxDamage <= 0) {
                lowAlertSent[i] = false;
                continue;
            }
            int remaining = slot.maxDamage - slot.damage;
            float pct = (remaining * 100.0f) / slot.maxDamage;
            if (pct <= 15.0f && !lowAlertSent[i]) {
                lowAlertSent[i] = true;
                ComDebug.log("armor_status low durability alert slot=" + i + " item=" + slot.name + " rem=" + remaining);
                if (!"None".equalsIgnoreCase(cfg.breakAlertSound) && soundPlayer != null && cfg.breakAlertVolume > 0) {
                    soundPlayer.play(cfg.breakAlertSound, cfg.breakAlertVolume / 100.0f * ComRuntime.getProfiles().getActiveProfile().settings.comSoundsVolume / 100.0f);
                }
                if (cfg.breakAlertSubtitle && cfg.breakAlertText != null && !cfg.breakAlertText.isEmpty()) {
                    breakAlertActiveText = cfg.breakAlertText;
                    breakAlertUntilMs = System.currentTimeMillis() + (long) (cfg.breakAlertDuration * 1000.0f);
                }
            } else if (pct > 25.0f) {
                lowAlertSent[i] = false;
            }
        }
    }

    public static String getCardinalDirection(float yawDeg) {
        float norm = ((yawDeg % 360.0f) + 360.0f) % 360.0f;
        if (norm >= 337.5f || norm < 22.5f) return "S";
        if (norm < 67.5f) return "SW";
        if (norm < 112.5f) return "W";
        if (norm < 157.5f) return "NW";
        if (norm < 202.5f) return "N";
        if (norm < 247.5f) return "NE";
        if (norm < 292.5f) return "E";
        return "SE";
    }

    public static String getModX(float yawDeg) {
        String d = getCardinalDirection(yawDeg);
        if (d.contains("E")) return "+";
        if (d.contains("W")) return "-";
        return "";
    }

    public static String getModZ(float yawDeg) {
        String d = getCardinalDirection(yawDeg);
        if (d.contains("S")) return "+";
        if (d.contains("N")) return "-";
        return "";
    }

    public static void updatePing(int latestMs) {
        rawPingMs = Math.max(0, latestMs);
        ModuleConfigs.PingConfig cfg = ComRuntime.getModuleConfigs().ping;
        long now = System.currentTimeMillis();
        long intervalMs = Math.max(1, cfg.updateIntervalSec) * 1000L;
        if (lastPingSampleMs != 0L && (now - lastPingSampleMs) < intervalMs) {
            return;
        }
        lastPingSampleMs = now;
        pingHistory.add(Integer.valueOf(rawPingMs));
        int maxSamples = Math.max(2, cfg.averagingUpdates);
        while (pingHistory.size() > maxSamples) {
            pingHistory.remove(0);
        }
        int avg = 0;
        for (int i = 0; i < pingHistory.size(); i++) {
            avg += pingHistory.get(i).intValue();
        }
        avg = pingHistory.isEmpty() ? rawPingMs : (avg / pingHistory.size());
        displayPingMs = "Averaged".equalsIgnoreCase(cfg.pingMode) ? avg : rawPingMs;
        if (cfg.detectPingSpikes && pingHistory.size() >= 2 && avg > 0) {
            float pctDiff = ((rawPingMs - avg) * 100.0f) / avg;
            if (pctDiff >= cfg.largeThresholdPct) {
                pingSpikeLevel = 2;
            } else if (pctDiff >= cfg.mediumThresholdPct) {
                pingSpikeLevel = 1;
            } else {
                pingSpikeLevel = 0;
            }
        } else {
            pingSpikeLevel = 0;
        }
    }
}