package dev.elistrr.com.module.runtime;

import java.util.ArrayList;
import java.util.List;

final class Teammates {
    private static final Mc.F PLAYERS = Mc.f("adm.j", "ahb.h");
    private static final Mc.M TEAM = Mc.m("pr.bO", "sv.bt");
    private static final Mc.M SAME_TEAM = Mc.m("pr.c", "sv.c", "pr|sv");
    private static List<double[]> cached = new ArrayList<double[]>();
    private static long updatedMs = 0L;

    private Teammates() {
    }

    static List<double[]> positions() {
        long now = System.currentTimeMillis();
        if (now - updatedMs < 50L) {
            return cached;
        }
        updatedMs = now;
        List<double[]> out = new ArrayList<double[]>();
        Object mc = Mc.instance();
        Object self = Mc.PLAYER.get(mc);
        Object world = Mc.WORLD.get(mc);
        if (self != null && world != null && TEAM.call(self) != null) {
            List<?> players = (List<?>) PLAYERS.get(world);
            for (int i = 0; players != null && i < players.size(); i++) {
                Object other = players.get(i);
                if (other != self && SAME_TEAM.callBool(self, other)) {
                    out.add(new double[]{Mc.X.getDouble(other), Mc.Z.getDouble(other)});
                }
            }
        }
        cached = out;
        return out;
    }
}