package dev.echocraft.client;

import dev.echocraft.voice.VoiceProfileStore;
import dev.echocraft.voice.WorldProfileKey;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.BlockHitResult;

/** Owns the single live block-voice loop while the player is actively mining. */
public final class LiveBlockVoice {
    private static EchoCraftVoiceSound activeSound;
    private static BlockPos activePos;

    private LiveBlockVoice() {}

    public static void start(Minecraft minecraft, BlockPos pos) {
        if (minecraft == null || minecraft.player == null || minecraft.level == null || pos == null) return;
        String id = BuiltInRegistries.BLOCK.getKey(minecraft.level.getBlockState(pos).getBlock()).toString();
        short[] samples = VoiceProfileStore.getBlockProfile(WorldProfileKey.block(minecraft, id), id);
        if (samples.length == 0) return;
        stop(minecraft);
        activePos = pos.immutable();
        activeSound = new EchoCraftVoiceSound(activePos, samples, true);
        minecraft.getSoundManager().play(activeSound);
    }

    public static void tick(Minecraft minecraft) {
        if (minecraft == null || minecraft.player == null || minecraft.level == null) {
            stop(minecraft);
            return;
        }
        if (minecraft.screen != null || !minecraft.options.keyAttack.isDown()) {
            stop(minecraft);
            return;
        }

        if (!(minecraft.hitResult instanceof BlockHitResult hit)) {
            stop(minecraft);
            return;
        }

        BlockPos target = hit.getBlockPos();
        if (minecraft.level.getBlockState(target).isAir()) {
            stop(minecraft);
            return;
        }
        if (activeSound != null && target.equals(activePos)) return;

        // The player moved from the recorded block to another block while holding
        // attack. Stop the previous loop, then route the new target normally:
        // saved profile = live voice; no profile = open its editor instead of mining.
        stop(minecraft);
        String id = BuiltInRegistries.BLOCK.getKey(
                minecraft.level.getBlockState(target).getBlock()).toString();
        if (VoiceProfileStore.getBlockProfile(WorldProfileKey.block(minecraft, id), id).length > 0) {
            start(minecraft, target);
        } else {
            minecraft.setScreen(new EchoCraftScreen(target));
        }
    }

    public static boolean isPlayingAt(BlockPos pos) {
        return activeSound != null && activePos != null && activePos.equals(pos);
    }

    public static void stop(Minecraft minecraft) {
        if (activeSound != null && minecraft != null) {
            minecraft.getSoundManager().stop(activeSound);
        }
        activeSound = null;
        activePos = null;
    }
}
