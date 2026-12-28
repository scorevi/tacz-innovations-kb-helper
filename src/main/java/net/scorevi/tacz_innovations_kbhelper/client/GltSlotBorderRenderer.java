package net.scorevi.tacz_innovations_kbhelper.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.scorevi.tacz_innovations_kbhelper.config.ClientConfig;
import net.scorevi.tacz_innovations_kbhelper.core.GltSlotBorderTier;
import net.scorevi.tacz_innovations_kbhelper.nbt.GltSlotBorderNbtReader;

/**
 * Draws a colored border around inventory/container/hotbar slots holding tiered loot guns or attachments.
 */
public final class GltSlotBorderRenderer {

    private GltSlotBorderRenderer() {
    }

    public static void drawContainerSlotBorders(GuiGraphics graphics, AbstractContainerScreen<?> screen) {
        try {
            if (graphics == null || screen == null) {
                return;
            }
            if (!ClientConfig.isGltSlotBorderEnabled()) {
                return;
            }
            AbstractContainerMenu menu = screen.getMenu();
            if (menu == null) {
                return;
            }
            int guiLeft = screen.getGuiLeft();
            int guiTop = screen.getGuiTop();
            for (Slot slot : menu.slots) {
                if (slot == null || !slot.isActive()) {
                    continue;
                }
                drawSlotBorderForItem(graphics, guiLeft + slot.x, guiTop + slot.y, slot.getItem());
            }
        } catch (Throwable ignored) {
        }
    }

    public static void drawSlotBorderForItem(GuiGraphics graphics, int itemX, int itemY, ItemStack stack) {
        try {
            if (graphics == null || stack == null || stack.isEmpty()) {
                return;
            }
            if (!ClientConfig.isGltSlotBorderEnabled()) {
                return;
            }
            GltSlotBorderTier tier = GltSlotBorderNbtReader.read(stack);
            if (tier == GltSlotBorderTier.NONE) {
                return;
            }
            int color = colorFor(tier);
            if ((color >>> 24) == 0) {
                return;
            }
            drawSlotBorder(graphics, itemX, itemY, color);
        } catch (Throwable ignored) {
        }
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
        int left = itemX;
        int top = itemY;
        int right = itemX + 16;
        int bottom = itemY + 16;
        graphics.fill(RenderType.guiOverlay(), left, top, right, top + 1, color);
        graphics.fill(RenderType.guiOverlay(), left, bottom - 1, right, bottom, color);
        graphics.fill(RenderType.guiOverlay(), left, top + 1, left + 1, bottom - 1, color);
        graphics.fill(RenderType.guiOverlay(), right - 1, top + 1, right, bottom - 1, color);
    }
}
