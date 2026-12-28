package net.scorevi.tacz_innovations_kbhelper.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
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
 * Draws a colored border around inventory/container/hotbar slots holding tiered loot guns or attachments.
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
                if (slot == null || !slot.isActive()) {
                    continue;
                }
                drawSlotBorderForItem(graphics, slot.x, slot.y, slot.getItem());
            }
        } catch (Throwable ignored) {
        }
    }

    public static void renderHotbarBorders(GuiGraphics graphics, DeltaTracker deltaTracker) {
        try {
            if (graphics == null || !ClientConfig.isGltSlotBorderEnabled()) {
                return;
            }
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft == null || minecraft.options == null || minecraft.options.hideGui || minecraft.gameMode == null) {
                return;
            }
            Entity cameraEntity = minecraft.getCameraEntity();
            if (!(cameraEntity instanceof Player player) || player.isSpectator()) {
                return;
            }
            graphics.flush();
            int centerX = graphics.guiWidth() / 2;
            int itemY = graphics.guiHeight() - 16 - 3;
            for (int i = 0; i < 9; i++) {
                int itemX = centerX - 90 + i * 20 + 2;
                drawSlotBorderForItem(graphics, itemX, itemY, player.getInventory().items.get(i));
            }
            ItemStack offhand = player.getOffhandItem();
            if (offhand != null && !offhand.isEmpty()) {
                int offhandX = player.getMainArm().getOpposite() == HumanoidArm.LEFT
                        ? centerX - 91 - 26
                        : centerX + 91 + 10;
                drawSlotBorderForItem(graphics, offhandX, itemY, offhand);
            }
            graphics.flush();
        } catch (Throwable ignored) {
        }
    }

    private static void drawSlotBorderForItem(GuiGraphics graphics, int itemX, int itemY, ItemStack stack) {
        try {
            if (graphics == null || stack == null || stack.isEmpty()) {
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
