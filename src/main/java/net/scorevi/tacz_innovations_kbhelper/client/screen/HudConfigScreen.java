package net.scorevi.tacz_innovations_kbhelper.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.scorevi.tacz_innovations_kbhelper.config.ClientConfig;
import net.scorevi.tacz_innovations_kbhelper.core.GltSlotBorderStyle;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class HudConfigScreen extends Screen {

    private static final int ROW_HEIGHT = 24;
    private static final int ROW_BUTTON_HEIGHT = 18;
    private static final int TOGGLE_WIDTH = 54;
    private static final int COLOR_BUTTON_WIDTH = 86;
    private static final int MAX_ROWS = 6;
    private static final int SIDEBAR_WIDTH = 112;
    private static final int CONTENT_TOP = 38;
    private static final int FOOTER_AREA = 68;

    private final Screen parent;
    private Category category = Category.GENERAL;

    private final List<LabelRow> labelRows = new ArrayList<>();
    private final List<SwatchRow> swatchRows = new ArrayList<>();

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int mainLeft;
    private int mainRight;

    public HudConfigScreen(Screen parent) {
        super(Component.literal("KB Helper HUD Appearance"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        labelRows.clear();
        swatchRows.clear();

        panelWidth = Math.min(460, this.width - 16);
        panelHeight = CONTENT_TOP + MAX_ROWS * ROW_HEIGHT + FOOTER_AREA;
        panelLeft = (this.width - panelWidth) / 2;
        panelTop = (this.height - panelHeight) / 2;
        mainLeft = panelLeft + SIDEBAR_WIDTH;
        mainRight = panelLeft + panelWidth;

        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            Category target = categories[i];
            int y = panelTop + CONTENT_TOP + i * 24;
            addRenderableWidget(Button.builder(Component.literal(target.label), button -> {
                if (category != target) {
                    category = target;
                    rebuildWidgets();
                }
            }).bounds(panelLeft + 8, y, SIDEBAR_WIDTH - 16, 20).build());
        }

        switch (category) {
            case GENERAL -> buildGeneralOptions();
            case BACKDROP -> buildBackdropOptions();
            case AMMO_COLORS -> buildAmmoColorOptions();
            case SLOT_BORDERS -> buildSlotBorderOptions();
        }

        int mainWidth = panelWidth - SIDEBAR_WIDTH;
        int footerButtonWidth = 80 + 8 + 104;
        int footerStartX = mainLeft + (mainWidth - footerButtonWidth) / 2;
        int footerY = panelTop + panelHeight - 28;
        addRenderableWidget(Button.builder(Component.literal("Reset Defaults"), button -> {
            ClientConfig.resetHudDefaults();
            rebuildWidgets();
        }).bounds(footerStartX, footerY, 104, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(footerStartX + 112, footerY, 80, 20)
                .build());
    }

    private void buildGeneralOptions() {
        addToggleRow(0, "Enable Readability Tweaks",
                ClientConfig::isHudReadabilityTweaksEnabled, ClientConfig::setHudReadabilityTweaks);
        addToggleRow(1, "Force Text Shadow",
                ClientConfig::isHudForceTextShadowEnabled, ClientConfig::setHudForceTextShadow);
        addToggleRow(2, "Rebase Diagram Deltas",
                ClientConfig::isRebaseRefitDiagramDeltasEnabled, ClientConfig::setRebaseRefitDiagramDeltas);
    }

    private void buildBackdropOptions() {
        addToggleRow(0, "Draw Backdrop",
                ClientConfig::isHudBackdropEnabled, ClientConfig::setHudDrawBackdrop);
        addColorRow(1, "Backdrop Color",
                ClientConfig::getHudBackdropColor, ClientConfig::setHudBackdropColor, true);
    }

    private void buildAmmoColorOptions() {
        addColorRow(0, "Current Ammo Color",
                ClientConfig::getHudCurrentAmmoColor, ClientConfig::setHudCurrentAmmoColor, false);
        addColorRow(1, "Low Ammo Color",
                ClientConfig::getHudLowAmmoColor, ClientConfig::setHudLowAmmoColor, false);
        addColorRow(2, "Inventory Ammo Color",
                ClientConfig::getHudInventoryAmmoColor, ClientConfig::setHudInventoryAmmoColor, false);
        addColorRow(3, "Dummy Ammo Color",
                ClientConfig::getHudDummyAmmoColor, ClientConfig::setHudDummyAmmoColor, false);
        addColorRow(4, "Reserve Ammo Color",
                ClientConfig::getHudReserveAmmoColor, ClientConfig::setHudReserveAmmoColor, false);
        addColorRow(5, "Separator Color",
                ClientConfig::getHudSeparatorColor, ClientConfig::setHudSeparatorColor, false);
    }

    private void buildSlotBorderOptions() {
        addToggleRow(0, "Enable Slot Borders",
                ClientConfig::isGltSlotBorderEnabled, ClientConfig::setGltSlotBorderEnabled);
        addColorRow(1, "UF Gun Color",
                ClientConfig::getGltUfGunBorderColor, ClientConfig::setGltUfGunBorderColor, true);
        addColorRow(2, "PF Gun Color",
                ClientConfig::getGltPfGunBorderColor, ClientConfig::setGltPfGunBorderColor, true);
        addColorRow(3, "UF Attachment Color",
                ClientConfig::getGltUfAttachmentBorderColor, ClientConfig::setGltUfAttachmentBorderColor, true);
        addColorRow(4, "PF Attachment Color",
                ClientConfig::getGltPfAttachmentBorderColor, ClientConfig::setGltPfAttachmentBorderColor, true);
        addThicknessRow(5, "Border Thickness",
                ClientConfig::getGltSlotBorderThickness, ClientConfig::setGltSlotBorderThickness);
    }

    private void addThicknessRow(int rowIndex, String label, IntSupplier getter, IntConsumer setter) {
        int rowY = rowTop(rowIndex);
        labelRows.add(new LabelRow(label, mainLeft + 16, rowY + 8));
        int buttonX = mainRight - 18 - TOGGLE_WIDTH;
        addRenderableWidget(Button.builder(thicknessLabel(getter.getAsInt()), button -> {
            int current = GltSlotBorderStyle.clampThickness(getter.getAsInt());
            int next = current >= GltSlotBorderStyle.MAX_THICKNESS
                    ? GltSlotBorderStyle.MIN_THICKNESS
                    : current + 1;
            setter.accept(next);
            button.setMessage(thicknessLabel(getter.getAsInt()));
        }).bounds(buttonX, rowY + 3, TOGGLE_WIDTH, ROW_BUTTON_HEIGHT).build());
    }

    private static Component thicknessLabel(int thickness) {
        return Component.literal(GltSlotBorderStyle.clampThickness(thickness) + " px");
    }

    private void addToggleRow(int rowIndex, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
        int rowY = rowTop(rowIndex);
        labelRows.add(new LabelRow(label, mainLeft + 16, rowY + 8));
        int buttonX = mainRight - 18 - TOGGLE_WIDTH;
        addRenderableWidget(Button.builder(toggleLabel(getter.getAsBoolean()), button -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            button.setMessage(toggleLabel(getter.getAsBoolean()));
        }).bounds(buttonX, rowY + 3, TOGGLE_WIDTH, ROW_BUTTON_HEIGHT).build());
    }

    private void addColorRow(int rowIndex, String label, IntSupplier getter, IntConsumer setter, boolean allowAlpha) {
        int rowY = rowTop(rowIndex);
        labelRows.add(new LabelRow(label, mainLeft + 16, rowY + 8));
        int buttonX = mainRight - 18 - COLOR_BUTTON_WIDTH;
        int current = getter.getAsInt();
        addRenderableWidget(Button.builder(Component.literal(formatHex(current, allowAlpha)), button ->
                this.minecraft.setScreen(new HudColorPickerScreen(this, Component.literal(label),
                        getter.getAsInt(), allowAlpha, setter::accept)))
                .bounds(buttonX, rowY + 3, COLOR_BUTTON_WIDTH, ROW_BUTTON_HEIGHT).build());
        swatchRows.add(new SwatchRow(buttonX - 18, rowY + 5, 14, getter));
    }

    private int rowTop(int rowIndex) {
        return panelTop + CONTENT_TOP + rowIndex * ROW_HEIGHT;
    }

    private static Component toggleLabel(boolean enabled) {
        return Component.literal(enabled ? "ON" : "OFF");
    }

    private static String formatHex(int argb, boolean allowAlpha) {
        if (allowAlpha) {
            return String.format("#%08X", argb);
        }
        return String.format("#%06X", argb & 0xFFFFFF);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        graphics.fill(panelLeft - 2, panelTop - 2, panelLeft + panelWidth + 2, panelTop + panelHeight + 2, 0xFF000000);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xE0101010);
        graphics.fill(panelLeft, panelTop, panelLeft + SIDEBAR_WIDTH, panelTop + panelHeight, 0xE0181818);
        graphics.fill(mainLeft, panelTop + 6, mainLeft + 1, panelTop + panelHeight - 6, 0x40FFFFFF);

        String sidebarTitle = "Categories";
        graphics.drawString(this.font, sidebarTitle,
                panelLeft + (SIDEBAR_WIDTH - this.font.width(sidebarTitle)) / 2, panelTop + 10, 0x9A9A9A);
        String titleText = this.title.getString();
        int mainWidth = panelWidth - SIDEBAR_WIDTH;
        graphics.drawString(this.font, titleText,
                mainLeft + (mainWidth - this.font.width(titleText)) / 2, panelTop + 10, 0xFFFFFF);
        graphics.drawString(this.font, category.label,
                mainLeft + 16, panelTop + 23, 0xFFD37F);

        int activeIndex = category.ordinal();
        int activeY = panelTop + CONTENT_TOP + activeIndex * 24;
        graphics.fill(panelLeft + 4, activeY, panelLeft + 7, activeY + 20, 0xFF66CCFF);

        int previewLeft = mainLeft + 16;
        int previewWidth = mainRight - 18 - previewLeft;
        int previewY = panelTop + CONTENT_TOP + MAX_ROWS * ROW_HEIGHT + 6;
        if (category == Category.GENERAL) {
            graphics.drawString(this.font, "Client-side display options; HUD tweaks apply while enabled.",
                    previewLeft, previewY + 6, 0xA8A8A8);
        } else if (category == Category.SLOT_BORDERS) {
            drawSlotBorderPreview(graphics, previewLeft, previewY + 2);
        } else {
            drawHudPreview(graphics, previewLeft, previewY, previewWidth, 22);
        }

        for (Renderable renderable : this.renderables) {
            renderable.render(graphics, mouseX, mouseY, partialTick);
        }

        for (LabelRow row : labelRows) {
            graphics.drawString(this.font, row.text(), row.x(), row.y(), 0xE8E8E8);
        }
        for (SwatchRow swatch : swatchRows) {
            int x = swatch.x();
            int y = swatch.y();
            int size = swatch.size();
            graphics.fill(x - 1, y - 1, x + size + 1, y + size + 1, 0xFF000000);
            ColorPreviewRenderer.drawCheckerboard(graphics, x, y, size, size, 4);
            graphics.fill(x, y, x + size, y + size, swatch.colorSupplier().getAsInt());
        }
    }

    private void drawHudPreview(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF000000);
        ColorPreviewRenderer.drawCheckerboard(graphics, x, y, width, height, 6);
        graphics.fill(x, y, x + width, y + height, ClientConfig.getHudBackdropColor());
        int textY = y + 7;
        int cursorX = x + 6;
        graphics.drawString(this.font, "031", cursorX, textY, ClientConfig.getHudCurrentAmmoColor());
        cursorX += this.font.width("031") + 4;
        graphics.fill(cursorX, y + 4, cursorX + 1, y + height - 4, ClientConfig.getHudSeparatorColor());
        cursorX += 5;
        graphics.drawString(this.font, "120", cursorX, textY, ClientConfig.getHudReserveAmmoColor());
        cursorX += this.font.width("120") + 5;
        graphics.drawString(this.font, "08", cursorX, textY, ClientConfig.getHudLowAmmoColor());
        cursorX += this.font.width("08") + 5;
        graphics.drawString(this.font, "99", cursorX, textY, ClientConfig.getHudInventoryAmmoColor());
        cursorX += this.font.width("99") + 5;
        graphics.drawString(this.font, "DMY", cursorX, textY, ClientConfig.getHudDummyAmmoColor());
    }

    private void drawSlotBorderPreview(GuiGraphics graphics, int x, int y) {
        int[] colors = {
                ClientConfig.getGltUfGunBorderColor(),
                ClientConfig.getGltPfGunBorderColor(),
                ClientConfig.getGltUfAttachmentBorderColor(),
                ClientConfig.getGltPfAttachmentBorderColor()
        };
        int thickness = GltSlotBorderStyle.clampThickness(ClientConfig.getGltSlotBorderThickness());
        int slotSize = 18;
        int gap = 8;
        for (int i = 0; i < colors.length; i++) {
            int slotLeft = x + i * (slotSize + gap);
            int slotTop = y;
            graphics.fill(slotLeft, slotTop, slotLeft + slotSize, slotTop + slotSize, 0xFF373737);
            graphics.fill(slotLeft + 1, slotTop + 1, slotLeft + slotSize - 1, slotTop + slotSize - 1, 0xFF8B8B8B);
            int color = colors[i];
            int innerLeft = slotLeft + 1;
            int innerTop = slotTop + 1;
            int innerRight = innerLeft + 16;
            int innerBottom = innerTop + 16;
            graphics.fill(innerLeft, innerTop, innerRight, innerTop + thickness, color);
            graphics.fill(innerLeft, innerBottom - thickness, innerRight, innerBottom, color);
            graphics.fill(innerLeft, innerTop + thickness, innerLeft + thickness, innerBottom - thickness, color);
            graphics.fill(innerRight - thickness, innerTop + thickness, innerRight, innerBottom - thickness, color);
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

    private enum Category {
        GENERAL("General"),
        BACKDROP("Backdrop"),
        AMMO_COLORS("Ammo Colors"),
        SLOT_BORDERS("Slot Borders");

        private final String label;

        Category(String label) {
            this.label = label;
        }
    }

    private record LabelRow(String text, int x, int y) {
    }

    private record SwatchRow(int x, int y, int size, IntSupplier colorSupplier) {
    }
}
