package net.scorevi.tacz_innovations_kbhelper.mixin.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.scorevi.tacz_innovations_kbhelper.client.GltSlotBorderRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiSlotBorderMixin {

    @Inject(
            method = "renderSlot(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
            at = @At("TAIL"),
            require = 0,
            expect = 1
    )
    private void taczInnovationsKbHelper$drawGltHotbarSlotBorder(
            GuiGraphics guiGraphics, int x, int y, DeltaTracker deltaTracker,
            Player player, ItemStack stack, int seed, CallbackInfo ci) {
        GltSlotBorderRenderer.drawSlotBorderForItem(guiGraphics, x, y, stack);
    }
}
