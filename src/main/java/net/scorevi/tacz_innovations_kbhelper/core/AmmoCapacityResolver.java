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

    public static int resolveCombined(int baseWithAttachments, KitbashExt gunExt, boolean gunBonusEnabled,
                                      MagazineCapacityExt magazineExt, boolean magazineBonusEnabled,
                                      int maxTotalBonusCap, double maxMagazinePercentCap) {
        if (baseWithAttachments <= 0) {
            return baseWithAttachments;
        }
        if (!gunBonusEnabled && !magazineBonusEnabled) {
            return baseWithAttachments;
        }
        // maxTotalBonusCap is the gun AmmoCapacityBonus cap. Zero/negative disables only the gun
        // bonus; magazine capacity percent remains controlled by its own enable flag/percent cap.
        boolean hasCombinedRoundCap = maxTotalBonusCap > 0;
        long roundCap = hasCombinedRoundCap ? maxTotalBonusCap : Long.MAX_VALUE;

        long gunBonus = 0;
        if (gunBonusEnabled && hasCombinedRoundCap && gunExt != null
                && gunExt.version() == KitbashExtParser.SUPPORTED_VERSION) {
            Integer bonus = gunExt.ammoCapacityBonus();
            if (bonus != null && bonus > 0) {
                gunBonus = Math.min((long) bonus, roundCap);
            }
        }

        long magazineBonus = 0;
        if (magazineBonusEnabled && magazineExt != null
                && magazineExt.version() == MagazineCapacityExtParser.SUPPORTED_VERSION
                && Double.isFinite(maxMagazinePercentCap) && maxMagazinePercentCap > 0.0) {
            Double percent = magazineExt.capacityPercent();
            if (percent != null && Double.isFinite(percent) && percent > 0.0) {
                double clampedPercent = Math.min(percent, maxMagazinePercentCap);
                double rawBonus = baseWithAttachments * clampedPercent;
                if (Double.isFinite(rawBonus) && rawBonus > 0.0) {
                    if (rawBonus >= roundCap) {
                        magazineBonus = roundCap;
                    } else {
                        magazineBonus = Math.min((long) Math.floor(rawBonus), roundCap);
                    }
                }
            }
        }

        long sumBonus = gunBonus + magazineBonus;
        long totalBonus = hasCombinedRoundCap ? Math.min(roundCap, sumBonus) : sumBonus;
        if (totalBonus <= 0) {
            return baseWithAttachments;
        }
        long sum = (long) baseWithAttachments + totalBonus;
        return sum >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) sum;
    }
}
