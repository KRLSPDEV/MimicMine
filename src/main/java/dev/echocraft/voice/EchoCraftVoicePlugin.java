package dev.echocraft.voice;

import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.ClientSoundEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;

/**
 * Optional bridge to Simple Voice Chat. It taps the already-active mic stream,
 * so Android microphone access remains managed by the launcher/voice chat app.
 */
public final class EchoCraftVoicePlugin implements VoicechatPlugin {
    @Override
    public String getPluginId() {
        return "echocraft";
    }

    @Override
    public void initialize(de.maxhenkel.voicechat.api.VoicechatApi api) {
        VoiceCaptureBuffer.setVoicechatAvailable();
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(ClientSoundEvent.class,
                event -> VoiceCaptureBuffer.accept(event.getRawAudio()));
    }
}
