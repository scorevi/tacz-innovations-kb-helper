package net.scorevi.tacz_innovations_kbhelper.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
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
    private static final int CONTENT_TOP = 38;
    private static final int PREVIEW_HEIGHT = 22;
    private static final int LINE_HEIGHT = 10;

    private final Screen parent;
    private Category category = Category.GENERAL;

    private final List<LabelRow> labelRows = new ArrayList<>();
    private final List<SwatchRow> swatchRows = new ArrayList<>();
    private final List<FormattedCharSequence> previewDescriptionLines = new ArrayList<>();
    private final List<FormattedCharSequence> scriptStatusLines = new ArrayList<>();
    private boolean scriptAddonPresent;

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int sidebarWidth;
    private int mainLeft;
    private int mainRight;
    private int previewTop;
    private int scriptStatusTop;
    private int page;
    private int pageCount = 1;
    private int rowsPerPage = 1;
    private int rowOffset;
    private int pageLabelX = -1;
    private int pageLabelY;
    private int pageLabelWidth;

    public HudConfigScreen(Screen parent) {
        super(Component.literal("KB Helper HUD Appearance"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        labelRows.clear();
        swatchRows.clear();
        previewDescriptionLines.clear();
        scriptStatusLines.clear();
        pageLabelX = -1;
        scriptAddonPresent = ScriptAddonPresence.isScriptAddonPresent();

        int outer = ScreenUi.OUTER_MARGIN;
        int availHeight = Math.max(120, this.height - outer * 2);
        panelWidth = ScreenUi.panelWidth(this.width, 460);
        sidebarWidth = ScreenUi.sidebarWidth(panelWidth);
        panelLeft = (this.width - panelWidth) / 2;
        mainLeft = panelLeft + sidebarWidth;
        mainRight = panelLeft + panelWidth;
        int mainWidth = panelWidth - sidebarWidth;

        int rowCount = rowCount(category);
        int totalTabs = Category.values().length;
        int minHeightForTabs = CONTENT_TOP + totalTabs * 24 + 6;

        previewDescriptionLines.addAll(ScreenUi.wrap(this.font,
                "Client-side display options; HUD tweaks apply while enabled.", Math.max(20, mainWidth - 28)));
        if (!scriptAddonPresent) {
            scriptStatusLines.addAll(ScreenUi.wrap(this.font,
                    "TaCZ Innovations scripts not detected or outdated - new tiered items will not be generated; slot borders still show on existing tiered items.",
                    Math.max(20, mainWidth - 28)));
        }
        int previewBlockHeight = 6 + Math.max(PREVIEW_HEIGHT, previewDescriptionLines.size() * LINE_HEIGHT);
        int scriptStatusHeight = scriptStatusLines.isEmpty() ? 0 : 4 + scriptStatusLines.size() * LINE_HEIGHT;

        boolean reservePager = false;
        FooterPlan plan = planFooter(mainWidth, false);
        int rows = 1;
        for (int pass = 0; pass < 4; pass++) {
            int rowsHeight = availHeight - CONTENT_TOP - previewBlockHeight - scriptStatusHeight - 4 - plan.height() - 8;
            rows = Math.max(1, Math.min(MAX_ROWS, rowsHeight / ROW_HEIGHT));
            boolean needPager = MAX_ROWS > rows;
            FooterPlan nextPlan = planFooter(mainWidth, needPager);
            boolean settled = needPager == reservePager && nextPlan.height() == plan.height();
            reservePager = needPager;
            plan = nextPlan;
            if (settled) {
                break;
            }
        }
        rowsPerPage = rows;
        pageCount = Math.max(1, (rowCount + rowsPerPage - 1) / rowsPerPage);
        if (page < 0) {
            page = 0;
        }
        if (page >= pageCount) {
            page = pageCount - 1;
        }
        rowOffset = page * rowsPerPage;

        int naturalHeight = CONTENT_TOP + rowsPerPage * ROW_HEIGHT + previewBlockHeight + scriptStatusHeight + 4 + plan.height() + 8;
        panelHeight = Math.min(availHeight, Math.max(minHeightForTabs, naturalHeight));
        panelTop = (this.height - panelHeight) / 2;

        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            Category target = categories[i];
            int y = panelTop + CONTENT_TOP + i * 24;
            String tabLabel = ScreenUi.fitText(this.font, target.label, Math.max(20, sidebarWidth - 24));
            addRenderableWidget(Button.builder(Component.literal(tabLabel), button -> {
                if (category != target) {
                    category = target;
                    page = 0;
                    rebuildWidgets();
                }
            }).bounds(panelLeft + 8, y, sidebarWidth - 16, 20).build());
        }

        switch (category) {
            case GENERAL -> buildGeneralOptions();
            case BACKDROP -> buildBackdropOptions();
            case AMMO_COLORS -> buildAmmoColorOptions();
            case SLOT_BORDERS -> buildSlotBorderOptions();
        }

        int footerTop = panelTop + panelHeight - 8 - plan.height();
        addFooterButtons(plan, footerTop, mainWidth);
        previewTop = panelTop + CONTENT_TOP + rowsPerPage * ROW_HEIGHT + 6;
        scriptStatusTop = previewTop + (previewBlockHeight - 6) + 4;
    }

    private static int rowCount(Category category) {
        return switch (category) {
            case GENERAL -> 3;
            case BACKDROP -> 2;
            case AMMO_COLORS -> 6;
            case SLOT_BORDERS -> 6;
        };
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

    private boolean isRowVisible(int globalRowIndex) {
        return globalRowIndex >= rowOffset && globalRowIndex < rowOffset + rowsPerPage;
    }

    private int visualRow(int globalRowIndex) {
        return globalRowIndex - rowOffset;
    }

    private int rowTop(int visualRowIndex) {
        return panelTop + CONTENT_TOP + visualRowIndex * ROW_HEIGHT;
    }

    private int mainWidth() {
        return panelWidth - sidebarWidth;
    }

    private int toggleButtonWidth() {
        return Math.min(TOGGLE_WIDTH, Math.max(38, mainWidth() / 4));
    }

    private int colorButtonWidth() {
        return Math.min(COLOR_BUTTON_WIDTH, Math.max(58, mainWidth() / 3));
    }

    private void addThicknessRow(int rowIndex, String label, IntSupplier getter, IntConsumer setter) {
        if (!isRowVisible(rowIndex)) {
            return;
        }
        int rowY = rowTop(visualRow(rowIndex));
        int controlWidth = toggleButtonWidth();
        int controlX = mainRight - 14 - controlWidth;
        int labelMaxWidth = Math.max(16, controlX - 8 - (mainLeft + 12));
        labelRows.add(new LabelRow(ScreenUi.fitText(this.font, label, labelMaxWidth), mainLeft + 12, rowY + 8));
        addRenderableWidget(Button.builder(thicknessLabel(getter.getAsInt()), button -> {
            int current = GltSlotBorderStyle.clampThickness(getter.getAsInt());
            int next = current >= GltSlotBorderStyle.MAX_THICKNESS
                    ? GltSlotBorderStyle.MIN_THICKNESS
                    : current + 1;
            setter.accept(next);
            button.setMessage(thicknessLabel(getter.getAsInt()));
        }).bounds(controlX, rowY + 3, controlWidth, ROW_BUTTON_HEIGHT).build());
    }

    private static Component thicknessLabel(int thickness) {
        return Component.literal(GltSlotBorderStyle.clampThickness(thickness) + " px");
    }

    private void addToggleRow(int rowIndex, String label, BooleanSupplier getter, Consumer<Boolean> setter) {
        if (!isRowVisible(rowIndex)) {
            return;
        }
        int rowY = rowTop(visualRow(rowIndex));
        int controlWidth = toggleButtonWidth();
        int controlX = mainRight - 14 - controlWidth;
        int labelMaxWidth = Math.max(16, controlX - 8 - (mainLeft + 12));
        labelRows.add(new LabelRow(ScreenUi.fitText(this.font, label, labelMaxWidth), mainLeft + 12, rowY + 8));
        addRenderableWidget(Button.builder(toggleLabel(getter.getAsBoolean()), button -> {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            button.setMessage(toggleLabel(getter.getAsBoolean()));
        }).bounds(controlX, rowY + 3, controlWidth, ROW_BUTTON_HEIGHT).build());
    }

    private void addColorRow(int rowIndex, String label, IntSupplier getter, IntConsumer setter, boolean allowAlpha) {
        if (!isRowVisible(rowIndex)) {
            return;
        }
        int rowY = rowTop(visualRow(rowIndex));
        int controlWidth = colorButtonWidth();
        int controlX = mainRight - 14 - controlWidth;
        int labelMaxWidth = Math.max(16, controlX - 18 - 8 - (mainLeft + 12));
        labelRows.add(new LabelRow(ScreenUi.fitText(this.font, label, labelMaxWidth), mainLeft + 12, rowY + 8));
        int current = getter.getAsInt();
        addRenderableWidget(Button.builder(Component.literal(ScreenUi.fitText(this.font, formatHex(current, allowAlpha), controlWidth - 8)), button ->
                this.minecraft.setScreen(new HudColorPickerScreen(this, Component.literal(label),
                        getter.getAsInt(), allowAlpha, setter::accept)))
                .bounds(controlX, rowY + 3, controlWidth, ROW_BUTTON_HEIGHT).build());
        swatchRows.add(new SwatchRow(controlX - 18, rowY + 5, 14, getter));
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

    private FooterPlan planFooter(int mainWidth, boolean pagerNeeded) {
        int available = Math.max(60, mainWidth - 12);
        int gap = 6;
        List<FooterItem> items = new ArrayList<>();
        if (pagerNeeded) {
            items.add(new FooterItem(FooterKind.PAGER, Math.min(84, available)));
        }
        items.add(new FooterItem(FooterKind.RESET, Math.min(104, available)));
        items.add(new FooterItem(FooterKind.DONE, Math.min(80, available)));

        List<List<FooterItem>> rows = new ArrayList<>();
        List<FooterItem> current = new ArrayList<>();
        int currentWidth = 0;
        for (FooterItem item : items) {
            int needed = current.isEmpty() ? item.width() : currentWidth + gap + item.width();
            if (!current.isEmpty() && needed > available) {
                rows.add(current);
                current = new ArrayList<>();
                currentWidth = 0;
                needed = item.width();
            }
            current.add(item);
            currentWidth = needed;
        }
        if (!current.isEmpty()) {
            rows.add(current);
        }
        int height = rows.size() * ScreenUi.BUTTON_HEIGHT + Math.max(0, rows.size() - 1) * 4;
        return new FooterPlan(rows, height);
    }

    private void addFooterButtons(FooterPlan plan, int footerTop, int mainWidth) {
        int gap = 6;
        for (int rowIndex = 0; rowIndex < plan.rows().size(); rowIndex++) {
            List<FooterItem> row = plan.rows().get(rowIndex);
            int rowWidth = 0;
            for (FooterItem item : row) {
                rowWidth += item.width();
            }
            rowWidth += Math.max(0, row.size() - 1) * gap;
            int x = mainLeft + (mainWidth - rowWidth) / 2;
            int y = footerTop + rowIndex * (ScreenUi.BUTTON_HEIGHT + 4);
            for (FooterItem item : row) {
                switch (item.kind()) {
                    case PAGER -> {
                        int pagerWidth = item.width();
                        Button prev = Button.builder(Component.literal("<"), button -> {
                            if (page > 0) {
                                page--;
                                rebuildWidgets();
                            }
                        }).bounds(x, y, 20, ScreenUi.BUTTON_HEIGHT).build();
                        prev.active = page > 0;
                        addRenderableWidget(prev);
                        pageLabelX = x + 24;
                        pageLabelY = y + 6;
                        pageLabelWidth = Math.max(10, pagerWidth - 48);
                        Button next = Button.builder(Component.literal(">"), button -> {
                            if (page < pageCount - 1) {
                                page++;
                                rebuildWidgets();
                            }
                        }).bounds(x + pagerWidth - 20, y, 20, ScreenUi.BUTTON_HEIGHT).build();
                        next.active = page < pageCount - 1;
                        addRenderableWidget(next);
                    }
                    case RESET -> {
                        String label = item.width() >= 96 ? "Reset Defaults" : "Reset";
                        addRenderableWidget(Button.builder(Component.literal(label), button -> {
                            ClientConfig.resetHudDefaults();
                            rebuildWidgets();
                        }).bounds(x, y, item.width(), ScreenUi.BUTTON_HEIGHT).build());
                    }
                    case DONE -> addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                            .bounds(x, y, item.width(), ScreenUi.BUTTON_HEIGHT).build());
                }
                x += item.width() + gap;
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        graphics.fill(panelLeft - 2, panelTop - 2, panelLeft + panelWidth + 2, panelTop + panelHeight + 2, 0xFF000000);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xE0101010);
        graphics.fill(panelLeft, panelTop, panelLeft + sidebarWidth, panelTop + panelHeight, 0xE0181818);
        graphics.fill(mainLeft, panelTop + 6, mainLeft + 1, panelTop + panelHeight - 6, 0x40FFFFFF);

        String sidebarTitle = ScreenUi.fitText(this.font, "Categories", Math.max(10, sidebarWidth - 8));
        graphics.drawString(this.font, sidebarTitle,
                panelLeft + (sidebarWidth - this.font.width(sidebarTitle)) / 2, panelTop + 10, 0x9A9A9A);
        int mainWidth = mainWidth();
        String titleText = ScreenUi.fitText(this.font, this.title.getString(), Math.max(20, mainWidth - 16));
        graphics.drawString(this.font, titleText,
                mainLeft + (mainWidth - this.font.width(titleText)) / 2, panelTop + 10, 0xFFFFFF);
        graphics.drawString(this.font, ScreenUi.fitText(this.font, category.label, Math.max(20, mainWidth - 24)),
                mainLeft + 12, panelTop + 23, 0xFFD37F);

        int activeIndex = category.ordinal();
        int activeY = panelTop + CONTENT_TOP + activeIndex * 24;
        graphics.fill(panelLeft + 4, activeY, panelLeft + 7, activeY + 20, 0xFF66CCFF);

        int previewLeft = mainLeft + 12;
        int previewWidth = Math.max(20, mainRight - 14 - previewLeft);
        if (category == Category.GENERAL) {
            int y = previewTop;
            for (FormattedCharSequence line : previewDescriptionLines) {
                graphics.drawString(this.font, line, previewLeft, y, 0xA8A8A8);
                y += LINE_HEIGHT;
            }
        } else if (category == Category.SLOT_BORDERS) {
            drawSlotBorderPreview(graphics, previewLeft, previewTop, previewWidth);
            if (!scriptStatusLines.isEmpty()) {
                int y = scriptStatusTop;
                for (FormattedCharSequence line : scriptStatusLines) {
                    graphics.drawString(this.font, line, previewLeft, y, 0xC0A070);
                    y += LINE_HEIGHT;
                }
            }
        } else {
            drawHudPreview(graphics, previewLeft, previewTop, previewWidth, PREVIEW_HEIGHT);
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
        if (pageLabelX >= 0) {
            String pageText = (page + 1) + "/" + pageCount;
            String fitted = ScreenUi.fitText(this.font, pageText, pageLabelWidth);
            graphics.drawString(this.font, fitted,
                    pageLabelX + (pageLabelWidth - this.font.width(fitted)) / 2, pageLabelY, 0xC8C8C8);
        }
    }

    private void drawHudPreview(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF000000);
        ColorPreviewRenderer.drawCheckerboard(graphics, x, y, width, height, 6);
        graphics.fill(x, y, x + width, y + height, ClientConfig.getHudBackdropColor());
        int textY = y + 7;
        int cursorX = x + 6;
        int maxX = x + width - 4;
        cursorX = drawPreviewToken(graphics, "031", cursorX, textY, maxX, ClientConfig.getHudCurrentAmmoColor());
        if (cursorX < 0) {
            return;
        }
        if (cursorX + 1 <= maxX) {
            graphics.fill(cursorX + 1, y + 4, cursorX + 2, y + height - 4, ClientConfig.getHudSeparatorColor());
            cursorX += 6;
        }
        cursorX = drawPreviewToken(graphics, "120", cursorX, textY, maxX, ClientConfig.getHudReserveAmmoColor());
        if (cursorX < 0) {
            return;
        }
        cursorX = drawPreviewToken(graphics, "08", cursorX + 3, textY, maxX, ClientConfig.getHudLowAmmoColor());
        if (cursorX < 0) {
            return;
        }
        cursorX = drawPreviewToken(graphics, "99", cursorX + 3, textY, maxX, ClientConfig.getHudInventoryAmmoColor());
        if (cursorX < 0) {
            return;
        }
        drawPreviewToken(graphics, "DMY", cursorX + 3, textY, maxX, ClientConfig.getHudDummyAmmoColor());
    }

    private int drawPreviewToken(GuiGraphics graphics, String token, int x, int y, int maxX, int color) {
        int width = this.font.width(token);
        if (x + width > maxX) {
            return -1;
        }
        graphics.drawString(this.font, token, x, y, color);
        return x + width + 3;
    }

    private void drawSlotBorderPreview(GuiGraphics graphics, int x, int y, int width) {
        int[] colors = {
                ClientConfig.getGltUfGunBorderColor(),
                ClientConfig.getGltPfGunBorderColor(),
                ClientConfig.getGltUfAttachmentBorderColor(),
                ClientConfig.getGltPfAttachmentBorderColor()
        };
        int thickness = GltSlotBorderStyle.clampThickness(ClientConfig.getGltSlotBorderThickness());
        int gap = width >= 96 ? 8 : 3;
        int slotSize = Math.max(6, Math.min(18, (width - gap * 3) / 4));
        int innerSize = Math.max(2, slotSize - 2);
        int clampedThickness = Math.min(thickness, Math.max(1, innerSize / 2));
        for (int i = 0; i < colors.length; i++) {
            int slotLeft = x + i * (slotSize + gap);
            int slotTop = y;
            graphics.fill(slotLeft, slotTop, slotLeft + slotSize, slotTop + slotSize, 0xFF373737);
            graphics.fill(slotLeft + 1, slotTop + 1, slotLeft + slotSize - 1, slotTop + slotSize - 1, 0xFF8B8B8B);
            int color = colors[i];
            int innerLeft = slotLeft + 1;
            int innerTop = slotTop + 1;
            int innerRight = innerLeft + innerSize;
            int innerBottom = innerTop + innerSize;
            graphics.fill(innerLeft, innerTop, innerRight, innerTop + clampedThickness, color);
            graphics.fill(innerLeft, innerBottom - clampedThickness, innerRight, innerBottom, color);
            graphics.fill(innerLeft, innerTop + clampedThickness, innerLeft + clampedThickness, innerBottom - clampedThickness, color);
            graphics.fill(innerRight - clampedThickness, innerTop + clampedThickness, innerRight, innerBottom - clampedThickness, color);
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

    private enum FooterKind {
        PAGER, RESET, DONE
    }

    private record FooterItem(FooterKind kind, int width) {
    }

    private record FooterPlan(List<List<FooterItem>> rows, int height) {
    }

    private record LabelRow(String text, int x, int y) {
    }

    private record SwatchRow(int x, int y, int size, IntSupplier colorSupplier) {
    }
}
