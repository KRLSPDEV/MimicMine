package dev.echocraft.voice;

import net.fabricmc.loader.api.FabricLoader;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Persistent local voice copies, keyed by Minecraft block ID.
 * Each block profile is stored separately under config/echocraft/blocks.
 */
public final class VoiceProfileStore {
    private static final int MAGIC = 0x4543484F; // "ECHO"
    private static final int FORMAT_VERSION = 1;
    private static final int MAX_SAMPLES = 1_440_000; // 30 seconds at 48 kHz
    private static final Path DIRECTORY = FabricLoader.getInstance().getConfigDir()
            .resolve("echocraft").resolve("blocks");
    private static final Map<String, short[]> PROFILES = new LinkedHashMap<>();

    private VoiceProfileStore() {}

    /** Loads all previously saved block profiles when the client starts. */
    public static synchronized void loadAll() {
        PROFILES.clear();
        if (!Files.isDirectory(DIRECTORY)) return;

        try (DirectoryStream<Path> files = Files.newDirectoryStream(DIRECTORY, "*.ecv")) {
            for (Path file : files) {
                try {
                    String encodedId = file.getFileName().toString();
                    encodedId = encodedId.substring(0, encodedId.length() - 4);
                    String blockId = new String(Base64.getUrlDecoder().decode(encodedId),
                            java.nio.charset.StandardCharsets.UTF_8);
                    short[] samples = readProfile(file);
                    if (samples.length >= 2_400) {
                        PROFILES.put(blockId, samples);
                    }
                } catch (Exception ignored) {
                    // Ignore a damaged profile and continue loading the others.
                }
            }
        } catch (IOException ignored) {
            // The mod remains usable for this session if storage is unavailable.
        }
    }

    public static synchronized boolean save(String blockId, short[] samples) {
        if (blockId == null || blockId.isBlank() || samples == null
                || samples.length < 2_400 || samples.length > MAX_SAMPLES) {
            return false;
        }

        try {
            Files.createDirectories(DIRECTORY);
            String encodedId = Base64.getUrlEncoder().withoutPadding().encodeToString(
                    blockId.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            Path destination = DIRECTORY.resolve(encodedId + ".ecv");
            Path temporary = DIRECTORY.resolve(encodedId + ".tmp");

            try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(temporary))) {
                out.writeInt(MAGIC);
                out.writeInt(FORMAT_VERSION);
                out.writeInt(samples.length);
                for (short sample : samples) out.writeShort(sample);
            }

            try {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }

            PROFILES.put(blockId, samples.clone());
            return true;
        } catch (IOException | RuntimeException ignored) {
            return false;
        }
    }

    private static short[] readProfile(Path file) throws IOException {
        try (DataInputStream in = new DataInputStream(Files.newInputStream(file))) {
            if (in.readInt() != MAGIC || in.readInt() != FORMAT_VERSION) return new short[0];
            int count = in.readInt();
            if (count < 2_400 || count > MAX_SAMPLES) return new short[0];
            short[] samples = new short[count];
            for (int i = 0; i < count; i++) samples[i] = in.readShort();
            if (in.read() != -1) return new short[0];
            return samples;
        }
    }

    /**
     * Reads a world-scoped block profile and migrates profiles created by older
     * releases (which used the plain block ID) into the first world that uses them.
     * The legacy entry is deleted after migration so it cannot leak into other worlds.
     */
    public static synchronized short[] getBlockProfile(String worldKey, String legacyBlockId) {
        short[] scoped = PROFILES.get(worldKey);
        if (scoped != null) return scoped.clone();

        short[] legacy = PROFILES.get(legacyBlockId);
        if (legacy == null) return new short[0];
        short[] copy = legacy.clone();
        if (!save(worldKey, copy)) return new short[0];

        PROFILES.remove(legacyBlockId);
        try {
            String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(
                    legacyBlockId.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            Files.deleteIfExists(DIRECTORY.resolve(encoded + ".ecv"));
        } catch (IOException ignored) {
            // The in-memory legacy entry is removed; a stale disk file is not loaded again
            // by this migration path in the current session.
        }
        return copy;
    }

    /** Deletes one locally saved voice profile and its backing file. */
    public static synchronized boolean delete(String profileKey) {
        if (profileKey == null || profileKey.isBlank()) return false;
        PROFILES.remove(profileKey);
        try {
            String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(
                    profileKey.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return Files.deleteIfExists(DIRECTORY.resolve(encoded + ".ecv")) || !PROFILES.containsKey(profileKey);
        } catch (IOException | RuntimeException ignored) {
            return false;
        }
    }

    public static synchronized boolean hasProfile(String blockId) {
        return PROFILES.containsKey(blockId);
    }

    public static synchronized short[] get(String blockId) {
        short[] samples = PROFILES.get(blockId);
        return samples == null ? new short[0] : samples.clone();
    }
}
