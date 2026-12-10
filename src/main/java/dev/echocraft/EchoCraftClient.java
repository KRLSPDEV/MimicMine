package dev.echocraft;

import dev.echocraft.client.MobVoiceScreen;
import dev.echocraft.voice.VoiceProfileStore;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Registry;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;

public final class EchoCraftClient implements ClientModInitializer {
    public static final Identifier VOICE_SOUND_ID = Identifier.fromNamespaceAndPath("mimicmine", "voice");
    public static final SoundEvent VOICE_SOUND = SoundEvent.createVariableRangeEvent(VOICE_SOUND_ID);

    @Override
    public void onInitializeClient() {
        EchoCraftConfig.load();
        VoiceProfileStore.loadAll();
        Registry.register(BuiltInRegistries.SOUND_EVENT, VOICE_SOUND_ID, VOICE_SOUND);

        // Use Fabric's entity-interaction callback so the editor opens consistently
        // for mouse, touch, and controller-based right-click interactions.
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (!world.isClientSide()
                    || player != minecraft.player
                    || hand != net.minecraft.world.InteractionHand.MAIN_HAND
                    || !player.isShiftKeyDown()
                    || !(entity instanceof Mob mob)) {
                return InteractionResult.PASS;
            }

            minecraft.setScreen(new MobVoiceScreen(mob));
            return InteractionResult.FAIL;
        });
    }
}
