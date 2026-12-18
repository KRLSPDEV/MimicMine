package dev.echocraft.mixin;

import dev.echocraft.EchoCraftConfig;
import dev.echocraft.client.MobVoiceSound;
import dev.echocraft.voice.VoiceProfileStore;
import dev.echocraft.voice.WorldProfileKey;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public abstract class MobAmbientSoundMixin {
    @Inject(method="playAmbientSound", at=@At("HEAD"), cancellable=true, require=0)
    private void mimicmine$replaceAmbient(CallbackInfo ci) {
        if (MobVoiceSound.isOriginalPreview() || !EchoCraftConfig.mobSoundsEnabled()) return;
        Mob mob=(Mob)(Object)this;
        Minecraft mc=Minecraft.getInstance();
        if (mc.level != mob.level() || !mob.level().isClientSide()) return;
        String id=BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
        short[] samples=VoiceProfileStore.get(WorldProfileKey.mob(mc, id, "idle"));
        if(samples.length==0)return;
        ci.cancel();
        if (!MobVoiceSound.tryStartAmbient(mob, samples.length)) return;
        mc.getSoundManager().play(new MobVoiceSound(mob,samples));
    }
}