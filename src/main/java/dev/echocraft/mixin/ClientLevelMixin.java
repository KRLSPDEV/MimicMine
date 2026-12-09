package dev.echocraft.mixin;

import dev.echocraft.EchoCraftConfig;
import dev.echocraft.client.EchoCraftVoiceSound;
import dev.echocraft.voice.VoiceProfileStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(
            method = "playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void echocraft$replaceUnlockedBlockBreak(double x, double y, double z,
            SoundEvent sound, SoundSource source, float volume, float pitch,
            boolean distanceDelay, CallbackInfo ci) {
        if (!EchoCraftConfig.replaceBreakSounds()) return;
        if (source != SoundSource.BLOCKS) return;
        ClientLevel level = (ClientLevel) (Object) this;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != level) return;

        BlockPos pos = BlockPos.containing(x, y, z);
        BlockState state = level.getBlockState(pos);
        if (!sound.equals(state.getSoundType().getBreakSound())) return;

        String blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        short[] voice = VoiceProfileStore.get(blockId);
        if (voice.length == 0) return;

        ci.cancel();
        minecraft.getSoundManager().play(new EchoCraftVoiceSound(pos, voice));
    }
}
