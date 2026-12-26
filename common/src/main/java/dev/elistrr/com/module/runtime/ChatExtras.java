package dev.elistrr.com.module.runtime;

import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.render.ComGL;
import dev.elistrr.com.render.VanillaFont;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChatExtras {
    public static final class Popup {
        public final String title;
        public final String body;
        public final String acceptCmd;
        public final String denyCmd;
        public final String thirdCmd;
        public final long expiresAtMs;

        public Popup(String title, String body, String acceptCmd, String denyCmd, String thirdCmd, long expiresAtMs) {
            this.title = title;
            this.body = body;
            this.acceptCmd = acceptCmd;
            this.denyCmd = denyCmd;
            this.thirdCmd = thirdCmd;
            this.expiresAtMs = expiresAtMs;
        }
    }

    private static final class CachedImage {
        volatile boolean loading;
        volatile boolean failed;
        volatile BufferedImage image;
        int texId = -1;
        int w;
        int h;
    }

    private static final Pattern URL_PATTERN = Pattern.compile("(https?://\\S+)");
    private static final Pattern COORD_PATTERN = Pattern.compile("(?:[Xx]:?\\s*(-?\\d{1,6})[,\\s]+[Yy]:?\\s*(-?\\d{1,4})[,\\s]+[Zz]:?\\s*(-?\\d{1,6}))|(?:\\[\\s*(-?\\d{1,6})\\s*,\\s*(-?\\d{1,4})\\s*,\\s*(-?\\d{1,6})\\s*\\])");
    private static final Pattern FRIEND_REQ_PATTERN = Pattern.compile("Friend request from (?:\\[[^\\]]+\\]\\s*)?([A-Za-z0-9_]{3,16})");
    private static final Pattern PARTY_INV_PATTERN = Pattern.compile("(?:\\[[^\\]]+\\]\\s*)?([A-Za-z0-9_]{3,16}) has invited you to join their party");
    private static final Pattern DUEL_REQ_PATTERN = Pattern.compile("(?:\\[[^\\]]+\\]\\s*)?([A-Za-z0-9_]{3,16}) has invited you to a .*duel", Pattern.CASE_INSENSITIVE);
    private static final Pattern GUILD_INV_PATTERN = Pattern.compile("(?:\\[[^\\]]+\\]\\s*)?([A-Za-z0-9_]{3,16}) invited you to join", Pattern.CASE_INSENSITIVE);
    private static final Pattern TPA_REQ_PATTERN = Pattern.compile("([A-Za-z0-9_]{3,16}) has requested to teleport to you", Pattern.CASE_INSENSITIVE);

    private static final Map<String, String> COMMAND_ALIASES = new HashMap<String, String>();
    private static final Map<String, CachedImage> IMAGE_CACHE = new HashMap<String, CachedImage>();
    private static final Map<String, Long> LINE_TIMESTAMPS = new LinkedHashMap<String, Long>();
    private static final List<String> TABS = new ArrayList<String>();
    private static final List<Popup> POPUPS = new ArrayList<Popup>();
    private static String activeTab = "ALL";
    private static String lastTab = "ALL";
    private static boolean tabKeyWasDown = false;
    private static boolean popupK1Down = false;
    private static boolean popupK2Down = false;
    private static boolean popupK3Down = false;
    private static boolean popupDismissDown = false;
    public static CommandSender activeSender = null;
    public static int[] lastChatCoords = null;
    public static long lastChatCoordsTimeMs = 0L;

    static {
        COMMAND_ALIASES.put("/g", "/gchat");
        COMMAND_ALIASES.put("/p", "/party");
        COMMAND_ALIASES.put("/l", "/lobby");
        COMMAND_ALIASES.put("/s", "/shout");
        TABS.add("ALL");
    }

    private ChatExtras() {
    }

    public static String getActiveTab() {
        return activeTab;
    }

    public static List<String> getTabs() {
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        List<String> out = new ArrayList<String>();
        out.add("ALL");
        if (c.pmTab && !out.contains("PM")) out.add("PM");
        if (c.customTabs && !out.contains("GUILD")) out.add("GUILD");
        if (c.playerPmTabs) {
            for (String t : TABS) {
                if (!out.contains(t)) out.add(t);
            }
        }
        return out;
    }

    public static void setActiveTab(String tab) {
        if (tab == null || tab.isEmpty()) return;
        activeTab = tab;
        if (ChatState.cfg().rememberLastTab) {
            lastTab = tab;
        }
    }

    public static void restoreLastTabIfNeeded() {
        if (ChatState.cfg().rememberLastTab && lastTab != null && !lastTab.isEmpty()) {
            activeTab = lastTab;
        } else {
            activeTab = "ALL";
        }
    }

    public static void cycleTab() {
        List<String> tabs = getTabs();
        if (tabs.isEmpty()) return;
        int idx = tabs.indexOf(activeTab);
        setActiveTab(tabs.get((idx + 1) % tabs.size()));
    }

    public static String classifyLineTab(String plain) {
        if (plain == null) return "ALL";
        String lower = plain.toLowerCase();
        if (lower.startsWith("from ") || lower.startsWith("to ") || lower.contains("[pm]") || lower.contains("whispers to you")) {
            if (ChatState.cfg().playerPmTabs) {
                String sender = extractSender(plain);
                if (!sender.isEmpty()) {
                    String tag = "PM:" + sender;
                    if (!TABS.contains(tag) && TABS.size() < 8) {
                        TABS.add(tag);
                    }
                    return tag;
                }
            }
            return "PM";
        }
        if (lower.startsWith("guild >") || lower.startsWith("[g]")) {
            return "GUILD";
        }
        return "ALL";
    }

    public static boolean matchesActiveTab(String plain) {
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        if (!c.chatTabs || "ALL".equals(activeTab)) {
            return true;
        }
        String cat = classifyLineTab(plain);
        if ("PM".equals(activeTab)) {
            return "PM".equals(cat) || cat.startsWith("PM:");
        }
        return activeTab.equalsIgnoreCase(cat);
    }

    public static void recordTimestamp(String plain) {
        if (plain == null || plain.isEmpty()) return;
        synchronized (LINE_TIMESTAMPS) {
            if (LINE_TIMESTAMPS.size() > 300) {
                String first = LINE_TIMESTAMPS.keySet().iterator().next();
                LINE_TIMESTAMPS.remove(first);
            }
            LINE_TIMESTAMPS.put(plain.trim(), Long.valueOf(System.currentTimeMillis()));
        }
    }

    public static String getHoverTimestamp(String plain) {
        if (plain == null) return "";
        Long ts;
        synchronized (LINE_TIMESTAMPS) {
            ts = LINE_TIMESTAMPS.get(plain.trim());
        }
        if (ts == null) return "";
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        String fmt = (c.twelveHourClock ? "h:mm" : "HH:mm") + (c.showSeconds ? ":ss" : "") + (c.twelveHourClock && c.showAmPm ? " a" : "");
        return new SimpleDateFormat(fmt).format(new Date(ts.longValue()));
    }

    public static String expandOutgoingMessage(String msg) {
        if (msg == null || msg.isEmpty() || !ChatState.isEnabled()) {
            return msg;
        }
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        if (c.chatTabs && c.switchTabOnCommand) {
            String low = msg.toLowerCase();
            if (low.startsWith("/msg ") || low.startsWith("/w ") || low.startsWith("/r ")) {
                setActiveTab("PM");
            } else if (c.customTabs && (low.startsWith("/g ") || low.startsWith("/gc ") || low.startsWith("/gchat "))) {
                setActiveTab("GUILD");
            }
        }
        if (!c.commandAliases || !msg.startsWith("/")) {
            return msg;
        }
        if (msg.toLowerCase().startsWith("/alias add ")) {
            String[] p = msg.split("\\s+", 4);
            if (p.length >= 4) {
                String k = p[2].startsWith("/") ? p[2].toLowerCase() : ("/" + p[2].toLowerCase());
                String v = p[3].startsWith("/") ? p[3] : ("/" + p[3]);
                COMMAND_ALIASES.put(k, v);
            }
            return null;
        }
        if (msg.toLowerCase().startsWith("/alias remove ")) {
            String[] p = msg.split("\\s+", 3);
            if (p.length >= 3) {
                String k = p[2].startsWith("/") ? p[2].toLowerCase() : ("/" + p[2].toLowerCase());
                COMMAND_ALIASES.remove(k);
            }
            return null;
        }
        int sp = msg.indexOf(' ');
        String head = (sp < 0 ? msg : msg.substring(0, sp)).toLowerCase();
        String mapped = COMMAND_ALIASES.get(head);
        if (mapped != null) {
            return sp < 0 ? mapped : (mapped + msg.substring(sp));
        }
        return msg;
    }

    public static boolean matchesSearchWithOperators(String plain, String query, boolean caseSensitive, boolean useOps) {
        if (query == null || query.isEmpty()) return true;
        String hay = caseSensitive ? plain : plain.toLowerCase();
        String q = caseSensitive ? query : query.toLowerCase();
        if (!useOps) {
            return hay.contains(q);
        }
        String[] orGroups = q.split("\\s+or\\s+");
        for (String group : orGroups) {
            boolean groupOk = true;
            Matcher m = Pattern.compile("(-?\"[^\"]+\"|-?\\S+)").matcher(group.trim());
            while (m.find()) {
                String tok = m.group(1);
                boolean neg = tok.startsWith("-");
                if (neg) tok = tok.substring(1);
                if (tok.startsWith("\"") && tok.endsWith("\"") && tok.length() >= 2) {
                    tok = tok.substring(1, tok.length() - 1);
                }
                if (tok.isEmpty()) continue;
                boolean has = hay.contains(tok);
                if (neg ? has : !has) {
                    groupOk = false;
                    break;
                }
            }
            if (groupOk) return true;
        }
        return false;
    }

    public static boolean parsePopupAndMaybeHide(String plain) {
        if (!ChatState.isEnabled() || plain == null) return false;
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        if (!c.chatPopups) return false;
        long durMs = c.overridePopupDuration ? (c.popupSecondsShown * 1000L) : 15000L;
        long exp = System.currentTimeMillis() + durMs;
        Popup p = null;
        Matcher m;
        if (c.hypixelFriendRequests && (m = FRIEND_REQ_PATTERN.matcher(plain)).find()) {
            String u = m.group(1);
            p = new Popup("Friend Request", u, "/f accept " + u, "/f deny " + u, "/f ignore " + u, exp);
        } else if (c.hypixelPartyInvites && (m = PARTY_INV_PATTERN.matcher(plain)).find()) {
            String u = m.group(1);
            p = new Popup("Party Invite", u, "/p accept " + u, "/p decline " + u, "", exp);
        } else if (c.hypixelDuelRequests && (m = DUEL_REQ_PATTERN.matcher(plain)).find()) {
            String u = m.group(1);
            p = new Popup("Duel Request", u, "/duel accept " + u, "", "", exp);
        } else if (c.hypixelGuildInvites && (m = GUILD_INV_PATTERN.matcher(plain)).find()) {
            String u = m.group(1);
            p = new Popup("Guild Invite", u, "/g accept " + u, "", "", exp);
        } else if (c.teleportRequests && (m = TPA_REQ_PATTERN.matcher(plain)).find()) {
            String u = m.group(1);
            p = new Popup("Teleport Request", u, "/tpaccept", "/tpdeny", "", exp);
        }
        if (p == null) return false;
        synchronized (POPUPS) {
            while (POPUPS.size() >= Math.max(1, c.maxShownPopups)) {
                POPUPS.remove(0);
            }
            POPUPS.add(p);
        }
        return c.hideRequestMessages;
    }

    public static void detectWaypointCoords(String plain) {
        if (!ComRuntime.isModuleEnabled("waypoints") || !ComRuntime.getModuleConfigs().waypoints.addFromChat || plain == null) {
            return;
        }
        Matcher m = COORD_PATTERN.matcher(plain);
        if (m.find()) {
            try {
                String xs = m.group(1) != null ? m.group(1) : m.group(4);
                String ys = m.group(2) != null ? m.group(2) : m.group(5);
                String zs = m.group(3) != null ? m.group(3) : m.group(6);
                lastChatCoords = new int[]{Integer.parseInt(xs), Integer.parseInt(ys), Integer.parseInt(zs)};
                lastChatCoordsTimeMs = System.currentTimeMillis();
            } catch (Throwable ignored) {
            }
        }
    }

    public static String extractSender(String plain) {
        if (plain == null) return "";
        String s = ChatState.stripColors(plain).trim();
        if (s.startsWith("<")) {
            int end = s.indexOf('>');
            if (end > 1 && end <= 20) {
                return cleanName(s.substring(1, end));
            }
        }
        int colon = s.indexOf(':');
        if (colon > 0 && colon < 48) {
            String left = s.substring(0, colon).trim();
            int sp = left.lastIndexOf(' ');
            if (sp >= 0) left = left.substring(sp + 1);
            return cleanName(left);
        }
        return "";
    }

    private static String cleanName(String n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n.length(); i++) {
            char ch = n.charAt(i);
            if ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || (ch >= '0' && ch <= '9') || ch == '_') {
                sb.append(ch);
            }
        }
        return sb.length() >= 3 && sb.length() <= 16 ? sb.toString() : "";
    }

    public static String findImageUrl(String plain) {
        if (!ChatState.isEnabled() || !ChatState.cfg().hoverImagePreview || plain == null) {
            return null;
        }
        Matcher m = URL_PATTERN.matcher(plain);
        String wlRaw = ChatState.cfg().customDomainWhitelist == null ? "" : ChatState.cfg().customDomainWhitelist.toLowerCase();
        String[] wl = wlRaw.split(",");
        while (m.find()) {
            String url = m.group(1);
            String low = url.toLowerCase();
            int q = low.indexOf('?');
            String base = q >= 0 ? low.substring(0, q) : low;
            boolean ok = base.endsWith(".png") || base.endsWith(".jpg") || base.endsWith(".jpeg") || base.endsWith(".gif") || base.endsWith(".webp");
            if (!ok) {
                for (String d : wl) {
                    String dt = d.trim();
                    if (!dt.isEmpty() && low.contains(dt)) {
                        ok = true;
                        break;
                    }
                }
            }
            if (ok) return url;
        }
        return null;
    }

    public static void drawHoverImagePreview(String url, float mx, float my, int sw, int sh) {
        if (url == null || url.isEmpty()) return;
        CachedImage ci;
        synchronized (IMAGE_CACHE) {
            ci = IMAGE_CACHE.get(url);
            if (ci == null) {
                ci = new CachedImage();
                ci.loading = true;
                IMAGE_CACHE.put(url, ci);
                final CachedImage target = ci;
                final String u = url;
                Thread t = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            HttpURLConnection conn = (HttpURLConnection) new URL(u).openConnection();
                            conn.setConnectTimeout(4000);
                            conn.setReadTimeout(5000);
                            conn.setRequestProperty("User-Agent", "ComClient/1.0");
                            InputStream in = conn.getInputStream();
                            BufferedImage img = ImageIO.read(in);
                            in.close();
                            if (img != null) {
                                target.w = img.getWidth();
                                target.h = img.getHeight();
                                target.image = img;
                            } else {
                                target.failed = true;
                            }
                        } catch (Throwable ignored) {
                            target.failed = true;
                        } finally {
                            target.loading = false;
                        }
                    }
                }, "com-chat-img");
                t.setDaemon(true);
                t.start();
            }
        }
        if (ci.failed || ci.w <= 0 || ci.h <= 0) return;
        if (ci.texId <= 0 && ci.image != null) {
            ci.texId = uploadImg(ci.image);
            ci.image = null;
        }
        if (ci.texId <= 0) return;
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        boolean full = c.fullscreenPreviewShift && (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT));
        float minPct = Math.max(0, c.minImageSize) / 100.0f;
        float maxPct = Math.max(0.1f, c.maxImageSize / 100.0f);
        float maxW = full ? (sw * 0.9f) : (sw * maxPct);
        float maxH = full ? (sh * 0.9f) : (sh * maxPct);
        float minW = sw * minPct;
        float scale = Math.min(maxW / ci.w, maxH / ci.h);
        float dw = Math.max(minW, ci.w * scale);
        float dh = dw * (ci.h / (float) ci.w);
        if (dh > maxH) {
            dh = maxH;
            dw = dh * (ci.w / (float) ci.h);
        }
        float x = full ? (sw - dw) * 0.5f : Math.min(sw - dw - 4.0f, mx + 8.0f);
        float y = full ? (sh - dh) * 0.5f : Math.max(4.0f, my - dh - 8.0f);
        ComGL.beginOverlay(sw, sh);
        try {
            ComGL.drawRect(x - 2.0f, y - 2.0f, dw + 4.0f, dh + 4.0f, 0xCC0E1014);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, ci.texId);
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            GL11.glBegin(GL11.GL_QUADS);
            GL11.glTexCoord2f(0.0f, 0.0f); GL11.glVertex2f(x, y);
            GL11.glTexCoord2f(0.0f, 1.0f); GL11.glVertex2f(x, y + dh);
            GL11.glTexCoord2f(1.0f, 1.0f); GL11.glVertex2f(x + dw, y + dh);
            GL11.glTexCoord2f(1.0f, 0.0f); GL11.glVertex2f(x + dw, y);
            GL11.glEnd();
        } finally {
            ComGL.endOverlay();
        }
    }

    private static int uploadImg(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        int[] px = new int[w * h];
        img.getRGB(0, 0, w, h, px, 0, w);
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        for (int p : px) {
            buf.put((byte) ((p >>> 16) & 0xFF));
            buf.put((byte) ((p >>> 8) & 0xFF));
            buf.put((byte) (p & 0xFF));
            buf.put((byte) ((p >>> 24) & 0xFF));
        }
        buf.flip();
        int id = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
        return id;
    }

    public static void updateKeysAndPopups(boolean inWorldNoGui, boolean chatOpen, CommandSender sender) {
        if (sender == null) sender = activeSender;
        if (!ChatState.isEnabled()) return;
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        if (c.chatTabs && c.switchTabKey != null && !"NONE".equalsIgnoreCase(c.switchTabKey)) {
            int code = Keyboard.getKeyIndex(c.switchTabKey.toUpperCase());
            boolean down = code > 0 && Keyboard.isKeyDown(code) && (chatOpen || (inWorldNoGui && c.switchTabOutsideChat));
            if (down && !tabKeyWasDown) {
                cycleTab();
            }
            tabKeyWasDown = down;
        }
        long now = System.currentTimeMillis();
        synchronized (POPUPS) {
            for (int i = POPUPS.size() - 1; i >= 0; i--) {
                if (now >= POPUPS.get(i).expiresAtMs) {
                    POPUPS.remove(i);
                }
            }
            if (!POPUPS.isEmpty() && inWorldNoGui) {
                boolean d1 = isKeyDown(c.popupFirstKey);
                boolean d2 = isKeyDown(c.popupSecondKey);
                boolean d3 = isKeyDown(c.popupThirdKey);
                boolean dd = isKeyDown(c.popupDismissKey);
                Popup first = POPUPS.get(0);
                if (d1 && !popupK1Down && !first.acceptCmd.isEmpty() && sender != null) {
                    sender.send(first.acceptCmd);
                    POPUPS.remove(0);
                } else if (d2 && !popupK2Down && !first.denyCmd.isEmpty() && sender != null) {
                    sender.send(first.denyCmd);
                    POPUPS.remove(0);
                } else if (d3 && !popupK3Down && !first.thirdCmd.isEmpty() && sender != null) {
                    sender.send(first.thirdCmd);
                    POPUPS.remove(0);
                } else if (dd && !popupDismissDown) {
                    POPUPS.remove(0);
                }
                popupK1Down = d1;
                popupK2Down = d2;
                popupK3Down = d3;
                popupDismissDown = dd;
            }
        }
    }

    private static boolean isKeyDown(String key) {
        if (key == null || "NONE".equalsIgnoreCase(key) || key.isEmpty()) return false;
        int code = Keyboard.getKeyIndex(key.toUpperCase());
        return code > 0 && Keyboard.isKeyDown(code);
    }

    public static void renderOverlays(int sw, int sh, boolean chatOpen) {
        if (!ChatState.isEnabled()) return;
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        if (c.chatTabs && (chatOpen || (c.showCurrentTabOutsideChat && (c.showTabWithoutMessages || !activeTab.equals("ALL"))))) {
            List<String> tabs = getTabs();
            float tx = 4.0f;
            float ty = sh - 28.0f;
            for (int i = 0; i < tabs.size(); i++) {
                String t = tabs.get(i);
                boolean act = t.equals(activeTab);
                float tw = VanillaFont.getWidth(t, 0.72f) + 8.0f;
                ComGL.drawRect(tx, ty, tw, 10.0f, act ? 0xCC759EE5 : 0x88181B20);
                VanillaFont.drawString(t, tx + 4.0f, ty + 1.5f, 0.72f, act ? 0xFFFFFFFF : 0xFFBBBBBB, true);
                tx += tw + 2.0f;
            }
        }
        List<Popup> snap;
        synchronized (POPUPS) {
            if (POPUPS.isEmpty()) return;
            snap = new ArrayList<Popup>(POPUPS);
        }
        String pos = c.popupPosition == null ? "Top Center" : c.popupPosition;
        float pw = 148.0f;
        float ph = 28.0f;
        float x = pos.contains("Right") ? (sw - pw - 8.0f) : (pos.contains("Left") ? 8.0f : (sw - pw) * 0.5f);
        float y = pos.contains("Bottom") ? (sh - ph - 36.0f) : 8.0f;
        for (int i = 0; i < snap.size(); i++) {
            Popup p = snap.get(i);
            float py = pos.contains("Bottom") ? (y - i * (ph + 4.0f)) : (y + i * (ph + 4.0f));
            ComGL.drawRoundedRect(x, py, pw, ph, 3.0f, 0xDD141820);
            ComGL.drawRoundedOutline(x, py, pw, ph, 3.0f, 0.8f, 0xAA759EE5);
            VanillaFont.drawString(p.title + ": " + p.body, x + 5.0f, py + 4.0f, 0.72f, 0xFFFFFFFF, true);
            String hint = "[" + c.popupFirstKey + "] Accept  [" + c.popupSecondKey + "] Deny  [" + c.popupDismissKey + "] X";
            VanillaFont.drawString(hint, x + 5.0f, py + 15.0f, 0.62f, 0xFF9BB4E8, true);
        }
    }

    public interface CommandSender {
        void send(String cmd);
    }
}