package net.scorevi.tacz_innovations_kbhelper.core;

/**
 * Public dependency handshake for the KubeJS script addon.
 *
 * <p>The addon refuses to run unless the companion mod is present and exposes a matching
 * contract API version. Bump {@link #API_VERSION} whenever required getters,
 * {@code Kitbash.Ext} fields, or stability behavior change in a way the scripts depend on.
 * Keep the expected value in the KubeJS build tooling in sync.</p>
 */
public final class CompanionContract {

    public static final int API_VERSION = 1;

    private CompanionContract() {
    }

    public static int getApiVersion() {
        return API_VERSION;
    }

    public static boolean isCompatible(int scriptApiVersion) {
        return scriptApiVersion == API_VERSION;
    }
}
