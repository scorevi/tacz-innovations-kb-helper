package net.scorevi.tacz_innovations_kbhelper.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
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
import net.scorevi.tacz_innovations_kbhelper.core.GltSlotBorderPalette;
import net.scorevi.tacz_innovations_kbhelper.core.GltSlotBorderStyle;
import net.scorevi.tacz_innovations_kbhelper.core.GltSlotBorderTier;
import net.scorevi.tacz_innovations_kbhelper.nbt.GltSlotBorderNbtReader;
import org.slf4j.Logger;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Draws a colored border around inventory/container/hotbar slots holding tiered loot guns or attachments.
 */
@EventBusSubscriber(modid = TaczInnovationsKBHelper.MODID, value = Dist.CLIENT)
public final class GltSlotBorderRenderer {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final AtomicBoolean RENDER_FAILURE_WARNED = new AtomicBoolean();
    private static final int SLOT_SIZE = 16;
    private static final BorderBatch BATCH = new BorderBatch();

    private GltSlotBorderRenderer() {
    }

    @SubscribeEvent
    private static void onRenderForeground(ContainerScreenEvent.Render.Foreground event) {
        try {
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
            GltSlotBorderPalette palette = capturePaletteIfEnabled();
            if (palette == null) {
                return;
            }
            int guiLeft = screen.getGuiLeft();
            int guiTop = screen.getGuiTop();
            int viewportMinX = -guiLeft;
            int viewportMinY = -guiTop;
            int viewportMaxX = screen.width - guiLeft;
            int viewportMaxY = screen.height - guiTop;
            BATCH.clear();
            try {
                for (Slot slot : menu.slots) {
                    if (slot == null || !slot.isActive()) {
                        continue;
                    }
                    int itemX = slot.x;
                    int itemY = slot.y;
                    if (itemX + SLOT_SIZE <= viewportMinX || itemX >= viewportMaxX
                            || itemY + SLOT_SIZE <= viewportMinY || itemY >= viewportMaxY) {
                        continue;
                    }
                    collectBorderForItem(itemX, itemY, slot.getItem(), palette);
                }
                drawBatch(graphics, ClientConfig.getGltSlotBorderThickness());
            } finally {
                BATCH.clear();
            }
        } catch (Throwable error) {
            warnRenderFailureOnce("container foreground", error);
        }
    }

    public static void renderHotbarBorders(GuiGraphics graphics, DeltaTracker deltaTracker) {
        try {
            if (graphics == null) {
                return;
            }
            GltSlotBorderPalette palette = capturePaletteIfEnabled();
            if (palette == null) {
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
            if (player.getInventory().items.size() < 9) {
                return;
            }
            BATCH.clear();
            try {
                int centerX = graphics.guiWidth() / 2;
                int itemY = graphics.guiHeight() - SLOT_SIZE - 3;
                for (int i = 0; i < 9; i++) {
                    int itemX = centerX - 90 + i * 20 + 2;
                    collectBorderForItem(itemX, itemY, player.getInventory().items.get(i), palette);
                }
                ItemStack offhand = player.getOffhandItem();
                if (offhand != null && !offhand.isEmpty()) {
                    int offhandX = player.getMainArm().getOpposite() == HumanoidArm.LEFT
                            ? centerX - 91 - 26
                            : centerX + 91 + 10;
                    collectBorderForItem(offhandX, itemY, offhand, palette);
                }
                drawBatch(graphics, ClientConfig.getGltSlotBorderThickness());
            } finally {
                BATCH.clear();
            }
        } catch (Throwable error) {
            warnRenderFailureOnce("hotbar layer", error);
        }
    }

    private static GltSlotBorderPalette capturePaletteIfEnabled() {
        if (!ClientConfig.isGltSlotBorderEnabled()) {
            return null;
        }
        GltSlotBorderPalette palette = new GltSlotBorderPalette(
                ClientConfig.getGltUfGunBorderColor(),
                ClientConfig.getGltPfGunBorderColor(),
                ClientConfig.getGltUfAttachmentBorderColor(),
                ClientConfig.getGltPfAttachmentBorderColor());
        return palette.hasVisibleColor() ? palette : null;
    }

    private static void collectBorderForItem(int itemX, int itemY, ItemStack stack, GltSlotBorderPalette palette) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        GltSlotBorderTier tier = GltSlotBorderNbtReader.read(stack);
        int color = palette.colorFor(tier);
        if ((color >>> 24) == 0) {
            return;
        }
        BATCH.add(itemX, itemY, color);
    }

    @SuppressWarnings("deprecation")
    private static void drawBatch(GuiGraphics graphics, int thickness) {
        if (BATCH.isEmpty()) {
            return;
        }
        int clampedThickness = GltSlotBorderStyle.clampThickness(thickness);
        graphics.flush();
        float[] previousShaderColor = RenderSystem.getShaderColor();
        float red = previousShaderColor[0];
        float green = previousShaderColor[1];
        float blue = previousShaderColor[2];
        float alpha = previousShaderColor[3];
        try {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            graphics.drawManaged(() -> {
                try {
                    BATCH.draw(graphics, clampedThickness);
                } catch (Throwable error) {
                    warnRenderFailureOnce("draw batch", error);
                }
            });
        } finally {
            RenderSystem.setShaderColor(red, green, blue, alpha);
        }
    }

    private static void warnRenderFailureOnce(String context, Throwable error) {
        if (RENDER_FAILURE_WARNED.compareAndSet(false, true)) {
            LOGGER.warn("KB Helper slot border rendering failed ({}); borders may be hidden for affected frames.",
                    context, error);
        }
    }

    private static final class BorderBatch {
        private int[] xs = new int[64];
        private int[] ys = new int[64];
        private int[] colors = new int[64];
        private int count;

        boolean isEmpty() {
            return count == 0;
        }

        void clear() {
            count = 0;
        }

        void add(int x, int y, int color) {
            if (count == xs.length) {
                int newCapacity = xs.length * 2;
                xs = Arrays.copyOf(xs, newCapacity);
                ys = Arrays.copyOf(ys, newCapacity);
                colors = Arrays.copyOf(colors, newCapacity);
            }
            xs[count] = x;
            ys[count] = y;
            colors[count] = color;
            count++;
        }

        void draw(GuiGraphics graphics, int thickness) {
            for (int i = 0; i < count; i++) {
                drawBorder(graphics, xs[i], ys[i], colors[i], thickness);
            }
        }

        private static void drawBorder(GuiGraphics graphics, int itemX, int itemY, int color, int thickness) {
            int left = itemX;
            int top = itemY;
            int right = itemX + SLOT_SIZE;
            int bottom = itemY + SLOT_SIZE;
            graphics.fill(RenderType.guiOverlay(), left, top, right, top + thickness, color);
            graphics.fill(RenderType.guiOverlay(), left, bottom - thickness, right, bottom, color);
            graphics.fill(RenderType.guiOverlay(), left, top + thickness, left + thickness, bottom - thickness, color);
            graphics.fill(RenderType.guiOverlay(), right - thickness, top + thickness, right, bottom - thickness, color);
        }
    }
}
