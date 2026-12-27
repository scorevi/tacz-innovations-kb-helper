package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ServerConfigFileReaderTest {

    @Test
    void parsesSectionsScalarsAndComments() {
        String toml = """
                # top comment
                enableAmmoCapacityBonus = true
                maxAmmoCapacityBonus = 100
                maxMagazineCapacityBonusPercent = 1.0

                [unfusedGuns]
                \tenabled = true
                \tmarkerPrefix = "UFX-"
                \tnameSuffix = "UFX"
                \tbonusPercentMin = 0.02
                \tbonusPercentMax = 0.05

                [prefusedGuns]
                \tenabled = false
                \tchance = 0.015
                \tmarkerPrefix = "PF-"
                \tmaxFusionCap = 7
                """;
        ServerConfigFileReader.Snapshot snapshot = ServerConfigFileReader.parse(toml);
        assertTrue(snapshot.getBoolean("", "enableAmmoCapacityBonus", false));
        assertEquals(100, snapshot.getInt("", "maxAmmoCapacityBonus", 0));
        assertEquals(1.0, snapshot.getDouble("", "maxMagazineCapacityBonusPercent", 0.0));
        assertTrue(snapshot.getBoolean("unfusedGuns", "enabled", false));
        assertEquals("UFX-", snapshot.getString("unfusedGuns", "markerPrefix", "UF-"));
        assertEquals("UFX", snapshot.getString("unfusedGuns", "nameSuffix", "UF"));
        assertEquals(0.02, snapshot.getDouble("unfusedGuns", "bonusPercentMin", 0.0));
        assertFalse(snapshot.getBoolean("prefusedGuns", "enabled", true));
        assertEquals(7, snapshot.getInt("prefusedGuns", "maxFusionCap", 3));
    }

    @Test
    void handlesInlineCommentsQuotesEscapesAndCrlf() {
        String toml = "root = \"value # not comment\" # comment\r\n"
                + "[unfusedGuns]\r\n"
                + "markerPrefix = \"UF\\\"X-\" # inline\r\n"
                + "nameSuffix = 'Mk II'\r\n";
        ServerConfigFileReader.Snapshot snapshot = ServerConfigFileReader.parse(toml);
        assertEquals("value # not comment", snapshot.getString("", "root", ""));
        assertEquals("UF\"X-", snapshot.getString("unfusedGuns", "markerPrefix", "UF-"));
        assertEquals("Mk II", snapshot.getString("unfusedGuns", "nameSuffix", "UF"));
    }

    @Test
    void invalidOrMissingValuesFallBack() {
        ServerConfigFileReader.Snapshot snapshot = ServerConfigFileReader.parse("""
                [unfusedGuns]
                markerPrefix = 123
                bonusPercentMin = not-a-number
                enabled = maybe
                """);
        assertEquals(7, snapshot.getInt("unfusedGuns", "missing", 7));
        assertEquals("UF-", snapshot.getString("unfusedGuns", "markerPrefix", "UF-"));
        assertEquals(0.5, snapshot.getDouble("unfusedGuns", "bonusPercentMin", 0.5));
        assertTrue(snapshot.getBoolean("unfusedGuns", "enabled", true));
        assertEquals(3.0, snapshot.getDouble("", "missing", 3.0));
    }

    @Test
    void nullInputProducesEmptySnapshot() {
        ServerConfigFileReader.Snapshot snapshot = ServerConfigFileReader.parse(null);
        assertFalse(snapshot.getBoolean("unfusedGuns", "enabled", false));
        assertEquals("UF-", snapshot.getString("unfusedGuns", "markerPrefix", "UF-"));
    }
}
