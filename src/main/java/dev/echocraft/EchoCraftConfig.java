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

    private EchoCraftConfig() {}

    public static synchronized void load() {
        Properties properties = new Properties();
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) {
                properties.load(in);
                replaceBreakSounds = Boolean.parseBoolean(properties.getProperty("replaceBreakSounds", "true"));
            } catch (Exception ignored) {
                replaceBreakSounds = true;
            }
        }
    }

    public static synchronized boolean replaceBreakSounds() {
        return replaceBreakSounds;
    }

    public static synchronized void setReplaceBreakSounds(boolean enabled) {
        replaceBreakSounds = enabled;
        Properties properties = new Properties();
        properties.setProperty("replaceBreakSounds", Boolean.toString(enabled));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                properties.store(out, "EchoCraft settings");
            }
        } catch (Exception ignored) {
            // Keep the setting for this session even if the config folder is unavailable.
        }
    }
}
