package dev.elistrr.com.v1_8_9.mixin;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.module.runtime.ChatExtras;
import dev.elistrr.com.module.runtime.ChatState;
import dev.elistrr.com.module.runtime.HudRenderer;
import dev.elistrr.com.render.ComGL;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

@Mixin(targets = "avt", remap = false)
public abstract class GuiNewChatMixin {
    private static boolean comChatInit = false;
    private static Field fMc;
    private static Field fPlayer;
    private static Field fDrawnLines;
    private static Field fChatLines;
    private static Method mGetFormatted;
    private static Method mGetUnformatted;
    private static Method mGetName;
    private static Method mPlaySound;
    private static Method mFrDraw;
    private static Method mFrWidth;
    private static Method mDrawRect;
    private static Constructor<?> cChatText;
    private static Method mAppendSibling;
    private static Method mLineGetComp;
    private static Method mLineGetId;
    private static Method mSetChatLine;
    private static Method mDeleteChatLine;
    private static boolean comSuppressModify = false;

    private static void ensureReflect() throws Exception {
        if (comChatInit) {
            return;
        }
        Class<?> avt = Class.forName("avt");
        Class<?> ave = Class.forName("ave");
        Class<?> eu = Class.forName("eu");
        Class<?> fa = Class.forName("fa");
        Class<?> ava = Class.forName("ava");
        Class<?> avn = Class.forName("avn");
        Class<?> avp = Class.forName("avp");
        Class<?> pk = Class.forName("pk");
        fMc = avt.getDeclaredField("f");
        fMc.setAccessible(true);
        fDrawnLines = avt.getDeclaredField("i");
        fDrawnLines.setAccessible(true);
        fChatLines = avt.getDeclaredField("h");
        fChatLines.setAccessible(true);
        fPlayer = ave.getField("h");
        mGetFormatted = eu.getMethod("d");
        mGetUnformatted = eu.getMethod("c");
        mGetName = pk.getMethod("e_");
        mPlaySound = pk.getMethod("a", String.class, float.class, float.class);
        mFrDraw = avn.getMethod("a", String.class, float.class, float.class, int.class, boolean.class);
        mFrWidth = avn.getMethod("a", String.class);
        mDrawRect = avp.getMethod("a", int.class, int.class, int.class, int.class, int.class);
        cChatText = fa.getConstructor(String.class);
        mAppendSibling = eu.getMethod("a", eu);
        mLineGetComp = ava.getMethod("a");
        mLineGetId = ava.getMethod("c");
        mSetChatLine = avt.getDeclaredMethod("a", eu, int.class, int.class, boolean.class);
        mSetChatLine.setAccessible(true);
        mDeleteChatLine = avt.getMethod("c", int.class);
        comChatInit = true;
    }

    @Inject(method = "a()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comClearChatMessages(CallbackInfo ci) {
        if (ChatState.isEnabled() && ChatState.cfg().keepChatHistory) {
            ci.cancel();
        }
    }

    @Inject(method = "a(Leu;I)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comPrintChatMessage(@Coerce Object component, int chatLineId, CallbackInfo ci) {
        if (comSuppressModify || !ChatState.isEnabled() || component == null) {
            return;
        }
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        if (c.hideIncomingMessages) {
            ci.cancel();
            return;
        }
        try {
            ensureReflect();
            String plain = String.valueOf(mGetUnformatted.invoke(component));
            if (ChatState.shouldFilterDrop(plain)) {
                ci.cancel();
                return;
            }
            Object mc = fMc.get(this);
            final Object player = mc == null ? null : fPlayer.get(mc);
            if (player != null) {
                ChatExtras.activeSender = new ChatExtras.CommandSender() {
                    @Override
                    public void send(String cmd) {
                        try {
                            player.getClass().getMethod("e", String.class).invoke(player, cmd);
                        } catch (Throwable ignored) {
                        }
                    }
                };
            }
            ChatExtras.recordTimestamp(plain);
            ChatExtras.detectWaypointCoords(plain);
            if (ChatExtras.parsePopupAndMaybeHide(plain)) {
                if (player != null && !"None".equalsIgnoreCase(c.popupSound)) {
                    try {
                        mPlaySound.invoke(player, c.popupSound, Float.valueOf(0.5f), Float.valueOf(1.0f));
                    } catch (Throwable ignored) {
                    }
                }
                ci.cancel();
                return;
            }
            String myName = player == null ? "" : String.valueOf(mGetName.invoke(player));
            if (player != null && ChatState.checkMention(plain, myName) && !"None".equalsIgnoreCase(c.mentionSound) && c.mentionVolume > 0) {
                try {
                    mPlaySound.invoke(player, c.mentionSound, Float.valueOf(c.mentionVolume / 100.0f), Float.valueOf(1.0f));
                } catch (Throwable ignored) {
                }
            }
            ChatState.lastChatLineArrivalMs = System.currentTimeMillis();

            boolean modifyText = (c.timestamps && c.timestampsOnMessages)
                || !"OFF".equalsIgnoreCase(c.profanityFilterLevel)
                || !"Off".equalsIgnoreCase(c.highlightedNameColor)
                || c.highlightNameBold || c.highlightNameItalic || c.highlightNameUnderline
                || c.highlightNameStrikethrough || c.highlightNameObfuscated;

            int stackCount = ChatState.checkSpamStack(plain);
            if (stackCount > 1) {
                mDeleteChatLine.invoke(this, Integer.valueOf(ChatState.lastMessageLineId));
            }
            if (!modifyText && stackCount <= 1) {
                if (c.stackSpamMessages && chatLineId == 0) {
                    int useId = ChatState.lastMessageLineId - (++ChatState.lastAddedLineSeq % 5000);
                    comSuppressModify = true;
                    try {
                        List<?> cl = (List<?>) fChatLines.get(this);
                        int ticks = 0;
                        Object ig = Class.forName("ave").getField("q").get(mc);
                        if (ig != null) {
                            ticks = ((Integer) Class.forName("avo").getMethod("e").invoke(ig)).intValue();
                        }
                        mSetChatLine.invoke(this, component, Integer.valueOf(useId), Integer.valueOf(ticks), Boolean.FALSE);
                        ChatState.lastMessageLineId = useId;
                        ci.cancel();
                    } finally {
                        comSuppressModify = false;
                    }
                }
                return;
            }

            Object rebuilt = component;
            if (modifyText) {
                String fmt = String.valueOf(mGetFormatted.invoke(component));
                fmt = ChatState.applyProfanityFilter(fmt);
                fmt = ChatState.applyNameHighlight(fmt, myName);
                if (c.timestamps && c.timestampsOnMessages) {
                    fmt = ChatState.formatTimestamp() + fmt;
                }
                rebuilt = cChatText.newInstance(fmt);
            }
            if (stackCount > 1) {
                Object suffix = cChatText.newInstance(" \u00a77(x" + stackCount + ")");
                rebuilt = cChatText.newInstance(String.valueOf(mGetFormatted.invoke(rebuilt)));
                mAppendSibling.invoke(rebuilt, suffix);
            }
            int useId = stackCount > 1 ? ChatState.lastMessageLineId : (c.stackSpamMessages && chatLineId == 0 ? (-91000 - (++ChatState.lastAddedLineSeq % 5000)) : chatLineId);
            if (c.stackSpamMessages && chatLineId == 0) {
                ChatState.lastMessageLineId = useId;
            }
            comSuppressModify = true;
            try {
                int ticks = 0;
                if (mc != null) {
                    Object ig = Class.forName("ave").getField("q").get(mc);
                    if (ig != null) {
                        ticks = ((Integer) Class.forName("avo").getMethod("e").invoke(ig)).intValue();
                    }
                }
                mSetChatLine.invoke(this, rebuilt, Integer.valueOf(useId), Integer.valueOf(ticks), Boolean.FALSE);
            } finally {
                comSuppressModify = false;
            }
            ci.cancel();
        } catch (Throwable ex) {
            comSuppressModify = false;
            ComDebug.log("1.8.9 chat msg error: " + ex);
        }
    }

    @ModifyConstant(method = "a(Leu;IIZ)V", constant = @Constant(intValue = 100), remap = false)
    private int comUnlimitedChatCap(int original) {
        if (ChatState.isEnabled() && ChatState.cfg().unlimitedChat) {
            return 16384;
        }
        return original;
    }

    @Inject(method = "e()Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void comPeekChatOpen(CallbackInfoReturnable<Boolean> cir) {
        if (ChatState.isEnabled() && ChatState.peekHeld) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method = "a(I)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void comDrawChatHead(int updateCounter, CallbackInfo ci) {
        if (!ChatState.isEnabled()) {
            return;
        }
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        try {
            ensureReflect();
            if (c.scrollWhilePeeking && ChatState.peekHeld) {
                int w = org.lwjgl.input.Mouse.getDWheel();
                if (w != 0) {
                    Class.forName("avt").getMethod("b", int.class).invoke(this, Integer.valueOf(w > 0 ? 1 : -1));
                }
            }
            boolean chatOpen = false;
            Object mc = fMc.get(this);
            if (mc != null) {
                Object screen = Class.forName("ave").getField("m").get(mc);
                chatOpen = screen != null && Class.forName("awv").isInstance(screen);
            }
            if (!c.chatVisible && !ChatState.peekHeld && !chatOpen) {
                ci.cancel();
                return;
            }
        } catch (Throwable ignored) {
        }
        float offsetY = ChatState.getSmoothOffsetY();
        if (c.chatHeightFix) {
            offsetY -= 12.0f;
        }
        if (offsetY != 0.0f) {
            org.lwjgl.opengl.GL11.glPushMatrix();
            org.lwjgl.opengl.GL11.glTranslatef(0.0f, offsetY, 0.0f);
        }
    }

    @Inject(method = "a(I)V", at = @At("RETURN"), remap = false)
    private void comDrawChatTail(int updateCounter, CallbackInfo ci) {
        if (!ChatState.isEnabled()) {
            return;
        }
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        float offsetY = ChatState.getSmoothOffsetY();
        if (c.chatHeightFix) {
            offsetY -= 12.0f;
        }
        if (offsetY != 0.0f) {
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }

    @Redirect(
        method = "a(I)V",
        at = @At(value = "INVOKE", target = "Lavt;a(IIIII)V"),
        remap = false
    )
    private void comRedirectChatRect(int left, int top, int right, int bottom, int color) {
        try {
            ensureReflect();
            if (ChatState.isEnabled() && (color & 0x00FFFFFF) == 0) {
                color = ChatState.getAlphaScaledColor(color, ChatState.cfg().backgroundOpacity);
            }
            mDrawRect.invoke(null, Integer.valueOf(left), Integer.valueOf(top), Integer.valueOf(right), Integer.valueOf(bottom), Integer.valueOf(color));
        } catch (Throwable ignored) {
        }
    }

    @Redirect(
        method = "a(I)V",
        at = @At(value = "INVOKE", target = "Lavn;a(Ljava/lang/String;FFI)I"),
        remap = false
    )
    private int comRedirectChatString(@Coerce Object fr, String text, float x, float y, int color) {
        try {
            ensureReflect();
            if (!ChatState.isEnabled()) {
                return ((Integer) mFrDraw.invoke(fr, text, Float.valueOf(x), Float.valueOf(y), Integer.valueOf(color), Boolean.TRUE)).intValue();
            }
            ModuleConfigs.ChatConfig c = ChatState.cfg();
            String plainAll = ChatState.stripColors(text);
            if (c.chatTabs && !ChatExtras.matchesActiveTab(plainAll)) {
                return 0;
            }
            float drawX = x;
            if (c.showChatHeads) {
                String senderName = ChatExtras.extractSender(plainAll);
                if (!senderName.isEmpty()) {
                    int headTex = HudRenderer.getDefaultHeadTex((senderName.hashCode() & 1) != 0);
                    if (headTex > 0) {
                        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
                        org.lwjgl.opengl.GL11.glBindTexture(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, headTex);
                        org.lwjgl.opengl.GL11.glColor4f(1.0f, 1.0f, 1.0f, ((color >>> 24) & 0xFF) / 255.0f);
                        org.lwjgl.opengl.GL11.glBegin(org.lwjgl.opengl.GL11.GL_QUADS);
                        org.lwjgl.opengl.GL11.glTexCoord2f(0.0f, 0.0f); org.lwjgl.opengl.GL11.glVertex2f(x, y);
                        org.lwjgl.opengl.GL11.glTexCoord2f(0.0f, 1.0f); org.lwjgl.opengl.GL11.glVertex2f(x, y + 8.0f);
                        org.lwjgl.opengl.GL11.glTexCoord2f(1.0f, 1.0f); org.lwjgl.opengl.GL11.glVertex2f(x + 8.0f, y + 8.0f);
                        org.lwjgl.opengl.GL11.glTexCoord2f(1.0f, 0.0f); org.lwjgl.opengl.GL11.glVertex2f(x + 8.0f, y);
                        org.lwjgl.opengl.GL11.glEnd();
                        drawX += 10.0f;
                    }
                }
            }
            if (c.chatSearch && ChatState.searchOpen && !ChatState.searchQuery.isEmpty()) {
                String plain = plainAll;
                boolean match = ChatState.matchesSearch(plain);
                if (!match) {
                    if (c.onlyShowMatches) {
                        return 0;
                    }
                    if (c.dimOtherMessages) {
                        int a = Math.max(20, ((color >>> 24) & 0xFF) / 3);
                        color = (a << 24) | (color & 0x00FFFFFF);
                    }
                } else if (!"Off".equalsIgnoreCase(c.highlightStyle)) {
                    String hay = c.caseSensitiveSearch ? plain : plain.toLowerCase();
                    String needle = c.caseSensitiveSearch ? ChatState.searchQuery : ChatState.searchQuery.toLowerCase();
                    int idx = hay.indexOf(needle);
                    if (idx >= 0) {
                        int preW = ((Integer) mFrWidth.invoke(fr, plain.substring(0, idx))).intValue();
                        int matchW = ((Integer) mFrWidth.invoke(fr, plain.substring(idx, idx + needle.length()))).intValue();
                        int hlCol = HudRenderer.parseArgb(c.highlightBgColor, 0x66FFFF55);
                        if ("Underline".equalsIgnoreCase(c.highlightStyle)) {
                            ComGL.drawRect(x + preW, y + 8.5f, matchW, 1.0f, hlCol | 0xFF000000);
                        } else {
                            ComGL.drawRect(x + preW, y - 0.5f, matchW, 9.0f, hlCol);
                        }
                        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
                        org.lwjgl.opengl.GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                    }
                }
            }
            return ((Integer) mFrDraw.invoke(fr, text, Float.valueOf(drawX), Float.valueOf(y), Integer.valueOf(color), Boolean.valueOf(c.textShadow))).intValue();
        } catch (Throwable ignored) {
            return 0;
        }
    }
}