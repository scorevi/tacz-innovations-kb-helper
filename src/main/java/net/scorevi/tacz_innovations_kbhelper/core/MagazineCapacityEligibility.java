package net.scorevi.tacz_innovations_kbhelper.core;

public final class MagazineCapacityEligibility {

    private MagazineCapacityEligibility() {
    }

    public static boolean isEligible(boolean companionLoaded, boolean magazineBonusEnabled, double maxPercentCap,
                                     boolean hasGun, boolean useInventoryAmmo, boolean infiniteReload,
                                     boolean useDummyAmmo, boolean hasExtendedMagTable, int magExtendLevel) {
        if (!companionLoaded || !magazineBonusEnabled) {
            return false;
        }
        if (!Double.isFinite(maxPercentCap) || maxPercentCap <= 0.0) {
            return false;
        }
        if (!hasGun) {
            return false;
        }
        if (useInventoryAmmo || infiniteReload || useDummyAmmo) {
            return false;
        }
        if (!hasExtendedMagTable) {
            return false;
        }
        return magExtendLevel > 0;
    }
}
