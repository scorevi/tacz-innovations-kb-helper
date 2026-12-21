package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.scorevi.tacz_innovations_kbhelper.tiers.PFStatRecord;
import net.scorevi.tacz_innovations_kbhelper.tiers.UFStatRecord;

import org.junit.jupiter.api.Test;

class TierStatMathTest {

    @Test
    void fnv1aMatchesReferenceVectors() {
        assertEquals("811C9DC5", TierStatMath.fnv1aHex(""));
        assertEquals("E40C292C", TierStatMath.fnv1aHex("a"));
        assertEquals("811C9DC5", TierStatMath.fnv1aHex(null));
    }

    @Test
    void ufAndPfSerialsArePrefixedDeterministicAndUnique() {
        String uf = TierStatMath.ufSerial("tacz:ak47", "tacz:ak47|0", "salt");
        String ufAgain = TierStatMath.ufSerial("tacz:ak47", "tacz:ak47|0", "salt");
        String ufOther = TierStatMath.ufSerial("tacz:ak47", "tacz:ak47|1", "salt");
        String ufOtherSalt = TierStatMath.ufSerial("tacz:ak47", "tacz:ak47|0", "other");

        assertEquals(uf, ufAgain);
        assertTrue(uf.startsWith("UF-"));
        assertEquals(11, uf.length());
        assertEquals(uf.substring(3), uf.substring(3).toUpperCase());
        assertNotEquals(uf, ufOther);
        assertNotEquals(uf, ufOtherSalt);

        String pf = TierStatMath.pfSerial("tacz:ak47", "tacz:ak47|0", "salt");
        assertTrue(pf.startsWith("PF-"));
        assertEquals(11, pf.length());
        assertTrue(TierStatMath.pfSerial(null, null, null).startsWith("PF-"));
    }

    @Test
    void ufBakedStatsScaleByConfigurablePercentRangeOfBaseStats() {
        UFStatRecord base = new UFStatRecord(100.0, 0.5, 2.0, 6.0, 500.0);
        UFStatRecord uf = TierStatMath.ufBakedStats(base, 0.02, 0.05, "spearhead|308|");
        UFStatRecord again = TierStatMath.ufBakedStats(base, 0.02, 0.05, "spearhead|308|");

        assertEquals(uf, again);
        assertTrue(uf.damage() >= 2.0 - 0.0001 && uf.damage() <= 5.0 + 0.0001);
        assertTrue(uf.armorIgnore() >= 0.01 - 0.0001 && uf.armorIgnore() <= 0.025 + 0.0001);
        assertTrue(uf.headshot() >= 0.04 - 0.0001 && uf.headshot() <= 0.10 + 0.0001);
        assertTrue(uf.pierce() >= 0.12 - 0.0001 && uf.pierce() <= 0.30 + 0.0001);
        assertTrue(uf.ammoSpeed() >= 10.0 - 0.0001 && uf.ammoSpeed() <= 25.0 + 0.0001);
    }

    @Test
    void pfBakedStatsUseHigherPercentRangeAndScaleWithoutHardCaps() {
        PFStatRecord base = new PFStatRecord(1000.0, 0.8, 3.0, 10.0, 800.0);
        PFStatRecord pf = TierStatMath.pfBakedStats(base, 0.08, 0.16, "sniper|308|");

        assertTrue(pf.damage() >= 80.0 - 0.0001 && pf.damage() <= 160.0 + 0.0001);
        assertTrue(pf.armorIgnore() >= 0.064 - 0.0001 && pf.armorIgnore() <= 0.128 + 0.0001);
        assertTrue(pf.ammoSpeed() >= 64.0 - 0.0001 && pf.ammoSpeed() <= 128.0 + 0.0001);
        assertTrue(pf.damage() > 75.0, "percentage scaling must not be capped by the old target ceiling");
    }

    @Test
    void bakedStatsHandleZeroNegativeAndInvalidInputsSafely() {
        assertEquals(UFStatRecord.ZERO, TierStatMath.ufBakedStats(null, 0.02, 0.05, "seed"));
        assertEquals(PFStatRecord.ZERO, TierStatMath.pfBakedStats(null, 0.08, 0.16, "seed"));

        UFStatRecord invalidBase = new UFStatRecord(Double.NaN, -1.0, Double.POSITIVE_INFINITY, 0.0, -0.5);
        UFStatRecord invalid = TierStatMath.ufBakedStats(invalidBase, 0.02, 0.05, "seed");
        assertEquals(UFStatRecord.ZERO, invalid);

        UFStatRecord zeroRange = TierStatMath.ufBakedStats(
                new UFStatRecord(100.0, 1.0, 2.0, 4.0, 500.0), 0.0, 0.0, "seed");
        assertEquals(UFStatRecord.ZERO, zeroRange);

        UFStatRecord reversed = TierStatMath.ufBakedStats(
                new UFStatRecord(100.0, 1.0, 2.0, 4.0, 500.0), 0.15, 0.05, "seed");
        assertEquals(15.0, reversed.damage(), 0.0001);
    }
}
