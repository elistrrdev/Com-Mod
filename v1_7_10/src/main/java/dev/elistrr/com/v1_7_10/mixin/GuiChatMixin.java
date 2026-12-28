package dev.elistrr.com.v1_7_10.mixin;

import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.module.runtime.ChatExtras;
import dev.elistrr.com.module.runtime.ChatState;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(targets = "bct", remap = false)
public abstract class GuiChatMixin {
    private static boolean comGcInit = false;
    private static Field fInput;
    private static Field fMc;
    private static Field fHeight;
    private static Field fFont;
    private static Field fIngame;
    private static Method mSetMaxLen;
    private static Method mIsSingleplayer;
    private static Method mGetChatGui;
    private static Method mGetChatComp;
    private static Method mGetUnformatted;
    private static Method mDrawRect;
    private static Method mFrDraw;

    private static void ensureReflect() throws Exception {
        if (comGcInit) {
            return;
        }
        Class<?> bct = Class.forName("bct");
        Class<?> bdw = Class.forName("bdw");
        Class<?> bao = Class.forName("bao");
        Class<?> bcd = Class.forName("bcd");
        Class<?> bbv = Class.forName("bbv");
        Class<?> bcc = Class.forName("bcc");
        Class<?> bbw = Class.forName("bbw");
        Class<?> bbu = Class.forName("bbu");
        Class<?> fj = Class.forName("fj");
        fInput = bct.getDeclaredField("a");
        fInput.setAccessible(true);
        fMc = bdw.getDeclaredField("k");
        fMc.setAccessible(true);
        fHeight = bdw.getField("m");
        fFont = bao.getField("l");
        fIngame = bao.getField("r");
        mSetMaxLen = bcd.getMethod("f", int.class);
        mIsSingleplayer = bao.getMethod("F");
        mGetChatGui = bbv.getMethod("b");
        mGetChatComp = bcc.getMethod("a", int.class, int.class);
        mGetUnformatted = fj.getMethod("c");
        mDrawRect = bbw.getMethod("a", int.class, int.class, int.class, int.class, int.class);
        mFrDraw = bbu.getMethod("a", String.class, int.class, int.class, int.class, boolean.class);
        comGcInit = true;
    }

    @Inject(method = "b()V", at = @At("RETURN"), remap = false)
    private void comInitChatLength(CallbackInfo ci) {
        if (!ChatState.isEnabled()) {
            return;
        }
        try {
            ensureReflect();
            ChatExtras.restoreLastTabIfNeeded();
            ModuleConfigs.ChatConfig c = ChatState.cfg();
            Object mc = fMc.get(this);
            Object input = fInput.get(this);
            if (mc == null || input == null) return;
            boolean sp = Boolean.TRUE.equals(mIsSingleplayer.invoke(mc));
            if (sp && c.superLongChat) {
                mSetMaxLen.invoke(input, Integer.valueOf(2048));
            } else if (c.modernChatLength) {
                mSetMaxLen.invoke(input, Integer.valueOf(256));
            }
        } catch (Throwable ignored) {
        }
    }

    @Redirect(
        method = "a(IIF)V",
        at = @At(value = "INVOKE", target = "Lbct;a(IIIII)V"),
        remap = false
    )
    private void comRedirectInputBarRect(int left, int top, int right, int bottom, int color) {
        try {
            ensureReflect();
            if (ChatState.isEnabled()) {
                color = ChatState.getAlphaScaledColor(color, ChatState.cfg().inputFieldOpacity);
            }
            mDrawRect.invoke(null, Integer.valueOf(left), Integer.valueOf(top), Integer.valueOf(right), Integer.valueOf(bottom), Integer.valueOf(color));
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(IIF)V", at = @At("RETURN"), remap = false)
    private void comDrawChatSearchOverlay(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (!ChatState.isEnabled()) return;
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        try {
            ensureReflect();
            Object mc = fMc.get(this);
            Object fr = mc == null ? null : fFont.get(mc);
            if (fr == null) return;
            int sw = Class.forName("bdw").getField("l").getInt(this);
            int sh = fHeight.getInt(this);
            if (c.hoverImagePreview || c.timestampsOnHover) {
                Object ig = fIngame.get(mc);
                Object chat = ig == null ? null : mGetChatGui.invoke(ig);
                Object comp = chat == null ? null : mGetChatComp.invoke(chat, Integer.valueOf(mouseX), Integer.valueOf(mouseY));
                if (comp != null) {
                    String plain = String.valueOf(mGetUnformatted.invoke(comp));
                    if (c.hoverImagePreview) {
                        String url = ChatExtras.findImageUrl(plain);
                        if (url != null) {
                            ChatExtras.drawHoverImagePreview(url, mouseX, mouseY, sw, sh);
                        }
                    }
                    if (c.timestampsOnHover) {
                        String ts = ChatExtras.getHoverTimestamp(plain);
                        if (!ts.isEmpty()) {
                            mDrawRect.invoke(null, Integer.valueOf(mouseX + 6), Integer.valueOf(mouseY - 12), Integer.valueOf(mouseX + 46), Integer.valueOf(mouseY - 1), Integer.valueOf(0xCC0E1014));
                            mFrDraw.invoke(fr, ts, Integer.valueOf(mouseX + 9), Integer.valueOf(mouseY - 10), Integer.valueOf(0xFFCCCCCC), Boolean.TRUE);
                        }
                    }
                }
            }
            if (!c.chatSearch || !ChatState.searchOpen) return;
            int bx = 2;
            int by = sh - 28;
            int bw = 180;
            int bh = 12;
            int bg = c.overrideButtonColor ? dev.elistrr.com.module.runtime.HudRenderer.parseArgb(c.searchButtonColor, 0x80000000) : 0xB0000000;
            mDrawRect.invoke(null, Integer.valueOf(bx), Integer.valueOf(by), Integer.valueOf(bx + bw), Integer.valueOf(by + bh), Integer.valueOf(bg));
            String shown = ChatState.searchQuery.isEmpty() ? "\u00a77Search chat..." : (ChatState.searchQuery + (ChatState.searchFocused && !ChatState.searchSelectedAll ? "_" : ""));
            if (ChatState.searchSelectedAll && ChatState.searchFocused) {
                int selW = Math.min(bw - 4, (int) dev.elistrr.com.render.VanillaFont.getWidth(ChatState.searchQuery, 1.0f) + 2);
                mDrawRect.invoke(null, Integer.valueOf(bx + 2), Integer.valueOf(by + 1), Integer.valueOf(bx + 2 + selW), Integer.valueOf(by + bh - 1), Integer.valueOf(0x70759EE5));
            }
            mFrDraw.invoke(fr, shown, Integer.valueOf(bx + 3), Integer.valueOf(by + 2), Integer.valueOf(0xFFFFFFFF), Boolean.TRUE);
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(CI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comChatSearchKeyTyped(char typedChar, int keyCode, CallbackInfo ci) {
        if (!ChatState.isEnabled()) return;
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        if (!c.chatSearch || !ChatState.searchOpen || !ChatState.searchFocused) {
            if ((keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) && (c.commandAliases || (c.chatTabs && c.switchTabOnCommand))) {
                try {
                    ensureReflect();
                    Object input = fInput.get(this);
                    if (input != null) {
                        java.lang.reflect.Method mGet = Class.forName("bcd").getMethod("b");
                        java.lang.reflect.Method mSet = Class.forName("bcd").getMethod("a", String.class);
                        String raw = String.valueOf(mGet.invoke(input));
                        String exp = ChatExtras.expandOutgoingMessage(raw);
                        if (exp == null) {
                            mSet.invoke(input, "");
                        } else if (!exp.equals(raw)) {
                            mSet.invoke(input, exp);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            ChatState.searchOpen = false;
            ChatState.searchFocused = false;
            ci.cancel();
            return;
        }
        if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
            ChatState.searchFocused = false;
            ci.cancel();
            return;
        }
        if (ChatState.typeSearch(typedChar, keyCode)) {
            ci.cancel();
        }
    }

    @Inject(method = "a(III)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comChatMouseClicked(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (!ChatState.isEnabled()) return;
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        try {
            ensureReflect();
            if (c.chatTabs) {
                int sh = fHeight.getInt(this);
                int ty = sh - 28;
                if (mouseY >= ty && mouseY <= ty + 10) {
                    float tx = 4.0f;
                    java.util.List<String> tabs = ChatExtras.getTabs();
                    for (int i = 0; i < tabs.size(); i++) {
                        String t = tabs.get(i);
                        float tw = dev.elistrr.com.render.VanillaFont.getWidth(t, 0.72f) + 8.0f;
                        if (mouseX >= tx && mouseX <= tx + tw) {
                            ChatExtras.setActiveTab(t);
                            ci.cancel();
                            return;
                        }
                        tx += tw + 2.0f;
                    }
                }
            }
            if (c.chatSearch && ChatState.searchOpen) {
                int sh = fHeight.getInt(this);
                if (mouseX >= 2 && mouseX <= 182 && mouseY >= sh - 28 && mouseY <= sh - 16) {
                    ChatState.searchFocused = true;
                    ChatState.searchSelectedAll = false;
                    ci.cancel();
                    return;
                }
                ChatState.searchFocused = false;
                ChatState.searchSelectedAll = false;
            }
            if (c.copyChat) {
                boolean rmbCopy = c.rightClickToCopy && button == 1;
                boolean keyCopy = false;
                if (button == 0 && c.copyChatKey != null && !"NONE".equalsIgnoreCase(c.copyChatKey)) {
                    int code = Keyboard.getKeyIndex(c.copyChatKey.toUpperCase());
                    keyCopy = code > 0 && Keyboard.isKeyDown(code);
                }
                if (rmbCopy || keyCopy) {
                    Object mc = fMc.get(this);
                    Object ig = mc == null ? null : fIngame.get(mc);
                    Object chat = ig == null ? null : mGetChatGui.invoke(ig);
                    if (chat != null) {
                        Object comp = mGetChatComp.invoke(chat, Integer.valueOf(mouseX), Integer.valueOf(mouseY));
                        if (comp != null) {
                            ChatState.copyToClipboard(String.valueOf(mGetUnformatted.invoke(comp)));
                            ci.cancel();
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "a(III)V", at = @At(value = "INVOKE", target = "Lbcc;a(II)Lfj;"), cancellable = true, remap = false)
    private void comVerifyClick(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (dev.elistrr.com.module.runtime.ServerTools.blockHoveredChatClick()) {
            ci.cancel();
        }
    }
}