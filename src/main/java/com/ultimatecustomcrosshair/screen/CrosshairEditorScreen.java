package com.ultimatecustomcrosshair.screen;

import com.ultimatecustomcrosshair.data.CrosshairConfig;
import com.ultimatecustomcrosshair.data.CrosshairData;
import com.ultimatecustomcrosshair.data.CrosshairPresets;
import com.ultimatecustomcrosshair.screen.widget.PixelGridWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;

public class CrosshairEditorScreen extends Screen {
    private final Screen parent;
    private CrosshairData workingCopy;

    private PixelGridWidget pixelGrid;
    private ButtonWidget presetsButton;
    private ButtonWidget creatorButton;
    private ButtonWidget settingsButton;

    private int red, green, blue;
    private float scale = 1.0f;
    private float opacity = 1.0f;

    private enum Tab { PRESETS, CREATOR, SETTINGS }
    private Tab currentTab = Tab.CREATOR;

    private boolean draggingRed = false;
    private boolean draggingGreen = false;
    private boolean draggingBlue = false;
    private boolean draggingScale = false;
    private boolean draggingOpacity = false;

    private int presetScrollOffset = 0;
    private int settingsScrollOffset = 0;
    private static final int MAX_PRESETS_VISIBLE = 8;

    public CrosshairEditorScreen(Screen parent) {
        super(Text.literal("Crosshair Editor"));
        this.parent = parent;
        this.workingCopy = new CrosshairData(CrosshairConfig.getActiveCrosshair());
        this.red = workingCopy.getRed();
        this.green = workingCopy.getGreen();
        this.blue = workingCopy.getBlue();
        this.scale = workingCopy.getScale();
        this.opacity = workingCopy.getOpacity();
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        presetsButton = this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Presets"),
                btn -> switchTab(Tab.PRESETS)
        ).dimensions(10, 10, 80, 20).build());

        creatorButton = this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Creator"),
                btn -> switchTab(Tab.CREATOR)
        ).dimensions(95, 10, 80, 20).build());

        settingsButton = this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Settings"),
                btn -> switchTab(Tab.SETTINGS)
        ).dimensions(180, 10, 80, 20).build());

        pixelGrid = new PixelGridWidget(centerX - 90, centerY - 90, workingCopy.getPixelGrid());
        this.addDrawableChild(pixelGrid);

        int buttonY = this.height - 35;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Clear Grid"),
                btn -> clearGrid()
        ).dimensions(centerX - 155, buttonY, 100, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Save"),
                btn -> save()
        ).dimensions(centerX - 50, buttonY, 100, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Cancel"),
                btn -> close()
        ).dimensions(centerX + 55, buttonY, 100, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(workingCopy.isEnabled() ? "✓ Enabled" : "✗ Disabled"),
                btn -> {
                    workingCopy.setEnabled(!workingCopy.isEnabled());
                    btn.setMessage(Text.literal(workingCopy.isEnabled() ? "✓ Enabled" : "✗ Disabled"));
                }
        ).dimensions(this.width - 110, 10, 100, 20).build());

        updateTabButtonStates();
    }

    private void switchTab(Tab tab) {
        currentTab = tab;
        presetScrollOffset = 0;
        settingsScrollOffset = 0;
        updateTabButtonStates();
    }

    private void updateTabButtonStates() {
        presetsButton.active = currentTab != Tab.PRESETS;
        creatorButton.active = currentTab != Tab.CREATOR;
        settingsButton.active = currentTab != Tab.SETTINGS;
        pixelGrid.visible = currentTab == Tab.CREATOR;
    }

    private void applyPreset(CrosshairPresets preset) {
        workingCopy.setPixelGrid(preset.getPattern());
        if (pixelGrid != null) {
            pixelGrid.setGrid(preset.getPattern());
        }
    }

    private void clearGrid() {
        workingCopy.clear();
        if (pixelGrid != null) {
            pixelGrid.clearGrid();
        }
    }

    private void save() {
        if (pixelGrid != null) {
            workingCopy.setPixelGrid(pixelGrid.getGrid());
        }
        workingCopy.setRGB(red, green, blue);
        workingCopy.setScale(scale);
        workingCopy.setOpacity(opacity);
        CrosshairConfig.setActiveCrosshair(workingCopy);
        CrosshairConfig.save();
        close();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xC0101010);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
                40,
                0xFFFFFF
        );

        switch (currentTab) {
            case PRESETS -> renderPresetsTab(context, mouseX, mouseY);
            case CREATOR -> renderCreatorTab(context, mouseX, mouseY);
            case SETTINGS -> renderSettingsTab(context, mouseX, mouseY);
        }

        drawPreview(context);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    private void renderPresetsTab(DrawContext context, int mouseX, int mouseY) {
        int centerX = this.width / 2;
        int startY = 80;
        int boxWidth = 300;
        int boxHeight = this.height - startY - 60;
        int boxX = centerX - boxWidth / 2;

        context.fill(boxX, startY, boxX + boxWidth, startY + boxHeight, 0xDD000000);
        drawBorder(context, boxX, startY, boxWidth, boxHeight, 0xFFFFFFFF);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Choose a Preset"),
                centerX,
                startY + 10,
                0xFFFFFF
        );

        CrosshairPresets[] presets = CrosshairPresets.values();
        int listStartY = startY + 35;
        int itemHeight = 25;
        int maxVisibleItems = Math.min(MAX_PRESETS_VISIBLE, (boxHeight - 45) / itemHeight);

        for (int i = presetScrollOffset; i < Math.min(presets.length, presetScrollOffset + maxVisibleItems); i++) {
            int y = listStartY + (i - presetScrollOffset) * itemHeight;

            if (y + itemHeight > startY + boxHeight - 5) {
                break;
            }

            CrosshairPresets preset = presets[i];
            boolean hovered = mouseX >= boxX + 10 && mouseX <= boxX + boxWidth - 10 &&
                    mouseY >= y && mouseY <= y + itemHeight - 2;

            int bgColor = hovered ? 0x80FFFFFF : 0x40FFFFFF;
            context.fill(boxX + 10, y, boxX + boxWidth - 10, y + itemHeight - 2, bgColor);

            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    Text.literal(preset.getDisplayName()),
                    centerX - 50,
                    y + 8,
                    hovered ? 0xFFFFFF00 : 0xFFFFFFFF
            );

            drawMiniCrosshair(context, centerX + 100, y + 12, preset.getPattern(), 0xFFFFFFFF);
        }

        if (presetScrollOffset > 0) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    Text.literal("▲ Scroll Up"),
                    centerX,
                    startY + 20,
                    0xFFFFFF00
            );
        }

        if (presetScrollOffset + maxVisibleItems < presets.length) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    Text.literal("▼ Scroll Down"),
                    centerX,
                    startY + boxHeight - 15,
                    0xFFFFFF00
            );
        }

        String counter = String.format("Showing %d-%d of %d",
                presetScrollOffset + 1,
                Math.min(presetScrollOffset + maxVisibleItems, presets.length),
                presets.length);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(counter),
                centerX,
                startY + boxHeight - 30,
                0xFFAAAAAA
        );
    }

    private void renderCreatorTab(DrawContext context, int mouseX, int mouseY) {
        int centerX = this.width / 2;

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Click cells to toggle pixels"),
                centerX,
                60,
                0xFFFFFF00
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Red center = crosshair center"),
                centerX,
                this.height - 65,
                0xFFFF5555
        );
    }

    private void renderSettingsTab(DrawContext context, int mouseX, int mouseY) {
        int centerX = this.width / 2;
        int startY = 80;
        int boxWidth = 320;
        int boxHeight = this.height - startY - 60;
        int boxX = centerX - boxWidth / 2;

        context.fill(boxX, startY, boxX + boxWidth, startY + boxHeight, 0xDD000000);
        drawBorder(context, boxX, startY, boxWidth, boxHeight, 0xFFFFFFFF);

        context.enableScissor(boxX, startY, boxX + boxWidth, startY + boxHeight);

        int contentY = startY + 10 - settingsScrollOffset;

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Customize Appearance"),
                centerX,
                contentY,
                0xFFFFFF
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("═══ Color ═══"),
                centerX,
                contentY + 30,
                0xFFFFAA00
        );

        drawSlider(context, centerX - 100, contentY + 50, 200, 20, "Red", red, 0xFF0000);
        drawSlider(context, centerX - 100, contentY + 80, 200, 20, "Green", green, 0x00FF00);
        drawSlider(context, centerX - 100, contentY + 110, 200, 20, "Blue", blue, 0x0000FF);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("═══ Display ═══"),
                centerX,
                contentY + 150,
                0xFFFFAA00
        );

        drawFloatSlider(context, centerX - 100, contentY + 170, 200, 20, "Scale", scale, 0.5f, 3.0f);
        drawFloatSlider(context, centerX - 100, contentY + 200, 200, 20, "Opacity", opacity, 0.0f, 1.0f);

        context.disableScissor();

        int totalContentHeight = 230;
        int maxScroll = Math.max(0, totalContentHeight - boxHeight + 20);

        if (settingsScrollOffset > 0) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    Text.literal("▲ Scroll Up"),
                    centerX,
                    startY + 5,
                    0xFFFFFF00
            );
        }

        if (settingsScrollOffset < maxScroll) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    Text.literal("▼ Scroll Down"),
                    centerX,
                    startY + boxHeight - 15,
                    0xFFFFFF00
            );
        }
    }

    private static void drawBorder(DrawContext context, int x, int y, int width, int height, int color) {
        context.fill(x,             y,              x + width,     y + 1,          color);
        context.fill(x,             y + height - 1, x + width,     y + height,     color);
        context.fill(x,             y,              x + 1,         y + height,     color);
        context.fill(x + width - 1, y,              x + width,     y + height,     color);
    }

    private void drawSlider(DrawContext context, int x, int y, int width, int height, String label, int value, int color) {
        context.fill(x, y, x + width, y + height, 0xFF000000);
        int fillWidth = (int)((value / 255.0) * width);
        context.fill(x, y, x + fillWidth, y + height, color | 0x80000000);
        drawBorder(context, x, y, width, height, 0xFFFFFFFF);
        String text = label + ": " + value;
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(text),
                x + width / 2,
                y + 6,
                0xFFFFFF
        );
    }

    private void drawFloatSlider(DrawContext context, int x, int y, int width, int height, String label, float value, float min, float max) {
        context.fill(x, y, x + width, y + height, 0xFF000000);
        float percent = (value - min) / (max - min);
        int fillWidth = (int)(percent * width);
        context.fill(x, y, x + fillWidth, y + height, 0x8000AAFF);
        drawBorder(context, x, y, width, height, 0xFFFFFFFF);
        String text = String.format("%s: %.2f", label, value);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(text),
                x + width / 2,
                y + 6,
                0xFFFFFF
        );
    }

    private void drawMiniCrosshair(DrawContext context, int centerX, int centerY, boolean[][] grid, int color) {
        for (int x = 0; x < 15; x++) {
            for (int y = 0; y < 15; y++) {
                if (grid[x][y]) {
                    int drawX = centerX - 7 + x;
                    int drawY = centerY - 7 + y;
                    context.fill(drawX, drawY, drawX + 1, drawY + 1, color);
                }
            }
        }
    }

    private void drawPreview(DrawContext context) {
        int previewX = this.width - 80;
        int previewY = 50;
        int size = 60;

        context.fill(previewX - size/2, previewY - 10, previewX + size/2, previewY + size + 10, 0xDD000000);
        drawBorder(context, previewX - size/2, previewY - 10, size, size + 20, 0xFFFFFFFF);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Preview"),
                previewX,
                previewY - 5,
                0xFFFFAA00
        );

        boolean[][] grid = pixelGrid != null ? pixelGrid.getGrid() : workingCopy.getPixelGrid();
        int color = ((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF);
        int alphaColor = ((int)(opacity * 255) << 24) | color;

        int scaledSize = (int)(15 * Math.min(scale, 2.0f));
        drawScaledCrosshair(context, previewX, previewY + 25, grid, alphaColor, scaledSize);
    }

    private void drawScaledCrosshair(DrawContext context, int centerX, int centerY, boolean[][] grid, int color, int size) {
        float pixelSize = size / 15.0f;
        for (int x = 0; x < 15; x++) {
            for (int y = 0; y < 15; y++) {
                if (grid[x][y]) {
                    int drawX = (int)(centerX - size/2 + x * pixelSize);
                    int drawY = (int)(centerY - size/2 + y * pixelSize);
                    int drawX2 = (int)(drawX + pixelSize);
                    int drawY2 = (int)(drawY + pixelSize);
                    context.fill(drawX, drawY, drawX2, drawY2, color);
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();

        if (button == 0 && currentTab == Tab.PRESETS) {
            int centerX = this.width / 2;
            int startY = 80;
            int boxWidth = 300;
            int boxHeight = this.height - startY - 60;
            int boxX = centerX - boxWidth / 2;
            int listStartY = startY + 35;
            int itemHeight = 25;

            CrosshairPresets[] presets = CrosshairPresets.values();
            int maxVisibleItems = Math.min(MAX_PRESETS_VISIBLE, (boxHeight - 45) / itemHeight);

            for (int i = presetScrollOffset; i < Math.min(presets.length, presetScrollOffset + maxVisibleItems); i++) {
                int y = listStartY + (i - presetScrollOffset) * itemHeight;

                if (y + itemHeight > startY + boxHeight - 5) {
                    break;
                }

                if (mouseX >= boxX + 10 && mouseX <= boxX + boxWidth - 10 &&
                        mouseY >= y && mouseY <= y + itemHeight - 2) {
                    applyPreset(presets[i]);
                    return true;
                }
            }
        }

        if (button == 0 && currentTab == Tab.SETTINGS) {
            int centerX = this.width / 2;
            int startY = 80;
            int contentY = startY + 10 - settingsScrollOffset;

            if (isInSlider(mouseX, mouseY, centerX - 100, contentY + 50, 200, 20)) {
                draggingRed = true;
                updateSliderValue(mouseX, centerX - 100, 200, v -> red = v);
                return true;
            }
            if (isInSlider(mouseX, mouseY, centerX - 100, contentY + 80, 200, 20)) {
                draggingGreen = true;
                updateSliderValue(mouseX, centerX - 100, 200, v -> green = v);
                return true;
            }
            if (isInSlider(mouseX, mouseY, centerX - 100, contentY + 110, 200, 20)) {
                draggingBlue = true;
                updateSliderValue(mouseX, centerX - 100, 200, v -> blue = v);
                return true;
            }
            if (isInSlider(mouseX, mouseY, centerX - 100, contentY + 170, 200, 20)) {
                draggingScale = true;
                updateFloatSliderValue(mouseX, centerX - 100, 200, 0.5f, 3.0f, v -> scale = v);
                return true;
            }
            if (isInSlider(mouseX, mouseY, centerX - 100, contentY + 200, 200, 20)) {
                draggingOpacity = true;
                updateFloatSliderValue(mouseX, centerX - 100, 200, 0.0f, 1.0f, v -> opacity = v);
                return true;
            }
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        double mouseX = click.x();

        if (currentTab == Tab.SETTINGS) {
            int centerX = this.width / 2;

            if (draggingRed) {
                updateSliderValue(mouseX, centerX - 100, 200, v -> red = v);
                return true;
            }
            if (draggingGreen) {
                updateSliderValue(mouseX, centerX - 100, 200, v -> green = v);
                return true;
            }
            if (draggingBlue) {
                updateSliderValue(mouseX, centerX - 100, 200, v -> blue = v);
                return true;
            }
            if (draggingScale) {
                updateFloatSliderValue(mouseX, centerX - 100, 200, 0.5f, 3.0f, v -> scale = v);
                return true;
            }
            if (draggingOpacity) {
                updateFloatSliderValue(mouseX, centerX - 100, 200, 0.0f, 1.0f, v -> opacity = v);
                return true;
            }
        }

        return super.mouseDragged(click, offsetX, offsetY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        draggingRed = false;
        draggingGreen = false;
        draggingBlue = false;
        draggingScale = false;
        draggingOpacity = false;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (currentTab == Tab.SETTINGS) {
            int oldOffset = settingsScrollOffset;
            settingsScrollOffset -= (int)(verticalAmount * 10);

            int startY = 80;
            int boxHeight = this.height - startY - 60;
            int totalContentHeight = 230;
            int maxScroll = Math.max(0, totalContentHeight - boxHeight + 20);

            settingsScrollOffset = Math.max(0, Math.min(maxScroll, settingsScrollOffset));
            return oldOffset != settingsScrollOffset;
        }

        if (currentTab == Tab.PRESETS) {
            int oldOffset = presetScrollOffset;
            presetScrollOffset -= (int) verticalAmount;

            int startY = 80;
            int boxHeight = this.height - startY - 60;
            int itemHeight = 25;
            int maxVisibleItems = Math.min(MAX_PRESETS_VISIBLE, (boxHeight - 45) / itemHeight);
            int maxOffset = Math.max(0, CrosshairPresets.values().length - maxVisibleItems);

            presetScrollOffset = Math.max(0, Math.min(maxOffset, presetScrollOffset));
            return oldOffset != presetScrollOffset;
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private boolean isInSlider(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    private void updateSliderValue(double mouseX, int sliderX, int sliderWidth, java.util.function.IntConsumer setter) {
        double percent = Math.max(0, Math.min(1, (mouseX - sliderX) / sliderWidth));
        setter.accept((int)(percent * 255));
    }

    private void updateFloatSliderValue(double mouseX, int sliderX, int sliderWidth, float min, float max, java.util.function.Consumer<Float> setter) {
        double percent = Math.max(0, Math.min(1, (mouseX - sliderX) / sliderWidth));
        setter.accept((float)(min + percent * (max - min)));
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}