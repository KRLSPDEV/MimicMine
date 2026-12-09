package dev.echocraft.client;

import dev.echocraft.EchoCraftConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class EchoCraftSettingsScreen extends Screen {
    private final Screen parent;
    private Button soundToggle;

    public EchoCraftSettingsScreen(Screen parent) {
        super(Component.literal("MimicMine Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = this.width / 2;
        int y = this.height / 2;
        this.soundToggle = this.addRenderableWidget(Button.builder(toggleLabel(), button -> {
            EchoCraftConfig.setReplaceBreakSounds(!EchoCraftConfig.replaceBreakSounds());
            button.setMessage(toggleLabel());
        }).bounds(x - 105, y - 12, 210, 22).build());

        this.addRenderableWidget(Button.builder(Component.literal("Back"), button -> this.minecraft.setScreen(parent))
                .bounds(x - 50, y + 25, 100, 20).build());
    }

    private Component toggleLabel() {
        return Component.literal("Custom break sounds: " +
                (EchoCraftConfig.replaceBreakSounds() ? "ON" : "OFF"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xFF0B1220);
        int x = this.width / 2;
        int y = this.height / 2;
        graphics.drawCenteredString(this.font, "MIMICMINE SETTINGS", x, y - 65, 0xFF8BE9FD);
        graphics.drawCenteredString(this.font, "Choose whether your saved voice replaces", x, y - 42, 0xFFDCE6FF);
        graphics.drawCenteredString(this.font, "the normal block-breaking sound.", x, y - 30, 0xFFDCE6FF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
