package dev.elistrr.com.render;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.render.SettingRows.Row;

import java.util.ArrayList;
import java.util.List;

import static dev.elistrr.com.render.HudModuleRows.buildActionBarRows;
import static dev.elistrr.com.render.HudModuleRows.buildArmorStatusRows;
import static dev.elistrr.com.render.HudModuleRows.buildBossBarRows;
import static dev.elistrr.com.render.HudModuleRows.buildClockRows;
import static dev.elistrr.com.render.HudModuleRows.buildComboCounterRows;
import static dev.elistrr.com.render.HudModuleRows.buildCoordinatesRows;
import static dev.elistrr.com.render.HudModuleRows.buildCpsRows;
import static dev.elistrr.com.render.HudModuleRows.buildDayCounterRows;
import static dev.elistrr.com.render.HudModuleRows.buildDirectionHudRows;
import static dev.elistrr.com.render.HudModuleRows.buildF3DisplayRows;
import static dev.elistrr.com.render.HudModuleRows.buildFpsRows;
import static dev.elistrr.com.render.HudModuleRows.buildItemCounterRows;
import static dev.elistrr.com.render.HudModuleRows.buildKeyStrokesRows;
import static dev.elistrr.com.render.HudModuleRows.buildMemoryUsageRows;
import static dev.elistrr.com.render.HudModuleRows.buildPingRows;
import static dev.elistrr.com.render.HudModuleRows.buildPotionCounterRows;
import static dev.elistrr.com.render.HudModuleRows.buildPotionEffectsRows;
import static dev.elistrr.com.render.HudModuleRows.buildReachDisplayRows;
import static dev.elistrr.com.render.HudModuleRows.buildSaturationRows;
import static dev.elistrr.com.render.HudModuleRows.buildScoreboardRows;
import static dev.elistrr.com.render.HudModuleRows.buildServerAddressRows;
import static dev.elistrr.com.render.HudModuleRows.buildTitlesRows;
import static dev.elistrr.com.render.MechanicModuleRows.build17VisualsRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildBlockOutlineRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildChunkBordersRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildCrosshairRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildDamageTintRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildFreelookRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildFullbrightRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildHitColorRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildHitboxRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildHurtCamRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildMenuBlurRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildParticleChangerRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildShinyPotsRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildTimeChangerRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildTntCountdownRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildToggleSprintSneakRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildWaypointsRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildWeatherChangerRows;
import static dev.elistrr.com.render.MechanicModuleRows.buildZoomRows;
import static dev.elistrr.com.render.ServerModuleRows.buildChatRows;
import static dev.elistrr.com.render.ServerModuleRows.buildNametagsRows;
import static dev.elistrr.com.render.ServerModuleRows.buildNickHiderRows;
import static dev.elistrr.com.render.ServerModuleRows.buildOverlayRows;
import static dev.elistrr.com.render.ServerModuleRows.buildPackOrganizerRows;
import static dev.elistrr.com.render.ServerModuleRows.buildTabEditorRows;
import static dev.elistrr.com.render.SettingRows.syncScaleToHud;

final class ModuleRows {
    private ModuleRows() {
    }

    static boolean isSupported(String id) {
        return "1_7_visuals".equals(id)
            || "fps".equals(id)
            || "cps".equals(id)
            || "toggle_sneak_sprint".equals(id)
            || "zoom".equals(id)
            || "armor_status".equals(id)
            || "key_strokes".equals(id)
            || "coordinates".equals(id)
            || "day_counter".equals(id)
            || "crosshair".equals(id)
            || "potion_effects".equals(id)
            || "direction_hud".equals(id)
            || "hit_color".equals(id)
            || "scoreboard".equals(id)
            || "titles".equals(id)
            || "waypoints".equals(id)
            || "ping".equals(id)
            || "item_counter".equals(id)
            || "potion_counter".equals(id)
            || "pack_organizer".equals(id)
            || "chat".equals(id)
            || "tab_editor".equals(id)
            || "nametags".equals(id)
            || "particle_changer".equals(id)
            || "nick_hider".equals(id)
            || "clock".equals(id)
            || "memory_usage".equals(id)
            || "combo_counter".equals(id)
            || "reach_display".equals(id)
            || "time_changer".equals(id)
            || "server_address".equals(id)
            || "saturation".equals(id)
            || "tnt_countdown".equals(id)
            || "shiny_pots".equals(id)
            || "block_outline".equals(id)
            || "boss_bar".equals(id)
            || "freelook".equals(id)
            || "menu_blur".equals(id)
            || "hitbox".equals(id)
            || "lighting".equals(id)
            || "weather_changer".equals(id)
            || "chunk_borders".equals(id)
            || "hurt_cam".equals(id)
            || "damage_tint".equals(id)
            || "overlay".equals(id)
            || "action_bar".equals(id)
            || "f3_display".equals(id);
    }

    static void resetModuleDefaults(String moduleId) {
        ModuleConfigs mc = ComRuntime.getModuleConfigs();
        if ("1_7_visuals".equals(moduleId)) {
            mc.visuals17 = new ModuleConfigs.Visuals17Config();
        } else if ("fps".equals(moduleId)) {
            mc.fps = new ModuleConfigs.FpsConfig();
            syncScaleToHud("fps", mc.fps.style.scale);
        } else if ("cps".equals(moduleId)) {
            mc.cps = new ModuleConfigs.CpsConfig();
            syncScaleToHud("cps", mc.cps.style.scale);
        } else if ("toggle_sneak_sprint".equals(moduleId)) {
            mc.toggleSprintSneak = new ModuleConfigs.ToggleSprintSneakConfig();
            syncScaleToHud("toggle_sneak_sprint", mc.toggleSprintSneak.style.scale);
        } else if ("zoom".equals(moduleId)) {
            mc.zoom = new ModuleConfigs.ZoomConfig();
        } else if ("armor_status".equals(moduleId)) {
            mc.armorStatus = new ModuleConfigs.ArmorStatusConfig();
            syncScaleToHud("armor_status", mc.armorStatus.scale);
        } else if ("key_strokes".equals(moduleId)) {
            mc.keyStrokes = new ModuleConfigs.KeyStrokesConfig();
            syncScaleToHud("key_strokes", mc.keyStrokes.scale);
        } else if ("coordinates".equals(moduleId)) {
            mc.coordinates = new ModuleConfigs.CoordinatesConfig();
            syncScaleToHud("coordinates", mc.coordinates.scale);
        } else if ("day_counter".equals(moduleId)) {
            mc.dayCounter = new ModuleConfigs.DayCounterConfig();
            syncScaleToHud("day_counter", mc.dayCounter.style.scale);
        } else if ("crosshair".equals(moduleId)) {
            mc.crosshair = new ModuleConfigs.CrosshairConfig();
        } else if ("potion_effects".equals(moduleId)) {
            mc.potionEffects = new ModuleConfigs.PotionEffectsConfig();
            syncScaleToHud("potion_effects", mc.potionEffects.style.scale);
        } else if ("direction_hud".equals(moduleId)) {
            mc.directionHud = new ModuleConfigs.DirectionHudConfig();
            syncScaleToHud("direction_hud", mc.directionHud.scale);
        } else if ("hit_color".equals(moduleId)) {
            mc.hitColor = new ModuleConfigs.HitColorConfig();
        } else if ("scoreboard".equals(moduleId)) {
            mc.scoreboard = new ModuleConfigs.ScoreboardConfig();
            syncScaleToHud("scoreboard", mc.scoreboard.scale);
        } else if ("titles".equals(moduleId)) {
            mc.titles = new ModuleConfigs.TitlesConfig();
            syncScaleToHud("titles", mc.titles.scale);
        } else if ("waypoints".equals(moduleId)) {
            mc.waypoints = new ModuleConfigs.WaypointsConfig();
        } else if ("ping".equals(moduleId)) {
            mc.ping = new ModuleConfigs.PingConfig();
            syncScaleToHud("ping", mc.ping.scale);
        } else if ("item_counter".equals(moduleId)) {
            mc.itemCounter = new ModuleConfigs.ItemCounterConfig();
            syncScaleToHud("item_counter", mc.itemCounter.scale);
        } else if ("potion_counter".equals(moduleId)) {
            mc.potionCounter = new ModuleConfigs.PotionCounterConfig();
            syncScaleToHud("potion_counter", mc.potionCounter.scale);
        } else if ("pack_organizer".equals(moduleId)) {
            mc.packOrganizer = new ModuleConfigs.PackOrganizerConfig();
        } else if ("chat".equals(moduleId)) {
            mc.chat = new ModuleConfigs.ChatConfig();
        } else if ("tab_editor".equals(moduleId)) {
            mc.tabEditor = new ModuleConfigs.TabEditorConfig();
            syncScaleToHud("tab_editor", mc.tabEditor.scale);
        } else if ("nametags".equals(moduleId)) {
            mc.nametags = new ModuleConfigs.NametagsConfig();
        } else if ("particle_changer".equals(moduleId)) {
            mc.particleChanger = new ModuleConfigs.ParticleChangerConfig();
        } else if ("nick_hider".equals(moduleId)) {
            mc.nickHider = new ModuleConfigs.NickHiderConfig();
        } else if ("clock".equals(moduleId)) {
            mc.clock = new ModuleConfigs.ClockConfig();
            syncScaleToHud("clock", mc.clock.style.scale);
        } else if ("memory_usage".equals(moduleId)) {
            mc.memoryUsage = new ModuleConfigs.MemoryUsageConfig();
            syncScaleToHud("memory_usage", mc.memoryUsage.style.scale);
        } else if ("combo_counter".equals(moduleId)) {
            mc.comboCounter = new ModuleConfigs.ComboCounterConfig();
            syncScaleToHud("combo_counter", mc.comboCounter.style.scale);
        } else if ("reach_display".equals(moduleId)) {
            mc.reachDisplay = new ModuleConfigs.ReachDisplayConfig();
            syncScaleToHud("reach_display", mc.reachDisplay.style.scale);
        } else if ("time_changer".equals(moduleId)) {
            mc.timeChanger = new ModuleConfigs.TimeChangerConfig();
        } else if ("server_address".equals(moduleId)) {
            mc.serverAddress = new ModuleConfigs.ServerAddressConfig();
            syncScaleToHud("server_address", mc.serverAddress.style.scale);
        } else if ("saturation".equals(moduleId)) {
            mc.saturation = new ModuleConfigs.SaturationConfig();
            syncScaleToHud("saturation", mc.saturation.style.scale);
        } else if ("tnt_countdown".equals(moduleId)) {
            mc.tntCountdown = new ModuleConfigs.TntCountdownConfig();
        } else if ("shiny_pots".equals(moduleId)) {
            mc.shinyPots = new ModuleConfigs.ShinyPotsConfig();
        } else if ("block_outline".equals(moduleId)) {
            mc.blockOutline = new ModuleConfigs.BlockOutlineConfig();
        } else if ("boss_bar".equals(moduleId)) {
            mc.bossBar = new ModuleConfigs.BossBarConfig();
            syncScaleToHud("boss_bar", mc.bossBar.scale);
        } else if ("freelook".equals(moduleId)) {
            mc.freelook = new ModuleConfigs.FreelookConfig();
        } else if ("menu_blur".equals(moduleId)) {
            mc.menuBlur = new ModuleConfigs.MenuBlurConfig();
        } else if ("hitbox".equals(moduleId)) {
            mc.hitbox = new ModuleConfigs.HitboxConfig();
        } else if ("lighting".equals(moduleId)) {
            mc.fullbright = new ModuleConfigs.FullbrightConfig();
        } else if ("weather_changer".equals(moduleId)) {
            mc.weatherChanger = new ModuleConfigs.WeatherChangerConfig();
        } else if ("chunk_borders".equals(moduleId)) {
            mc.chunkBorders = new ModuleConfigs.ChunkBordersConfig();
        } else if ("hurt_cam".equals(moduleId)) {
            mc.hurtCam = new ModuleConfigs.HurtCamConfig();
        } else if ("damage_tint".equals(moduleId)) {
            mc.damageTint = new ModuleConfigs.DamageTintConfig();
        } else if ("overlay".equals(moduleId)) {
            mc.overlay = new ModuleConfigs.OverlayConfig();
        } else if ("action_bar".equals(moduleId)) {
            mc.actionBar = new ModuleConfigs.ActionBarConfig();
        } else if ("f3_display".equals(moduleId)) {
            mc.f3Display = new ModuleConfigs.F3DisplayConfig();
        }
    }

    static List<Row> buildRows(String moduleId) {
        List<Row> r = new ArrayList<Row>();
        ModuleConfigs mc = ComRuntime.getModuleConfigs();
        if ("1_7_visuals".equals(moduleId)) {
            build17VisualsRows(r, mc.visuals17);
        } else if ("fps".equals(moduleId)) {
            buildFpsRows(r, mc.fps);
        } else if ("cps".equals(moduleId)) {
            buildCpsRows(r, mc.cps);
        } else if ("toggle_sneak_sprint".equals(moduleId)) {
            buildToggleSprintSneakRows(r, mc.toggleSprintSneak);
        } else if ("zoom".equals(moduleId)) {
            buildZoomRows(r, mc.zoom);
        } else if ("armor_status".equals(moduleId)) {
            buildArmorStatusRows(r, mc.armorStatus);
        } else if ("key_strokes".equals(moduleId)) {
            buildKeyStrokesRows(r, mc.keyStrokes);
        } else if ("coordinates".equals(moduleId)) {
            buildCoordinatesRows(r, mc.coordinates);
        } else if ("day_counter".equals(moduleId)) {
            buildDayCounterRows(r, mc.dayCounter);
        } else if ("crosshair".equals(moduleId)) {
            buildCrosshairRows(r, mc.crosshair);
        } else if ("potion_effects".equals(moduleId)) {
            buildPotionEffectsRows(r, mc.potionEffects);
        } else if ("direction_hud".equals(moduleId)) {
            buildDirectionHudRows(r, mc.directionHud);
        } else if ("hit_color".equals(moduleId)) {
            buildHitColorRows(r, mc.hitColor);
        } else if ("scoreboard".equals(moduleId)) {
            buildScoreboardRows(r, mc.scoreboard);
        } else if ("titles".equals(moduleId)) {
            buildTitlesRows(r, mc.titles);
        } else if ("waypoints".equals(moduleId)) {
            buildWaypointsRows(r, mc.waypoints);
        } else if ("ping".equals(moduleId)) {
            buildPingRows(r, mc.ping);
        } else if ("item_counter".equals(moduleId)) {
            buildItemCounterRows(r, mc.itemCounter);
        } else if ("potion_counter".equals(moduleId)) {
            buildPotionCounterRows(r, mc.potionCounter);
        } else if ("pack_organizer".equals(moduleId)) {
            buildPackOrganizerRows(r, mc.packOrganizer);
        } else if ("chat".equals(moduleId)) {
            buildChatRows(r, mc.chat);
        } else if ("tab_editor".equals(moduleId)) {
            buildTabEditorRows(r, mc.tabEditor);
        } else if ("nametags".equals(moduleId)) {
            buildNametagsRows(r, mc.nametags);
        } else if ("particle_changer".equals(moduleId)) {
            buildParticleChangerRows(r, mc.particleChanger);
        } else if ("nick_hider".equals(moduleId)) {
            buildNickHiderRows(r, mc.nickHider);
        } else if ("clock".equals(moduleId)) {
            buildClockRows(r, mc.clock);
        } else if ("memory_usage".equals(moduleId)) {
            buildMemoryUsageRows(r, mc.memoryUsage);
        } else if ("combo_counter".equals(moduleId)) {
            buildComboCounterRows(r, mc.comboCounter);
        } else if ("reach_display".equals(moduleId)) {
            buildReachDisplayRows(r, mc.reachDisplay);
        } else if ("time_changer".equals(moduleId)) {
            buildTimeChangerRows(r, mc.timeChanger);
        } else if ("server_address".equals(moduleId)) {
            buildServerAddressRows(r, mc.serverAddress);
        } else if ("saturation".equals(moduleId)) {
            buildSaturationRows(r, mc.saturation);
        } else if ("tnt_countdown".equals(moduleId)) {
            buildTntCountdownRows(r, mc.tntCountdown);
        } else if ("shiny_pots".equals(moduleId)) {
            buildShinyPotsRows(r, mc.shinyPots);
        } else if ("block_outline".equals(moduleId)) {
            buildBlockOutlineRows(r, mc.blockOutline);
        } else if ("boss_bar".equals(moduleId)) {
            buildBossBarRows(r, mc.bossBar);
        } else if ("freelook".equals(moduleId)) {
            buildFreelookRows(r, mc.freelook);
        } else if ("menu_blur".equals(moduleId)) {
            buildMenuBlurRows(r, mc.menuBlur);
        } else if ("hitbox".equals(moduleId)) {
            buildHitboxRows(r, mc.hitbox);
        } else if ("lighting".equals(moduleId)) {
            buildFullbrightRows(r, mc.fullbright);
        } else if ("weather_changer".equals(moduleId)) {
            buildWeatherChangerRows(r, mc.weatherChanger);
        } else if ("chunk_borders".equals(moduleId)) {
            buildChunkBordersRows(r, mc.chunkBorders);
        } else if ("hurt_cam".equals(moduleId)) {
            buildHurtCamRows(r, mc.hurtCam);
        } else if ("damage_tint".equals(moduleId)) {
            buildDamageTintRows(r, mc.damageTint);
        } else if ("overlay".equals(moduleId)) {
            buildOverlayRows(r, mc.overlay);
        } else if ("action_bar".equals(moduleId)) {
            buildActionBarRows(r, mc.actionBar);
        } else if ("f3_display".equals(moduleId)) {
            buildF3DisplayRows(r, mc.f3Display);
        }
        return r;
    }
}