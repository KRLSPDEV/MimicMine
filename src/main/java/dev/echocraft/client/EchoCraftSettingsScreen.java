package dev.echocraft.client;

import dev.echocraft.EchoCraftConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class EchoCraftSettingsScreen extends Screen {
    private final Screen parent;

    public EchoCraftSettingsScreen(Screen parent) {
        super(Component.literal("MIMICMINE Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(280, this.width - 20);
        int centerX = this.width / 2;
        int panelLeft = centerX - panelWidth / 2;
        int centerY = this.height / 2;

        this.addRenderableWidget(Button.builder(toggleLabel(), button -> {
            EchoCraftConfig.setReplaceBreakSounds(!EchoCraftConfig.replaceBreakSounds());
            button.setMessage(toggleLabel());
        }).bounds(centerX - Math.min(105, (panelWidth - 16) / 2),
                centerY - 10, Math.min(210, panelWidth - 16), 22).build());

        this.addRenderableWidget(Button.builder(Component.literal("Back"),
                button -> this.minecraft.setScreen(parent))
                .bounds(centerX - 50, centerY + 25, 100, 20).build());
    }

    private Component toggleLabel() {
        return Component.literal("Custom break sounds: " +
                (EchoCraftConfig.replaceBreakSounds() ? "ON" : "OFF"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xFF100B08);

        int panelWidth = Math.min(300, this.width - 12);
        int panelHeight = Math.min(190, this.height - 12);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int right = left + panelWidth;
        int bottom = top + panelHeight;

        graphics.fill(left - 2, top - 2, right + 2, bottom + 2, 0xFF080604);
        graphics.fill(left, top, right, bottom, 0xFF38200F);
        graphics.fill(left + 3, top + 3, right - 3, bottom - 3, 0xFF1D130C);
        graphics.fill(left + 7, top + 5, right - 7, top + 8, 0xFFFF8A24);

        graphics.drawCenteredString(this.font, "MIMICMINE SETTINGS",
                this.width / 2, top + 24, 0xFFFFB45C);
        graphics.drawCenteredString(this.font, "Choose whether saved voices replace",
                this.width / 2, top + 54, 0xFFFFD0A0);
        graphics.drawCenteredString(this.font, "normal block-breaking sounds.",
                this.width / 2, top + 66, 0xFFFFD0A0);
        graphics.drawCenteredString(this.font, "Made by KRLSPDEV",
                this.width / 2, bottom - 19, 0xFFFFA347);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}