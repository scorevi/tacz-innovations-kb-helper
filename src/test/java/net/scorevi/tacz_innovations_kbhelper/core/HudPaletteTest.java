package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class HudPaletteTest {

    private static HudPalette testPalette() {
        return new HudPalette(
                0xFF112233,
                0xFF445566,
                0xFF778899,
                0xFFAABBCC,
                0xFFDDEEFF,
                0xFF010203);
    }

    @Test
    void parseSixDigitColorAddsOpaqueAlpha() {
        assertEquals(0xFFFFFFFF, HudPalette.parseColor("#FFFFFF"));
        assertEquals(0xFFABCDEF, HudPalette.parseColor("abcdef"));
        assertEquals(0xFF000000, HudPalette.parseColor("  #000000  "));
    }

    @Test
    void parseEightDigitColorKeepsAlpha() {
        assertEquals(0x80112233, HudPalette.parseColor("#80112233"));
        assertEquals(0x00ABCDEF, HudPalette.parseColor("00ABCDEF"));
        assertEquals(0xFFFFFFFF, HudPalette.parseColor("#FFFFFFFF"));
    }

    @Test
    void invalidColorsReturnNull() {
        assertNull(HudPalette.parseColor(null));
        assertNull(HudPalette.parseColor(""));
        assertNull(HudPalette.parseColor("   "));
        assertNull(HudPalette.parseColor("#"));
        assertNull(HudPalette.parseColor("#FFF"));
        assertNull(HudPalette.parseColor("#FFFFFFFFF"));
        assertNull(HudPalette.parseColor("#GGGGGG"));
        assertNull(HudPalette.parseColor("12 34 56"));
        assertNull(HudPalette.parseColor("0xFFFFFF"));
    }

    @Test
    void parseColorOrDefaultFallsBackOnlyOnInvalidInput() {
        assertEquals(0xFF445566, HudPalette.parseColorOrDefault("#445566", 0xFF000000));
        assertEquals(0xFF000000, HudPalette.parseColorOrDefault(null, 0xFF000000));
        assertEquals(0xFF000000, HudPalette.parseColorOrDefault("", 0xFF000000));
        assertEquals(0xFF000000, HudPalette.parseColorOrDefault("nope", 0xFF000000));
    }

    @Test
    void mapCurrentAmmoColorMapsAllTaczStateColors() {
        HudPalette palette = testPalette();
        assertEquals(0xFF112233, palette.mapCurrentAmmoColor(0x00FFFFFF));
        assertEquals(0xFF445566, palette.mapCurrentAmmoColor(0x00FF5555));
        assertEquals(0xFF778899, palette.mapCurrentAmmoColor(0x00FFFF55));
        assertEquals(0xFFAABBCC, palette.mapCurrentAmmoColor(0x0055FFFF));
    }

    @Test
    void mapCurrentAmmoColorIgnoresAlphaBits() {
        HudPalette palette = testPalette();
        assertEquals(0xFF445566, palette.mapCurrentAmmoColor(0xFFFF5555));
        assertEquals(0xFFAABBCC, palette.mapCurrentAmmoColor(0xFF55FFFF));
    }

    @Test
    void mapCurrentAmmoColorPassesThroughUnknownColor() {
        HudPalette palette = testPalette();
        assertEquals(0x00123456, palette.mapCurrentAmmoColor(0x00123456));
        assertEquals(0xFF123456, palette.mapCurrentAmmoColor(0xFF123456));
    }

    @Test
    void mapReserveAmmoColorMapsGrayAndDummyColors() {
        HudPalette palette = testPalette();
        assertEquals(0xFFDDEEFF, palette.mapReserveAmmoColor(0x00AAAAAA));
        assertEquals(0xFFAABBCC, palette.mapReserveAmmoColor(0x0055FFFF));
        assertEquals(0xFFAABBCC, palette.mapReserveAmmoColor(0xFF55FFFF));
    }

    @Test
    void mapReserveAmmoColorPassesThroughUnknownColor() {
        HudPalette palette = testPalette();
        assertEquals(0x00888888, palette.mapReserveAmmoColor(0x00888888));
    }

    @Test
    void mapSeparatorColorMapsWhiteAndPassesThroughOthers() {
        HudPalette palette = testPalette();
        assertEquals(0xFF010203, palette.mapSeparatorColor(-1));
        assertEquals(0xFF010203, palette.mapSeparatorColor(0x00FFFFFF));
        assertEquals(0xFF123456, palette.mapSeparatorColor(0xFF123456));
    }

    @Test
    void defaultsMatchTaczOriginalColors() {
        HudPalette palette = HudPalette.defaults();
        assertEquals(0xFFFFFFFF, palette.mapCurrentAmmoColor(0x00FFFFFF));
        assertEquals(0xFFFF5555, palette.mapCurrentAmmoColor(0x00FF5555));
        assertEquals(0xFFFFFF55, palette.mapCurrentAmmoColor(0x00FFFF55));
        assertEquals(0xFF55FFFF, palette.mapCurrentAmmoColor(0x0055FFFF));
        assertEquals(0xFFAAAAAA, palette.mapReserveAmmoColor(0x00AAAAAA));
        assertEquals(0xFF55FFFF, palette.mapReserveAmmoColor(0x0055FFFF));
        assertEquals(0xFFFFFFFF, palette.mapSeparatorColor(-1));
    }
}
