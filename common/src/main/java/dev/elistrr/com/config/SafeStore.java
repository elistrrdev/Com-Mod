package dev.elistrr.com.config;

import dev.elistrr.com.ComDebug;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;

public final class SafeStore {
    public interface Parser<T> {
        T parse(Reader reader) throws Exception;
    }

    private static final Set<String> LOCKED = new HashSet<String>();

    private SafeStore() {
    }

    public static synchronized <T> T load(File file, Parser<T> parser) {
        if (!file.isFile()) {
            return null;
        }
        File backup = sibling(file, ".bak");
        T value = read(file, parser);
        if (value != null) {
            copy(file, backup);
            return value;
        }
        if (!copy(file, sibling(file, ".broken"))) {
            LOCKED.add(file.getAbsolutePath());
        }
        ComDebug.log(file.getName() + " could not be read, using the backup");
        return backup.isFile() ? read(backup, parser) : null;
    }

    public static synchronized boolean save(File file, String text) {
        if (LOCKED.contains(file.getAbsolutePath())) {
            return false;
        }
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        File temp = sibling(file, ".tmp");
        try {
            FileOutputStream out = new FileOutputStream(temp);
            try {
                out.write(text.getBytes(StandardCharsets.UTF_8));
                out.getFD().sync();
            } finally {
                out.close();
            }
            try {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException ex) {
            ComDebug.log(file.getName() + " save error: " + ex);
            return false;
        }
    }

    private static <T> T read(File file, Parser<T> parser) {
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            return parser.parse(reader);
        } catch (Throwable ex) {
            ComDebug.log(file.getName() + " load error: " + ex);
            return null;
        }
    }

    private static boolean copy(File from, File to) {
        try {
            Files.copy(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    private static File sibling(File file, String suffix) {
        return new File(file.getAbsoluteFile().getParentFile(), file.getName() + suffix);
    }
}