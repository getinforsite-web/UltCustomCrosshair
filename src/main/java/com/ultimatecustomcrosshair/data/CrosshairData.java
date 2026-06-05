package com.ultimatecustomcrosshair.data;

import com.google.gson.annotations.SerializedName;

public class CrosshairData {
    @SerializedName("pixel_grid")
    private boolean[][] pixelGrid;

    @SerializedName("color")
    private int color;

    @SerializedName("scale")
    private float scale;

    @SerializedName("opacity")
    private float opacity;

    @SerializedName("enabled")
    private boolean enabled;

    public CrosshairData() {
        this.pixelGrid = new boolean[15][15];
        this.color = 0xFFFFFF;
        this.scale = 1.0f;
        this.opacity = 1.0f;
        this.enabled = true;
    }

    public CrosshairData(boolean[][] pixelGrid, int color, float scale, float opacity) {
        this.pixelGrid = pixelGrid;
        this.color = color;
        this.scale = scale;
        this.opacity = opacity;
        this.enabled = true;
    }

    public CrosshairData(CrosshairData other) {
        this.pixelGrid = new boolean[15][15];
        for (int x = 0; x < 15; x++) {
            System.arraycopy(other.pixelGrid[x], 0, this.pixelGrid[x], 0, 15);
        }
        this.color = other.color;
        this.scale = other.scale;
        this.opacity = other.opacity;
        this.enabled = other.enabled;
    }

    public boolean[][] getPixelGrid() { return pixelGrid; }
    public int getColor() { return color; }
    public float getScale() { return scale; }
    public float getOpacity() { return opacity; }
    public boolean isEnabled() { return enabled; }

    public void setPixelGrid(boolean[][] pixelGrid) { this.pixelGrid = pixelGrid; }
    public void setColor(int color) { this.color = color; }
    public void setScale(float scale) { this.scale = Math.max(0.5f, Math.min(3.0f, scale)); }
    public void setOpacity(float opacity) { this.opacity = Math.max(0.0f, Math.min(1.0f, opacity)); }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public int getRed() { return (color >> 16) & 0xFF; }
    public int getGreen() { return (color >> 8) & 0xFF; }
    public int getBlue() { return color & 0xFF; }

    public void setRGB(int r, int g, int b) {
        this.color = ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    public int getColorWithOpacity() {
        int alpha = (int)(opacity * 255);
        return (alpha << 24) | color;
    }

    public void clear() {
        for (int x = 0; x < 15; x++) {
            for (int y = 0; y < 15; y++) {
                pixelGrid[x][y] = false;
            }
        }
    }

    public void setPixel(int x, int y, boolean value) {
        if (x >= 0 && x < 15 && y >= 0 && y < 15) {
            pixelGrid[x][y] = value;
        }
    }

    public boolean getPixel(int x, int y) {
        if (x >= 0 && x < 15 && y >= 0 && y < 15) {
            return pixelGrid[x][y];
        }
        return false;
    }
}