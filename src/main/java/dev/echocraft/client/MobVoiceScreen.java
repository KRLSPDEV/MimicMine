package dev.echocraft.client;

import dev.echocraft.voice.VoiceCaptureBuffer;
import dev.echocraft.voice.VoiceProfileStore;
import dev.echocraft.voice.WorldProfileKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Mob;

public final class MobVoiceScreen extends Screen {
    private final Mob mob;
    private final String mobId;
    private Mode mode = Mode.IDLE;
    private String message = "Choose Idle or Hit, then record your voice";
    private Button idleButton, hitButton, recordButton, doneButton, saveButton, clearButton;
    private int panelLeft, panelTop, panelWidth, panelHeight;
    private boolean compact;

    private enum Mode {
        IDLE("Idle", "idle"), HIT("Hit", "hit");
        final String label, key;
        Mode(String label, String key) { this.label=label; this.key=key; }
    }

    public MobVoiceScreen(Mob mob) {
        super(Component.literal("MIMICMINE - Mob Voice Studio"));
        this.mob = mob;
        this.mobId = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
    }

    private String profileKey() {
        return WorldProfileKey.mob(Minecraft.getInstance(), mobId, mode.key);
    }

    private void layoutPanel() {
        panelWidth = Math.max(1, Math.min(390, width - 12));
        panelHeight = Math.max(1, Math.min(350, height - 8));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;
        compact = panelHeight < 300;
    }

    @Override
    protected void init() {
        super.init();
        layoutPanel();
        int pad = 10;
        int inner = Math.max(1, panelWidth - pad * 2);
        int gap = 6;
        int half = Math.max(1, (inner - gap) / 2);
        int bh = compact ? 18 : 21;
        int rowGap = 5;
        int rowsHeight = 5 * bh + 4 * rowGap;
        int controlsTop = panelTop + panelHeight - rowsHeight - (compact ? 27 : 38);

        idleButton = Button.builder(modeLabel(Mode.IDLE), b -> selectMode(Mode.IDLE))
                .bounds(panelLeft + pad, controlsTop, half, bh).build();
        hitButton = Button.builder(modeLabel(Mode.HIT), b -> selectMode(Mode.HIT))
                .bounds(panelLeft + pad + half + gap, controlsTop, half, bh).build();
        addRenderableWidget(idleButton);
        addRenderableWidget(hitButton);

        addRenderableWidget(Button.builder(Component.literal("Preview Original"), b -> playOriginal())
                .bounds(panelLeft + pad, controlsTop + bh + rowGap, inner, bh).build());

        recordButton = Button.builder(Component.literal("Record"), b -> startRecording())
                .bounds(panelLeft + pad, controlsTop + 2 * (bh + rowGap), half, bh).build();
        doneButton = Button.builder(Component.literal("Stop"), b -> finishRecording())
                .bounds(panelLeft + pad + half + gap, controlsTop + 2 * (bh + rowGap), half, bh).build();
        addRenderableWidget(recordButton);
        addRenderableWidget(doneButton);

        addRenderableWidget(Button.builder(Component.literal("Preview Recording"), b -> playMine())
                .bounds(panelLeft + pad, controlsTop + 3 * (bh + rowGap), half, bh).build());
        saveButton = Button.builder(Component.literal("Save & Close"), b -> saveVoice())
                .bounds(panelLeft + pad + half + gap, controlsTop + 3 * (bh + rowGap), half, bh).build();
        addRenderableWidget(saveButton);

        clearButton = Button.builder(Component.literal("Clear Saved Voice"), b -> clearSavedVoice())
                .bounds(panelLeft + pad, controlsTop + 4 * (bh + rowGap), half, bh).build();
        addRenderableWidget(clearButton);
        addRenderableWidget(Button.builder(Component.literal("Settings"), b ->
                minecraft.setScreen(new EchoCraftSettingsScreen(this)))
                .bounds(panelLeft + pad + half + gap, controlsTop + 4 * (bh + rowGap), half, bh).build());
        refreshButtons();
    }

    private Component modeLabel(Mode value) {
        return Component.literal((mode == value ? "✓ " : "") + value.label + " Voice");
    }

    private void selectMode(Mode next) {
        if (VoiceCaptureBuffer.isRecording()) return;
        mode = next;
        message = "Selected " + mode.label + " voice";
        idleButton.setMessage(modeLabel(Mode.IDLE));
        hitButton.setMessage(modeLabel(Mode.HIT));
        refreshButtons();
    }

    private void playOriginal() {
        if (mob.isRemoved()) { message = "This mob is no longer available"; return; }
        MobVoiceSound.playOriginal(mob, mode == Mode.HIT);
        message = "Playing original " + mode.label.toLowerCase() + " sound";
    }

    private void startRecording() {
        if (!VoiceCaptureBuffer.isVoicechatAvailable()) {
            message = "Simple Voice Chat is not ready";
            return;
        }
        VoiceCaptureBuffer.start();
        message = "Recording " + mode.label + " - speak now";
        refreshButtons();
    }

    private void finishRecording() {
        if (VoiceCaptureBuffer.isRecording()) VoiceCaptureBuffer.stop();
        message = VoiceCaptureBuffer.getSampleCount() > 0
                ? "Recording ready - preview it or save"
                : "No microphone audio received";
        refreshButtons();
    }

    private void playMine() {
        if (VoiceCaptureBuffer.isRecording()) { message = "Tap Stop before previewing"; return; }
        short[] samples = VoiceCaptureBuffer.copySamples();
        if (samples.length == 0) { message = "Record your voice first"; return; }
        Minecraft.getInstance().getSoundManager().play(new MobVoiceSound(mob, samples));
        message = "Playing your " + mode.label.toLowerCase() + " recording";
    }

    private void saveVoice() {
        if (VoiceCaptureBuffer.isRecording()) { message = "Tap Stop before saving"; return; }
        short[] samples = VoiceCaptureBuffer.copySamples();
        if (samples.length == 0) { message = "Record your voice first"; return; }
        if (VoiceProfileStore.save(profileKey(), samples)) {
            VoiceCaptureBuffer.stop();
            Minecraft.getInstance().setScreen(null);
        } else {
            message = "Save failed - check storage and recording length";
        }
    }

    private void clearSavedVoice() {
        if (VoiceCaptureBuffer.isRecording()) { message = "Stop recording before clearing"; return; }
        if (VoiceProfileStore.delete(profileKey())) {
            message = "Saved " + mode.label.toLowerCase() + " voice cleared";
        } else {
            message = "No saved " + mode.label.toLowerCase() + " voice to clear";
        }
        refreshButtons();
    }

    private void refreshButtons() {
        boolean recording = VoiceCaptureBuffer.isRecording();
        if (idleButton != null) idleButton.active = !recording;
        if (hitButton != null) hitButton.active = !recording;
        if (recordButton != null) recordButton.active = VoiceCaptureBuffer.isVoicechatAvailable() && !recording;
        if (doneButton != null) doneButton.active = recording;
        if (saveButton != null) saveButton.active = !recording && VoiceCaptureBuffer.getSampleCount() > 0;
        if (clearButton != null) clearButton.active = !recording && VoiceProfileStore.get(profileKey()).length > 0;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0xFF080D18);
        layoutPanel();
        int pad = 10, left = panelLeft, top = panelTop, right = left + panelWidth, bottom = top + panelHeight;
        g.fill(left - 2, top - 2, right + 2, bottom + 2, 0xFF040711);
        g.fill(left, top, right, bottom, 0xFF17243B);
        g.fill(left + 3, top + 3, right - 3, bottom - 3, 0xFF101A2D);
        g.fill(left + 8, top + 6, right - 8, top + 9, 0xFF9B6CFF);

        g.drawString(font, "MIMICMINE", left + pad, top + 15, 0xFFBBA0FF, false);
        g.drawString(font, mob.getName().getString(), left + pad, top + 30, 0xFFE3ECFF, false);
        g.drawString(font, "MOB  " + mobId, left + pad, top + 44, 0xFF9EAFD0, false);
        g.drawString(font, "PROFILE  " + mode.label.toUpperCase(), left + pad, top + 58, 0xFF65DDEB, false);

        int waveTop = top + 70, waveBottom = top + 96;
        g.fill(left + pad, waveTop, right - pad, waveBottom, 0xFF091222);
        int center = (waveTop + waveBottom) / 2;
        int bars = Math.max(12, Math.min(64, (panelWidth - 32) / 5));
        double level = Math.min(1.0, VoiceCaptureBuffer.getRms() * 5.0);
        for (int i = 0; i < bars; i++) {
            int x = left + pad + 5 + i * (panelWidth - 2 * pad - 10) / bars;
            int h = 2 + (int)(Math.abs(Math.sin(i * .47) * Math.cos(i * .19))
                    * (waveBottom - waveTop) * .32 * (.35 + level));
            g.fill(x, center - h, x + 2, center + h,
                    VoiceCaptureBuffer.isRecording() ? 0xFF54E6D2 : 0xFF8D78FF);
        }

        String saved = VoiceProfileStore.get(profileKey()).length > 0 ? "SAVED PROFILE: YES" : "SAVED PROFILE: NONE";
        g.drawString(font, saved, left + pad, top + 104, 0xFFB9C9E8, false);
        if (!compact) g.drawString(font, "Record up to " + dev.echocraft.EchoCraftConfig.recordingLimitSeconds()
                + " seconds • Simple Voice Chat", left + pad, top + 119, 0xFF91A6C8, false);

        refreshButtons();
        String status = !VoiceCaptureBuffer.isVoicechatAvailable() ? "VOICE CHAT: NOT DETECTED"
                : VoiceCaptureBuffer.isRecording() ? "RECORDING • SPEAK NOW" : "VOICE CHAT: READY";
        g.drawCenteredString(font, status, width / 2, bottom - (compact ? 8 : 15),
                VoiceCaptureBuffer.isRecording() ? 0xFF65E8D1 : 0xFFB8C8E5);
        if (!compact) g.drawCenteredString(font, message, width / 2, bottom - 29, 0xFFFFD58A);
        super.render(g, mx, my, pt);
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void onClose() { VoiceCaptureBuffer.stop(); super.onClose(); }
}
