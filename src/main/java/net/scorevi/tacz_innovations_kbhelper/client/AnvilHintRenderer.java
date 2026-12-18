package net.scorevi.tacz_innovations_kbhelper.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AnvilMenu;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.scorevi.tacz_innovations_kbhelper.TaczInnovationsKBHelper;
import net.scorevi.tacz_innovations_kbhelper.core.AnvilHintStore;

@EventBusSubscriber(modid = TaczInnovationsKBHelper.MODID, value = Dist.CLIENT)
public final class AnvilHintRenderer {

    private static final String TRANSLATION_PREFIX = "kbhelper.anvil_hint.";
    private static final int BACKDROP_COLOR = 0xA0000000;
    private static final int TEXT_COLOR = 0xFFFF5555;

    private AnvilHintRenderer() {
    }

    @SubscribeEvent
    private static void onRenderForeground(ContainerScreenEvent.Render.Foreground event) {
        try {
            if (!(event.getContainerScreen() instanceof AnvilScreen screen)) {
                return;
            }
            if (!(screen.getMenu() instanceof AnvilMenu menu)) {
                return;
            }
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer player = minecraft.player;
            if (player == null) {
                return;
            }
            AnvilHintStore.Hint hint = AnvilHintStore.getHint(player.getUUID(), menu.containerId);
            if (hint == null) {
                return;
            }
            if (!menu.getSlot(AnvilMenu.INPUT_SLOT).hasItem()
                    || !menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).hasItem()
                    || menu.getSlot(AnvilMenu.RESULT_SLOT).hasItem()) {
                return;
            }
            Font font = minecraft.font;
            Component text = resolveText(hint);
            GuiGraphics graphics = event.getGuiGraphics();
            int textWidth = font.width(text);
            int x = (screen.getXSize() - textWidth) / 2;
            int y = Math.max(2 - screen.getGuiTop(), -12);
            graphics.fill(x - 3, y - 2, x + textWidth + 3, y + 10, BACKDROP_COLOR);
            graphics.drawString(font, text, x, y, TEXT_COLOR, true);
        } catch (Throwable ignored) {
        }
    }

    private static Component resolveText(AnvilHintStore.Hint hint) {
        Component base = Component.translatable(TRANSLATION_PREFIX + hint.reasonKey());
        if (hint.detail().isEmpty()) {
            return base;
        }
        return Component.empty().append(base).append(Component.literal(" " + hint.detail()));
    }
}
