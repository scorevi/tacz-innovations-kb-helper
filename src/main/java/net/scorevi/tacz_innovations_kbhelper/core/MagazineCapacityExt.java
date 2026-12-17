package net.scorevi.tacz_innovations_kbhelper.core;

public record MagazineCapacityExt(int version, Double capacityPercent, Integer capacityTier) {

    public static final int NO_VERSION = 0;

    public static final MagazineCapacityExt NONE = new MagazineCapacityExt(NO_VERSION, null, null);

    public MagazineCapacityExt(int version, Double capacityPercent) {
        this(version, capacityPercent, null);
    }

    public boolean isPassThrough() {
        return !hasCapacityPercent() && !hasCapacityTier();
    }

    public boolean hasCapacityPercent() {
        return capacityPercent != null && Double.isFinite(capacityPercent) && capacityPercent > 0.0;
    }

    public boolean hasCapacityTier() {
        return capacityTier != null && capacityTier >= 1 && capacityTier <= MagazineTierResolver.MAX_NATIVE_TIER;
    }
}
