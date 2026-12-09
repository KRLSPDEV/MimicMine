package dev.echocraft.client;

import dev.echocraft.EchoCraftClient;
import dev.echocraft.mixin.LivingEntitySoundInvoker;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import java.util.concurrent.CompletableFuture;

public final class MobVoiceSound extends AbstractSoundInstance implements net.fabricmc.fabric.api.client.sound.v1.FabricSoundInstance {
    private static final ThreadLocal<Boolean> ORIGINAL_PREVIEW = ThreadLocal.withInitial(() -> false);
    private final short[] samples;

    public MobVoiceSound(Entity entity, short[] samples) {
        super(EchoCraftClient.VOICE_SOUND_ID, SoundSource.NEUTRAL, RandomSource.create());
        this.x=entity.getX(); this.y=entity.getY(); this.z=entity.getZ(); this.samples=samples.clone();
    }

    public static boolean isOriginalPreview() { return ORIGINAL_PREVIEW.get(); }

    public static void playOriginal(Mob mob, boolean hit) {
        ORIGINAL_PREVIEW.set(true);
        try {
            if (hit) {
                ((LivingEntitySoundInvoker)(LivingEntity)mob).mimicmine$invokePlayHurtSound(mob.damageSources().generic());
            } else {
                mob.playAmbientSound();
            }
        } finally {
            ORIGINAL_PREVIEW.set(false);
        }
    }

    @Override public CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary loader, Identifier id, boolean repeatInstantly) {
        return CompletableFuture.completedFuture(new EchoCraftAudioStream(samples));
    }
}