package dev.elistrr.com.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleRegistry {
    private static final List<ModuleMeta> MODULES = new ArrayList<ModuleMeta>();

    static {
        addImpl("1_7_visuals", "1.7 Visuals", "Revert certain visuals and animations to how they behaved on 1.7.", ModuleCategory.MECHANIC);
        addImpl("fps", "FPS", "Display your FPS on the HUD.", ModuleCategory.HUD);
        addImpl("cps", "CPS", "Displays your clicking speed on the HUD.", ModuleCategory.HUD);
        addImpl("toggle_sneak_sprint", "Toggle Sprint/Sneak", "Make the sprinting and sneaking keys toggleable instead of needing to be held down.", ModuleCategory.MECHANIC);
        addImpl("zoom", "Zoom", "Allows you to smoothly zoom in and out.", ModuleCategory.MECHANIC);
        addImpl("armor_status", "Armor Status", "Displays information about the armor you have equipped and the item you are holding on the HUD.", ModuleCategory.HUD);
        addImpl("key_strokes", "Key Strokes", "Displays when your movement, mouse or space bar is pressed.", ModuleCategory.HUD);
        addImpl("coordinates", "Coordinates", "Displays your coordinates on the HUD.", ModuleCategory.HUD);
        addImpl("day_counter", "Day Counter", "View the number of Minecraft Days you have played in a world.", ModuleCategory.HUD);
        addImpl("crosshair", "Crosshair", "Replace the default Minecraft crosshair with a customizable crosshair.", ModuleCategory.MECHANIC);
        addImpl("potion_effects", "Potion Effects", "Display your currently active potion effects on the HUD.", ModuleCategory.HUD);
        addImpl("direction_hud", "Direction HUD", "Display your cardinal direction on the HUD.", ModuleCategory.HUD);
        addImpl("hit_color", "Hit Color", "Changes the color of the damage indicator.", ModuleCategory.MECHANIC);
        addImpl("scoreboard", "Scoreboard", "Allows you to hide, move, or customize the Minecraft scoreboard.", ModuleCategory.HUD);
        addImpl("titles", "Titles", "Adjust the Minecraft title and subtitle scale and location.", ModuleCategory.HUD);
        addImpl("waypoints", "Waypoints", "Create, manage, and display 3D waypoints in the world.", ModuleCategory.MECHANIC);
        addImpl("item_counter", "Item Counter", "Displays how many of the items you have selected are currently in your inventory, on the HUD.", ModuleCategory.HUD);
        addImpl("potion_counter", "Potion Counter", "Displays how many healing potions or soups are currently in your inventory, on the HUD.", ModuleCategory.HUD);
        addImpl("ping", "Ping", "Displays server latency on a nametag or HUD.", ModuleCategory.HUD);
        addImpl("pack_organizer", "Pack Organizer", "Allows you to organize your resource packs into folders", ModuleCategory.SERVER);
        addImpl("chat", "Chat", "Customize your chat options to your liking.", ModuleCategory.SERVER);
        addImpl("tab_editor", "Tab Editor", "Allows you to customize the in-game tab.", ModuleCategory.SERVER);
        addImpl("nametags", "Nametags", "Customize player nametags.", ModuleCategory.SERVER);
        addImpl("particle_changer", "Particle Changer", "Change how particles look and work.", ModuleCategory.MECHANIC);
        addImpl("nick_hider", "Nick Hider", "Hide usernames on screen.", ModuleCategory.SERVER);
        addImpl("clock", "Clock", "Display current local time.", ModuleCategory.HUD);
        addImpl("memory_usage", "Memory Usage", "Show JVM memory usage.", ModuleCategory.HUD);
        addImpl("combo_counter", "Combo Counter", "Displays how often you have hit another player within a certain amount of time on the HUD.", ModuleCategory.HUD);
        addImpl("reach_display", "Reach Display", "Display how far away you attacked another player from.", ModuleCategory.HUD);
        addImpl("time_changer", "Time Changer", "Customize the current time of day to a fixed position.", ModuleCategory.MECHANIC);
        addImpl("server_address", "Server Address", "Displays the server you are currently connected to on the HUD.", ModuleCategory.HUD);
        addImpl("saturation", "Saturation", "Displays saturation level, hunger overlays, and food tooltips.", ModuleCategory.HUD);
        addImpl("tnt_countdown", "TNT Countdown", "Displays the fuse countdown above TNT.", ModuleCategory.MECHANIC);
        addImpl("shiny_pots", "Shiny Pots", "Gives potions the full box shiny enchantment effect.", ModuleCategory.MECHANIC);
        addImpl("block_outline", "Block Outline", "Allows you to customize the outline or add an overlay to the block you are pointing at.", ModuleCategory.MECHANIC);
        addImpl("boss_bar", "Boss Bar", "Allows you to hide, move or customize the Minecraft boss bar.", ModuleCategory.HUD);
        addImpl("freelook", "Freelook", "When activated, allows you to change your camera perspective without rotating your player.", ModuleCategory.MECHANIC);
        addImpl("menu_blur", "Menu Blur", "Blurs the background behind menus.", ModuleCategory.MECHANIC);
        addImpl("hitbox", "Hitbox", "Customize the hitbox displayed in F3+B", ModuleCategory.MECHANIC);
        addImpl("lighting", "Fullbright", "Adjust client brightness.", ModuleCategory.MECHANIC);
        addImpl("weather_changer", "Weather Changer", "Customize the current weather.", ModuleCategory.MECHANIC);
        addImpl("chunk_borders", "Chunk Borders", "View the border of the current chunk", ModuleCategory.MECHANIC);
        addImpl("hurt_cam", "Hurt Cam", "Manage the hurt camera shaking animation.", ModuleCategory.MECHANIC);
        addImpl("damage_tint", "Damage Tint", "Adds a tint to the screen when you are low on health.", ModuleCategory.MECHANIC);
        addImpl("overlay", "Overlay", "Configure various texture overlays, tweaks, and modifiers.", ModuleCategory.SERVER);
        addImpl("action_bar", "Action Bar", "Allows you to move and scale Minecraft's action bar.", ModuleCategory.HUD);
        addImpl("f3_display", "F3 Display", "Allows you to move and customize the F3 Debug Screen.", ModuleCategory.HUD);
    }

    private ModuleRegistry() {
    }

    private static void add(String id, String name, String description, ModuleCategory category) {
        MODULES.add(new ModuleMeta(id, name, description, category, false));
    }

    private static void addImpl(String id, String name, String description, ModuleCategory category) {
        MODULES.add(new ModuleMeta(id, name, description, category, true));
    }

    public static List<ModuleMeta> getAll() {
        return Collections.unmodifiableList(MODULES);
    }

    public static ModuleMeta findById(String id) {
        for (ModuleMeta meta : MODULES) {
            if (meta.getId().equals(id)) {
                return meta;
            }
        }
        return null;
    }
}