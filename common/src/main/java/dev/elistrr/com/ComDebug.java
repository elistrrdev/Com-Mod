package dev.elistrr.com;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public final class ComDebug {
    private static final String LOG_PATH = System.getProperty("com.debug.log");
    private static final SimpleDateFormat FMT = new SimpleDateFormat("HH:mm:ss.SSS");
    private static final Object FILE_LOCK = new Object();
    private static final StringBuilder PENDING = new StringBuilder();
    private static boolean started = false;

    private ComDebug() {
    }

    public static boolean isEnabled() {
        return LOG_PATH != null && !LOG_PATH.trim().isEmpty();
    }

    public static void log(String message) {
        if (!isEnabled()) {
            return;
        }
        synchronized (PENDING) {
            PENDING.append('[').append(FMT.format(new Date())).append("] ").append(message).append('\n');
            if (!started) {
                start();
            }
            PENDING.notify();
        }
    }

    private static void start() {
        started = true;
        Thread writer = new Thread("Com-Mod log") {
            @Override
            public void run() {
                try {
                    while (true) {
                        synchronized (PENDING) {
                            while (PENDING.length() == 0) {
                                PENDING.wait();
                            }
                        }
                        flush();
                    }
                } catch (InterruptedException ignored) {
                }
            }
        };
        writer.setDaemon(true);
        writer.start();
        Runtime.getRuntime().addShutdownHook(new Thread("Com-Mod log end") {
            @Override
            public void run() {
                flush();
            }
        });
    }

    private static void flush() {
        synchronized (FILE_LOCK) {
            String text;
            synchronized (PENDING) {
                text = PENDING.toString();
                PENDING.setLength(0);
            }
            if (text.isEmpty()) {
                return;
            }
            File f = new File(LOG_PATH);
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (FileWriter w = new FileWriter(f, true)) {
                w.write(text);
            } catch (Throwable ignored) {
            }
        }
    }
}