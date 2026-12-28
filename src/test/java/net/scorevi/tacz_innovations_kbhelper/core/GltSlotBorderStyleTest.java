package net.scorevi.tacz_innovations_kbhelper.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GltSlotBorderStyleTest {

    @Test
    void clampsThicknessToSupportedBounds() {
        assertEquals(GltSlotBorderStyle.MIN_THICKNESS, GltSlotBorderStyle.clampThickness(Integer.MIN_VALUE));
        assertEquals(GltSlotBorderStyle.MIN_THICKNESS, GltSlotBorderStyle.clampThickness(0));
        assertEquals(1, GltSlotBorderStyle.clampThickness(1));
        assertEquals(4, GltSlotBorderStyle.clampThickness(4));
        assertEquals(GltSlotBorderStyle.MAX_THICKNESS, GltSlotBorderStyle.clampThickness(5));
        assertEquals(GltSlotBorderStyle.MAX_THICKNESS, GltSlotBorderStyle.clampThickness(99));
        assertEquals(GltSlotBorderStyle.MAX_THICKNESS, GltSlotBorderStyle.clampThickness(Integer.MAX_VALUE));
    }

    @Test
    void defaultThicknessIsWithinBounds() {
        assertEquals(GltSlotBorderStyle.DEFAULT_THICKNESS,
                GltSlotBorderStyle.clampThickness(GltSlotBorderStyle.DEFAULT_THICKNESS));
        assertEquals(1, GltSlotBorderStyle.MIN_THICKNESS);
        assertEquals(4, GltSlotBorderStyle.MAX_THICKNESS);
    }
}
