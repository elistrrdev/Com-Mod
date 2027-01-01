package dev.elistrr.com.account;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

final class AccountStore {
    final List<Account> accounts = new ArrayList<Account>();
    int selected = -1;

    static File dataFolder() {
        String appdata = System.getenv("APPDATA");
        return new File(appdata == null || appdata.trim().isEmpty() ? "." : appdata, "Com-Client");
    }

    static File headFile(String uuid) {
        return new File(new File(dataFolder(), "avatars"), uuid.replace("-", "") + ".bgra");
    }

    static File skinFile(String uuid, boolean slim) {
        return new File(new File(dataFolder(), "avatars"), uuid + (slim ? ".slim.png" : ".png"));
    }

    private static File file() {
        return new File(new File(dataFolder(), "config"), "accounts.dat");
    }

    static AccountStore load() throws IOException {
        AccountStore store = new AccountStore();
        File file = file();
        if (!file.isFile()) {
            return store;
        }
        String json = new String(WindowsVault.open(Files.readAllBytes(file.toPath())), StandardCharsets.UTF_8);
        try {
            JsonObject root = new JsonParser().parse(json).getAsJsonObject();
            for (JsonElement element : root.getAsJsonArray("accounts")) {
                JsonObject o = element.getAsJsonObject();
                store.accounts.add(new Account(o.get("username").getAsString(), o.get("uuid").getAsString(), o.get("access_token").getAsString(), o.get("refresh_token").getAsString()));
            }
            JsonElement selected = root.get("selected");
            if (selected != null && !selected.isJsonNull()) {
                store.selected = selected.getAsInt();
            }
        } catch (RuntimeException ex) {
            throw new IOException("accounts file is not readable");
        }
        return store;
    }

    void save() throws IOException {
        JsonArray list = new JsonArray();
        for (Account account : accounts) {
            JsonObject o = new JsonObject();
            o.addProperty("username", account.username);
            o.addProperty("uuid", account.uuid);
            o.addProperty("access_token", account.accessToken);
            o.addProperty("refresh_token", account.refreshToken);
            list.add(o);
        }
        JsonObject root = new JsonObject();
        if (selected >= 0 && selected < accounts.size()) {
            root.addProperty("selected", Integer.valueOf(selected));
        } else {
            root.add("selected", JsonNull.INSTANCE);
        }
        root.add("accounts", list);
        File file = file();
        File next = new File(file.getPath() + ".new");
        Files.createDirectories(file.getParentFile().toPath());
        Files.write(next.toPath(), WindowsVault.seal(root.toString().getBytes(StandardCharsets.UTF_8)));
        Files.move(next.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    int indexOf(String uuid) {
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).uuid.equals(uuid)) {
                return i;
            }
        }
        return -1;
    }

    void select(Account account) {
        int index = indexOf(account.uuid);
        if (index < 0) {
            accounts.add(account);
            selected = accounts.size() - 1;
        } else {
            accounts.set(index, account);
            selected = index;
        }
    }

    void remove(String uuid) {
        int index = indexOf(uuid);
        if (index < 0) {
            return;
        }
        accounts.remove(index);
        if (selected == index) {
            selected = accounts.isEmpty() ? -1 : 0;
        } else if (selected > index) {
            selected--;
        }
    }
}