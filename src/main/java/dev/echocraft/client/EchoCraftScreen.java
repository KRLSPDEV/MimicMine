package dev.echocraft.client;

import dev.echocraft.voice.VoiceCaptureBuffer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;

public final class EchoCraftScreen extends Screen {
    private final BlockPos blockPos;
    private Button startButton;
    private Button doneButton;

    public EchoCraftScreen(BlockPos blockPos) {
        super(Component.literal("EchoCraft"));
        this.blockPos = blockPos.immutable();
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(Button.builder(
                Component.literal("Play block sound"),
                button -> playBlockSound()
        ).bounds(this.width / 2 - 82, this.height / 2 - 2, 164, 20).build());

        this.startButton = Button.builder(
                Component.literal("Start voice recording"),
                button -> startRecording()
        ).bounds(this.width / 2 - 82, this.height / 2 + 22, 164, 20).build();
        this.addRenderableWidget(this.startButton);

        this.doneButton = Button.builder(
                Component.literal("Done"),
                button -> finishRecording()
        ).bounds(this.width / 2 - 82, this.height / 2 + 46, 164, 20).build();
        this.addRenderableWidget(this.doneButton);
    }

    private void playBlockSound() {
        if (this.minecraft == null || this.minecraft.level == null) return;
        BlockState state = this.minecraft.level.getBlockState(this.blockPos);
        this.minecraft.level.playLocalSound(
                this.blockPos,
                state.getSoundType().getStepSound(),
                SoundSource.BLOCKS,
                1.0F,
                1.0F,
                false
        );
    }

    private void startRecording() {
        if (!VoiceCaptureBuffer.isVoicechatAvailable() || VoiceCaptureBuffer.isRecording()) return;
        VoiceCaptureBuffer.start();
    }

    private void finishRecording() {
        if (VoiceCaptureBuffer.isRecording()) {
            VoiceCaptureBuffer.stop();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xFF101522);
        int x = this.width / 2;
        int y = this.height / 2;
        graphics.fill(x - 124, y - 104, x + 124, y + 104, 0xEE171B2B);
        graphics.fill(x - 122, y - 102, x + 122, y + 102, 0xFF252D45);
        graphics.drawCenteredString(this.font, Component.literal("ECHOCRAFT"), x, y - 87, 0xFF8BE9FD);

        String name = "Unknown block";
        if (this.minecraft != null && this.minecraft.level != null) {
            BlockState state = this.minecraft.level.getBlockState(this.blockPos);
            name = state.getBlock().getName().getString();
        }
        graphics.drawCenteredString(this.font, Component.literal(name), x, y - 63, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font, Component.literal("Listen to the sound, then imitate it."), x, y - 43, 0xFFD6DEFF);

        if (this.startButton != null) {
            this.startButton.active = VoiceCaptureBuffer.isVoicechatAvailable() && !VoiceCaptureBuffer.isRecording();
        }
        if (this.doneButton != null) {
            this.doneButton.active = VoiceCaptureBuffer.isRecording();
        }

        String status;
        if (!VoiceCaptureBuffer.isVoicechatAvailable()) {
            status = "Simple Voice Chat not detected";
        } else if (VoiceCaptureBuffer.isRecording()) {
            status = "Recording... tap Done when you finish";
        } else if (VoiceCaptureBuffer.getSampleCount() >= VoiceCaptureBuffer.getMaxSamples()) {
            status = "Time limit reached - recording stopped";
        } else if (VoiceCaptureBuffer.getSampleCount() > 0) {
            status = "Recording saved locally - ready";
        } else {
            status = "Play the sound, then start recording";
        }
        graphics.drawCenteredString(this.font, Component.literal(status), x, y + 76, 0xFFFFD166);
        graphics.drawCenteredString(this.font, Component.literal("Up to 30 seconds. Press ESC to close."), x, y + 91, 0xFF9AA7C7);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        VoiceCaptureBuffer.stop();
        super.onClose();
    }
}
