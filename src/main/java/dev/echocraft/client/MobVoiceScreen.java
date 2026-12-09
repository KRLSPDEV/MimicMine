package dev.echocraft.client;

import dev.echocraft.voice.VoiceCaptureBuffer;
import dev.echocraft.voice.VoiceProfileStore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

public final class MobVoiceScreen extends Screen {
    private final Entity mob;
    private final String mobId;
    private Mode mode = Mode.IDLE;
    private String message = "Choose a sound profile, then record";
    private enum Mode {
        IDLE("Idle", "idle"), HIT("Hit", "hit");
        final String label, key;
        Mode(String label, String key) { this.label = label; this.key = key; }
    }
    public MobVoiceScreen(Entity mob) {
        super(Component.literal("MIMICMINE - Mob Voice"));
        this.mob = mob;
        this.mobId = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
    }
    private String profileKey() { return "mob:" + mobId + ":" + mode.key; }
    @Override protected void init() {
        int w = Math.min(300, width - 20), x = (width - w) / 2, y = height / 2 - 70, gap = 6, half = (w-gap)/2;
        addRenderableWidget(Button.builder(Component.literal("Idle Voice"), b -> { mode=Mode.IDLE; message="Selected Idle voice"; }).bounds(x,y,half,20).build());
        addRenderableWidget(Button.builder(Component.literal("Hit Voice"), b -> { mode=Mode.HIT; message="Selected Hit voice"; }).bounds(x+half+gap,y,half,20).build());
        addRenderableWidget(Button.builder(Component.literal("Record"), b -> {
            if (!VoiceCaptureBuffer.isVoicechatAvailable()) { message="Simple Voice Chat is not ready"; return; }
            VoiceCaptureBuffer.start(); message="Recording " + mode.label + " - speak now";
        }).bounds(x,y+28,half,20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> {
            VoiceCaptureBuffer.stop(); message=VoiceCaptureBuffer.getSampleCount()>0 ? "Recording ready - tap Play Mine" : "No mic audio received";
        }).bounds(x+half+gap,y+28,half,20).build());
        addRenderableWidget(Button.builder(Component.literal("Play Mine"), b -> {
            if (VoiceCaptureBuffer.isRecording()) { message="Tap Done first"; return; }
            short[] s=VoiceCaptureBuffer.copySamples();
            if (s.length==0) { message="Record your voice first"; return; }
            Minecraft.getInstance().getSoundManager().play(new EchoCraftVoiceSound(BlockPos.containing(mob.position()),s));
            message="Playing your " + mode.label.toLowerCase() + " voice";
        }).bounds(x,y+54,half,20).build());
        addRenderableWidget(Button.builder(Component.literal("Use This"), b -> {
            if (VoiceCaptureBuffer.isRecording()) { message="Tap Done before saving"; return; }
            message=VoiceProfileStore.save(profileKey(),VoiceCaptureBuffer.copySamples()) ? mode.label+" voice saved for "+mob.getName().getString() : "Could not save - record a voice first";
        }).bounds(x+half+gap,y+54,half,20).build());
        addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose()).bounds(x,y+82,w,20).build());
    }
    @Override public void render(GuiGraphics g,int mx,int my,float pt) {
        g.fill(0,0,width,height,0xD9081020);
        int w=Math.min(320,width-16),x=(width-w)/2,y=height/2-100;
        g.fill(x-2,y-2,x+w+2,y+124,0xFF080D19); g.fill(x,y,x+w,y+122,0xFF18233A);
        g.fill(x+4,y+4,x+w-4,y+7,0xFFFFC64A);
        g.drawCenteredString(font,"MIMICMINE",width/2,y+15,0xFF8BE9FD);
        g.drawCenteredString(font,mob.getName().getString(),width/2,y+30,0xFFFFD166);
        g.drawCenteredString(font,"Mob: "+mobId,width/2,y+45,0xFFB7C5E3);
        g.drawCenteredString(font,"Profile: "+mode.label,width/2,y+60,0xFFFF8585);
        g.drawCenteredString(font,message,width/2,y+105,0xFFFFD166);
        super.render(g,mx,my,pt);
    }
    @Override public boolean isPauseScreen(){ return false; }
    @Override public void onClose(){ VoiceCaptureBuffer.stop(); super.onClose(); }
}
