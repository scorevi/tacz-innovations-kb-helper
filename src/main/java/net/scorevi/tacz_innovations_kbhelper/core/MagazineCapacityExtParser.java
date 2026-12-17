package net.scorevi.tacz_innovations_kbhelper.core;

public final class MagazineCapacityExtParser {

    public static final int SUPPORTED_VERSION = 1;

    private MagazineCapacityExtParser() {
    }

    public static MagazineCapacityExt parse(Integer version, Double capacityPercent, double maxPercentCap) {
        return parse(version, capacityPercent, null, maxPercentCap);
    }

    public static MagazineCapacityExt parse(Integer version, Double capacityPercent, Integer capacityTier,
                                            double maxPercentCap) {
        if (version == null || version != SUPPORTED_VERSION) {
            return MagazineCapacityExt.NONE;
        }
        Double clampedPercent = null;
        if (capacityPercent != null && Double.isFinite(capacityPercent) && capacityPercent > 0.0
                && Double.isFinite(maxPercentCap) && maxPercentCap > 0.0) {
            double clamped = Math.min(capacityPercent, maxPercentCap);
            if (Double.isFinite(clamped) && clamped > 0.0) {
                clampedPercent = clamped;
            }
        }
        Integer validTier = null;
        if (capacityTier != null && capacityTier >= 1 && capacityTier <= MagazineTierResolver.MAX_NATIVE_TIER) {
            validTier = capacityTier;
        }
        if (clampedPercent == null && validTier == null) {
            return MagazineCapacityExt.NONE;
        }
        return new MagazineCapacityExt(SUPPORTED_VERSION, clampedPercent, validTier);
    }
}
