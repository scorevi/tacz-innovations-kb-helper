package net.scorevi.tacz_innovations_kbhelper.client.screen;

import net.minecraft.client.gui.GuiGraphics;

final class ColorPreviewRenderer {

    private ColorPreviewRenderer() {
    }

    static void drawCheckerboard(GuiGraphics graphics, int x, int y, int width, int height, int cellSize) {
        for (int yy = 0; yy < height; yy += cellSize) {
            for (int xx = 0; xx < width; xx += cellSize) {
                int color = (((xx / cellSize) + (yy / cellSize)) & 1) == 0 ? 0xFF9A9A9A : 0xFF6E6E6E;
                graphics.fill(x + xx, y + yy,
                        x + Math.min(xx + cellSize, width), y + Math.min(yy + cellSize, height), color);
            }
        }
    }
}
