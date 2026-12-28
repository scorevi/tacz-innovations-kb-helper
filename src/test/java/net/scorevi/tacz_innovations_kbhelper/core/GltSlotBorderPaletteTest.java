package net.scorevi.tacz_innovations_kbhelper.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GltSlotBorderPaletteTest {

    @Test
    void mapsEachTierToItsConfiguredColor() {
        GltSlotBorderPalette palette = new GltSlotBorderPalette(0xFF111111, 0xFF222222, 0xFF333333, 0xFF444444);
        assertEquals(0xFF111111, palette.colorFor(GltSlotBorderTier.UF_GUN));
        assertEquals(0xFF222222, palette.colorFor(GltSlotBorderTier.PF_GUN));
        assertEquals(0xFF333333, palette.colorFor(GltSlotBorderTier.UF_ATTACHMENT));
        assertEquals(0xFF444444, palette.colorFor(GltSlotBorderTier.PF_ATTACHMENT));
        assertEquals(0, palette.colorFor(GltSlotBorderTier.NONE));
        assertEquals(0, palette.colorFor(null));
    }

    @Test
    void reportsVisibilityOnlyWhenAtLeastOneColorHasAlpha() {
        assertTrue(new GltSlotBorderPalette(0xFF111111, 0, 0, 0).hasVisibleColor());
        assertTrue(new GltSlotBorderPalette(0, 0, 0, 0x01000000).hasVisibleColor());
        assertFalse(new GltSlotBorderPalette(0, 0, 0, 0).hasVisibleColor());
        assertFalse(new GltSlotBorderPalette(0x00112233, 0x00000000, 0x00FFFFFF, 0).hasVisibleColor());
    }
}
