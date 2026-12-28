package net.scorevi.tacz_innovations_kbhelper.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

public class KbConfigHomeScreen extends Screen {

    private final Screen parent;
    private final boolean scriptAddonPresent;
    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int buttonLeft;
    private int buttonWidth;

    public KbConfigHomeScreen(Screen parent) {
        super(Component.literal("KB Helper Configuration"));
        this.parent = parent;
        this.scriptAddonPresent = ScriptAddonPresence.isScriptAddonPresent();
    }

    @Override
    protected void init() {
        panelWidth = Math.min(360, this.width - 16);
        panelHeight = 190;
        panelLeft = (this.width - panelWidth) / 2;
        panelTop = (this.height - panelHeight) / 2;
        buttonWidth = Math.min(280, panelWidth - 32);
        buttonLeft = panelLeft + (panelWidth - buttonWidth) / 2;

        addRenderableWidget(Button.builder(Component.literal("Client - HUD Appearance"), button ->
                this.minecraft.setScreen(new HudConfigScreen(this)))
                .bounds(buttonLeft, panelTop + 44, buttonWidth, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Server - Gameplay & Loot"), button ->
                this.minecraft.setScreen(new ServerConfigScreen(this)))
                .bounds(buttonLeft, panelTop + 88, buttonWidth, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(panelLeft + (panelWidth - 90) / 2, panelTop + 148, 90, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        graphics.fill(panelLeft - 2, panelTop - 2, panelLeft + panelWidth + 2, panelTop + panelHeight + 2, 0xFF000000);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xE0101010);

        String titleText = this.title.getString();
        graphics.drawString(this.font, titleText,
                panelLeft + (panelWidth - this.font.width(titleText)) / 2, panelTop + 14, 0xFFFFFF);
        drawDescription(graphics, "Text shadow, backdrop, HUD colors, and refit diagrams.", panelTop + 72);
        drawDescription(graphics, scriptAddonPresent
                ? "Fuse caps, pre-baked stats, and loot tiers."
                : "Companion settings (TaCZ Innovations scripts not detected or outdated).", panelTop + 116);

        for (Renderable renderable : this.renderables) {
            renderable.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    private void drawDescription(GuiGraphics graphics, String text, int y) {
        graphics.drawString(this.font, text,
                panelLeft + (panelWidth - this.font.width(text)) / 2, y, 0xA8A8A8);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent != null ? parent : new TitleScreen());
        }
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
