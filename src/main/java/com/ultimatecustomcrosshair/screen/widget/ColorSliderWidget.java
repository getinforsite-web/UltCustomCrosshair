package com.ultimatecustomcrosshair.screen.widget;

import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

public class ColorSliderWidget extends SliderWidget {
    private final String label;
    private final Consumer<Integer> onChange;

    public ColorSliderWidget(int x, int y, int width, int height, String label, int initialValue, Consumer<Integer> onChange) {
        super(x, y, width, height, Text.literal(label + ": " + initialValue), initialValue / 255.0);
        this.label = label;
        this.onChange = onChange;
        this.updateMessage();
    }

    @Override
    protected void updateMessage() {
        int value = (int)(this.value * 255);
        setMessage(Text.literal(label + ": " + value));
    }

    @Override
    protected void applyValue() {
        int value = (int)(this.value * 255);
        onChange.accept(value);
    }

    public void setValue(int newValue) {
        this.value = newValue / 255.0;
        updateMessage();
    }

    public int getIntValue() {
        return (int)(this.value * 255);
    }
}