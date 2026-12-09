package dev.echocraft.client;

import net.minecraft.client.sounds.AudioStream;

import javax.sound.sampled.AudioFormat;
import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Supplies captured mono 16-bit PCM directly to Minecraft's sound engine. */
public final class EchoCraftAudioStream implements AudioStream {
    private static final AudioFormat FORMAT = new AudioFormat(48000.0F, 16, 1, true, false);
    private final short[] samples;
    private int cursor;

    public EchoCraftAudioStream(short[] samples) {
        this.samples = samples == null ? new short[0] : samples.clone();
    }

    @Override
    public AudioFormat getFormat() {
        return FORMAT;
    }

    @Override
    public synchronized ByteBuffer read(int size) throws IOException {
        if (cursor >= samples.length) throw new EOFException("EchoCraft voice finished");
        int count = Math.min(Math.max(1, size / 2), samples.length - cursor);
        ByteBuffer output = ByteBuffer.allocateDirect(count * 2).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < count; i++) output.putShort(samples[cursor++]);
        output.flip();
        return output;
    }

    @Override
    public void close() {
        cursor = samples.length;
    }
}
