package dev.elistrr.com.account;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;

final class MicrosoftLogin {
    private static final String LAUNCHER_ID = "00000000402b5328";
    private static final int HEAD = 8;
    static final String SIGN_IN_AGAIN = "Please sign in again.";

    static final class Failure extends Exception {
        Failure(String message) {
            super(message);
        }
    }

    static final class Code {
        String user;
        String device;
        String page;
        int seconds;
        int interval;
    }

    private final boolean azure;
    private final String clientId;
    private final String scope;
    private final String tokenUrl;

    MicrosoftLogin() {
        String own = ownClientId();
        azure = !own.isEmpty();
        clientId = azure ? own : LAUNCHER_ID;
        scope = azure ? "XboxLive.signin offline_access" : "service::user.auth.xboxlive.com::MBI_SSL";
        tokenUrl = azure ? "https://login.microsoftonline.com/consumers/oauth2/v2.0/token" : "https://login.live.com/oauth20_token.srf";
    }

    Code requestCode() throws IOException, Failure {
        Web.Reply reply = azure
            ? Web.postForm("https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode", "client_id", clientId, "scope", scope)
            : Web.postForm("https://login.live.com/oauth20_connect.srf", "client_id", clientId, "scope", scope, "response_type", "device_code");
        JsonObject o = reply.json();
        Code code = new Code();
        code.user = text(o, "user_code");
        code.device = text(o, "device_code");
        code.page = text(o, "verification_uri");
        if (reply.status != 200 || code.user.isEmpty() || code.device.isEmpty()) {
            throw failure("Microsoft gave no code", reply.status);
        }
        if (!code.page.startsWith("https://")) {
            code.page = "https://www.microsoft.com/link";
        }
        code.seconds = number(o, "expires_in", 900);
        code.interval = Math.max(3, Math.min(15, number(o, "interval", 5)));
        return code;
    }

    Account poll(Code code) throws IOException, Failure {
        Web.Reply reply = Web.postForm(tokenUrl, "grant_type", "urn:ietf:params:oauth:grant-type:device_code", "client_id", clientId, "device_code", code.device);
        JsonObject o = reply.json();
        if (reply.status == 200) {
            return enterMinecraft(text(o, "access_token"), text(o, "refresh_token"));
        }
        String error = text(o, "error");
        if (error.equals("authorization_pending") || error.equals("slow_down") || reply.status >= 500) {
            return null;
        }
        if (error.equals("authorization_declined") || error.equals("access_denied")) {
            throw new Failure("The sign-in was declined.");
        }
        if (error.equals("expired_token") || error.equals("code_expired")) {
            throw new Failure("The code expired.");
        }
        throw failure("Sign-in failed", reply.status);
    }

    Account refresh(Account account) throws IOException, Failure {
        if (account.refreshToken.trim().isEmpty()) {
            throw new Failure(SIGN_IN_AGAIN);
        }
        Web.Reply reply = Web.postForm(tokenUrl, "client_id", clientId, "scope", scope, "grant_type", "refresh_token", "refresh_token", account.refreshToken);
        if (reply.status == 429 || reply.status >= 500) {
            throw failure("Microsoft is not available", reply.status);
        }
        JsonObject o = reply.json();
        String token = text(o, "access_token");
        if (reply.status != 200 || token.isEmpty()) {
            throw new Failure(SIGN_IN_AGAIN);
        }
        String next = text(o, "refresh_token");
        return enterMinecraft(token, next.isEmpty() ? account.refreshToken : next);
    }

    private Account enterMinecraft(String microsoftToken, String refreshToken) throws IOException, Failure {
        JsonObject user = new JsonObject();
        user.addProperty("AuthMethod", "RPS");
        user.addProperty("SiteName", "user.auth.xboxlive.com");
        user.addProperty("RpsTicket", azure ? "d=" + microsoftToken : microsoftToken);
        Web.Reply xbox = Web.postJson("https://user.auth.xboxlive.com/user/authenticate", xboxRequest(user, "http://auth.xboxlive.com"));
        String xboxToken = text(xbox.json(), "Token");
        if (xbox.status != 200 || xboxToken.isEmpty()) {
            throw failure("Xbox sign-in failed", xbox.status);
        }
        String userHash = userHash(xbox.json());

        JsonArray tokens = new JsonArray();
        tokens.add(new JsonPrimitive(xboxToken));
        JsonObject sandbox = new JsonObject();
        sandbox.addProperty("SandboxId", "RETAIL");
        sandbox.add("UserTokens", tokens);
        Web.Reply access = Web.postJson("https://xsts.auth.xboxlive.com/xsts/authorize", xboxRequest(sandbox, "rp://api.minecraftservices.com/"));
        String accessToken = text(access.json(), "Token");
        if (access.status != 200 || accessToken.isEmpty()) {
            throw failure("Xbox access failed", access.status);
        }

        JsonObject identity = new JsonObject();
        identity.addProperty("identityToken", "XBL3.0 x=" + userHash + ";" + accessToken);
        Web.Reply minecraft = Web.postJson("https://api.minecraftservices.com/authentication/login_with_xbox", identity);
        String token = text(minecraft.json(), "access_token");
        if (minecraft.status != 200 || token.isEmpty()) {
            throw failure("Minecraft sign-in failed", minecraft.status);
        }

        Web.Reply profile = Web.get("https://api.minecraftservices.com/minecraft/profile", token);
        if (profile.status == 429 || profile.status >= 500) {
            throw failure("Minecraft is not available", profile.status);
        }
        String name = text(profile.json(), "name");
        String uuid = text(profile.json(), "id");
        if (profile.status != 200 || name.isEmpty() || uuid.isEmpty()) {
            throw new Failure("This account does not own Minecraft.");
        }
        return new Account(name, uuid, token, refreshToken);
    }

    static AccountSkin downloadSkin(String uuid) throws IOException {
        Web.Reply profile = Web.get("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid.replace("-", ""), null);
        if (profile.status != 200) {
            return null;
        }
        String skin = "";
        boolean slim = false;
        try {
            for (JsonElement property : profile.json().getAsJsonArray("properties")) {
                JsonObject o = property.getAsJsonObject();
                if ("textures".equals(text(o, "name"))) {
                    String json = new String(Base64.getDecoder().decode(text(o, "value")), StandardCharsets.UTF_8);
                    JsonObject found = new JsonParser().parse(json).getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN");
                    skin = found.get("url").getAsString();
                    slim = found.has("metadata") && "slim".equals(text(found.getAsJsonObject("metadata"), "model"));
                }
            }
        } catch (RuntimeException ex) {
            return null;
        }
        skin = skin.replace("http://", "https://");
        if (!skin.startsWith("https://textures.minecraft.net/")) {
            return null;
        }
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(Web.get(skin, null).body));
        return image == null || image.getWidth() < 64 || image.getHeight() < 32 ? null : new AccountSkin(image, slim);
    }

    static boolean downloadHead(String uuid) throws IOException {
        AccountSkin skin = downloadSkin(uuid);
        if (skin == null) {
            return false;
        }
        AccountSkin.store(uuid, skin);
        File file = AccountStore.headFile(uuid);
        Files.createDirectories(file.getParentFile().toPath());
        Files.write(file.toPath(), head(skin.image));
        return true;
    }

    static byte[] head(BufferedImage skin) {
        byte[] out = new byte[HEAD * HEAD * 4];
        for (int y = 0; y < HEAD; y++) {
            for (int x = 0; x < HEAD; x++) {
                int face = skin.getRGB(HEAD + x, HEAD + y);
                int hat = skin.getRGB(HEAD * 5 + x, HEAD + y);
                int cover = hat >>> 24;
                int at = (y * HEAD + x) * 4;
                for (int channel = 0; channel < 3; channel++) {
                    int shift = channel * 8;
                    int below = (face >>> shift) & 0xFF;
                    int above = (hat >>> shift) & 0xFF;
                    out[at + channel] = (byte) ((above * cover + below * (255 - cover) + 127) / 255);
                }
                out[at + 3] = (byte) 255;
            }
        }
        return out;
    }

    private static JsonObject xboxRequest(JsonObject properties, String party) {
        JsonObject o = new JsonObject();
        o.add("Properties", properties);
        o.addProperty("RelyingParty", party);
        o.addProperty("TokenType", "JWT");
        return o;
    }

    private static String userHash(JsonObject xbox) throws Failure {
        try {
            return xbox.getAsJsonObject("DisplayClaims").getAsJsonArray("xui").get(0).getAsJsonObject().get("uhs").getAsString();
        } catch (RuntimeException ex) {
            throw new Failure("Xbox sign-in failed.");
        }
    }

    private static Failure failure(String what, int status) {
        return new Failure(status == 429 ? "Too many tries, wait a minute." : what + " (" + status + ").");
    }

    private static String ownClientId() {
        File file = new File(new File(AccountStore.dataFolder(), "config"), "auth.json");
        if (!file.isFile()) {
            return "";
        }
        try {
            String id = text(new JsonParser().parse(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8)).getAsJsonObject(), "client_id").trim();
            return id.equalsIgnoreCase(LAUNCHER_ID) ? "" : id;
        } catch (IOException ex) {
            return "";
        } catch (RuntimeException ex) {
            return "";
        }
    }

    private static String text(JsonObject o, String key) {
        JsonElement value = o.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : "";
    }

    private static int number(JsonObject o, String key, int fallback) {
        try {
            return o.get(key).getAsInt();
        } catch (RuntimeException ex) {
            return fallback;
        }
    }
}