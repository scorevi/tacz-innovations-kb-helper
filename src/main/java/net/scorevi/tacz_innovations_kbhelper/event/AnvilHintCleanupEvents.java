package net.scorevi.tacz_innovations_kbhelper.event;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.scorevi.tacz_innovations_kbhelper.TaczInnovationsKBHelper;
import net.scorevi.tacz_innovations_kbhelper.core.AnvilHintStore;

@EventBusSubscriber(modid = TaczInnovationsKBHelper.MODID)
public final class AnvilHintCleanupEvents {

    private AnvilHintCleanupEvents() {
    }

    @SubscribeEvent
    private static void onContainerOpen(PlayerContainerEvent.Open event) {
        clearHintFor(event.getEntity());
    }

    @SubscribeEvent
    private static void onContainerClose(PlayerContainerEvent.Close event) {
        clearHintFor(event.getEntity());
    }

    @SubscribeEvent
    private static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        clearHintFor(event.getEntity());
    }

    private static void clearHintFor(Player player) {
        if (player == null) {
            return;
        }
        AnvilHintStore.clearPlayer(player.getUUID());
    }
}
