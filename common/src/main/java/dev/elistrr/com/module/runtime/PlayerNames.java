package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class PlayerNames {
    private static final long PING_LIFE_MS = 1000L;
    private static final Mc.M CONNECTION = Mc.m("ave.u", "bao.v");
    private static final Mc.M INFO_MAP = Mc.m("bcy.d", null);
    private static final Mc.F INFO_LIST = Mc.f(null, "bjb.b");
    private static final Mc.M INFO_PROFILE = Mc.m("bdc.a", null);
    private static final Mc.M PROFILE_NAME = Mc.m("com.mojang.authlib.GameProfile.getName", null);
    private static final Mc.M INFO_PING = Mc.m("bdc.c", null);
    private static final Mc.F OLD_INFO_NAME = Mc.f(null, "bjl.a");
    private static final Mc.F OLD_INFO_PING = Mc.f(null, "bjl.b");
    private static final Mc.F WORLD_PLAYERS = Mc.f("adm.j", "ahb.h");
    private static final Mc.M NAME = Mc.m("wn.e_", "yz.b_");

    private static final Map<String, Integer> PINGS = new HashMap<String, Integer>();
    private static long pingsMs = 0L;
    private static Object namedPlayer = null;

    private PlayerNames() {
    }

    static void forgetWorld() {
        namedPlayer = null;
    }

    public static void update(Object mc, Object world, Object player) {
        if (player != namedPlayer) {
            namedPlayer = player;
            Object name = NAME.call(player);
            if (name != null) {
                NickHiderState.setLocalPlayerName(name.toString());
            }
        }
        if (!NickHiderState.isEnabled() || !NickHiderState.cfg().hideOthersNames) {
            return;
        }
        List<?> players = (List<?>) WORLD_PLAYERS.get(world);
        Collection<?> infos = infos(mc);
        if (!NickHiderState.listChanged(players, infos)) {
            return;
        }
        for (Object info : infos) {
            NickHiderState.registerOtherPlayer(name(info));
        }
        if (players != null) {
            for (int i = 0; i < players.size(); i++) {
                Object other = players.get(i);
                Object name = other == null || other == player ? null : NAME.call(other);
                if (name != null) {
                    NickHiderState.registerOtherPlayer(name.toString());
                }
            }
        }
    }

    public static int ping(Object mc, Object entity) {
        Object name = entity == null || !Mc.is(entity, "wn", "yz") ? null : NAME.call(entity);
        if (name == null) {
            return -1;
        }
        long now = System.currentTimeMillis();
        if (now - pingsMs >= PING_LIFE_MS || now < pingsMs) {
            pingsMs = now;
            PINGS.clear();
            for (Object info : infos(mc)) {
                String key = name(info).toLowerCase(Locale.ROOT);
                if (!key.isEmpty() && !PINGS.containsKey(key)) {
                    PINGS.put(key, Integer.valueOf(Mc.V18 ? INFO_PING.callInt(info) : OLD_INFO_PING.getInt(info)));
                }
            }
        }
        Integer ping = PINGS.get(name.toString().toLowerCase(Locale.ROOT));
        return ping == null ? -1 : ping.intValue();
    }

    public static String withPing(String text, Object mc, Object entity) {
        dev.elistrr.com.config.ModuleConfigs.PingConfig cfg = ComRuntime.getModuleConfigs().ping;
        if (text == null || !cfg.pingNametag || !cfg.renderPingAboveNames || !ComRuntime.isModuleEnabled("ping")) {
            return text;
        }
        int ping = ping(mc, entity);
        if (ping < 0) {
            return text;
        }
        return text + " " + (ping < 65 ? "\u00a7a" : ping < 120 ? "\u00a7e" : ping < 250 ? "\u00a7c" : "\u00a74") + ping + "ms";
    }

    private static Collection<?> infos(Object mc) {
        Object connection = CONNECTION.call(mc);
        Object list = connection == null ? null : Mc.V18 ? INFO_MAP.call(connection) : INFO_LIST.get(connection);
        return list instanceof Collection ? (Collection<?>) list : Collections.emptyList();
    }

    private static String name(Object info) {
        if (info == null) {
            return "";
        }
        if (!Mc.V18) {
            return String.valueOf(OLD_INFO_NAME.get(info));
        }
        Object profile = INFO_PROFILE.call(info);
        return profile == null ? "" : PROFILE_NAME.callString(profile);
    }
}