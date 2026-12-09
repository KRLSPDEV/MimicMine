package dev.echocraft.client;

import net.minecraft.client.sounds.AudioStream;

import javax.sound.sampled.AudioFormat;
import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Supplies captured mono 16-bit PCM to Minecraft's sound engine. */
public final class EchoCraftAudioStream implements AudioStream {
    private static final AudioFormat FORMAT = new AudioFormat(48000.0F, 16, 1, true, false);
    private final short[] samples;
    private final boolean looping;
    private int cursor;
    private boolean closed;

    public EchoCraftAudioStream(short[] samples) { this(samples, false); }

    public EchoCraftAudioStream(short[] samples, boolean looping) {
        this.samples = samples == null ? new short[0] : samples.clone();
        this.looping = looping;
    }

    @Override public AudioFormat getFormat() { return FORMAT; }

    @Override
    public synchronized ByteBuffer read(int size) throws IOException {
        if (closed || samples.length == 0) throw new EOFException("MIMICMINE voice finished");
        int wanted = Math.max(1, size / 2);
        ByteBuffer output = ByteBuffer.allocateDirect(wanted * 2).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < wanted; i++) {
            if (cursor >= samples.length) {
                if (!looping) {
                    if (output.position() == 0) throw new EOFException("MIMICMINE voice finished");
                    break;
                }
                cursor = 0;
            }
            output.putShort(samples[cursor++]);
        }
        output.flip();
        return output;
    }

    @Override public synchronized void close() { closed = true; cursor = samples.length; }
}
