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
    private Button recordButton;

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
        ).bounds(this.width / 2 - 72, this.height / 2 + 10, 144, 20).build());

        this.recordButton = Button.builder(
                Component.literal("Start mic capture"),
                button -> toggleRecording()
        ).bounds(this.width / 2 - 72, this.height / 2 + 34, 144, 20).build();
        this.addRenderableWidget(this.recordButton);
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

    private void toggleRecording() {
        if (!VoiceCaptureBuffer.isVoicechatAvailable()) return;
        if (VoiceCaptureBuffer.isRecording()) {
            VoiceCaptureBuffer.stop();
            this.recordButton.setMessage(Component.literal("Start mic capture"));
        } else {
            VoiceCaptureBuffer.start();
            this.recordButton.setMessage(Component.literal("Stop mic capture"));
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xFF101522);
        int x = this.width / 2;
        int y = this.height / 2;
        graphics.fill(x - 120, y - 96, x + 120, y + 96, 0xEE171B2B);
        graphics.fill(x - 118, y - 94, x + 118, y + 94, 0xFF252D45);
        graphics.drawCenteredString(this.font, Component.literal("ECHOCRAFT"), x, y - 79, 0xFF8BE9FD);

        String name = "Unknown block";
        if (this.minecraft != null && this.minecraft.level != null) {
            BlockState state = this.minecraft.level.getBlockState(this.blockPos);
            name = state.getBlock().getName().getString();
        }
        graphics.drawCenteredString(this.font, Component.literal(name), x, y - 51, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font, Component.literal("Listen, then imitate the sound."), x, y - 30, 0xFFD6DEFF);

        String status;
        if (!VoiceCaptureBuffer.isVoicechatAvailable()) {
            status = "Simple Voice Chat not detected";
        } else if (VoiceCaptureBuffer.isRecording()) {
            status = "Listening... speak while your VC mic is active";
        } else if (VoiceCaptureBuffer.getSampleCount() > 0) {
            status = "Captured " + VoiceCaptureBuffer.getSampleCount() + " audio samples";
        } else {
            status = "Ready to record through Simple Voice Chat";
        }
        graphics.drawCenteredString(this.font, Component.literal(status), x, y + 63, 0xFFFFD166);
        graphics.drawCenteredString(this.font, Component.literal("Press ESC to close."), x, y + 82, 0xFF9AA7C7);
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
