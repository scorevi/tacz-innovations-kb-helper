package net.scorevi.tacz_innovations_kbhelper.core;

public record KitbashExt(int version, Integer ammoCapacityBonus) {

    public static final int NO_VERSION = 0;

    public static final KitbashExt NONE = new KitbashExt(NO_VERSION, null);

    public boolean isPassThrough() {
        return ammoCapacityBonus == null;
    }

    public boolean hasAmmoCapacityBonus() {
        return ammoCapacityBonus != null && ammoCapacityBonus > 0;
    }
}
