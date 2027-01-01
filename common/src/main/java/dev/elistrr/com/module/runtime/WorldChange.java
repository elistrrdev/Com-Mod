package dev.elistrr.com.module.runtime;

public final class WorldChange {
    private WorldChange() {
    }

    public static void forget() {
        ComboReachState.forgetWorld();
        ModuleSnapshots.forgetWorld();
        PlayerNames.forgetWorld();
        ScoreRows.forgetWorld();
        TabRows.drop();
        WorldOverlays.forgetWorld();
    }
}