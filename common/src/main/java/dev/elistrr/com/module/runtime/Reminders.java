package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ComSettings;

public final class Reminders {
    private static final Mc.F REDUCED_OPTION = Mc.f("avh.w", "bbj.i");
    private static final Mc.M PLAYER_REDUCED = Mc.m("wn.cq", "yz.cq");
    private static final int WARN = 0xFFE0A030;
    private static boolean debugWasOpen = false;
    private static boolean fullbrightWasOn = false;

    private Reminders() {
    }

    private static ComSettings settings() {
        return ComRuntime.getProfiles().getActiveProfile().settings;
    }

    public static void onServerJoin() {
        if (settings().lightingModAutoDisableNotice && ComRuntime.isModuleEnabled("lighting") && FullbrightState.blockedByServer()) {
            ComNotifications.show("Fullbright turned off", "It comes back when you leave the server", WARN, 5000L);
        }
        if (settings().fullBrightLightingWarning && FullbrightState.isEnabled()) {
            fullbrightWasOn = true;
            warnFullbright();
        }
    }

    private static void warnFullbright() {
        ComNotifications.show("Fullbright is on", "Not every server allows it", WARN, 5000L);
    }

    public static void tick(Object mc, boolean inWorld) {
        boolean fullbright = FullbrightState.isEnabled();
        if (fullbright && !fullbrightWasOn && inWorld && ServerTools.isOnServer() && settings().fullBrightLightingWarning) {
            warnFullbright();
        }
        fullbrightWasOn = fullbright;

        int rate = RawMouse.takeHighRate();
        if (rate > 0 && settings().highPollingRateWarning) {
            ComNotifications.show("High mouse polling rate", "About " + (rate / 100 * 100) + " Hz, 1000 Hz runs smoother", WARN, 8000L);
        }

        boolean debugOpen = inWorld && F3DisplayState.debugScreenOpen;
        if (Mc.V18 && debugOpen && !debugWasOpen && settings().reducedDebugInfoWarning) {
            Object gs = Mc.SETTINGS.get(mc);
            Object player = Mc.PLAYER.get(mc);
            if (gs != null && REDUCED_OPTION.getBool(gs)) {
                ComNotifications.show("Reduced Debug Info is on", "Turn it off in the Chat Settings", WARN, 6000L);
            } else if (player != null && PLAYER_REDUCED.callBool(player)) {
                ComNotifications.show("Reduced Debug Info is on", "This world or server hides F3 details", WARN, 6000L);
            }
        }
        debugWasOpen = debugOpen;
    }
}