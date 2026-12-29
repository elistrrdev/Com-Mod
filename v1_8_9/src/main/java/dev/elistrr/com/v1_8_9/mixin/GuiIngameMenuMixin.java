package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.render.ComGuiState;
import dev.elistrr.com.render.ComPauseMenuRenderer;
import dev.elistrr.com.v1_8_9.ComScreenFactory;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

@Mixin(targets = "axp", remap = false)
public abstract class GuiIngameMenuMixin {
    private static boolean comInitDone = false;
    private static Class<?> cGuiScreenClass;
    private static Field fWidth;
    private static Field fHeight;
    private static Field fButtons;
    private static Field fMc;
    private static Field fBtnId;
    private static Method mDrawDefaultBg;
    private static Method mDrawButton;
    private static Method mDisplayGui;
    private static Constructor<?> cGuiButton;
    private static Constructor<?> cMultiplayer;

    private static void ensureReflect() throws Exception {
        if (comInitDone) {
            return;
        }
        Class<?> guiScreen = Class.forName("axu");
        cGuiScreenClass = guiScreen;
        Class<?> mcClass = Class.forName("ave");
        Class<?> btnClass = Class.forName("avs");

        fWidth = guiScreen.getField("l");
        fHeight = guiScreen.getField("m");
        fButtons = guiScreen.getDeclaredField("n");
        fButtons.setAccessible(true);
        fMc = guiScreen.getDeclaredField("j");
        fMc.setAccessible(true);
        fBtnId = btnClass.getField("k");

        mDrawDefaultBg = guiScreen.getMethod("c");
        mDrawButton = btnClass.getMethod("a", mcClass, int.class, int.class);
        mDisplayGui = mcClass.getMethod("a", guiScreen);

        cGuiButton = btnClass.getConstructor(int.class, int.class, int.class, int.class, int.class, String.class);
        cMultiplayer = Class.forName("azh").getConstructor(guiScreen);
        comInitDone = true;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "b()V", at = @At("RETURN"), remap = false)
    private void comInitGui(CallbackInfo ci) {
        try {
            ensureReflect();
            int sw = fWidth.getInt(this);
            int sh = fHeight.getInt(this);
            int baseY = sh / 4 - 16;
            List buttons = (List) fButtons.get(this);
            if (buttons != null) {
                buttons.add(cGuiButton.newInstance(ComPauseMenuRenderer.BTN_SERVER_LIST, sw / 2 - 100, baseY + 72, 98, 20, "Server List"));
                buttons.add(cGuiButton.newInstance(ComPauseMenuRenderer.BTN_MODS, sw / 2 + 2, baseY + 72, 98, 20, "Mods"));
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(Lavs;)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comActionPerformed(@Coerce Object button, CallbackInfo ci) {
        try {
            ensureReflect();
            int id = fBtnId.getInt(button);
            if (id == 1 && !dev.elistrr.com.module.runtime.ComNotifications.checkSmartDisconnectConfirm()) {
                ci.cancel();
                return;
            }
            if (id == ComPauseMenuRenderer.BTN_SERVER_LIST) {
                Object mc = fMc.get(this);
                mDisplayGui.invoke(mc, cMultiplayer.newInstance(this));
                ci.cancel();
            } else if (id == ComPauseMenuRenderer.BTN_MODS) {
                Object mc = fMc.get(this);
                ComDebug.log("1.8.9 pause menu opening MODS");
                Object screen = ComScreenFactory.create(cGuiScreenClass);
                ComGuiState.open(screen, ComGuiState.View.MODS);
                mDisplayGui.invoke(mc, screen);
                ci.cancel();
            }
        } catch (Throwable ex) {
            ComDebug.log("1.8.9 pause menu error: " + ex);
        }
    }

    @Inject(method = "a(IIF)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comDrawScreen(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        try {
            ensureReflect();
            ComPauseMenuRenderer.begin(Display.getWidth(), Display.getHeight());
            mDrawDefaultBg.invoke(this);
            int sw = fWidth.getInt(this);
            int sh = fHeight.getInt(this);
            ComPauseMenuRenderer.renderLogo(sw, sh);
            Object mc = fMc.get(this);
            List<?> buttons = (List<?>) fButtons.get(this);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0f, ComPauseMenuRenderer.slide(), 0.0f);
            try {
                if (buttons != null) {
                    boolean armed = dev.elistrr.com.module.runtime.ComNotifications.isSmartDisconnectArmed();
                    for (Object btn : buttons) {
                        mDrawButton.invoke(btn, mc, mouseX, mouseY);
                        if (armed && fBtnId.getInt(btn) == 1) {
                            Class<?> avs = Class.forName("avs");
                            int bx = avs.getField("h").getInt(btn);
                            int by = avs.getField("i").getInt(btn);
                            int bw = avs.getField("f").getInt(btn);
                            int bh = avs.getField("g").getInt(btn);
                            dev.elistrr.com.render.ComGL.beginOverlay(sw, sh);
                            try {
                                dev.elistrr.com.render.ComGL.drawRect(bx, by, bw, bh, 0x88CC2233);
                                dev.elistrr.com.render.ComGL.drawBorder(bx, by, bw, bh, 0.0f, 0xFFFF4455);
                            } finally {
                                dev.elistrr.com.render.ComGL.endOverlay();
                            }
                        }
                    }
                }
            } finally {
                GL11.glPopMatrix();
            }
            ComPauseMenuRenderer.end(sw, sh);
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }
}