package net.scorevi.tacz_innovations_kbhelper.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.scorevi.tacz_innovations_kbhelper.config.ServerConfigEditing;
import net.scorevi.tacz_innovations_kbhelper.config.ServerConfigValidation;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class ServerValueEditScreen extends Screen {

    private final Screen parent;
    private final ServerConfigCatalog.Entry entry;

    private EditBox valueBox;
    private Component errorMessage;
    private List<FormattedCharSequence> commentLines = List.of();
    private List<FormattedCharSequence> hintLines = List.of();
    private List<FormattedCharSequence> noticeLines = List.of();
    private boolean lootAffecting;
    private int innerWidth;

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int commentTop;
    private int hintY;
    private int noticeY = -1;
    private int fieldY;
    private int errorY;

    public ServerValueEditScreen(Screen parent, ServerConfigCatalog.Entry entry) {
        super(Component.literal(entry.label()));
        this.parent = parent;
        this.entry = entry;
    }

    @Override
    protected void init() {
        int outer = ScreenUi.OUTER_MARGIN;
        int availHeight = Math.max(120, this.height - outer * 2);
        panelWidth = ScreenUi.panelWidth(this.width, 360);
        innerWidth = Math.max(40, panelWidth - 32);
        lootAffecting = ServerConfigCatalog.isLootAffecting(entry);
        noticeY = -1;

        String comment = entry.comment();
        if (comment != null && !comment.isEmpty()) {
            commentLines = ScreenUi.wrap(this.font, comment, innerWidth);
            if (commentLines.size() > 5) {
                commentLines = commentLines.subList(0, 5);
            }
        } else {
            commentLines = List.of();
        }
        hintLines = ScreenUi.wrap(this.font, hintText(), innerWidth);
        if (lootAffecting) {
            noticeLines = ScreenUi.wrap(this.font,
                    "New loot only; existing guns keep their serial. Applies on next world load (or Debug > Rebuild).",
                    innerWidth);
        } else {
            noticeLines = List.of();
        }

        int fixedWithoutComments = 26 + 4 + hintLines.size() * 10 + 2
                + noticeLines.size() * 10 + (noticeLines.isEmpty() ? 0 : 2)
                + 20 + 11 + 2 + 20 + 10;
        int maxCommentLines = Math.max(0, (availHeight - fixedWithoutComments) / 10);
        if (commentLines.size() > maxCommentLines) {
            commentLines = commentLines.subList(0, maxCommentLines);
        }

        int relativeY = 26;
        commentTop = relativeY;
        relativeY += commentLines.size() * 10 + (commentLines.isEmpty() ? 0 : 4);
        hintY = relativeY;
        relativeY += Math.max(1, hintLines.size()) * 10 + 2;
        if (!noticeLines.isEmpty()) {
            noticeY = relativeY;
            relativeY += noticeLines.size() * 10 + 2;
        }
        fieldY = relativeY;
        relativeY += 20;
        errorY = relativeY;
        relativeY += 11;
        int buttonsY = relativeY + 2;
        panelHeight = Math.min(availHeight, buttonsY + 20 + 10);

        panelLeft = (this.width - panelWidth) / 2;
        panelTop = (this.height - panelHeight) / 2;

        valueBox = new EditBox(this.font, panelLeft + 16, panelTop + fieldY, innerWidth, 18,
                Component.literal(entry.label()));
        valueBox.setMaxLength(256);
        valueBox.setValue(formatValue(ServerConfigCatalog.readValue(entry)));
        addRenderableWidget(valueBox);

        int buttonWidth = Math.min(78, Math.max(48, (innerWidth - 6) / 2));
        addRenderableWidget(Button.builder(Component.literal("Apply"), button -> applyFromField())
                .bounds(panelLeft + panelWidth / 2 - buttonWidth - 3, panelTop + buttonsY, buttonWidth, 20)
                .build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> onClose())
                .bounds(panelLeft + panelWidth / 2 + 3, panelTop + buttonsY, buttonWidth, 20)
                .build());
    }

    private void applyFromField() {
        Object parsed;
        try {
            parsed = parseInput(valueBox.getValue());
            parsed = ServerConfigValidation.validateAndNormalize(entry.value(), parsed);
        } catch (IllegalArgumentException e) {
            errorMessage = Component.literal(e.getMessage());
            return;
        }
        try {
            ServerConfigEditing.setValue(entry.value(), parsed);
            onClose();
        } catch (Throwable t) {
            errorMessage = Component.literal("Could not save value. Check the log.");
        }
    }

    private Object parseInput(String raw) {
        String text = raw.trim();
        Object defaultValue = entry.defaultValue();
        Class<?> type = defaultValue != null ? defaultValue.getClass() : entry.spec().getClazz();
        if (type == Integer.class || type == int.class) {
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid integer.");
            }
        }
        if (type == Long.class || type == long.class) {
            try {
                return Long.parseLong(text);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid integer.");
            }
        }
        if (type == Double.class || type == double.class) {
            double value;
            try {
                value = Double.parseDouble(text);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid number.");
            }
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Number must be finite.");
            }
            return value;
        }
        if (type == Float.class || type == float.class) {
            float value;
            try {
                value = Float.parseFloat(text);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid number.");
            }
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException("Number must be finite.");
            }
            return value;
        }
        return text;
    }

    private static String formatValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private String hintText() {
        StringBuilder hint = new StringBuilder("Default: ").append(formatValue(entry.defaultValue()));
        if (entry.min() != null && entry.max() != null) {
            hint.append("   Range: ").append(entry.min()).append("..").append(entry.max());
            java.util.List<String> path = entry.value().getPath();
            String key = path.isEmpty() ? "" : path.get(path.size() - 1);
            if ("bonusPercentMin".equals(key) || "bonusPercentMax".equals(key) || "chance".equals(key)) {
                hint.append("   (0.02 = 2%)");
            }
        } else {
            String constraint = ServerConfigValidation.labelConstraintHint(entry.value().getPath());
            if (!constraint.isEmpty()) {
                hint.append("   ").append(constraint);
            }
        }
        return hint.toString();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        graphics.fill(panelLeft - 2, panelTop - 2, panelLeft + panelWidth + 2, panelTop + panelHeight + 2, 0xFF000000);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xE0101010);

        String titleText = ScreenUi.fitText(this.font, this.title.getString(), Math.max(20, panelWidth - 16));
        graphics.drawString(this.font, titleText,
                panelLeft + (panelWidth - this.font.width(titleText)) / 2, panelTop + 10, 0xFFFFFF);

        int y = panelTop + commentTop;
        for (FormattedCharSequence line : commentLines) {
            graphics.drawString(this.font, line, panelLeft + 16, y, 0xA8A8A8);
            y += 10;
        }
        y = panelTop + hintY;
        for (FormattedCharSequence line : hintLines) {
            graphics.drawString(this.font, line, panelLeft + 16, y, 0x8FB8D8);
            y += 10;
        }
        if (noticeY >= 0) {
            y = panelTop + noticeY;
            for (FormattedCharSequence line : noticeLines) {
                graphics.drawString(this.font, line, panelLeft + 16, y, 0xFFB060);
                y += 10;
            }
        }
        if (errorMessage != null) {
            graphics.drawString(this.font, ScreenUi.fitText(this.font, errorMessage.getString(), innerWidth),
                    panelLeft + 16, panelTop + errorY, 0xFF5555);
        }

        for (Renderable renderable : this.renderables) {
            renderable.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            applyFromField();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
