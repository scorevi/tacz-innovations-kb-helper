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
}
