package dev.echocraft.voice;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

/** Creates stable per-world keys for block voice profiles. */
public final class WorldProfileKey {
    private static final String SESSION_FALLBACK = UUID.randomUUID().toString();

    private WorldProfileKey() {}

    public static String block(Minecraft minecraft, String blockId) {
        return "world:" + worldIdentity(minecraft) + ":block:" + blockId;
    }

    public static String mob(Minecraft minecraft, String entityId, String soundType) {\n        return "world:" + worldIdentity(minecraft) + ":mob:" + entityId + ":" + soundType;\n    }\n\n    private static String worldIdentity(Minecraft minecraft) {
        if (minecraft != null) {
            MinecraftServer integrated = minecraft.getSingleplayerServer();
            if (integrated != null) {
                try {
                    Path root = integrated.getWorldPath(LevelResource.ROOT);
                    return "singleplayer:" + root.toAbsolutePath().normalize();
                } catch (RuntimeException ignored) {
                    // Fall through to the multiplayer/session identity.
                }
            }

            var server = minecraft.getCurrentServer();
            if (server != null && server.ip != null && !server.ip.isBlank()) {
                return "multiplayer:" + server.ip.trim().toLowerCase(Locale.ROOT);
            }
        }

        // If the world identity cannot be resolved, isolate profiles to this client
        // session rather than accidentally sharing them between unrelated worlds.
        return "session:" + SESSION_FALLBACK;
    }
}
