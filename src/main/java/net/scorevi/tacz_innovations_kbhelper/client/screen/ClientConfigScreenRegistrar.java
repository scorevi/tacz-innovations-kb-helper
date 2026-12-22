package net.scorevi.tacz_innovations_kbhelper.client.screen;

import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.slf4j.Logger;

public final class ClientConfigScreenRegistrar {

    private static final Logger LOGGER = LogUtils.getLogger();

    private ClientConfigScreenRegistrar() {
    }

    public static void register(ModContainer modContainer) {
        try {
            if (modContainer == null) {
                return;
            }
            if (modContainer.getCustomExtension(IConfigScreenFactory.class).isPresent()) {
                LOGGER.info("Skipping KB Helper custom config screen: another IConfigScreenFactory is already registered for this mod.");
                return;
            }
            modContainer.registerExtensionPoint(IConfigScreenFactory.class,
                    (IConfigScreenFactory) (container, parent) -> createScreen(parent));
        } catch (Throwable t) {
            LOGGER.warn("Could not register KB Helper custom config screen; config UI mods will use their generic config screens.", t);
        }
    }

    private static Screen createScreen(Screen parent) {
        try {
            return new KbConfigHomeScreen(parent);
        } catch (Throwable t) {
            LOGGER.warn("Failed to open KB Helper custom config screen; returning to the previous screen.", t);
            return parent;
        }
    }
}
