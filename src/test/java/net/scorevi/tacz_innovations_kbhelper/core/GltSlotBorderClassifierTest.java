package net.scorevi.tacz_innovations_kbhelper.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GltSlotBorderClassifierTest {

    @Test
    void acceptsOnlySupportedTierVersion() {
        assertTrue(GltSlotBorderClassifier.isSupportedVersion(1L));
        assertFalse(GltSlotBorderClassifier.isSupportedVersion(0L));
        assertFalse(GltSlotBorderClassifier.isSupportedVersion(2L));
        assertFalse(GltSlotBorderClassifier.isSupportedVersion(-1L));
        assertFalse(GltSlotBorderClassifier.isSupportedVersion(4294967297L));
        assertFalse(GltSlotBorderClassifier.isSupportedVersion(Integer.MAX_VALUE + 1L));
    }

    @Test
    void rejectsNonIntegerTagTypesEvenWithSupportedValue() {
        assertTrue(GltSlotBorderClassifier.isSupportedVersionTag(true, 1L));
        assertFalse(GltSlotBorderClassifier.isSupportedVersionTag(false, 1L));
        assertFalse(GltSlotBorderClassifier.isSupportedVersionTag(true, 2L));
    }

    @Test
    void classifiesTiersWithExpectedPrecedence() {
        assertEquals(GltSlotBorderTier.PF_GUN,
                GltSlotBorderClassifier.classify(true, true, true, true));
        assertEquals(GltSlotBorderTier.UF_GUN,
                GltSlotBorderClassifier.classify(false, true, true, true));
        assertEquals(GltSlotBorderTier.PF_ATTACHMENT,
                GltSlotBorderClassifier.classify(false, false, true, true));
        assertEquals(GltSlotBorderTier.UF_ATTACHMENT,
                GltSlotBorderClassifier.classify(false, false, false, true));
        assertEquals(GltSlotBorderTier.NONE,
                GltSlotBorderClassifier.classify(false, false, false, false));
    }
}
