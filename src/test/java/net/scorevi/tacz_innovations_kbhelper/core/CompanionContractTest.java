package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CompanionContractTest {

    @Test
    void exposesPositiveApiVersion() {
        assertTrue(CompanionContract.getApiVersion() >= 1);
        assertEquals(CompanionContract.API_VERSION, CompanionContract.getApiVersion());
    }

    @Test
    void compatibilityCheckMatchesExactApiVersion() {
        assertTrue(CompanionContract.isCompatible(CompanionContract.API_VERSION));
        assertFalse(CompanionContract.isCompatible(CompanionContract.API_VERSION + 1));
        assertFalse(CompanionContract.isCompatible(CompanionContract.API_VERSION - 1));
    }
}
