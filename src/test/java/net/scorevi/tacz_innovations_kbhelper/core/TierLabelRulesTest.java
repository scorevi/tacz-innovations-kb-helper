package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class TierLabelRulesTest {

    @Test
    void acceptsValidPrefixesAndSuffixes() {
        assertEquals("UF-", TierLabelRules.normalizePrefix("UF-"));
        assertEquals("UNF-", TierLabelRules.normalizePrefix("  UNF-  "));
        assertEquals("Unfused", TierLabelRules.normalizeSuffix("Unfused"));
        assertEquals("Mk II", TierLabelRules.normalizeSuffix("Mk II"));
    }

    @Test
    void rejectsEmptyNullAndOverlongLabels() {
        assertNull(TierLabelRules.normalizePrefix(null));
        assertNull(TierLabelRules.normalizePrefix(""));
        assertNull(TierLabelRules.normalizePrefix("   "));
        assertNull(TierLabelRules.normalizePrefix("12345678901234567"));
        assertNull(TierLabelRules.normalizeSuffix("12345678901234567"));
    }

    @Test
    void definesMaxLengthAsSixteen() {
        assertEquals(16, TierLabelRules.MAX_LABEL_LENGTH);
        assertEquals("1234567890123456", TierLabelRules.normalizePrefix("1234567890123456"));
    }

    @Test
    void prefixRejectsInternalWhitespaceAndControlCharacters() {
        assertNull(TierLabelRules.normalizePrefix("UF -"));
        assertNull(TierLabelRules.normalizePrefix("U\tF"));
        assertNull(TierLabelRules.normalizePrefix("UF\u0000"));
        assertNull(TierLabelRules.normalizePrefix("UF\u00A7"));
    }

    @Test
    void suffixAllowsInternalSpacesButRejectsControlCharacters() {
        assertEquals("Pre Fused", TierLabelRules.normalizeSuffix("Pre Fused"));
        assertNull(TierLabelRules.normalizeSuffix("UF\n"));
        assertNull(TierLabelRules.normalizeSuffix("UF\u00A7"));
    }
}
