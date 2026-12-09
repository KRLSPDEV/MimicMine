package dev.echocraft.mixin;

import dev.echocraft.client.EchoCraftScreen;
import dev.echocraft.client.LiveBlockVoice;
import dev.echocraft.client.MobVoiceScreen;
import net.minecraft.world.phys.EntityHitResult;
import dev.echocraft.voice.VoiceProfileStore;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void echocraft$openOnBlockClick(CallbackInfoReturnable<Boolean> cir) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (minecraft.player == null || minecraft.level == null) return;
        if (minecraft.hitResult instanceof BlockHitResult blockHit) {
            String blockId = BuiltInRegistries.BLOCK.getKey(
                    minecraft.level.getBlockState(blockHit.getBlockPos()).getBlock()).toString();
            if (VoiceProfileStore.hasProfile(blockId)) {
                LiveBlockVoice.start(minecraft, blockHit.getBlockPos());
                return;
            }
            minecraft.setScreen(new EchoCraftScreen(blockHit.getBlockPos()));
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mimicmine$tickLiveBlockVoice(CallbackInfo ci) {
        LiveBlockVoice.tick((Minecraft) (Object) this);
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void mimicmine$openMobVoiceEditor(CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (minecraft.player == null || minecraft.level == null || !minecraft.player.isShiftKeyDown()) return;
        if (minecraft.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof net.minecraft.world.entity.Mob mob) {
            minecraft.setScreen(new MobVoiceScreen(mob));
            ci.cancel();
        }
    }
}
