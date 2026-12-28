package net.scorevi.tacz_innovations_kbhelper.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.scorevi.tacz_innovations_kbhelper.client.GltSlotBorderRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenSlotBorderMixin {

    @Inject(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At("TAIL"),
            require = 0,
            expect = 1
    )
    private void taczInnovationsKbHelper$drawGltSlotBorders(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        GltSlotBorderRenderer.drawContainerSlotBorders(guiGraphics, (AbstractContainerScreen<?>) (Object) this);
    }
}
