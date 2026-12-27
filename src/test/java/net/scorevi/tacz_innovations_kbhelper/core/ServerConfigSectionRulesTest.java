package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class ServerConfigSectionRulesTest {

    @Test
    void detectsScriptAddonSections() {
        assertTrue(ServerConfigSectionRules.isScriptAddonSection("unfusedGuns"));
        assertTrue(ServerConfigSectionRules.isScriptAddonSection("prefusedGuns"));
    }

    @Test
    void leavesCompanionSectionsAndUnknownValuesAlone() {
        assertFalse(ServerConfigSectionRules.isScriptAddonSection(null));
        assertFalse(ServerConfigSectionRules.isScriptAddonSection(""));
        assertFalse(ServerConfigSectionRules.isScriptAddonSection("enableAmmoCapacityBonus"));
        assertFalse(ServerConfigSectionRules.isScriptAddonSection("unfusedGunsExtra"));
        assertFalse(ServerConfigSectionRules.isScriptAddonSection("prefused_gun"));
    }

    @Test
    void classifiesConfigPathsByFirstSegment() {
        assertTrue(ServerConfigSectionRules.isScriptAddonPath(List.of("unfusedGuns", "enabled")));
        assertTrue(ServerConfigSectionRules.isScriptAddonPath(List.of("prefusedGuns", "maxFusionCap")));
        assertFalse(ServerConfigSectionRules.isScriptAddonPath(List.of("enableAmmoCapacityBonus")));
        assertFalse(ServerConfigSectionRules.isScriptAddonPath(List.of("maxAmmoCapacityBonus")));
        assertFalse(ServerConfigSectionRules.isScriptAddonPath(List.of()));
        assertFalse(ServerConfigSectionRules.isScriptAddonPath(null));
    }
}
