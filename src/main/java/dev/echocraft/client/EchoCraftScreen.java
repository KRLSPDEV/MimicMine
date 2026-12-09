package dev.echocraft.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

public final class EchoCraftScreen extends Screen {
    private final BlockPos blockPos;

    public EchoCraftScreen(BlockPos blockPos) {
        super(Component.literal("EchoCraft"));
        this.blockPos = blockPos.immutable();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Draw a plain dark background. Screen.renderBackground() invokes Minecraft's
        // blur pipeline, which can throw "Can only blur once per frame" on 1.21.11
        // with some mobile renderers and screen hooks.
        graphics.fill(0, 0, this.width, this.height, 0xFF101522);
        int x = this.width / 2;
        int y = this.height / 2;
        graphics.fill(x - 120, y - 82, x + 120, y + 82, 0xEE171B2B);
        graphics.fill(x - 118, y - 80, x + 118, y + 80, 0xFF252D45);
        graphics.drawCenteredString(this.font, Component.literal("ECHOCRAFT"), x, y - 65, 0xFF8BE9FD);
        String name = "Unknown block";
        if (this.minecraft != null && this.minecraft.level != null) {
            BlockState state = this.minecraft.level.getBlockState(this.blockPos);
            name = state.getBlock().getName().getString();
        }
        graphics.drawCenteredString(this.font, Component.literal(name), x, y - 35, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font, Component.literal("Listen to the block, then imitate it."), x, y - 12, 0xFFD6DEFF);
        graphics.drawCenteredString(this.font, Component.literal("Microphone matching is still being built."), x, y + 12, 0xFFFFD166);
        graphics.drawCenteredString(this.font, Component.literal("Press ESC to close."), x, y + 57, 0xFF9AA7C7);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
