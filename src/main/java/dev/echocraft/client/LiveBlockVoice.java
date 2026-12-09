package dev.echocraft.client;

import dev.echocraft.voice.VoiceProfileStore;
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
        if (minecraft == null || minecraft.level == null || pos == null) return;
        String id = BuiltInRegistries.BLOCK.getKey(minecraft.level.getBlockState(pos).getBlock()).toString();
        short[] samples = VoiceProfileStore.get(id);
        if (samples.length == 0) return;
        stop(minecraft);
        activePos = pos.immutable();
        activeSound = new EchoCraftVoiceSound(activePos, samples, true);
        minecraft.getSoundManager().play(activeSound);
    }

    public static void tick(Minecraft minecraft) {
        if (activeSound == null) return;
        if (minecraft == null || minecraft.player == null || minecraft.level == null
                || !minecraft.options.keyAttack.isDown()
                || !(minecraft.hitResult instanceof BlockHitResult hit)
                || !hit.getBlockPos().equals(activePos)) {
            stop(minecraft);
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
