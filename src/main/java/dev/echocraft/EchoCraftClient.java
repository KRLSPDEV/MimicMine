package dev.echocraft;

import net.fabricmc.api.ClientModInitializer;
import dev.echocraft.EchoCraftConfig;
import dev.echocraft.voice.VoiceProfileStore;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Registry;

public final class EchoCraftClient implements ClientModInitializer {
    public static final Identifier VOICE_SOUND_ID = Identifier.fromNamespaceAndPath("mimicmine", "voice");
    public static final SoundEvent VOICE_SOUND = SoundEvent.createVariableRangeEvent(VOICE_SOUND_ID);

    @Override
    public void onInitializeClient() {
        EchoCraftConfig.load();
        VoiceProfileStore.loadAll();
        Registry.register(BuiltInRegistries.SOUND_EVENT, VOICE_SOUND_ID, VOICE_SOUND);
    }
}