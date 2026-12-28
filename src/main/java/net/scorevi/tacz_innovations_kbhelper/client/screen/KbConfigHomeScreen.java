package net.scorevi.tacz_innovations_kbhelper.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

public class KbConfigHomeScreen extends Screen {

    private static final int LINE_HEIGHT = 10;

    private final Screen parent;
    private final boolean scriptAddonPresent;
    private final List<FormattedCharSequence> hudDescriptionLines = new ArrayList<>();
    private final List<FormattedCharSequence> serverDescriptionLines = new ArrayList<>();
    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int buttonLeft;
    private int buttonWidth;
    private int titleY;
    private int hudButtonY;
    private int hudDescriptionY;
    private int serverButtonY;
    private int serverDescriptionY;
    private int doneButtonY;

    public KbConfigHomeScreen(Screen parent) {
        super(Component.literal("KB Helper Configuration"));
        this.parent = parent;
        this.scriptAddonPresent = ScriptAddonPresence.isScriptAddonPresent();
    }

    @Override
    protected void init() {
        panelWidth = ScreenUi.panelWidth(this.width, 360);
        int innerWidth = Math.max(20, panelWidth - 32);
        buttonWidth = Math.min(280, Math.max(80, panelWidth - 32));
        buttonLeft = panelLeft + (panelWidth - buttonWidth) / 2;

        hudDescriptionLines.clear();
        hudDescriptionLines.addAll(ScreenUi.wrap(this.font,
                "Text shadow, backdrop, HUD colors, and refit diagrams.", innerWidth));
        serverDescriptionLines.clear();
        serverDescriptionLines.addAll(ScreenUi.wrap(this.font, scriptAddonPresent
                ? "Fuse caps, pre-baked stats, and loot tiers."
                : "Companion settings (TaCZ Innovations scripts not detected or outdated).", innerWidth));

        int topPad = 12;
        int titleHeight = 10;
        int gapAfterTitle = 10;
        int buttonHeight = 24;
        int gapAfterButton = 4;
        int gapBetweenSections = 10;
        int doneHeight = 20;
        int bottomPad = 12;

        int contentHeight = topPad + titleHeight + gapAfterTitle
                + buttonHeight + gapAfterButton + hudDescriptionLines.size() * LINE_HEIGHT
                + gapBetweenSections
                + buttonHeight + gapAfterButton + serverDescriptionLines.size() * LINE_HEIGHT
                + gapBetweenSections + doneHeight + bottomPad;
        int maxHeight = Math.max(120, this.height - ScreenUi.OUTER_MARGIN * 2);
        panelHeight = Math.min(contentHeight, maxHeight);
        panelLeft = (this.width - panelWidth) / 2;
        panelTop = (this.height - panelHeight) / 2;
        buttonLeft = panelLeft + (panelWidth - buttonWidth) / 2;

        int y = panelTop + topPad;
        titleY = y;
        y += titleHeight + gapAfterTitle;
        hudButtonY = y;
        y += buttonHeight + gapAfterButton;
        hudDescriptionY = y;
        y += hudDescriptionLines.size() * LINE_HEIGHT + gapBetweenSections;
        serverButtonY = y;
        y += buttonHeight + gapAfterButton;
        serverDescriptionY = y;
        y += serverDescriptionLines.size() * LINE_HEIGHT + gapBetweenSections;
        doneButtonY = y;

        addRenderableWidget(Button.builder(Component.literal("Client - HUD Appearance"), button ->
                this.minecraft.setScreen(new HudConfigScreen(this)))
                .bounds(buttonLeft, hudButtonY, buttonWidth, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Server - Gameplay & Loot"), button ->
                this.minecraft.setScreen(new ServerConfigScreen(this)))
                .bounds(buttonLeft, serverButtonY, buttonWidth, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(panelLeft + (panelWidth - 90) / 2, doneButtonY, 90, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        graphics.fill(panelLeft - 2, panelTop - 2, panelLeft + panelWidth + 2, panelTop + panelHeight + 2, 0xFF000000);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xE0101010);

        String titleText = ScreenUi.fitText(this.font, this.title.getString(), Math.max(20, panelWidth - 16));
        graphics.drawString(this.font, titleText,
                panelLeft + (panelWidth - this.font.width(titleText)) / 2, titleY, 0xFFFFFF);
        drawCenteredLines(graphics, hudDescriptionLines, hudDescriptionY);
        drawCenteredLines(graphics, serverDescriptionLines, serverDescriptionY);

        for (Renderable renderable : this.renderables) {
            renderable.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    private void drawCenteredLines(GuiGraphics graphics, List<FormattedCharSequence> lines, int startY) {
        int y = startY;
        for (FormattedCharSequence line : lines) {
            int lineWidth = this.font.width(line);
            graphics.drawString(this.font, line, panelLeft + (panelWidth - lineWidth) / 2, y, 0xA8A8A8);
            y += LINE_HEIGHT;
        }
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
