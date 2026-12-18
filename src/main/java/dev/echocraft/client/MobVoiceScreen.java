package dev.echocraft.client;

import dev.echocraft.voice.VoiceCaptureBuffer;
import dev.echocraft.voice.VoiceProfileStore;\nimport dev.echocraft.voice.WorldProfileKey;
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
    private String message = "Choose a sound type, then record your voice";
    private Button idleButton, hitButton, recordButton, doneButton;
    private int panelLeft, panelTop, panelWidth, panelHeight;
    private boolean compact;

    private enum Mode {
        IDLE("Idle", "idle"), HIT("Hit", "hit");
        final String label, key;
        Mode(String label, String key) { this.label=label; this.key=key; }
    }

    public MobVoiceScreen(Mob mob) {
        super(Component.literal("MIMICMINE - Mob Voice"));
        this.mob=mob;
        this.mobId=BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
    }
    private String profileKey() { return WorldProfileKey.mob(Minecraft.getInstance(), mobId, mode.key); }

    private void layoutPanel() {
        panelWidth=Math.max(1,Math.min(370,width-12));
        panelHeight=Math.max(1,Math.min(330,height-8));
        panelLeft=(width-panelWidth)/2;
        panelTop=(height-panelHeight)/2;
        compact=panelHeight<285;
    }

    @Override protected void init() {
        super.init();
        layoutPanel();
        int pad=9, inner=Math.max(1,panelWidth-pad*2), gap=5;
        int half=Math.max(1,(inner-gap)/2);
        int bh=compact?16:20;
        int rowGap=3;
        int footerSpace=compact?18:34;
        int controlsTop=panelTop+panelHeight-(4*bh+3*rowGap)-footerSpace;
        idleButton=Button.builder(Component.literal("Idle Voice"),b->{mode=Mode.IDLE;message="Selected Idle voice";}).bounds(panelLeft+pad,controlsTop,half,bh).build();
        hitButton=Button.builder(Component.literal("Hit Voice"),b->{mode=Mode.HIT;message="Selected Hit voice";}).bounds(panelLeft+pad+half+gap,controlsTop,half,bh).build();
        addRenderableWidget(idleButton);
        addRenderableWidget(hitButton);
        addRenderableWidget(Button.builder(Component.literal("Play Original"),b->playOriginal()).bounds(panelLeft+pad,controlsTop+bh+rowGap,inner,bh).build());
        recordButton=Button.builder(Component.literal("Record"),b->startRecording()).bounds(panelLeft+pad,controlsTop+2*(bh+rowGap),half,bh).build();
        addRenderableWidget(recordButton);
        doneButton=Button.builder(Component.literal("Done"),b->finishRecording()).bounds(panelLeft+pad+half+gap,controlsTop+2*(bh+rowGap),half,bh).build();
        addRenderableWidget(doneButton);
        addRenderableWidget(Button.builder(Component.literal("Play Mine"),b->playMine()).bounds(panelLeft+pad,controlsTop+3*(bh+rowGap),half,bh).build());
        addRenderableWidget(Button.builder(Component.literal("Use This"),b->saveVoice()).bounds(panelLeft+pad+half+gap,controlsTop+3*(bh+rowGap),half,bh).build());
        refreshButtons();
    }

    private void playOriginal() {
        if (mob.isRemoved()) { message="This mob is no longer available"; return; }
        MobVoiceSound.playOriginal(mob,mode==Mode.HIT);
        message="Playing original "+mode.label.toLowerCase()+" sound";
    }
    private void startRecording() {
        if(!VoiceCaptureBuffer.isVoicechatAvailable()){message="Simple Voice Chat is not ready";return;}
        VoiceCaptureBuffer.start(); message="Recording "+mode.label+" - speak now"; refreshButtons();
    }
    private void finishRecording() {
        if(VoiceCaptureBuffer.isRecording()) VoiceCaptureBuffer.stop();
        message=VoiceCaptureBuffer.getSampleCount()>0?"Recording ready - tap Play Mine":"No mic audio received";
        refreshButtons();
    }
    private void playMine() {
        if(VoiceCaptureBuffer.isRecording()){message="Tap Done first";return;}
        short[] s=VoiceCaptureBuffer.copySamples();
        if(s.length==0){message="Record your voice first";return;}
        Minecraft.getInstance().getSoundManager().play(new MobVoiceSound(mob,s));
        message="Playing your "+mode.label.toLowerCase()+" voice";
    }
    private void saveVoice() {
        if(VoiceCaptureBuffer.isRecording()){message="Tap Done before saving";return;}
        short[] samples=VoiceCaptureBuffer.copySamples();
        if(samples.length==0){message="Record your voice first";return;}
        if (VoiceProfileStore.save(profileKey(),samples)) {
            message=mode.label+" voice saved for "+mob.getName().getString();
            Minecraft.getInstance().setScreen(null);
        } else {
            message="Could not save - check storage and record again";
        }
    }
    private void refreshButtons() {
        boolean recording=VoiceCaptureBuffer.isRecording();
        if(idleButton!=null) idleButton.active=!recording;
        if(hitButton!=null) hitButton.active=!recording;
        if(recordButton!=null) recordButton.active=VoiceCaptureBuffer.isVoicechatAvailable()&&!recording;
        if(doneButton!=null) doneButton.active=recording;
    }

    @Override public void render(GuiGraphics g,int mx,int my,float pt) {
        g.fill(0,0,width,height,0xFF0B1220);
        layoutPanel();
        int pad=9,left=panelLeft,top=panelTop,right=left+panelWidth,bottom=top+panelHeight;
        g.fill(left-2,top-2,right+2,bottom+2,0xFF090E19);
        g.fill(left,top,right,bottom,0xFF18233A);
        g.fill(left+3,top+3,right-3,bottom-3,0xFF111B30);
        g.fill(left+7,top+5,right-7,top+8,0xFFFFC64A);
        g.drawString(font,"MIMICMINE",left+pad,top+12,0xFF8BE9FD,false);
        g.drawString(font,mob.getName().getString(),left+pad,top+26,0xFFFFD166,false);
        g.drawString(font,"MOB: "+mobId,left+pad,top+40,0xFFB7C5E3,false);
        g.drawString(font,"PROFILE: "+mode.label.toUpperCase(),left+pad,top+53,0xFFFF8585,false);
        int waveTop=top+59,waveBottom=top+79;
        g.fill(left+pad,waveTop,right-pad,waveBottom,0xFF0B1427);
        int center=(waveTop+waveBottom)/2,bars=Math.max(12,Math.min(56,(panelWidth-30)/5));
        for(int i=0;i<bars;i++){
            int bx=left+pad+4+i*(panelWidth-2*pad-8)/bars;
            int h=2+(int)(Math.abs(Math.sin(i*.47)*Math.cos(i*.19))*(waveBottom-waveTop)*.35);
            g.fill(bx,center-h,bx+2,center+h,VoiceCaptureBuffer.isRecording()?0xFF41D9E8:0xFF20B9D1);
        }
        if(!compact) g.drawString(font,"RECORD YOUR OWN MOB VOICE",left+pad,top+84,0xFFDCE6FF,false);
        refreshButtons();
        String status=!VoiceCaptureBuffer.isVoicechatAvailable()?"VC: Not detected":VoiceCaptureBuffer.isRecording()?"VC: Listening - speak now":"VC: Ready";
        g.drawCenteredString(font,status,width/2,bottom-(compact?7:15),0xFFB7C5E3);
        if(!compact) g.drawCenteredString(font,message,width/2,bottom-29,0xFFFFD166);
        super.render(g,mx,my,pt);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){VoiceCaptureBuffer.stop();super.onClose();}
}