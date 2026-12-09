package dev.echocraft.client;

import dev.echocraft.EchoCraftClient;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import java.util.concurrent.CompletableFuture;

public final class MobVoiceSound extends AbstractSoundInstance implements net.fabricmc.fabric.api.client.sound.v1.FabricSoundInstance {
    private final short[] samples;
    public MobVoiceSound(Entity entity, short[] samples) {
        super(EchoCraftClient.VOICE_SOUND_ID, SoundSource.NEUTRAL, RandomSource.create());
        this.x=entity.getX(); this.y=entity.getY(); this.z=entity.getZ(); this.samples=samples.clone();
    }
    @Override public CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary loader, Identifier id, boolean repeatInstantly) {
        return CompletableFuture.completedFuture(new EchoCraftAudioStream(samples));
    }
}