package dev.echocraft.voice;

import java.util.LinkedHashMap;
import java.util.Map;

/** Small session-local collection of accepted voice copies, keyed by block ID. */
public final class VoiceProfileStore {
    private static final int MAX_PROFILES = 8;
    private static final Map<String, short[]> PROFILES = new LinkedHashMap<>();

    private VoiceProfileStore() {}

    public static synchronized boolean save(String blockId, short[] samples) {
        if (blockId == null || samples == null || samples.length < 2400) return false;
        if (!PROFILES.containsKey(blockId) && PROFILES.size() >= MAX_PROFILES) {
            String oldest = PROFILES.keySet().iterator().next();
            PROFILES.remove(oldest);
        }
        PROFILES.put(blockId, samples.clone());
        return true;
    }

    public static synchronized boolean hasProfile(String blockId) {
        return PROFILES.containsKey(blockId);
    }

    public static synchronized short[] get(String blockId) {
        short[] samples = PROFILES.get(blockId);
        return samples == null ? new short[0] : samples.clone();
    }
}
