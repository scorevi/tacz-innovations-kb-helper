package net.scorevi.tacz_innovations_kbhelper.core;

/**
 * In-memory handshake flag set by the KubeJS script addon when it loads.
 *
 * <p>Volatile only: never persisted, never written to NBT, no packets. Tolerates null/empty
 * version strings so older or partially loaded script builds still register presence.</p>
 */
public final class AddonPresence {

    private static final int MAX_VERSION_LENGTH = 64;

    private static volatile boolean active;
    private static volatile String version = "";

    private AddonPresence() {
    }

    public static void markActive(String scriptVersion) {
        String normalized = scriptVersion == null ? "" : scriptVersion.trim();
        if (normalized.length() > MAX_VERSION_LENGTH) {
            normalized = normalized.substring(0, MAX_VERSION_LENGTH);
        }
        version = normalized;
        active = true;
    }

    public static boolean isActive() {
        return active;
    }

    public static String getVersion() {
        return version;
    }

    public static void reset() {
        active = false;
        version = "";
    }
}
