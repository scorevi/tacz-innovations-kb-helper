package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MagazineCapacityEligibilityTest {

    private static boolean eligible(boolean companionLoaded, boolean enabled, double cap,
                                    boolean hasGun, boolean inventory, boolean infinite,
                                    boolean dummy, boolean hasTable, int level) {
        return MagazineCapacityEligibility.isEligible(companionLoaded, enabled, cap, hasGun,
                inventory, infinite, dummy, hasTable, level);
    }

    @Test
    void normalMagazineIsEligible() {
        assertTrue(eligible(true, true, 1.0, true, false, false, false, true, 1));
        assertTrue(eligible(true, true, 1.0, true, false, false, false, true, 3));
    }

    @Test
    void companionOrConfigDisabledIsNotEligible() {
        assertFalse(eligible(false, true, 1.0, true, false, false, false, true, 1));
        assertFalse(eligible(true, false, 1.0, true, false, false, false, true, 1));
        assertFalse(eligible(true, true, 0.0, true, false, false, false, true, 1));
        assertFalse(eligible(true, true, -1.0, true, false, false, false, true, 1));
        assertFalse(eligible(true, true, Double.NaN, true, false, false, false, true, 1));
    }

    @Test
    void nonGunOrSkippedGunIsNotEligible() {
        assertFalse(eligible(true, true, 1.0, false, false, false, false, true, 1));
        assertFalse(eligible(true, true, 1.0, true, true, false, false, true, 1));
        assertFalse(eligible(true, true, 1.0, true, false, true, false, true, 1));
        assertFalse(eligible(true, true, 1.0, true, false, false, true, true, 1));
    }

    @Test
    void missingAmmoTableOrZeroLevelIsNotEligible() {
        assertFalse(eligible(true, true, 1.0, true, false, false, false, false, 3));
        assertFalse(eligible(true, true, 1.0, true, false, false, false, true, 0));
        assertFalse(eligible(true, true, 1.0, true, false, false, false, true, -1));
    }
}
