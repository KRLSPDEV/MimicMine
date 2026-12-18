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
    private static long mimicmine$lastMobEditorOpenNanos;

    private static boolean mimicmine$openMobEditor(Minecraft minecraft, Mob mob) {
        long now = System.nanoTime();
        if (now - mimicmine$lastMobEditorOpenNanos < 750_000_000L) return false;
        mimicmine$lastMobEditorOpenNanos = now;
        minecraft.setScreen(new MobVoiceScreen(mob));
        return true;
    }
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void mimicmine$openOnBlockOrMobAttack(CallbackInfoReturnable<Boolean> cir) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) return;

        // On touch devices, the attack control calls startAttack. Check entity hits
        // here so tapping a mob opens its editor instead of attacking it.
        if (minecraft.hitResult instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof Mob mob) {
            // Always open the replica editor from the attack/tap control.
            // This keeps the editor reachable after a profile has already been saved,
            // including on touchscreen layouts where entity interaction maps to attack.
            if (mimicmine$openMobEditor(minecraft, mob)) {
                cir.setReturnValue(false);
                return;
            }
        }

        if (minecraft.hitResult instanceof BlockHitResult blockHit) {
            var pos = blockHit.getBlockPos();
            String blockId = BuiltInRegistries.BLOCK.getKey(
                    minecraft.level.getBlockState(pos).getBlock()).toString();
            if (VoiceProfileStore.getBlockProfile(WorldProfileKey.block(minecraft, blockId), blockId).length > 0) {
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
            if (mimicmine$openMobEditor(minecraft, mob)) ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mimicmine$tickLiveBlockVoice(CallbackInfo ci) {
        LiveBlockVoice.tick((Minecraft) (Object) this);
    }
}
