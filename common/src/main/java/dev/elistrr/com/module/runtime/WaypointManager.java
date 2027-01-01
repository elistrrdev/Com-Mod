package dev.elistrr.com.module.runtime;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.config.SafeStore;

import java.io.File;
import java.io.Reader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public final class WaypointManager {
    public interface GroundFinder {
        Integer findGroundY(int x, int y, int z, int dimension);
    }

    public static GroundFinder groundFinder = null;
    public static String lastError = "";
    public static long lastErrorUntilMs = 0L;

    public static final class Waypoint {
        public String id = UUID.randomUUID().toString();
        public String name = "Waypoint";
        public int x = 0;
        public int y = 64;
        public int z = 0;
        public int dimension = 0;
        public String worldKey = "default";
        public String color = "#ff55aaff";
        public boolean visible = true;
        public boolean showText = true;
        public boolean showBeam = true;
        public boolean highlightBlock = true;
        public boolean showDistance = true;
        public boolean deathWaypoint = false;
        public long createdMs = System.currentTimeMillis();
        transient float beamShown = 0.0f;
        transient float labelShown = 0.0f;
        transient float blockShown = 0.0f;
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<Waypoint> WAYPOINTS = new ArrayList<Waypoint>();
    private static volatile List<Waypoint> renderable = null;
    private static int renderableDimension = 0;
    private static String renderableWorld = "";
    private static boolean loaded = false;
    private static boolean displayVisible = true;
    private static boolean wasDead = false;
    private static boolean menuKeyWasDown = false;
    private static boolean createKeyWasDown = false;
    private static boolean quickKeyWasDown = false;
    private static boolean toggleKeyWasDown = false;
    public static String currentWorldKey = "default";
    public static int currentDimension = 0;
    public static boolean requestOpenCreateModal = false;

    private WaypointManager() {
    }

    private static File getFile() {
        String appdata = System.getenv("APPDATA");
        if (appdata == null || appdata.trim().isEmpty()) {
            return new File("com-waypoints.json");
        }
        return new File(new File(new File(appdata, "Com-Client"), "game"), "com-waypoints.json");
    }

    public static synchronized void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        File f = getFile();
        if (!f.exists()) {
            return;
        }
        List<Waypoint> parsed = SafeStore.load(f, new SafeStore.Parser<List<Waypoint>>() {
            @Override
            public List<Waypoint> parse(Reader reader) {
                Type listType = new TypeToken<List<Waypoint>>() {}.getType();
                return GSON.fromJson(reader, listType);
            }
        });
        WAYPOINTS.clear();
        if (parsed != null) {
            for (Waypoint wp : parsed) {
                if (wp != null) {
                    if (wp.id == null || wp.id.isEmpty()) wp.id = UUID.randomUUID().toString();
                    if (wp.name == null) wp.name = "Waypoint";
                    if (wp.color == null || wp.color.isEmpty()) wp.color = "#ff55aaff";
                    if (wp.worldKey == null || wp.worldKey.isEmpty()) wp.worldKey = "default";
                    WAYPOINTS.add(wp);
                }
            }
        }
        ComDebug.log("waypoints loaded count=" + WAYPOINTS.size());
    }

    public static synchronized void save() {
        ensureLoaded();
        renderable = null;
        SafeStore.save(getFile(), GSON.toJson(WAYPOINTS));
    }

    public static boolean isDisplayVisible() {
        return displayVisible;
    }

    public static void setDisplayVisible(boolean visible) {
        displayVisible = visible;
    }

    public static synchronized List<Waypoint> getAll() {
        ensureLoaded();
        return new ArrayList<Waypoint>(WAYPOINTS);
    }

    public static synchronized List<Waypoint> getForCurrentWorld() {
        ensureLoaded();
        List<Waypoint> out = new ArrayList<Waypoint>();
        for (Waypoint wp : WAYPOINTS) {
            if (currentWorldKey.equals(wp.worldKey)) {
                out.add(wp);
            }
        }
        return out;
    }

    public static List<Waypoint> getRenderable() {
        if (!displayVisible || !ComRuntime.isModuleEnabled("waypoints")) {
            return Collections.emptyList();
        }
        List<Waypoint> known = renderable;
        if (known != null && renderableDimension == currentDimension && currentWorldKey.equals(renderableWorld)) {
            return known;
        }
        return findRenderable();
    }

    private static synchronized List<Waypoint> findRenderable() {
        ensureLoaded();
        List<Waypoint> out = new ArrayList<Waypoint>();
        for (Waypoint wp : WAYPOINTS) {
            if (wp.visible && wp.dimension == currentDimension && currentWorldKey.equals(wp.worldKey)) {
                out.add(wp);
            }
        }
        renderableDimension = currentDimension;
        renderableWorld = currentWorldKey;
        renderable = Collections.unmodifiableList(out);
        return renderable;
    }

    public static Integer resolveGroundY(int x, int y, int z, int dim) {
        if (groundFinder == null) {
            return Integer.valueOf(y);
        }
        return groundFinder.findGroundY(x, y, z, dim);
    }

    public static void setError(String msg) {
        lastError = msg == null ? "" : msg;
        lastErrorUntilMs = System.currentTimeMillis() + 3500L;
        ComDebug.log("waypoint error: " + lastError);
    }

    public static synchronized Waypoint addWaypoint(Waypoint wp) {
        ensureLoaded();
        Integer groundY = resolveGroundY(wp.x, wp.y, wp.z, wp.dimension);
        if (groundY == null) {
            setError("Cannot create waypoint: no ground block found below (" + wp.x + ", " + wp.y + ", " + wp.z + ")");
            return null;
        }
        wp.y = groundY.intValue();
        lastError = "";
        if (wp.id == null || wp.id.isEmpty()) wp.id = UUID.randomUUID().toString();
        if (wp.worldKey == null || wp.worldKey.isEmpty()) wp.worldKey = currentWorldKey;
        if (wp.color == null || wp.color.isEmpty()) wp.color = "#ff55aaff";
        WAYPOINTS.add(wp);
        save();
        ComDebug.log("waypoint added: " + wp.name + " (" + wp.x + ", " + wp.y + ", " + wp.z + ") dim=" + wp.dimension + " world=" + wp.worldKey);
        return wp;
    }

    public static synchronized void removeWaypoint(String id) {
        ensureLoaded();
        for (int i = 0; i < WAYPOINTS.size(); i++) {
            if (WAYPOINTS.get(i).id.equals(id)) {
                String nm = WAYPOINTS.get(i).name;
                WAYPOINTS.remove(i);
                save();
                ComDebug.log("waypoint removed: " + nm);
                return;
            }
        }
    }

    public static synchronized Waypoint findById(String id) {
        ensureLoaded();
        for (Waypoint wp : WAYPOINTS) {
            if (wp.id.equals(id)) {
                return wp;
            }
        }
        return null;
    }

    public static void createQuickWaypoint() {
        ModuleConfigs.WaypointsConfig cfg = ComRuntime.getModuleConfigs().waypoints;
        int x = (int) Math.floor(ModuleSnapshots.posX);
        int y = (int) Math.floor(ModuleSnapshots.posY);
        int z = (int) Math.floor(ModuleSnapshots.posZ);
        String name = cfg.quickNameFormat
            .replace("$X", String.valueOf(x))
            .replace("$Y", String.valueOf(y))
            .replace("$Z", String.valueOf(z));
        Waypoint wp = new Waypoint();
        wp.name = name.trim().isEmpty() ? ("Waypoint (" + x + ", " + y + ", " + z + ")") : name;
        wp.x = x;
        wp.y = y;
        wp.z = z;
        wp.dimension = currentDimension;
        wp.worldKey = currentWorldKey;
        wp.color = randomAccentColor();
        addWaypoint(wp);
    }

    public static synchronized void checkDeathWaypoint(float health, boolean inWorld) {
        if (!inWorld) {
            wasDead = false;
            return;
        }
        boolean dead = health <= 0.0f;
        if (dead && !wasDead && ComRuntime.isModuleEnabled("waypoints")) {
            ModuleConfigs.WaypointsConfig cfg = ComRuntime.getModuleConfigs().waypoints;
            if (cfg.deathWaypoints) {
                Waypoint wp = new Waypoint();
                wp.name = "Death";
                wp.x = (int) Math.floor(ModuleSnapshots.posX);
                wp.y = (int) Math.floor(ModuleSnapshots.posY);
                wp.z = (int) Math.floor(ModuleSnapshots.posZ);
                wp.dimension = currentDimension;
                wp.worldKey = currentWorldKey;
                wp.color = "#ffff4444";
                wp.deathWaypoint = true;
                wp.createdMs = System.currentTimeMillis();
                WAYPOINTS.add(wp);
                if (cfg.limitDeathWaypoints) {
                    int max = Math.max(1, cfg.maxDeathWaypoints);
                    List<Integer> deathIdxs = new ArrayList<Integer>();
                    for (int i = 0; i < WAYPOINTS.size(); i++) {
                        Waypoint item = WAYPOINTS.get(i);
                        if (item.deathWaypoint && currentWorldKey.equals(item.worldKey)) {
                            deathIdxs.add(Integer.valueOf(i));
                        }
                    }
                    while (deathIdxs.size() > max) {
                        int removeIdx = deathIdxs.remove(0).intValue();
                        WAYPOINTS.remove(removeIdx);
                        for (int j = 0; j < deathIdxs.size(); j++) {
                            if (deathIdxs.get(j).intValue() > removeIdx) {
                                deathIdxs.set(j, Integer.valueOf(deathIdxs.get(j).intValue() - 1));
                            }
                        }
                    }
                }
                save();
                ComDebug.log("death waypoint created at (" + wp.x + ", " + wp.y + ", " + wp.z + ")");
            }
        }
        wasDead = dead;
    }

    public static int checkKeys(boolean inWorldNoGui) {
        if (!inWorldNoGui || !ComRuntime.isModuleEnabled("waypoints")) {
            menuKeyWasDown = false;
            createKeyWasDown = false;
            quickKeyWasDown = false;
            toggleKeyWasDown = false;
            return 0;
        }
        ModuleConfigs.WaypointsConfig cfg = ComRuntime.getModuleConfigs().waypoints;
        boolean mDown = KeyHandling.isBindDown(cfg.keyMenu);
        boolean cDown = KeyHandling.isBindDown(cfg.keyCreate);
        boolean qDown = KeyHandling.isBindDown(cfg.keyQuickCreate);
        boolean tDown = KeyHandling.isBindDown(cfg.keyToggleDisplay);

        int action = 0;
        if (tDown && !toggleKeyWasDown) {
            displayVisible = !displayVisible;
            ComDebug.log("waypoints display -> " + displayVisible);
        }
        if (qDown && !quickKeyWasDown) {
            createQuickWaypoint();
        }
        if (mDown && !menuKeyWasDown) {
            action = 1;
        } else if (cDown && !createKeyWasDown) {
            requestOpenCreateModal = true;
            action = 2;
        }

        menuKeyWasDown = mDown;
        createKeyWasDown = cDown;
        quickKeyWasDown = qDown;
        toggleKeyWasDown = tDown;
        return action;
    }

    public static String dimensionLabel(int dim) {
        if (dim == -1) return "Nether";
        if (dim == 1) return "End";
        return "Overworld";
    }

    private static String randomAccentColor() {
        String[] palette = {"#ff55aaff", "#ff55ff55", "#ffffaa00", "#ffff5599", "#ffaa55ff", "#ff55ffff"};
        int idx = (int) (Math.abs(System.nanoTime()) % palette.length);
        return palette[idx];
    }
}