package dev.elistrr.com.config;

public class ModuleConfigs {
    public Visuals17Config visuals17 = new Visuals17Config();
    public FpsConfig fps = new FpsConfig();
    public CpsConfig cps = new CpsConfig();
    public ToggleSprintSneakConfig toggleSprintSneak = new ToggleSprintSneakConfig();
    public ZoomConfig zoom = new ZoomConfig();
    public ArmorStatusConfig armorStatus = new ArmorStatusConfig();
    public KeyStrokesConfig keyStrokes = new KeyStrokesConfig();
    public CoordinatesConfig coordinates = new CoordinatesConfig();
    public DayCounterConfig dayCounter = new DayCounterConfig();
    public CrosshairConfig crosshair = new CrosshairConfig();
    public PotionEffectsConfig potionEffects = new PotionEffectsConfig();
    public DirectionHudConfig directionHud = new DirectionHudConfig();
    public HitColorConfig hitColor = new HitColorConfig();
    public ScoreboardConfig scoreboard = new ScoreboardConfig();
    public TitlesConfig titles = new TitlesConfig();
    public WaypointsConfig waypoints = new WaypointsConfig();
    public PingConfig ping = new PingConfig();
    public ItemCounterConfig itemCounter = new ItemCounterConfig();
    public PotionCounterConfig potionCounter = new PotionCounterConfig();
    public PackOrganizerConfig packOrganizer = new PackOrganizerConfig();
    public ChatConfig chat = new ChatConfig();
    public TabEditorConfig tabEditor = new TabEditorConfig();
    public NametagsConfig nametags = new NametagsConfig();
    public ParticleChangerConfig particleChanger = new ParticleChangerConfig();
    public NickHiderConfig nickHider = new NickHiderConfig();
    public ClockConfig clock = new ClockConfig();
    public MemoryUsageConfig memoryUsage = new MemoryUsageConfig();
    public ComboCounterConfig comboCounter = new ComboCounterConfig();
    public ReachDisplayConfig reachDisplay = new ReachDisplayConfig();
    public TimeChangerConfig timeChanger = new TimeChangerConfig();
    public ServerAddressConfig serverAddress = new ServerAddressConfig();
    public SaturationConfig saturation = new SaturationConfig();
    public TntCountdownConfig tntCountdown = new TntCountdownConfig();
    public ShinyPotsConfig shinyPots = new ShinyPotsConfig();
    public BlockOutlineConfig blockOutline = new BlockOutlineConfig();
    public BossBarConfig bossBar = new BossBarConfig();
    public FreelookConfig freelook = new FreelookConfig();

    public void normalize() {
        if (visuals17 == null) {
            visuals17 = new Visuals17Config();
        }
        if (fps == null) {
            fps = new FpsConfig();
        }
        fps.normalize();
        if (cps == null) {
            cps = new CpsConfig();
        }
        cps.normalize();
        if (toggleSprintSneak == null) {
            toggleSprintSneak = new ToggleSprintSneakConfig();
        }
        toggleSprintSneak.normalize();
        if (zoom == null) {
            zoom = new ZoomConfig();
        }
        zoom.normalize();
        if (armorStatus == null) {
            armorStatus = new ArmorStatusConfig();
        }
        armorStatus.normalize();
        if (keyStrokes == null) {
            keyStrokes = new KeyStrokesConfig();
        }
        keyStrokes.normalize();
        if (coordinates == null) {
            coordinates = new CoordinatesConfig();
        }
        coordinates.normalize();
        if (dayCounter == null) {
            dayCounter = new DayCounterConfig();
        }
        dayCounter.normalize();
        if (crosshair == null) {
            crosshair = new CrosshairConfig();
        }
        crosshair.normalize();
        if (potionEffects == null) {
            potionEffects = new PotionEffectsConfig();
        }
        potionEffects.normalize();
        if (directionHud == null) {
            directionHud = new DirectionHudConfig();
        }
        directionHud.normalize();
        if (hitColor == null) {
            hitColor = new HitColorConfig();
        }
        hitColor.normalize();
        if (scoreboard == null) {
            scoreboard = new ScoreboardConfig();
        }
        scoreboard.normalize();
        if (titles == null) {
            titles = new TitlesConfig();
        }
        titles.normalize();
        if (waypoints == null) {
            waypoints = new WaypointsConfig();
        }
        waypoints.normalize();
        if (ping == null) {
            ping = new PingConfig();
        }
        ping.normalize();
        if (itemCounter == null) {
            itemCounter = new ItemCounterConfig();
        }
        itemCounter.normalize();
        if (potionCounter == null) {
            potionCounter = new PotionCounterConfig();
        }
        potionCounter.normalize();
        if (packOrganizer == null) {
            packOrganizer = new PackOrganizerConfig();
        }
        packOrganizer.normalize();
        if (chat == null) {
            chat = new ChatConfig();
        }
        chat.normalize();
        if (tabEditor == null) {
            tabEditor = new TabEditorConfig();
        }
        tabEditor.normalize();
        if (nametags == null) {
            nametags = new NametagsConfig();
        }
        nametags.normalize();
        if (particleChanger == null) {
            particleChanger = new ParticleChangerConfig();
        }
        particleChanger.normalize();
        if (nickHider == null) {
            nickHider = new NickHiderConfig();
        }
        nickHider.normalize();
        if (clock == null) {
            clock = new ClockConfig();
        }
        clock.normalize();
        if (memoryUsage == null) {
            memoryUsage = new MemoryUsageConfig();
        }
        memoryUsage.normalize();
        if (comboCounter == null) {
            comboCounter = new ComboCounterConfig();
        }
        comboCounter.normalize();
        if (reachDisplay == null) {
            reachDisplay = new ReachDisplayConfig();
        }
        reachDisplay.normalize();
        if (timeChanger == null) {
            timeChanger = new TimeChangerConfig();
        }
        timeChanger.normalize();
        if (serverAddress == null) {
            serverAddress = new ServerAddressConfig();
        }
        serverAddress.normalize();
        if (saturation == null) {
            saturation = new SaturationConfig();
        }
        saturation.normalize();
        if (tntCountdown == null) {
            tntCountdown = new TntCountdownConfig();
        }
        tntCountdown.normalize();
        if (shinyPots == null) {
            shinyPots = new ShinyPotsConfig();
        }
        shinyPots.normalize();
        if (blockOutline == null) {
            blockOutline = new BlockOutlineConfig();
        }
        blockOutline.normalize();
        if (bossBar == null) {
            bossBar = new BossBarConfig();
        }
        bossBar.normalize();
        if (freelook == null) {
            freelook = new FreelookConfig();
        }
        freelook.normalize();
    }

    public void collapseAllExpanded() {
        if (visuals17 != null) {
            visuals17.animExpanded = false;
            visuals17.itemsExpanded = false;
        }
        if (fps != null && fps.style != null) {
            fps.style.collapseExpanded();
        }
        if (cps != null) {
            cps.rightClickExpanded = false;
            if (cps.style != null) cps.style.collapseExpanded();
        }
        if (toggleSprintSneak != null) {
            toggleSprintSneak.hudExpanded = false;
            toggleSprintSneak.toggleSprintExpanded = false;
            toggleSprintSneak.overrideSprintKeyExpanded = false;
            toggleSprintSneak.toggleSneakExpanded = false;
            toggleSprintSneak.overrideSneakKeyExpanded = false;
            toggleSprintSneak.flyBoostKeyExpanded = false;
            if (toggleSprintSneak.style != null) toggleSprintSneak.style.collapseExpanded();
        }
        if (armorStatus != null) {
            armorStatus.protectionExpanded = false;
            armorStatus.armorBarsExpanded = false;
            armorStatus.breakAlertSoundExpanded = false;
            armorStatus.breakAlertSubtitleExpanded = false;
            if (armorStatus.style != null) armorStatus.style.collapseExpanded();
        }
        if (keyStrokes != null) {
            keyStrokes.showClicksExpanded = false;
            keyStrokes.mouseTrackerExpanded = false;
            keyStrokes.borderExpanded = false;
            keyStrokes.animateExpanded = false;
        }
        if (coordinates != null) {
            coordinates.xExpanded = false;
            coordinates.yExpanded = false;
            coordinates.zExpanded = false;
            coordinates.cExpanded = false;
            coordinates.dirExpanded = false;
            coordinates.biomeExpanded = false;
            coordinates.decimalExpanded = false;
            if (coordinates.style != null) coordinates.style.collapseExpanded();
        }
        if (dayCounter != null && dayCounter.style != null) {
            dayCounter.style.collapseExpanded();
        }
        if (crosshair != null) {
            crosshair.normalExpanded = false;
            crosshair.friendlyExpanded = false;
            crosshair.enemyExpanded = false;
            if (crosshair.normal != null) {
                crosshair.normal.dotExpanded = false;
                crosshair.normal.outlineExpanded = false;
            }
            if (crosshair.friendly != null) {
                crosshair.friendly.dotExpanded = false;
                crosshair.friendly.outlineExpanded = false;
            }
            if (crosshair.enemy != null) {
                crosshair.enemy.dotExpanded = false;
                crosshair.enemy.outlineExpanded = false;
            }
        }
        if (potionEffects != null) {
            potionEffects.blinkExpanded = false;
            potionEffects.durationBarsExpanded = false;
            potionEffects.barCustomColorExpanded = false;
            if (potionEffects.style != null) potionEffects.style.collapseExpanded();
        }
        if (directionHud != null && directionHud.style != null) {
            directionHud.style.collapseExpanded();
        }
        if (hitColor != null) {
            hitColor.armorExpanded = false;
            hitColor.heldItemExpanded = false;
        }
        if (scoreboard != null) {
            scoreboard.borderExpanded = false;
        }
        if (titles != null) {
            titles.previewExpanded = false;
        }
        if (waypoints != null) {
            waypoints.deathWaypointsExpanded = false;
        }
        if (ping != null) {
            ping.pingHudExpanded = false;
            ping.iconModeExpanded = false;
            ping.bgExpanded = false;
            ping.overrideExpanded = false;
            ping.pingNametagExpanded = false;
            ping.spikesExpanded = false;
            ping.prefixExpanded = false;
            if (ping.style != null) ping.style.collapseExpanded();
        }
        if (itemCounter != null) {
            itemCounter.itemsDropdownExpanded = false;
            if (itemCounter.style != null) itemCounter.style.collapseExpanded();
        }
        if (potionCounter != null && potionCounter.style != null) {
            potionCounter.style.collapseExpanded();
        }
        if (chat != null) {
            chat.stackExpanded = false;
            chat.mentionExpanded = false;
            chat.mentionSoundExpanded = false;
            chat.copyExpanded = false;
            chat.hoverImageExpanded = false;
            chat.smoothExpanded = false;
            chat.timestampsExpanded = false;
            chat.timestampsOnMessagesExpanded = false;
            chat.searchExpanded = false;
            chat.searchOverrideBtnExpanded = false;
            chat.aliasesExpanded = false;
            chat.tabsExpanded = false;
            chat.tabsShowOutsideExpanded = false;
            chat.popupsExpanded = false;
            chat.popupsOverrideDurationExpanded = false;
        }
        if (tabEditor != null) {
            tabEditor.highlightOwnExpanded = false;
            tabEditor.pingNumberExpanded = false;
            tabEditor.dynamicPingExpanded = false;
        }
        if (nametags != null) {
            nametags.replaceOwnColorExpanded = false;
        }
        if (particleChanger != null) {
            particleChanger.collapseAll();
        }
        if (clock != null && clock.style != null) {
            clock.style.collapseExpanded();
        }
        if (memoryUsage != null && memoryUsage.style != null) {
            memoryUsage.style.collapseExpanded();
        }
        if (comboCounter != null && comboCounter.style != null) {
            comboCounter.style.collapseExpanded();
        }
        if (reachDisplay != null) {
            reachDisplay.highlightExpanded = false;
            if (reachDisplay.style != null) reachDisplay.style.collapseExpanded();
        }
        if (timeChanger != null) {
            timeChanger.timePassageExpanded = false;
        }
        if (serverAddress != null && serverAddress.style != null) {
            serverAddress.style.collapseExpanded();
        }
        if (saturation != null) {
            saturation.saturationHudExpanded = false;
            if (saturation.style != null) saturation.style.collapseExpanded();
        }
        if (tntCountdown != null) {
            tntCountdown.staticColorExpanded = false;
        }
        if (blockOutline != null) {
            blockOutline.outlineExpanded = false;
            blockOutline.outlineTraversalExpanded = false;
            blockOutline.overlayExpanded = false;
            blockOutline.overlayTraversalExpanded = false;
        }
        if (bossBar != null) {
            bossBar.customBarExpanded = false;
        }
    }

    public static class Visuals17Config {
        public boolean animations = true;
        public boolean glintRendering = true;
        public boolean healthFlashing = true;
        public boolean hurtCameraShake = true;
        public boolean sneaking = true;
        public float sneakSpeed = 1.0f;

        public boolean items = true;
        public boolean blockHitting = true;
        public boolean itemTransforms = true;
        public boolean thirdPersonHeldItems = true;
        public boolean swords = true;
        public boolean bows = true;
        public boolean fishingRods = true;
        public boolean carpets = true;
        public boolean potions = true;
        public boolean food = true;

        public boolean useItemWhileDigging = true;
        public boolean alwaysSwing = false;

        public boolean animExpanded = false;
        public boolean itemsExpanded = false;
    }

    public static class HudStyleConfig {
        public float scale = 1.0f;
        public boolean textShadow = true;
        public boolean showBrackets = true;
        public String bracketColor = "#ffffffff";
        public boolean showBackground = true;
        public boolean staticWidth = true;
        public boolean staticHeight = true;
        public int bgWidth = 56;
        public int bgHeight = 18;
        public boolean border = false;
        public float borderThickness = 0.5f;
        public String borderColor = "#9f000000";
        public boolean roundedCorners = false;
        public String bgColor = "#6f000000";
        public String textColor = "#ffffffff";

        public boolean bgExpanded = false;
        public boolean borderExpanded = false;
        public boolean bracketsExpanded = false;

        public HudStyleConfig() {
        }

        public HudStyleConfig(boolean showBg, boolean showBrackets) {
            this.showBackground = showBg;
            this.showBrackets = showBrackets;
        }

        public void normalize() {
            scale = Math.max(0.5f, Math.min(3.0f, scale));
            bgWidth = Math.max(20, Math.min(120, bgWidth));
            bgHeight = Math.max(8, Math.min(40, bgHeight));
            borderThickness = Math.max(0.0f, Math.min(3.0f, borderThickness));
            if (bracketColor == null || bracketColor.trim().isEmpty()) {
                bracketColor = "#ffffffff";
            }
            if (borderColor == null || borderColor.trim().isEmpty()) {
                borderColor = "#9f000000";
            }
            if (bgColor == null || bgColor.trim().isEmpty()) {
                bgColor = "#6f000000";
            }
            if (textColor == null || textColor.trim().isEmpty()) {
                textColor = "#ffffffff";
            }
        }

        public void collapseExpanded() {
            bgExpanded = false;
            borderExpanded = false;
            bracketsExpanded = false;
        }
    }

    public static class FpsConfig {
        public boolean showFpsText = true;
        public boolean reverseOrder = false;
        public HudStyleConfig style = new HudStyleConfig(true, false);

        public void normalize() {
            if (style == null) {
                style = new HudStyleConfig(true, false);
            }
            style.normalize();
        }
    }

    public static class CpsConfig {
        public boolean rightClickCps = true;
        public String lineColor = "#ffffffff";
        public boolean showCpsText = true;
        public boolean reverseText = false;
        public boolean ignoreCancelledClicks = false;
        public boolean rightClickExpanded = false;
        public HudStyleConfig style = new HudStyleConfig(false, true);

        public void normalize() {
            if (style == null) {
                style = new HudStyleConfig(false, true);
            }
            style.normalize();
            if (lineColor == null || lineColor.trim().isEmpty()) {
                lineColor = "#ffffffff";
            }
        }
    }

    public static class ToggleSprintSneakConfig {
        public boolean hudEnabled = false;
        public boolean hudExpanded = false;
        public HudStyleConfig style = new HudStyleConfig(false, true);
        public boolean iconMode = false;
        public String sprintingText = "";
        public String sneakingText = "";
        public String flyingText = "";
        public boolean showRidingText = true;
        public boolean showDescendingText = true;

        public boolean toggleSprint = true;
        public boolean toggleSprintExpanded = false;
        public boolean alwaysSprint = false;
        public boolean overrideSprintKey = false;
        public boolean overrideSprintKeyExpanded = false;
        public String sprintKey = "NONE";

        public boolean toggleSneak = false;
        public boolean toggleSneakExpanded = false;
        public boolean overrideSneakKey = false;
        public boolean overrideSneakKeyExpanded = false;
        public String sneakKey = "NONE";
        public boolean toggleSneakInContainer = false;

        public boolean doubleTap = false;

        public boolean flyBoost = true;
        public boolean flyBoostKeyEnabled = false;
        public boolean flyBoostKeyExpanded = false;
        public String flyBoostKey = "NONE";
        public boolean toggleFlyBoost = false;
        public int flyBoostAmount = 8;
        public boolean savedSprintToggled = false;
        public boolean savedSneakToggled = false;
        public boolean savedFlyBoostToggled = false;

        public void normalize() {
            if (style == null) {
                style = new HudStyleConfig(false, true);
            }
            style.normalize();
            if (sprintingText == null) {
                sprintingText = "";
            }
            if (sneakingText == null) {
                sneakingText = "";
            }
            if (flyingText == null) {
                flyingText = "";
            }
            if (sprintKey == null || sprintKey.trim().isEmpty()) {
                sprintKey = "NONE";
            }
            if (sneakKey == null || sneakKey.trim().isEmpty()) {
                sneakKey = "NONE";
            }
            if (flyBoostKey == null || flyBoostKey.trim().isEmpty()) {
                flyBoostKey = "NONE";
            }
            flyBoostAmount = Math.max(1, Math.min(8, flyBoostAmount));
        }
    }

    public static class ZoomConfig {
        public String zoomKey = "C";
        public boolean toggleZoom = false;
        public boolean smoothCameraMovement = true;
        public boolean smoothZoomInOut = true;
        public boolean scrollToZoom = false;
        public float scrollZoomSpeed = 1.0f;
        public int zoomLevel = 4;
        public float zoomedSensitivity = 1.0f;

        public void normalize() {
            if (zoomKey == null || zoomKey.trim().isEmpty()) {
                zoomKey = "C";
            }
            scrollZoomSpeed = Math.max(0.25f, Math.min(3.0f, scrollZoomSpeed));
            zoomLevel = Math.max(2, Math.min(10, zoomLevel));
            zoomedSensitivity = Math.max(0.1f, Math.min(2.0f, zoomedSensitivity));
        }
    }

    public static class ArmorStatusConfig {
        public boolean protection = false;
        public boolean protectionExpanded = false;
        public float protectionScale = 1.0f;
        public boolean onlyShowInInventory = false;
        public boolean protectionShadow = true;
        public boolean protectionBg = true;
        public String protectionTextColor = "#ffffffff";

        public boolean armorBars = false;
        public boolean armorBarsExpanded = false;
        public boolean smartArmorColors = true;
        public boolean showGlint = true;
        public boolean lowDurabilityIndicator = true;

        public boolean showHeldItem = true;
        public boolean showHelmet = true;
        public boolean showChestplate = true;
        public boolean showLeggings = true;
        public boolean showBoots = true;
        public boolean movePiecesIndividually = false;
        public boolean vanillaMode = false;

        public String listMode = "Vertical";
        public boolean itemName = false;
        public boolean itemCount = true;
        public boolean showWhileTyping = false;
        public boolean textShadow = true;
        public float scale = 1.0f;
        public HudStyleConfig style = new HudStyleConfig(false, false);

        public String damageDisplayType = "Value";
        public String damagePosition = "Auto";
        public boolean showDurabilityBar = true;
        public boolean showItemDamage = true;
        public boolean showArmorDamage = true;
        public boolean showMaxDamage = false;
        public boolean hideUnbreakableDamage = true;

        public String breakAlertSound = "None";
        public boolean breakAlertSoundExpanded = false;
        public int breakAlertVolume = 80;
        public boolean breakAlertSubtitle = false;
        public boolean breakAlertSubtitleExpanded = false;
        public String breakAlertText = "Armor Low!";
        public float breakAlertDuration = 2.0f;
        public float breakAlertScale = 1.0f;
        public String breakAlertColor = "#ffffff55";

        public String defaultDamageColor = "#ffffffff";
        public String highDamageColor = "#ff55ff55";
        public String mediumDamageColor = "#ffffff55";
        public String mediumLowDamageColor = "#ffffaa00";
        public String lowDamageColor = "#ffff5555";
        public String lowestDamageColor = "#ffaa0000";
        public boolean staticDamageColors = false;

        public void normalize() {
            if (style == null) {
                style = new HudStyleConfig(false, false);
            }
            style.normalize();
            scale = Math.max(0.5f, Math.min(3.0f, scale));
            style.scale = scale;
            protectionScale = Math.max(0.5f, Math.min(3.0f, protectionScale));
            breakAlertVolume = Math.max(0, Math.min(100, breakAlertVolume));
            breakAlertDuration = Math.max(0.5f, Math.min(5.0f, breakAlertDuration));
            breakAlertScale = Math.max(0.5f, Math.min(3.0f, breakAlertScale));
            if (listMode == null || listMode.isEmpty()) {
                listMode = "Vertical";
            }
            if (damageDisplayType == null || damageDisplayType.isEmpty()) {
                damageDisplayType = "Value";
            }
            if (damagePosition == null || damagePosition.isEmpty()) {
                damagePosition = "Auto";
            }
            if (breakAlertSound == null || breakAlertSound.isEmpty()) {
                breakAlertSound = "None";
            }
            if (breakAlertText == null) {
                breakAlertText = "Armor Low!";
            }
            if (defaultDamageColor == null) defaultDamageColor = "#ffffffff";
            if (highDamageColor == null) highDamageColor = "#ff55ff55";
            if (mediumDamageColor == null) mediumDamageColor = "#ffffff55";
            if (mediumLowDamageColor == null) mediumLowDamageColor = "#ffffaa00";
            if (lowDamageColor == null) lowDamageColor = "#ffff5555";
            if (lowestDamageColor == null) lowestDamageColor = "#ffaa0000";
        }
    }

    public static class KeyStrokesConfig {
        public String mode = "Grouped";
        public float scale = 1.0f;
        public boolean showClicks = true;
        public boolean showClicksExpanded = false;
        public boolean showLmbCps = false;
        public boolean showRmbCps = false;
        public boolean showClickCountsOnly = false;

        public boolean replaceNamesWithArrows = false;
        public boolean showMovementKeys = true;
        public boolean showSpaceBar = true;

        public boolean showMouseTracker = false;
        public boolean mouseTrackerExpanded = false;
        public String mouseTrackerStyle = "Compact";
        public String mouseTrackerColor = "#ffffffff";
        public float mouseTrackerDotSize = 1.0f;
        public float mouseTrackerSensitivity = 1.0f;
        public boolean trackInMenus = false;

        public boolean textShadow = false;
        public boolean border = false;
        public boolean borderExpanded = false;
        public boolean roundedCorners = false;
        public boolean animate = false;
        public boolean animateExpanded = false;
        public String animationType = "Stacked";
        public String timerType = "Half";
        public String animationStyle = "Ripple";
        public float animationDuration = 0.5f;
        public String timingFunction = "Linear";
        public boolean animateColor = false;

        public float borderThickness = 1.0f;
        public float boxSize = 18.0f;
        public String borderColor = "#ffffffff";
        public String textColor = "#ffffffff";
        public String textColorPressed = "#ff000000";
        public String bgColor = "#6f000000";
        public String bgColorPressed = "#6fffffff";
        public int keyFadeDelay = 75;
        public float spacebarThickness = 1.0f;

        public boolean indMouseTracker = false;
        public boolean indAttack = true;
        public boolean indUse = true;
        public boolean indForward = true;
        public boolean indBack = true;
        public boolean indLeft = true;
        public boolean indRight = true;
        public boolean indJump = true;

        public void normalize() {
            scale = Math.max(0.5f, Math.min(3.0f, scale));
            mouseTrackerDotSize = Math.max(0.5f, Math.min(3.0f, mouseTrackerDotSize));
            mouseTrackerSensitivity = Math.max(0.25f, Math.min(3.0f, mouseTrackerSensitivity));
            borderThickness = Math.max(0.0f, Math.min(3.0f, borderThickness));
            boxSize = Math.max(12.0f, Math.min(30.0f, boxSize));
            keyFadeDelay = Math.max(0, Math.min(300, keyFadeDelay));
            spacebarThickness = Math.max(0.5f, Math.min(2.5f, spacebarThickness));
            animationDuration = Math.max(0.1f, Math.min(2.0f, animationDuration));
            if (mode == null || mode.isEmpty()) mode = "Grouped";
            if (mouseTrackerStyle == null || mouseTrackerStyle.isEmpty()) mouseTrackerStyle = "Compact";
            if (mouseTrackerColor == null) mouseTrackerColor = "#ffffffff";
            if (borderColor == null) borderColor = "#ffffffff";
            if (textColor == null) textColor = "#ffffffff";
            if (textColorPressed == null) textColorPressed = "#ff000000";
            if (bgColor == null) bgColor = "#6f000000";
            if (bgColorPressed == null) bgColorPressed = "#6fffffff";
        }
    }

    public static class CoordinatesConfig {
        public float scale = 1.0f;
        public boolean showX = true;
        public boolean xExpanded = false;
        public boolean xShowLabel = true;
        public String xLabelColor = "#ffffffff";
        public String xTextColor = "#ffffffff";

        public boolean showY = true;
        public boolean yExpanded = false;
        public boolean yShowLabel = true;
        public String yLabelColor = "#ffffffff";
        public String yTextColor = "#ffffffff";

        public boolean showZ = true;
        public boolean zExpanded = false;
        public boolean zShowLabel = true;
        public String zLabelColor = "#ffffffff";
        public String zTextColor = "#ffffffff";

        public boolean showC = false;
        public boolean cExpanded = false;
        public boolean cShowLabel = true;
        public String cLabelColor = "#ffffffff";
        public String cTextColor = "#ffffffff";

        public boolean showDirection = true;
        public boolean dirExpanded = false;
        public boolean dirShowLabel = true;
        public boolean dirShowCardinal = true;
        public boolean dirShowMod = true;
        public String dirLabelColor = "#ffffffff";
        public String dirTextColor = "#ffffffff";
        public String dirModColorX = "#ffffffff";
        public String dirModColorZ = "#ffffffff";

        public boolean showBiome = false;
        public boolean biomeExpanded = false;
        public boolean biomeShowLabel = true;
        public String biomeLabelColor = "#ffffffff";
        public boolean biomeUsePresetColors = true;
        public String biomeTextColor = "#ffffffff";

        public String listMode = "Horizontal";
        public boolean textShadow = true;
        public boolean showWhileTyping = true;
        public HudStyleConfig style = new HudStyleConfig(false, false);

        public String copyKey = "NONE";
        public boolean decimalCoords = false;
        public boolean decimalExpanded = false;
        public int decimalPlaces = 2;
        public boolean moveIndividually = false;

        public void normalize() {
            if (style == null) {
                style = new HudStyleConfig(false, false);
            }
            style.normalize();
            scale = Math.max(0.5f, Math.min(3.0f, scale));
            style.scale = scale;
            decimalPlaces = Math.max(1, Math.min(4, decimalPlaces));
            if (listMode == null || listMode.isEmpty()) listMode = "Horizontal";
            if (copyKey == null || copyKey.isEmpty()) copyKey = "NONE";
        }
    }

    public static class DayCounterConfig {
        public boolean useDayCycleTime = false;
        public HudStyleConfig style = new HudStyleConfig(true, false);

        public void normalize() {
            if (style == null) {
                style = new HudStyleConfig(true, false);
            }
            style.normalize();
        }
    }

    public static class CrosshairStyle {
        public int tab = 0;
        public String shape = "Cross";
        public int gap = 0;
        public int thickness = 1;
        public int width = 4;
        public int height = 4;
        public boolean crosshairDot = true;
        public boolean dotExpanded = false;
        public int dotSize = 1;
        public String dotColor = "#ffffffff";
        public boolean outline = false;
        public boolean outlineExpanded = false;
        public int outlineThickness = 1;
        public String outlineColor = "#ff000000";
        public String color = "#ffffffff";

        public boolean vanillaBlending = true;
        public boolean healthColorShift = false;
        public boolean dynamicBow = false;
        public boolean dynamicAttack = false;
        public boolean visibleInSpectator = true;
        public boolean useCustomScale = false;
        public float customScale = 1.0f;

        public int presetIndex = 0;
        public int previewScene = 0;
        public String customGrid = defaultCrossGrid();

        public CrosshairStyle() {
        }

        public CrosshairStyle(String defaultColor, boolean vanillaBlend) {
            this.color = defaultColor;
            this.dotColor = defaultColor;
            this.vanillaBlending = vanillaBlend;
        }

        public void normalize() {
            gap = Math.max(0, Math.min(10, gap));
            thickness = Math.max(1, Math.min(5, thickness));
            width = Math.max(1, Math.min(16, width));
            height = Math.max(1, Math.min(16, height));
            dotSize = Math.max(1, Math.min(4, dotSize));
            outlineThickness = Math.max(1, Math.min(3, outlineThickness));
            customScale = Math.max(0.5f, Math.min(3.0f, customScale));
            presetIndex = Math.max(0, Math.min(11, presetIndex));
            previewScene = Math.max(0, Math.min(3, previewScene));
            if (shape == null || shape.isEmpty()) shape = "Cross";
            if (color == null || color.isEmpty()) color = "#ffffffff";
            if (dotColor == null || dotColor.isEmpty()) dotColor = color;
            if (outlineColor == null || outlineColor.isEmpty()) outlineColor = "#ff000000";
            if (customGrid == null || customGrid.length() != 225) {
                customGrid = defaultCrossGrid();
            }
        }

        public static String defaultCrossGrid() {
            char[] c = new char[225];
            for (int i = 0; i < 225; i++) {
                c[i] = '0';
            }
            for (int i = 3; i <= 11; i++) {
                c[7 * 15 + i] = '1';
                c[i * 15 + 7] = '1';
            }
            return new String(c);
        }
    }

    public static class CrosshairConfig {
        public boolean normalEnabled = true;
        public boolean normalExpanded = false;
        public boolean friendlyEnabled = false;
        public boolean friendlyExpanded = false;
        public boolean enemyEnabled = false;
        public boolean enemyExpanded = false;
        public boolean showInThirdPerson = true;
        public CrosshairStyle normal = new CrosshairStyle("#ffffffff", true);
        public CrosshairStyle friendly = new CrosshairStyle("#ff55ff55", false);
        public CrosshairStyle enemy = new CrosshairStyle("#ffff5555", false);

        public void normalize() {
            if (normal == null) normal = new CrosshairStyle("#ffffffff", true);
            if (friendly == null) friendly = new CrosshairStyle("#ff55ff55", false);
            if (enemy == null) enemy = new CrosshairStyle("#ffff5555", false);
            normal.normalize();
            friendly.normalize();
            enemy.normalize();
        }
    }

    public static class PotionEffectsConfig {
        public String mode = "Normal";
        public boolean showEffectName = true;
        public boolean showEffectDuration = true;
        public boolean showEffectAmplifier = true;
        public boolean formattedDurations = false;
        public boolean uppercaseNames = false;
        public boolean reversedText = false;
        public boolean showWhileTyping = true;
        public boolean blink = true;
        public boolean blinkExpanded = false;
        public int blinkDuration = 10;

        public boolean horizontal = false;
        public int tilesPerLine = 4;
        public boolean groupGoodAndBad = true;
        public boolean useVanillaSpacing = false;
        public String durationPosition = "Bottom Left";
        public String amplifierPosition = "Top Right";

        public boolean showInInventory = true;
        public boolean hidePotionStatus = false;
        public boolean durationBars = false;
        public boolean durationBarsExpanded = false;
        public String barPosition = "Bottom";
        public boolean barShowOnHudIcons = true;
        public boolean barShowInInventory = true;
        public boolean barShowOnComHud = false;
        public boolean barGradient = true;
        public boolean barCustomColor = false;
        public boolean barCustomColorExpanded = false;
        public String barColor = "#ff759ee5";

        public HudStyleConfig style = new HudStyleConfig();
        public boolean colorNameBasedOnEffect = false;
        public boolean colorInfoBasedOnEffect = false;
        public String infoColor = "#ffffffff";

        public boolean excludePermanent = false;
        public int excludedMask = 0;

        public PotionEffectsConfig() {
            style.showBackground = false;
            style.showBrackets = false;
            style.textShadow = true;
            style.scale = 1.0f;
            style.textColor = "#ffffffff";
            style.bgColor = "#6f000000";
            style.borderColor = "#9f000000";
        }

        public boolean isExcluded(int potionId) {
            if (potionId < 1 || potionId > 23) return false;
            return (excludedMask & (1 << potionId)) != 0;
        }

        public void setExcluded(int potionId, boolean value) {
            if (potionId < 1 || potionId > 23) return;
            if (value) {
                excludedMask |= (1 << potionId);
            } else {
                excludedMask &= ~(1 << potionId);
            }
        }

        public void normalize() {
            if (style == null) style = new HudStyleConfig();
            style.normalize();
            if (mode == null || mode.isEmpty()) mode = "Normal";
            if (durationPosition == null || durationPosition.isEmpty()) durationPosition = "Bottom Left";
            if (amplifierPosition == null || amplifierPosition.isEmpty()) amplifierPosition = "Top Right";
            if (barPosition == null || barPosition.isEmpty()) barPosition = "Bottom";
            if (barColor == null || barColor.isEmpty()) barColor = "#ff759ee5";
            if (infoColor == null || infoColor.isEmpty()) infoColor = "#ffffffff";
            blinkDuration = Math.max(1, Math.min(30, blinkDuration));
            tilesPerLine = Math.max(1, Math.min(10, tilesPerLine));
        }
    }

    public static class DirectionHudConfig {
        public float scale = 1.0f;
        public int width = 280;
        public boolean textShadow = false;
        public boolean bold = false;
        public String hudStyle = "Normal";
        public boolean showWithTab = false;
        public boolean showMarker = true;
        public boolean showMarkerValue = true;
        public String waypointsMode = "ABOVE";
        public String teammatesMode = "ABOVE";
        public String externalMarkersMode = "BELOW";
        public String markerColor = "#ffffffff";
        public String directionColor = "#ffffffff";
        public HudStyleConfig style = new HudStyleConfig();

        public DirectionHudConfig() {
            style.showBackground = false;
            style.showBrackets = false;
            style.textShadow = false;
            style.bgColor = "#6f000000";
            style.borderColor = "#9f000000";
        }

        public void normalize() {
            if (style == null) style = new HudStyleConfig();
            style.normalize();
            scale = Math.max(0.5f, Math.min(2.0f, scale));
            style.scale = scale;
            width = Math.max(120, Math.min(400, width));
            if (hudStyle == null || hudStyle.isEmpty()) hudStyle = "Normal";
            if (waypointsMode == null || waypointsMode.isEmpty()) waypointsMode = "ABOVE";
            if (teammatesMode == null || teammatesMode.isEmpty()) teammatesMode = "ABOVE";
            if (externalMarkersMode == null || externalMarkersMode.isEmpty()) externalMarkersMode = "BELOW";
            if (markerColor == null || markerColor.isEmpty()) markerColor = "#ffffffff";
            if (directionColor == null || directionColor.isEmpty()) directionColor = "#ffffffff";
        }
    }

    public static class HitColorConfig {
        public String hitColor = "#66ff0000";
        public boolean shouldColorArmor = true;
        public boolean armorExpanded = false;
        public String armorColor = "#66990000";
        public boolean shouldColorHeldItem = false;
        public boolean heldItemExpanded = false;
        public String heldItemColor = "#66990000";

        public void normalize() {
            if (hitColor == null || hitColor.isEmpty()) hitColor = "#66ff0000";
            if (armorColor == null || armorColor.isEmpty()) armorColor = "#66990000";
            if (heldItemColor == null || heldItemColor.isEmpty()) heldItemColor = "#66990000";
        }
    }

    public static class ScoreboardConfig {
        public float scale = 1.0f;
        public boolean hideNumbers = false;
        public boolean hideScoreboard = false;
        public boolean textShadow = false;
        public float borderThickness = 0.5f;
        public boolean border = false;
        public boolean borderExpanded = false;
        public boolean roundedCorners = false;
        public boolean lockToVanillaPosition = false;
        public boolean useMcGuiScale = false;
        public String toggleKey = "NONE";
        public boolean displayToggleMessage = true;
        public String backgroundColor = "#50000000";
        public String headerColor = "#50000000";
        public String borderColor = "#9f000000";

        public void normalize() {
            scale = Math.max(0.5f, Math.min(2.0f, scale));
            borderThickness = Math.max(0.1f, Math.min(4.0f, borderThickness));
            if (toggleKey == null || toggleKey.isEmpty()) toggleKey = "NONE";
            if (backgroundColor == null || backgroundColor.isEmpty()) backgroundColor = "#50000000";
            if (headerColor == null || headerColor.isEmpty()) headerColor = "#50000000";
            if (borderColor == null || borderColor.isEmpty()) borderColor = "#9f000000";
        }
    }

    public static class TitlesConfig {
        public float scale = 1.0f;
        public boolean showInHudEditor = false;
        public boolean previewExpanded = false;
        public String previewTitle = "BED DESTROYED!";
        public String previewTitleColor = "#ffff5555";
        public String previewSubtitle = "You will no longer respawn";
        public String previewSubtitleColor = "#ffffffff";
        public boolean keepTitleCentered = true;
        public boolean showTitle = true;
        public boolean showSubtitle = true;
        public boolean lockToVanillaPosition = false;
        public boolean useMcGuiScale = true;

        public void normalize() {
            scale = Math.max(0.5f, Math.min(2.0f, scale));
            if (previewTitle == null) previewTitle = "BED DESTROYED!";
            if (previewTitleColor == null || previewTitleColor.isEmpty()) previewTitleColor = "#ffff5555";
            if (previewSubtitle == null) previewSubtitle = "You will no longer respawn";
            if (previewSubtitleColor == null || previewSubtitleColor.isEmpty()) previewSubtitleColor = "#ffffffff";
        }
    }

    public static class WaypointsConfig {
        public boolean addFromChat = true;
        public boolean confirmDeletion = true;
        public String quickNameFormat = "Waypoint ($X, $Y, $Z)";
        public boolean deathWaypoints = true;
        public boolean deathWaypointsExpanded = false;
        public boolean limitDeathWaypoints = true;
        public int maxDeathWaypoints = 3;

        public boolean beams = true;
        public boolean boxBorders = true;
        public boolean textShadow = false;
        public float boxPadding = 4.0f;
        public boolean showIcons = false;
        public float labelScale = 1.0f;
        public float textIconScale = 1.5f;
        public boolean highlightBlock = true;
        public float blockHighlightLineWidth = 4.0f;
        public boolean showDistance = true;
        public boolean onlyShowWhenLookingNear = false;

        public String keyMenu = "M";
        public String keyToggleDisplay = "NONE";
        public String keyCreate = "N";
        public String keyQuickCreate = "NONE";

        public void normalize() {
            if (quickNameFormat == null || quickNameFormat.isEmpty()) quickNameFormat = "Waypoint ($X, $Y, $Z)";
            maxDeathWaypoints = Math.max(1, Math.min(20, maxDeathWaypoints));
            boxPadding = Math.max(0.0f, Math.min(10.0f, boxPadding));
            labelScale = Math.max(0.5f, Math.min(3.0f, labelScale));
            textIconScale = Math.max(0.5f, Math.min(3.0f, textIconScale));
            blockHighlightLineWidth = Math.max(1.0f, Math.min(8.0f, blockHighlightLineWidth));
            if (keyMenu == null || keyMenu.isEmpty()) keyMenu = "M";
            if (keyToggleDisplay == null || keyToggleDisplay.isEmpty()) keyToggleDisplay = "NONE";
            if (keyCreate == null || keyCreate.isEmpty()) keyCreate = "N";
            if (keyQuickCreate == null || keyQuickCreate.isEmpty()) keyQuickCreate = "NONE";
        }
    }

    public static class PingConfig {
        public boolean pingHud = true;
        public boolean pingHudExpanded = false;
        public float scale = 1.0f;
        public boolean iconMode = false;
        public boolean iconModeExpanded = false;
        public boolean iconShadow = true;
        public String iconColor = "#ff00ff1b";
        public String iconBackgroundColor = "#ff606060";
        public boolean dynamicIconColor = false;
        public boolean textShadow = true;
        public boolean showBackground = true;
        public boolean bgExpanded = false;
        public boolean overridePingTextColor = false;
        public boolean overrideExpanded = false;
        public String pingTextColor = "#ffffffff";
        public String pingPrefixColor = "#ffffffff";

        public boolean pingNametag = false;
        public boolean pingNametagExpanded = false;
        public boolean renderPingAboveNames = true;

        public int updateIntervalSec = 5;
        public String pingMode = "Latest";
        public int averagingUpdates = 3;
        public boolean detectPingSpikes = false;
        public boolean spikesExpanded = false;
        public int mediumThresholdPct = 20;
        public String mediumSpikeColor = "#ffff9100";
        public int largeThresholdPct = 50;
        public String largeSpikeColor = "#ffff0000";

        public boolean showMs = true;
        public boolean showPingPrefix = true;
        public boolean prefixExpanded = false;
        public String pingPrefix = "Ping:";
        public boolean dynamicPingNumberColor = true;
        public String lowPingColor = "#ff55ff55";
        public String mediumPingColor = "#ffffff55";
        public String highPingColor = "#ffff5555";
        public String extremelyHighPingColor = "#ffaa0000";

        public HudStyleConfig style = new HudStyleConfig();

        public PingConfig() {
            style.showBackground = true;
            style.showBrackets = false;
            style.textShadow = true;
            style.bgColor = "#6f000000";
            style.borderColor = "#9f000000";
        }

        public void normalize() {
            if (style == null) style = new HudStyleConfig();
            style.normalize();
            scale = Math.max(0.5f, Math.min(3.0f, scale));
            style.scale = scale;
            updateIntervalSec = Math.max(1, Math.min(30, updateIntervalSec));
            averagingUpdates = Math.max(2, Math.min(10, averagingUpdates));
            mediumThresholdPct = Math.max(5, Math.min(200, mediumThresholdPct));
            largeThresholdPct = Math.max(10, Math.min(300, largeThresholdPct));
            if (pingMode == null || pingMode.isEmpty()) pingMode = "Latest";
            if (pingPrefix == null) pingPrefix = "Ping:";
            if (iconColor == null || iconColor.isEmpty()) iconColor = "#ff00ff1b";
            if (iconBackgroundColor == null || iconBackgroundColor.isEmpty()) iconBackgroundColor = "#ff606060";
            if (pingTextColor == null || pingTextColor.isEmpty()) pingTextColor = "#ffffffff";
            if (pingPrefixColor == null || pingPrefixColor.isEmpty()) pingPrefixColor = "#ffffffff";
            if (mediumSpikeColor == null || mediumSpikeColor.isEmpty()) mediumSpikeColor = "#ffff9100";
            if (largeSpikeColor == null || largeSpikeColor.isEmpty()) largeSpikeColor = "#ffff0000";
            if (lowPingColor == null || lowPingColor.isEmpty()) lowPingColor = "#ff55ff55";
            if (mediumPingColor == null || mediumPingColor.isEmpty()) mediumPingColor = "#ffffff55";
            if (highPingColor == null || highPingColor.isEmpty()) highPingColor = "#ffff5555";
            if (extremelyHighPingColor == null || extremelyHighPingColor.isEmpty()) extremelyHighPingColor = "#ffaa0000";
        }
    }

    public static class ItemCounterConfig {
        public float scale = 1.0f;
        public boolean grouped = true;
        public java.util.List<String> selectedItems = new java.util.ArrayList<String>();
        public boolean itemsDropdownExpanded = false;
        public HudStyleConfig style = new HudStyleConfig(true, false);

        public ItemCounterConfig() {
            style.bgColor = "#6f000000";
            style.borderColor = "#6f000000";
            style.border = false;
            style.borderThickness = 0.5f;
            style.roundedCorners = false;
        }

        public void normalize() {
            if (style == null) style = new HudStyleConfig(true, false);
            style.normalize();
            scale = Math.max(0.5f, Math.min(3.0f, scale));
            style.scale = scale;
            if (selectedItems == null) {
                selectedItems = new java.util.ArrayList<String>();
            }
        }
    }

    public static class PotionCounterConfig {
        public float scale = 1.0f;
        public String healingType = "Potion";
        public HudStyleConfig style = new HudStyleConfig(true, false);

        public PotionCounterConfig() {
            style.textShadow = true;
            style.showBackground = true;
            style.textColor = "#ffffffff";
            style.bgColor = "#6f000000";
            style.borderColor = "#9f000000";
        }

        public void normalize() {
            if (style == null) style = new HudStyleConfig(true, false);
            style.normalize();
            scale = Math.max(0.5f, Math.min(3.0f, scale));
            style.scale = scale;
            if (healingType == null || (!"Potion".equalsIgnoreCase(healingType) && !"Soup".equalsIgnoreCase(healingType))) {
                healingType = "Potion";
            }
        }
    }

    public static class PackOrganizerConfig {
        public boolean showIncompatiblePacks = true;
        public boolean clearGlass = false;
        public boolean coloredString = true;
        public boolean transparentBackground = false;
        public boolean packPreviews = true;

        public void normalize() {
        }
    }

    public static class ChatConfig {
        public boolean unlimitedChat = true;
        public boolean modernChatLength = false;
        public boolean superLongChat = false;
        public boolean chatHeightFix = true;
        public boolean textShadow = true;
        public boolean hideIncomingMessages = false;
        public boolean keepChatHistory = true;

        public boolean stackSpamMessages = false;
        public boolean stackExpanded = false;
        public boolean ignoreBlankMessages = false;
        public boolean ignoreLineBreaks = false;
        public boolean timeBasedStacking = true;
        public int stackTimeframeSec = 10;

        public boolean mentionPing = true;
        public boolean mentionExpanded = false;
        public boolean mentionSoundExpanded = false;
        public String mentionSound = "minecraft:random.orb";
        public int mentionVolume = 25;
        public boolean pingExactMatch = false;

        public boolean showChatHeads = false;

        public boolean copyChat = false;
        public boolean copyExpanded = false;
        public boolean rightClickToCopy = true;
        public String copyChatKey = "LCONTROL";

        public boolean hoverImagePreview = false;
        public boolean hoverImageExpanded = false;
        public String customDomainWhitelist = "";
        public int minImageSize = 0;
        public int maxImageSize = 30;
        public boolean fullscreenPreviewShift = true;

        public boolean smoothChat = true;
        public boolean smoothExpanded = false;
        public int smoothChatSpeed = 3;

        public boolean timestamps = false;
        public boolean timestampsExpanded = false;
        public boolean timestampsOnHover = false;
        public boolean timestampsOnMessages = true;
        public boolean timestampsOnMessagesExpanded = false;
        public String timestampColor = "Gray";
        public boolean timestampItalics = true;
        public boolean timestampBold = false;
        public boolean timestampBrackets = true;
        public boolean twelveHourClock = true;
        public boolean showAmPm = false;
        public boolean showSeconds = false;

        public boolean chatSearch = false;
        public boolean searchExpanded = false;
        public String chatSearchKey = "F";
        public boolean searchOutsideChat = true;
        public boolean onlyShowMatches = false;
        public boolean dimOtherMessages = true;
        public boolean caseSensitiveSearch = false;
        public boolean searchOperators = true;
        public String highlightStyle = "Background";
        public String highlightBgColor = "#66ffff55";
        public boolean overrideButtonColor = false;
        public boolean searchOverrideBtnExpanded = false;
        public String searchButtonColor = "#80000000";

        public boolean commandAliases = false;
        public boolean aliasesExpanded = false;

        public boolean chatTabs = false;
        public boolean tabsExpanded = false;
        public boolean rememberLastTab = true;
        public boolean showCurrentTabOutsideChat = true;
        public boolean tabsShowOutsideExpanded = false;
        public boolean showTabWithoutMessages = false;
        public boolean switchTabOnCommand = true;
        public String switchTabKey = "TAB";
        public boolean switchTabOutsideChat = true;
        public boolean pmTab = true;
        public boolean playerPmTabs = true;
        public boolean customTabs = true;

        public boolean chatPopups = false;
        public boolean popupsExpanded = false;
        public String popupPosition = "Top Center";
        public int maxShownPopups = 5;
        public String popupSound = "minecraft:random.orb";
        public boolean overridePopupDuration = true;
        public boolean popupsOverrideDurationExpanded = false;
        public int popupSecondsShown = 15;
        public String popupFirstKey = "Y";
        public String popupSecondKey = "N";
        public String popupThirdKey = "NONE";
        public String popupDismissKey = "X";
        public boolean hideRequestMessages = false;
        public boolean hypixelFriendRequests = true;
        public boolean hypixelPartyInvites = true;
        public boolean hypixelDuelRequests = true;
        public boolean hypixelGuildInvites = true;
        public boolean teleportRequests = true;

        public boolean chatVisible = true;
        public String toggleChatVisibilityKey = "NONE";
        public String chatPeekKey = "NONE";
        public boolean scrollWhilePeeking = false;
        public float backgroundOpacity = 1.0f;
        public float inputFieldOpacity = 1.0f;

        public String highlightedNameColor = "Off";
        public boolean highlightNameBold = false;
        public boolean highlightNameItalic = false;
        public boolean highlightNameUnderline = false;
        public boolean highlightNameStrikethrough = false;
        public boolean highlightNameObfuscated = false;

        public String profanityFilterLevel = "OFF";
        public boolean hideFilteredMessages = false;

        public void normalize() {
            stackTimeframeSec = Math.max(1, Math.min(60, stackTimeframeSec));
            mentionVolume = Math.max(0, Math.min(100, mentionVolume));
            minImageSize = Math.max(0, Math.min(100, minImageSize));
            maxImageSize = Math.max(10, Math.min(100, maxImageSize));
            smoothChatSpeed = Math.max(1, Math.min(10, smoothChatSpeed));
            maxShownPopups = Math.max(1, Math.min(10, maxShownPopups));
            popupSecondsShown = Math.max(3, Math.min(30, popupSecondsShown));
            backgroundOpacity = Math.max(0.0f, Math.min(1.0f, backgroundOpacity));
            inputFieldOpacity = Math.max(0.0f, Math.min(1.0f, inputFieldOpacity));
            if (mentionSound == null || mentionSound.isEmpty()) mentionSound = "minecraft:random.orb";
            if (copyChatKey == null || copyChatKey.isEmpty()) copyChatKey = "LCONTROL";
            if (customDomainWhitelist == null) customDomainWhitelist = "";
            if (timestampColor == null || timestampColor.isEmpty()) timestampColor = "Gray";
            if (chatSearchKey == null || chatSearchKey.isEmpty()) chatSearchKey = "F";
            if (highlightStyle == null || (!"Background".equalsIgnoreCase(highlightStyle) && !"Underline".equalsIgnoreCase(highlightStyle) && !"Off".equalsIgnoreCase(highlightStyle))) {
                highlightStyle = "Background";
            }
            if (highlightBgColor == null || highlightBgColor.isEmpty()) highlightBgColor = "#66ffff55";
            if (searchButtonColor == null || searchButtonColor.isEmpty()) searchButtonColor = "#80000000";
            if (switchTabKey == null || switchTabKey.isEmpty()) switchTabKey = "TAB";
            if (popupPosition == null || popupPosition.isEmpty()) popupPosition = "Top Center";
            if (popupSound == null || popupSound.isEmpty()) popupSound = "minecraft:random.orb";
            if (popupFirstKey == null || popupFirstKey.isEmpty()) popupFirstKey = "Y";
            if (popupSecondKey == null || popupSecondKey.isEmpty()) popupSecondKey = "N";
            if (popupThirdKey == null || popupThirdKey.isEmpty()) popupThirdKey = "NONE";
            if (popupDismissKey == null || popupDismissKey.isEmpty()) popupDismissKey = "X";
            if (toggleChatVisibilityKey == null || toggleChatVisibilityKey.isEmpty()) toggleChatVisibilityKey = "NONE";
            if (chatPeekKey == null || chatPeekKey.isEmpty()) chatPeekKey = "NONE";
            if (highlightedNameColor == null || highlightedNameColor.isEmpty()) highlightedNameColor = "Off";
            if (profanityFilterLevel == null || profanityFilterLevel.isEmpty()) profanityFilterLevel = "OFF";
        }
    }

    public static class TabEditorConfig {
        public boolean use1710Design = false;
        public String tabKeybind = "TAB";
        public float scale = 1.0f;
        public boolean lockToVanillaPosition = true;

        public boolean toggleTab = false;
        public boolean disableHeader = false;
        public boolean displayPlayerHead = true;
        public boolean disableFooter = false;
        public boolean hideHypixelNpc = false;

        public String headerColor = "#80000000";
        public String footerColor = "#80000000";
        public String backgroundColor = "#80000000";
        public boolean usePingColorForRow = false;
        public String rowColor = "#20ffffff";

        public boolean highlightOwnName = false;
        public boolean highlightOwnExpanded = false;
        public String ownNameColor = "#ffff0000";
        public boolean addShadowForName = true;
        public boolean moveSelfToTop = false;

        public boolean hidePing = false;
        public boolean hidePingIfOver500 = true;
        public boolean displayPingAsNumber = false;
        public boolean pingNumberExpanded = false;
        public boolean pingNumberShadow = false;
        public boolean dynamicPingNumberColor = false;
        public boolean dynamicPingExpanded = false;
        public String lowPingColor = "#ff55ff55";
        public String mediumPingColor = "#ffffff55";
        public String highPingColor = "#ffff5555";
        public String extremelyHighPingColor = "#ffaa0000";
        public String staticPingNumberColor = "#ffffff55";

        public void normalize() {
            scale = Math.max(0.5f, Math.min(2.5f, scale));
            if (tabKeybind == null || tabKeybind.isEmpty()) tabKeybind = "TAB";
            if (headerColor == null || headerColor.isEmpty()) headerColor = "#80000000";
            if (footerColor == null || footerColor.isEmpty()) footerColor = "#80000000";
            if (backgroundColor == null || backgroundColor.isEmpty()) backgroundColor = "#80000000";
            if (rowColor == null || rowColor.isEmpty()) rowColor = "#20ffffff";
            if (ownNameColor == null || ownNameColor.isEmpty()) ownNameColor = "#ffff0000";
            if (lowPingColor == null || lowPingColor.isEmpty()) lowPingColor = "#ff55ff55";
            if (mediumPingColor == null || mediumPingColor.isEmpty()) mediumPingColor = "#ffffff55";
            if (highPingColor == null || highPingColor.isEmpty()) highPingColor = "#ffff5555";
            if (extremelyHighPingColor == null || extremelyHighPingColor.isEmpty()) extremelyHighPingColor = "#ffaa0000";
            if (staticPingNumberColor == null || staticPingNumberColor.isEmpty()) staticPingNumberColor = "#ffffff55";
        }
    }

    public static class NametagsConfig {
        public boolean showOwnNametag = true;
        public boolean nametagShadow = false;
        public boolean hideNametagsInF1 = true;
        public float backgroundOpacity = 0.25f;
        public boolean hideF5WithPassengers = false;
        public boolean replaceOwnNametagColor = false;
        public boolean replaceOwnColorExpanded = false;
        public String ownNametagColor = "#ffffffff";

        public void normalize() {
            backgroundOpacity = Math.max(0.0f, Math.min(1.0f, backgroundOpacity));
            if (ownNametagColor == null || ownNametagColor.isEmpty()) ownNametagColor = "#ffffffff";
        }
    }

    public static class ParticleEntry {
        public float multiplier = 1.0f;
        public float scale = 1.0f;
        public boolean hidden = false;
        public boolean customColor = false;
        public String color = "#ffffffff";
        public boolean expanded = false;

        public void normalize() {
            multiplier = Math.max(0.25f, Math.min(10.0f, multiplier));
            scale = Math.max(0.25f, Math.min(2.0f, scale));
            if (color == null || color.isEmpty()) color = "#ffffffff";
        }
    }

    public static class ParticleChangerConfig {
        public boolean hideAllParticles = false;
        public boolean hideFirstPersonParticles = false;
        public boolean hideBlockBreakParticles = false;
        public boolean alwaysEnchantStrikes = false;
        public ParticleEntry crit = new ParticleEntry();
        public ParticleEntry sharpness = new ParticleEntry();
        public ParticleEntry potion = new ParticleEntry();
        public ParticleEntry flame = new ParticleEntry();
        public ParticleEntry smoke = new ParticleEntry();
        public ParticleEntry explosion = new ParticleEntry();
        public ParticleEntry heart = new ParticleEntry();
        public ParticleEntry blockBreak = new ParticleEntry();

        public void normalize() {
            if (crit == null) crit = new ParticleEntry();
            if (sharpness == null) sharpness = new ParticleEntry();
            if (potion == null) potion = new ParticleEntry();
            if (flame == null) flame = new ParticleEntry();
            if (smoke == null) smoke = new ParticleEntry();
            if (explosion == null) explosion = new ParticleEntry();
            if (heart == null) heart = new ParticleEntry();
            if (blockBreak == null) blockBreak = new ParticleEntry();
            crit.normalize();
            sharpness.normalize();
            potion.normalize();
            flame.normalize();
            smoke.normalize();
            explosion.normalize();
            heart.normalize();
            blockBreak.normalize();
        }

        public void collapseAll() {
            crit.expanded = false;
            sharpness.expanded = false;
            potion.expanded = false;
            flame.expanded = false;
            smoke.expanded = false;
            explosion.expanded = false;
            heart.expanded = false;
            blockBreak.expanded = false;
        }
    }

    public static class NickHiderConfig {
        public boolean hideName = true;
        public String nickname = "You";
        public boolean hideOthersNames = false;
        public String customSuffix = "Player";
        public boolean hideOwnSkin = false;
        public boolean hideOthersSkins = false;

        public void normalize() {
            if (nickname == null) nickname = "You";
            if (customSuffix == null || customSuffix.isEmpty()) customSuffix = "Player";
        }
    }

    public static class ClockConfig {
        public boolean militaryTime = false;
        public boolean showAmPm = true;
        public boolean showSeconds = false;
        public HudStyleConfig style = new HudStyleConfig(true, false);

        public void normalize() {
            if (style == null) style = new HudStyleConfig(true, false);
            style.normalize();
        }
    }

    public static class MemoryUsageConfig {
        public boolean colorBasedOnUsage = true;
        public String lowMemColor = "#ff55ff55";
        public String medMemColor = "#ffffff55";
        public String highMemColor = "#ffff5555";
        public HudStyleConfig style = new HudStyleConfig(true, false);

        public void normalize() {
            if (style == null) style = new HudStyleConfig(true, false);
            style.normalize();
            if (lowMemColor == null || lowMemColor.isEmpty()) lowMemColor = "#ff55ff55";
            if (medMemColor == null || medMemColor.isEmpty()) medMemColor = "#ffffff55";
            if (highMemColor == null || highMemColor.isEmpty()) highMemColor = "#ffff5555";
        }
    }

    public static class ComboCounterConfig {
        public HudStyleConfig style = new HudStyleConfig(true, false);

        public void normalize() {
            if (style == null) style = new HudStyleConfig(true, false);
            style.normalize();
        }
    }

    public static class ReachDisplayConfig {
        public boolean reverseOrder = false;
        public boolean hideZeroBlocks = false;
        public boolean highlightPlayersInRange = false;
        public boolean highlightExpanded = false;
        public String highlightColor = "#4d00ff00";
        public HudStyleConfig style = new HudStyleConfig(true, false);

        public void normalize() {
            if (style == null) style = new HudStyleConfig(true, false);
            style.normalize();
            if (highlightColor == null || highlightColor.isEmpty()) highlightColor = "#4d00ff00";
        }
    }

    public static class TimeChangerConfig {
        public int time = 12000;
        public String overworldSky = "DEFAULT";
        public int horizonYLevel = 63;
        public boolean useRealCurrentTime = false;
        public String increaseTimeKey = "RBRACKET";
        public String decreaseTimeKey = "LBRACKET";
        public boolean timePassage = false;
        public boolean timePassageExpanded = false;
        public int timePassageSpeed = 1;

        public void normalize() {
            time = Math.max(0, Math.min(24000, time));
            if (overworldSky == null || (!"DEFAULT".equalsIgnoreCase(overworldSky) && !"NETHER".equalsIgnoreCase(overworldSky) && !"END".equalsIgnoreCase(overworldSky))) {
                overworldSky = "DEFAULT";
            } else {
                overworldSky = overworldSky.toUpperCase();
            }
            horizonYLevel = Math.max(0, Math.min(63, horizonYLevel));
            if (increaseTimeKey == null || increaseTimeKey.trim().isEmpty()) increaseTimeKey = "RBRACKET";
            if (decreaseTimeKey == null || decreaseTimeKey.trim().isEmpty()) decreaseTimeKey = "LBRACKET";
            timePassageSpeed = Math.max(0, Math.min(20, timePassageSpeed));
        }
    }

    public static class ServerAddressConfig {
        public boolean displayServerIcon = true;
        public HudStyleConfig style = new HudStyleConfig(true, false);

        public void normalize() {
            if (style == null) style = new HudStyleConfig(true, false);
            style.normalize();
        }
    }

    public static class SaturationConfig {
        public boolean saturationHud = false;
        public boolean saturationHudExpanded = false;
        public HudStyleConfig style = new HudStyleConfig(true, false);
        public boolean showSaturationOverlay = true;
        public boolean showPotentialHunger = true;
        public boolean showPotentialSaturation = true;
        public boolean showTooltipInfo = true;
        public boolean useInverseColor = false;
        public String saturationColor = "#ffffc600";

        public void normalize() {
            if (style == null) style = new HudStyleConfig(true, false);
            style.normalize();
            if (saturationColor == null || saturationColor.isEmpty()) saturationColor = "#ffffc600";
        }
    }

    public static class TntCountdownConfig {
        public int adjustFuseTime = 0;
        public boolean showBackground = true;
        public String textPrefix = "";
        public boolean textShadow = false;
        public boolean staticColor = false;
        public boolean staticColorExpanded = false;
        public String color = "#ff00ff00";
        public String prefixColor = "#ffffffff";

        public void normalize() {
            adjustFuseTime = Math.max(-40, Math.min(40, adjustFuseTime));
            if (textPrefix == null) textPrefix = "";
            if (color == null || color.isEmpty()) color = "#ff00ff00";
            if (prefixColor == null || prefixColor.isEmpty()) prefixColor = "#ffffffff";
        }
    }

    public static class ShinyPotsConfig {
        public boolean showPotionColor = false;
        public boolean renderGlintBehindPotion = false;
        public boolean renderGlintOverEntireSlot = false;

        public void normalize() {
        }
    }

    public static class BlockOutlineConfig {
        public boolean blockOutline = true;
        public boolean outlineExpanded = false;
        public float outlineWidth = 2.0f;
        public String outlineMode = "Static";
        public String outlineColor = "#66000000";
        public String outlineColorEnd = "#66000000";
        public boolean outlineInterpolateAlpha = false;
        public boolean outlineTraversal = false;
        public boolean outlineTraversalExpanded = false;
        public int outlineTraversalSpeed = 3;

        public boolean blockOverlay = false;
        public boolean overlayExpanded = false;
        public String overlayMode = "Static";
        public String overlayColor = "#1a000000";
        public String overlayColorEnd = "#1a000000";
        public boolean overlayInterpolateAlpha = false;
        public boolean overlayTraversal = false;
        public boolean overlayTraversalExpanded = false;
        public int overlayTraversalSpeed = 3;

        public boolean side = false;
        public boolean showHiddenFoliage = true;

        public void normalize() {
            outlineWidth = Math.max(0.5f, Math.min(10.0f, outlineWidth));
            outlineTraversalSpeed = Math.max(1, Math.min(10, outlineTraversalSpeed));
            overlayTraversalSpeed = Math.max(1, Math.min(10, overlayTraversalSpeed));
            if (outlineMode == null || (!"Static".equalsIgnoreCase(outlineMode) && !"Rainbow".equalsIgnoreCase(outlineMode) && !"Blend".equalsIgnoreCase(outlineMode))) {
                outlineMode = "Static";
            }
            if (overlayMode == null || (!"Static".equalsIgnoreCase(overlayMode) && !"Rainbow".equalsIgnoreCase(overlayMode) && !"Blend".equalsIgnoreCase(overlayMode) && !"Inverted".equalsIgnoreCase(overlayMode) && !"Darken".equalsIgnoreCase(overlayMode))) {
                overlayMode = "Static";
            }
            if (outlineColor == null || outlineColor.isEmpty()) outlineColor = "#66000000";
            if (outlineColorEnd == null || outlineColorEnd.isEmpty()) outlineColorEnd = "#66000000";
            if (overlayColor == null || overlayColor.isEmpty()) overlayColor = "#1a000000";
            if (overlayColorEnd == null || overlayColorEnd.isEmpty()) overlayColorEnd = "#1a000000";
        }
    }

    public static class BossBarConfig {
        public float scale = 1.0f;
        public boolean renderHealth = true;
        public boolean renderText = true;
        public boolean useCustomBossBar = false;
        public boolean customBarExpanded = false;
        public String bossBarColor = "#fff249f2";
        public boolean lockToVanillaPosition = false;
        public boolean useMcGuiScale = true;

        public void normalize() {
            scale = Math.max(0.5f, Math.min(3.0f, scale));
            if (bossBarColor == null || bossBarColor.isEmpty()) bossBarColor = "#fff249f2";
        }
    }

    public static class FreelookConfig {
        public String listMode = "THIRD";
        public boolean invertPitch = false;
        public boolean invertYaw = false;
        public boolean toggleFreelook = false;
        public boolean smoothCameraMovement = true;
        public String freelookKey = "LALT";

        public void normalize() {
            if (listMode == null || (!"THIRD".equalsIgnoreCase(listMode) && !"FORWARD".equalsIgnoreCase(listMode) && !"FIRST".equalsIgnoreCase(listMode))) {
                listMode = "THIRD";
            } else {
                listMode = listMode.toUpperCase();
            }
            if (freelookKey == null || freelookKey.trim().isEmpty()) freelookKey = "LALT";
        }
    }
}