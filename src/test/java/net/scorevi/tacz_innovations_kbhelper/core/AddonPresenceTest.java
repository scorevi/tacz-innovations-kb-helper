package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AddonPresenceTest {

    @BeforeEach
    @AfterEach
    void resetPresence() {
        AddonPresence.reset();
    }

    @Test
    void startsInactive() {
        assertFalse(AddonPresence.isActive());
        assertEquals("", AddonPresence.getVersion());
    }

    @Test
    void markActiveRegistersFlagAndVersion() {
        AddonPresence.markActive("2.0.0-dev.1");
        assertTrue(AddonPresence.isActive());
        assertEquals("2.0.0-dev.1", AddonPresence.getVersion());
    }

    @Test
    void toleratesNullAndEmptyVersion() {
        AddonPresence.markActive(null);
        assertTrue(AddonPresence.isActive());
        assertEquals("", AddonPresence.getVersion());

        AddonPresence.markActive("   ");
        assertTrue(AddonPresence.isActive());
        assertEquals("", AddonPresence.getVersion());
    }

    @Test
    void trimsAndBoundsVersion() {
        AddonPresence.markActive("  v1.2.3  ");
        assertEquals("v1.2.3", AddonPresence.getVersion());

        String overlong = "x".repeat(100);
        AddonPresence.markActive(overlong);
        assertEquals(64, AddonPresence.getVersion().length());
    }
}
