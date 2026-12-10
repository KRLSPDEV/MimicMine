package dev.echocraft.mixin;

import dev.echocraft.client.EchoCraftScreen;
import dev.echocraft.client.LiveBlockVoice;
import dev.echocraft.client.MobVoiceScreen;
import dev.echocraft.voice.VoiceProfileStore;
import dev.echocraft.voice.WorldProfileKey;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void mimicmine$openOnBlockOrMobAttack(CallbackInfoReturnable<Boolean> cir) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) return;

        // On touch devices, the attack control calls startAttack. Check entity hits
        // here so tapping a mob opens its editor instead of attacking it.
        if (minecraft.hitResult instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof Mob mob) {
            String mobId = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
            boolean hasIdleVoice = VoiceProfileStore.hasProfile("mob:" + mobId + ":idle");
            boolean hasHitVoice = VoiceProfileStore.hasProfile("mob:" + mobId + ":hit");
            // Open setup on the attack control only for a mob with no saved voice yet.
            // Once either voice is saved, attacks work normally. Use the interact control
            // to reopen the editor and record the other sound or change a recording.
            if (!hasIdleVoice && !hasHitVoice) {
                minecraft.setScreen(new MobVoiceScreen(mob));
                cir.setReturnValue(false);
            }
            return;
        }

        if (minecraft.hitResult instanceof BlockHitResult blockHit) {
            var pos = blockHit.getBlockPos();
            String blockId = BuiltInRegistries.BLOCK.getKey(
                    minecraft.level.getBlockState(pos).getBlock()).toString();
            if (VoiceProfileStore.hasProfile(blockId)) {
                LiveBlockVoice.start(minecraft, pos);
                return;
            }
            minecraft.setScreen(new EchoCraftScreen(pos));
            cir.setReturnValue(false);
        }
    }

    // Keep entity editor access available through the normal interact control too.
    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void mimicmine$openMobEditor(CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) return;
        if (minecraft.hitResult instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof Mob mob) {
            minecraft.setScreen(new MobVoiceScreen(mob));
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mimicmine$tickLiveBlockVoice(CallbackInfo ci) {
        LiveBlockVoice.tick((Minecraft) (Object) this);
    }
}
