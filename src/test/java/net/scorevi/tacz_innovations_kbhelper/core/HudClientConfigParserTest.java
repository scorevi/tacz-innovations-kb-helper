package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HudClientConfigParserTest {

    @Test
    void parsesGeneratedTomlWithCommentsAndIndentation() {
        String toml = """
                # generated file
                # master toggle
                enableReadabilityTweaks = true
                forceTextShadow = false
                drawBackdrop = true
                backdropColor = "#80000000"
                currentAmmoColor = "#FFFFFF"
                lowAmmoColor = "#FF5555"
                inventoryAmmoColor = "#FFFF55"
                dummyAmmoColor = "#55FFFF"
                reserveAmmoColor = "#AAAAAA"
                separatorColor = "#00FF00"
                gltSlotBorderEnabled = true
                gltUfGunBorderColor = "#FF11AAFF"
                gltPfGunBorderColor = "#FFFF11FF"
                gltUfAttachmentBorderColor = "#AA11FFFF"
                gltPfAttachmentBorderColor = "#FFAA11FF"
                """;
        HudClientConfigParser.Values values = HudClientConfigParser.parse(toml);
        assertNotNull(values);
        assertEquals(Boolean.TRUE, values.enableReadabilityTweaks());
        assertEquals(Boolean.FALSE, values.forceTextShadow());
        assertEquals(Boolean.TRUE, values.drawBackdrop());
        assertEquals("#80000000", values.backdropColor());
        assertEquals("#FFFFFF", values.currentAmmoColor());
        assertEquals("#FF5555", values.lowAmmoColor());
        assertEquals("#FFFF55", values.inventoryAmmoColor());
        assertEquals("#55FFFF", values.dummyAmmoColor());
        assertEquals("#AAAAAA", values.reserveAmmoColor());
        assertEquals("#00FF00", values.separatorColor());
        assertEquals(Boolean.TRUE, values.gltSlotBorderEnabled());
        assertEquals("#FF11AAFF", values.gltUfGunBorderColor());
        assertEquals("#FFFF11FF", values.gltPfGunBorderColor());
        assertEquals("#AA11FFFF", values.gltUfAttachmentBorderColor());
        assertEquals("#FFAA11FF", values.gltPfAttachmentBorderColor());
    }

    @Test
    void ignoresOtherSectionsAndParsesTopLevelKeys() {
        String toml = """
                enableReadabilityTweaks = true
                currentAmmoColor = "#111111"
                [other]
                currentAmmoColor = "#222222"
                [hud]
                lowAmmoColor = "#333333"
                """;
        HudClientConfigParser.Values values = HudClientConfigParser.parse(toml);
        assertNotNull(values);
        assertEquals(Boolean.TRUE, values.enableReadabilityTweaks());
        assertEquals("#111111", values.currentAmmoColor());
        assertNull(values.lowAmmoColor());
        assertNull(values.reserveAmmoColor());
    }

    @Test
    void invalidBooleansAndMissingKeysReturnNull() {
        String toml = """
                enableReadabilityTweaks = maybe
                forceTextShadow =
                """;
        HudClientConfigParser.Values values = HudClientConfigParser.parse(toml);
        assertNotNull(values);
        assertNull(values.enableReadabilityTweaks());
        assertNull(values.forceTextShadow());
        assertNull(values.drawBackdrop());
        assertNull(values.backdropColor());
        assertNull(values.gltSlotBorderEnabled());
        assertNull(values.gltUfGunBorderColor());
    }

    @Test
    void handlesInlineCommentsQuotesAndSingleQuotes() {
        String toml = """
                enableReadabilityTweaks = true # toggle on
                currentAmmoColor = '#12AB34' # single quoted
                backdropColor = "#80000000"
                separatorColor = "#FF0000#notcomment"
                """;
        HudClientConfigParser.Values values = HudClientConfigParser.parse(toml);
        assertNotNull(values);
        assertEquals(Boolean.TRUE, values.enableReadabilityTweaks());
        assertEquals("#12AB34", values.currentAmmoColor());
        assertEquals("#80000000", values.backdropColor());
        assertEquals("#FF0000#notcomment", values.separatorColor());
    }

    @Test
    void handlesEscapesAndWindowsLineEndings() {
        String toml = "currentAmmoColor = \"#FFFFFF\"\r\nlowAmmoColor = \"#00\\\"00\"\r\n";
        HudClientConfigParser.Values values = HudClientConfigParser.parse(toml);
        assertNotNull(values);
        assertEquals("#FFFFFF", values.currentAmmoColor());
        assertEquals("#00\"00", values.lowAmmoColor());
        assertNull(values.enableReadabilityTweaks());
    }

    @Test
    void unquotedStringsAndBooleanCaseAreAccepted() {
        String toml = """
                enableReadabilityTweaks = TRUE
                forceTextShadow = False
                dummyAmmoColor = 55FFFF
                """;
        HudClientConfigParser.Values values = HudClientConfigParser.parse(toml);
        assertNotNull(values);
        assertTrue(values.enableReadabilityTweaks());
        assertFalse(values.forceTextShadow());
        assertEquals("55FFFF", values.dummyAmmoColor());
    }

    @Test
    void quotedAndPaddedBooleansAreAccepted() {
        String toml = """
                enableReadabilityTweaks = "true"
                forceTextShadow = 'false'
                drawBackdrop = " TRUE "
                """;
        HudClientConfigParser.Values values = HudClientConfigParser.parse(toml);
        assertNotNull(values);
        assertEquals(Boolean.TRUE, values.enableReadabilityTweaks());
        assertEquals(Boolean.FALSE, values.forceTextShadow());
        assertEquals(Boolean.TRUE, values.drawBackdrop());
    }

    @Test
    void nullInputReturnsNull() {
        assertNull(HudClientConfigParser.parse(null));
    }
}
