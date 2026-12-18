package net.scorevi.tacz_innovations_kbhelper.core;

public final class MagazineTierResolver {

    public static final int MAX_NATIVE_TIER = 3;

    private MagazineTierResolver() {
    }

    public static int resolve(int nativeLevel, Integer parsedTier, int maxTierOverride, int tableLength) {
        if (parsedTier == null || parsedTier < 1 || parsedTier > MAX_NATIVE_TIER) {
            return nativeLevel;
        }
        int upperBound = Math.min(MAX_NATIVE_TIER, Math.min(maxTierOverride, tableLength));
        if (upperBound <= 0) {
            return nativeLevel;
        }
        int overrideTier = Math.min(parsedTier, upperBound);
        return overrideTier > nativeLevel ? overrideTier : nativeLevel;
    }
}
