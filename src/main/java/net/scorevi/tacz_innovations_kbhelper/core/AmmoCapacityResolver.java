package net.scorevi.tacz_innovations_kbhelper.core;

public final class AmmoCapacityResolver {

    private AmmoCapacityResolver() {
    }

    public static int resolve(int baseWithAttachments, KitbashExt ext, int maxBonusCap,
                              boolean useInventoryAmmo, boolean skipBonus) {
        if (useInventoryAmmo || skipBonus) {
            return baseWithAttachments;
        }
        if (baseWithAttachments <= 0) {
            return baseWithAttachments;
        }
        if (maxBonusCap <= 0 || ext == null) {
            return baseWithAttachments;
        }
        Integer bonus = ext.ammoCapacityBonus();
        if (bonus == null || bonus <= 0) {
            return baseWithAttachments;
        }
        int clampedBonus = Math.min(bonus, maxBonusCap);
        if (clampedBonus <= 0) {
            return baseWithAttachments;
        }
        long sum = (long) baseWithAttachments + (long) clampedBonus;
        return sum >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) sum;
    }
}
