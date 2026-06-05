package com.ultimatecustomcrosshair.screen.widget;

import com.ultimatecustomcrosshair.data.CrosshairPresets;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;

public class PresetListWidget extends AlwaysSelectedEntryListWidget<PresetListWidget.PresetEntry> {
    private final PresetSelectionCallback callback;

    public PresetListWidget(MinecraftClient client, int width, int height, int y, int itemHeight, PresetSelectionCallback callback) {
        super(client, width, height, y, itemHeight);
        this.callback = callback;

        for (CrosshairPresets preset : CrosshairPresets.values()) {
            addEntry(new PresetEntry(preset));
        }
    }

    @Override
    public int getRowWidth() {
        return this.width - 20;
    }

    @Override
    protected int getScrollbarX() {
        return this.getX() + this.width - 6;
    }

    public class PresetEntry extends Entry<PresetEntry> {
        private final CrosshairPresets preset;

        public PresetEntry(CrosshairPresets preset) {
            this.preset = preset;
        }

        @Override
        public void render(DrawContext context, int index, int y, boolean hovered, float tickDelta) {
            int x = PresetListWidget.this.getRowLeft();
            int entryWidth = PresetListWidget.this.getRowWidth();
            int entryHeight = PresetListWidget.this.itemHeight;

            if (hovered) {
                context.fill(x, y, x + entryWidth, y + entryHeight, 0x80FFFFFF);
            }

            context.drawText(
                    MinecraftClient.getInstance().textRenderer,
                    Text.literal(preset.getDisplayName()),
                    x + 5,
                    y + (entryHeight - 8) / 2,
                    0xFFFFFF,
                    false
            );

            int previewX = x + entryWidth - 20;
            int previewY = y + 2;
            boolean[][] pattern = preset.getPattern();

            for (int px = 0; px < 15; px++) {
                for (int py = 0; py < 15; py++) {
                    if (pattern[px][py]) {
                        context.fill(previewX + px, previewY + py,
                                previewX + px + 1, previewY + py + 1,
                                0xFFFFFFFF);
                    }
                }
            }
        }

        @Override
        public boolean mouseClicked(Click click, boolean doubled) {
            if (click.button() == 0) {
                PresetListWidget.this.setSelected(this);
                callback.onPresetSelected(preset);
                return true;
            }
            return false;
        }

        @Override
        public Text getNarration() {
            return Text.literal(preset.getDisplayName());
        }
    }

    @FunctionalInterface
    public interface PresetSelectionCallback {
        void onPresetSelected(CrosshairPresets preset);
    }
}