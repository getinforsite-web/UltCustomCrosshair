package com.ultimatecustomcrosshair.render;

import com.ultimatecustomcrosshair.data.CrosshairConfig;
import com.ultimatecustomcrosshair.data.CrosshairData;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class CrosshairRenderer {

    public static void render(DrawContext context) {
        CrosshairData data = CrosshairConfig.getActiveCrosshair();

        if (!data.isEnabled()) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        int screenWidth = context.getScaledWindowWidth();
        int screenHeight = context.getScaledWindowHeight();

        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2;

        boolean[][] grid = data.getPixelGrid();
        int color = data.getColorWithOpacity();
        float scale = data.getScale();

        int gridSize = 15;
        float scaledPixelSize = scale;
        float totalSize = gridSize * scaledPixelSize;
        float offsetX = centerX - (totalSize / 2);
        float offsetY = centerY - (totalSize / 2);

        for (int x = 0; x < gridSize; x++) {
            for (int y = 0; y < gridSize; y++) {
                if (grid[x][y]) {
                    int drawX = (int)(offsetX + x * scaledPixelSize);
                    int drawY = (int)(offsetY + y * scaledPixelSize);
                    int drawX2 = (int)(drawX + scaledPixelSize);
                    int drawY2 = (int)(drawY + scaledPixelSize);

                    context.fill(drawX, drawY, drawX2, drawY2, color);
                }
            }
        }
    }
}