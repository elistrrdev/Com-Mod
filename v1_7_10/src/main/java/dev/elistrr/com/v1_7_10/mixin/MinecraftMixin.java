package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.module.runtime.CpsTracker;
import dev.elistrr.com.module.runtime.ModuleSnapshots;
import dev.elistrr.com.module.runtime.ToggleSprintSneakController;
import dev.elistrr.com.module.runtime.WaypointManager;
import dev.elistrr.com.module.runtime.WorldChange;
import dev.elistrr.com.module.runtime.ZoomController;
import dev.elistrr.com.render.ComGuiState;
import dev.elistrr.com.v1_7_10.SavesFolder;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bao", remap = false)
public abstract class MinecraftMixin {
    private static boolean comMcInit = false;
    private static boolean comModKeyWasDown = false;
    private static boolean comInitialFsChecked = false;
    private static boolean comLastActive = true;
    private static Field fWorld;
    private static Field fPlayer;
    private static Field fCurrentScreen;
    private static Method mGetServerData;
    private static Field fServerIp;
    private static Method mGetServerIcon;
    private static Field fHurtTime;
    private static Field fObjectMouseOver;
    private static Field fMopEntity;
    private static Field fMopHitVec;
    private static Field fEntPosX, fEntPosY, fEntPosZ;
    private static Field fVecX, fVecY, fVecZ;
    private static Field fAabb;
    private static Class<?> cPlayerEnt;
    private static Field fMinX, fMinY, fMinZ, fMaxX, fMaxY, fMaxZ;
    private static Method mGetIntegratedServer;
    private static Method mGetWorldName;
    private static Field fWorldProvider;
    private static Field fDimId;
    private static Method mIsAirBlock;
    private static Object cachedWorldForWp;
    private static Field fSendQueue;
    private static Field fPlayerInfoList;
    private static Field fInfoName;
    private static Field fInfoPing;
    private static Method mGetCommandSenderName;
    private static Method mGetHealth;
    private static Field fGameSettings;
    private static Field fFullscreen;
    private static Field fDisplayW;
    private static Field fDisplayH;
    private static Field fDebugFps;
    private static Field fKeySprint;
    private static Field fKeySneak;
    private static Field fKeyForward;
    private static Field fKeyLeft;
    private static Field fKeyBack;
    private static Field fKeyRight;
    private static Field fKeyJump;
    private static Field fKeyPlayerList;
    private static Field fThirdPerson;
    private static Field fSmoothCam;
    private static Field fKeyCode;
    private static Field fKeyPressed;
    private static Method mSetKeyBindState;
    private static Method mDisplayGui;
    private static Method mResize;
    private static Method mUpdateFb;
    private static Method mUpdateDisplay;
    private static Method mToggleFs;
    private static Constructor<?> cGuiScreen;
    private static int savedWinW = 1280;
    private static int savedWinH = 720;
    private static int savedWinX = 100;
    private static int savedWinY = 100;

    private static void ensureReflect() throws Exception {
        if (comMcInit) {
            return;
        }
        Class<?> mcClass = Class.forName("bao");
        Class<?> guiScreen = Class.forName("bdw");
        Class<?> gsClass = Class.forName("bbj");
        Class<?> kbClass = Class.forName("bal");
        fWorld = mcClass.getField("f");
        fPlayer = mcClass.getField("h");
        fCurrentScreen = mcClass.getField("n");
        mGetServerData = mcClass.getMethod("E");
        fServerIp = Class.forName("bjn").getField("b");
        mGetServerIcon = Class.forName("bjn").getMethod("c");
        fHurtTime = Class.forName("sv").getField("ax");
        fObjectMouseOver = mcClass.getField("t");
        Class<?> mopClass = Class.forName("azu");
        Class<?> entClass = Class.forName("sa");
        Class<?> vecClass = Class.forName("azw");
        Class<?> aabbClass = Class.forName("azt");
        cPlayerEnt = Class.forName("yz");
        fMopEntity = mopClass.getField("g");
        fMopHitVec = mopClass.getField("f");
        fEntPosX = entClass.getField("s");
        fEntPosY = entClass.getField("t");
        fEntPosZ = entClass.getField("u");
        fVecX = vecClass.getField("a");
        fVecY = vecClass.getField("b");
        fVecZ = vecClass.getField("c");
        fAabb = entClass.getField("C");
        fMinX = aabbClass.getField("a");
        fMinY = aabbClass.getField("b");
        fMinZ = aabbClass.getField("c");
        fMaxX = aabbClass.getField("d");
        fMaxY = aabbClass.getField("e");
        fMaxZ = aabbClass.getField("f");
        mGetIntegratedServer = mcClass.getMethod("H");
        mGetWorldName = Class.forName("net.minecraft.server.MinecraftServer").getMethod("P");
        fWorldProvider = Class.forName("ahb").getField("t");
        fDimId = Class.forName("aqo").getField("i");
        mIsAirBlock = Class.forName("ahb").getMethod("c", int.class, int.class, int.class);
        WaypointManager.groundFinder = new WaypointManager.GroundFinder() {
            @Override
            public Integer findGroundY(int x, int y, int z, int dimension) {
                Object w = cachedWorldForWp;
                if (w == null) return Integer.valueOf(y);
                int startY = Math.max(0, Math.min(255, y));
                try {
                    for (int cy = startY; cy >= 0; cy--) {
                        if (!Boolean.TRUE.equals(mIsAirBlock.invoke(w, Integer.valueOf(x), Integer.valueOf(cy), Integer.valueOf(z)))) {
                            return Integer.valueOf(cy);
                        }
                    }
                    return null;
                } catch (Throwable ignored) {
                    return Integer.valueOf(y);
                }
            }
        };
        fSendQueue = Class.forName("bjk").getField("a");
        fPlayerInfoList = Class.forName("bjb").getField("b");
        Class<?> infoClass = Class.forName("bjl");
        fInfoName = infoClass.getField("a");
        fInfoPing = infoClass.getField("b");
        mGetCommandSenderName = Class.forName("yz").getMethod("b_");
        mGetHealth = Class.forName("sv").getMethod("aS");
        fGameSettings = mcClass.getField("u");
        fFullscreen = mcClass.getDeclaredField("N");
        fFullscreen.setAccessible(true);
        fDebugFps = mcClass.getDeclaredField("ac");
        fDebugFps.setAccessible(true);
        fDisplayW = mcClass.getField("d");
        fDisplayH = mcClass.getField("e");
        fKeySprint = gsClass.getField("af");
        fKeySneak = gsClass.getField("Z");
        fKeyForward = gsClass.getField("U");
        fKeyLeft = gsClass.getField("V");
        fKeyBack = gsClass.getField("W");
        fKeyRight = gsClass.getField("X");
        fKeyJump = gsClass.getField("Y");
        fKeyPlayerList = gsClass.getField("ah");
        fThirdPerson = gsClass.getField("aw");
        fSmoothCam = gsClass.getField("aB");
        fKeyCode = kbClass.getDeclaredField("g");
        fKeyCode.setAccessible(true);
        fKeyPressed = kbClass.getDeclaredField("h");
        fKeyPressed.setAccessible(true);
        mSetKeyBindState = kbClass.getMethod("a", int.class, boolean.class);
        mDisplayGui = mcClass.getMethod("a", guiScreen);
        mResize = mcClass.getDeclaredMethod("a", int.class, int.class);
        mResize.setAccessible(true);
        mUpdateFb = mcClass.getDeclaredMethod("an");
        mUpdateFb.setAccessible(true);
        mUpdateDisplay = mcClass.getMethod("g");
        mToggleFs = mcClass.getMethod("o");
        cGuiScreen = guiScreen.getConstructor();
        ComRuntime.setMcVersion("1.7.10");
        comMcInit = true;
        ComDebug.log("1.7.10 MinecraftMixin initialized");
    }

    private static void applyBorderless(Object mc, boolean nextFs) throws Exception {
        fFullscreen.setBoolean(mc, nextFs);
        ComDebug.log("1.7.10 borderless nextFs=" + nextFs + " wasDisplayFs=" + Display.isFullscreen() + " active=" + Display.isActive() + " size=" + Display.getWidth() + "x" + Display.getHeight());
        if (Display.isFullscreen()) {
            System.setProperty("org.lwjgl.opengl.Window.undecorated", nextFs ? "true" : "false");
            Display.setFullscreen(false);
        }
        if (nextFs) {
            DisplayMode dm = Display.getDesktopDisplayMode();
            if (Display.getWidth() < dm.getWidth() - 10 && Display.getHeight() < dm.getHeight() - 30) {
                savedWinW = Math.max(320, Display.getWidth());
                savedWinH = Math.max(240, Display.getHeight());
                savedWinX = Display.getX();
                savedWinY = Display.getY();
            }
            System.setProperty("org.lwjgl.opengl.Window.undecorated", "false");
            Display.setLocation(0, 0);
            System.setProperty("org.lwjgl.opengl.Window.undecorated", "true");
            Display.setResizable(false);
            Display.setDisplayMode(new DisplayMode(dm.getWidth(), dm.getHeight()));
            fDisplayW.setInt(mc, dm.getWidth());
            fDisplayH.setInt(mc, dm.getHeight());
        } else {
            System.setProperty("org.lwjgl.opengl.Window.undecorated", "false");
            Display.setResizable(true);
            Display.setDisplayMode(new DisplayMode(savedWinW, savedWinH));
            Display.setLocation(savedWinX, savedWinY);
            fDisplayW.setInt(mc, savedWinW);
            fDisplayH.setInt(mc, savedWinH);
        }
        if (fCurrentScreen.get(mc) != null) {
            mResize.invoke(mc, Integer.valueOf(fDisplayW.getInt(mc)), Integer.valueOf(fDisplayH.getInt(mc)));
        } else {
            mUpdateFb.invoke(mc);
        }
        mUpdateDisplay.invoke(mc);
        ComDebug.log("1.7.10 borderless complete " + fDisplayW.getInt(mc) + "x" + fDisplayH.getInt(mc));
    }

    @ModifyConstant(method = "ag()V", constant = @Constant(stringValue = "saves"), remap = false)
    private String comSavesFolder(String original) {
        return SavesFolder.NAME;
    }

    private boolean comPlaying() {
        try {
            return Mouse.isGrabbed() && fCurrentScreen != null && fCurrentScreen.get(this) == null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Inject(method = "al()V", at = @At("HEAD"), remap = false)
    private void comClickMouse(CallbackInfo ci) {
        if (comPlaying()) {
            CpsTracker.recordValidLeft();
        }
    }

    @Inject(method = "am()V", at = @At("HEAD"), remap = false)
    private void comRightClickMouse(CallbackInfo ci) {
        if (comPlaying()) {
            CpsTracker.recordValidRight();
        }
    }

    @Redirect(
        method = "p()V",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventDWheel()I"),
        remap = false
    )
    private int comRedirectWheel() {
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && ZoomController.handleScrollWheel(wheel)) {
            return 0;
        }
        return wheel;
    }

    @Redirect(
        method = "p()V",
        at = @At(value = "INVOKE", target = "Lbal;a(IZ)V", ordinal = 0),
        remap = false
    )
    private void comRedirectMouseKeyState(int keyCode, boolean pressed) {
        if (pressed && comPlaying()) {
            if (keyCode == -100) {
                CpsTracker.recordRawLeft();
            } else if (keyCode == -99) {
                CpsTracker.recordRawRight();
            }
        }
        try {
            ensureReflect();
            mSetKeyBindState.invoke(null, Integer.valueOf(keyCode), Boolean.valueOf(pressed));
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "p()V", at = @At("RETURN"), remap = false)
    private void comRunTick(CallbackInfo ci) {
        try {
            ensureReflect();
            ComRuntime.setCurrentFps(fDebugFps.getInt(null));
            if (!comInitialFsChecked) {
                comInitialFsChecked = true;
                boolean wantFs = ComRuntime.getProfiles().getActiveProfile().settings.borderlessFullscreen
                    && (Display.isFullscreen() || fFullscreen.getBoolean(this) || "true".equalsIgnoreCase(System.getProperty("org.lwjgl.opengl.Window.undecorated")));
                if (wantFs) {
                    applyBorderless(this, true);
                }
            }
            if (ComRuntime.consumeFullscreenRefresh() && fFullscreen.getBoolean(this)) {
                boolean wantBorderless = ComRuntime.getProfiles().getActiveProfile().settings.borderlessFullscreen;
                ComDebug.log("1.7.10 instant fullscreen mode switch -> borderless=" + wantBorderless);
                applyBorderless(this, false);
                if (wantBorderless) {
                    applyBorderless(this, true);
                } else {
                    mToggleFs.invoke(this);
                }
            }
            boolean active = Display.isActive();
            if (active != comLastActive) {
                comLastActive = active;
                ComDebug.log("1.7.10 focus active=" + active + " fsField=" + fFullscreen.getBoolean(this) + " dispFs=" + Display.isFullscreen() + " size=" + Display.getWidth() + "x" + Display.getHeight() + " pos=" + Display.getX() + "," + Display.getY());
            }

            boolean inWorld = fWorld.get(this) != null;
            boolean guiOpen = fCurrentScreen.get(this) != null;
            boolean inWorldNoGui = inWorld && !guiOpen;

            if (inWorld) {
                Object world = fWorld.get(this);
                cachedWorldForWp = world;
                Object wp = fWorldProvider.get(world);
                WaypointManager.currentDimension = wp == null ? 0 : fDimId.getInt(wp);
                Object sd = mGetServerData.invoke(this);
                if (sd != null) {
                    Object ip = fServerIp.get(sd);
                    String ipStr = ip == null ? "server" : ip.toString();
                    WaypointManager.currentWorldKey = ipStr.toLowerCase();
                    Object iconObj = mGetServerIcon.invoke(sd);
                    dev.elistrr.com.module.runtime.ServerAddressState.update(ipStr, iconObj == null ? null : iconObj.toString());
                } else {
                    Object srv = mGetIntegratedServer.invoke(this);
                    String wn = srv == null ? "world" : String.valueOf(mGetWorldName.invoke(srv));
                    WaypointManager.currentWorldKey = "sp:1.7.10:" + wn;
                    dev.elistrr.com.module.runtime.ServerAddressState.update("Singleplayer", null);
                }
                Object pl = fPlayer.get(this);
                if (pl != null) {
                    float hp = ((Float) mGetHealth.invoke(pl)).floatValue();
                    WaypointManager.checkDeathWaypoint(hp, true);
                    dev.elistrr.com.module.runtime.ComboReachState.updateHurtTime(fHurtTime.getInt(pl));
                    Object mop = fObjectMouseOver.get(this);
                    Object entHit = mop == null ? null : fMopEntity.get(mop);
                    if (entHit != null && entHit != pl && cPlayerEnt.isInstance(entHit) && fMopHitVec.get(mop) != null) {
                        Object hv = fMopHitVec.get(mop);
                        double dx = fEntPosX.getDouble(pl) - fVecX.getDouble(hv);
                        double dy = fEntPosY.getDouble(pl) - fVecY.getDouble(hv);
                        double dz = fEntPosZ.getDouble(pl) - fVecZ.getDouble(hv);
                        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        if (d <= 3.05) {
                            Object bb = fAabb.get(entHit);
                            dev.elistrr.com.module.runtime.ComboReachState.setHighlightBox(
                                fMinX.getDouble(bb), fMinY.getDouble(bb), fMinZ.getDouble(bb),
                                fMaxX.getDouble(bb), fMaxY.getDouble(bb), fMaxZ.getDouble(bb)
                            );
                        } else {
                            dev.elistrr.com.module.runtime.ComboReachState.clearHighlight();
                        }
                    } else {
                        dev.elistrr.com.module.runtime.ComboReachState.clearHighlight();
                    }
                    Object nh = fSendQueue.get(pl);
                    String myName = String.valueOf(mGetCommandSenderName.invoke(pl));
                    int pingMs = 0;
                    if (nh != null) {
                        java.util.List<?> infos = (java.util.List<?>) fPlayerInfoList.get(nh);
                        if (infos != null) {
                            for (int i = 0; i < infos.size(); i++) {
                                Object info = infos.get(i);
                                if (info != null && myName.equalsIgnoreCase(String.valueOf(fInfoName.get(info)))) {
                                    pingMs = fInfoPing.getInt(info);
                                    break;
                                }
                            }
                        }
                    }
                    ModuleSnapshots.updatePing(pingMs);
                }
            } else {
                cachedWorldForWp = null;
                WaypointManager.checkDeathWaypoint(20.0f, false);
                dev.elistrr.com.module.runtime.ServerAddressState.update("", null);
                dev.elistrr.com.module.runtime.ComboReachState.clearHighlight();
            }
            dev.elistrr.com.module.runtime.TimeChangerState.updateKeys(inWorldNoGui);
            dev.elistrr.com.module.runtime.FullbrightState.updateKeys(inWorldNoGui);
            dev.elistrr.com.module.runtime.ChunkBordersState.updateKeys(inWorldNoGui);
            if (inWorld && dev.elistrr.com.module.runtime.WeatherChangerState.shouldSpawnClientLightning()) {
                try {
                    Object wObj = fWorld.get(this);
                    Object pObj = fPlayer.get(this);
                    if (wObj != null && pObj != null) {
                        Class<?> ec = Class.forName("sa");
                        double rad = dev.elistrr.com.module.runtime.WeatherChangerState.cfg().lightningRadius;
                        double yOff = dev.elistrr.com.module.runtime.WeatherChangerState.cfg().lightningYOffset;
                        double lx = ec.getField("s").getDouble(pObj) + (Math.random() * 2.0 - 1.0) * rad;
                        double ly = ec.getField("t").getDouble(pObj) + yOff;
                        double lz = ec.getField("u").getDouble(pObj) + (Math.random() * 2.0 - 1.0) * rad;
                        Object bolt = Class.forName("xh").getConstructor(Class.forName("ahb"), double.class, double.class, double.class)
                            .newInstance(wObj, Double.valueOf(lx), Double.valueOf(ly), Double.valueOf(lz));
                        Class.forName("ahb").getMethod("c", ec).invoke(wObj, bolt);
                        if (dev.elistrr.com.module.runtime.WeatherChangerState.cfg().playThunderSounds) {
                            ec.getMethod("a", String.class, float.class, float.class).invoke(pObj, "ambient.weather.thunder", Float.valueOf(0.55f), Float.valueOf(0.85f));
                        }
                    }
                } catch (Throwable ignored) {
                }
            }

            dev.elistrr.com.module.runtime.ComTick.run(this, inWorld, guiOpen);

            int wpAction = WaypointManager.checkKeys(inWorldNoGui);
            if (wpAction == 1 || wpAction == 2) {
                Object screen = cGuiScreen.newInstance();
                ComGuiState.open(screen, ComGuiState.View.WAYPOINTS);
                mDisplayGui.invoke(this, screen);
            }

            boolean lmbDown = Mouse.isButtonDown(0);
            boolean rmbDown = Mouse.isButtonDown(1);

            ZoomController.updateInput(inWorldNoGui);

            Object gs = fGameSettings.get(this);
            if (gs != null) {
                boolean sprintDown = isKeyBindDown(fKeySprint.get(gs));
                boolean sneakDown = isKeyBindDown(fKeySneak.get(gs));
                boolean fwdDown = isKeyBindDown(fKeyForward.get(gs));
                ToggleSprintSneakController.updateKeys(inWorldNoGui, guiOpen, sprintDown, sneakDown, fwdDown);

                ModuleSnapshots.thirdPersonView = fThirdPerson.getInt(gs);
                Object tabKb = fKeyPlayerList.get(gs);
                int tabCode = tabKb == null ? 0 : fKeyCode.getInt(tabKb);
                boolean rawTabDown = tabCode > 0 && Keyboard.isKeyDown(tabCode);
                boolean tabActive = dev.elistrr.com.module.runtime.TabEditorState.updateTabKey(inWorldNoGui, rawTabDown);
                ModuleSnapshots.tabListOpen = tabActive;
                Object curScr = fCurrentScreen.get(this);
                boolean isChatScr = curScr != null && curScr.getClass().getName().equals("bct");
                dev.elistrr.com.module.runtime.ChatState.updateKeys(inWorldNoGui, isChatScr);
                boolean nextSmoothCam = ZoomController.applySmoothCameraState(fSmoothCam.getBoolean(gs));
                if (nextSmoothCam != fSmoothCam.getBoolean(gs)) {
                    fSmoothCam.setBoolean(gs, nextSmoothCam);
                }

                ModuleSnapshots.keyW = fwdDown;
                ModuleSnapshots.keyA = isKeyBindDown(fKeyLeft.get(gs));
                ModuleSnapshots.keyS = isKeyBindDown(fKeyBack.get(gs));
                ModuleSnapshots.keyD = isKeyBindDown(fKeyRight.get(gs));
                ModuleSnapshots.keySpace = isKeyBindDown(fKeyJump.get(gs));
                ModuleSnapshots.updateMouseButtons(inWorldNoGui && Mouse.isGrabbed(), lmbDown, rmbDown);
                ModuleSnapshots.labelW = keyLabel(fKeyForward.get(gs), "W");
                ModuleSnapshots.labelA = keyLabel(fKeyLeft.get(gs), "A");
                ModuleSnapshots.labelS = keyLabel(fKeyBack.get(gs), "S");
                ModuleSnapshots.labelD = keyLabel(fKeyRight.get(gs), "D");
                ModuleSnapshots.updateMouseTracker(guiOpen ? Mouse.getDX() : 0, guiOpen ? Mouse.getDY() : 0, guiOpen);
                ModuleSnapshots.updateKeyFades();
                ModuleSnapshots.checkCopyCoordsKey(inWorldNoGui);
                ModuleSnapshots.checkScoreboardToggleKey(inWorldNoGui);
            }

            String keyName = ComRuntime.getProfiles().getActiveProfile().settings.keyModMenu;
            boolean down = dev.elistrr.com.module.runtime.KeyHandling.isBindDown(keyName);
            if (down && !comModKeyWasDown) {
                if (inWorldNoGui) {
                    ComDebug.log("1.7.10 opening HUD editor via " + keyName);
                    Object screen = cGuiScreen.newInstance();
                    ComGuiState.open(screen, ComGuiState.View.HUD_EDITOR);
                    mDisplayGui.invoke(this, screen);
                }
            }
            comModKeyWasDown = down;
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 runTick error: " + ex);
        }
    }

    private static boolean isKeyBindDown(Object kb) throws Exception {
        if (kb == null) {
            return false;
        }
        return fKeyPressed.getBoolean(kb);
    }

    private static String keyLabel(Object kb, String fallback) {
        if (kb == null) return fallback;
        try {
            int code = fKeyCode.getInt(kb);
            String n = Keyboard.getKeyName(code);
            return (n == null || n.isEmpty()) ? fallback : n;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    @Redirect(
        method = "ak()V",
        at = @At(value = "INVOKE", target = "Lbao;o()V"),
        remap = false
    )
    private void comSuppressUnfocusedFullscreen(@Coerce Object mc) {
        if (ComRuntime.getProfiles().getActiveProfile().settings.borderlessFullscreen) {
            return;
        }
        try {
            ensureReflect();
            mToggleFs.invoke(mc);
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 redirect toggleFullscreen error: " + ex);
        }
    }

    @Inject(method = "a(Lbjf;Ljava/lang/String;)V", at = @At("RETURN"), remap = false)
    private void comForgetOldWorld(CallbackInfo ci) {
        WorldChange.forget();
    }

    @Inject(method = "l()V", at = @At("TAIL"), remap = false)
    private void comResumeMovement(CallbackInfo ci) {
        dev.elistrr.com.module.runtime.KeyHandling.resumeMovement(this);
    }

    @Inject(method = "o()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comToggleFullscreen(CallbackInfo ci) {
        if (!ComRuntime.getProfiles().getActiveProfile().settings.borderlessFullscreen) {
            ComDebug.log("1.7.10 F11 vanilla fullscreen (borderless disabled)");
            return;
        }
        try {
            ensureReflect();
            boolean nextFs = !fFullscreen.getBoolean(this);
            applyBorderless(this, nextFs);
            ci.cancel();
        } catch (Throwable ex) {
            ComDebug.log("1.7.10 F11 error: " + ex);
            ci.cancel();
        }
    }

    @Redirect(method = "p()V", at = @At(value = "INVOKE", target = "Lbdw;q()Z"), remap = false)
    private boolean comDropStackKey() {
        return dev.elistrr.com.module.runtime.KeyHandling.isDropStackDown();
    }

    @Inject(method = "a(J)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comPieChart(long elapsed, CallbackInfo ci) {
        if (dev.elistrr.com.module.runtime.F3Info.replacesPieChart()) {
            dev.elistrr.com.module.runtime.F3Info.renderPieChart(this);
            ci.cancel();
        }
    }
}