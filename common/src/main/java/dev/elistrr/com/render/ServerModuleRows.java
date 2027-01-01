package dev.elistrr.com.render;

import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.render.SettingRows.BoolGet;
import dev.elistrr.com.render.SettingRows.BoolSet;
import dev.elistrr.com.render.SettingRows.FloatGet;
import dev.elistrr.com.render.SettingRows.FloatSet;
import dev.elistrr.com.render.SettingRows.IntGet;
import dev.elistrr.com.render.SettingRows.IntSet;
import dev.elistrr.com.render.SettingRows.Row;
import dev.elistrr.com.render.SettingRows.StrGet;
import dev.elistrr.com.render.SettingRows.StrSet;

import java.util.List;

import static dev.elistrr.com.render.SettingRows.syncScaleToHud;

final class ServerModuleRows {
    private ServerModuleRows() {
    }

    static void buildPackOrganizerRows(List<Row> r, final ModuleConfigs.PackOrganizerConfig c) {
        r.add(Row.toggleSingle("Show Incompatible Packs", false,
            new BoolGet() { public boolean get() { return c.showIncompatiblePacks; } },
            new BoolSet() { public void set(boolean v) { c.showIncompatiblePacks = v; } }, 0));
        r.add(Row.note("Folders, search, and pack toggles appear in Minecraft's Resource Packs menu."));
    }

    static void buildChatRows(List<Row> r, final ModuleConfigs.ChatConfig c) {
        String[] mcColors = {"Gray", "Dark Gray", "White", "Aqua", "Blue", "Green", "Yellow", "Gold", "Red", "Light Purple", "Dark Aqua", "Dark Green", "Dark Blue", "Dark Red", "Dark Purple", "Black"};
        String[] nameColors = {"Off", "White", "Gray", "Dark Gray", "Aqua", "Blue", "Green", "Yellow", "Gold", "Red", "Light Purple", "Dark Aqua", "Dark Green", "Dark Blue", "Dark Red", "Dark Purple", "Black"};
        String[] sounds = {"None", "minecraft:random.orb", "minecraft:note.pling", "minecraft:note.bass", "minecraft:random.pop", "minecraft:random.levelup", "minecraft:mob.endermen.portal", "minecraft:gui.button.press", "minecraft:ambient.cave.cave", "minecraft:creeper.primed"};

        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Unlimited Chat", false, new BoolGet() { public boolean get() { return c.unlimitedChat; } }, new BoolSet() { public void set(boolean v) { c.unlimitedChat = v; } },
            "Modern Chat Length (Hypixel)", false, new BoolGet() { public boolean get() { return c.modernChatLength; } }, new BoolSet() { public void set(boolean v) { c.modernChatLength = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Super Long Chat (SinglePlayer)", false, new BoolGet() { public boolean get() { return c.superLongChat; } }, new BoolSet() { public void set(boolean v) { c.superLongChat = v; } },
            "Chat Height Fix", false, new BoolGet() { public boolean get() { return c.chatHeightFix; } }, new BoolSet() { public void set(boolean v) { c.chatHeightFix = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Text Shadow in Chat", false, new BoolGet() { public boolean get() { return c.textShadow; } }, new BoolSet() { public void set(boolean v) { c.textShadow = v; } },
            "Hide Incoming Messages", false, new BoolGet() { public boolean get() { return c.hideIncomingMessages; } }, new BoolSet() { public void set(boolean v) { c.hideIncomingMessages = v; } }, 0
        ));
        r.add(Row.toggleSingle("Keep Chat History", false, new BoolGet() { public boolean get() { return c.keepChatHistory; } }, new BoolSet() { public void set(boolean v) { c.keepChatHistory = v; } }, 0));

        r.add(Row.togglePairExp(
            "Stack Spam Messages", false, new BoolGet() { public boolean get() { return c.stackSpamMessages; } }, new BoolSet() { public void set(boolean v) { c.stackSpamMessages = v; } },
            false, new BoolGet() { public boolean get() { return c.stackExpanded; } }, new BoolSet() { public void set(boolean v) { c.stackExpanded = v; } },
            "Mention Ping", false, new BoolGet() { public boolean get() { return c.mentionPing; } }, new BoolSet() { public void set(boolean v) { c.mentionPing = v; } },
            false, new BoolGet() { public boolean get() { return c.mentionExpanded; } }, new BoolSet() { public void set(boolean v) { c.mentionExpanded = v; } }, 0
        ));
        if (c.stackExpanded) {
            r.add(Row.togglePair(
                "Ignore Blank Messages", false, new BoolGet() { public boolean get() { return c.ignoreBlankMessages; } }, new BoolSet() { public void set(boolean v) { c.ignoreBlankMessages = v; } },
                "Ignore Line Breaks", false, new BoolGet() { public boolean get() { return c.ignoreLineBreaks; } }, new BoolSet() { public void set(boolean v) { c.ignoreLineBreaks = v; } }, 1
            ));
            r.add(Row.toggleSingle("Time Based Message Stacking", false, new BoolGet() { public boolean get() { return c.timeBasedStacking; } }, new BoolSet() { public void set(boolean v) { c.timeBasedStacking = v; } }, 1));
            r.add(Row.intSlider("ch_stTf", "Stack Timeframe", 1, 60, 10, new IntGet() { public int get() { return c.stackTimeframeSec; } }, new IntSet() { public void set(int v) { c.stackTimeframeSec = v; } }, 1));
        }
        if (c.mentionExpanded) {
            r.add(Row.selector("ch_msnd", "Mention Sound", sounds, "minecraft:random.orb", new StrGet() { public String get() { return c.mentionSound; } }, new StrSet() { public void set(String v) { c.mentionSound = v; } }, 1));
            r.add(Row.intSlider("ch_mvol", "Volume", 0, 100, 25, new IntGet() { public int get() { return c.mentionVolume; } }, new IntSet() { public void set(int v) { c.mentionVolume = v; } }, 1));
            r.add(Row.toggleSingle("Ping Exact Match", false, new BoolGet() { public boolean get() { return c.pingExactMatch; } }, new BoolSet() { public void set(boolean v) { c.pingExactMatch = v; } }, 1));
        }

        r.add(Row.togglePairExp(
            "Show Chat Heads", false, new BoolGet() { public boolean get() { return c.showChatHeads; } }, new BoolSet() { public void set(boolean v) { c.showChatHeads = v; } },
            false, null, null,
            "Copy Chat", false, new BoolGet() { public boolean get() { return c.copyChat; } }, new BoolSet() { public void set(boolean v) { c.copyChat = v; } },
            false, new BoolGet() { public boolean get() { return c.copyExpanded; } }, new BoolSet() { public void set(boolean v) { c.copyExpanded = v; } }, 0
        ));
        if (c.copyExpanded) {
            r.add(Row.toggleSingle("Right Click to Copy", false, new BoolGet() { public boolean get() { return c.rightClickToCopy; } }, new BoolSet() { public void set(boolean v) { c.rightClickToCopy = v; } }, 1));
            r.add(Row.keybind("ch_cpKey", "Copy Chat Key", new StrGet() { public String get() { return c.copyChatKey; } }, new StrSet() { public void set(String v) { c.copyChatKey = v; } }, 1));
        }

        r.add(Row.togglePairExp(
            "Hover Image Preview", false, new BoolGet() { public boolean get() { return c.hoverImagePreview; } }, new BoolSet() { public void set(boolean v) { c.hoverImagePreview = v; } },
            false, new BoolGet() { public boolean get() { return c.hoverImageExpanded; } }, new BoolSet() { public void set(boolean v) { c.hoverImageExpanded = v; } },
            "Smooth Chat", false, new BoolGet() { public boolean get() { return c.smoothChat; } }, new BoolSet() { public void set(boolean v) { c.smoothChat = v; } },
            false, new BoolGet() { public boolean get() { return c.smoothExpanded; } }, new BoolSet() { public void set(boolean v) { c.smoothExpanded = v; } }, 0
        ));
        if (c.hoverImageExpanded) {
            r.add(Row.textInput("ch_imgDom", "Custom Domain Whitelist", "example.com", new StrGet() { public String get() { return c.customDomainWhitelist; } }, new StrSet() { public void set(String v) { c.customDomainWhitelist = v; } }, 1));
            r.add(Row.intSlider("ch_imgMin", "Minimum Image Size", 0, 100, 0, new IntGet() { public int get() { return c.minImageSize; } }, new IntSet() { public void set(int v) { c.minImageSize = v; } }, 1));
            r.add(Row.intSlider("ch_imgMax", "Maximum Image Size", 10, 100, 30, new IntGet() { public int get() { return c.maxImageSize; } }, new IntSet() { public void set(int v) { c.maxImageSize = v; } }, 1));
            r.add(Row.toggleSingle("Fullscreen (Press Shift)", false, new BoolGet() { public boolean get() { return c.fullscreenPreviewShift; } }, new BoolSet() { public void set(boolean v) { c.fullscreenPreviewShift = v; } }, 1));
        }
        if (c.smoothExpanded) {
            r.add(Row.intSlider("ch_smSpd", "Smooth Chat Speed", 1, 10, 3, new IntGet() { public int get() { return c.smoothChatSpeed; } }, new IntSet() { public void set(int v) { c.smoothChatSpeed = v; } }, 1));
        }

        r.add(Row.togglePairExp(
            "Timestamps", false, new BoolGet() { public boolean get() { return c.timestamps; } }, new BoolSet() { public void set(boolean v) { c.timestamps = v; } },
            false, new BoolGet() { public boolean get() { return c.timestampsExpanded; } }, new BoolSet() { public void set(boolean v) { c.timestampsExpanded = v; } },
            "Chat Search", false, new BoolGet() { public boolean get() { return c.chatSearch; } }, new BoolSet() { public void set(boolean v) { c.chatSearch = v; } },
            false, new BoolGet() { public boolean get() { return c.searchExpanded; } }, new BoolSet() { public void set(boolean v) { c.searchExpanded = v; } }, 0
        ));
        if (c.timestampsExpanded) {
            r.add(Row.togglePairExp(
                "On Hover", false, new BoolGet() { public boolean get() { return c.timestampsOnHover; } }, new BoolSet() { public void set(boolean v) { c.timestampsOnHover = v; } },
                false, null, null,
                "On Messages", false, new BoolGet() { public boolean get() { return c.timestampsOnMessages; } }, new BoolSet() { public void set(boolean v) { c.timestampsOnMessages = v; } },
                false, new BoolGet() { public boolean get() { return c.timestampsOnMessagesExpanded; } }, new BoolSet() { public void set(boolean v) { c.timestampsOnMessagesExpanded = v; } }, 1
            ));
            if (c.timestampsOnMessagesExpanded) {
                r.add(Row.selector("ch_tsCol", "Timestamp Color", mcColors, "Gray", new StrGet() { public String get() { return c.timestampColor; } }, new StrSet() { public void set(String v) { c.timestampColor = v; } }, 2));
                r.add(Row.togglePair(
                    "Italics", false, new BoolGet() { public boolean get() { return c.timestampItalics; } }, new BoolSet() { public void set(boolean v) { c.timestampItalics = v; } },
                    "Bold", false, new BoolGet() { public boolean get() { return c.timestampBold; } }, new BoolSet() { public void set(boolean v) { c.timestampBold = v; } }, 2
                ));
                r.add(Row.toggleSingle("Show Brackets", false, new BoolGet() { public boolean get() { return c.timestampBrackets; } }, new BoolSet() { public void set(boolean v) { c.timestampBrackets = v; } }, 2));
            }
            r.add(Row.togglePair(
                "Twelve Hour Clock", false, new BoolGet() { public boolean get() { return c.twelveHourClock; } }, new BoolSet() { public void set(boolean v) { c.twelveHourClock = v; } },
                "Show AM/PM", false, new BoolGet() { public boolean get() { return c.showAmPm; } }, new BoolSet() { public void set(boolean v) { c.showAmPm = v; } }, 1
            ));
            r.add(Row.toggleSingle("Show Seconds", false, new BoolGet() { public boolean get() { return c.showSeconds; } }, new BoolSet() { public void set(boolean v) { c.showSeconds = v; } }, 1));
        }
        if (c.searchExpanded) {
            r.add(Row.keybind("ch_srKey", "Chat Search Key (with Ctrl)", new StrGet() { public String get() { return c.chatSearchKey; } }, new StrSet() { public void set(String v) { c.chatSearchKey = v; } }, 1));
            r.add(Row.togglePair(
                "Search Keybind Outside Chat", false, new BoolGet() { public boolean get() { return c.searchOutsideChat; } }, new BoolSet() { public void set(boolean v) { c.searchOutsideChat = v; } },
                "Only Show Matches", false, new BoolGet() { public boolean get() { return c.onlyShowMatches; } }, new BoolSet() { public void set(boolean v) { c.onlyShowMatches = v; } }, 1
            ));
            r.add(Row.togglePair(
                "Dim Other Messages", false, new BoolGet() { public boolean get() { return c.dimOtherMessages; } }, new BoolSet() { public void set(boolean v) { c.dimOtherMessages = v; } },
                "Case Sensitive Search", false, new BoolGet() { public boolean get() { return c.caseSensitiveSearch; } }, new BoolSet() { public void set(boolean v) { c.caseSensitiveSearch = v; } }, 1
            ));
            r.add(Row.toggleSingle("Search Operators", false, new BoolGet() { public boolean get() { return c.searchOperators; } }, new BoolSet() { public void set(boolean v) { c.searchOperators = v; } }, 1));
            r.add(Row.selector("ch_hlSt", "Highlight Style", new String[]{"Background", "Underline", "Off"}, "Background", new StrGet() { public String get() { return c.highlightStyle; } }, new StrSet() { public void set(String v) { c.highlightStyle = v; } }, 1));
            r.add(Row.color("ch_hlBg", "Background Color", "#66ffff55", new StrGet() { public String get() { return c.highlightBgColor; } }, new StrSet() { public void set(String v) { c.highlightBgColor = v; } }, 1));
            r.add(Row.toggleSingleExp("Override Button Color", false, new BoolGet() { public boolean get() { return c.overrideButtonColor; } }, new BoolSet() { public void set(boolean v) { c.overrideButtonColor = v; } },
                false, new BoolGet() { public boolean get() { return c.searchOverrideBtnExpanded; } }, new BoolSet() { public void set(boolean v) { c.searchOverrideBtnExpanded = v; } }, 1));
            if (c.searchOverrideBtnExpanded) {
                r.add(Row.color("ch_btnC", "Button Color", "#80000000", new StrGet() { public String get() { return c.searchButtonColor; } }, new StrSet() { public void set(String v) { c.searchButtonColor = v; } }, 2));
            }
        }

        r.add(Row.togglePairExp(
            "Command Aliases", false, new BoolGet() { public boolean get() { return c.commandAliases; } }, new BoolSet() { public void set(boolean v) { c.commandAliases = v; } },
            false, new BoolGet() { public boolean get() { return c.aliasesExpanded; } }, new BoolSet() { public void set(boolean v) { c.aliasesExpanded = v; } },
            "Chat Tabs", false, new BoolGet() { public boolean get() { return c.chatTabs; } }, new BoolSet() { public void set(boolean v) { c.chatTabs = v; } },
            false, new BoolGet() { public boolean get() { return c.tabsExpanded; } }, new BoolSet() { public void set(boolean v) { c.tabsExpanded = v; } }, 0
        ));
        if (c.tabsExpanded) {
            r.add(Row.toggleSingle("Remember Last Open Tab", false, new BoolGet() { public boolean get() { return c.rememberLastTab; } }, new BoolSet() { public void set(boolean v) { c.rememberLastTab = v; } }, 1));
            r.add(Row.toggleSingleExp("Show Current Tab Outside Chat", false, new BoolGet() { public boolean get() { return c.showCurrentTabOutsideChat; } }, new BoolSet() { public void set(boolean v) { c.showCurrentTabOutsideChat = v; } },
                false, new BoolGet() { public boolean get() { return c.tabsShowOutsideExpanded; } }, new BoolSet() { public void set(boolean v) { c.tabsShowOutsideExpanded = v; } }, 1));
            if (c.tabsShowOutsideExpanded) {
                r.add(Row.toggleSingle("Show Without Messages", false, new BoolGet() { public boolean get() { return c.showTabWithoutMessages; } }, new BoolSet() { public void set(boolean v) { c.showTabWithoutMessages = v; } }, 2));
            }
            r.add(Row.toggleSingle("Switch Tab On Chat Command", false, new BoolGet() { public boolean get() { return c.switchTabOnCommand; } }, new BoolSet() { public void set(boolean v) { c.switchTabOnCommand = v; } }, 1));
            r.add(Row.keybind("ch_swTab", "Switch Tab Key (with Ctrl)", new StrGet() { public String get() { return c.switchTabKey; } }, new StrSet() { public void set(String v) { c.switchTabKey = v; } }, 1));
            r.add(Row.toggleSingle("Switch Key Outside Chat", false, new BoolGet() { public boolean get() { return c.switchTabOutsideChat; } }, new BoolSet() { public void set(boolean v) { c.switchTabOutsideChat = v; } }, 1));
            r.add(Row.togglePair(
                "PM Tab", false, new BoolGet() { public boolean get() { return c.pmTab; } }, new BoolSet() { public void set(boolean v) { c.pmTab = v; } },
                "Player PM Tabs", false, new BoolGet() { public boolean get() { return c.playerPmTabs; } }, new BoolSet() { public void set(boolean v) { c.playerPmTabs = v; } }, 1
            ));
            r.add(Row.toggleSingle("Custom Tabs", false, new BoolGet() { public boolean get() { return c.customTabs; } }, new BoolSet() { public void set(boolean v) { c.customTabs = v; } }, 1));
        }

        r.add(Row.toggleSingleExp("Chat Popups", false, new BoolGet() { public boolean get() { return c.chatPopups; } }, new BoolSet() { public void set(boolean v) { c.chatPopups = v; } },
            false, new BoolGet() { public boolean get() { return c.popupsExpanded; } }, new BoolSet() { public void set(boolean v) { c.popupsExpanded = v; } }, 0));
        if (c.popupsExpanded) {
            r.add(Row.selector("ch_popPos", "Popup Position", new String[]{"Top Center", "Top Left", "Top Right", "Bottom Left", "Bottom Right"}, "Top Center", new StrGet() { public String get() { return c.popupPosition; } }, new StrSet() { public void set(String v) { c.popupPosition = v; } }, 1));
            r.add(Row.intSlider("ch_popMax", "Max Shown Popups", 1, 10, 5, new IntGet() { public int get() { return c.maxShownPopups; } }, new IntSet() { public void set(int v) { c.maxShownPopups = v; } }, 1));
            r.add(Row.selector("ch_popSnd", "Popup Sound", sounds, "minecraft:random.orb", new StrGet() { public String get() { return c.popupSound; } }, new StrSet() { public void set(String v) { c.popupSound = v; } }, 1));
            r.add(Row.toggleSingleExp("Override Duration", false, new BoolGet() { public boolean get() { return c.overridePopupDuration; } }, new BoolSet() { public void set(boolean v) { c.overridePopupDuration = v; } },
                false, new BoolGet() { public boolean get() { return c.popupsOverrideDurationExpanded; } }, new BoolSet() { public void set(boolean v) { c.popupsOverrideDurationExpanded = v; } }, 1));
            if (c.popupsOverrideDurationExpanded) {
                r.add(Row.intSlider("ch_popSec", "Seconds Shown", 3, 30, 15, new IntGet() { public int get() { return c.popupSecondsShown; } }, new IntSet() { public void set(int v) { c.popupSecondsShown = v; } }, 2));
            }
            r.add(Row.keybind("ch_p1", "First Button Key", new StrGet() { public String get() { return c.popupFirstKey; } }, new StrSet() { public void set(String v) { c.popupFirstKey = v; } }, 1));
            r.add(Row.keybind("ch_p2", "Second Button Key", new StrGet() { public String get() { return c.popupSecondKey; } }, new StrSet() { public void set(String v) { c.popupSecondKey = v; } }, 1));
            r.add(Row.keybind("ch_p3", "Third Button Key", new StrGet() { public String get() { return c.popupThirdKey; } }, new StrSet() { public void set(String v) { c.popupThirdKey = v; } }, 1));
            r.add(Row.keybind("ch_pd", "Dismiss Key", new StrGet() { public String get() { return c.popupDismissKey; } }, new StrSet() { public void set(String v) { c.popupDismissKey = v; } }, 1));
            r.add(Row.toggleSingle("Hide Request Messages", false, new BoolGet() { public boolean get() { return c.hideRequestMessages; } }, new BoolSet() { public void set(boolean v) { c.hideRequestMessages = v; } }, 1));
            r.add(Row.togglePair(
                "Hypixel Friend Requests", false, new BoolGet() { public boolean get() { return c.hypixelFriendRequests; } }, new BoolSet() { public void set(boolean v) { c.hypixelFriendRequests = v; } },
                "Hypixel Party Invites", false, new BoolGet() { public boolean get() { return c.hypixelPartyInvites; } }, new BoolSet() { public void set(boolean v) { c.hypixelPartyInvites = v; } }, 1
            ));
            r.add(Row.togglePair(
                "Hypixel Duel Requests", false, new BoolGet() { public boolean get() { return c.hypixelDuelRequests; } }, new BoolSet() { public void set(boolean v) { c.hypixelDuelRequests = v; } },
                "Hypixel Guild Invites", false, new BoolGet() { public boolean get() { return c.hypixelGuildInvites; } }, new BoolSet() { public void set(boolean v) { c.hypixelGuildInvites = v; } }, 1
            ));
            r.add(Row.toggleSingle("Teleport Requests", false, new BoolGet() { public boolean get() { return c.teleportRequests; } }, new BoolSet() { public void set(boolean v) { c.teleportRequests = v; } }, 1));
        }

        r.add(Row.section("VISIBILITY", 0));
        r.add(Row.note("CHAT VISIBILITY: " + (c.chatVisible ? "ON" : "OFF")));
        r.add(Row.keybind("ch_visKey", "Toggle Chat Visibility", new StrGet() { public String get() { return c.toggleChatVisibilityKey; } }, new StrSet() { public void set(String v) { c.toggleChatVisibilityKey = v; } }, 0));
        r.add(Row.keybind("ch_peekKey", "Chat Peek Key", new StrGet() { public String get() { return c.chatPeekKey; } }, new StrSet() { public void set(String v) { c.chatPeekKey = v; } }, 0));
        r.add(Row.toggleSingle("Scroll While Peeking", false, new BoolGet() { public boolean get() { return c.scrollWhilePeeking; } }, new BoolSet() { public void set(boolean v) { c.scrollWhilePeeking = v; } }, 0));
        r.add(Row.floatSlider("ch_bgOp", "Background Opacity", 0.0f, 1.0f, 1.0f, new FloatGet() { public float get() { return c.backgroundOpacity; } }, new FloatSet() { public void set(float v) { c.backgroundOpacity = v; } }, 0));
        r.add(Row.floatSlider("ch_inOp", "Input Field Opacity", 0.0f, 1.0f, 1.0f, new FloatGet() { public float get() { return c.inputFieldOpacity; } }, new FloatSet() { public void set(float v) { c.inputFieldOpacity = v; } }, 0));

        r.add(Row.section("NAME HIGHLIGHTING", 0));
        r.add(Row.selector("ch_nmCol", "Highlighted Name Color", nameColors, "Off", new StrGet() { public String get() { return c.highlightedNameColor; } }, new StrSet() { public void set(String v) { c.highlightedNameColor = v; } }, 0));
        r.add(Row.togglePair(
            "Highlight Name Bold", false, new BoolGet() { public boolean get() { return c.highlightNameBold; } }, new BoolSet() { public void set(boolean v) { c.highlightNameBold = v; } },
            "Highlight Name Italic", false, new BoolGet() { public boolean get() { return c.highlightNameItalic; } }, new BoolSet() { public void set(boolean v) { c.highlightNameItalic = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Highlight Name Underline", false, new BoolGet() { public boolean get() { return c.highlightNameUnderline; } }, new BoolSet() { public void set(boolean v) { c.highlightNameUnderline = v; } },
            "Highlight Name Strikethrough", false, new BoolGet() { public boolean get() { return c.highlightNameStrikethrough; } }, new BoolSet() { public void set(boolean v) { c.highlightNameStrikethrough = v; } }, 0
        ));
        r.add(Row.toggleSingle("Highlight Name Obfuscated", false, new BoolGet() { public boolean get() { return c.highlightNameObfuscated; } }, new BoolSet() { public void set(boolean v) { c.highlightNameObfuscated = v; } }, 0));

        r.add(Row.section("FILTER", 0));
        r.add(Row.selector("ch_fltLvl", "Profanity Filter Level", new String[]{"OFF", "LOW", "MEDIUM", "HIGH"}, "OFF", new StrGet() { public String get() { return c.profanityFilterLevel; } }, new StrSet() { public void set(String v) { c.profanityFilterLevel = v; } }, 0));
        r.add(Row.toggleSingle("Hide Filtered Messages", false, new BoolGet() { public boolean get() { return c.hideFilteredMessages; } }, new BoolSet() { public void set(boolean v) { c.hideFilteredMessages = v; } }, 0));
    }

    static void buildTabEditorRows(List<Row> r, final ModuleConfigs.TabEditorConfig c) {
        r.add(Row.toggleSingle("Use 1.7.10 Tablist Design", false,
            new BoolGet() { public boolean get() { return c.use1710Design; } },
            new BoolSet() { public void set(boolean v) { c.use1710Design = v; } }, 0));
        r.add(Row.keybind("tb_key", "Tab Keybind", new StrGet() { public String get() { return c.tabKeybind; } }, new StrSet() { public void set(String v) { c.tabKeybind = v; } }, 0));
        r.add(Row.floatSlider("tb_scale", "Scale", 0.5f, 2.5f, 1.0f,
            new FloatGet() { public float get() { return c.scale; } },
            new FloatSet() { public void set(float v) { c.scale = v; syncScaleToHud("tab_editor", v); } }, 0));
        r.add(Row.toggleSingle("Lock to Vanilla Position", false,
            new BoolGet() { public boolean get() { return c.lockToVanillaPosition; } },
            new BoolSet() { public void set(boolean v) { c.lockToVanillaPosition = v; } }, 0));

        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Toggle Tab", false, new BoolGet() { public boolean get() { return c.toggleTab; } }, new BoolSet() { public void set(boolean v) { c.toggleTab = v; } },
            "Disable Header", false, new BoolGet() { public boolean get() { return c.disableHeader; } }, new BoolSet() { public void set(boolean v) { c.disableHeader = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Display Player Head", false, new BoolGet() { public boolean get() { return c.displayPlayerHead; } }, new BoolSet() { public void set(boolean v) { c.displayPlayerHead = v; } },
            "Disable Footer", false, new BoolGet() { public boolean get() { return c.disableFooter; } }, new BoolSet() { public void set(boolean v) { c.disableFooter = v; } }, 0
        ));
        r.add(Row.toggleSingle("Hide Hypixel NPC", false, new BoolGet() { public boolean get() { return c.hideHypixelNpc; } }, new BoolSet() { public void set(boolean v) { c.hideHypixelNpc = v; } }, 0));

        r.add(Row.section("COLOR", 0));
        r.add(Row.color("tb_hCol", "Header Color", "#80000000", new StrGet() { public String get() { return c.headerColor; } }, new StrSet() { public void set(String v) { c.headerColor = v; } }, 0));
        r.add(Row.color("tb_fCol", "Footer Color", "#80000000", new StrGet() { public String get() { return c.footerColor; } }, new StrSet() { public void set(String v) { c.footerColor = v; } }, 0));
        r.add(Row.color("tb_bCol", "Background Color", "#80000000", new StrGet() { public String get() { return c.backgroundColor; } }, new StrSet() { public void set(String v) { c.backgroundColor = v; } }, 0));
        r.add(Row.toggleSingle("Use Ping Color for Row", false, new BoolGet() { public boolean get() { return c.usePingColorForRow; } }, new BoolSet() { public void set(boolean v) { c.usePingColorForRow = v; } }, 0));
        r.add(Row.color("tb_rCol", "Row Color", "#20ffffff", new StrGet() { public String get() { return c.rowColor; } }, new StrSet() { public void set(String v) { c.rowColor = v; } }, 0));

        r.add(Row.section("NAME", 0));
        r.add(Row.togglePairExp(
            "Highlight Own Name on Tab", false, new BoolGet() { public boolean get() { return c.highlightOwnName; } }, new BoolSet() { public void set(boolean v) { c.highlightOwnName = v; } },
            false, new BoolGet() { public boolean get() { return c.highlightOwnExpanded; } }, new BoolSet() { public void set(boolean v) { c.highlightOwnExpanded = v; } },
            "Add Shadow for Name", false, new BoolGet() { public boolean get() { return c.addShadowForName; } }, new BoolSet() { public void set(boolean v) { c.addShadowForName = v; } },
            false, null, null, 0
        ));
        if (c.highlightOwnExpanded) {
            r.add(Row.color("tb_ownCol", "Tab Name Color", "#ffff0000", new StrGet() { public String get() { return c.ownNameColor; } }, new StrSet() { public void set(String v) { c.ownNameColor = v; } }, 1));
        }
        r.add(Row.toggleSingle("Move Self To Top", false, new BoolGet() { public boolean get() { return c.moveSelfToTop; } }, new BoolSet() { public void set(boolean v) { c.moveSelfToTop = v; } }, 0));

        r.add(Row.section("PING OPTIONS", 0));
        r.add(Row.togglePair(
            "Hide Ping", false, new BoolGet() { public boolean get() { return c.hidePing; } }, new BoolSet() { public void set(boolean v) { c.hidePing = v; } },
            "Hide Ping If Over 500", false, new BoolGet() { public boolean get() { return c.hidePingIfOver500; } }, new BoolSet() { public void set(boolean v) { c.hidePingIfOver500 = v; } }, 0
        ));
        r.add(Row.toggleSingleExp("Display Ping as a Number", false,
            new BoolGet() { public boolean get() { return c.displayPingAsNumber; } },
            new BoolSet() { public void set(boolean v) { c.displayPingAsNumber = v; } },
            false,
            new BoolGet() { public boolean get() { return c.pingNumberExpanded; } },
            new BoolSet() { public void set(boolean v) { c.pingNumberExpanded = v; } }, 0));
        if (c.pingNumberExpanded) {
            r.add(Row.toggleSingle("Ping Number Shadow", false, new BoolGet() { public boolean get() { return c.pingNumberShadow; } }, new BoolSet() { public void set(boolean v) { c.pingNumberShadow = v; } }, 1));
            r.add(Row.toggleSingleExp("Dynamic Ping Number Color", false,
                new BoolGet() { public boolean get() { return c.dynamicPingNumberColor; } },
                new BoolSet() { public void set(boolean v) { c.dynamicPingNumberColor = v; } },
                false,
                new BoolGet() { public boolean get() { return c.dynamicPingExpanded; } },
                new BoolSet() { public void set(boolean v) { c.dynamicPingExpanded = v; } }, 1));
            if (c.dynamicPingExpanded) {
                r.add(Row.color("tb_pLow", "Low Ping Color (< 65)", "#ff55ff55", new StrGet() { public String get() { return c.lowPingColor; } }, new StrSet() { public void set(String v) { c.lowPingColor = v; } }, 2));
                r.add(Row.color("tb_pMed", "Medium Ping Color (> 65)", "#ffffff55", new StrGet() { public String get() { return c.mediumPingColor; } }, new StrSet() { public void set(String v) { c.mediumPingColor = v; } }, 2));
                r.add(Row.color("tb_pHi", "High Ping Color (> 120)", "#ffff5555", new StrGet() { public String get() { return c.highPingColor; } }, new StrSet() { public void set(String v) { c.highPingColor = v; } }, 2));
                r.add(Row.color("tb_pEx", "Extremely High Ping Color (> 250)", "#ffaa0000", new StrGet() { public String get() { return c.extremelyHighPingColor; } }, new StrSet() { public void set(String v) { c.extremelyHighPingColor = v; } }, 2));
            }
            r.add(Row.color("tb_pSt", "Static Ping Number Color", "#ffffff55", new StrGet() { public String get() { return c.staticPingNumberColor; } }, new StrSet() { public void set(String v) { c.staticPingNumberColor = v; } }, 1));
        }
    }

    static void buildNametagsRows(List<Row> r, final ModuleConfigs.NametagsConfig c) {
        r.add(Row.section("GENERAL", 0));
        r.add(Row.togglePair(
            "Show Own Nametag", false, new BoolGet() { public boolean get() { return c.showOwnNametag; } }, new BoolSet() { public void set(boolean v) { c.showOwnNametag = v; } },
            "Nametag Shadow", false, new BoolGet() { public boolean get() { return c.nametagShadow; } }, new BoolSet() { public void set(boolean v) { c.nametagShadow = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Hide Nametags in F1", false, new BoolGet() { public boolean get() { return c.hideNametagsInF1; } }, new BoolSet() { public void set(boolean v) { c.hideNametagsInF1 = v; } },
            "Hide F5 With Passengers", false, new BoolGet() { public boolean get() { return c.hideF5WithPassengers; } }, new BoolSet() { public void set(boolean v) { c.hideF5WithPassengers = v; } }, 0
        ));
        r.add(Row.floatSlider("nt_bg", "Background Opacity", 0.0f, 1.0f, 0.25f,
            new FloatGet() { public float get() { return c.backgroundOpacity; } },
            new FloatSet() { public void set(float v) { c.backgroundOpacity = v; } }, 0));
        r.add(Row.toggleSingleExp("Replace Own Nametag Color", false,
            new BoolGet() { public boolean get() { return c.replaceOwnNametagColor; } },
            new BoolSet() { public void set(boolean v) { c.replaceOwnNametagColor = v; } },
            false,
            new BoolGet() { public boolean get() { return c.replaceOwnColorExpanded; } },
            new BoolSet() { public void set(boolean v) { c.replaceOwnColorExpanded = v; } }, 0));
        if (c.replaceOwnColorExpanded) {
            r.add(Row.color("nt_ownCol", "Own Nametag Color", "#ffffffff",
                new StrGet() { public String get() { return c.ownNametagColor; } },
                new StrSet() { public void set(String v) { c.ownNametagColor = v; } }, 1));
        }
    }

    static void buildNickHiderRows(List<Row> r, final ModuleConfigs.NickHiderConfig c) {
        r.add(Row.section("SELF", 0));
        r.add(Row.togglePair(
            "Hide Name", false, new BoolGet() { public boolean get() { return c.hideName; } }, new BoolSet() { public void set(boolean v) { c.hideName = v; } },
            "Hide Own Skin", false, new BoolGet() { public boolean get() { return c.hideOwnSkin; } }, new BoolSet() { public void set(boolean v) { c.hideOwnSkin = v; } }, 0
        ));
        r.add(Row.textInput("nh_nick", "Nickname", "You",
            new StrGet() { public String get() { return c.nickname; } },
            new StrSet() { public void set(String v) { c.nickname = v; } }, 0));
        r.add(Row.section("OTHERS", 0));
        r.add(Row.togglePair(
            "Hide Others Names", false, new BoolGet() { public boolean get() { return c.hideOthersNames; } }, new BoolSet() { public void set(boolean v) { c.hideOthersNames = v; } },
            "Hide Others Skins", false, new BoolGet() { public boolean get() { return c.hideOthersSkins; } }, new BoolSet() { public void set(boolean v) { c.hideOthersSkins = v; } }, 0
        ));
        r.add(Row.textInput("nh_suf", "Custom Suffix", "Player",
            new StrGet() { public String get() { return c.customSuffix; } },
            new StrSet() { public void set(String v) { c.customSuffix = v; } }, 0));
    }

    static void buildOverlayRows(List<Row> r, final ModuleConfigs.OverlayConfig c) {
        r.add(Row.section("FIRST PERSON OPTIONS", 0));
        r.add(Row.selector("ov_glint", "Show Enchantment Glint", new String[]{"All", "Inventory Only", "None"}, "All",
            new StrGet() { public String get() { return c.enchantmentGlint; } },
            new StrSet() { public void set(String v) { c.enchantmentGlint = v; } }, 0));
        r.add(Row.togglePair(
            "Minimal View Bobbing", false, new BoolGet() { public boolean get() { return c.minimalViewBobbing; } }, new BoolSet() { public void set(boolean v) { c.minimalViewBobbing = v; } },
            "No Map Bobbing", false, new BoolGet() { public boolean get() { return c.noMapBobbing; } }, new BoolSet() { public void set(boolean v) { c.noMapBobbing = v; } }, 0
        ));
        r.add(Row.floatSlider("ov_fo", "Fire Height (Overlay)", 0.0f, 1.0f, 0.50f,
            new FloatGet() { public float get() { return c.fireOverlayHeight; } },
            new FloatSet() { public void set(float v) { c.fireOverlayHeight = v; } }, 0));
        r.add(Row.floatSlider("ov_fb", "Fire Height (Block)", 0.0f, 1.5f, 1.00f,
            new FloatGet() { public float get() { return c.fireBlockHeight; } },
            new FloatSet() { public void set(float v) { c.fireBlockHeight = v; } }, 0));
        r.add(Row.floatSlider("ov_pmk", "Pumpkin Overlay", 0.0f, 1.0f, 0.05f,
            new FloatGet() { public float get() { return c.pumpkinOverlay; } },
            new FloatSet() { public void set(float v) { c.pumpkinOverlay = v; } }, 0));

        r.add(Row.section("WORLD OPTIONS", 0));
        r.add(Row.togglePair(
            "Hide Foliage", false, new BoolGet() { public boolean get() { return c.hideFoliage; } }, new BoolSet() { public void set(boolean v) { c.hideFoliage = v; } },
            "Entity Shadows", false, new BoolGet() { public boolean get() { return c.entityShadows; } }, new BoolSet() { public void set(boolean v) { c.entityShadows = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Show Ground Arrows", false, new BoolGet() { public boolean get() { return c.showGroundArrows; } }, new BoolSet() { public void set(boolean v) { c.showGroundArrows = v; } },
            "Show Stuck Arrows", false, new BoolGet() { public boolean get() { return c.showStuckArrows; } }, new BoolSet() { public void set(boolean v) { c.showStuckArrows = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Hide Placed Skulls", false, new BoolGet() { public boolean get() { return c.hidePlacedSkulls; } }, new BoolSet() { public void set(boolean v) { c.hidePlacedSkulls = v; } },
            "Hide Spawner Mobs", false, new BoolGet() { public boolean get() { return c.hideSpawnerMobs; } }, new BoolSet() { public void set(boolean v) { c.hideSpawnerMobs = v; } }, 0
        ));
        r.add(Row.selector("ov_ep", "Hide Endportals", new String[]{"Never", "Always"}, "Never",
            new StrGet() { public String get() { return c.hideEndportals; } },
            new StrSet() { public void set(String v) { c.hideEndportals = v; } }, 0));

        r.add(Row.section("TEXTURE OPTIONS", 0));
        r.add(Row.togglePairExp(
            "Clear Glass", false, new BoolGet() { public boolean get() { return c.clearGlass; } }, new BoolSet() { public void set(boolean v) { c.clearGlass = v; } },
            false, new BoolGet() { public boolean get() { return c.clearGlassExpanded; } }, new BoolSet() { public void set(boolean v) { c.clearGlassExpanded = v; } },
            "Ore Outlines", false, new BoolGet() { public boolean get() { return c.oreOutlines; } }, new BoolSet() { public void set(boolean v) { c.oreOutlines = v; } },
            false, new BoolGet() { public boolean get() { return false; } }, new BoolSet() { public void set(boolean v) {} }, 0
        ));
        if (c.clearGlassExpanded) {
            r.add(Row.floatSlider("ov_cgt", "Glass Visibility", 0.0f, 1.0f, 0.0f,
                new FloatGet() { public float get() { return c.clearGlassTransparency; } },
                new FloatSet() { public void set(float v) { c.clearGlassTransparency = v; } }, 1));
            r.add(Row.togglePair(
                "Clear Colored Glass", false, new BoolGet() { public boolean get() { return c.clearColoredGlass; } }, new BoolSet() { public void set(boolean v) { c.clearColoredGlass = v; } },
                "Hide Glass Outlines", false, new BoolGet() { public boolean get() { return c.clearGlassOutlines; } }, new BoolSet() { public void set(boolean v) { c.clearGlassOutlines = v; } }, 1
            ));
        }
        r.add(Row.togglePairExp(
            "Water Source Outline", false, new BoolGet() { public boolean get() { return c.waterSourceOutline; } }, new BoolSet() { public void set(boolean v) { c.waterSourceOutline = v; } },
            false, new BoolGet() { public boolean get() { return c.waterOutlineExpanded; } }, new BoolSet() { public void set(boolean v) { c.waterOutlineExpanded = v; } },
            "Lava Source Outline", false, new BoolGet() { public boolean get() { return c.lavaSourceOutline; } }, new BoolSet() { public void set(boolean v) { c.lavaSourceOutline = v; } },
            false, new BoolGet() { public boolean get() { return c.lavaOutlineExpanded; } }, new BoolSet() { public void set(boolean v) { c.lavaOutlineExpanded = v; } }, 0
        ));
        if (c.waterOutlineExpanded) {
            r.add(Row.intSlider("ov_wt", "Outline Thickness", 1, 5, 1,
                new IntGet() { public int get() { return c.waterOutlineThickness; } },
                new IntSet() { public void set(int v) { c.waterOutlineThickness = v; } }, 1));
            r.add(Row.color("ov_wc", "Color", "#ff0000ff",
                new StrGet() { public String get() { return c.waterOutlineColor; } },
                new StrSet() { public void set(String v) { c.waterOutlineColor = v; } }, 1));
        }
        if (c.lavaOutlineExpanded) {
            r.add(Row.intSlider("ov_lt", "Outline Thickness", 1, 5, 1,
                new IntGet() { public int get() { return c.lavaOutlineThickness; } },
                new IntSet() { public void set(int v) { c.lavaOutlineThickness = v; } }, 1));
            r.add(Row.color("ov_lc", "Color", "#ffff5500",
                new StrGet() { public String get() { return c.lavaOutlineColor; } },
                new StrSet() { public void set(String v) { c.lavaOutlineColor = v; } }, 1));
        }
        if (dev.elistrr.com.module.runtime.Mc.V18) {
            r.add(Row.togglePair(
                "Cobweb Outline", false, new BoolGet() { public boolean get() { return c.cobwebOutline; } }, new BoolSet() { public void set(boolean v) { c.cobwebOutline = v; } },
                "Barrier Outlines", false, new BoolGet() { public boolean get() { return c.barrierOutlines; } }, new BoolSet() { public void set(boolean v) { c.barrierOutlines = v; } }, 0
            ));
        } else {
            r.add(Row.toggleSingle("Cobweb Outline", false,
                new BoolGet() { public boolean get() { return c.cobwebOutline; } },
                new BoolSet() { public void set(boolean v) { c.cobwebOutline = v; } }, 0));
        }
        r.add(Row.togglePairExp(
            "Colored String", false, new BoolGet() { public boolean get() { return c.coloredString; } }, new BoolSet() { public void set(boolean v) { c.coloredString = v; } },
            false, new BoolGet() { public boolean get() { return c.coloredStringExpanded; } }, new BoolSet() { public void set(boolean v) { c.coloredStringExpanded = v; } },
            "Custom XP Color", false, new BoolGet() { public boolean get() { return c.customXpColor; } }, new BoolSet() { public void set(boolean v) { c.customXpColor = v; } },
            false, new BoolGet() { public boolean get() { return c.customXpExpanded; } }, new BoolSet() { public void set(boolean v) { c.customXpExpanded = v; } }, 0
        ));
        if (c.coloredStringExpanded) {
            r.add(Row.toggleSingle("Bold String", false,
                new BoolGet() { public boolean get() { return c.boldString; } },
                new BoolSet() { public void set(boolean v) { c.boldString = v; } }, 1));
            r.add(Row.color("ov_sc", "Color", "#ffff0000",
                new StrGet() { public String get() { return c.stringColor; } },
                new StrSet() { public void set(String v) { c.stringColor = v; } }, 1));
        }
        if (c.customXpExpanded) {
            r.add(Row.color("ov_xo", "Orb Color", "#8080ff20",
                new StrGet() { public String get() { return c.xpOrbColor; } },
                new StrSet() { public void set(String v) { c.xpOrbColor = v; } }, 1));
            r.add(Row.color("ov_xt", "Hotbar Text Color", "#ff80ff20",
                new StrGet() { public String get() { return c.xpTextColor; } },
                new StrSet() { public void set(String v) { c.xpTextColor = v; } }, 1));
        }
        r.add(Row.togglePairExp(
            "Custom Fishing Line", false, new BoolGet() { public boolean get() { return c.customFishingLine; } }, new BoolSet() { public void set(boolean v) { c.customFishingLine = v; } },
            false, new BoolGet() { public boolean get() { return c.customFishingLineExpanded; } }, new BoolSet() { public void set(boolean v) { c.customFishingLineExpanded = v; } },
            "Custom GUI Colors", false, new BoolGet() { public boolean get() { return c.customGuiColors; } }, new BoolSet() { public void set(boolean v) { c.customGuiColors = v; } },
            false, new BoolGet() { public boolean get() { return c.customGuiColorsExpanded; } }, new BoolSet() { public void set(boolean v) { c.customGuiColorsExpanded = v; } }, 0
        ));
        if (c.customFishingLineExpanded) {
            r.add(Row.color("ov_fl", "Fishing Line Color", "#ff000000",
                new StrGet() { public String get() { return c.fishingLineColor; } },
                new StrSet() { public void set(String v) { c.fishingLineColor = v; } }, 1));
        }
        if (c.customGuiColorsExpanded) {
            r.add(Row.color("ov_gc", "GUI Color", "#ff9bb4e8",
                new StrGet() { public String get() { return c.guiColor; } },
                new StrSet() { public void set(String v) { c.guiColor = v; } }, 1));
        }
        r.add(Row.togglePairExp(
            "Custom Health Color", false, new BoolGet() { public boolean get() { return c.customHealthColor; } }, new BoolSet() { public void set(boolean v) { c.customHealthColor = v; } },
            false, new BoolGet() { public boolean get() { return c.customHealthExpanded; } }, new BoolSet() { public void set(boolean v) { c.customHealthExpanded = v; } },
            "Custom Hunger Color", false, new BoolGet() { public boolean get() { return c.customHungerColor; } }, new BoolSet() { public void set(boolean v) { c.customHungerColor = v; } },
            false, new BoolGet() { public boolean get() { return c.customHungerExpanded; } }, new BoolSet() { public void set(boolean v) { c.customHungerExpanded = v; } }, 0
        ));
        if (c.customHealthExpanded) {
            r.add(Row.color("ov_hc", "Health Color", "#ff3e3e3e",
                new StrGet() { public String get() { return c.healthColor; } },
                new StrSet() { public void set(String v) { c.healthColor = v; } }, 1));
            r.add(Row.selector("ov_hm", "Color Mode", new String[]{"Recolor", "Replace"}, "Recolor",
                new StrGet() { public String get() { return c.healthColorMode; } },
                new StrSet() { public void set(String v) { c.healthColorMode = v; } }, 1));
        }
        if (c.customHungerExpanded) {
            r.add(Row.color("ov_hu", "Hunger Color", "#ffb88458",
                new StrGet() { public String get() { return c.hungerColor; } },
                new StrSet() { public void set(String v) { c.hungerColor = v; } }, 1));
        }

        r.add(Row.section("ENTITY RENDER OPTIONS", 0));
        r.add(Row.togglePair(
            "Headless Horse", false, new BoolGet() { public boolean get() { return c.headlessHorse; } }, new BoolSet() { public void set(boolean v) { c.headlessHorse = v; } },
            "Disable Death Animation", false, new BoolGet() { public boolean get() { return c.disableDeathAnimation; } }, new BoolSet() { public void set(boolean v) { c.disableDeathAnimation = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Disable Damage Overlay", false, new BoolGet() { public boolean get() { return c.disableDamageOverlay; } }, new BoolSet() { public void set(boolean v) { c.disableDamageOverlay = v; } },
            "Disable Fire Overlay", false, new BoolGet() { public boolean get() { return c.disableFireOverlay; } }, new BoolSet() { public void set(boolean v) { c.disableFireOverlay = v; } }, 0
        ));

        r.add(Row.section("ARMOR OPTIONS", 0));
        r.add(Row.togglePair(
            "Hide Helmet", false, new BoolGet() { public boolean get() { return c.hideHelmet; } }, new BoolSet() { public void set(boolean v) { c.hideHelmet = v; } },
            "Hide Chestplate", false, new BoolGet() { public boolean get() { return c.hideChestplate; } }, new BoolSet() { public void set(boolean v) { c.hideChestplate = v; } }, 0
        ));
        r.add(Row.togglePair(
            "Hide Leggings", false, new BoolGet() { public boolean get() { return c.hideLeggings; } }, new BoolSet() { public void set(boolean v) { c.hideLeggings = v; } },
            "Hide Boots", false, new BoolGet() { public boolean get() { return c.hideBoots; } }, new BoolSet() { public void set(boolean v) { c.hideBoots = v; } }, 0
        ));
        r.add(Row.toggleSingle("Only Hide for Self", false,
            new BoolGet() { public boolean get() { return c.onlyHideForSelf; } },
            new BoolSet() { public void set(boolean v) { c.onlyHideForSelf = v; } }, 0));
    }
}