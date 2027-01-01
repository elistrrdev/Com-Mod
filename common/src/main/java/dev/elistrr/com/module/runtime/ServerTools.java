package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ComSettings;
import dev.elistrr.com.render.ComGL;
import dev.elistrr.com.render.VanillaFont;
import org.lwjgl.input.Mouse;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class ServerTools {
    private static final long RECONNECT_DELAY_MS = 5000L;
    private static final int MAX_RECONNECTS = 5;
    private static final long CONFIRM_MS = 4000L;
    private static final Set<String> TRANSFER_COMMANDS = new HashSet<String>(Arrays.asList(
        "server", "hub", "lobby", "l", "leave", "join", "play", "send", "goto", "connect", "transfer", "warp", "party", "p", "swserver", "switch"
    ));
    private static final Mc.F MENU_LIST = Mc.f("azh.h", "bfz.h");
    private static final Mc.F MENU_SERVERS = Mc.f("azh.i", "bfz.i");
    private static final Mc.M MENU_SELECT = Mc.m("azh.b", "bfz.b", int.class);
    private static final Mc.M LIST_SLOT_AT = Mc.m("awi.c", "bcm.c", int.class, int.class);
    private static final Mc.M LIST_REFRESH = Mc.m("azl.a", "bge.a", "bdf|bjp");
    private static final Mc.F LIST_TOP = Mc.f("awi.d", "bcm.b");
    private static final Mc.F LIST_BOTTOM = Mc.f("awi.e", "bcm.c");
    private static final Mc.F LIST_CLICK_Y = Mc.f("awi.l", "bcm.o");
    private static final Mc.F LIST_SCROLL = Mc.f("awi.n", "bcm.q");
    private static final Mc.M SERVERS_SWAP = Mc.m("bdf.a", "bjp.a", int.class, int.class);
    private static final Mc.M SERVERS_SAVE = Mc.m("bdf.b", "bjp.b");
    private static final Mc.M SERVERS_COUNT = Mc.m("bdf.c", "bjp.c");
    private static final Mc.M CURRENT_SERVER = Mc.m("ave.D", "bao.E");
    private static final Mc.F SERVER_IP = Mc.f("bde.b", "bjn.b");
    private static final Mc.M SERVER_BRAND = Mc.m("bew.w", "bjk.l");
    private static final Mc.F SERVER_NAME = Mc.f("bde.a", "bjn.a");
    private static final Mc.M CLICK_ACTION = Mc.m("et.a", "fh.a");
    private static final Mc.M CLICK_VALUE = Mc.m("et.b", "fh.b");
    private static final Mc.M COMP_STYLE = Mc.m("eu.b", "fj.b");
    private static final Mc.M STYLE_CLICK = Mc.m("ez.h", "fn.h");

    private static Object lastServer;
    private static Object reconnectScreen;
    private static long reconnectAtMs;
    private static int reconnects;
    private static long joinedAtMs;
    private static boolean wasInWorld;
    private static boolean onHypixel;
    private static boolean dragPressed;
    private static int dragSlot = -1;
    private static float dragScroll;
    private static String pendingCommand = "";
    private static long pendingUntilMs;

    private ServerTools() {
    }

    private static ComSettings settings() {
        return ComRuntime.getProfiles().getActiveProfile().settings;
    }

    public static boolean isOnServer() {
        return wasInWorld && lastServer != null;
    }

    public static boolean isOnHypixel() {
        return onHypixel;
    }

    private static boolean isHypixel(Object mc, Object server) {
        Object ip = SERVER_IP.get(server);
        String host = ip == null ? "" : ip.toString().trim().toLowerCase(Locale.ROOT);
        int port = host.indexOf(':');
        if (port >= 0) {
            host = host.substring(0, port);
        }
        if (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
        }
        if (host.equals("hypixel.net") || host.endsWith(".hypixel.net")) {
            return true;
        }
        Object player = Mc.PLAYER.get(mc);
        Object brand = player == null ? null : SERVER_BRAND.call(player);
        return brand != null && brand.toString().toLowerCase(Locale.ROOT).contains("hypixel");
    }

    public static void tick(Object mc, boolean inWorld) {
        long now = System.currentTimeMillis();
        if (!inWorld) {
            onHypixel = false;
        }
        if (inWorld) {
            Object server = CURRENT_SERVER.call(mc);
            onHypixel = server != null && isHypixel(mc, server);
            if (!wasInWorld) {
                joinedAtMs = now;
                lastServer = server;
                if (server != null) {
                    if (settings().serverNotifications) {
                        Object ip = SERVER_IP.get(server);
                        Object name = SERVER_NAME.get(server);
                        String title = name == null || name.toString().trim().isEmpty() ? "Server" : name.toString();
                        ComNotifications.show("Joined " + title, ip == null ? "" : ip.toString(), 0xFF759EE5, 3500L);
                    }
                    Reminders.onServerJoin();
                }
            } else if (server != null) {
                lastServer = server;
            }
            if (reconnects > 0 && now - joinedAtMs > 15000L) {
                reconnects = 0;
            }
        }
        wasInWorld = inWorld;
    }

    public static void onDisconnectScreen(Object screen) {
        if (reconnectScreen == screen) {
            return;
        }
        reconnectScreen = screen;
        reconnectAtMs = 0L;
        if (settings().autoReconnect && lastServer != null && reconnects < MAX_RECONNECTS) {
            reconnectAtMs = System.currentTimeMillis() + RECONNECT_DELAY_MS;
        }
    }

    public static void renderDisconnectScreen(Object screen) {
        if (screen != reconnectScreen || lastServer == null || !settings().autoReconnect) {
            return;
        }
        int w = Mc.SCREEN_W.getInt(screen);
        int h = Mc.SCREEN_H.getInt(screen);
        long left = reconnectAtMs - System.currentTimeMillis();
        String text = reconnectAtMs == 0L
            ? "Auto Reconnect stopped after " + MAX_RECONNECTS + " tries"
            : "Reconnecting in " + Math.max(1L, (left + 999L) / 1000L) + "s... (" + (reconnects + 1) + "/" + MAX_RECONNECTS + ")";
        ComGL.beginOverlay(w, h);
        try {
            VanillaFont.drawString(text, (w - VanillaFont.getWidth(text, 1.0f)) * 0.5f, h - 24.0f, 1.0f, 0xFF9CC0FF, true);
        } finally {
            ComGL.endOverlay();
        }
        if (reconnectAtMs == 0L || left > 0L) {
            return;
        }
        reconnectAtMs = 0L;
        reconnects++;
        Object mc = Mc.instance();
        Object menu = Mc.create("aya", "bee", new Object[0]);
        Object list = Mc.create("azh", "bfz", new Object[]{"axu|bdw"}, menu);
        Object connecting = list == null ? null : Mc.create("awz", "bcx", new Object[]{"axu|bdw", "ave|bao", "bde|bjn"}, list, mc, lastServer);
        if (connecting != null) {
            ComDebug.log("auto reconnect try " + reconnects);
            Mc.DISPLAY_SCREEN.call(mc, connecting);
        }
    }

    public static void updateServerDrag(Object screen, int mouseX, int mouseY) {
        boolean down = Mouse.isButtonDown(0);
        Object list = MENU_LIST.get(screen);
        Object servers = MENU_SERVERS.get(screen);
        if (!settings().dragToReorderServers || !down || list == null || servers == null) {
            dragPressed = down;
            dragSlot = -1;
            return;
        }
        boolean inside = mouseY >= LIST_TOP.getInt(list) && mouseY <= LIST_BOTTOM.getInt(list);
        int slot = inside ? LIST_SLOT_AT.callInt(list, Integer.valueOf(mouseX), Integer.valueOf(mouseY)) : -1;
        int count = SERVERS_COUNT.callInt(servers);
        if (!dragPressed) {
            dragPressed = true;
            dragSlot = slot >= 0 && slot < count ? slot : -1;
            dragScroll = (float) LIST_SCROLL.getDouble(list);
        }
        if (dragSlot < 0) {
            return;
        }
        LIST_CLICK_Y.set(list, Mc.V18 ? (Object) Integer.valueOf(-2) : (Object) Float.valueOf(-2.0f));
        LIST_SCROLL.set(list, Float.valueOf(dragScroll));
        if (slot < 0 || slot >= count || slot == dragSlot) {
            return;
        }
        int step = slot > dragSlot ? 1 : -1;
        while (dragSlot != slot) {
            SERVERS_SWAP.call(servers, Integer.valueOf(dragSlot), Integer.valueOf(dragSlot + step));
            dragSlot += step;
        }
        SERVERS_SAVE.call(servers);
        LIST_REFRESH.call(list, servers);
        MENU_SELECT.call(screen, Integer.valueOf(dragSlot));
    }

    public static boolean blockComponentClick(Object component) {
        if (component == null || !settings().verifyTransferRequests) {
            return false;
        }
        Object style = COMP_STYLE.call(component);
        Object click = style == null ? null : STYLE_CLICK.call(style);
        if (click == null || !"RUN_COMMAND".equals(String.valueOf(((Enum<?>) CLICK_ACTION.call(click)).name()))) {
            return false;
        }
        String command = CLICK_VALUE.callString(click).trim();
        if (!isTransferCommand(command)) {
            return false;
        }
        long now = System.currentTimeMillis();
        if (command.equals(pendingCommand) && now < pendingUntilMs) {
            pendingCommand = "";
            return false;
        }
        pendingCommand = command;
        pendingUntilMs = now + CONFIRM_MS;
        ComNotifications.show("Click again to confirm", command.length() > 34 ? command.substring(0, 32) + ".." : command, 0xFFE0A030, CONFIRM_MS);
        return true;
    }

    static boolean isTransferCommand(String command) {
        if (command == null || !command.startsWith("/")) {
            return false;
        }
        String word = command.substring(1).trim().split("\\s+")[0].toLowerCase();
        int colon = word.indexOf(':');
        return TRANSFER_COMMANDS.contains(colon >= 0 ? word.substring(colon + 1) : word);
    }

    private static final Mc.F INGAME_GUI = Mc.f("ave.q", "bao.r");
    private static final Mc.M CHAT_GUI = Mc.m("avo.d", "bbv.b");
    private static final Mc.M CHAT_COMPONENT = Mc.m("avt.a", "bcc.a", int.class, int.class);

    public static boolean blockHoveredChatClick() {
        Object chat = CHAT_GUI.call(INGAME_GUI.get(Mc.instance()));
        Object component = CHAT_COMPONENT.call(chat, Integer.valueOf(org.lwjgl.input.Mouse.getX()), Integer.valueOf(org.lwjgl.input.Mouse.getY()));
        return component != null && blockComponentClick(component);
    }
}