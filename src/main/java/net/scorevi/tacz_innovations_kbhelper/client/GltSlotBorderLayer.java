package net.scorevi.tacz_innovations_kbhelper.client;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.scorevi.tacz_innovations_kbhelper.TaczInnovationsKBHelper;

public final class GltSlotBorderLayer {

    private static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(TaczInnovationsKBHelper.MODID, "glt_slot_borders");

    private GltSlotBorderLayer() {
    }

    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, LAYER_ID, GltSlotBorderRenderer::renderHotbarBorders);
    }
}
