package dev.elistrr.com.account;

import dev.elistrr.com.ComDebug;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class AccountSkin {
    private static final Map<String, AccountSkin> SKINS = new ConcurrentHashMap<String, AccountSkin>();
    private static final Set<String> ASKED = ConcurrentHashMap.newKeySet();

    public final BufferedImage image;
    public final boolean slim;

    AccountSkin(BufferedImage image, boolean slim) {
        this.image = image;
        this.slim = slim;
    }

    public static AccountSkin of(String playerId) {
        final String uuid = playerId.replace("-", "");
        if (uuid.length() == 32 && ASKED.add(uuid)) {
            Thread loader = new Thread(() -> load(uuid), "Com Skin");
            loader.setDaemon(true);
            loader.start();
        }
        return SKINS.get(uuid);
    }

    static void store(String uuid, AccountSkin skin) {
        String id = uuid.replace("-", "");
        SKINS.put(id, skin);
        try {
            File file = AccountStore.skinFile(id, skin.slim);
            Files.createDirectories(file.getParentFile().toPath());
            ImageIO.write(skin.image, "png", file);
            Files.deleteIfExists(AccountStore.skinFile(id, !skin.slim).toPath());
        } catch (IOException ex) {
            ComDebug.log("skin could not be saved: " + ex);
        }
    }

    private static void load(String uuid) {
        for (int i = 0; i < 2; i++) {
            File file = AccountStore.skinFile(uuid, i == 1);
            try {
                BufferedImage image = file.isFile() ? ImageIO.read(file) : null;
                if (image != null) {
                    SKINS.put(uuid, new AccountSkin(image, i == 1));
                }
            } catch (IOException ex) {
                ComDebug.log("saved skin could not be read: " + ex);
            }
        }
        try {
            AccountSkin fresh = MicrosoftLogin.downloadSkin(uuid);
            if (fresh != null) {
                store(uuid, fresh);
            }
        } catch (IOException ex) {
            ComDebug.log("skin could not be downloaded: " + ex);
        }
    }
}