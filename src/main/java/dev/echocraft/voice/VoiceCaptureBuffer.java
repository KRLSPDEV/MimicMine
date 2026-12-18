package dev.echocraft.voice;

import dev.echocraft.EchoCraftConfig;

/**
 * Bounded local PCM buffer for Simple Voice Chat microphone audio.
 * Audio remains local to this client and is not uploaded by EchoCraft.
 */
public final class VoiceCaptureBuffer {
    private static final int MAX_SAMPLES = 1_440_000; // 30 seconds at 48 kHz
    private static final short[] SAMPLES = new short[MAX_SAMPLES];
    private static volatile boolean voicechatAvailable;
    private static volatile boolean recording;
    private static volatile int sampleCount;
    private static volatile double rms;

    private VoiceCaptureBuffer() {}

    public static void setVoicechatAvailable() {
        voicechatAvailable = true;
    }

    public static boolean isVoicechatAvailable() {
        return voicechatAvailable;
    }

    public static synchronized void start() {
        sampleCount = 0;
        rms = 0.0;
        recording = true;
    }

    public static synchronized void stop() {
        recording = false;
    }

    public static boolean isRecording() {
        return recording;
    }

    public static int getSampleCount() {
        return sampleCount;
    }

    public static int getMaxSamples() {
        return MAX_SAMPLES;
    }

    public static double getRms() {
        return rms;
    }

    public static synchronized short[] copySamples() {
        short[] copy = new short[sampleCount];
        System.arraycopy(SAMPLES, 0, copy, 0, sampleCount);
        return copy;
    }

    public static synchronized void accept(short[] frame) {
        if (!recording || frame == null || frame.length == 0) return;

        int configuredLimit = Math.min(MAX_SAMPLES, EchoCraftConfig.recordingLimitSeconds() * 48_000);
        int count = Math.min(frame.length, configuredLimit - sampleCount);
        if (count <= 0) {
            recording = false;
            return;
        }

        double sumSquares = 0.0;
        for (int i = 0; i < count; i++) {
            short sample = frame[i];
            SAMPLES[sampleCount + i] = sample;
            double normalized = sample / 32768.0;
            sumSquares += normalized * normalized;
        }
        sampleCount += count;
        rms = Math.sqrt(sumSquares / count);

        if (sampleCount >= configuredLimit) {
            recording = false;
        }
    }
}
