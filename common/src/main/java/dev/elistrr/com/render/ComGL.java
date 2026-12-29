package dev.elistrr.com.render;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;

public final class ComGL {
    private static int logoTextureId = -1;
    private static boolean logoAttempted = false;
    private static int avatarTextureId = -1;
    private static boolean avatarAttempted = false;
    private static int blurTextureId = -1;
    private static int blurTexW = 0;
    private static int blurTexH = 0;
    private static int kawaseDownProg = -1;
    private static int kawaseUpProg = -1;
    private static boolean kawaseInitAttempted = false;
    private static boolean kawaseSupported = false;
    private static int kawaseDownTexLoc = -1;
    private static int kawaseDownHalfPxLoc = -1;
    private static int kawaseDownOffsetLoc = -1;
    private static int kawaseUpTexLoc = -1;
    private static int kawaseUpHalfPxLoc = -1;
    private static int kawaseUpOffsetLoc = -1;
    private static final int KAWASE_MAX_LEVELS = 5;
    private static final int[] kawaseFbos = new int[KAWASE_MAX_LEVELS];
    private static final int[] kawaseTexs = new int[KAWASE_MAX_LEVELS];
    private static final int[] kawaseW = new int[KAWASE_MAX_LEVELS];
    private static final int[] kawaseH = new int[KAWASE_MAX_LEVELS];
    private static float currentPixelScale = 2.0f;
    private static int gearIconTex = -1;
    private static int starOutlineTex = -1;
    private static int starFilledTex = -1;
    private static int resetIconTex = -1;
    private static int pencilIconTex = -1;
    private static int gridIconTex = -1;
    private static int modsIconTex = -1;
    private static int optionsIconTex = -1;
    private static int globeIconTex = -1;
    private static int searchIconTex = -1;
    private static int moveIconTex = -1;
    private static int checkIconTex = -1;
    private static int compactIconTex = -1;
    private static int icon17VisualsTex = -1;
    private static int iconFpsTex = -1;
    private static int iconCpsTex = -1;
    private static int iconSprintTex = -1;
    private static int iconZoomTex = -1;
    private static int iconArmorTex = -1;
    private static int iconKeyStrokesTex = -1;
    private static int iconCoordsTex = -1;
    private static int iconDayCounterTex = -1;
    private static int iconCrosshairTex = -1;
    private static int iconPotionTex = -1;
    private static int iconDirectionTex = -1;
    private static int iconHitColorTex = -1;
    private static int iconScoreboardTex = -1;
    private static int iconTitlesTex = -1;
    private static int iconWaypointsTex = -1;
    private static int iconPingTex = -1;
    private static int iconItemCounterTex = -1;
    private static int iconPotionCounterTex = -1;
    private static int iconPackOrganizerTex = -1;
    private static int iconChatTex = -1;
    private static int iconTabEditorTex = -1;
    private static int iconNametagsTex = -1;
    private static int iconParticleChangerTex = -1;
    private static int iconNickHiderTex = -1;
    private static int iconClockTex = -1;
    private static int iconMemoryUsageTex = -1;
    private static int iconComboCounterTex = -1;
    private static int iconReachDisplayTex = -1;
    private static int iconTimeChangerTex = -1;
    private static int iconServerAddressTex = -1;
    private static int iconSaturationTex = -1;
    private static int iconTntCountdownTex = -1;
    private static int iconShinyPotsTex = -1;
    private static int iconBlockOutlineTex = -1;
    private static int iconBossBarTex = -1;
    private static int iconFreelookTex = -1;
    private static int iconMenuBlurTex = -1;
    private static int iconHitboxTex = -1;
    private static int iconFullbrightTex = -1;
    private static int iconWeatherChangerTex = -1;
    private static int iconChunkBordersTex = -1;
    private static int iconHurtCamTex = -1;
    private static int iconDamageTintTex = -1;
    private static int iconOverlayTex = -1;
    private static int iconActionBarTex = -1;
    private static int iconF3DisplayTex = -1;
    private static int backArrowTex = -1;
    private static int chevronRightTex = -1;
    private static int chevronLeftTex = -1;
    private static int chevronDownTex = -1;

    private ComGL() {
    }

    public static float getPixelScale() {
        return currentPixelScale;
    }

    private static float aaFeather() {
        return Math.max(0.25f, Math.min(1.25f, 1.0f / Math.max(0.5f, currentPixelScale)));
    }

    public static void color(int argb) {
        float a = ((argb >>> 24) & 0xFF) / 255.0f;
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;
        GL11.glColor4f(r, g, b, a);
    }

    private static void colorAlphaScale(int argb, float alphaMul) {
        float a = (((argb >>> 24) & 0xFF) / 255.0f) * alphaMul;
        float r = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;
        GL11.glColor4f(r, g, b, a);
    }

    public static void beginOverlay(int scaledWidth, int scaledHeight) {
        int displayWidth = Display.getWidth();
        int displayHeight = Display.getHeight();
        boolean known = displayWidth > 0 && displayHeight > 0;
        beginOverlayF(scaledWidth, scaledHeight, known ? displayWidth : scaledWidth * 2, known ? displayHeight : scaledHeight * 2);
    }

    public static void beginOverlayF(float orthoWidth, float orthoHeight, int displayWidth, int displayHeight) {
        currentPixelScale = (orthoWidth > 0.0f && displayWidth > 0) ? (displayWidth / orthoWidth) : 2.0f;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            GL13.glActiveTexture(GL13.GL_TEXTURE0);
        } catch (Throwable ignored) {
        }
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, orthoWidth, orthoHeight, 0.0, -1000.0, 1000.0);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        try {
            GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        } catch (Throwable ignored) {
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        }
        GL11.glShadeModel(GL11.GL_SMOOTH);
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
    }

    public static Runnable afterOverlayHook = null;

    public static void endOverlay() {
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopAttrib();
        if (afterOverlayHook != null) {
            try {
                afterOverlayHook.run();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void blurCurrentFramebuffer(int displayWidth, int displayHeight, int scaledWidth, int scaledHeight) {
        blurCurrentFramebufferF(displayWidth, displayHeight, scaledWidth, scaledHeight);
    }

    public static void blurCurrentFramebufferF(int displayWidth, int displayHeight, float scaledWidth, float scaledHeight) {
        int strength = dev.elistrr.com.module.runtime.MenuBlurState.isEnabled() ? dev.elistrr.com.module.runtime.MenuBlurState.cfg().blurStrength : 4;
        blurCurrentFramebufferStrength(displayWidth, displayHeight, scaledWidth, scaledHeight, strength);
    }

    private static void ensureKawaseShaders() {
        if (kawaseInitAttempted) {
            return;
        }
        kawaseInitAttempted = true;
        try {
            if (!GLContext.getCapabilities().OpenGL20 || !GLContext.getCapabilities().OpenGL30) {
                dev.elistrr.com.ComDebug.log("MenuBlur Dual Kawase unavailable (no GL20/GL30), using mipmap fallback");
                return;
            }
            String vertSrc = "#version 120\n"
                + "void main() {\n"
                + "    gl_TexCoord[0] = gl_MultiTexCoord0;\n"
                + "    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n"
                + "}";
            String downFragSrc = "#version 120\n"
                + "uniform sampler2D u_tex;\n"
                + "uniform vec2 u_halfpixel;\n"
                + "uniform float u_offset;\n"
                + "void main() {\n"
                + "    vec2 uv = gl_TexCoord[0].xy;\n"
                + "    vec2 hp = u_halfpixel * u_offset;\n"
                + "    vec4 sum = texture2D(u_tex, uv) * 4.0;\n"
                + "    sum += texture2D(u_tex, uv - hp);\n"
                + "    sum += texture2D(u_tex, uv + hp);\n"
                + "    sum += texture2D(u_tex, uv + vec2(hp.x, -hp.y));\n"
                + "    sum += texture2D(u_tex, uv - vec2(hp.x, -hp.y));\n"
                + "    gl_FragColor = vec4(sum.rgb * 0.125, 1.0);\n"
                + "}";
            String upFragSrc = "#version 120\n"
                + "uniform sampler2D u_tex;\n"
                + "uniform vec2 u_halfpixel;\n"
                + "uniform float u_offset;\n"
                + "void main() {\n"
                + "    vec2 uv = gl_TexCoord[0].xy;\n"
                + "    vec2 hp = u_halfpixel * u_offset;\n"
                + "    vec4 sum = texture2D(u_tex, uv + vec2(-hp.x * 2.0, 0.0));\n"
                + "    sum += texture2D(u_tex, uv + vec2(-hp.x, hp.y)) * 2.0;\n"
                + "    sum += texture2D(u_tex, uv + vec2(0.0, hp.y * 2.0));\n"
                + "    sum += texture2D(u_tex, uv + vec2(hp.x, hp.y)) * 2.0;\n"
                + "    sum += texture2D(u_tex, uv + vec2(hp.x * 2.0, 0.0));\n"
                + "    sum += texture2D(u_tex, uv + vec2(hp.x, -hp.y)) * 2.0;\n"
                + "    sum += texture2D(u_tex, uv + vec2(0.0, -hp.y * 2.0));\n"
                + "    sum += texture2D(u_tex, uv + vec2(-hp.x, -hp.y)) * 2.0;\n"
                + "    gl_FragColor = vec4(sum.rgb * (1.0 / 12.0), 1.0);\n"
                + "}";
            kawaseDownProg = linkShaderProgram(vertSrc, downFragSrc);
            kawaseUpProg = linkShaderProgram(vertSrc, upFragSrc);
            if (kawaseDownProg > 0 && kawaseUpProg > 0) {
                kawaseDownTexLoc = GL20.glGetUniformLocation(kawaseDownProg, "u_tex");
                kawaseDownHalfPxLoc = GL20.glGetUniformLocation(kawaseDownProg, "u_halfpixel");
                kawaseDownOffsetLoc = GL20.glGetUniformLocation(kawaseDownProg, "u_offset");
                kawaseUpTexLoc = GL20.glGetUniformLocation(kawaseUpProg, "u_tex");
                kawaseUpHalfPxLoc = GL20.glGetUniformLocation(kawaseUpProg, "u_halfpixel");
                kawaseUpOffsetLoc = GL20.glGetUniformLocation(kawaseUpProg, "u_offset");
                kawaseSupported = true;
                dev.elistrr.com.ComDebug.log("MenuBlur Dual Kawase shaders compiled OK");
            } else {
                dev.elistrr.com.ComDebug.log("MenuBlur Dual Kawase shader link failed, using mipmap fallback");
            }
        } catch (Throwable t) {
            dev.elistrr.com.ComDebug.log("MenuBlur Dual Kawase init error: " + t.getMessage());
            kawaseSupported = false;
        }
    }

    private static int linkShaderProgram(String vertSrc, String fragSrc) {
        int vs = GL20.glCreateShader(GL20.GL_VERTEX_SHADER);
        GL20.glShaderSource(vs, vertSrc);
        GL20.glCompileShader(vs);
        if (GL20.glGetShaderi(vs, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            dev.elistrr.com.ComDebug.log("Kawase VS error: " + GL20.glGetShaderInfoLog(vs, 512));
            GL20.glDeleteShader(vs);
            return -1;
        }
        int fs = GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER);
        GL20.glShaderSource(fs, fragSrc);
        GL20.glCompileShader(fs);
        if (GL20.glGetShaderi(fs, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            dev.elistrr.com.ComDebug.log("Kawase FS error: " + GL20.glGetShaderInfoLog(fs, 512));
            GL20.glDeleteShader(vs);
            GL20.glDeleteShader(fs);
            return -1;
        }
        int prog = GL20.glCreateProgram();
        GL20.glAttachShader(prog, vs);
        GL20.glAttachShader(prog, fs);
        GL20.glLinkProgram(prog);
        GL20.glDeleteShader(vs);
        GL20.glDeleteShader(fs);
        if (GL20.glGetProgrami(prog, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            dev.elistrr.com.ComDebug.log("Kawase link error: " + GL20.glGetProgramInfoLog(prog, 512));
            GL20.glDeleteProgram(prog);
            return -1;
        }
        return prog;
    }

    private static void ensureKawaseTargets(int displayWidth, int displayHeight) {
        if (blurTextureId <= 0 || blurTexW != displayWidth || blurTexH != displayHeight) {
            if (blurTextureId > 0) {
                GL11.glDeleteTextures(blurTextureId);
            }
            blurTextureId = GL11.glGenTextures();
            blurTexW = displayWidth;
            blurTexH = displayHeight;
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, blurTextureId);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, displayWidth, displayHeight, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
            int w = displayWidth;
            int h = displayHeight;
            for (int i = 0; i < KAWASE_MAX_LEVELS; i++) {
                w = Math.max(1, w >> 1);
                h = Math.max(1, h >> 1);
                kawaseW[i] = w;
                kawaseH[i] = h;
                if (kawaseTexs[i] > 0) {
                    GL11.glDeleteTextures(kawaseTexs[i]);
                }
                if (kawaseFbos[i] > 0) {
                    GL30.glDeleteFramebuffers(kawaseFbos[i]);
                }
                int tex = GL11.glGenTextures();
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
                int fbo = GL30.glGenFramebuffers();
                GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, fbo);
                GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, tex, 0);
                kawaseTexs[i] = tex;
                kawaseFbos[i] = fbo;
            }
        }
    }

    private static void drawUnitQuad() {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(0.0f, 0.0f);
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex2f(1.0f, 0.0f);
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex2f(1.0f, 1.0f);
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex2f(0.0f, 1.0f);
        GL11.glEnd();
    }

    public static void blurCurrentFramebufferStrength(int displayWidth, int displayHeight, float scaledWidth, float scaledHeight, int strength) {
        if (displayWidth <= 0 || displayHeight <= 0 || scaledWidth <= 0.0f || scaledHeight <= 0.0f) {
            return;
        }
        int clamped = Math.max(1, Math.min(10, strength));
        ensureKawaseShaders();
        if (kawaseSupported) {
            int prevFbo = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
            int prevProg = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
            int prevTex = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            java.nio.IntBuffer vp = BufferUtils.createIntBuffer(16);
            GL11.glGetInteger(GL11.GL_VIEWPORT, vp);
            try {
                ensureKawaseTargets(displayWidth, displayHeight);
                GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, prevFbo);
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, blurTextureId);
                GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, displayWidth, displayHeight);

                GL11.glDisable(GL11.GL_BLEND);
                GL11.glDisable(GL11.GL_DEPTH_TEST);
                GL11.glDisable(GL11.GL_ALPHA_TEST);
                GL11.glDisable(GL11.GL_CULL_FACE);
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);

                GL11.glMatrixMode(GL11.GL_PROJECTION);
                GL11.glPushMatrix();
                GL11.glLoadIdentity();
                GL11.glOrtho(0.0, 1.0, 0.0, 1.0, -1.0, 1.0);
                GL11.glMatrixMode(GL11.GL_MODELVIEW);
                GL11.glPushMatrix();
                GL11.glLoadIdentity();

                int passes = Math.max(2, Math.min(KAWASE_MAX_LEVELS, 1 + (clamped + 1) / 2));
                float offset = 0.85f + clamped * 0.28f;

                GL20.glUseProgram(kawaseDownProg);
                GL20.glUniform1i(kawaseDownTexLoc, 0);
                GL20.glUniform1f(kawaseDownOffsetLoc, offset);

                int srcTex = blurTextureId;
                int srcW = displayWidth;
                int srcH = displayHeight;
                for (int i = 0; i < passes; i++) {
                    GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, kawaseFbos[i]);
                    GL11.glViewport(0, 0, kawaseW[i], kawaseH[i]);
                    GL11.glBindTexture(GL11.GL_TEXTURE_2D, srcTex);
                    GL20.glUniform2f(kawaseDownHalfPxLoc, 0.5f / srcW, 0.5f / srcH);
                    drawUnitQuad();
                    srcTex = kawaseTexs[i];
                    srcW = kawaseW[i];
                    srcH = kawaseH[i];
                }

                GL20.glUseProgram(kawaseUpProg);
                GL20.glUniform1i(kawaseUpTexLoc, 0);
                GL20.glUniform1f(kawaseUpOffsetLoc, offset);

                for (int i = passes - 2; i >= 0; i--) {
                    GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, kawaseFbos[i]);
                    GL11.glViewport(0, 0, kawaseW[i], kawaseH[i]);
                    GL11.glBindTexture(GL11.GL_TEXTURE_2D, srcTex);
                    GL20.glUniform2f(kawaseUpHalfPxLoc, 0.5f / srcW, 0.5f / srcH);
                    drawUnitQuad();
                    srcTex = kawaseTexs[i];
                    srcW = kawaseW[i];
                    srcH = kawaseH[i];
                }

                GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, prevFbo);
                GL11.glViewport(vp.get(0), vp.get(1), vp.get(2), vp.get(3));
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, srcTex);
                GL20.glUniform2f(kawaseUpHalfPxLoc, 0.5f / srcW, 0.5f / srcH);
                drawUnitQuad();

                GL11.glMatrixMode(GL11.GL_PROJECTION);
                GL11.glPopMatrix();
                GL11.glMatrixMode(GL11.GL_MODELVIEW);
                GL11.glPopMatrix();
            } finally {
                GL20.glUseProgram(prevProg);
                GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, prevFbo);
                GL11.glViewport(vp.get(0), vp.get(1), vp.get(2), vp.get(3));
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, prevTex);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                GL11.glDisable(GL11.GL_TEXTURE_2D);
            }
            return;
        }
        int baseLevel = Math.max(1, Math.min(5, 1 + clamped / 2));
        if (blurTextureId <= 0 || blurTexW != displayWidth || blurTexH != displayHeight) {
            if (blurTextureId > 0) {
                GL11.glDeleteTextures(blurTextureId);
            }
            blurTextureId = GL11.glGenTextures();
            blurTexW = displayWidth;
            blurTexH = displayHeight;
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, blurTextureId);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, 0x8191, GL11.GL_TRUE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_BASE_LEVEL, 0);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 6);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, displayWidth, displayHeight, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
        }
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, blurTextureId);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_BASE_LEVEL, 0);
        GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, displayWidth, displayHeight);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_BASE_LEVEL, baseLevel);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex2f(0.0f, 0.0f);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(0.0f, scaledHeight);
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex2f(scaledWidth, scaledHeight);
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex2f(scaledWidth, 0.0f);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }

    public static void drawRect(float x, float y, float w, float h, int argb) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        color(argb);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x, y);
        GL11.glVertex2f(x, y + h);
        GL11.glVertex2f(x + w, y + h);
        GL11.glVertex2f(x + w, y);
        GL11.glEnd();
    }

    public static float snapPx(float v) {
        float ps = Math.max(1.0f, currentPixelScale);
        return Math.round(v * ps) / ps;
    }

    public static float linePx() {
        float ps = Math.max(1.0f, currentPixelScale);
        return Math.max(1.0f, (float) Math.floor(ps * 0.5f + 0.001f)) / ps;
    }

    public static void drawLine(float x, float y, float length, boolean vertical, int argb) {
        float sx = snapPx(x);
        float sy = snapPx(y);
        float line = linePx();
        if (vertical) {
            drawRect(sx, sy, line, snapPx(y + length) - sy, argb);
        } else {
            drawRect(sx, sy, snapPx(x + length) - sx, line, argb);
        }
    }

    public static void drawBorder(float x, float y, float w, float h, float radius, int argb) {
        float sx = snapPx(x);
        float sy = snapPx(y);
        float sw = snapPx(x + w) - sx;
        float sh = snapPx(y + h) - sy;
        float line = linePx();
        if (sw <= line * 2.0f || sh <= line * 2.0f) {
            drawRect(sx, sy, sw, sh, argb);
            return;
        }
        float half = 0.5f / Math.max(1.0f, currentPixelScale);
        float r = Math.min(radius, Math.min(sw, sh) * 0.5f);
        if (r <= line + half) {
            drawRect(sx, sy, sw, line, argb);
            drawRect(sx, sy + sh - line, sw, line, argb);
            drawRect(sx, sy + line, line, sh - line * 2.0f, argb);
            drawRect(sx + sw - line, sy + line, line, sh - line * 2.0f, argb);
            return;
        }
        int seg = Math.max(10, Math.min(24, (int) Math.ceil(r * currentPixelScale * 0.8f)));
        int count = (seg + 1) * 4;
        float[] px = new float[count];
        float[] py = new float[count];
        float[] nx = new float[count];
        float[] ny = new float[count];
        int idx = 0;
        idx = fillCornerPoints(px, py, nx, ny, idx, sx + sw - r, sy + r, r, -90.0f, 0.0f, seg);
        idx = fillCornerPoints(px, py, nx, ny, idx, sx + sw - r, sy + sh - r, r, 0.0f, 90.0f, seg);
        idx = fillCornerPoints(px, py, nx, ny, idx, sx + r, sy + sh - r, r, 90.0f, 180.0f, seg);
        fillCornerPoints(px, py, nx, ny, idx, sx + r, sy + r, r, 180.0f, 270.0f, seg);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        drawRing(px, py, nx, ny, half, 0.0f, -half, 1.0f, argb);
        if (line > half * 2.0f) {
            drawRing(px, py, nx, ny, -half, 1.0f, half - line, 1.0f, argb);
        }
        drawRing(px, py, nx, ny, half - line, 1.0f, -half - line, 0.0f, argb);
    }

    private static void drawRing(float[] px, float[] py, float[] nx, float[] ny, float outer, float outerAlpha, float inner, float innerAlpha, int argb) {
        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= px.length; i++) {
            int k = i % px.length;
            colorAlphaScale(argb, outerAlpha);
            GL11.glVertex2f(px[k] + nx[k] * outer, py[k] + ny[k] * outer);
            colorAlphaScale(argb, innerAlpha);
            GL11.glVertex2f(px[k] + nx[k] * inner, py[k] + ny[k] * inner);
        }
        GL11.glEnd();
    }

    public static void drawRoundedRect(float x, float y, float w, float h, float radius, int argb) {
        drawRoundedRectCorners(x, y, w, h, radius, radius, radius, radius, argb);
    }

    public static void drawRoundedRectCorners(float x, float y, float w, float h, float tl, float tr, float br, float bl, int argb) {
        if (w <= 0.0f || h <= 0.0f) {
            return;
        }
        float sx = snapPx(x);
        float sy = snapPx(y);
        float sx2 = snapPx(x + w);
        float sy2 = snapPx(y + h);
        float sw = sx2 - sx;
        float sh = sy2 - sy;
        if (sw <= 0.0f || sh <= 0.0f) {
            return;
        }
        float maxR = Math.min(sw, sh) * 0.5f;
        float rTL = Math.min(Math.max(0.0f, tl), maxR);
        float rTR = Math.min(Math.max(0.0f, tr), maxR);
        float rBR = Math.min(Math.max(0.0f, br), maxR);
        float rBL = Math.min(Math.max(0.0f, bl), maxR);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        if (rTL <= 0.35f && rTR <= 0.35f && rBR <= 0.35f && rBL <= 0.35f) {
            drawRect(sx, sy, sw, sh, argb);
            return;
        }
        float half = 0.5f / Math.max(1.0f, currentPixelScale);
        float maxUsed = Math.max(Math.max(rTL, rTR), Math.max(rBR, rBL));
        int seg = Math.max(12, Math.min(24, (int) Math.ceil(maxUsed * currentPixelScale * 0.8f)));
        int count = (seg + 1) * 4;
        float[] px = new float[count];
        float[] py = new float[count];
        float[] nx = new float[count];
        float[] ny = new float[count];
        int idx = 0;
        idx = fillCornerPoints(px, py, nx, ny, idx, sx + sw - rTR, sy + rTR, rTR, -90.0f, 0.0f, seg);
        idx = fillCornerPoints(px, py, nx, ny, idx, sx + sw - rBR, sy + sh - rBR, rBR, 0.0f, 90.0f, seg);
        idx = fillCornerPoints(px, py, nx, ny, idx, sx + rBL, sy + sh - rBL, rBL, 90.0f, 180.0f, seg);
        fillCornerPoints(px, py, nx, ny, idx, sx + rTL, sy + rTL, rTL, 180.0f, 270.0f, seg);

        color(argb);
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        GL11.glVertex2f(sx + sw * 0.5f, sy + sh * 0.5f);
        for (int i = 0; i <= count; i++) {
            int k = i % count;
            GL11.glVertex2f(px[k] - nx[k] * half, py[k] - ny[k] * half);
        }
        GL11.glEnd();
        drawRing(px, py, nx, ny, half, 0.0f, -half, 1.0f, argb);
    }

    public static void drawRoundedOutline(float x, float y, float w, float h, float radius, float lineWidth, int argb) {
        drawRoundedOutlineCorners(x, y, w, h, radius, radius, radius, radius, lineWidth, argb);
    }

    public static void drawRoundedOutlineCorners(float x, float y, float w, float h, float tl, float tr, float br, float bl, float lineWidth, int argb) {
        if (w <= 0.0f || h <= 0.0f || lineWidth <= 0.0f) {
            return;
        }
        float ps = Math.max(1.0f, currentPixelScale);
        float sx = snapPx(x);
        float sy = snapPx(y);
        float sw = snapPx(x + w) - sx;
        float sh = snapPx(y + h) - sy;
        float snappedLw = Math.max(1.0f, Math.round(lineWidth * ps)) / ps;
        float maxR = Math.min(sw, sh) * 0.5f;
        float rTL = Math.min(tl, maxR);
        float rTR = Math.min(tr, maxR);
        float rBR = Math.min(br, maxR);
        float rBL = Math.min(bl, maxR);
        float r = Math.max(Math.max(rTL, rTR), Math.max(rBR, rBL));
        float half = snappedLw * 0.5f;
        float aa = aaFeather() * 0.65f;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        int seg = Math.max(10, Math.min(24, (int) Math.ceil(Math.max(1.0f, r) * ps * 0.8f)));
        int count = (seg + 1) * 4;
        float[] px = new float[count];
        float[] py = new float[count];
        float[] nx = new float[count];
        float[] ny = new float[count];
        int idx = 0;
        idx = fillCornerPoints(px, py, nx, ny, idx, sx + sw - rTR, sy + rTR, rTR, -90.0f, 0.0f, seg);
        idx = fillCornerPoints(px, py, nx, ny, idx, sx + sw - rBR, sy + sh - rBR, rBR, 0.0f, 90.0f, seg);
        idx = fillCornerPoints(px, py, nx, ny, idx, sx + rBL, sy + sh - rBL, rBL, 90.0f, 180.0f, seg);
        fillCornerPoints(px, py, nx, ny, idx, sx + rTL, sy + rTL, rTL, 180.0f, 270.0f, seg);

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= count; i++) {
            int k = i % count;
            colorAlphaScale(argb, 0.0f);
            GL11.glVertex2f(px[k] + nx[k] * (half + aa), py[k] + ny[k] * (half + aa));
            color(argb);
            GL11.glVertex2f(px[k] + nx[k] * half, py[k] + ny[k] * half);
        }
        GL11.glEnd();

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= count; i++) {
            int k = i % count;
            color(argb);
            GL11.glVertex2f(px[k] + nx[k] * half, py[k] + ny[k] * half);
            GL11.glVertex2f(px[k] - nx[k] * half, py[k] - ny[k] * half);
        }
        GL11.glEnd();

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= count; i++) {
            int k = i % count;
            color(argb);
            GL11.glVertex2f(px[k] - nx[k] * half, py[k] - ny[k] * half);
            colorAlphaScale(argb, 0.0f);
            GL11.glVertex2f(px[k] - nx[k] * (half + aa), py[k] - ny[k] * (half + aa));
        }
        GL11.glEnd();
    }

    private static int fillCornerPoints(float[] px, float[] py, float[] nx, float[] ny, int idx, float cx, float cy, float r, float startDeg, float endDeg, int seg) {
        for (int i = 0; i <= seg; i++) {
            double rad = Math.toRadians(startDeg + (endDeg - startDeg) * i / seg);
            float cos = (float) Math.cos(rad);
            float sin = (float) Math.sin(rad);
            px[idx] = cx + cos * r;
            py[idx] = cy + sin * r;
            nx[idx] = cos;
            ny[idx] = sin;
            idx++;
        }
        return idx;
    }

    public static void drawOscillatingRing(float cx, float cy, float radius, float thickness, float gapCenterDeg, int argb) {
        float halfGap = 10.0f;
        float arcSpan = 180.0f - halfGap * 2.0f;
        float start1 = -90.0f + gapCenterDeg + halfGap;
        float start2 = start1 + 180.0f;
        drawArc(cx, cy, radius, thickness, start1, arcSpan, argb);
        drawArc(cx, cy, radius, thickness, start2, arcSpan, argb);
    }

    public static void drawArc(float cx, float cy, float radius, float thickness, float startDeg, float sweepDeg, int argb) {
        int steps = Math.max(48, (int) Math.ceil(Math.abs(sweepDeg) * 1.5f));
        float inner = Math.max(0.0f, radius - thickness * 0.5f);
        float outer = radius + thickness * 0.5f;
        float aa = aaFeather();
        float innerFade = Math.max(0.0f, inner - aa);
        float outerFade = outer + aa;
        GL11.glDisable(GL11.GL_TEXTURE_2D);

        float[] cos = new float[steps + 1];
        float[] sin = new float[steps + 1];
        for (int i = 0; i <= steps; i++) {
            double rad = Math.toRadians(startDeg + sweepDeg * i / steps);
            cos[i] = (float) Math.cos(rad);
            sin[i] = (float) Math.sin(rad);
        }

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= steps; i++) {
            colorAlphaScale(argb, 0.0f);
            GL11.glVertex2f(cx + cos[i] * outerFade, cy + sin[i] * outerFade);
            color(argb);
            GL11.glVertex2f(cx + cos[i] * outer, cy + sin[i] * outer);
        }
        GL11.glEnd();

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        color(argb);
        for (int i = 0; i <= steps; i++) {
            GL11.glVertex2f(cx + cos[i] * outer, cy + sin[i] * outer);
            GL11.glVertex2f(cx + cos[i] * inner, cy + sin[i] * inner);
        }
        GL11.glEnd();

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= steps; i++) {
            color(argb);
            GL11.glVertex2f(cx + cos[i] * inner, cy + sin[i] * inner);
            colorAlphaScale(argb, 0.0f);
            GL11.glVertex2f(cx + cos[i] * innerFade, cy + sin[i] * innerFade);
        }
        GL11.glEnd();
    }

    public static void drawCloseIcon(float cx, float cy, float halfSize, float thickness, int argb) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        float diag = (float) (halfSize * Math.sqrt(2.0));
        float halfT = Math.max(0.35f, thickness * 0.42f);
        drawRotatedBarAA(cx, cy, diag, halfT, 0.70710677f, 0.70710677f, argb);
        drawRotatedBarAA(cx, cy, diag, halfT, -0.70710677f, 0.70710677f, argb);
    }

    private static void drawRotatedBarAA(float cx, float cy, float halfLen, float halfThick, float ux, float uy, int argb) {
        float px = -uy;
        float py = ux;
        float aa = aaFeather() * 0.85f;
        float x0 = cx - ux * halfLen;
        float y0 = cy - uy * halfLen;
        float x1 = cx + ux * halfLen;
        float y1 = cy + uy * halfLen;

        color(argb);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x0 + px * halfThick, y0 + py * halfThick);
        GL11.glVertex2f(x1 + px * halfThick, y1 + py * halfThick);
        GL11.glVertex2f(x1 - px * halfThick, y1 - py * halfThick);
        GL11.glVertex2f(x0 - px * halfThick, y0 - py * halfThick);
        GL11.glEnd();

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        color(argb);
        GL11.glVertex2f(x0 + px * halfThick, y0 + py * halfThick);
        colorAlphaScale(argb, 0.0f);
        GL11.glVertex2f(x0 + px * (halfThick + aa), y0 + py * (halfThick + aa));
        color(argb);
        GL11.glVertex2f(x1 + px * halfThick, y1 + py * halfThick);
        colorAlphaScale(argb, 0.0f);
        GL11.glVertex2f(x1 + px * (halfThick + aa), y1 + py * (halfThick + aa));
        GL11.glEnd();

        GL11.glBegin(GL11.GL_QUAD_STRIP);
        color(argb);
        GL11.glVertex2f(x0 - px * halfThick, y0 - py * halfThick);
        colorAlphaScale(argb, 0.0f);
        GL11.glVertex2f(x0 - px * (halfThick + aa), y0 - py * (halfThick + aa));
        color(argb);
        GL11.glVertex2f(x1 - px * halfThick, y1 - py * halfThick);
        colorAlphaScale(argb, 0.0f);
        GL11.glVertex2f(x1 - px * (halfThick + aa), y1 - py * (halfThick + aa));
        GL11.glEnd();
    }

    public static void drawGearIcon(float cx, float cy, float outerRadius, int argb) {
        if (gearIconTex <= 0) {
            gearIconTex = bakeGearTexture();
        }
        drawIconTex(gearIconTex, cx, cy, outerRadius * 2.15f, argb);
    }

    public static void drawStarIcon(float cx, float cy, float outerR, boolean filled, int argb) {
        int tex;
        if (filled) {
            if (starFilledTex <= 0) {
                starFilledTex = bakeStarTexture(true);
            }
            tex = starFilledTex;
        } else {
            if (starOutlineTex <= 0) {
                starOutlineTex = bakeStarTexture(false);
            }
            tex = starOutlineTex;
        }
        drawIconTex(tex, cx, cy, outerR * 2.25f, argb);
    }

    public static void drawSearchIcon(float cx, float cy, float r, int argb) {
        if (searchIconTex <= 0) {
            searchIconTex = bakeSearchTexture();
        }
        drawIconTex(searchIconTex, cx, cy, r * 3.2f, argb);
    }

    public static void drawModsIcon(float cx, float cy, float size, int argb) {
        if (modsIconTex <= 0) {
            modsIconTex = bakeModsTexture();
        }
        drawIconTex(modsIconTex, cx, cy, size, argb);
    }

    public static void drawOptionsIcon(float cx, float cy, float size, int argb) {
        if (optionsIconTex <= 0) {
            optionsIconTex = bakeOptionsTexture();
        }
        drawIconTex(optionsIconTex, cx, cy, size, argb);
    }

    public static void drawMoveIcon(float cx, float cy, float size, int argb) {
        if (moveIconTex <= 0) {
            moveIconTex = bakeMoveTexture();
        }
        drawIconTex(moveIconTex, cx, cy, size, argb);
    }

    public static void drawCheckIcon(float cx, float cy, float size, int argb) {
        if (checkIconTex <= 0) {
            checkIconTex = bakeCheckTexture();
        }
        drawIconTex(checkIconTex, cx, cy, size, argb);
    }

    private static int bakeSearchTexture() {
        BufferedImage img = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(9.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(12.0, 12.0, 52.0, 52.0));
        g.drawLine(58, 58, 83, 83);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeModsTexture() {
        BufferedImage img = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(8.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 4; i++) {
            g.drawRoundRect(14 + (i % 2) * 40, 14 + (i / 2) * 40, 28, 28, 5, 5);
        }
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeOptionsTexture() {
        BufferedImage img = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(8.0f));
        g.draw(new Ellipse2D.Double(38.0, 38.0, 20.0, 20.0));
        g.draw(new Ellipse2D.Double(22.0, 22.0, 52.0, 52.0));
        float tooth = (float) (37.0 * Math.PI / 8.0);
        g.setStroke(new BasicStroke(13.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, new float[]{tooth, tooth}, tooth * 0.5f));
        g.draw(new Ellipse2D.Double(11.0, 11.0, 74.0, 74.0));
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeMoveTexture() {
        BufferedImage img = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(8.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.translate(48.0, 48.0);
        for (int i = 0; i < 4; i++) {
            Path2D.Double arrow = new Path2D.Double();
            arrow.moveTo(0.0, 0.0);
            arrow.lineTo(0.0, -38.0);
            arrow.moveTo(-12.0, -26.0);
            arrow.lineTo(0.0, -38.0);
            arrow.lineTo(12.0, -26.0);
            g.draw(arrow);
            g.rotate(Math.PI * 0.5);
        }
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeCheckTexture() {
        BufferedImage img = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(13.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Double check = new Path2D.Double();
        check.moveTo(20.0, 50.0);
        check.lineTo(40.0, 69.0);
        check.lineTo(76.0, 29.0);
        g.draw(check);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    public static void drawPencilIcon(float cx, float cy, float half, int argb) {
        if (pencilIconTex <= 0) {
            pencilIconTex = bakePencilTexture();
        }
        drawIconTex(pencilIconTex, cx, cy, half * 2.75f, argb);
    }

    public static void drawViewModeIcon(float cx, float cy, boolean compact, int argb) {
        int tex;
        if (compact) {
            if (compactIconTex <= 0) {
                compactIconTex = bakeSquaresTexture(3);
            }
            tex = compactIconTex;
        } else {
            if (gridIconTex <= 0) {
                gridIconTex = bakeSquaresTexture(2);
            }
            tex = gridIconTex;
        }
        drawIconTex(tex, cx, cy, 9.6f, argb);
    }

    private static int bakePencilTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.translate(s * 0.5, s * 0.5);
        g.rotate(Math.toRadians(-45.0));
        g.fillRoundRect(-28, -9, 44, 18, 4, 4);
        g.setColor(new Color(0, 0, 0, 0));
        g.setComposite(java.awt.AlphaComposite.Clear);
        g.fillRect(10, -10, 4, 20);
        g.setComposite(java.awt.AlphaComposite.SrcOver);
        g.setColor(Color.WHITE);
        g.fillRoundRect(15, -9, 13, 18, 6, 6);
        Path2D.Double tip = new Path2D.Double();
        tip.moveTo(-29, -9);
        tip.lineTo(-42, 0);
        tip.lineTo(-29, 9);
        tip.closePath();
        g.fill(tip);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeSquaresTexture(int grid) {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        int margin = 10;
        int gap = grid == 2 ? 12 : 9;
        int usable = s - margin * 2 - gap * (grid - 1);
        int cell = usable / grid;
        int totalUsed = cell * grid + gap * (grid - 1);
        int start = (s - totalUsed) / 2;
        int arc = grid == 2 ? 10 : 7;
        for (int r = 0; r < grid; r++) {
            for (int c = 0; c < grid; c++) {
                g.fillRoundRect(start + c * (cell + gap), start + r * (cell + gap), cell, cell, arc, arc);
            }
        }
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    public static void drawBackArrow(float cx, float cy, float half, int argb) {
        if (backArrowTex <= 0) {
            backArrowTex = bakeBackArrowTexture();
        }
        drawIconTex(backArrowTex, cx, cy, half * 2.55f, argb);
    }

    public static void drawChevron(float cx, float cy, float size, boolean right, int argb) {
        int tex;
        if (right) {
            if (chevronRightTex <= 0) {
                chevronRightTex = bakeChevronTexture(0);
            }
            tex = chevronRightTex;
        } else {
            if (chevronLeftTex <= 0) {
                chevronLeftTex = bakeChevronTexture(180);
            }
            tex = chevronLeftTex;
        }
        drawIconTex(tex, cx, cy, size * 2.35f, argb);
    }

    public static void drawChevronDown(float cx, float cy, float size, int argb) {
        if (chevronDownTex <= 0) {
            chevronDownTex = bakeChevronTexture(90);
        }
        drawIconTex(chevronDownTex, cx, cy, size * 2.35f, argb);
    }

    private static int bakeBackArrowTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(9.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(72, 48, 25, 48);
        Path2D.Double head = new Path2D.Double();
        head.moveTo(46, 26);
        head.lineTo(23, 48);
        head.lineTo(46, 70);
        g.draw(head);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeChevronTexture(double deg) {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.translate(48.0, 48.0);
        g.rotate(Math.toRadians(deg));
        g.setStroke(new BasicStroke(11.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Double p = new Path2D.Double();
        p.moveTo(-12.0, -24.0);
        p.lineTo(14.0, 0.0);
        p.lineTo(-12.0, 24.0);
        g.draw(p);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    public static void drawResetIcon(float cx, float cy, float radius, int argb) {
        if (resetIconTex <= 0) {
            resetIconTex = bakeResetTexture();
        }
        drawIconTex(resetIconTex, cx, cy, radius * 2.55f, argb);
    }

    private static void drawIconTex(int tex, float cx, float cy, float size, int argb) {
        if (tex <= 0) {
            return;
        }
        float half = size * 0.5f;
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        color(argb);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(cx - half, cy - half);
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex2f(cx - half, cy + half);
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex2f(cx + half, cy + half);
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex2f(cx + half, cy - half);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }

    private static Graphics2D createIconGraphics(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 0));
        g.fillRect(0, 0, img.getWidth(), img.getHeight());
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(Color.WHITE);
        return g;
    }

    private static int bakeGearTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        double cx = s * 0.5;
        double cy = s * 0.5;
        double outerR = 40.0;
        double bodyR = 29.0;
        double holeR = 12.5;
        Area gear = new Area(new Ellipse2D.Double(cx - bodyR, cy - bodyR, bodyR * 2.0, bodyR * 2.0));
        int teeth = 8;
        for (int i = 0; i < teeth; i++) {
            double ang = Math.toRadians(i * (360.0 / teeth));
            double cos = Math.cos(ang);
            double sin = Math.sin(ang);
            double px = -sin;
            double py = cos;
            double baseHalf = 7.4;
            double tipHalf = 5.4;
            Path2D.Double tooth = new Path2D.Double();
            tooth.moveTo(cx + cos * (bodyR - 4.0) - px * baseHalf, cy + sin * (bodyR - 4.0) - py * baseHalf);
            tooth.lineTo(cx + cos * outerR - px * tipHalf, cy + sin * outerR - py * tipHalf);
            tooth.lineTo(cx + cos * outerR + px * tipHalf, cy + sin * outerR + py * tipHalf);
            tooth.lineTo(cx + cos * (bodyR - 4.0) + px * baseHalf, cy + sin * (bodyR - 4.0) + py * baseHalf);
            tooth.closePath();
            gear.add(new Area(tooth));
        }
        gear.subtract(new Area(new Ellipse2D.Double(cx - holeR, cy - holeR, holeR * 2.0, holeR * 2.0)));
        g.fill(gear);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeStarTexture(boolean filled) {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        double cx = s * 0.5;
        double cy = s * 0.52;
        double outerR = 38.0;
        double innerR = 16.5;
        Path2D.Double star = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? outerR : innerR;
            double rad = Math.toRadians(-90.0 + i * 36.0);
            double x = cx + Math.cos(rad) * r;
            double y = cy + Math.sin(rad) * r;
            if (i == 0) {
                star.moveTo(x, y);
            } else {
                star.lineTo(x, y);
            }
        }
        star.closePath();
        if (filled) {
            g.fill(star);
            g.setStroke(new BasicStroke(4.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(star);
        } else {
            g.setStroke(new BasicStroke(6.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(star);
        }
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeResetTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        double cx = s * 0.5;
        double cy = s * 0.5;
        double r = 29.0;
        g.setStroke(new BasicStroke(8.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(cx - r, cy - r, r * 2.0, r * 2.0, 128.0, 277.0, Arc2D.OPEN));
        double tipRad = Math.toRadians(45.0);
        double nx = Math.cos(tipRad);
        double ny = -Math.sin(tipRad);
        double txDir = -Math.sin(tipRad);
        double tyDir = -Math.cos(tipRad);
        double px = cx + nx * r;
        double py = cy + ny * r;
        Path2D.Double head = new Path2D.Double();
        head.moveTo(px + txDir * 14.0, py + tyDir * 14.0);
        head.lineTo(px - txDir * 5.0 + nx * 12.0, py - tyDir * 5.0 + ny * 12.0);
        head.lineTo(px - txDir * 5.0 - nx * 12.0, py - tyDir * 5.0 - ny * 12.0);
        head.closePath();
        g.fill(head);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    public static void drawModuleBadgeIcon(float cx, float cy, float radius, int argb) {
        drawArc(cx, cy, radius * 0.78f, 1.4f, -150.0f, 300.0f, argb);
        drawRect(cx - 1.2f, cy - 1.2f, 2.4f, 2.4f, argb);
    }

    public static void drawModuleIcon(String moduleId, float cx, float cy, float size, int argb) {
        if ("1_7_visuals".equals(moduleId)) {
            if (icon17VisualsTex <= 0) {
                icon17VisualsTex = bake17VisualsTexture();
            }
            drawIconTex(icon17VisualsTex, cx, cy, size, argb);
            return;
        }
        if ("fps".equals(moduleId)) {
            if (iconFpsTex <= 0) {
                iconFpsTex = bakeFpsTexture();
            }
            drawIconTex(iconFpsTex, cx, cy, size, argb);
            return;
        }
        if ("cps".equals(moduleId)) {
            if (iconCpsTex <= 0) {
                iconCpsTex = bakeCpsTexture();
            }
            drawIconTex(iconCpsTex, cx, cy, size, argb);
            return;
        }
        if ("toggle_sneak_sprint".equals(moduleId)) {
            if (iconSprintTex <= 0) {
                iconSprintTex = bakeSprintTexture();
            }
            drawIconTex(iconSprintTex, cx, cy, size, argb);
            return;
        }
        if ("zoom".equals(moduleId)) {
            if (iconZoomTex <= 0) {
                iconZoomTex = bakeZoomTexture();
            }
            drawIconTex(iconZoomTex, cx, cy, size, argb);
            return;
        }
        if ("armor_status".equals(moduleId)) {
            if (iconArmorTex <= 0) {
                iconArmorTex = bakeArmorTexture();
            }
            drawIconTex(iconArmorTex, cx, cy, size, argb);
            return;
        }
        if ("key_strokes".equals(moduleId)) {
            if (iconKeyStrokesTex <= 0) {
                iconKeyStrokesTex = bakeKeyStrokesTexture();
            }
            drawIconTex(iconKeyStrokesTex, cx, cy, size, argb);
            return;
        }
        if ("coordinates".equals(moduleId)) {
            if (iconCoordsTex <= 0) {
                iconCoordsTex = bakeCoordsTexture();
            }
            drawIconTex(iconCoordsTex, cx, cy, size, argb);
            return;
        }
        if ("day_counter".equals(moduleId)) {
            if (iconDayCounterTex <= 0) {
                iconDayCounterTex = bakeDayCounterTexture();
            }
            drawIconTex(iconDayCounterTex, cx, cy, size, argb);
            return;
        }
        if ("crosshair".equals(moduleId)) {
            if (iconCrosshairTex <= 0) {
                iconCrosshairTex = bakeCrosshairTexture();
            }
            drawIconTex(iconCrosshairTex, cx, cy, size, argb);
            return;
        }
        if ("potion_effects".equals(moduleId)) {
            if (iconPotionTex <= 0) {
                iconPotionTex = bakePotionTexture();
            }
            drawIconTex(iconPotionTex, cx, cy, size, argb);
            return;
        }
        if ("direction_hud".equals(moduleId)) {
            if (iconDirectionTex <= 0) {
                iconDirectionTex = bakeDirectionTexture();
            }
            drawIconTex(iconDirectionTex, cx, cy, size, argb);
            return;
        }
        if ("hit_color".equals(moduleId)) {
            if (iconHitColorTex <= 0) {
                iconHitColorTex = bakeHitColorTexture();
            }
            drawIconTex(iconHitColorTex, cx, cy, size, argb);
            return;
        }
        if ("scoreboard".equals(moduleId)) {
            if (iconScoreboardTex <= 0) {
                iconScoreboardTex = bakeScoreboardTexture();
            }
            drawIconTex(iconScoreboardTex, cx, cy, size, argb);
            return;
        }
        if ("titles".equals(moduleId)) {
            if (iconTitlesTex <= 0) {
                iconTitlesTex = bakeTitlesTexture();
            }
            drawIconTex(iconTitlesTex, cx, cy, size, argb);
            return;
        }
        if ("waypoints".equals(moduleId)) {
            if (iconWaypointsTex <= 0) {
                iconWaypointsTex = bakeWaypointsTexture();
            }
            drawIconTex(iconWaypointsTex, cx, cy, size, argb);
            return;
        }
        if ("ping".equals(moduleId)) {
            if (iconPingTex <= 0) {
                iconPingTex = bakePingTexture();
            }
            drawIconTex(iconPingTex, cx, cy, size, argb);
            return;
        }
        if ("item_counter".equals(moduleId)) {
            if (iconItemCounterTex <= 0) {
                iconItemCounterTex = bakeItemCounterTexture();
            }
            drawIconTex(iconItemCounterTex, cx, cy, size, argb);
            return;
        }
        if ("potion_counter".equals(moduleId)) {
            if (iconPotionCounterTex <= 0) {
                iconPotionCounterTex = bakePotionCounterTexture();
            }
            drawIconTex(iconPotionCounterTex, cx, cy, size, argb);
            return;
        }
        if ("pack_organizer".equals(moduleId)) {
            if (iconPackOrganizerTex <= 0) {
                iconPackOrganizerTex = bakePackOrganizerTexture();
            }
            drawIconTex(iconPackOrganizerTex, cx, cy, size, argb);
            return;
        }
        if ("chat".equals(moduleId)) {
            if (iconChatTex <= 0) {
                iconChatTex = bakeChatTexture();
            }
            drawIconTex(iconChatTex, cx, cy, size, argb);
            return;
        }
        if ("tab_editor".equals(moduleId)) {
            if (iconTabEditorTex <= 0) {
                iconTabEditorTex = bakeTabEditorTexture();
            }
            drawIconTex(iconTabEditorTex, cx, cy, size, argb);
            return;
        }
        if ("nametags".equals(moduleId)) {
            if (iconNametagsTex <= 0) {
                iconNametagsTex = bakeNametagsTexture();
            }
            drawIconTex(iconNametagsTex, cx, cy, size, argb);
            return;
        }
        if ("particle_changer".equals(moduleId)) {
            if (iconParticleChangerTex <= 0) {
                iconParticleChangerTex = bakeParticleChangerTexture();
            }
            drawIconTex(iconParticleChangerTex, cx, cy, size, argb);
            return;
        }
        if ("nick_hider".equals(moduleId)) {
            if (iconNickHiderTex <= 0) {
                iconNickHiderTex = bakeNickHiderTexture();
            }
            drawIconTex(iconNickHiderTex, cx, cy, size, argb);
            return;
        }
        if ("clock".equals(moduleId)) {
            if (iconClockTex <= 0) {
                iconClockTex = bakeClockTexture();
            }
            drawIconTex(iconClockTex, cx, cy, size, argb);
            return;
        }
        if ("memory_usage".equals(moduleId)) {
            if (iconMemoryUsageTex <= 0) {
                iconMemoryUsageTex = bakeMemoryUsageTexture();
            }
            drawIconTex(iconMemoryUsageTex, cx, cy, size, argb);
            return;
        }
        if ("combo_counter".equals(moduleId)) {
            if (iconComboCounterTex <= 0) {
                iconComboCounterTex = bakeComboCounterTexture();
            }
            drawIconTex(iconComboCounterTex, cx, cy, size, argb);
            return;
        }
        if ("reach_display".equals(moduleId)) {
            if (iconReachDisplayTex <= 0) {
                iconReachDisplayTex = bakeReachDisplayTexture();
            }
            drawIconTex(iconReachDisplayTex, cx, cy, size, argb);
            return;
        }
        if ("time_changer".equals(moduleId)) {
            if (iconTimeChangerTex <= 0) {
                iconTimeChangerTex = bakeTimeChangerTexture();
            }
            drawIconTex(iconTimeChangerTex, cx, cy, size, argb);
            return;
        }
        if ("server_address".equals(moduleId)) {
            if (iconServerAddressTex <= 0) {
                iconServerAddressTex = bakeServerAddressTexture();
            }
            drawIconTex(iconServerAddressTex, cx, cy, size, argb);
            return;
        }
        if ("saturation".equals(moduleId)) {
            if (iconSaturationTex <= 0) {
                iconSaturationTex = bakeSaturationTexture();
            }
            drawIconTex(iconSaturationTex, cx, cy, size, argb);
            return;
        }
        if ("tnt_countdown".equals(moduleId)) {
            if (iconTntCountdownTex <= 0) {
                iconTntCountdownTex = bakeTntCountdownTexture();
            }
            drawIconTex(iconTntCountdownTex, cx, cy, size, argb);
            return;
        }
        if ("shiny_pots".equals(moduleId)) {
            if (iconShinyPotsTex <= 0) {
                iconShinyPotsTex = bakeShinyPotsTexture();
            }
            drawIconTex(iconShinyPotsTex, cx, cy, size, argb);
            return;
        }
        if ("block_outline".equals(moduleId)) {
            if (iconBlockOutlineTex <= 0) {
                iconBlockOutlineTex = bakeBlockOutlineTexture();
            }
            drawIconTex(iconBlockOutlineTex, cx, cy, size, argb);
            return;
        }
        if ("boss_bar".equals(moduleId)) {
            if (iconBossBarTex <= 0) {
                iconBossBarTex = bakeBossBarTexture();
            }
            drawIconTex(iconBossBarTex, cx, cy, size, argb);
            return;
        }
        if ("freelook".equals(moduleId)) {
            if (iconFreelookTex <= 0) {
                iconFreelookTex = bakeFreelookTexture();
            }
            drawIconTex(iconFreelookTex, cx, cy, size, argb);
            return;
        }
        if ("menu_blur".equals(moduleId)) {
            if (iconMenuBlurTex <= 0) {
                iconMenuBlurTex = bakeMenuBlurTexture();
            }
            drawIconTex(iconMenuBlurTex, cx, cy, size, argb);
            return;
        }
        if ("hitbox".equals(moduleId)) {
            if (iconHitboxTex <= 0) {
                iconHitboxTex = bakeHitboxTexture();
            }
            drawIconTex(iconHitboxTex, cx, cy, size, argb);
            return;
        }
        if ("lighting".equals(moduleId)) {
            if (iconFullbrightTex <= 0) {
                iconFullbrightTex = bakeFullbrightTexture();
            }
            drawIconTex(iconFullbrightTex, cx, cy, size, argb);
            return;
        }
        if ("weather_changer".equals(moduleId)) {
            if (iconWeatherChangerTex <= 0) {
                iconWeatherChangerTex = bakeWeatherChangerTexture();
            }
            drawIconTex(iconWeatherChangerTex, cx, cy, size, argb);
            return;
        }
        if ("chunk_borders".equals(moduleId)) {
            if (iconChunkBordersTex <= 0) {
                iconChunkBordersTex = bakeChunkBordersTexture();
            }
            drawIconTex(iconChunkBordersTex, cx, cy, size, argb);
            return;
        }
        if ("hurt_cam".equals(moduleId)) {
            if (iconHurtCamTex <= 0) {
                iconHurtCamTex = bakeHurtCamTexture();
            }
            drawIconTex(iconHurtCamTex, cx, cy, size, argb);
            return;
        }
        if ("damage_tint".equals(moduleId)) {
            if (iconDamageTintTex <= 0) {
                iconDamageTintTex = bakeDamageTintTexture();
            }
            drawIconTex(iconDamageTintTex, cx, cy, size, argb);
            return;
        }
        if ("overlay".equals(moduleId)) {
            if (iconOverlayTex <= 0) {
                iconOverlayTex = bakeOverlayTexture();
            }
            drawIconTex(iconOverlayTex, cx, cy, size, argb);
            return;
        }
        if ("action_bar".equals(moduleId)) {
            if (iconActionBarTex <= 0) {
                iconActionBarTex = bakeActionBarTexture();
            }
            drawIconTex(iconActionBarTex, cx, cy, size, argb);
            return;
        }
        if ("f3_display".equals(moduleId)) {
            if (iconF3DisplayTex <= 0) {
                iconF3DisplayTex = bakeF3DisplayTexture();
            }
            drawIconTex(iconF3DisplayTex, cx, cy, size, argb);
            return;
        }
        drawModuleBadgeIcon(cx, cy, size * 0.42f, argb);
    }

    private static int bakePotionTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(37, 14, 22, 10, 4, 4);
        Path2D.Double flask = new Path2D.Double();
        flask.moveTo(41, 24);
        flask.lineTo(41, 40);
        flask.lineTo(22, 70);
        flask.quadTo(18, 80, 29, 80);
        flask.lineTo(67, 80);
        flask.quadTo(78, 80, 74, 70);
        flask.lineTo(55, 40);
        flask.lineTo(55, 24);
        g.draw(flask);
        Path2D.Double liq = new Path2D.Double();
        liq.moveTo(30, 58);
        liq.lineTo(66, 58);
        liq.lineTo(73, 72);
        liq.quadTo(75, 78, 67, 78);
        liq.lineTo(29, 78);
        liq.quadTo(21, 78, 23, 72);
        liq.closePath();
        g.fill(liq);
        g.fill(new Ellipse2D.Double(46, 36, 8, 8));
        g.fill(new Ellipse2D.Double(37, 46, 6, 6));
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeDirectionTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(14, 14, 68, 68));
        Path2D.Double n = new Path2D.Double();
        n.moveTo(48, 24);
        n.lineTo(57, 48);
        n.lineTo(39, 48);
        n.closePath();
        g.fill(n);
        Path2D.Double so = new Path2D.Double();
        so.moveTo(48, 72);
        so.lineTo(57, 48);
        so.lineTo(39, 48);
        so.closePath();
        g.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(so);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeHitColorTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        Path2D.Double star = new Path2D.Double();
        int spikes = 8;
        for (int i = 0; i < spikes * 2; i++) {
            double ang = i * Math.PI / spikes - Math.PI * 0.5;
            double rad = (i % 2 == 0) ? 36.0 : 17.0;
            double px = 48.0 + Math.cos(ang) * rad;
            double py = 48.0 + Math.sin(ang) * rad;
            if (i == 0) star.moveTo(px, py);
            else star.lineTo(px, py);
        }
        star.closePath();
        g.fill(star);
        g.setComposite(java.awt.AlphaComposite.Clear);
        g.fill(new Ellipse2D.Double(39, 39, 18, 18));
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeScoreboardTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(16, 16, 64, 64, 10, 10);
        g.fillRoundRect(26, 28, 44, 7, 3, 3);
        g.fillRoundRect(26, 44, 28, 6, 3, 3);
        g.fillRoundRect(62, 44, 8, 6, 2, 2);
        g.fillRoundRect(26, 58, 22, 6, 3, 3);
        g.fillRoundRect(62, 58, 8, 6, 2, 2);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeTitlesTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.fillRoundRect(18, 22, 60, 12, 5, 5);
        g.fillRoundRect(42, 22, 12, 54, 5, 5);
        g.fillRoundRect(26, 70, 44, 7, 3, 3);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeWaypointsTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        Path2D.Double pin = new Path2D.Double();
        pin.moveTo(48.0, 82.0);
        pin.curveTo(26.0, 58.0, 22.0, 44.0, 22.0, 36.0);
        pin.curveTo(22.0, 21.0, 33.5, 11.0, 48.0, 11.0);
        pin.curveTo(62.5, 11.0, 74.0, 21.0, 74.0, 36.0);
        pin.curveTo(74.0, 44.0, 70.0, 58.0, 48.0, 82.0);
        pin.closePath();
        g.fill(pin);
        g.setComposite(java.awt.AlphaComposite.Clear);
        g.fill(new Ellipse2D.Double(37.0, 25.0, 22.0, 22.0));
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakePingTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.fillRoundRect(14, 62, 11, 18, 4, 4);
        g.fillRoundRect(30, 50, 11, 30, 4, 4);
        g.fillRoundRect(46, 38, 11, 42, 4, 4);
        g.fillRoundRect(62, 26, 11, 54, 4, 4);
        g.fillRoundRect(78, 14, 10, 66, 4, 4);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeItemCounterTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(16, 20, 44, 44, 8, 8);
        g.fillRoundRect(26, 30, 24, 24, 4, 4);
        g.setColor(new Color(255, 255, 255, 255));
        g.fillOval(50, 46, 32, 32);
        g.setComposite(java.awt.AlphaComposite.Clear);
        g.setStroke(new BasicStroke(5.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(66, 54, 66, 70);
        g.drawLine(58, 62, 74, 62);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakePotionCounterTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(28, 14, 20, 9, 4, 4);
        Path2D.Double flask = new Path2D.Double();
        flask.moveTo(31, 23);
        flask.lineTo(31, 38);
        flask.lineTo(16, 66);
        flask.quadTo(12, 76, 22, 76);
        flask.lineTo(54, 76);
        flask.quadTo(64, 76, 60, 66);
        flask.lineTo(45, 38);
        flask.lineTo(45, 23);
        g.draw(flask);
        g.fillOval(50, 48, 32, 32);
        g.setComposite(java.awt.AlphaComposite.Clear);
        g.setStroke(new BasicStroke(5.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(66, 56, 66, 72);
        g.drawLine(58, 64, 74, 64);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakePackOrganizerTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        Path2D.Double folder = new Path2D.Double();
        folder.moveTo(14, 28);
        folder.lineTo(14, 72);
        folder.quadTo(14, 78, 20, 78);
        folder.lineTo(76, 78);
        folder.quadTo(82, 78, 82, 72);
        folder.lineTo(82, 34);
        folder.quadTo(82, 28, 76, 28);
        folder.lineTo(48, 28);
        folder.lineTo(41, 18);
        folder.lineTo(20, 18);
        folder.quadTo(14, 18, 14, 24);
        folder.closePath();
        g.fill(folder);
        g.setComposite(java.awt.AlphaComposite.Clear);
        g.fillRoundRect(24, 42, 48, 6, 3, 3);
        g.fillRoundRect(24, 56, 34, 6, 3, 3);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeChatTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        Path2D.Double bubble = new Path2D.Double();
        bubble.moveTo(22, 18);
        bubble.lineTo(74, 18);
        bubble.quadTo(84, 18, 84, 28);
        bubble.lineTo(84, 58);
        bubble.quadTo(84, 68, 74, 68);
        bubble.lineTo(40, 68);
        bubble.lineTo(22, 82);
        bubble.lineTo(24, 68);
        bubble.lineTo(22, 68);
        bubble.quadTo(12, 68, 12, 58);
        bubble.lineTo(12, 28);
        bubble.quadTo(12, 18, 22, 18);
        bubble.closePath();
        g.fill(bubble);
        g.setComposite(java.awt.AlphaComposite.Clear);
        g.fillOval(26, 38, 10, 10);
        g.fillOval(43, 38, 10, 10);
        g.fillOval(60, 38, 10, 10);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeTabEditorTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(12, 16, 72, 64, 10, 10);
        g.fillRoundRect(22, 28, 22, 8, 3, 3);
        g.fillRoundRect(52, 28, 22, 8, 3, 3);
        g.fillRoundRect(22, 44, 22, 8, 3, 3);
        g.fillRoundRect(52, 44, 22, 8, 3, 3);
        g.fillRoundRect(22, 60, 22, 8, 3, 3);
        g.fillRoundRect(52, 60, 22, 8, 3, 3);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeNametagsTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(10, 28, 76, 40, 10, 10);
        g.fillRoundRect(22, 43, 52, 10, 5, 5);
        g.fillRoundRect(34, 14, 28, 8, 4, 4);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeParticleChangerTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.fillOval(18, 18, 16, 16);
        g.fillOval(62, 22, 12, 12);
        g.fillOval(26, 62, 14, 14);
        g.fillOval(58, 56, 20, 20);
        Path2D.Double star = new Path2D.Double();
        double cx = 48.0, cy = 44.0, r1 = 16.0, r2 = 5.5;
        for (int i = 0; i < 8; i++) {
            double r = (i % 2 == 0) ? r1 : r2;
            double a = Math.toRadians(i * 45.0 - 90.0);
            if (i == 0) star.moveTo(cx + Math.cos(a) * r, cy + Math.sin(a) * r);
            else star.lineTo(cx + Math.cos(a) * r, cy + Math.sin(a) * r);
        }
        star.closePath();
        g.fill(star);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeNickHiderTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(6.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawOval(16, 28, 64, 40);
        g.fillOval(40, 40, 16, 16);
        g.drawLine(20, 74, 76, 22);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeClockTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(6.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawOval(14, 14, 68, 68);
        g.drawLine(48, 48, 48, 28);
        g.drawLine(48, 48, 64, 56);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeMemoryUsageTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(16, 24, 64, 42, 8, 8);
        g.fillRoundRect(26, 34, 12, 22, 3, 3);
        g.fillRoundRect(42, 34, 12, 22, 3, 3);
        g.fillRoundRect(58, 34, 12, 22, 3, 3);
        for (int i = 0; i < 4; i++) {
            g.fillRect(24 + i * 14, 68, 6, 12);
        }
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeComboCounterTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(6.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(22, 74, 74, 22);
        g.drawLine(74, 22, 58, 22);
        g.drawLine(74, 22, 74, 38);
        g.drawLine(22, 22, 74, 74);
        g.fillOval(40, 40, 16, 16);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeReachDisplayTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(6.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(16, 48, 80, 48);
        g.drawLine(16, 48, 30, 34);
        g.drawLine(16, 48, 30, 62);
        g.drawLine(80, 48, 66, 34);
        g.drawLine(80, 48, 66, 62);
        g.drawLine(16, 26, 16, 70);
        g.drawLine(80, 26, 80, 70);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeTimeChangerTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.fillOval(32, 32, 32, 32);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4.0;
            int x1 = (int) Math.round(48.0 + Math.cos(a) * 24.0);
            int y1 = (int) Math.round(48.0 + Math.sin(a) * 24.0);
            int x2 = (int) Math.round(48.0 + Math.cos(a) * 34.0);
            int y2 = (int) Math.round(48.0 + Math.sin(a) * 34.0);
            g.drawLine(x1, y1, x2, y2);
        }
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeServerAddressTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawOval(14, 14, 68, 68);
        g.drawOval(32, 14, 32, 68);
        g.drawLine(16, 38, 80, 38);
        g.drawLine(16, 58, 80, 58);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeSaturationTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(6.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.fillOval(18, 18, 38, 38);
        g.drawLine(46, 46, 70, 70);
        g.fillOval(64, 60, 14, 14);
        g.fillOval(58, 66, 14, 14);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeTntCountdownTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(18, 28, 60, 52, 6, 6);
        g.fillRect(18, 46, 60, 16);
        g.drawLine(48, 28, 56, 14);
        g.fillOval(52, 10, 12, 12);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeShinyPotsTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(34, 12, 22, 10, 4, 4);
        Path2D.Double flask = new Path2D.Double();
        flask.moveTo(39, 22);
        flask.lineTo(39, 36);
        flask.quadTo(18, 46, 18, 64);
        flask.quadTo(18, 84, 45, 84);
        flask.quadTo(72, 84, 72, 64);
        flask.quadTo(72, 46, 51, 36);
        flask.lineTo(51, 22);
        g.draw(flask);
        Path2D.Double liq = new Path2D.Double();
        liq.moveTo(27, 60);
        liq.quadTo(27, 76, 45, 76);
        liq.quadTo(63, 76, 63, 60);
        liq.closePath();
        g.fill(liq);
        drawFourPointStar(g, 76, 22, 11.0, 3.2);
        drawFourPointStar(g, 20, 28, 7.5, 2.2);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static void drawFourPointStar(Graphics2D g, double cx, double cy, double outer, double inner) {
        Path2D.Double p = new Path2D.Double();
        for (int i = 0; i < 8; i++) {
            double r = (i % 2 == 0) ? outer : inner;
            double a = Math.toRadians(i * 45.0 - 90.0);
            if (i == 0) p.moveTo(cx + Math.cos(a) * r, cy + Math.sin(a) * r);
            else p.lineTo(cx + Math.cos(a) * r, cy + Math.sin(a) * r);
        }
        p.closePath();
        g.fill(p);
    }

    private static int bakeBlockOutlineTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(6.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(18, 18, 60, 60, 8, 8);
        g.drawLine(32, 32, 64, 32);
        g.drawLine(32, 64, 64, 64);
        g.drawLine(32, 32, 32, 64);
        g.drawLine(64, 32, 64, 64);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeBossBarTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(10, 42, 76, 18, 8, 8);
        g.fillRoundRect(14, 46, 52, 10, 5, 5);
        g.fillRoundRect(30, 26, 36, 8, 4, 4);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeFreelookTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        double cx = 48.0, cy = 48.0, r = 34.0;
        g.setStroke(new BasicStroke(5.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(cx - r, cy - r, r * 2.0, r * 2.0, 62, 260, Arc2D.OPEN));
        drawArrowHead(g, cx, cy, r, Math.toRadians(62), 1.0);
        Path2D.Double eye = new Path2D.Double();
        eye.moveTo(cx - 19.0, cy);
        eye.quadTo(cx, cy - 15.0, cx + 19.0, cy);
        eye.quadTo(cx, cy + 15.0, cx - 19.0, cy);
        eye.closePath();
        g.draw(eye);
        g.fillOval((int) (cx - 6.5), (int) (cy - 6.5), 13, 13);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeMenuBlurTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(16, 18, 64, 60, 10, 10);
        g.setColor(new Color(255, 255, 255, 160));
        g.fillRoundRect(26, 30, 44, 10, 4, 4);
        g.setColor(new Color(255, 255, 255, 100));
        g.fillRoundRect(26, 46, 44, 10, 4, 4);
        g.setColor(new Color(255, 255, 255, 55));
        g.fillRoundRect(26, 62, 44, 10, 4, 4);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeHitboxTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRect(18, 28, 44, 44);
        g.drawRect(34, 14, 44, 44);
        g.drawLine(18, 28, 34, 14);
        g.drawLine(62, 28, 78, 14);
        g.drawLine(18, 72, 34, 58);
        g.drawLine(62, 72, 78, 58);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeFullbrightTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.fillOval(30, 30, 36, 36);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4.0;
            int x1 = (int) Math.round(48 + Math.cos(a) * 26);
            int y1 = (int) Math.round(48 + Math.sin(a) * 26);
            int x2 = (int) Math.round(48 + Math.cos(a) * 37);
            int y2 = (int) Math.round(48 + Math.sin(a) * 37);
            g.drawLine(x1, y1, x2, y2);
        }
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeWeatherChangerTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.fillOval(22, 30, 28, 28);
        g.fillOval(38, 20, 32, 32);
        g.fillRoundRect(20, 42, 54, 18, 9, 9);
        g.drawLine(32, 68, 26, 80);
        g.drawLine(48, 68, 42, 80);
        g.drawLine(64, 68, 58, 80);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeChunkBordersTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRect(18, 18, 60, 60);
        g.drawLine(38, 18, 38, 78);
        g.drawLine(58, 18, 58, 78);
        g.drawLine(18, 38, 78, 38);
        g.drawLine(18, 58, 78, 58);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeHurtCamTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(20, 28, 56, 42, 10, 10);
        g.drawOval(36, 37, 24, 24);
        g.drawLine(12, 34, 16, 48);
        g.drawLine(84, 34, 80, 48);
        g.drawLine(36, 16, 48, 22);
        g.drawLine(60, 16, 48, 22);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeDamageTintTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(16, 20, 64, 56, 10, 10);
        g.setColor(new Color(255, 255, 255, 95));
        g.setStroke(new BasicStroke(10.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(22, 26, 52, 44, 6, 6);
        g.setColor(Color.WHITE);
        Path2D.Double heart = new Path2D.Double();
        heart.moveTo(48, 61);
        heart.curveTo(33, 50, 32, 36, 41, 36);
        heart.curveTo(45, 36, 48, 40, 48, 42);
        heart.curveTo(48, 40, 51, 36, 55, 36);
        heart.curveTo(64, 36, 63, 50, 48, 61);
        heart.closePath();
        g.fill(heart);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeOverlayTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(16, 18, 46, 42, 8, 8);
        g.setColor(new Color(255, 255, 255, 165));
        g.fillRoundRect(34, 36, 46, 42, 8, 8);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeActionBarTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(14, 52, 68, 22, 8, 8);
        g.fillRoundRect(24, 30, 48, 12, 6, 6);
        g.fillRect(22, 60, 12, 6);
        g.fillRect(42, 60, 12, 6);
        g.fillRect(62, 60, 12, 6);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeF3DisplayTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(14, 18, 68, 60, 8, 8);
        g.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 34));
        java.awt.FontMetrics fm = g.getFontMetrics();
        String txt = "F3";
        int tx = (s - fm.stringWidth(txt)) / 2;
        int ty = (s + fm.getAscent() - fm.getDescent()) / 2 + 1;
        g.drawString(txt, tx, ty);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bake17VisualsTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        double cx = s * 0.5;
        double cy = s * 0.5;
        double r = 34.0;
        g.setStroke(new BasicStroke(6.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(cx - r, cy - r, r * 2.0, r * 2.0, 18.0, 144.0, Arc2D.OPEN));
        g.draw(new Arc2D.Double(cx - r, cy - r, r * 2.0, r * 2.0, 198.0, 144.0, Arc2D.OPEN));
        drawArrowHead(g, cx, cy, r, Math.toRadians(18.0), 1.0);
        drawArrowHead(g, cx, cy, r, Math.toRadians(198.0), 1.0);
        Path2D.Double eye = new Path2D.Double();
        eye.moveTo(cx - 21.0, cy);
        eye.quadTo(cx, cy - 17.5, cx + 21.0, cy);
        eye.quadTo(cx, cy + 17.5, cx - 21.0, cy);
        eye.closePath();
        g.fill(eye);
        g.setComposite(java.awt.AlphaComposite.Clear);
        g.fill(new Ellipse2D.Double(cx - 8.5, cy - 8.5, 17.0, 17.0));
        g.setComposite(java.awt.AlphaComposite.SrcOver);
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(cx - 4.0, cy - 4.0, 8.0, 8.0));
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static void drawArrowHead(Graphics2D g, double cx, double cy, double r, double angRad, double dirSign) {
        double nx = Math.cos(angRad);
        double ny = -Math.sin(angRad);
        double tx = Math.sin(angRad) * dirSign;
        double ty = Math.cos(angRad) * dirSign;
        double px = cx + nx * r;
        double py = cy + ny * r;
        Path2D.Double tri = new Path2D.Double();
        tri.moveTo(px + tx * 11.0, py + ty * 11.0);
        tri.lineTo(px - tx * 5.0 + nx * 9.5, py - ty * 5.0 + ny * 9.5);
        tri.lineTo(px - tx * 5.0 - nx * 9.5, py - ty * 5.0 - ny * 9.5);
        tri.closePath();
        g.fill(tri);
    }

    private static int bakeFpsTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        double cx = s * 0.5;
        double cy = s * 0.62;
        double outerR = 39.0;
        double innerR = 20.0;
        Area arc = new Area(new Arc2D.Double(cx - outerR, cy - outerR, outerR * 2.0, outerR * 2.0, 0.0, 180.0, Arc2D.PIE));
        arc.subtract(new Area(new Ellipse2D.Double(cx - innerR, cy - innerR, innerR * 2.0, innerR * 2.0)));
        g.fill(arc);
        g.setComposite(java.awt.AlphaComposite.Clear);
        g.setStroke(new BasicStroke(4.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        double[] ticks = {35.0, 68.0, 102.0, 140.0};
        for (double deg : ticks) {
            double rad = Math.toRadians(deg);
            double x1 = cx + Math.cos(rad) * (innerR - 2.0);
            double y1 = cy - Math.sin(rad) * (innerR - 2.0);
            double x2 = cx + Math.cos(rad) * (outerR + 2.0);
            double y2 = cy - Math.sin(rad) * (outerR + 2.0);
            g.drawLine((int) Math.round(x1), (int) Math.round(y1), (int) Math.round(x2), (int) Math.round(y2));
        }
        g.setComposite(java.awt.AlphaComposite.SrcOver);
        g.setColor(Color.WHITE);
        double nRad = Math.toRadians(52.0);
        Path2D.Double needle = new Path2D.Double();
        double nx = Math.cos(nRad);
        double ny = -Math.sin(nRad);
        double px = -ny;
        double py = nx;
        needle.moveTo(cx + nx * 31.0, cy + ny * 31.0);
        needle.lineTo(cx + px * 5.8, cy + py * 5.8);
        needle.lineTo(cx - nx * 4.0, cy - ny * 4.0);
        needle.lineTo(cx - px * 5.8, cy - py * 5.8);
        needle.closePath();
        g.fill(needle);
        g.fill(new Ellipse2D.Double(cx - 7.0, cy - 7.0, 14.0, 14.0));
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeCpsTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.translate(s * 0.48, s * 0.56);
        g.rotate(Math.toRadians(28.0));
        g.fillRoundRect(-21, -29, 42, 62, 40, 40);
        g.setComposite(java.awt.AlphaComposite.Clear);
        g.setStroke(new BasicStroke(3.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(-21, -5, 21, -5);
        g.drawLine(0, -29, 0, -5);
        g.fillRoundRect(-3, -22, 6, 12, 4, 4);
        g.setComposite(java.awt.AlphaComposite.SrcOver);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(4.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Double cord = new Path2D.Double();
        cord.moveTo(0, -29);
        cord.curveTo(0, -40, 14, -38, 16, -48);
        g.draw(cord);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeSprintTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(6.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(10, 34, 28, 34);
        g.drawLine(6, 49, 25, 49);
        g.drawLine(12, 64, 28, 64);
        g.fill(new Ellipse2D.Double(62, 14, 15, 15));
        g.setStroke(new BasicStroke(8.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Double spine = new Path2D.Double();
        spine.moveTo(58, 33);
        spine.lineTo(48, 53);
        g.draw(spine);
        Path2D.Double arms = new Path2D.Double();
        arms.moveTo(39, 44);
        arms.lineTo(50, 32);
        arms.lineTo(64, 38);
        arms.lineTo(79, 34);
        g.draw(arms);
        Path2D.Double frontLeg = new Path2D.Double();
        frontLeg.moveTo(49, 53);
        frontLeg.lineTo(67, 62);
        frontLeg.lineTo(64, 81);
        g.draw(frontLeg);
        Path2D.Double backLeg = new Path2D.Double();
        backLeg.moveTo(48, 53);
        backLeg.lineTo(39, 69);
        backLeg.lineTo(27, 79);
        g.draw(backLeg);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeZoomTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(9.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(18, 16, 44, 44));
        g.setStroke(new BasicStroke(11.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(58, 56, 78, 76);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeArmorTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        Path2D.Double sh = new Path2D.Double();
        sh.moveTo(48, 12);
        sh.lineTo(80, 24);
        sh.lineTo(76, 52);
        sh.quadTo(72, 74, 48, 86);
        sh.quadTo(24, 74, 20, 52);
        sh.lineTo(16, 24);
        sh.closePath();
        g.setStroke(new BasicStroke(7.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(sh);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeKeyStrokesTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawRoundRect(36, 20, 24, 24, 5, 5);
        g.drawRoundRect(10, 52, 24, 24, 5, 5);
        g.drawRoundRect(36, 52, 24, 24, 5, 5);
        g.drawRoundRect(62, 52, 24, 24, 5, 5);
        g.fillRoundRect(42, 26, 12, 12, 3, 3);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeCoordsTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(6.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(48, 52, 48, 16);
        g.drawLine(48, 16, 39, 27);
        g.drawLine(48, 16, 57, 27);
        g.drawLine(48, 52, 20, 72);
        g.drawLine(20, 72, 23, 59);
        g.drawLine(20, 72, 33, 73);
        g.drawLine(48, 52, 76, 72);
        g.drawLine(76, 72, 73, 59);
        g.drawLine(76, 72, 63, 73);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeDayCounterTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(6.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(14, 64, 82, 64);
        g.draw(new Arc2D.Double(28, 44, 40, 40, 0.0, 180.0, Arc2D.OPEN));
        g.drawLine(48, 18, 48, 30);
        g.drawLine(26, 28, 34, 36);
        g.drawLine(70, 28, 62, 36);
        g.drawLine(16, 46, 25, 48);
        g.drawLine(80, 46, 71, 48);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    private static int bakeCrosshairTexture() {
        int s = 96;
        BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(7.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(22, 22, 52, 52));
        g.drawLine(48, 10, 48, 28);
        g.drawLine(48, 68, 48, 86);
        g.drawLine(10, 48, 28, 48);
        g.drawLine(68, 48, 86, 48);
        g.fill(new Ellipse2D.Double(44, 44, 8, 8));
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    public static void enableScissor(float x, float y, float w, float h, int scaledW, int scaledH, int displayW, int displayH) {
        enableScissorF(x, y, w, h, scaledW, scaledH, displayW, displayH);
    }

    public static void enableScissorF(float x, float y, float w, float h, float scaledW, float scaledH, int displayW, int displayH) {
        if (scaledW <= 0.0f || scaledH <= 0.0f || displayW <= 0 || displayH <= 0) {
            return;
        }
        float sx = displayW / scaledW;
        float sy = displayH / scaledH;
        int glX = Math.max(0, Math.round(x * sx));
        int glW = Math.max(0, Math.round(w * sx));
        int glH = Math.max(0, Math.round(h * sy));
        int glY = Math.max(0, displayH - Math.round((y + h) * sy));
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(glX, glY, glW, glH);
    }

    public static void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    public static void drawGlobeIcon(float cx, float cy, float size, int argb) {
        if (globeIconTex <= 0) {
            globeIconTex = bakeGlobeTexture();
        }
        drawIconTex(globeIconTex, cx, cy, size, argb);
    }

    private static int bakeGlobeTexture() {
        BufferedImage img = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = createIconGraphics(img);
        g.setStroke(new BasicStroke(7.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(10.0, 10.0, 76.0, 76.0));
        g.draw(new Ellipse2D.Double(31.0, 10.0, 34.0, 76.0));
        g.drawLine(10, 48, 86, 48);
        g.dispose();
        return uploadRgbaImage(img, true);
    }

    public static void drawLogo(float cx, float cy, float size, int tintArgb) {
        int tex = getLogoTexture();
        if (tex <= 0) {
            return;
        }
        float half = size * 0.5f;
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        color(tintArgb);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(cx - half, cy - half);
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex2f(cx - half, cy + half);
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex2f(cx + half, cy + half);
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex2f(cx + half, cy - half);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }

    public static boolean drawAvatar(float x, float y, float size) {
        int tex = getAvatarTexture();
        if (tex <= 0) {
            return false;
        }
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex2f(x, y + size);
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex2f(x + size, y + size);
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex2f(x + size, y);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        return true;
    }

    private static int getLogoTexture() {
        if (logoAttempted) {
            return logoTextureId;
        }
        logoAttempted = true;
        try (InputStream in = ComGL.class.getResourceAsStream("/assets/com/logo.png")) {
            if (in == null) {
                return -1;
            }
            BufferedImage img = ImageIO.read(in);
            if (img == null) {
                return -1;
            }
            logoTextureId = uploadRgbaImage(img, true);
        } catch (Throwable ignored) {
            logoTextureId = -1;
        }
        return logoTextureId;
    }

    private static int getAvatarTexture() {
        if (avatarAttempted) {
            return avatarTextureId;
        }
        avatarAttempted = true;
        String path = System.getProperty("com.avatar.path");
        if (path == null || path.trim().isEmpty()) {
            return -1;
        }
        File file = new File(path);
        if (!file.isFile() || file.length() != 256L) {
            return -1;
        }
        byte[] bgra = new byte[256];
        try (FileInputStream in = new FileInputStream(file)) {
            int offset = 0;
            while (offset < bgra.length) {
                int read = in.read(bgra, offset, bgra.length - offset);
                if (read < 0) {
                    return -1;
                }
                offset += read;
            }
            ByteBuffer rgba = BufferUtils.createByteBuffer(256);
            for (int i = 0; i < 256; i += 4) {
                rgba.put(bgra[i + 2]);
                rgba.put(bgra[i + 1]);
                rgba.put(bgra[i]);
                rgba.put(bgra[i + 3]);
            }
            rgba.flip();
            int tex = GL11.glGenTextures();
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GL11.glPushClientAttrib(GL11.GL_CLIENT_PIXEL_STORE_BIT);
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, 8, 8, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, rgba);
            GL11.glPopClientAttrib();
            avatarTextureId = tex;
        } catch (Throwable ignored) {
            avatarTextureId = -1;
        }
        return avatarTextureId;
    }

    static int uploadRgbaImage(BufferedImage img, boolean linear) {
        int w = img.getWidth();
        int h = img.getHeight();
        int[] pixels = new int[w * h];
        img.getRGB(0, 0, w, h, pixels, 0, w);
        int tex = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tex);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, linear ? GL11.GL_LINEAR : GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glPushClientAttrib(GL11.GL_CLIENT_PIXEL_STORE_BIT);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        if (linear && w >= 16 && h >= 16) {
            int lastLevel = 0;
            int cw = w;
            int ch = h;
            int[] cur = pixels;
            for (int level = 0; level <= 4 && cw >= 1 && ch >= 1; level++) {
                ByteBuffer buf = BufferUtils.createByteBuffer(cw * ch * 4);
                for (int i = 0; i < cur.length; i++) {
                    int p = cur[i];
                    buf.put((byte) ((p >>> 16) & 0xFF));
                    buf.put((byte) ((p >>> 8) & 0xFF));
                    buf.put((byte) (p & 0xFF));
                    buf.put((byte) ((p >>> 24) & 0xFF));
                }
                buf.flip();
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D, level, GL11.GL_RGBA, cw, ch, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
                lastLevel = level;
                if (cw == 1 && ch == 1) {
                    break;
                }
                int nw = Math.max(1, cw >>> 1);
                int nh = Math.max(1, ch >>> 1);
                cur = downsampleRgba(cur, cw, ch, nw, nh);
                cw = nw;
                ch = nh;
            }
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_BASE_LEVEL, 0);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, lastLevel);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
        } else {
            ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
            for (int i = 0; i < pixels.length; i++) {
                int p = pixels[i];
                buf.put((byte) ((p >>> 16) & 0xFF));
                buf.put((byte) ((p >>> 8) & 0xFF));
                buf.put((byte) (p & 0xFF));
                buf.put((byte) ((p >>> 24) & 0xFF));
            }
            buf.flip();
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, linear ? GL11.GL_LINEAR : GL11.GL_NEAREST);
        }
        GL11.glPopClientAttrib();
        return tex;
    }

    static void drawImage(int tex, float x, float y, float w, float h) {
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        ClientAssets.drawTexture(tex, x, y, w, h, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
    }

    static void drawVerticalGradient(float x, float y, float w, float h, int top, int bottom) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glBegin(GL11.GL_QUADS);
        color(top);
        GL11.glVertex2f(x, y);
        color(bottom);
        GL11.glVertex2f(x, y + h);
        GL11.glVertex2f(x + w, y + h);
        color(top);
        GL11.glVertex2f(x + w, y);
        GL11.glEnd();
    }

    private static int[] downsampleRgba(int[] src, int sw, int sh, int dw, int dh) {
        int[] dst = new int[dw * dh];
        for (int y = 0; y < dh; y++) {
            int sy0 = Math.min(sh - 1, y * 2);
            int sy1 = Math.min(sh - 1, sy0 + 1);
            for (int x = 0; x < dw; x++) {
                int sx0 = Math.min(sw - 1, x * 2);
                int sx1 = Math.min(sw - 1, sx0 + 1);
                int p0 = src[sy0 * sw + sx0];
                int p1 = src[sy0 * sw + sx1];
                int p2 = src[sy1 * sw + sx0];
                int p3 = src[sy1 * sw + sx1];
                int a0 = (p0 >>> 24) & 0xFF;
                int a1 = (p1 >>> 24) & 0xFF;
                int a2 = (p2 >>> 24) & 0xFF;
                int a3 = (p3 >>> 24) & 0xFF;
                int aSum = a0 + a1 + a2 + a3;
                int aOut = (aSum + 2) >>> 2;
                int rOut = 0;
                int gOut = 0;
                int bOut = 0;
                if (aSum > 0) {
                    rOut = ((((p0 >>> 16) & 0xFF) * a0) + (((p1 >>> 16) & 0xFF) * a1) + (((p2 >>> 16) & 0xFF) * a2) + (((p3 >>> 16) & 0xFF) * a3) + (aSum >>> 1)) / aSum;
                    gOut = ((((p0 >>> 8) & 0xFF) * a0) + (((p1 >>> 8) & 0xFF) * a1) + (((p2 >>> 8) & 0xFF) * a2) + (((p3 >>> 8) & 0xFF) * a3) + (aSum >>> 1)) / aSum;
                    bOut = (((p0 & 0xFF) * a0) + ((p1 & 0xFF) * a1) + ((p2 & 0xFF) * a2) + ((p3 & 0xFF) * a3) + (aSum >>> 1)) / aSum;
                }
                dst[y * dw + x] = (aOut << 24) | (rOut << 16) | (gOut << 8) | bOut;
            }
        }
        return dst;
    }
}