package net.scorevi.tacz_innovations_kbhelper.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.scorevi.tacz_innovations_kbhelper.config.ServerConfigEditing;
import net.scorevi.tacz_innovations_kbhelper.wildcard.WildcardContainerInjector;

import java.util.ArrayList;
import java.util.List;

public class ServerConfigScreen extends Screen {

    private static final int ROW_HEIGHT = 24;
    private static final int ROW_BUTTON_HEIGHT = 18;
    private static final int TOGGLE_WIDTH = 54;
    private static final int EDIT_WIDTH = 100;
    private static final int SIDEBAR_WIDTH = 112;
    private static final int CONTENT_TOP = 38;
    private static final int FOOTER_AREA = 56;

    private final Screen parent;
    private final boolean scriptAddonPresent;
    private final List<ServerConfigCatalog.Category> categories;
    private final List<ServerConfigCatalog.Category> allCategories;
    private final List<LabelRow> labelRows = new ArrayList<>();

    private int categoryIndex;
    private int page;
    private int pageCount = 1;
    private int maxVisibleRows = 8;
    private boolean loaded;
    private boolean debugCategory;

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int mainLeft;
    private int mainRight;
    private int footerY;
    private int pageLabelX = -1;
    private int pageLabelY;
    private int pageLabelWidth;

    public ServerConfigScreen(Screen parent) {
        super(Component.literal("KB Helper Server Settings"));
        this.parent = parent;
        this.scriptAddonPresent = ScriptAddonPresence.isScriptAddonPresent();
        this.allCategories = ServerConfigCatalog.build();
        this.categories = ServerConfigCatalog.build(this.scriptAddonPresent);
    }

    @Override
    protected void init() {
        labelRows.clear();
        pageLabelX = -1;
        loaded = ServerConfigEditing.isLoaded();

        if (categories.isEmpty()) {
            return;
        }
        int maxCategoryIndex = categories.size() - 1 + (scriptAddonPresent ? 1 : 0);
        if (categoryIndex < 0 || categoryIndex > maxCategoryIndex) {
            categoryIndex = 0;
        }
        debugCategory = scriptAddonPresent && categoryIndex == categories.size();

        maxVisibleRows = Math.max(3, Math.min(8, (this.height - 16 - CONTENT_TOP - FOOTER_AREA) / ROW_HEIGHT));
        panelWidth = Math.min(460, this.width - 16);
        panelHeight = CONTENT_TOP + maxVisibleRows * ROW_HEIGHT + FOOTER_AREA;
        panelLeft = (this.width - panelWidth) / 2;
        panelTop = (this.height - panelHeight) / 2;
        mainLeft = panelLeft + SIDEBAR_WIDTH;
        mainRight = panelLeft + panelWidth;
        footerY = panelTop + panelHeight - 28;
        int mainWidth = panelWidth - SIDEBAR_WIDTH;

        int totalTabs = categories.size() + (scriptAddonPresent ? 1 : 0);
        for (int i = 0; i < totalTabs; i++) {
            int targetIndex = i;
            String label = i < categories.size() ? categories.get(i).label() : "Debug";
            int y = panelTop + CONTENT_TOP + i * 22;
            addRenderableWidget(Button.builder(Component.literal(label), button -> {
                if (categoryIndex != targetIndex) {
                    categoryIndex = targetIndex;
                    page = 0;
                    rebuildWidgets();
                }
            }).bounds(panelLeft + 8, y, SIDEBAR_WIDTH - 16, 20).build());
        }

        if (debugCategory) {
            int buttonWidth = 170;
            Button rebuild = Button.builder(Component.literal("Rebuild Wildcard Loot"), button -> {
                try {
                    WildcardContainerInjector.requestWildcardRebuild();
                } catch (Throwable ignored) {
                }
                if (this.minecraft != null && this.minecraft.player != null) {
                    this.minecraft.player.displayClientMessage(
                            Component.literal("Wildcard loot rebuild requested (~10-15s freeze)."), false);
                }
            }).bounds(mainLeft + (mainWidth - buttonWidth) / 2, panelTop + CONTENT_TOP + 6, buttonWidth, 20).build();
            rebuild.active = loaded && this.minecraft != null && this.minecraft.player != null;
            rebuild.setTooltip(Tooltip.create(Component.literal(
                    "Forces a full wildcard loot rebuild now (~10-15s freeze). Requires a loaded world.")));
            addRenderableWidget(rebuild);
            addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                    .bounds(mainLeft + (mainWidth - 80) / 2, footerY, 80, 20).build());
            return;
        }

        List<ServerConfigCatalog.Entry> entries = categories.get(categoryIndex).entries();
        pageCount = Math.max(1, (entries.size() + maxVisibleRows - 1) / maxVisibleRows);
        if (page >= pageCount) {
            page = pageCount - 1;
        }
        if (page < 0) {
            page = 0;
        }
        int start = page * maxVisibleRows;
        int end = Math.min(entries.size(), start + maxVisibleRows);
        for (int i = start; i < end; i++) {
            addEntryRow(i - start, entries.get(i));
        }

        footerY = panelTop + panelHeight - 28;
        boolean hasPager = pageCount > 1;
        int pagerWidth = hasPager ? 84 : 0;
        int resetWidth = 104;
        int doneWidth = 80;
        int gap = 8;
        int totalWidth = (hasPager ? pagerWidth + 10 : 0) + resetWidth + gap + doneWidth;
        int x = mainLeft + (mainWidth - totalWidth) / 2;

        if (hasPager) {
            Button prev = Button.builder(Component.literal("<"), button -> {
                if (page > 0) {
                    page--;
                    rebuildWidgets();
                }
            }).bounds(x, footerY, 20, 20).build();
            prev.active = page > 0;
            addRenderableWidget(prev);
            pageLabelX = x + 24;
            pageLabelY = footerY + 6;
            pageLabelWidth = 36;
            Button next = Button.builder(Component.literal(">"), button -> {
                if (page < pageCount - 1) {
                    page++;
                    rebuildWidgets();
                }
            }).bounds(x + 64, footerY, 20, 20).build();
            next.active = page < pageCount - 1;
            addRenderableWidget(next);
            x += pagerWidth + 10;
        }

        Button reset = Button.builder(Component.literal("Reset Defaults"), button -> {
            try {
                List<net.neoforged.neoforge.common.ModConfigSpec.ConfigValue<?>> values = new ArrayList<>();
                for (ServerConfigCatalog.Category category : categories) {
                    for (ServerConfigCatalog.Entry entry : category.entries()) {
                        values.add(entry.value());
                    }
                }
                ServerConfigEditing.resetAllToDefaults(values);
                rebuildWidgets();
            } catch (Throwable ignored) {
            }
        }).bounds(x, footerY, resetWidth, 20).build();
        reset.active = loaded;
        addRenderableWidget(reset);
        x += resetWidth + gap;

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(x, footerY, doneWidth, 20).build());
    }

    private void addEntryRow(int visualRow, ServerConfigCatalog.Entry entry) {
        int rowY = rowTop(visualRow);
        labelRows.add(new LabelRow(entry.label(), mainLeft + 16, rowY + 8));
        Object current = ServerConfigCatalog.readValue(entry);
        boolean isBoolean = entry.defaultValue() instanceof Boolean
                || Boolean.class.equals(entry.spec().getClazz());
        Button control;
        if (isBoolean) {
            boolean currentValue = Boolean.TRUE.equals(current);
            int buttonX = mainRight - 18 - TOGGLE_WIDTH;
            control = Button.builder(toggleLabel(currentValue), b -> {
                boolean next = !(Boolean) ServerConfigCatalog.readValue(entry);
                try {
                    ServerConfigEditing.setValue(entry.value(), next);
                    b.setMessage(toggleLabel(next));
                } catch (Throwable ignored) {
                }
            }).bounds(buttonX, rowY + 3, TOGGLE_WIDTH, ROW_BUTTON_HEIGHT).build();
        } else {
            int buttonX = mainRight - 18 - EDIT_WIDTH;
            control = Button.builder(Component.literal(formatValue(current)), b -> {
                if (loaded && this.minecraft != null) {
                    this.minecraft.setScreen(new ServerValueEditScreen(this, entry));
                }
            }).bounds(buttonX, rowY + 3, EDIT_WIDTH, ROW_BUTTON_HEIGHT).build();
        }
        control.active = loaded;
        if (ServerConfigCatalog.isLootAffecting(entry)) {
            control.setTooltip(Tooltip.create(Component.literal(
                    "New loot only. Applies on next world load (or use Debug > Rebuild Wildcard Loot).")));
        }
        addRenderableWidget(control);
    }

    private int rowTop(int rowIndex) {
        return panelTop + CONTENT_TOP + rowIndex * ROW_HEIGHT;
    }

    private static Component toggleLabel(boolean enabled) {
        return Component.literal(enabled ? "ON" : "OFF");
    }

    private static String formatValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        if (categories.isEmpty()) {
            String message = "No server options available.";
            graphics.drawString(this.font, message,
                    (this.width - this.font.width(message)) / 2, this.height / 2, 0xFFFFFF);
            for (Renderable renderable : this.renderables) {
                renderable.render(graphics, mouseX, mouseY, partialTick);
            }
            return;
        }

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
        graphics.drawString(this.font,
                debugCategory ? "Debug" : categories.get(categoryIndex).label(),
                mainLeft + 16, panelTop + 23, 0xFFD37F);

        int activeY = panelTop + CONTENT_TOP + categoryIndex * 22;
        graphics.fill(panelLeft + 4, activeY, panelLeft + 7, activeY + 20, 0xFF66CCFF);

        if (!loaded) {
            String note = "Server config is not loaded - join a world to edit.";
            graphics.drawString(this.font, note, mainLeft + 16,
                    panelTop + CONTENT_TOP + maxVisibleRows * ROW_HEIGHT + 8, 0xC0A070);
        }
        if (!scriptAddonPresent) {
            String note = "TaCZ Innovations scripts not detected or outdated - script-only sections are hidden.";
            List<FormattedCharSequence> lines = this.font.split(Component.literal(note), mainWidth - 32);
            int y = panelTop + CONTENT_TOP + maxVisibleRows * ROW_HEIGHT + (loaded ? 8 : 20);
            for (int i = 0; i < lines.size() && i < 2; i++) {
                graphics.drawString(this.font, lines.get(i), mainLeft + 16, y, 0xC0A070);
                y += 10;
            }
        }
        if (debugCategory) {
            String debugNote = "Force-rebuilds the wildcard addon loot table for this world using the saved server config. "
                    + "Takes ~10-15s (expect a brief freeze). New loot updates immediately; existing guns keep their serials.";
            List<FormattedCharSequence> lines = this.font.split(Component.literal(debugNote), mainWidth - 32);
            int y = panelTop + CONTENT_TOP + 34;
            for (int i = 0; i < lines.size() && i < 6; i++) {
                graphics.drawString(this.font, lines.get(i), mainLeft + 16, y, 0xA8A8A8);
                y += 10;
            }
        }

        for (Renderable renderable : this.renderables) {
            renderable.render(graphics, mouseX, mouseY, partialTick);
        }

        for (LabelRow row : labelRows) {
            graphics.drawString(this.font, row.text(), row.x(), row.y(), 0xE8E8E8);
        }
        if (pageLabelX >= 0) {
            String pageText = (page + 1) + "/" + pageCount;
            graphics.drawString(this.font, pageText,
                    pageLabelX + (pageLabelWidth - this.font.width(pageText)) / 2, pageLabelY, 0xC8C8C8);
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

    private record LabelRow(String text, int x, int y) {
    }
}
