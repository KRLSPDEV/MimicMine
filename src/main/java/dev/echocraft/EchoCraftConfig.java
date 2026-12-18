package dev.echocraft;

import net.fabricmc.loader.api.FabricLoader;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class EchoCraftConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("echocraft.properties");
    private static boolean replaceBreakSounds = true;
    private static boolean mobSoundsEnabled = true;
    private static int playbackVolumePercent = 100;
    private static int recordingLimitSeconds = 30;

    private EchoCraftConfig() {}

    public static synchronized void load() {
        Properties p = new Properties();
        if (!Files.exists(FILE)) return;
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            replaceBreakSounds = Boolean.parseBoolean(p.getProperty("replaceBreakSounds", "true"));
            mobSoundsEnabled = Boolean.parseBoolean(p.getProperty("mobSoundsEnabled", "true"));
            playbackVolumePercent = clamp(Integer.parseInt(p.getProperty("playbackVolumePercent", "100")), 25, 150);
            recordingLimitSeconds = clamp(Integer.parseInt(p.getProperty("recordingLimitSeconds", "30")), 5, 30);
        } catch (Exception ignored) {
            replaceBreakSounds = true;
            mobSoundsEnabled = true;
            playbackVolumePercent = 100;
            recordingLimitSeconds = 30;
        }
    }

    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }

    public static synchronized boolean replaceBreakSounds() { return replaceBreakSounds; }
    public static synchronized boolean mobSoundsEnabled() { return mobSoundsEnabled; }
    public static synchronized int playbackVolumePercent() { return playbackVolumePercent; }
    public static synchronized float playbackVolume() { return playbackVolumePercent / 100.0F; }
    public static synchronized int recordingLimitSeconds() { return recordingLimitSeconds; }

    public static synchronized void setReplaceBreakSounds(boolean value) { replaceBreakSounds=value; save(); }
    public static synchronized void setMobSoundsEnabled(boolean value) { mobSoundsEnabled=value; save(); }
    public static synchronized void setPlaybackVolumePercent(int value) { playbackVolumePercent=clamp(value,25,150); save(); }
    public static synchronized void setRecordingLimitSeconds(int value) { recordingLimitSeconds=clamp(value,5,30); save(); }

    private static void save() {
        Properties p = new Properties();
        p.setProperty("replaceBreakSounds", Boolean.toString(replaceBreakSounds));
        p.setProperty("mobSoundsEnabled", Boolean.toString(mobSoundsEnabled));
        p.setProperty("playbackVolumePercent", Integer.toString(playbackVolumePercent));
        p.setProperty("recordingLimitSeconds", Integer.toString(recordingLimitSeconds));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "MimicMine settings");
            }
        } catch (Exception ignored) {
            // Keep current-session settings if disk storage is unavailable.
        }
    }
}
