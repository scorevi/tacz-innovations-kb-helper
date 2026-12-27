package net.scorevi.tacz_innovations_kbhelper.event;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.scorevi.tacz_innovations_kbhelper.TaczInnovationsKBHelper;
import net.scorevi.tacz_innovations_kbhelper.core.AddonPresence;
import net.scorevi.tacz_innovations_kbhelper.core.AnvilHintStore;
import net.scorevi.tacz_innovations_kbhelper.wildcard.WildcardContainerInjector;

@EventBusSubscriber(modid = TaczInnovationsKBHelper.MODID)
public final class CompanionLifecycleEvents {

    private CompanionLifecycleEvents() {
    }

    @SubscribeEvent
    private static void onServerStopped(ServerStoppedEvent event) {
        AddonPresence.reset();
        AnvilHintStore.clearAll();
        WildcardContainerInjector.resetServerState();
    }
}
