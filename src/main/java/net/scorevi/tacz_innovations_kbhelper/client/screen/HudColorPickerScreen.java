package net.scorevi.tacz_innovations_kbhelper.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.scorevi.tacz_innovations_kbhelper.core.HudPalette;

import java.util.function.IntConsumer;

public class HudColorPickerScreen extends Screen {

    private final Screen parent;
    private final boolean allowAlpha;
    private final IntConsumer onApply;

    private int alpha;
    private int red;
    private int green;
    private int blue;
    private boolean updatingControls;
    private Component errorMessage;

    private EditBox hexBox;
    private HudColorChannelSlider redSlider;
    private HudColorChannelSlider greenSlider;
    private HudColorChannelSlider blueSlider;
    private HudColorChannelSlider alphaSlider;

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int previewTop;
    private int previewHeight = 36;
    private int hexRowTop;
    private int errorRowTop;
    private int innerLeft;
    private int innerWidth;

    public HudColorPickerScreen(Screen parent, Component title, int initialArgb, boolean allowAlpha,
                                IntConsumer onApply) {
        super(title);
        this.parent = parent;
        this.allowAlpha = allowAlpha;
        this.onApply = onApply;
        this.alpha = allowAlpha ? ((initialArgb >>> 24) & 0xFF) : 0xFF;
        this.red = (initialArgb >>> 16) & 0xFF;
        this.green = (initialArgb >>> 8) & 0xFF;
        this.blue = initialArgb & 0xFF;
    }

    @Override
    protected void init() {
        int outer = ScreenUi.OUTER_MARGIN;
        int availHeight = Math.max(120, this.height - outer * 2);
        this.panelWidth = ScreenUi.panelWidth(this.width, 320);
        int sliderCount = allowAlpha ? 4 : 3;
        this.panelLeft = (this.width - panelWidth) / 2;
        this.previewTop = 32;
        this.previewHeight = 36;
        int slidersTop = previewTop + previewHeight + 10;
        int hexRelativeTop = slidersTop + sliderCount * 22 + 6;
        int errorRelativeTop = hexRelativeTop + 22;
        int buttonsRelativeTop = errorRelativeTop + 14;
        int naturalHeight = buttonsRelativeTop + 20 + 12;
        if (naturalHeight > availHeight) {
            int excess = naturalHeight - availHeight;
            previewHeight = Math.max(16, previewHeight - excess);
            slidersTop = previewTop + previewHeight + 10;
            hexRelativeTop = slidersTop + sliderCount * 22 + 6;
            errorRelativeTop = hexRelativeTop + 22;
            buttonsRelativeTop = errorRelativeTop + 14;
            naturalHeight = buttonsRelativeTop + 20 + 12;
        }
        this.hexRowTop = hexRelativeTop;
        this.errorRowTop = errorRelativeTop;
        this.panelHeight = Math.min(availHeight, naturalHeight);
        this.panelTop = (this.height - panelHeight) / 2;

        innerLeft = panelLeft + 16;
        innerWidth = Math.max(40, panelWidth - 32);
        int sliderY = panelTop + slidersTop;

        redSlider = new HudColorChannelSlider(innerLeft, sliderY, innerWidth, 20, "R", red, value -> {
            if (updatingControls) {
                return;
            }
            red = value;
            onChannelChanged();
        });
        addRenderableWidget(redSlider);
        sliderY += 22;

        greenSlider = new HudColorChannelSlider(innerLeft, sliderY, innerWidth, 20, "G", green, value -> {
            if (updatingControls) {
                return;
            }
            green = value;
            onChannelChanged();
        });
        addRenderableWidget(greenSlider);
        sliderY += 22;

        blueSlider = new HudColorChannelSlider(innerLeft, sliderY, innerWidth, 20, "B", blue, value -> {
            if (updatingControls) {
                return;
            }
            blue = value;
            onChannelChanged();
        });
        addRenderableWidget(blueSlider);
        sliderY += 22;

        if (allowAlpha) {
            alphaSlider = new HudColorChannelSlider(innerLeft, sliderY, innerWidth, 20, "A", alpha, value -> {
                if (updatingControls) {
                    return;
                }
                alpha = value;
                onChannelChanged();
            });
            addRenderableWidget(alphaSlider);
        }

        hexBox = new EditBox(this.font, innerLeft + 30, panelTop + hexRowTop, innerWidth - 30, 18,
                Component.literal("Hex color"));
        hexBox.setMaxLength(9);
        hexBox.setValue(formatHex());
        hexBox.setResponder(this::onHexChanged);
        addRenderableWidget(hexBox);

        int buttonsY = panelTop + errorRowTop + 14;
        int buttonWidth = Math.min(78, Math.max(48, (innerWidth - 6) / 2));
        addRenderableWidget(Button.builder(Component.literal("Apply"), button -> applyFromHexBox())
                .bounds(panelLeft + panelWidth / 2 - buttonWidth - 3, buttonsY, buttonWidth, 20)
                .build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), button -> onClose())
                .bounds(panelLeft + panelWidth / 2 + 3, buttonsY, buttonWidth, 20)
                .build());
    }

    private void onChannelChanged() {
        errorMessage = null;
        if (hexBox == null) {
            return;
        }
        updatingControls = true;
        hexBox.setValue(formatHex());
        updatingControls = false;
    }

    private void onHexChanged(String text) {
        if (updatingControls) {
            return;
        }
        Integer parsed = parseHexInput(text);
        if (parsed == null) {
            return;
        }
        errorMessage = null;
        updatingControls = true;
        if (!isSixHexDigits(text)) {
            alpha = (parsed >>> 24) & 0xFF;
        }
        red = (parsed >>> 16) & 0xFF;
        green = (parsed >>> 8) & 0xFF;
        blue = parsed & 0xFF;
        if (redSlider != null) {
            redSlider.setChannelValue(red);
            greenSlider.setChannelValue(green);
            blueSlider.setChannelValue(blue);
            if (alphaSlider != null) {
                alphaSlider.setChannelValue(alpha);
            }
        }
        updatingControls = false;
    }

    private void applyFromHexBox() {
        Integer parsed = parseHexInput(hexBox.getValue());
        if (parsed == null) {
            errorMessage = Component.literal(allowAlpha
                    ? "Invalid hex. Use #RRGGBB or #AARRGGBB."
                    : "Invalid hex. Use #RRGGBB.");
            return;
        }
        int result;
        if (!allowAlpha) {
            result = 0xFF000000 | (parsed & 0xFFFFFF);
        } else if (isSixHexDigits(hexBox.getValue())) {
            result = (alpha & 0xFF) << 24 | (parsed & 0xFFFFFF);
        } else {
            result = parsed;
        }
        onApply.accept(result);
        onClose();
    }

    private static boolean isSixHexDigits(String text) {
        if (text == null) {
            return false;
        }
        String trimmed = text.trim();
        if (trimmed.startsWith("#")) {
            trimmed = trimmed.substring(1);
        }
        return trimmed.length() == 6;
    }

    private Integer parseHexInput(String text) {
        Integer parsed = HudPalette.parseColor(text);
        if (parsed == null) {
            return null;
        }
        if (!allowAlpha) {
            return 0xFF000000 | (parsed & 0xFFFFFF);
        }
        return parsed;
    }

    private int currentArgb() {
        int a = allowAlpha ? alpha : 0xFF;
        return (a << 24) | (red << 16) | (green << 8) | blue;
    }

    private String formatHex() {
        if (allowAlpha) {
            return String.format("#%02X%02X%02X%02X", alpha, red, green, blue);
        }
        return String.format("#%02X%02X%02X", red, green, blue);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        graphics.fill(panelLeft - 2, panelTop - 2, panelLeft + panelWidth + 2, panelTop + panelHeight + 2, 0xFF000000);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xE0101010);

        String titleText = ScreenUi.fitText(this.font, this.title.getString(), Math.max(20, panelWidth - 16));
        graphics.drawString(this.font, titleText,
                panelLeft + (panelWidth - this.font.width(titleText)) / 2, panelTop + 10, 0xFFFFFF);

        int previewLeft = panelLeft + 16;
        int previewWidth = Math.max(20, panelWidth - 32);
        int previewY = panelTop + previewTop;
        graphics.fill(previewLeft - 1, previewY - 1, previewLeft + previewWidth + 1, previewY + previewHeight + 1, 0xFF000000);
        ColorPreviewRenderer.drawCheckerboard(graphics, previewLeft, previewY, previewWidth, previewHeight, 6);
        graphics.fill(previewLeft, previewY, previewLeft + previewWidth, previewY + previewHeight, currentArgb());
        if (!allowAlpha) {
            String sample = "Sample 0123";
            if (this.font.width(sample) <= previewWidth - 4) {
                int sampleX = previewLeft + (previewWidth - this.font.width(sample)) / 2;
                int sampleY = previewY + Math.max(2, (previewHeight - 8) / 2);
                graphics.drawString(this.font, sample, sampleX, sampleY, currentArgb(), false);
            }
        }

        graphics.drawString(this.font, "Hex", panelLeft + 16, panelTop + hexRowTop + 5, 0xA0A0A0);
        if (errorMessage != null) {
            graphics.drawString(this.font, ScreenUi.fitText(this.font, errorMessage.getString(), innerWidth),
                    innerLeft, panelTop + errorRowTop, 0xFF5555);
        }

        for (Renderable renderable : this.renderables) {
            renderable.render(graphics, mouseX, mouseY, partialTick);
        }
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
