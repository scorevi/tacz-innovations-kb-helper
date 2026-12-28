package net.scorevi.tacz_innovations_kbhelper;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.scorevi.tacz_innovations_kbhelper.client.GltSlotBorderLayer;
import net.scorevi.tacz_innovations_kbhelper.client.screen.ClientConfigScreenRegistrar;
import net.scorevi.tacz_innovations_kbhelper.config.ClientConfig;
import net.scorevi.tacz_innovations_kbhelper.config.Config;
import net.scorevi.tacz_innovations_kbhelper.core.CompanionContract;
import net.scorevi.tacz_innovations_kbhelper.util.AttachmentDataUtilsTargetCheck;
import net.scorevi.tacz_innovations_kbhelper.util.HudOverlayTargetCheck;
import net.scorevi.tacz_innovations_kbhelper.util.ImmutableStatTargetCheck;
import net.scorevi.tacz_innovations_kbhelper.util.ReloadSafetyTargetCheck;
import net.scorevi.tacz_innovations_kbhelper.util.StaleHolderTargetCheck;
import net.scorevi.tacz_innovations_kbhelper.util.WildcardTargetCheck;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(TaczInnovationsKBHelper.MODID)
public class TaczInnovationsKBHelper {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "tacz_innovations_kbhelper";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    public TaczInnovationsKBHelper(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        if (FMLEnvironment.dist.isClient()) {
            ClientConfigScreenRegistrar.register(modContainer);
            modContainer.getEventBus().addListener(RegisterGuiLayersEvent.class, GltSlotBorderLayer::registerGuiLayers);
        }
        modContainer.getEventBus().addListener(FMLCommonSetupEvent.class, this::onCommonSetup);
        LOGGER.info("TaCZ Innovations KB Helper initializing (contract API v{})", CompanionContract.getApiVersion());
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            AttachmentDataUtilsTargetCheck.verifyTarget(LOGGER);
            ReloadSafetyTargetCheck.verifyTarget(LOGGER);
            StaleHolderTargetCheck.verifyTargets(LOGGER);
            ImmutableStatTargetCheck.verifyTargets(LOGGER);
            HudOverlayTargetCheck.verifyTarget(LOGGER);
            WildcardTargetCheck.verifyTargets(LOGGER);
        });
    }
}
