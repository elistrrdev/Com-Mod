package dev.elistrr.com;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public final class ComDebug {
    private static final Object LOCK = new Object();
    private static final SimpleDateFormat FMT = new SimpleDateFormat("HH:mm:ss.SSS");

    private ComDebug() {
    }

    public static void log(String message) {
        String path = System.getProperty("com.debug.log");
        if (path == null || path.trim().isEmpty()) {
            return;
        }
        synchronized (LOCK) {
            File f = new File(path);
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (FileWriter w = new FileWriter(f, true)) {
                w.write("[" + FMT.format(new Date()) + "] " + message + "\n");
                w.flush();
            } catch (Throwable ignored) {
            }
        }
    }
}