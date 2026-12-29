package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ProfileManager;
import dev.elistrr.com.render.ComPauseMenuRenderer;

public final class ComTick {
    private static final Mc.M LOAD_RENDERERS = Mc.m("bfr.a", "bma.a");
    private static boolean guiWasOpen = false;
    private static boolean cycleWasDown = false;
    private static boolean nametagsWasDown = false;

    private ComTick() {
    }

    public static void run(Object mc, boolean inWorld, boolean guiOpen) {
        boolean playing = inWorld && !guiOpen;
        ServerTools.tick(mc, inWorld);
        Reminders.tick(mc, inWorld);
        if (guiOpen) {
            RawMouse.resetPending();
        }
        if (playing) {
            ComPauseMenuRenderer.playing();
        }
        if (guiWasOpen && playing) {
            KeyHandling.resyncHeldKeys();
        }
        guiWasOpen = guiOpen;

        boolean cycle = playing && KeyHandling.isBindDown(ComRuntime.getProfiles().getActiveProfile().settings.cycleModProfilesKey);
        if (cycle && !cycleWasDown) {
            cycleProfile();
        }
        cycleWasDown = cycle;

        boolean nametags = playing && KeyHandling.isBindDown(ComRuntime.getProfiles().getActiveProfile().settings.keyToggleAllNametags);
        if (nametags && !nametagsWasDown) {
            OverlayState.allNametagsHidden = !OverlayState.allNametagsHidden;
            ComNotifications.show("Nametags", OverlayState.allNametagsHidden ? "Hidden" : "Shown", 0xFF759EE5, 2200L);
        }
        nametagsWasDown = nametags;

        if (dev.elistrr.com.hud.HudElement.consumeAnchorsAdopted()) {
            ComRuntime.getHud().savePositionsToProfile();
        }
        PackTextureEffects.applyAll();
        if (OverlayState.refreshChunkOptions() && inWorld) {
            LOAD_RENDERERS.call(Mc.RENDER_GLOBAL.get(mc));
        }
        WorldOverlays.tick(Mc.WORLD.get(mc), Mc.PLAYER.get(mc));
    }

    private static void cycleProfile() {
        ProfileManager pm = ComRuntime.getProfiles();
        int count = pm.getProfiles().size();
        if (count < 2) {
            ComNotifications.show("Mod Profiles", "There is only one profile", 0xFFE0A030, 2200L);
            return;
        }
        int next = (pm.getProfiles().indexOf(pm.getActiveProfile()) + 1) % count;
        pm.setActiveIndex(next);
        ComRuntime.getHud().loadPositionsFromProfile();
        ComRuntime.notifyVisualChange();
        ComNotifications.show("Mod Profile", pm.getActiveProfile().name, 0xFF759EE5, 2200L);
    }
}