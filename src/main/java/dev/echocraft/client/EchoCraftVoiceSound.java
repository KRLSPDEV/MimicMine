package dev.echocraft.client;

import dev.echocraft.EchoCraftClient;
import dev.echocraft.EchoCraftConfig;
import net.fabricmc.fabric.api.client.sound.v1.FabricSoundInstance;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

import java.util.concurrent.CompletableFuture;

/** Captured voice sound positioned at the block being mined. */
public final class EchoCraftVoiceSound extends AbstractSoundInstance implements FabricSoundInstance {
    private final short[] samples;
    private final boolean looping;

    public EchoCraftVoiceSound(BlockPos pos, short[] samples) {
        this(pos, samples, false);
    }

    public EchoCraftVoiceSound(BlockPos pos, short[] samples, boolean looping) {
        super(EchoCraftClient.VOICE_SOUND_ID, SoundSource.BLOCKS, RandomSource.create());
        this.x = pos.getX() + 0.5;
        this.y = pos.getY() + 0.5;
        this.z = pos.getZ() + 0.5;
        this.samples = samples == null ? new short[0] : samples.clone();
        this.looping = looping;
        this.volume = EchoCraftConfig.playbackVolume();
    }

    @Override
    public CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary loader, Identifier id, boolean repeatInstantly) {
        return CompletableFuture.completedFuture(new EchoCraftAudioStream(this.samples, this.looping));
    }
}
