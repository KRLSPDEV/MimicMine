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
        int panelWidth = Math.min(330, this.width - 16);
        int centerX = this.width / 2;
        int top = Math.max(24, (this.height - 230) / 2);
        int buttonWidth = Math.min(280, panelWidth - 24);
        int left = centerX - buttonWidth / 2;

        addRenderableWidget(Button.builder(mobLabel(), b -> {
            EchoCraftConfig.setMobSoundsEnabled(!EchoCraftConfig.mobSoundsEnabled());
            b.setMessage(mobLabel());
        }).bounds(left, top + 62, buttonWidth, 22).build());

        addRenderableWidget(Button.builder(breakLabel(), b -> {
            EchoCraftConfig.setReplaceBreakSounds(!EchoCraftConfig.replaceBreakSounds());
            b.setMessage(breakLabel());
        }).bounds(left, top + 89, buttonWidth, 22).build());

        addRenderableWidget(Button.builder(volumeLabel(), b -> {
            int next = EchoCraftConfig.playbackVolumePercent() + 25;
            if (next > 150) next = 25;
            EchoCraftConfig.setPlaybackVolumePercent(next);
            b.setMessage(volumeLabel());
        }).bounds(left, top + 116, buttonWidth, 22).build());

        addRenderableWidget(Button.builder(limitLabel(), b -> {
            int current = EchoCraftConfig.recordingLimitSeconds();
            int next = current == 5 ? 10 : current == 10 ? 15 : current == 15 ? 30 : 5;
            EchoCraftConfig.setRecordingLimitSeconds(next);
            b.setMessage(limitLabel());
        }).bounds(left, top + 143, buttonWidth, 22).build());

        addRenderableWidget(Button.builder(Component.literal("Back"), b -> minecraft.setScreen(parent))
                .bounds(centerX - 50, top + 183, 100, 20).build());
    }

    private Component mobLabel() {
        return Component.literal("Mob voice replacement: " + (EchoCraftConfig.mobSoundsEnabled() ? "ON" : "OFF"));
    }
    private Component breakLabel() {
        return Component.literal("Block break replacement: " + (EchoCraftConfig.replaceBreakSounds() ? "ON" : "OFF"));
    }
    private Component volumeLabel() {
        return Component.literal("Playback volume: " + EchoCraftConfig.playbackVolumePercent() + "%  (tap to cycle)");
    }
    private Component limitLabel() {
        return Component.literal("Recording limit: " + EchoCraftConfig.recordingLimitSeconds() + " seconds  (tap to cycle)");
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0xFF090D18);
        int panelWidth = Math.min(350, width - 12);
        int panelHeight = Math.min(250, height - 12);
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;
        g.fill(left - 2, top - 2, left + panelWidth + 2, top + panelHeight + 2, 0xFF050811);
        g.fill(left, top, left + panelWidth, top + panelHeight, 0xFF17243A);
        g.fill(left + 3, top + 3, left + panelWidth - 3, top + panelHeight - 3, 0xFF101A2C);
        g.fill(left + 8, top + 6, left + panelWidth - 8, top + 9, 0xFF9B6CFF);
        g.drawCenteredString(font, "MIMICMINE SETTINGS", width / 2, top + 23, 0xFFBBA0FF);
        g.drawCenteredString(font, "Audio, playback and recording controls", width / 2, top + 40, 0xFFCAD5EA);
        g.drawCenteredString(font, "Changes are saved automatically", width / 2, top + panelHeight - 18, 0xFF8FA5C8);
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override public boolean isPauseScreen() { return false; }
}
