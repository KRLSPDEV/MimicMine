package dev.echocraft.client;

import dev.echocraft.EchoCraftConfig;
import dev.echocraft.voice.VoiceCaptureBuffer;
import dev.echocraft.voice.VoiceProfileStore;
import dev.echocraft.voice.WorldProfileKey;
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
    private String message = "Play original, then tap Record and speak";

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private boolean compact;

    public EchoCraftScreen(BlockPos blockPos) {
        super(Component.literal("MIMICMINE" ));
        this.blockPos = blockPos.immutable();
        Minecraft mc = Minecraft.getInstance();
        BlockState state = mc.level == null ? null : mc.level.getBlockState(blockPos);
        this.blockId = state == null ? "" : BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }

    @Override
    protected void init() {
        super.init();
        layoutPanel();
        int pad = 9;
        int innerWidth = panelWidth - pad * 2;
        int buttonGap = 6;
        int buttonWidth = (innerWidth - buttonGap) / 2;
        int buttonHeight = compact ? 18 : 20;
        int buttonTop = panelTop + (compact ? panelHeight - 56 : panelHeight - 86);

        this.addRenderableWidget(Button.builder(Component.literal("Play Original"), b -> playOriginal())
                .bounds(panelLeft + pad, panelTop + (compact ? 62 : 78), innerWidth, buttonHeight).build());

        this.recordButton = Button.builder(Component.literal("Record"), b -> startRecording())
                .bounds(panelLeft + pad, buttonTop, buttonWidth, buttonHeight).build();
        this.addRenderableWidget(this.recordButton);

        this.doneButton = Button.builder(Component.literal("Done"), b -> finishRecording())
                .bounds(panelLeft + pad + buttonWidth + buttonGap, buttonTop, buttonWidth, buttonHeight).build();
        this.addRenderableWidget(this.doneButton);

        this.addRenderableWidget(Button.builder(Component.literal("Play Mine"), b -> playMine())
                .bounds(panelLeft + pad, buttonTop + buttonHeight + 4, buttonWidth, buttonHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("Use This"), b -> saveVoice())
                .bounds(panelLeft + pad + buttonWidth + buttonGap, buttonTop + buttonHeight + 4, buttonWidth, buttonHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("Settings"), b ->
                this.minecraft.setScreen(new EchoCraftSettingsScreen(this)))
                .bounds(panelLeft + panelWidth - pad - 62, panelTop + 7, 62, 17).build());
        refreshButtonStates();
    }

    private void layoutPanel() {
        panelWidth = Math.max(1, Math.min(370, this.width - 12));
        panelHeight = Math.max(1, Math.min(330, this.height - 8));
        panelLeft = (this.width - panelWidth) / 2;
        panelTop = (this.height - panelHeight) / 2;
        compact = panelHeight < 285;
    }

    private void playOriginal() {
        if (this.minecraft == null || this.minecraft.level == null) return;
        BlockState state = this.minecraft.level.getBlockState(this.blockPos);
        OriginalBlockSoundPreview.play(() -> this.minecraft.level.playLocalSound(this.blockPos,
                state.getSoundType().getBreakSound(), SoundSource.BLOCKS, 1.0F, 1.0F, false));
    }

    private void startRecording() {
        if (!VoiceCaptureBuffer.isVoicechatAvailable()) {
            this.message = "Simple Voice Chat is not ready";
            return;
        }
        VoiceCaptureBuffer.start();
        this.message = "Recording now - speak! Use your VC key if on Push-to-Talk";
        refreshButtonStates();
    }

    private void finishRecording() {
        if (VoiceCaptureBuffer.isRecording()) {
            VoiceCaptureBuffer.stop();
            this.message = VoiceCaptureBuffer.getSampleCount() > 0
                    ? "Saved recording in memory - tap Play Mine"
                    : "No mic audio received - check VC mute / Push-to-Talk";
        }
        refreshButtonStates();
    }

    private void playMine() {
        if (VoiceCaptureBuffer.isRecording()) {
            this.message = "Tap Done to finish recording first";
            return;
        }
        short[] samples = VoiceCaptureBuffer.copySamples();
        if (samples.length == 0) {
            this.message = "No voice audio yet - tap Record and speak";
            return;
        }
        if (this.minecraft != null) {
            this.minecraft.getSoundManager().play(new EchoCraftVoiceSound(this.blockPos, samples));
            this.message = "Playing your voice copy";
        }
    }

    private void saveVoice() {
        if (VoiceCaptureBuffer.isRecording()) {
            this.message = "Tap Done before saving your voice";
            return;
        }
        if (VoiceProfileStore.save(WorldProfileKey.block(this.minecraft, this.blockId), VoiceCaptureBuffer.copySamples())) {
            this.message = "Voice saved for this block in this world!";
            this.minecraft.setScreen(null);
        } else {
            this.message = "Could not save - check storage and record again";
        }
    }

    private void refreshButtonStates() {
        if (recordButton != null) recordButton.active =
                VoiceCaptureBuffer.isVoicechatAvailable() && !VoiceCaptureBuffer.isRecording();
        if (doneButton != null) doneButton.active = VoiceCaptureBuffer.isRecording();
    }

    private void drawWaveform(GuiGraphics g, int left, int top, int right, int bottom, int seed) {
        g.fill(left, top, right, bottom, 0xFF140D08);
        int centerY = (top + bottom) / 2;
        int bars = Math.max(18, Math.min(56, (right - left) / 5));
        int available = right - left - 8;
        double level = Math.min(1.0, VoiceCaptureBuffer.getRms() * 5.0);
        for (int i = 0; i < bars; i++) {
            int barX = left + 4 + i * available / bars;
            double pattern = Math.abs(Math.sin((i + seed) * 0.47) * Math.cos(i * 0.19));
            int wave = (int)(2 + pattern * (bottom - top) * 0.30 * (0.35 + level));
            g.fill(barX, centerY - wave, barX + 2, centerY + wave,
                    VoiceCaptureBuffer.isRecording() ? 0xFFFF8A24 : 0xFFFFC06A);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, 0xFF100B08);
        layoutPanel();
        int pad = 9;
        int left = panelLeft;
        int top = panelTop;
        int right = left + panelWidth;
        int bottom = top + panelHeight;

        g.fill(left - 2, top - 2, right + 2, bottom + 2, 0xFF080604);
        g.fill(left, top, right, bottom, 0xFF38200F);
        g.fill(left + 3, top + 3, right - 3, bottom - 3, 0xFF1D130C);
        g.fill(left + 7, top + 5, right - 7, top + 8, 0xFFFF8A24);

        String blockName = "Unknown block";
        if (this.minecraft != null && this.minecraft.level != null) {
            BlockState state = this.minecraft.level.getBlockState(this.blockPos);
            blockName = state.getBlock().getName().getString();
        }

        g.drawString(this.font, "MIMICMINE", left + pad, top + 12, 0xFFFFB45C, false);
        g.drawString(this.font, blockName, left + pad, top + 25, 0xFFFFD0A0, false);
        String creatorCredit = "Made by KRLSPDEV";
        g.drawString(this.font, creatorCredit, right - pad - this.font.width(creatorCredit), top + 25, 0xFFFFA347, false);
        g.drawString(this.font, "THE ORIGINAL BREAK SOUND", left + pad, top + 40, 0xFFFFA347, false);
        drawWaveform(g, left + pad, top + 51, right - pad, top + 77, 2);
        g.drawString(this.font, "YOUR VOICE COPY", left + pad, top + (compact ? 82 : 111), 0xFFFFA347, false);
        drawWaveform(g, left + pad, top + (compact ? 94 : 125),
                right - pad, top + (compact ? 116 : 163), 7);

        if (!compact) {
            g.drawString(this.font, "VOICE MATCH", left + pad, top + 173, 0xFFFFD9B0, false);
            g.fill(left + pad, top + 188, right - pad, top + 197, 0xFF583318);
            g.drawString(this.font, "Accuracy check is still in development",
                    left + pad, top + 202, 0xFFFFC58A, false);
        }

        refreshButtonStates();
        String status = !VoiceCaptureBuffer.isVoicechatAvailable()
                ? "VC: Not detected"
                : VoiceCaptureBuffer.isRecording() ? "VC: Listening - speak now"
                : "VC: Ready";
        g.drawCenteredString(this.font, status, this.width / 2, bottom - (compact ? 9 : 15), 0xFFFFD6A6);
        if (!compact) {
            g.drawCenteredString(this.font, this.message, this.width / 2, bottom - 29, 0xFFFFD0A0);
        }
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