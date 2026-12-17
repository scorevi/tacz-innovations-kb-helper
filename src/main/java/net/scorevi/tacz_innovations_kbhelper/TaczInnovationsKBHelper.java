package net.scorevi.tacz_innovations_kbhelper;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(TaczInnovationsKBHelper.MODID)
public class TaczInnovationsKBHelper {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "tacz_innovations_kbhelper";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public TaczInnovationsKBHelper(IEventBus modEventBus) {
        LOGGER.info("TaCZ Innovations KB Helper initializing");
    }
}
