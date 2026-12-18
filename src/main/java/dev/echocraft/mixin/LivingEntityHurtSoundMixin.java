package dev.echocraft.mixin;

import dev.echocraft.EchoCraftConfig;
import dev.echocraft.client.MobVoiceSound;
import dev.echocraft.voice.VoiceProfileStore;
import dev.echocraft.voice.WorldProfileKey;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityHurtSoundMixin {
    @Inject(method="playHurtSound", at=@At("HEAD"), cancellable=true, require=0)
    private void mimicmine$replaceHurt(DamageSource source, CallbackInfo ci) {
        if (MobVoiceSound.isOriginalPreview() || !EchoCraftConfig.mobSoundsEnabled()) return;
        LivingEntity entity=(LivingEntity)(Object)this;
        Minecraft mc=Minecraft.getInstance();
        if(mc.level != entity.level() || !entity.level().isClientSide())return;
        String id=BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        short[] samples=VoiceProfileStore.get(WorldProfileKey.mob(mc, id, "hit"));
        if(samples.length==0)return;
        ci.cancel();
        mc.getSoundManager().play(new MobVoiceSound(entity,samples));
    }
}