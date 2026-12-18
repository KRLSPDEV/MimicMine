package dev.echocraft.client;

/** Prevents the break-sound replacement hook from altering the editor's original preview. */
public final class OriginalBlockSoundPreview {
    private static boolean playing;

    private OriginalBlockSoundPreview() {}

    public static boolean isPlaying() {
        return playing;
    }

    public static void play(Runnable preview) {
        boolean previous = playing;
        playing = true;
        try {
            preview.run();
        } finally {
            playing = previous;
        }
    }
}
