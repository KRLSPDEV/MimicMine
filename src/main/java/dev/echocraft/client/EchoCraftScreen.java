package dev.echocraft.client;

import dev.echocraft.EchoCraftConfig;
import dev.echocraft.voice.VoiceCaptureBuffer;
import dev.echocraft.voice.VoiceProfileStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;

public final class EchoCraftScreen extends Screen {
    private final BlockPos blockPos;
    private final String blockId;
    private Button recordButton;
    private Button doneButton;
    private String message = "Play the original, then record your voice";

    public EchoCraftScreen(BlockPos blockPos) {
        super(Component.literal("EchoCraft"));
        this.blockPos = blockPos.immutable();
        Minecraft mc = Minecraft.getInstance();
        BlockState state = mc.level == null ? null : mc.level.getBlockState(blockPos);
        this.blockId = state == null ? "" : BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }

    @Override
    protected void init() {
        super.init();
        int x = this.width / 2;
        int y = this.height / 2;
        this.addRenderableWidget(Button.builder(Component.literal("Play Original"), b -> playOriginal())
                .bounds(x - 102, y - 38, 204, 20).build());
        this.recordButton = Button.builder(Component.literal("Record"), b -> startRecording())
                .bounds(x - 102, y + 45, 98, 20).build();
        this.addRenderableWidget(this.recordButton);
        this.doneButton = Button.builder(Component.literal("Done"), b -> finishRecording())
                .bounds(x + 4, y + 45, 98, 20).build();
        this.addRenderableWidget(this.doneButton);
        this.addRenderableWidget(Button.builder(Component.literal("Play Mine"), b -> playMine())
                .bounds(x - 102, y + 70, 98, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Use This"), b -> saveVoice())
                .bounds(x - 102, y + 126, 204, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Settings"), b ->
                this.minecraft.setScreen(new EchoCraftSettingsScreen(this)))
                .bounds(x + 4, y + 70, 98, 20).build());
    }

    private void playOriginal() {
        if (this.minecraft == null || this.minecraft.level == null) return;
        BlockState state = this.minecraft.level.getBlockState(this.blockPos);
        this.minecraft.level.playLocalSound(this.blockPos, state.getSoundType().getBreakSound(),
                SoundSource.BLOCKS, 1.0F, 1.0F, false);
    }

    private void startRecording() {
        if (VoiceCaptureBuffer.isVoicechatAvailable() && !VoiceCaptureBuffer.isRecording()) {
            VoiceCaptureBuffer.start();
            this.message = "Recording... tap Done whenever you're ready";
        } else {
            this.message = "Enable Simple Voice Chat first";
        }
    }

    private void finishRecording() {
        if (VoiceCaptureBuffer.isRecording()) {
            VoiceCaptureBuffer.stop();
            this.message = "Recording stopped - tap Play Mine to listen";
        }
    }

    private void playMine() {
        short[] samples = VoiceCaptureBuffer.copySamples();
        if (samples.length == 0) {
            this.message = "Record your voice first";
            return;
        }
        if (this.minecraft != null) {
            this.minecraft.getSoundManager().play(new EchoCraftVoiceSound(this.blockPos, samples));
            this.message = "Playing your voice copy";
        }
    }

    private void saveVoice() {
        if (VoiceCaptureBuffer.isRecording()) {
            this.message = "Tap Done before saving your recording";
            return;
        }
        if (VoiceProfileStore.save(this.blockId, VoiceCaptureBuffer.copySamples())) {
            this.message = "Saved! Break this block to hear your voice";
        } else {
            this.message = "No recording yet - record your voice first";
        }
    }

    private void drawWaveform(GuiGraphics g, int left, int top, int right, int bottom, int seed, int progress) {
        g.fill(left, top, right, bottom, 0xFF0B1427);
        int centerY = (top + bottom) / 2;
        int bars = 48;
        int available = right - left - 10;
        for (int i = 0; i < bars; i++) {
            int barX = left + 5 + i * available / bars;
            int wave = (int)(4 + Math.abs(Math.sin((i + seed) * 0.47) * Math.cos(i * 0.19)) * (bottom - top) * 0.36);
            if (progress >= 0 && i > progress * bars / 100) wave = 2;
            g.fill(barX, centerY - wave, barX + 2, centerY + wave,
                    progress >= 0 && i <= progress * bars / 100 ? 0xFF41D9E8 : 0xFF20B9D1);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, 0xFF0B1220);
        int x = this.width / 2;
        int y = this.height / 2;
        int left = x - 116, right = x + 116, top = y - 158, bottom = y + 158;
        g.fill(left - 3, top - 3, right + 3, bottom + 3, 0xFF090E19);
        g.fill(left, top, right, bottom, 0xFF18233A);
        g.fill(left + 3, top + 3, right - 3, bottom - 3, 0xFF111B30);
        g.fill(left + 7, top + 5, right - 7, top + 8, 0xFFFFC64A);

        String blockName = "Unknown block";
        if (this.minecraft != null && this.minecraft.level != null) {
            BlockState state = this.minecraft.level.getBlockState(this.blockPos);
            blockName = state.getBlock().getName().getString();
        }
        g.drawString(this.font, "ECHOCRAFT", left + 12, top + 16, 0xFF8BE9FD, false);
        g.drawString(this.font, blockName, left + 12, top + 31, 0xFFFFD166, false);
        g.drawString(this.font, "THE ORIGINAL BREAK SOUND", left + 9, top + 54, 0xFF39DDF4, false);
        drawWaveform(g, left + 9, top + 68, right - 9, top + 116, 2, -1);
        g.drawString(this.font, "YOUR VOICE COPY", left + 9, top + 137, 0xFFFF8585, false);
        int recordedPercent = Math.min(100, VoiceCaptureBuffer.getSampleCount() * 100 / VoiceCaptureBuffer.getMaxSamples());
        drawWaveform(g, left + 9, top + 151, right - 9, top + 195, 7, recordedPercent);
        g.drawString(this.font, "VOICE MATCH", left + 9, top + 224, 0xFFDCE6FF, false);
        g.fill(left + 9, top + 239, right - 9, top + 250, 0xFF26334D);
        g.drawString(this.font, "Accuracy check is still in development", left + 9, top + 254, 0xFF9EABC8, false);

        if (this.recordButton != null) this.recordButton.active =
                VoiceCaptureBuffer.isVoicechatAvailable() && !VoiceCaptureBuffer.isRecording();
        if (this.doneButton != null) this.doneButton.active = VoiceCaptureBuffer.isRecording();

        g.drawCenteredString(this.font, this.message, x, bottom - 27, 0xFFFFD166);
        String micStatus = !VoiceCaptureBuffer.isVoicechatAvailable()
                ? "MIC: Simple Voice Chat not detected"
                : VoiceCaptureBuffer.isRecording() ? "MIC: Recording" : "MIC: Ready";
        g.drawCenteredString(this.font, micStatus, x, bottom - 13, 0xFFB7C5E3);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() {
        VoiceCaptureBuffer.stop();
        super.onClose();
    }
}