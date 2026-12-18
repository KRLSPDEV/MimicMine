package dev.echocraft.client;

import dev.echocraft.EchoCraftClient;
import dev.echocraft.EchoCraftConfig;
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
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public final class MobVoiceSound extends AbstractSoundInstance implements net.fabricmc.fabric.api.client.sound.v1.FabricSoundInstance {
    private static final ThreadLocal<Boolean> ORIGINAL_PREVIEW = ThreadLocal.withInitial(() -> false);
    private static final Map<UUID, Long> AMBIENT_END_TIMES = new ConcurrentHashMap<>();
    private final short[] samples;

    public MobVoiceSound(Entity entity, short[] samples) {
        super(EchoCraftClient.VOICE_SOUND_ID, SoundSource.NEUTRAL, RandomSource.create());
        this.x=entity.getX(); this.y=entity.getY(); this.z=entity.getZ(); this.samples=samples.clone();
        this.volume = EchoCraftConfig.playbackVolume();
    }

    public static boolean isOriginalPreview() { return ORIGINAL_PREVIEW.get(); }

    /** Prevents a mob's next idle trigger from layering over its previous voice clip. */
    public static boolean tryStartAmbient(Entity entity, int sampleCount) {
        long now = System.nanoTime();
        UUID id = entity.getUUID();
        Long end = AMBIENT_END_TIMES.get(id);
        if (end != null && now < end) return false;
        long durationNanos = Math.max(250_000_000L, (long) sampleCount * 1_000_000_000L / 48000L);
        AMBIENT_END_TIMES.put(id, now + durationNanos);
        if (AMBIENT_END_TIMES.size() > 256) AMBIENT_END_TIMES.entrySet().removeIf(e -> e.getValue() < now);
        return true;
    }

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