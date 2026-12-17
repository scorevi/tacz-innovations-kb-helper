package net.scorevi.tacz_innovations_kbhelper.core;

public record MagazineCapacityExt(int version, Double capacityPercent) {

    public static final int NO_VERSION = 0;

    public static final MagazineCapacityExt NONE = new MagazineCapacityExt(NO_VERSION, null);

    public boolean isPassThrough() {
        return capacityPercent == null;
    }

    public boolean hasCapacityPercent() {
        return capacityPercent != null && Double.isFinite(capacityPercent) && capacityPercent > 0.0;
    }
}
