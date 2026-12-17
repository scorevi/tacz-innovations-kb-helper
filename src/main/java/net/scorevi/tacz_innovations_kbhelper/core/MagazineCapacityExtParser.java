package net.scorevi.tacz_innovations_kbhelper.core;

public final class MagazineCapacityExtParser {

    public static final int SUPPORTED_VERSION = 1;

    private MagazineCapacityExtParser() {
    }

    public static MagazineCapacityExt parse(Integer version, Double capacityPercent, double maxPercentCap) {
        if (version == null || version != SUPPORTED_VERSION) {
            return MagazineCapacityExt.NONE;
        }
        if (capacityPercent == null || !Double.isFinite(capacityPercent) || capacityPercent <= 0.0) {
            return MagazineCapacityExt.NONE;
        }
        if (!Double.isFinite(maxPercentCap) || maxPercentCap <= 0.0) {
            return MagazineCapacityExt.NONE;
        }
        double clamped = Math.min(capacityPercent, maxPercentCap);
        if (clamped <= 0.0 || !Double.isFinite(clamped)) {
            return MagazineCapacityExt.NONE;
        }
        return new MagazineCapacityExt(SUPPORTED_VERSION, clamped);
    }
}
