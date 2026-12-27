package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AmmoCapacityResolverTest {

    private static KitbashExt parsedBonus(int bonus) {
        return KitbashExtParser.parse(1, bonus, 1000);
    }

    @Test
    void nullParsedDataReturnsBaseUnchanged() {
        assertEquals(30, AmmoCapacityResolver.resolve(30, null, 10, false, false));
    }

    @Test
    void passThroughParsedDataReturnsBaseUnchanged() {
        assertEquals(30, AmmoCapacityResolver.resolve(30, KitbashExt.NONE, 10, false, false));
    }

    @Test
    void parsedDataWithoutBonusReturnsBaseUnchanged() {
        KitbashExt ext = new KitbashExt(1, null);
        assertEquals(30, AmmoCapacityResolver.resolve(30, ext, 10, false, false));
    }

    @Test
    void parsedDataWithNonPositiveBonusReturnsBaseUnchanged() {
        KitbashExt ext = new KitbashExt(1, -4);
        assertEquals(30, AmmoCapacityResolver.resolve(30, ext, 10, false, false));
    }

    @Test
    void validBonusIsAddedToBase() {
        assertEquals(35, AmmoCapacityResolver.resolve(30, parsedBonus(5), 10, false, false));
    }

    @Test
    void capLoweredBelowParsedBonusReclampsBonus() {
        KitbashExt parsedWithLargeCap = KitbashExtParser.parse(1, 15, 20);
        assertEquals(15, parsedWithLargeCap.ammoCapacityBonus());
        assertEquals(35, AmmoCapacityResolver.resolve(30, parsedWithLargeCap, 5, false, false));
    }

    @Test
    void zeroCapReturnsBaseUnchanged() {
        assertEquals(30, AmmoCapacityResolver.resolve(30, parsedBonus(5), 0, false, false));
    }

    @Test
    void negativeCapReturnsBaseUnchanged() {
        assertEquals(30, AmmoCapacityResolver.resolve(30, parsedBonus(5), -7, false, false));
    }

    @Test
    void zeroBaseReturnsZeroUnchanged() {
        assertEquals(0, AmmoCapacityResolver.resolve(0, parsedBonus(5), 10, false, false));
    }

    @Test
    void negativeBaseReturnsBaseUnchanged() {
        assertEquals(-9, AmmoCapacityResolver.resolve(-9, parsedBonus(5), 10, false, false));
    }

    @Test
    void baseAtMaxValueStaysAtMaxValue() {
        KitbashExt ext = parsedBonus(10);
        assertEquals(Integer.MAX_VALUE,
                AmmoCapacityResolver.resolve(Integer.MAX_VALUE, ext, 10, false, false));
    }

    @Test
    void nearMaxValueBaseSaturatesOnOverflow() {
        KitbashExt ext = parsedBonus(10);
        assertEquals(Integer.MAX_VALUE,
                AmmoCapacityResolver.resolve(Integer.MAX_VALUE - 5, ext, 10, false, false));
    }

    @Test
    void largeBonusSaturatesWithoutWrappingNegative() {
        KitbashExt ext = KitbashExtParser.parse(1, Integer.MAX_VALUE, Integer.MAX_VALUE);
        int result = AmmoCapacityResolver.resolve(Integer.MAX_VALUE - 1, ext, Integer.MAX_VALUE, false, false);
        assertEquals(Integer.MAX_VALUE, result);
    }

    @Test
    void useInventoryAmmoIgnoresBonus() {
        assertEquals(30, AmmoCapacityResolver.resolve(30, parsedBonus(5), 10, true, false));
    }

    @Test
    void skipBonusIgnoresBonus() {
        assertEquals(30, AmmoCapacityResolver.resolve(30, parsedBonus(5), 10, false, true));
    }

    private static KitbashExt gunExt(int bonus) {
        return KitbashExtParser.parse(1, bonus, 1000);
    }

    private static MagazineCapacityExt magExt(double percent) {
        return MagazineCapacityExtParser.parse(1, percent, 10.0);
    }

    private static int combined(int base, KitbashExt gunExt, boolean gunEnabled,
                               MagazineCapacityExt magExt, boolean magEnabled,
                               int maxTotalCap, double maxMagPercent) {
        return AmmoCapacityResolver.resolveCombined(base, gunExt, gunEnabled,
                magExt, magEnabled, maxTotalCap, maxMagPercent);
    }

    @Test
    void magazineBonusFloorsAndAddsToBase() {
        assertEquals(34, combined(30, KitbashExt.NONE, true, magExt(0.15), true, 100, 1.0));
        assertEquals(39, combined(34, KitbashExt.NONE, true, magExt(0.15), true, 100, 1.0));
        assertEquals(42, combined(37, KitbashExt.NONE, true, magExt(0.15), true, 100, 1.0));
        assertEquals(46, combined(40, KitbashExt.NONE, true, magExt(0.15), true, 100, 1.0));
        assertEquals(1, combined(1, KitbashExt.NONE, true, magExt(0.15), true, 100, 1.0));
    }

    @Test
    void gunAndMagazineBonusesStackUnderCombinedCap() {
        assertEquals(48, combined(35, gunExt(10), true, magExt(0.10), true, 100, 1.0));
        assertEquals(150, combined(80, gunExt(30), true, magExt(0.50), true, 100, 1.0));
        assertEquals(48, combined(35, gunExt(10), true, magExt(0.10), true, 15, 1.0));
        assertEquals(45, combined(35, gunExt(10), true, magExt(0.10), true, 10, 1.0));
    }

    @Test
    void combinedCapZeroDisablesOnlyGunBonusAndKeepsMagazineBonus() {
        assertEquals(40, combined(35, gunExt(10), true, magExt(0.15), true, 0, 1.0));
        assertEquals(40, combined(35, gunExt(10), true, magExt(0.15), true, -5, 1.0));
        assertEquals(35, combined(35, gunExt(10), true, magExt(0.15), false, 0, 1.0));
        assertEquals(35, combined(35, gunExt(10), false, magExt(0.15), false, 0, 1.0));
    }

    @Test
    void combinedZeroCapStillCapsMagazineByPercentAndSaturatesSafely() {
        assertEquals(70, combined(35, gunExt(10), true, magExt(2.0), true, 0, 1.0));
        assertEquals(52, combined(35, gunExt(10), true, magExt(2.0), true, 0, 0.5));
        MagazineCapacityExt huge = new MagazineCapacityExt(1, 10.0);
        KitbashExt gun = KitbashExtParser.parse(1, Integer.MAX_VALUE, Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE,
                combined(Integer.MAX_VALUE - 1, gun, true, huge, true, 0, 10.0));
    }

    @Test
    void disabledFlagsDisableRespectiveBonuses() {
        assertEquals(40, combined(35, gunExt(10), false, magExt(0.15), true, 100, 1.0));
        assertEquals(45, combined(35, gunExt(10), true, magExt(0.15), false, 100, 1.0));
        assertEquals(35, combined(35, gunExt(10), false, magExt(0.15), false, 100, 1.0));
    }

    @Test
    void magazinePercentIsClampedToReadCap() {
        assertEquals(60, combined(30, KitbashExt.NONE, true, magExt(5.0), true, 100, 1.0));
        assertEquals(45, combined(30, KitbashExt.NONE, true, magExt(2.0), true, 100, 0.5));
    }

    @Test
    void invalidMagazineExtIsIgnored() {
        assertEquals(30, combined(30, KitbashExt.NONE, true, MagazineCapacityExt.NONE, true, 100, 1.0));
        assertEquals(30, combined(30, KitbashExt.NONE, true, new MagazineCapacityExt(1, null), true, 100, 1.0));
        assertEquals(30, combined(30, KitbashExt.NONE, true, new MagazineCapacityExt(1, Double.NaN), true, 100, 1.0));
        assertEquals(30, combined(30, KitbashExt.NONE, true, new MagazineCapacityExt(1, 0.15), true, 100, Double.NaN));
        assertEquals(30, combined(30, KitbashExt.NONE, true, new MagazineCapacityExt(1, 0.15), true, 100, 0.0));
    }

    @Test
    void nonPositiveBaseIsPassedThrough() {
        assertEquals(0, combined(0, gunExt(10), true, magExt(0.15), true, 100, 1.0));
        assertEquals(-9, combined(-9, gunExt(10), true, magExt(0.15), true, 100, 1.0));
    }

    @Test
    void nonMonotonicTierBasesUseTaCZResult() {
        assertEquals(40, combined(35, KitbashExt.NONE, true, magExt(0.15), true, 100, 1.0));
        assertEquals(51, combined(45, KitbashExt.NONE, true, magExt(0.15), true, 100, 1.0));
        assertEquals(57, combined(50, KitbashExt.NONE, true, magExt(0.15), true, 100, 1.0));
    }

    @Test
    void combinedResultSaturatesAtIntegerMax() {
        KitbashExt gun = KitbashExtParser.parse(1, Integer.MAX_VALUE, Integer.MAX_VALUE);
        MagazineCapacityExt mag = new MagazineCapacityExt(1, 10.0);
        assertEquals(Integer.MAX_VALUE,
                combined(Integer.MAX_VALUE - 1, gun, true, mag, true, Integer.MAX_VALUE, 10.0));
    }
}
