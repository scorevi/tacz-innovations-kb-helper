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

    @Test
    void parsesIntegerThicknessAndRejectsInvalidValues() {
        HudClientConfigParser.Values values = HudClientConfigParser.parse("""
                gltSlotBorderThickness = 3
                """);
        assertNotNull(values);
        assertEquals(Integer.valueOf(3), values.gltSlotBorderThickness());

        HudClientConfigParser.Values quoted = HudClientConfigParser.parse("""
                gltSlotBorderThickness = "2"
                """);
        assertNotNull(quoted);
        assertEquals(Integer.valueOf(2), quoted.gltSlotBorderThickness());

        HudClientConfigParser.Values invalid = HudClientConfigParser.parse("""
                gltSlotBorderThickness = thick
                enableReadabilityTweaks = true
                """);
        assertNotNull(invalid);
        assertNull(invalid.gltSlotBorderThickness());
        assertEquals(Boolean.TRUE, invalid.enableReadabilityTweaks());
    }

    @Test
    void treatsUnterminatedQuotedStringsAsUnreadable() {
        HudClientConfigParser.Values values = HudClientConfigParser.parse("""
                gltUfGunBorderColor = "#FF55FF
                gltPfGunBorderColor = '#FF55FF'
                """);
        assertNotNull(values);
        assertNull(values.gltUfGunBorderColor());
        assertEquals("#FF55FF", values.gltPfGunBorderColor());
    }

    @Test
    void mergeWithKeepsLastKnownGoodValuesForMissingKeys() {
        HudClientConfigParser.Values previous = HudClientConfigParser.parse("""
                enableReadabilityTweaks = true
                forceTextShadow = false
                drawBackdrop = true
                backdropColor = "#80000000"
                currentAmmoColor = "#111111"
                gltSlotBorderEnabled = true
                gltUfGunBorderColor = "#222222"
                gltPfGunBorderColor = "#333333"
                gltUfAttachmentBorderColor = "#444444"
                gltPfAttachmentBorderColor = "#555555"
                gltSlotBorderThickness = 3
                """);
        HudClientConfigParser.Values partial = HudClientConfigParser.parse("""
                enableReadabilityTweaks = false
                gltSlotBorderEnabled = true
                gltSlotBorderThickness = 2
                """);
        assertNotNull(previous);
        assertNotNull(partial);
        HudClientConfigParser.Values merged = partial.mergeWith(previous);
        assertEquals(Boolean.FALSE, merged.enableReadabilityTweaks());
        assertEquals(Boolean.FALSE, merged.forceTextShadow());
        assertEquals(Boolean.TRUE, merged.drawBackdrop());
        assertEquals("#80000000", merged.backdropColor());
        assertEquals("#111111", merged.currentAmmoColor());
        assertEquals(Boolean.TRUE, merged.gltSlotBorderEnabled());
        assertEquals("#222222", merged.gltUfGunBorderColor());
        assertEquals("#333333", merged.gltPfGunBorderColor());
        assertEquals("#444444", merged.gltUfAttachmentBorderColor());
        assertEquals("#555555", merged.gltPfAttachmentBorderColor());
        assertEquals(Integer.valueOf(2), merged.gltSlotBorderThickness());
    }

    @Test
    void mergeWithKeepsLastValidColorWhenNewValueIsTransientlyInvalid() {
        HudClientConfigParser.Values previous = HudClientConfigParser.parse("""
                gltUfGunBorderColor = "#FF55FFFF"
                gltPfGunBorderColor = "#FFFF55FF"
                """);
        HudClientConfigParser.Values partial = HudClientConfigParser.parse("""
                gltUfGunBorderColor = "#FF
                gltPfGunBorderColor = "not-a-color"
                """);
        assertNotNull(previous);
        assertNotNull(partial);
        HudClientConfigParser.Values merged = partial.mergeWith(previous);
        assertEquals("#FF55FFFF", merged.gltUfGunBorderColor());
        assertEquals("#FFFF55FF", merged.gltPfGunBorderColor());
    }

    @Test
    void mergeWithKeepsLastValidThicknessAndBooleanWhenNewValuesAreInvalid() {
        HudClientConfigParser.Values previous = HudClientConfigParser.parse("""
                enableReadabilityTweaks = true
                gltSlotBorderThickness = 2
                """);
        HudClientConfigParser.Values partial = HudClientConfigParser.parse("""
                enableReadabilityTweaks = maybe
                gltSlotBorderThickness = 99
                """);
        assertNotNull(previous);
        assertNotNull(partial);
        HudClientConfigParser.Values merged = partial.mergeWith(previous);
        assertEquals(Boolean.TRUE, merged.enableReadabilityTweaks());
        assertEquals(Integer.valueOf(2), merged.gltSlotBorderThickness());
    }

    @Test
    void parsesAndMergesRebaseRefitDiagramDeltas() {
        HudClientConfigParser.Values previous = HudClientConfigParser.parse("""
                rebaseRefitDiagramDeltas = false
                """);
        HudClientConfigParser.Values partial = HudClientConfigParser.parse("""
                forceTextShadow = true
                """);
        assertNotNull(previous);
        assertNotNull(partial);
        assertEquals(Boolean.FALSE, previous.rebaseRefitDiagramDeltas());
        assertEquals(Boolean.FALSE, partial.mergeWith(previous).rebaseRefitDiagramDeltas());
        HudClientConfigParser.Values updated = HudClientConfigParser.parse("rebaseRefitDiagramDeltas = true");
        assertNotNull(updated);
        assertEquals(Boolean.TRUE, updated.rebaseRefitDiagramDeltas());
        assertEquals(Boolean.TRUE, updated.mergeWith(previous).rebaseRefitDiagramDeltas());
    }

    @Test
    void mergeWithNullFallbackReturnsCurrentValues() {
        HudClientConfigParser.Values values = HudClientConfigParser.parse("""
                gltSlotBorderThickness = 4
                """);
        assertNotNull(values);
        assertEquals(Integer.valueOf(4), values.mergeWith(null).gltSlotBorderThickness());
    }
}
