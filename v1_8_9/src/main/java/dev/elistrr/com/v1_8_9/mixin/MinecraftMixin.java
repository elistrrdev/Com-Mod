package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.module.runtime.CpsTracker;
import dev.elistrr.com.module.runtime.ModuleSnapshots;
import dev.elistrr.com.module.runtime.ToggleSprintSneakController;
import dev.elistrr.com.module.runtime.Visuals17State;
import dev.elistrr.com.module.runtime.WaypointManager;
import dev.elistrr.com.module.runtime.WorldChange;
import dev.elistrr.com.module.runtime.ZoomController;
import dev.elistrr.com.render.ComGuiState;
import dev.elistrr.com.v1_8_9.ComScreenFactory;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "ave", remap = false)
public abstract class MinecraftMixin {
    private static boolean comMcInit = false;
    private static boolean comModKeyWasDown = false;
    private static boolean comInitialFsChecked = false;
    private static Class<?> cGuiScreenClass;
    private static Field fWorld;
    private static Field fCurrentScreen;
    private static Field fPlayer;
    private static Field fGameSettings;
    private static Field fFullscreen;
    private static Field fDisplayW;
    private static Field fDisplayH;
    private static Field fKeySprint;
    private static Field fKeySneak;
    private static Field fKeyForward;
    private static Field fKeyLeft;
    private static Field fKeyBack;
    private static Field fKeyRight;
    private static Field fKeyJump;
    private static Field fKeyAttack;
    private static Field fKeyPlayerList;
    private static Field fThirdPerson;
    private static Field fSmoothCam;
    private static Field fObjectMouseOver;
    private static Field fMopType;
    private static Object valMopBlock;
    private static Field fKeyCode;
    private static Field fKeyPressed;
    private static Field fIsSwingInProgress;
    private static Field fSwingProgressInt;
    private static Field fActionTimer;
    private static Method mGetServerData;
    private static Field fServerIp;
    private static Method mGetServerIcon;
    private static Field fHurtTime;
    private static Field fMopEntity;
    private static Field fMopHitVec;
    private static Method mGetEyePos;
    private static Method mVecDist;
    private static Method mGetAabb;
    private static Class<?> cPlayerEnt;
    private static Field fMinX, fMinY, fMinZ, fMaxX, fMaxY, fMaxZ;
    private static Method mIsSingleplayer;
    private static Method mGetIntegratedServer;
    private static Method mGetWorldName;
    private static Field fWorldProvider;
    private static Method mGetDimId;
    private static Field fSendQueue;
    private static Method mGetPlayerInfo;
    private static Method mGetResponseTime;
    private static Method mGetUniqueId;
    private static Method mGetHealth;
    private static Method mIsAirBlock;
    private static java.lang.reflect.Constructor<?> cBlockPos;
    private static Object cachedWorldForWp;
    private static boolean comAttackWasDown = false;
    private static Method mSetKeyBindState;
    private static Method mDisplayGui;
    private static Method mResize;
    private static Method mUpdateFb;
    private static Method mUpdateDisplay;
    private static Method mToggleFs;
    private static Method mGetDebugFps;
    private static Method mIsUsingItem;
    private static Method mSwingItem;
    private static int savedWinW = 1280;
    private static int savedWinH = 720;
    private static int savedWinX = 100;
    private static int savedWinY = 100;

    private static void ensureReflect() throws Exception {
        if (comMcInit) {
            return;
        }
        Class<?> mcClass = Class.forName("ave");
        Class<?> guiScreen = Class.forName("axu");
        Class<?> gsClass = Class.forName("avh");
        Class<?> kbClass = Class.forName("avb");
        Class<?> playerClass = Class.forName("bew");
        Class<?> livingClass = Class.forName("pr");
        cGuiScreenClass = guiScreen;
        fWorld = mcClass.getField("f");
        fCurrentScreen = mcClass.getField("m");
        fPlayer = mcClass.getField("h");
        fGameSettings = mcClass.getField("t");
        fFullscreen = mcClass.getDeclaredField("T");
        fFullscreen.setAccessible(true);
        fDisplayW = mcClass.getField("d");
        fDisplayH = mcClass.getField("e");
        fKeySprint = gsClass.getField("ae");
        fKeySneak = gsClass.getField("ad");
        fKeyForward = gsClass.getField("Y");
        fKeyLeft = gsClass.getField("Z");
        fKeyBack = gsClass.getField("aa");
        fKeyRight = gsClass.getField("ab");
        fKeyJump = gsClass.getField("ac");
        fKeyAttack = gsClass.getField("ai");
        fKeyPlayerList = gsClass.getField("al");
        fThirdPerson = gsClass.getField("aB");
        fSmoothCam = gsClass.getField("aG");
        Class<?> mopClass = Class.forName("auh");
        Class<?> mopTypeClass = Class.forName("auh$a");
        fObjectMouseOver = mcClass.getField("s");
        fMopType = mopClass.getField("a");
        valMopBlock = mopTypeClass.getField("b").get(null);
        fKeyCode = kbClass.getDeclaredField("g");
        fKeyCode.setAccessible(true);
        fKeyPressed = kbClass.getDeclaredField("h");
        fKeyPressed.setAccessible(true);
        fIsSwingInProgress = livingClass.getField("ar");
        fSwingProgressInt = livingClass.getField("as");
        fActionTimer = mcClass.getDeclaredField("ag");
        fActionTimer.setAccessible(true);
        mGetServerData = mcClass.getMethod("D");
        fServerIp = Class.forName("bde").getField("b");
        mGetServerIcon = Class.forName("bde").getMethod("c");
        fHurtTime = livingClass.getField("au");
        cPlayerEnt = Class.forName("wn");
        fMopEntity = mopClass.getField("d");
        fMopHitVec = mopClass.getField("c");
        Class<?> entClass = Class.forName("pk");
        Class<?> vecClass = Class.forName("aui");
        Class<?> aabbClass = Class.forName("aug");
        mGetEyePos = entClass.getMethod("e", float.class);
        mVecDist = vecClass.getMethod("f", vecClass);
        mGetAabb = entClass.getMethod("aR");
        fMinX = aabbClass.getField("a");
        fMinY = aabbClass.getField("b");
        fMinZ = aabbClass.getField("c");
        fMaxX = aabbClass.getField("d");
        fMaxY = aabbClass.getField("e");
        fMaxZ = aabbClass.getField("f");
        mIsSingleplayer = mcClass.getMethod("E");
        mGetIntegratedServer = mcClass.getMethod("G");
        mGetWorldName = Class.forName("net.minecraft.server.MinecraftServer").getMethod("U");
        fWorldProvider = Class.forName("adm").getField("t");
        mGetDimId = Class.forName("anm").getMethod("q");
        fSendQueue = playerClass.getField("a");
        mGetPlayerInfo = Class.forName("bcy").getMethod("a", java.util.UUID.class);
        mGetResponseTime = Class.forName("bdc").getMethod("c");
        mGetUniqueId = Class.forName("pk").getMethod("aK");
        mGetHealth = livingClass.getMethod("bn");
        Class<?> bpClass = Class.forName("cj");
        cBlockPos = bpClass.getConstructor(int.class, int.class, int.class);
        mIsAirBlock = Class.forName("adm").getMethod("d", bpClass);
        WaypointManager.groundFinder = new WaypointManager.GroundFinder() {
            @Override
            public Integer findGroundY(int x, int y, int z, int dimension) {
                Object w = cachedWorldForWp;
                if (w == null) return Integer.valueOf(y);
                int startY = Math.max(0, Math.min(255, y));
                try {
                    for (int cy = startY; cy >= 0; cy--) {
                        Object bp = cBlockPos.newInstance(Integer.valueOf(x), Integer.valueOf(cy), Integer.valueOf(z));
                        if (!Boolean.TRUE.equals(mIsAirBlock.invoke(w, bp))) {
                            return Integer.valueOf(cy);
                        }
                    }
                    return null;
                } catch (Throwable ignored) {
                    return Integer.valueOf(y);
                }
            }
        };
        ComRuntime.setMcVersion("1.8.9");
        mSetKeyBindState = kbClass.getMethod("a", int.class, boolean.class);
        mDisplayGui = mcClass.getMethod("a", guiScreen);
        mResize = mcClass.getDeclaredMethod("a", int.class, int.class);
        mResize.setAccessible(true);
        mUpdateFb = mcClass.getDeclaredMethod("ay");
        mUpdateFb.setAccessible(true);
        mUpdateDisplay = mcClass.getMethod("h");
        mToggleFs = mcClass.getMethod("q");
        mGetDebugFps = mcClass.getMethod("ai");
        mIsUsingItem = playerClass.getMethod("bS");
        mSwingItem = playerClass.getMethod("bw");
        comMcInit = true;
        ComDebug.log("1.8.9 MinecraftMixin initialized guiScreenLoader=" + guiScreen.getClassLoader());
    }

    private static void applyBorderless(Object mc, boolean nextFs) throws Exception {
        fFullscreen.setBoolean(mc, nextFs);
        ComDebug.log("1.8.9 borderless nextFs=" + nextFs + " wasDisplayFs=" + Display.isFullscreen());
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
        ComDebug.log("1.8.9 borderless complete " + fDisplayW.getInt(mc) + "x" + fDisplayH.getInt(mc));
    }

    private boolean comPlaying() {
        try {
            return Mouse.isGrabbed() && fCurrentScreen != null && fCurrentScreen.get(this) == null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Inject(method = "aw()V", at = @At("HEAD"), remap = false)
    private void comClickMouse(CallbackInfo ci) {
        if (comPlaying()) {
            CpsTracker.recordValidLeft();
        }
        try {
            if (fActionTimer != null && fWorld != null && fWorld.get(this) != null) {
                fActionTimer.setInt(this, 0);
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "aw()V", at = @At("RETURN"), remap = false)
    private void comClickMouseEnd(CallbackInfo ci) {
        try {
            if (fActionTimer != null && fWorld != null && fWorld.get(this) != null) {
                fActionTimer.setInt(this, 0);
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "ax()V", at = @At("HEAD"), remap = false)
    private void comRightClickMouse(CallbackInfo ci) {
        if (comPlaying()) {
            CpsTracker.recordValidRight();
        }
    }

    @Redirect(
        method = "s()V",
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
        method = "s()V",
        at = @At(value = "INVOKE", target = "Lavb;a(IZ)V", ordinal = 0),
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

    @Inject(method = "s()V", at = @At("RETURN"), remap = false)
    private void comRunTick(CallbackInfo ci) {
        try {
            ensureReflect();
            Object fpsObj = mGetDebugFps.invoke(null);
            if (fpsObj instanceof Integer) {
                ComRuntime.setCurrentFps(((Integer) fpsObj).intValue());
            }
            if (!comInitialFsChecked) {
                comInitialFsChecked = true;
                if (ComRuntime.getProfiles().getActiveProfile().settings.borderlessFullscreen && (Display.isFullscreen() || fFullscreen.getBoolean(this))) {
                    applyBorderless(this, true);
                }
            }
            if (ComRuntime.consumeFullscreenRefresh() && fFullscreen.getBoolean(this)) {
                boolean wantBorderless = ComRuntime.getProfiles().getActiveProfile().settings.borderlessFullscreen;
                ComDebug.log("1.8.9 instant fullscreen mode switch -> borderless=" + wantBorderless);
                applyBorderless(this, false);
                if (wantBorderless) {
                    applyBorderless(this, true);
                } else {
                    mToggleFs.invoke(this);
                }
            }

            boolean inWorld = fWorld.get(this) != null;
            boolean guiOpen = fCurrentScreen.get(this) != null;
            boolean inWorldNoGui = inWorld && !guiOpen;

            if (inWorld) {
                Object world = fWorld.get(this);
                cachedWorldForWp = world;
                Object wp = fWorldProvider.get(world);
                WaypointManager.currentDimension = wp == null ? 0 : ((Integer) mGetDimId.invoke(wp)).intValue();
                Object sd = mGetServerData.invoke(this);
                if (sd != null) {
                    Object ip = fServerIp.get(sd);
                    String ipStr = ip == null ? "server" : ip.toString();
                    WaypointManager.currentWorldKey = ipStr.toLowerCase();
                    Object iconObj = mGetServerIcon.invoke(sd);
                    dev.elistrr.com.module.runtime.ServerAddressState.update(ipStr, iconObj == null ? null : iconObj.toString());
                } else if (Boolean.TRUE.equals(mIsSingleplayer.invoke(this))) {
                    Object srv = mGetIntegratedServer.invoke(this);
                    String wn = srv == null ? "world" : String.valueOf(mGetWorldName.invoke(srv));
                    WaypointManager.currentWorldKey = "sp:" + wn;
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
                        Object eye = mGetEyePos.invoke(pl, Float.valueOf(1.0f));
                        double d = ((Double) mVecDist.invoke(eye, fMopHitVec.get(mop))).doubleValue();
                        if (d <= 3.05) {
                            Object bb = mGetAabb.invoke(entHit);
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
                    java.util.UUID uid = (java.util.UUID) mGetUniqueId.invoke(pl);
                    Object info = (nh != null && uid != null) ? mGetPlayerInfo.invoke(nh, uid) : null;
                    int pingMs = info == null ? 0 : ((Integer) mGetResponseTime.invoke(info)).intValue();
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
                        Class<?> ec = Class.forName("pk");
                        double rad = dev.elistrr.com.module.runtime.WeatherChangerState.cfg().lightningRadius;
                        double yOff = dev.elistrr.com.module.runtime.WeatherChangerState.cfg().lightningYOffset;
                        double lx = ec.getField("s").getDouble(pObj) + (Math.random() * 2.0 - 1.0) * rad;
                        double ly = ec.getField("t").getDouble(pObj) + yOff;
                        double lz = ec.getField("u").getDouble(pObj) + (Math.random() * 2.0 - 1.0) * rad;
                        Object bolt = Class.forName("uv").getConstructor(Class.forName("adm"), double.class, double.class, double.class)
                            .newInstance(wObj, Double.valueOf(lx), Double.valueOf(ly), Double.valueOf(lz));
                        Class.forName("adm").getMethod("c", ec).invoke(wObj, bolt);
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
                Object screen = ComScreenFactory.create(cGuiScreenClass);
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
                if (dev.elistrr.com.module.runtime.TabEditorState.isEnabled() && dev.elistrr.com.module.runtime.TabEditorState.cfg().toggleTab && tabKb != null) {
                    fKeyPressed.setBoolean(tabKb, tabActive);
                }
                Object curScr = fCurrentScreen.get(this);
                boolean isChatScr = curScr != null && curScr.getClass().getName().equals("awv");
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

                boolean attackDown = isKeyBindDown(fKeyAttack.get(gs));
                if (inWorldNoGui && attackDown && (Visuals17State.useItemWhileDigging() || Visuals17State.alwaysSwing())) {
                    Object player = fPlayer.get(this);
                    if (player != null && Boolean.TRUE.equals(mIsUsingItem.invoke(player))) {
                        Object mop = fObjectMouseOver.get(this);
                        boolean lookingAtBlock = mop != null && fMopType.get(mop) == valMopBlock;
                        if (Visuals17State.useItemWhileDigging()) {
                            if (!comAttackWasDown) {
                                fIsSwingInProgress.setBoolean(player, true);
                                fSwingProgressInt.setInt(player, -1);
                            } else if (lookingAtBlock) {
                                boolean swinging = fIsSwingInProgress.getBoolean(player);
                                int swingInt = fSwingProgressInt.getInt(player);
                                if (!swinging || swingInt >= 3 || swingInt < 0) {
                                    fIsSwingInProgress.setBoolean(player, true);
                                    fSwingProgressInt.setInt(player, -1);
                                }
                            }
                        } else if (Visuals17State.alwaysSwing()) {
                            mSwingItem.invoke(player);
                        }
                    }
                }
                comAttackWasDown = attackDown;
            }

            String keyName = ComRuntime.getProfiles().getActiveProfile().settings.keyModMenu;
            boolean down = dev.elistrr.com.module.runtime.KeyHandling.isBindDown(keyName);
            if (down && !comModKeyWasDown) {
                if (inWorldNoGui) {
                    ComDebug.log("1.8.9 opening HUD editor via " + keyName);
                    Object screen = ComScreenFactory.create(cGuiScreenClass);
                    ComGuiState.open(screen, ComGuiState.View.HUD_EDITOR);
                    mDisplayGui.invoke(this, screen);
                }
            }
            comModKeyWasDown = down;
        } catch (Throwable ex) {
            ComDebug.log("1.8.9 runTick error: " + ex + " at " + (ex.getStackTrace().length > 0 ? ex.getStackTrace()[0] : "none"));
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

    @Inject(method = "a(Lbdb;Ljava/lang/String;)V", at = @At("RETURN"), remap = false)
    private void comForgetOldWorld(CallbackInfo ci) {
        WorldChange.forget();
    }

    @Inject(method = "n()V", at = @At("TAIL"), remap = false)
    private void comResumeMovement(CallbackInfo ci) {
        dev.elistrr.com.module.runtime.KeyHandling.resumeMovement(this);
    }

    @Inject(method = "q()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comToggleFullscreen(CallbackInfo ci) {
        if (!ComRuntime.getProfiles().getActiveProfile().settings.borderlessFullscreen) {
            ComDebug.log("1.8.9 F11 vanilla fullscreen (borderless disabled)");
            return;
        }
        if (!Display.isActive()) {
            StackTraceElement[] st = Thread.currentThread().getStackTrace();
            String caller = st.length > 3 ? st[3].toString() : "unknown";
            ComDebug.log("1.8.9 ignored unfocused toggleFullscreen caller=" + caller);
            ci.cancel();
            return;
        }
        try {
            ensureReflect();
            boolean nextFs = !fFullscreen.getBoolean(this);
            applyBorderless(this, nextFs);
            ci.cancel();
        } catch (Throwable ex) {
            ComDebug.log("1.8.9 F11 error: " + ex);
            ci.cancel();
        }
    }

    @Redirect(method = "s()V", at = @At(value = "INVOKE", target = "Laxu;q()Z"), remap = false)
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