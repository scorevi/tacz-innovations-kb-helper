package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GunTierRulesTest {

    private static String reason(boolean chassisPf, boolean chassisUf, boolean donorPf, boolean donorUf, boolean donorLegacy) {
        return GunTierRules.getStrictDonorBlockReason(chassisPf, chassisUf, donorPf, donorUf, donorLegacy);
    }

    @Test
    void unmarkedChassisAcceptsUnmarkedDonorOnly() {
        assertEquals("", reason(false, false, false, false, false));
        assertEquals(GunTierRules.REASON_UF_DONOR, reason(false, false, false, true, false));
        assertEquals(GunTierRules.REASON_PF_DONOR, reason(false, false, true, false, false));
        assertEquals(GunTierRules.REASON_LEGACY_DONOR, reason(false, false, false, false, true));
    }

    @Test
    void ufChassisAcceptsUfDonorOnly() {
        assertEquals("", reason(false, true, false, true, false));
        assertEquals(GunTierRules.REASON_TIER_MISMATCH, reason(false, true, false, false, false));
        assertEquals(GunTierRules.REASON_PF_DONOR, reason(false, true, true, false, false));
        assertEquals(GunTierRules.REASON_LEGACY_DONOR, reason(false, true, false, false, true));
    }

    @Test
    void pfChassisAcceptsUfOrUnmarkedDonors() {
        assertEquals("", reason(true, false, false, true, false));
        assertEquals("", reason(true, false, false, false, false));
        assertEquals(GunTierRules.REASON_PF_DONOR, reason(true, false, true, false, false));
        assertEquals(GunTierRules.REASON_LEGACY_DONOR, reason(true, false, false, false, true));
    }

    @Test
    void pfDonorBlockedForEveryChassis() {
        assertEquals(GunTierRules.REASON_PF_DONOR, reason(true, false, true, false, false));
        assertEquals(GunTierRules.REASON_PF_DONOR, reason(false, true, true, false, false));
        assertEquals(GunTierRules.REASON_PF_DONOR, reason(false, false, true, false, false));
    }

    @Test
    void legacyDonorBlockedForEveryChassis() {
        assertEquals(GunTierRules.REASON_LEGACY_DONOR, reason(true, false, false, false, true));
        assertEquals(GunTierRules.REASON_LEGACY_DONOR, reason(false, true, false, false, true));
        assertEquals(GunTierRules.REASON_LEGACY_DONOR, reason(false, false, false, false, true));
    }

    @Test
    void pfDonorTakesPrecedenceOnMalformedDualTags() {
        assertEquals(GunTierRules.REASON_PF_DONOR, reason(true, false, true, true, false));
        assertEquals(GunTierRules.REASON_PF_DONOR, reason(false, true, true, true, false));
        assertEquals(GunTierRules.REASON_PF_DONOR, reason(false, false, true, true, false));
    }

    @Test
    void pfChassisTakesPrecedenceWhenBothChassisFlagsSet() {
        assertEquals("", reason(true, true, false, true, false));
        assertEquals("", reason(true, true, false, false, false));
    }
}
