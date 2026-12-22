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
                [hud]
                \t# master toggle
                \tenableReadabilityTweaks = true
                \tforceTextShadow = false
                \tdrawBackdrop = true
                \tbackdropColor = "#80000000"
                \tcurrentAmmoColor = "#FFFFFF"
                \tlowAmmoColor = "#FF5555"
                \tinventoryAmmoColor = "#FFFF55"
                \tdummyAmmoColor = "#55FFFF"
                \treserveAmmoColor = "#AAAAAA"
                \tseparatorColor = "#00FF00"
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
    }

    @Test
    void ignoresOtherSectionsAndTopLevelKeys() {
        String toml = """
                enableReadabilityTweaks = true
                [other]
                currentAmmoColor = "#111111"
                [hud]
                currentAmmoColor = "#222222"
                """;
        HudClientConfigParser.Values values = HudClientConfigParser.parse(toml);
        assertNotNull(values);
        assertNull(values.enableReadabilityTweaks());
        assertEquals("#222222", values.currentAmmoColor());
        assertNull(values.lowAmmoColor());
    }

    @Test
    void invalidBooleansAndMissingKeysReturnNull() {
        String toml = """
                [hud]
                enableReadabilityTweaks = maybe
                forceTextShadow =
                """;
        HudClientConfigParser.Values values = HudClientConfigParser.parse(toml);
        assertNotNull(values);
        assertNull(values.enableReadabilityTweaks());
        assertNull(values.forceTextShadow());
        assertNull(values.drawBackdrop());
        assertNull(values.backdropColor());
    }

    @Test
    void handlesInlineCommentsQuotesAndSingleQuotes() {
        String toml = """
                [hud]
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
        String toml = "[hud]\r\ncurrentAmmoColor = \"#FFFFFF\"\r\nlowAmmoColor = \"#00\\\"00\"\r\n";
        HudClientConfigParser.Values values = HudClientConfigParser.parse(toml);
        assertNotNull(values);
        assertEquals("#FFFFFF", values.currentAmmoColor());
        assertEquals("#00\"00", values.lowAmmoColor());
        assertNull(values.enableReadabilityTweaks());
    }

    @Test
    void unquotedStringsAndBooleanCaseAreAccepted() {
        String toml = """
                [ hud ]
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
    void nullInputReturnsNull() {
        assertNull(HudClientConfigParser.parse(null));
    }
}
