package net.scorevi.tacz_innovations_kbhelper.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.scorevi.tacz_innovations_kbhelper.client.GltSlotBorderRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenSlotBorderMixin {

    @Inject(
            method = "renderSlot(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;)V",
            at = @At("TAIL"),
            require = 0,
            expect = 1
    )
    private void taczInnovationsKbHelper$drawGltSlotBorder(GuiGraphics guiGraphics, Slot slot, CallbackInfo ci) {
        if (slot == null) {
            return;
        }
        GltSlotBorderRenderer.drawSlotBorderForItem(guiGraphics, slot.x, slot.y, slot.getItem());
    }

    @Inject(
            method = "renderFloatingItem(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At("TAIL"),
            require = 0,
            expect = 1
    )
    private void taczInnovationsKbHelper$drawGltFloatingBorder(
            GuiGraphics guiGraphics, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
        GltSlotBorderRenderer.drawSlotBorderForItem(guiGraphics, x, y, stack);
    }
}
