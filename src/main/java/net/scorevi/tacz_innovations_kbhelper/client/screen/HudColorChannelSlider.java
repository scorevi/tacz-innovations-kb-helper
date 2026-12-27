package net.scorevi.tacz_innovations_kbhelper.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;

public class HudColorChannelSlider extends AbstractSliderButton {

    private final String label;
    private final IntConsumer onChange;
    private int channelValue;

    public HudColorChannelSlider(int x, int y, int width, int height, String label, int initialValue,
                                 IntConsumer onChange) {
        super(x, y, width, height, Component.empty(), clamp(initialValue) / 255.0);
        this.label = label;
        this.onChange = onChange;
        this.channelValue = clamp(initialValue);
        updateMessage();
    }

    public void setChannelValue(int value) {
        int clamped = clamp(value);
        this.channelValue = clamped;
        this.value = clamped / 255.0;
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        setMessage(Component.literal(label + ": " + channelValue));
    }

    @Override
    protected void applyValue() {
        int next = (int) Math.round(this.value * 255.0);
        if (next != channelValue) {
            channelValue = next;
            updateMessage();
            onChange.accept(next);
        }
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
