package dev.elistrr.com.config;

import dev.elistrr.com.ComRuntime;

import java.awt.FileDialog;
import java.awt.Frame;
import java.io.File;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ComProfileIO {
    private static final AtomicBoolean DIALOG_OPEN = new AtomicBoolean(false);
    private static volatile String lastStatus = "";
    private static volatile long lastStatusTime = 0L;

    private ComProfileIO() {
    }

    public static String getActiveStatus() {
        if (lastStatus.isEmpty() || System.currentTimeMillis() - lastStatusTime > 4000L) {
            return "";
        }
        return lastStatus;
    }

    private static void setStatus(String msg) {
        lastStatus = msg;
        lastStatusTime = System.currentTimeMillis();
    }

    public static void exportActiveAsync() {
        if (!DIALOG_OPEN.compareAndSet(false, true)) {
            return;
        }
        final ProfileData snapshot = ComRuntime.getProfiles().getActiveProfile();
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                Frame frame = new Frame();
                try {
                    frame.setUndecorated(true);
                    frame.setAlwaysOnTop(true);
                    frame.setSize(1, 1);
                    frame.setLocationRelativeTo(null);
                    frame.setVisible(true);
                    frame.toFront();
                    frame.requestFocus();
                    FileDialog fd = new FileDialog(frame, "Export Com Profile", FileDialog.SAVE);
                    fd.setAlwaysOnTop(true);
                    String safeName = snapshot.name.replaceAll("[^a-zA-Z0-9._-]", "_");
                    if (safeName.isEmpty()) {
                        safeName = "Default";
                    }
                    fd.setFile(safeName + ".json");
                    fd.toFront();
                    fd.setVisible(true);
                    String dir = fd.getDirectory();
                    String file = fd.getFile();
                    if (dir != null && file != null) {
                        if (!file.toLowerCase().endsWith(".json")) {
                            file = file + ".json";
                        }
                        ComRuntime.getProfiles().exportProfile(snapshot, new File(dir, file));
                        setStatus("Exported profile");
                    }
                } catch (Throwable ex) {
                    setStatus("Export failed");
                } finally {
                    frame.dispose();
                    DIALOG_OPEN.set(false);
                }
            }
        }, "com-profile-export");
        t.setDaemon(true);
        t.start();
    }

    public static void importAsync() {
        if (!DIALOG_OPEN.compareAndSet(false, true)) {
            return;
        }
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                Frame frame = new Frame();
                try {
                    frame.setUndecorated(true);
                    frame.setAlwaysOnTop(true);
                    frame.setSize(1, 1);
                    frame.setLocationRelativeTo(null);
                    frame.setVisible(true);
                    frame.toFront();
                    frame.requestFocus();
                    FileDialog fd = new FileDialog(frame, "Import Com Profile", FileDialog.LOAD);
                    fd.setAlwaysOnTop(true);
                    fd.setFile("*.json");
                    fd.toFront();
                    fd.setVisible(true);
                    String dir = fd.getDirectory();
                    String file = fd.getFile();
                    if (dir != null && file != null) {
                        ComRuntime.getProfiles().importProfile(new File(dir, file));
                        setStatus("Imported profile");
                    }
                } catch (Throwable ex) {
                    setStatus("Import failed");
                } finally {
                    frame.dispose();
                    DIALOG_OPEN.set(false);
                }
            }
        }, "com-profile-import");
        t.setDaemon(true);
        t.start();
    }
}