package net.scorevi.tacz_innovations_kbhelper.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class AnvilHintStoreTest {

    @Test
    void setAndGetHintForMatchingContainer() {
        UUID player = UUID.randomUUID();
        String uuid = player.toString();

        AnvilHintStore.setHint(uuid, 7, "native_part_use_refit", "");

        AnvilHintStore.Hint hint = AnvilHintStore.getHint(player, 7);
        assertNotNull(hint);
        assertEquals(7, hint.containerId());
        assertEquals("native_part_use_refit", hint.reasonKey());
        assertEquals("", hint.detail());
        AnvilHintStore.clearPlayer(player);
    }

    @Test
    void staleContainerIdDoesNotReturnHint() {
        UUID player = UUID.randomUUID();
        String uuid = player.toString();

        AnvilHintStore.setHint(uuid, 7, "donor_locked", "");

        assertNull(AnvilHintStore.getHint(player, 8));
        assertNotNull(AnvilHintStore.getHint(player, 7));
        AnvilHintStore.clearPlayer(player);
    }

    @Test
    void setHintReplacesPreviousHint() {
        UUID player = UUID.randomUUID();
        String uuid = player.toString();

        AnvilHintStore.setHint(uuid, 7, "donor_locked", "old");
        AnvilHintStore.setHint(uuid, 8, "gun_cap_reached", "new");

        AnvilHintStore.Hint hint = AnvilHintStore.getHint(player, 8);
        assertNotNull(hint);
        assertEquals("gun_cap_reached", hint.reasonKey());
        assertEquals("new", hint.detail());
        assertNull(AnvilHintStore.getHint(player, 7));
        AnvilHintStore.clearPlayer(player);
    }

    @Test
    void malformedOrNullUuidIsSilentNoOp() {
        assertDoesNotThrow(() -> AnvilHintStore.setHint(null, 1, "donor_locked", ""));
        assertDoesNotThrow(() -> AnvilHintStore.setHint("", 1, "donor_locked", ""));
        assertDoesNotThrow(() -> AnvilHintStore.setHint("not-a-uuid", 1, "donor_locked", ""));
        assertDoesNotThrow(() -> AnvilHintStore.clearHint("not-a-uuid", 1));
        assertNull(AnvilHintStore.getHint((UUID) null, 1));
    }

    @Test
    void nullOrBlankReasonKeyIsIgnored() {
        UUID player = UUID.randomUUID();
        String uuid = player.toString();

        AnvilHintStore.setHint(uuid, 1, null, "detail");
        AnvilHintStore.setHint(uuid, 1, "", "detail");
        AnvilHintStore.setHint(uuid, 1, "   ", "detail");

        assertNull(AnvilHintStore.getHint(player, 1));
        AnvilHintStore.clearPlayer(player);
    }

    @Test
    void reasonKeyAndDetailAreTrimmedAndCapped() {
        UUID player = UUID.randomUUID();
        String uuid = player.toString();
        String longReason = "  " + "r".repeat(100) + "  ";
        String longDetail = "  " + "d".repeat(300) + "  ";

        AnvilHintStore.setHint(uuid, 1, longReason, longDetail);

        AnvilHintStore.Hint hint = AnvilHintStore.getHint(player, 1);
        assertNotNull(hint);
        assertEquals(64, hint.reasonKey().length());
        assertEquals("r".repeat(64), hint.reasonKey());
        assertEquals(128, hint.detail().length());
        assertEquals("d".repeat(128), hint.detail());
        AnvilHintStore.clearPlayer(player);
    }

    @Test
    void nullDetailBecomesEmptyString() {
        UUID player = UUID.randomUUID();
        String uuid = player.toString();

        AnvilHintStore.setHint(uuid, 1, "donor_no_gain", null);

        AnvilHintStore.Hint hint = AnvilHintStore.getHint(player, 1);
        assertNotNull(hint);
        assertEquals("", hint.detail());
        AnvilHintStore.clearPlayer(player);
    }

    @Test
    void clearHintOnlyRemovesMatchingContainer() {
        UUID player = UUID.randomUUID();
        String uuid = player.toString();

        AnvilHintStore.setHint(uuid, 5, "donor_locked", "");
        AnvilHintStore.clearHint(uuid, 6);
        assertNotNull(AnvilHintStore.getHint(player, 5));

        AnvilHintStore.clearHint(uuid, 5);
        assertNull(AnvilHintStore.getHint(player, 5));
        AnvilHintStore.clearPlayer(player);
    }

    @Test
    void clearPlayerRemovesHintRegardlessOfContainer() {
        UUID player = UUID.randomUUID();
        String uuid = player.toString();

        AnvilHintStore.setHint(uuid, 5, "donor_locked", "");
        AnvilHintStore.clearPlayer(player);

        assertNull(AnvilHintStore.getHint(player, 5));
    }

    @Test
    void clearPlayerNullIsSafe() {
        assertDoesNotThrow(() -> AnvilHintStore.clearPlayer(null));
    }

    @Test
    void clearAllRemovesEveryPlayerHint() {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        AnvilHintStore.setHint(first.toString(), 1, "donor_locked", "");
        AnvilHintStore.setHint(second.toString(), 2, "gun_cap_reached", "");

        AnvilHintStore.clearAll();

        assertNull(AnvilHintStore.getHint(first, 1));
        assertNull(AnvilHintStore.getHint(second, 2));
    }
}
