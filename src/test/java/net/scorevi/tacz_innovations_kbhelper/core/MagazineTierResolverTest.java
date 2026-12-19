package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MagazineTierResolverTest {

    @Test
    void tierZeroOverrideRaisesNativeZeroToDonorTier() {
        assertEquals(2, MagazineTierResolver.resolve(0, 2, 3, 3));
    }

    @Test
    void tierOverrideIsUpwardOnly() {
        assertEquals(2, MagazineTierResolver.resolve(2, 2, 3, 3));
        assertEquals(3, MagazineTierResolver.resolve(3, 2, 3, 3));
    }

    @Test
    void tierOverrideClampsToArrayLength() {
        assertEquals(2, MagazineTierResolver.resolve(0, 3, 3, 2));
        assertEquals(1, MagazineTierResolver.resolve(0, 3, 3, 1));
    }

    @Test
    void tierOverrideClampsToConfigMax() {
        assertEquals(1, MagazineTierResolver.resolve(0, 3, 1, 3));
        assertEquals(2, MagazineTierResolver.resolve(0, 3, 2, 3));
    }

    @Test
    void invalidOrDisabledOverrideLeavesNativeLevel() {
        assertEquals(0, MagazineTierResolver.resolve(0, null, 3, 3));
        assertEquals(0, MagazineTierResolver.resolve(0, 0, 3, 3));
        assertEquals(0, MagazineTierResolver.resolve(0, 4, 3, 3));
        assertEquals(0, MagazineTierResolver.resolve(0, 2, 0, 3));
        assertEquals(0, MagazineTierResolver.resolve(0, 2, 3, 0));
    }

    @Test
    void nativeLevelAboveBoundIsLeftUnchanged() {
        assertEquals(3, MagazineTierResolver.resolve(3, 2, 2, 3));
    }
}
