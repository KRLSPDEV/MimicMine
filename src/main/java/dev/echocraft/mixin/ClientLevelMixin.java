package dev.echocraft.mixin;

import dev.echocraft.EchoCraftConfig;
import dev.echocraft.client.EchoCraftVoiceSound;
import dev.echocraft.client.LiveBlockVoice;
import dev.echocraft.client.OriginalBlockSoundPreview;
import dev.echocraft.client.MobVoiceSound;
import dev.echocraft.mixin.LivingEntitySoundInvoker;
import dev.echocraft.mixin.MobSoundInvoker;
import dev.echocraft.voice.VoiceProfileStore;
import dev.echocraft.voice.WorldProfileKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(
            method = "playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V",
            at = @At("HEAD"), cancellable = true
    )
    private void mimicmine$replaceBlockBreakSound(double x, double y, double z,
            SoundEvent sound, SoundSource source, float volume, float pitch,
            boolean distanceDelay, CallbackInfo ci) {
        if (source != SoundSource.BLOCKS || OriginalBlockSoundPreview.isPlaying()) return;
        ClientLevel level = (ClientLevel) (Object) this;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != level) return;
        BlockPos pos = BlockPos.containing(x, y, z);

        if (LiveBlockVoice.isPlayingAt(pos)) {
            LiveBlockVoice.stop(minecraft);
            ci.cancel();
            return;
        }
        if (!EchoCraftConfig.replaceBreakSounds()) return;

        BlockState state = level.getBlockState(pos);
        if (!sound.equals(state.getSoundType().getBreakSound())) return;
        String blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        short[] voice = VoiceProfileStore.getBlockProfile(WorldProfileKey.block(minecraft, blockId), blockId);
        if (voice.length == 0) return;
        ci.cancel();
        minecraft.getSoundManager().play(new EchoCraftVoiceSound(pos, voice));
    }

    /**
     * Server-originated mob sounds arrive on the client as entity-associated local sounds.
     * Intercept them here as a fallback because client-side AI sound methods are not always called
     * for remote mobs.
     */
    @Inject(
            method = "playLocalSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V",
            at = @At("HEAD"), cancellable = true, require = 0
    )
    private void mimicmine$replaceEntityVoice(Entity entity, SoundEvent sound,
            SoundSource source, float volume, float pitch, CallbackInfo ci) {
        if (!(entity instanceof Mob mob) || MobVoiceSound.isOriginalPreview()
                || !EchoCraftConfig.mobSoundsEnabled()) return;
        ClientLevel level = (ClientLevel) (Object) this;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != level || !level.isClientSide()) return;

        String id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
        String profile = null;
        try {
            SoundEvent ambient = ((MobSoundInvoker) mob).mimicmine$invokeGetAmbientSound();
            if (ambient != null && ambient.equals(sound)) {
                profile = WorldProfileKey.mob(minecraft, id, "idle");
            } else {
                DamageSource generic = mob.damageSources().generic();
                SoundEvent hurt = ((LivingEntitySoundInvoker) (LivingEntity) mob)
                        .mimicmine$invokeGetHurtSound(generic);
                if (hurt != null && hurt.equals(sound)) profile = WorldProfileKey.mob(minecraft, id, "hit");
            }
        } catch (RuntimeException ignored) {
            return;
        }
        if (profile == null) return;
        short[] samples = VoiceProfileStore.get(profile);
        if (samples.length == 0) return;
        ci.cancel();
        minecraft.getSoundManager().play(new MobVoiceSound(mob, samples));
    }
}
