package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.scorevi.tacz_innovations_kbhelper.tiers.PFStatRecord;
import net.scorevi.tacz_innovations_kbhelper.tiers.PfStatCurve;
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
    void clampUfBonusClampsToAbsoluteBoundsWithoutJointCaps() {
        assertEquals(UFStatRecord.DEFAULTS, TierStatMath.clampUfBonus(UFStatRecord.DEFAULTS));
        assertEquals(new UFStatRecord(5.0, 0.2, 0.5, 1.0, 100.0),
                TierStatMath.clampUfBonus(new UFStatRecord(5.0, 0.2, 0.5, 1.0, 100.0)));
        assertEquals(UFStatRecord.ZERO, TierStatMath.clampUfBonus(new UFStatRecord(
                -1.0, Double.NaN, Double.POSITIVE_INFINITY, -0.0, Double.NEGATIVE_INFINITY)));
        assertEquals(new UFStatRecord(100.0, 1.0, 10.0, 20.0, 100000.0),
                TierStatMath.clampUfBonus(new UFStatRecord(500.0, 5.0, 100.0, 100.0, 2000000.0)));
        assertEquals(UFStatRecord.ZERO, TierStatMath.clampUfBonus(null));
    }

    @Test
    void ufBakedStatsScaleMinimallyAndStayWithinConfiguredBonuses() {
        UFStatRecord base = UFStatRecord.DEFAULTS;
        UFStatRecord pistol = TierStatMath.ufBakedStats(base, "pistol", "tacz:9mm", "");
        UFStatRecord sniper = TierStatMath.ufBakedStats(base, "sniper", "tacz:9mm", "");
        UFStatRecord sniperAgain = TierStatMath.ufBakedStats(base, "sniper", "tacz:9mm", "");

        assertEquals(sniper, sniperAgain);
        assertTrue(pistol.damage() > 0.0 && pistol.damage() <= base.damage());
        assertTrue(sniper.damage() > 0.0 && sniper.damage() <= base.damage());
        assertTrue(sniper.damage() >= pistol.damage(), "sniper should scale no lower than pistol");
        assertTrue(pistol.damage() >= base.damage() * 0.75 - 0.0001);
        assertTrue(sniper.ammoSpeed() <= base.ammoSpeed());
        assertTrue(sniper.ammoSpeed() >= base.ammoSpeed() * 0.75 - 0.0001);

        UFStatRecord nulls = TierStatMath.ufBakedStats(base, null, null, null);
        UFStatRecord empties = TierStatMath.ufBakedStats(base, "", "", "");
        assertEquals(empties, nulls);
        assertEquals(UFStatRecord.ZERO, TierStatMath.ufBakedStats(null, "rifle", "cal", ""));
        UFStatRecord huge = TierStatMath.ufBakedStats(new UFStatRecord(1.0e6, 10.0, 100.0, 100.0, 1.0e9),
                "sniper", "cal", "20");
        assertTrue(Double.isFinite(huge.damage()) && huge.damage() <= 100.0);
        assertTrue(huge.armorIgnore() <= 1.0 && huge.headshot() <= 10.0 && huge.pierce() <= 20.0 && huge.ammoSpeed() <= 100000.0);
    }

    @Test
    void pfBakedStatsAreDeterministicAndWithinTargets() {
        PFStatRecord targets = PFStatRecord.DEFAULTS;
        PfStatCurve curve = PfStatCurve.DEFAULTS;
        PFStatRecord first = TierStatMath.pfBakedStats("rifle", "tacz:7_62x39", "", targets, curve, 3, 7);
        PFStatRecord second = TierStatMath.pfBakedStats("rifle", "tacz:7_62x39", "", targets, curve, 3, 7);

        assertEquals(first, second);
        assertTrue(first.damage() > 0.0 && first.damage() <= targets.damage());
        assertTrue(first.armorIgnore() > 0.0 && first.armorIgnore() <= targets.armorIgnore());
        assertTrue(first.headshot() > 0.0 && first.headshot() <= targets.headshot());
        assertTrue(first.pierce() > 0.0 && first.pierce() <= targets.pierce());
        assertTrue(first.ammoSpeed() > 0.0 && first.ammoSpeed() <= targets.ammoSpeed());
        assertTrue(first.damage() < 15.0, "default PF level-one damage should stay conservative");
    }

    @Test
    void pfBakedStatsPreferStrongerGunTypesAndHigherRecipeValues() {
        PFStatRecord targets = PFStatRecord.DEFAULTS;
        PfStatCurve curve = PfStatCurve.DEFAULTS;

        PFStatRecord pistol = TierStatMath.pfBakedStats("pistol", "tacz:9mm", "", targets, curve, 3, 7);
        PFStatRecord sniper = TierStatMath.pfBakedStats("sniper", "tacz:9mm", "", targets, curve, 3, 7);
        assertTrue(sniper.damage() > pistol.damage());

        PFStatRecord lowRecipe = TierStatMath.pfBakedStats("rifle", "tacz:5_56x45", "1", targets, curve, 3, 7);
        PFStatRecord highRecipe = TierStatMath.pfBakedStats("rifle", "tacz:5_56x45", "50", targets, curve, 3, 7);
        assertTrue(highRecipe.damage() > lowRecipe.damage());
    }

    @Test
    void pfBakedStatsHandleNullsZeroTargetsAndInvalidCurvesSafely() {
        PFStatRecord targets = PFStatRecord.DEFAULTS;
        PfStatCurve curve = PfStatCurve.DEFAULTS;

        PFStatRecord nulls = TierStatMath.pfBakedStats(null, null, null, targets, curve, 3, 7);
        PFStatRecord empties = TierStatMath.pfBakedStats("", "", "", targets, curve, 3, 7);
        assertEquals(empties, nulls);

        assertEquals(PFStatRecord.ZERO, TierStatMath.pfBakedStats("rifle", "cal", "", PFStatRecord.ZERO, curve, 3, 7));
        assertEquals(PFStatRecord.ZERO, TierStatMath.pfBakedStats("rifle", "cal", "",
                targets, new PfStatCurve(0.65, 1.2, 0.0), 3, 7));
        assertEquals(PFStatRecord.ZERO, TierStatMath.pfBakedStats("rifle", "cal", "", targets, null, 3, 7));
        assertEquals(PFStatRecord.ZERO, TierStatMath.pfBakedStats("rifle", "cal", "", null, curve, 3, 7));

        PFStatRecord weirdTargets = new PFStatRecord(Double.NaN, -1.0, Double.POSITIVE_INFINITY, 1.0, 500.0);
        PfStatCurve weirdCurve = new PfStatCurve(Double.NaN, Double.NaN, Double.NaN);
        PFStatRecord result = TierStatMath.pfBakedStats("rifle", "cal", "", weirdTargets, weirdCurve, 0, 0);
        assertTrue(Double.isFinite(result.damage()));
        assertTrue(Double.isFinite(result.armorIgnore()));
        assertTrue(Double.isFinite(result.headshot()));
        assertTrue(Double.isFinite(result.pierce()));
        assertTrue(Double.isFinite(result.ammoSpeed()));
        assertEquals(0.0, result.damage());
        assertEquals(0.0, result.armorIgnore());
        assertEquals(0.0, result.headshot());
        assertTrue(result.pierce() >= 0.0 && result.pierce() <= 1.0);
        assertTrue(result.ammoSpeed() >= 0.0 && result.ammoSpeed() <= 500.0);

        PFStatRecord giant = new PFStatRecord(1.0e308, 1.0e308, 1.0e308, 1.0e308, 1.0e308);
        PFStatRecord giantResult = TierStatMath.pfBakedStats("rpg", "cal", "100", giant, curve, 3, 7);
        assertTrue(Double.isFinite(giantResult.damage()));
        assertTrue(giantResult.damage() <= 500.0, "PF damage target is conservatively capped");
        assertTrue(giantResult.armorIgnore() <= 1.0);
    }

    @Test
    void pfBakedStatsRespectTargetCeilingsAndConfigBounds() {
        PFStatRecord smallTargets = new PFStatRecord(5.0, 0.2, 0.5, 0.4, 100.0);
        PFStatRecord result = TierStatMath.pfBakedStats("sniper", "tacz:308", "99",
                smallTargets, PfStatCurve.DEFAULTS, 3, 7);
        assertTrue(result.damage() <= 5.0);
        assertTrue(result.armorIgnore() <= 0.2);
        assertTrue(result.headshot() <= 0.5);
        assertTrue(result.pierce() <= 0.4);
        assertTrue(result.ammoSpeed() <= 100.0);

        PfStatCurve extremeCurve = new PfStatCurve(5.0, -10.0, 50.0);
        PFStatRecord extreme = TierStatMath.pfBakedStats("sniper", "tacz:308", "99",
                PFStatRecord.DEFAULTS, extremeCurve, 3, 1);
        assertTrue(extreme.damage() <= PFStatRecord.DEFAULTS.damage());
        assertTrue(Double.isFinite(extreme.damage()));
    }
}
