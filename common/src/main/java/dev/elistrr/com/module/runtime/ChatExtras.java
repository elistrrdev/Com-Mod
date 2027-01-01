package dev.elistrr.com.module.runtime;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.elistrr.com.ComRuntime;
import dev.elistrr.com.config.ModuleConfigs;
import dev.elistrr.com.config.SafeStore;
import dev.elistrr.com.render.ComGL;
import dev.elistrr.com.render.VanillaFont;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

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
        volatile boolean failed;
        volatile ByteBuffer pixels;
        int texId = -1;
        int w;
        int h;
    }

    private static final class Saved {
        Map<String, String> aliases;
        List<String> tabs;
        String lastTab;
    }

    private static final int MAX_PM_TABS = 7;
    private static final int MAX_IMAGES = 12;
    private static final int MAX_IMAGE_BYTES = 8 * 1024 * 1024;
    private static final int MAX_IMAGE_SIDE = 2048;
    private static final Pattern URL_PATTERN = Pattern.compile("(https?://\\S+)");
    private static final Pattern COORD_PATTERN = Pattern.compile("(?:[Xx]:?\\s*(-?\\d{1,6})[,\\s]+[Yy]:?\\s*(-?\\d{1,4})[,\\s]+[Zz]:?\\s*(-?\\d{1,6}))|(?:\\[\\s*(-?\\d{1,6})\\s*,\\s*(-?\\d{1,4})\\s*,\\s*(-?\\d{1,6})\\s*\\])");
    private static final Pattern FRIEND_REQ_PATTERN = Pattern.compile("Friend request from (?:\\[[^\\]]+\\]\\s*)?([A-Za-z0-9_]{3,16})");
    private static final Pattern PARTY_INV_PATTERN = Pattern.compile("(?:\\[[^\\]]+\\]\\s*)?([A-Za-z0-9_]{3,16}) has invited you to join their party");
    private static final Pattern DUEL_REQ_PATTERN = Pattern.compile("(?:\\[[^\\]]+\\]\\s*)?([A-Za-z0-9_]{3,16}) has invited you to a .*duel", Pattern.CASE_INSENSITIVE);
    private static final Pattern GUILD_INV_PATTERN = Pattern.compile("(?:\\[[^\\]]+\\]\\s*)?([A-Za-z0-9_]{3,16}) invited you to join", Pattern.CASE_INSENSITIVE);
    private static final Pattern TPA_REQ_PATTERN = Pattern.compile("([A-Za-z0-9_]{3,16}) has requested to teleport to you", Pattern.CASE_INSENSITIVE);

    private static final Map<String, String> COMMAND_ALIASES = new LinkedHashMap<String, String>();
    private static final Map<String, CachedImage> IMAGE_CACHE = new LinkedHashMap<String, CachedImage>(16, 0.75f, true) {
        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, CachedImage> eldest) {
            if (size() <= MAX_IMAGES) {
                return false;
            }
            if (eldest.getValue().texId > 0) {
                GL11.glDeleteTextures(eldest.getValue().texId);
            }
            return true;
        }
    };
    private static final List<String> TABS = new ArrayList<String>();
    private static final List<Popup> POPUPS = new ArrayList<Popup>();
    private static final Object SAVE_LOCK = new Object();
    private static String activeTab = "ALL";
    private static String lastTab = "ALL";
    private static boolean loaded = false;
    private static boolean writing = false;
    private static String unsaved = null;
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
    }

    private ChatExtras() {
    }

    private static File file() {
        String appdata = System.getenv("APPDATA");
        return appdata == null || appdata.trim().isEmpty() ? new File("com-chat.json") : new File(new File(new File(appdata, "Com-Client"), "game"), "com-chat.json");
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        Saved saved = SafeStore.load(file(), new SafeStore.Parser<Saved>() {
            @Override
            public Saved parse(Reader reader) {
                return new Gson().fromJson(reader, Saved.class);
            }
        });
        if (saved == null) {
            return;
        }
        if (saved.aliases != null) {
            COMMAND_ALIASES.clear();
            for (Map.Entry<String, String> alias : saved.aliases.entrySet()) {
                if (alias.getKey() != null && alias.getValue() != null) {
                    COMMAND_ALIASES.put(alias.getKey(), alias.getValue());
                }
            }
        }
        if (saved.tabs != null) {
            for (String tab : saved.tabs) {
                if (tab != null && tab.startsWith("PM:") && !TABS.contains(tab) && TABS.size() < MAX_PM_TABS) {
                    TABS.add(tab);
                }
            }
        }
        if (saved.lastTab != null && !saved.lastTab.isEmpty()) {
            lastTab = saved.lastTab;
        }
    }

    private static void save() {
        Saved saved = new Saved();
        saved.aliases = COMMAND_ALIASES;
        saved.tabs = TABS;
        saved.lastTab = lastTab;
        String text = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(saved);
        synchronized (SAVE_LOCK) {
            unsaved = text;
            if (writing) {
                return;
            }
            writing = true;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    String next;
                    synchronized (SAVE_LOCK) {
                        next = unsaved;
                        unsaved = null;
                        if (next == null) {
                            writing = false;
                            return;
                        }
                    }
                    SafeStore.save(file(), next);
                }
            }
        }, "com-chat-save").start();
    }

    public static String getActiveTab() {
        return activeTab;
    }

    public static List<String> getTabs() {
        ensureLoaded();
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
        ensureLoaded();
        if (ChatState.cfg().rememberLastTab && !tab.equals(lastTab)) {
            lastTab = tab;
            save();
        }
    }

    public static void restoreLastTabIfNeeded() {
        activeTab = ChatState.cfg().rememberLastTab && getTabs().contains(lastTab) ? lastTab : "ALL";
    }

    public static void cycleTab() {
        List<String> tabs = getTabs();
        if (tabs.isEmpty()) return;
        int idx = tabs.indexOf(activeTab);
        setActiveTab(tabs.get((idx + 1) % tabs.size()));
    }

    static String classifyLineTab(String plain) {
        String lower = plain.toLowerCase(Locale.ROOT);
        if (lower.startsWith("from ") || lower.startsWith("to ") || lower.startsWith("you whisper to ") || lower.contains("[pm]") || lower.contains("whispers to you")) {
            int whisper = lower.indexOf(" whispers to you");
            String sender = whisper > 0 ? cleanName(plain.substring(plain.lastIndexOf(' ', whisper - 1) + 1, whisper)) : extractSender(plain);
            return sender.isEmpty() ? "PM" : "PM:" + sender;
        }
        if (lower.startsWith("guild >") || lower.startsWith("[g]")) {
            return "GUILD";
        }
        return "ALL";
    }

    public static boolean matchesActiveTab(ChatLines.Line line) {
        if (!ChatState.cfg().chatTabs || "ALL".equals(activeTab)) {
            return true;
        }
        return "PM".equals(activeTab) ? line.tab.startsWith("PM") : activeTab.equalsIgnoreCase(line.tab);
    }

    public static void arrived(String plain, int tick) {
        ChatLines.arrived(tick);
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        if (!c.chatTabs || !c.playerPmTabs) {
            return;
        }
        String tab = classifyLineTab(ChatState.stripColors(plain));
        ensureLoaded();
        if (!tab.startsWith("PM:") || TABS.contains(tab)) {
            return;
        }
        for (int i = 0; i < TABS.size() && TABS.size() >= MAX_PM_TABS; i++) {
            if (!TABS.get(i).equals(activeTab)) {
                TABS.remove(i);
                break;
            }
        }
        TABS.add(tab);
        save();
    }

    public static String getHoverTimestamp(Object line) {
        long time = ChatLines.timeOf(line);
        if (time == 0L) {
            return "";
        }
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        String fmt = (c.twelveHourClock ? "h:mm" : "HH:mm") + (c.showSeconds ? ":ss" : "") + (c.twelveHourClock && c.showAmPm ? " a" : "");
        return new SimpleDateFormat(fmt).format(new Date(time));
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
        ensureLoaded();
        if (msg.toLowerCase().startsWith("/alias add ")) {
            String[] p = msg.split("\\s+", 4);
            if (p.length >= 4) {
                String k = p[2].startsWith("/") ? p[2].toLowerCase() : ("/" + p[2].toLowerCase());
                String v = p[3].startsWith("/") ? p[3] : ("/" + p[3]);
                COMMAND_ALIASES.put(k, v);
                save();
                ComNotifications.show("Alias saved", k + " = " + v, 0xFF759EE5, 2200L);
            }
            return null;
        }
        if (msg.toLowerCase().startsWith("/alias remove ")) {
            String[] p = msg.split("\\s+", 3);
            if (p.length >= 3) {
                String k = p[2].startsWith("/") ? p[2].toLowerCase() : ("/" + p[2].toLowerCase());
                if (COMMAND_ALIASES.remove(k) != null) {
                    save();
                    ComNotifications.show("Alias removed", k, 0xFF759EE5, 2200L);
                }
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
        CachedImage ci = IMAGE_CACHE.get(url);
        if (ci == null) {
            ci = new CachedImage();
            IMAGE_CACHE.put(url, ci);
            download(url, ci);
        }
        if (ci.failed) {
            return;
        }
        ByteBuffer pixels = ci.pixels;
        if (ci.texId <= 0 && pixels != null) {
            ci.texId = upload(pixels, ci.w, ci.h);
            ci.pixels = null;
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

    private static void download(final String url, final CachedImage target) {
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                    conn.setConnectTimeout(4000);
                    conn.setReadTimeout(5000);
                    conn.setRequestProperty("User-Agent", "ComClient/1.0");
                    try {
                        BufferedImage img = conn.getContentLength() > MAX_IMAGE_BYTES ? null : decode(readLimited(conn.getInputStream()));
                        if (img == null) {
                            target.failed = true;
                            return;
                        }
                        target.w = img.getWidth();
                        target.h = img.getHeight();
                        target.pixels = toPixels(img);
                    } finally {
                        conn.disconnect();
                    }
                } catch (Throwable ignored) {
                    target.failed = true;
                }
            }
        }, "com-chat-img");
        t.setDaemon(true);
        t.start();
    }

    private static byte[] readLimited(InputStream in) throws IOException {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] part = new byte[16384];
            int n;
            while ((n = in.read(part)) >= 0) {
                out.write(part, 0, n);
                if (out.size() > MAX_IMAGE_BYTES) {
                    throw new IOException("picture too big");
                }
            }
            return out.toByteArray();
        } finally {
            in.close();
        }
    }

    static BufferedImage decode(byte[] data) throws IOException {
        ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(data));
        Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
        if (!readers.hasNext()) {
            return null;
        }
        ImageReader reader = readers.next();
        try {
            reader.setInput(in, true, true);
            int side = Math.max(reader.getWidth(0), reader.getHeight(0));
            int step = (side + MAX_IMAGE_SIDE - 1) / MAX_IMAGE_SIDE;
            ImageReadParam param = reader.getDefaultReadParam();
            if (step > 1) {
                param.setSourceSubsampling(step, step, 0, 0);
            }
            return reader.read(0, param);
        } finally {
            reader.dispose();
        }
    }

    private static ByteBuffer toPixels(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        int[] row = new int[w];
        ByteBuffer buf = BufferUtils.createByteBuffer(w * h * 4);
        for (int y = 0; y < h; y++) {
            img.getRGB(0, y, w, 1, row, 0, w);
            for (int p : row) {
                buf.put((byte) (p >>> 16)).put((byte) (p >>> 8)).put((byte) p).put((byte) (p >>> 24));
            }
        }
        buf.flip();
        return buf;
    }

    private static int upload(ByteBuffer pixels, int w, int h) {
        int id = GL11.glGenTextures();
        int before = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, id);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, before);
        return id;
    }

    public static void updateKeysAndPopups(boolean inWorldNoGui, boolean chatOpen, CommandSender sender) {
        if (sender == null) sender = activeSender;
        if (!ChatState.isEnabled()) return;
        ModuleConfigs.ChatConfig c = ChatState.cfg();
        boolean switchTab = c.chatTabs && (chatOpen || inWorldNoGui && c.switchTabOutsideChat) && ChatState.isCtrlDown() && KeyHandling.isBindDown(c.switchTabKey);
        if (switchTab && !tabKeyWasDown) {
            cycleTab();
        }
        tabKeyWasDown = switchTab;
        long now = System.currentTimeMillis();
        synchronized (POPUPS) {
            for (int i = POPUPS.size() - 1; i >= 0; i--) {
                if (now >= POPUPS.get(i).expiresAtMs) {
                    POPUPS.remove(i);
                }
            }
            if (!POPUPS.isEmpty() && inWorldNoGui) {
                boolean d1 = KeyHandling.isBindDown(c.popupFirstKey);
                boolean d2 = KeyHandling.isBindDown(c.popupSecondKey);
                boolean d3 = KeyHandling.isBindDown(c.popupThirdKey);
                boolean dd = KeyHandling.isBindDown(c.popupDismissKey);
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
            String hint = "[" + KeyHandling.label(c.popupFirstKey) + "] Accept  [" + KeyHandling.label(c.popupSecondKey) + "] Deny  [" + KeyHandling.label(c.popupDismissKey) + "] X";
            VanillaFont.drawString(hint, x + 5.0f, py + 15.0f, 0.62f, 0xFF9BB4E8, true);
        }
    }

    public interface CommandSender {
        void send(String cmd);
    }
}