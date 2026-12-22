package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ConfigDisplayNamesTest {

    @Test
    void convertsCamelCaseToTitleCase() {
        assertEquals("Max Ammo Capacity Bonus", ConfigDisplayNames.prettifyKey("maxAmmoCapacityBonus"));
        assertEquals("Dragon Head XP Cost", ConfigDisplayNames.prettifyKey("dragonHeadXpCost"));
        assertEquals("Enable Immutable Stat Bonus", ConfigDisplayNames.prettifyKey("enableImmutableStatBonus"));
    }

    @Test
    void convertsSectionNames() {
        assertEquals("Unfused Guns", ConfigDisplayNames.prettifyKey("unfusedGuns"));
        assertEquals("Prefused Guns", ConfigDisplayNames.prettifyKey("prefusedGuns"));
    }

    @Test
    void handlesSeparatorsAndEdgeCases() {
        assertEquals("Bonus Percent Min", ConfigDisplayNames.prettifyKey("bonus_percent-min"));
        assertEquals("", ConfigDisplayNames.prettifyKey(""));
        assertEquals("", ConfigDisplayNames.prettifyKey(null));
        assertEquals("XP", ConfigDisplayNames.prettifyKey("xp"));
    }
}
