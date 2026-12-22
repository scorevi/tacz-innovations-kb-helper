package net.scorevi.tacz_innovations_kbhelper.client.screen;

import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class ClientConfigScreenRegistrar {

    private ClientConfigScreenRegistrar() {
    }

    public static void register(ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class,
                (IConfigScreenFactory) (container, parent) -> new KbConfigHomeScreen(parent));
    }
}
