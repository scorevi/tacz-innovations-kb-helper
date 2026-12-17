package net.scorevi.tacz_innovations_kbhelper.core;

public final class KitbashExtParser {

    public static final int SUPPORTED_VERSION = 1;

    private KitbashExtParser() {
    }

    public static KitbashExt parse(Integer version, Integer ammoCapacityBonus, int maxBonusCap) {
        if (version == null || version != SUPPORTED_VERSION) {
            return KitbashExt.NONE;
        }
        if (ammoCapacityBonus == null || ammoCapacityBonus <= 0) {
            return KitbashExt.NONE;
        }
        if (maxBonusCap <= 0) {
            return KitbashExt.NONE;
        }
        int clampedBonus = Math.min(ammoCapacityBonus, maxBonusCap);
        if (clampedBonus <= 0) {
            return KitbashExt.NONE;
        }
        return new KitbashExt(SUPPORTED_VERSION, clampedBonus);
    }
}
