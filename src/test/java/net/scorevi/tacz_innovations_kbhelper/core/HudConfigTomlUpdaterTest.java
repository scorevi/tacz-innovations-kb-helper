package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HudConfigTomlUpdaterTest {

    @Test
    void replacesExistingTopLevelKeyAndPreservesOtherLines() {
        String input = """
                # header
                enableReadabilityTweaks = false
                currentAmmoColor = "#FFFFFF"
                """;
        String updated = HudConfigTomlUpdater.setTopLevelValue(input, "currentAmmoColor", "\"#112233\"");
        assertTrue(updated.contains("enableReadabilityTweaks = false"));
        assertTrue(updated.contains("currentAmmoColor = \"#112233\""));
        assertTrue(updated.contains("# header"));
        assertFalse(updated.contains("#FFFFFF"));
    }

    @Test
    void insertsMissingKeyBeforeFirstSection() {
        String input = """
                enableReadabilityTweaks = false
                [hud]
                currentAmmoColor = "#FFFFFF"
                """;
        String updated = HudConfigTomlUpdater.setTopLevelValue(input, "lowAmmoColor", "\"#FF5555\"");
        int lowIndex = updated.indexOf("lowAmmoColor = \"#FF5555\"");
        int sectionIndex = updated.indexOf("[hud]");
        assertTrue(lowIndex > 0);
        assertTrue(sectionIndex > lowIndex);
        assertTrue(updated.contains("enableReadabilityTweaks = false"));
        assertTrue(updated.contains("currentAmmoColor = \"#FFFFFF\""));
    }

    @Test
    void doesNotMatchKeyInsideSection() {
        String input = """
                [hud]
                currentAmmoColor = "#111111"
                """;
        String updated = HudConfigTomlUpdater.setTopLevelValue(input, "currentAmmoColor", "\"#222222\"");
        int topIndex = updated.indexOf("currentAmmoColor = \"#222222\"");
        int sectionIndex = updated.indexOf("[hud]");
        assertTrue(topIndex >= 0);
        assertTrue(topIndex < sectionIndex);
        assertTrue(updated.contains("currentAmmoColor = \"#111111\""));
    }

    @Test
    void handlesCrlfAndAppendsToEmptyOrMissingFile() {
        String updated = HudConfigTomlUpdater.setTopLevelValue(
                "enableReadabilityTweaks = true\r\nforceTextShadow = false\r\n",
                "drawBackdrop", "false");
        assertEquals("enableReadabilityTweaks = true\nforceTextShadow = false\ndrawBackdrop = false\n", updated);

        String fromNull = HudConfigTomlUpdater.setTopLevelValue(null, "drawBackdrop", "true");
        assertEquals("drawBackdrop = true\n", fromNull);

        String fromEmpty = HudConfigTomlUpdater.setTopLevelValue("", "drawBackdrop", "true");
        assertEquals("drawBackdrop = true\n", fromEmpty);
    }

    @Test
    void ignoresCommentedOutKeyLines() {
        String input = """
                # currentAmmoColor = "#000000"
                currentAmmoColor = "#FFFFFF"
                """;
        String updated = HudConfigTomlUpdater.setTopLevelValue(input, "currentAmmoColor", "\"#ABCDEF\"");
        assertTrue(updated.startsWith("# currentAmmoColor = \"#000000\""));
        assertTrue(updated.contains("currentAmmoColor = \"#ABCDEF\""));
    }

    @Test
    void recognizesSectionHeadersWithTrailingComments() {
        String input = """
                enableReadabilityTweaks = false
                [hud] # section note
                enableReadabilityTweaks = true
                """;
        String updated = HudConfigTomlUpdater.setTopLevelValue(input, "enableReadabilityTweaks", "true");
        assertEquals("""
                enableReadabilityTweaks = true
                [hud] # section note
                enableReadabilityTweaks = true
                """, updated);
    }

    @Test
    void updatesLastDuplicateTopLevelKeyToMatchParser() {
        String input = """
                enableReadabilityTweaks = false
                enableReadabilityTweaks = true
                """;
        String updated = HudConfigTomlUpdater.setTopLevelValue(input, "enableReadabilityTweaks", "false");
        assertEquals("""
                enableReadabilityTweaks = false
                enableReadabilityTweaks = false
                """, updated);
    }

    @Test
    void ignoresCommentedKeyLinesAndKeysInsideSections() {
        String input = """
                # gltSlotBorderEnabled = true
                [other]
                gltSlotBorderEnabled = true
                """;
        String updated = HudConfigTomlUpdater.setTopLevelValue(input, "gltSlotBorderEnabled", "true");
        assertEquals("""
                # gltSlotBorderEnabled = true
                gltSlotBorderEnabled = true
                [other]
                gltSlotBorderEnabled = true
                """, updated);
    }
}
