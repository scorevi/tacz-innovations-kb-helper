package net.scorevi.tacz_innovations_kbhelper.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class ServerConfigValidationTest {

    @Test
    void detectsMarkerPrefixPath() {
        assertTrue(ServerConfigValidation.isMarkerPrefixPath(List.of("unfusedGuns", "markerPrefix")));
        assertFalse(ServerConfigValidation.isMarkerPrefixPath(List.of("unfusedGuns", "enabled")));
        assertFalse(ServerConfigValidation.isMarkerPrefixPath(List.of()));
        assertFalse(ServerConfigValidation.isMarkerPrefixPath(null));
    }

    @Test
    void givesMarkerPrefixConstraintHint() {
        assertEquals("1-16 characters, no spaces",
                ServerConfigValidation.labelConstraintHint(List.of("prefusedGuns", "markerPrefix")));
        assertEquals("", ServerConfigValidation.labelConstraintHint(List.of("unfusedGuns", "enabled")));
    }

    @Test
    void givesFractionHintsOnlyForFractionOptions() {
        assertEquals("(fraction: 0.35 = 35%)",
                ServerConfigValidation.valueHintSuffix(List.of("maxMagazineCapacityBonusPercent")));
        assertEquals("(fraction: 0.35 = 35%)",
                ServerConfigValidation.valueHintSuffix(List.of("maxReloadTimeReduction")));
        assertEquals("(fraction: 0.35 = 35%)",
                ServerConfigValidation.valueHintSuffix(List.of("prefusedGuns", "chance")));
        assertEquals("(fraction: 0.35 = 35%)",
                ServerConfigValidation.valueHintSuffix(List.of("unfusedGuns", "bonusPercentMin")));
        assertEquals("", ServerConfigValidation.valueHintSuffix(List.of("maxAmmoCapacityBonus")));
        assertEquals("", ServerConfigValidation.valueHintSuffix(List.of()));
        assertEquals("", ServerConfigValidation.valueHintSuffix(null));
    }
}
