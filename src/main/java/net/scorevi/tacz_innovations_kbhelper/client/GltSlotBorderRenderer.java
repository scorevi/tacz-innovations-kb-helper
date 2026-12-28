package net.scorevi.tacz_innovations_kbhelper.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.scorevi.tacz_innovations_kbhelper.TaczInnovationsKBHelper;
import net.scorevi.tacz_innovations_kbhelper.config.ClientConfig;
import net.scorevi.tacz_innovations_kbhelper.core.GltSlotBorderTier;
import net.scorevi.tacz_innovations_kbhelper.nbt.GltSlotBorderNbtReader;

/**
 * Draws a colored border around inventory/container slots holding tiered loot guns or attachments.
 */
@EventBusSubscriber(modid = TaczInnovationsKBHelper.MODID, value = Dist.CLIENT)
public final class GltSlotBorderRenderer {

    private GltSlotBorderRenderer() {
    }

    @SubscribeEvent
    private static void onRenderForeground(ContainerScreenEvent.Render.Foreground event) {
        try {
            if (!ClientConfig.isGltSlotBorderEnabled()) {
                return;
            }
            AbstractContainerScreen<?> screen = event.getContainerScreen();
            if (screen == null) {
                return;
            }
            GuiGraphics graphics = event.getGuiGraphics();
            if (graphics == null) {
                return;
            }
            AbstractContainerMenu menu = screen.getMenu();
            if (menu == null) {
                return;
            }
            for (Slot slot : menu.slots) {
                if (!slot.isActive()) {
                    continue;
                }
                ItemStack stack = slot.getItem();
                if (stack == null || stack.isEmpty()) {
                    continue;
                }
                drawSlotBorderForStack(graphics, slot.x, slot.y, stack);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void drawHotbarSlotBorder(GuiGraphics graphics, int itemX, int itemY, ItemStack stack) {
        try {
            if (graphics == null || stack == null || stack.isEmpty()) {
                return;
            }
            if (!ClientConfig.isGltSlotBorderEnabled()) {
                return;
            }
            drawSlotBorderForStack(graphics, itemX, itemY, stack);
        } catch (Throwable ignored) {
        }
    }

    private static void drawSlotBorderForStack(GuiGraphics graphics, int itemX, int itemY, ItemStack stack) {
        GltSlotBorderTier tier = GltSlotBorderNbtReader.read(stack);
        if (tier == GltSlotBorderTier.NONE) {
            return;
        }
        int color = colorFor(tier);
        if ((color >>> 24) == 0) {
            return;
        }
        drawSlotBorder(graphics, itemX, itemY, color);
    }

    private static int colorFor(GltSlotBorderTier tier) {
        return switch (tier) {
            case UF_GUN -> ClientConfig.getGltUfGunBorderColor();
            case PF_GUN -> ClientConfig.getGltPfGunBorderColor();
            case UF_ATTACHMENT -> ClientConfig.getGltUfAttachmentBorderColor();
            case PF_ATTACHMENT -> ClientConfig.getGltPfAttachmentBorderColor();
            default -> 0;
        };
    }

    private static void drawSlotBorder(GuiGraphics graphics, int itemX, int itemY, int color) {
        int left = itemX - 1;
        int top = itemY - 1;
        int right = itemX + 17;
        int bottom = itemY + 17;
        graphics.fill(left, top, right, top + 1, color);
        graphics.fill(left, bottom - 1, right, bottom, color);
        graphics.fill(left, top + 1, left + 1, bottom - 1, color);
        graphics.fill(right - 1, top + 1, right, bottom - 1, color);
    }
}
