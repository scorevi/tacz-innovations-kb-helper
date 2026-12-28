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
    private static final int CONTENT_TOP = 38;
    private static final int NOTE_LINE_HEIGHT = 10;

    private final Screen parent;
    private final boolean scriptAddonPresent;
    private final List<ServerConfigCatalog.Category> categories;
    private final List<ServerConfigCatalog.Category> allCategories;
    private final List<LabelRow> labelRows = new ArrayList<>();
    private final List<FormattedCharSequence> noteLines = new ArrayList<>();
    private final List<FormattedCharSequence> debugLines = new ArrayList<>();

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
    private int sidebarWidth;
    private int mainLeft;
    private int mainRight;
    private int notesTop;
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
        noteLines.clear();
        debugLines.clear();
        pageLabelX = -1;
        loaded = ServerConfigEditing.isLoaded();

        int outer = ScreenUi.OUTER_MARGIN;
        int availHeight = Math.max(120, this.height - outer * 2);
        panelWidth = ScreenUi.panelWidth(this.width, 460);
        sidebarWidth = ScreenUi.sidebarWidth(panelWidth);
        int mainWidth = panelWidth - sidebarWidth;
        panelLeft = (this.width - panelWidth) / 2;
        mainLeft = panelLeft + sidebarWidth;
        mainRight = panelLeft + panelWidth;

        if (categories.isEmpty()) {
            panelHeight = Math.min(availHeight, 80);
            panelTop = (this.height - panelHeight) / 2;
            return;
        }

        int maxCategoryIndex = categories.size() - 1 + (scriptAddonPresent ? 1 : 0);
        if (categoryIndex < 0 || categoryIndex > maxCategoryIndex) {
            categoryIndex = 0;
        }
        debugCategory = scriptAddonPresent && categoryIndex == categories.size();

        int tabCount = categories.size() + (scriptAddonPresent ? 1 : 0);
        int minHeightForTabs = CONTENT_TOP + tabCount * 22 + 6;
        int maxEntryCount = 0;
        for (ServerConfigCatalog.Category category : categories) {
            maxEntryCount = Math.max(maxEntryCount, category.entries().size());
        }

        int innerNoteWidth = Math.max(20, mainWidth - 24);
        if (!loaded) {
            noteLines.addAll(ScreenUi.wrap(this.font, "Server config is not loaded - join a world to edit.", innerNoteWidth));
        }
        if (!scriptAddonPresent) {
            noteLines.addAll(ScreenUi.wrap(this.font,
                    "TaCZ Innovations scripts not detected or outdated - script-only sections are hidden.", innerNoteWidth));
        }
        int notesBlockHeight = noteLines.isEmpty() ? 0 : 4 + noteLines.size() * NOTE_LINE_HEIGHT;

        int rowsCapacity = 1;
        boolean reservePager = false;
        FooterPlan plan = planFooter(mainWidth, false, true);
        for (int pass = 0; pass < 4; pass++) {
            int rowsHeight = availHeight - CONTENT_TOP - notesBlockHeight - 4 - plan.height() - 8;
            rowsCapacity = Math.max(1, Math.min(8, rowsHeight / ROW_HEIGHT));
            boolean needPager = maxEntryCount > rowsCapacity;
            FooterPlan nextPlan = planFooter(mainWidth, needPager, true);
            boolean settled = needPager == reservePager && nextPlan.height() == plan.height();
            reservePager = needPager;
            plan = nextPlan;
            if (settled) {
                break;
            }
        }
        int finalRowsHeight = availHeight - CONTENT_TOP - notesBlockHeight - 4 - plan.height() - 8;
        rowsCapacity = Math.max(1, Math.min(8, finalRowsHeight / ROW_HEIGHT));
        boolean needPager = maxEntryCount > rowsCapacity;
        if (needPager != reservePager) {
            plan = planFooter(mainWidth, needPager, true);
        }
        maxVisibleRows = rowsCapacity;

        int naturalHeight = CONTENT_TOP + rowsCapacity * ROW_HEIGHT + notesBlockHeight + 4 + plan.height() + 8;
        panelHeight = Math.min(availHeight, Math.max(minHeightForTabs, naturalHeight));
        panelTop = (this.height - panelHeight) / 2;
        mainLeft = panelLeft + sidebarWidth;
        mainRight = panelLeft + panelWidth;
        int footerTop = panelTop + panelHeight - 8 - plan.height();
        notesTop = panelTop + CONTENT_TOP + rowsCapacity * ROW_HEIGHT + 4;

        addCategoryTabs();

        if (debugCategory) {
            layoutDebugContent(mainWidth, footerTop, plan.height());
            return;
        }

        List<ServerConfigCatalog.Entry> entries = categories.get(categoryIndex).entries();
        int entryCount = entries.size();
        pageCount = Math.max(1, (entryCount + rowsCapacity - 1) / rowsCapacity);
        if (page < 0) {
            page = 0;
        }
        if (page >= pageCount) {
            page = pageCount - 1;
        }

        addFooterButtons(plan, footerTop, mainWidth);
        int start = page * rowsCapacity;
        int end = Math.min(entryCount, start + rowsCapacity);
        for (int i = start; i < end; i++) {
            addEntryRow(i - start, entries.get(i), mainWidth);
        }
    }

    private void layoutDebugContent(int mainWidth, int footerTop, int footerHeight) {
        List<FormattedCharSequence> wrapped = ScreenUi.wrap(this.font,
                "Force-rebuilds the wildcard addon loot table for this world using the saved server config (single-player only). "
                        + "Takes ~10-15s (expect a brief freeze). New loot updates immediately; existing guns keep their serials.",
                Math.max(20, mainWidth - 24));
        int debugStartY = panelTop + CONTENT_TOP + 34;
        int maxDebugLines = Math.max(1, (notesTop - debugStartY - 4) / NOTE_LINE_HEIGHT);
        debugLines.addAll(wrapped.subList(0, Math.min(wrapped.size(), maxDebugLines)));

        boolean integratedServer = this.minecraft != null && this.minecraft.hasSingleplayerServer();
        int buttonWidth = Math.min(170, Math.max(80, mainWidth - 24));
        Button rebuild = Button.builder(Component.literal(ScreenUi.fitText(this.font, "Rebuild Wildcard Loot", buttonWidth - 8)), button -> {
            if (!integratedServer) {
                return;
            }
            try {
                WildcardContainerInjector.requestWildcardRebuild();
            } catch (Throwable ignored) {
            }
            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.displayClientMessage(
                        Component.literal("Wildcard loot rebuild requested (~10-15s freeze)."), false);
            }
        }).bounds(mainLeft + (mainWidth - buttonWidth) / 2, panelTop + CONTENT_TOP + 6, buttonWidth, 20).build();
        rebuild.active = loaded && this.minecraft != null && this.minecraft.player != null && integratedServer;
        rebuild.setTooltip(Tooltip.create(Component.literal(integratedServer
                ? "Forces a full wildcard loot rebuild now (~10-15s freeze). Requires a loaded world."
                : "Wildcard loot rebuild is only available in single-player (integrated server) sessions.")));
        addRenderableWidget(rebuild);

        int doneWidth = Math.min(80, Math.max(48, mainWidth - 12));
        int doneY = footerTop + Math.max(0, footerHeight - ScreenUi.BUTTON_HEIGHT);
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(mainLeft + (mainWidth - doneWidth) / 2, doneY, doneWidth, ScreenUi.BUTTON_HEIGHT).build());
    }

    private void addCategoryTabs() {
        int totalTabs = categories.size() + (scriptAddonPresent ? 1 : 0);
        int maxLabelWidth = Math.max(24, sidebarWidth - 24);
        for (int i = 0; i < totalTabs; i++) {
            int targetIndex = i;
            String label = i < categories.size() ? categories.get(i).label() : "Debug";
            int y = panelTop + CONTENT_TOP + i * 22;
            addRenderableWidget(Button.builder(Component.literal(ScreenUi.fitText(this.font, label, maxLabelWidth)), button -> {
                if (categoryIndex != targetIndex) {
                    categoryIndex = targetIndex;
                    page = 0;
                    rebuildWidgets();
                }
            }).bounds(panelLeft + 8, y, sidebarWidth - 16, 20).build());
        }
    }

    private FooterPlan planFooter(int mainWidth, boolean pagerNeeded, boolean resetNeeded) {
        int available = Math.max(60, mainWidth - 12);
        int gap = 6;
        List<FooterItem> items = new ArrayList<>();
        if (pagerNeeded) {
            items.add(new FooterItem(FooterKind.PAGER, Math.min(84, available)));
        }
        if (resetNeeded) {
            items.add(new FooterItem(FooterKind.RESET, Math.min(104, available)));
        }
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
                        final int pagerWidth = item.width();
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
                        Button reset = Button.builder(Component.literal(label), button -> {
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
                        }).bounds(x, y, item.width(), ScreenUi.BUTTON_HEIGHT).build();
                        reset.active = loaded;
                        addRenderableWidget(reset);
                    }
                    case DONE -> addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                            .bounds(x, y, item.width(), ScreenUi.BUTTON_HEIGHT).build());
                }
                x += item.width() + gap;
            }
        }
    }

    private void addEntryRow(int visualRow, ServerConfigCatalog.Entry entry, int mainWidth) {
        int rowY = panelTop + CONTENT_TOP + visualRow * ROW_HEIGHT;
        boolean isBoolean = entry.defaultValue() instanceof Boolean
                || Boolean.class.equals(entry.spec().getClazz());
        int controlWidth = isBoolean
                ? Math.min(TOGGLE_WIDTH, Math.max(38, mainWidth / 4))
                : Math.min(EDIT_WIDTH, Math.max(58, mainWidth / 3));
        int controlX = mainRight - 14 - controlWidth;
        int labelMaxWidth = Math.max(16, controlX - 8 - (mainLeft + 12));
        labelRows.add(new LabelRow(ScreenUi.fitText(this.font, entry.label(), labelMaxWidth), mainLeft + 12, rowY + 8));

        Object current = ServerConfigCatalog.readValue(entry);
        Button control;
        if (isBoolean) {
            boolean currentValue = Boolean.TRUE.equals(current);
            control = Button.builder(toggleLabel(currentValue), b -> {
                boolean next = !(Boolean) ServerConfigCatalog.readValue(entry);
                try {
                    ServerConfigEditing.setValue(entry.value(), next);
                    b.setMessage(toggleLabel(next));
                } catch (Throwable ignored) {
                }
            }).bounds(controlX, rowY + 3, controlWidth, ROW_BUTTON_HEIGHT).build();
        } else {
            control = Button.builder(Component.literal(ScreenUi.fitText(this.font, formatValue(current), controlWidth - 8)), b -> {
                if (loaded && this.minecraft != null) {
                    this.minecraft.setScreen(new ServerValueEditScreen(this, entry));
                }
            }).bounds(controlX, rowY + 3, controlWidth, ROW_BUTTON_HEIGHT).build();
        }
        control.active = loaded;
        if (ServerConfigCatalog.isLootAffecting(entry)) {
            control.setTooltip(Tooltip.create(Component.literal(
                    "New loot only. Applies on next world load (or use Debug > Rebuild Wildcard Loot).")));
        }
        addRenderableWidget(control);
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
            graphics.drawString(this.font, ScreenUi.fitText(this.font, message, Math.max(20, this.width - 16)),
                    (this.width - this.font.width(ScreenUi.fitText(this.font, message, Math.max(20, this.width - 16)))) / 2,
                    this.height / 2, 0xFFFFFF);
            for (Renderable renderable : this.renderables) {
                renderable.render(graphics, mouseX, mouseY, partialTick);
            }
            return;
        }

        graphics.fill(panelLeft - 2, panelTop - 2, panelLeft + panelWidth + 2, panelTop + panelHeight + 2, 0xFF000000);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xE0101010);
        graphics.fill(panelLeft, panelTop, panelLeft + sidebarWidth, panelTop + panelHeight, 0xE0181818);
        graphics.fill(mainLeft, panelTop + 6, mainLeft + 1, panelTop + panelHeight - 6, 0x40FFFFFF);

        String sidebarTitle = ScreenUi.fitText(this.font, "Categories", Math.max(10, sidebarWidth - 8));
        graphics.drawString(this.font, sidebarTitle,
                panelLeft + (sidebarWidth - this.font.width(sidebarTitle)) / 2, panelTop + 10, 0x9A9A9A);
        String titleText = ScreenUi.fitText(this.font, this.title.getString(), Math.max(20, panelWidth - sidebarWidth - 16));
        int mainWidth = panelWidth - sidebarWidth;
        graphics.drawString(this.font, titleText,
                mainLeft + (mainWidth - this.font.width(titleText)) / 2, panelTop + 10, 0xFFFFFF);
        String categoryTitle = debugCategory ? "Debug" : categories.get(categoryIndex).label();
        graphics.drawString(this.font, ScreenUi.fitText(this.font, categoryTitle, Math.max(20, mainWidth - 24)),
                mainLeft + 12, panelTop + 23, 0xFFD37F);

        int activeY = panelTop + CONTENT_TOP + categoryIndex * 22;
        graphics.fill(panelLeft + 4, activeY, panelLeft + 7, activeY + 20, 0xFF66CCFF);

        if (debugCategory) {
            int y = panelTop + CONTENT_TOP + 34;
            for (FormattedCharSequence line : debugLines) {
                graphics.drawString(this.font, line, mainLeft + 12, y, 0xA8A8A8);
                y += NOTE_LINE_HEIGHT;
            }
        }
        if (!noteLines.isEmpty()) {
            int y = notesTop;
            for (FormattedCharSequence line : noteLines) {
                graphics.drawString(this.font, line, mainLeft + 12, y, 0xC0A070);
                y += NOTE_LINE_HEIGHT;
            }
        }

        for (Renderable renderable : this.renderables) {
            renderable.render(graphics, mouseX, mouseY, partialTick);
        }

        for (LabelRow row : labelRows) {
            graphics.drawString(this.font, row.text(), row.x(), row.y(), 0xE8E8E8);
        }
        if (pageLabelX >= 0 && !debugCategory) {
            String pageText = (page + 1) + "/" + pageCount;
            String fitted = ScreenUi.fitText(this.font, pageText, pageLabelWidth);
            graphics.drawString(this.font, fitted,
                    pageLabelX + (pageLabelWidth - this.font.width(fitted)) / 2, pageLabelY, 0xC8C8C8);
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

    private enum FooterKind {
        PAGER, RESET, DONE
    }

    private record FooterItem(FooterKind kind, int width) {
    }

    private record FooterPlan(List<List<FooterItem>> rows, int height) {
    }
}
