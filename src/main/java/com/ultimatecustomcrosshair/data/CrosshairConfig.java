package com.ultimatecustomcrosshair.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CrosshairConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("customcrosshair.json");

    private static CrosshairData activeCrosshair;

    static {
        activeCrosshair = new CrosshairData(
                CrosshairPresets.CROSS.getPattern(),
                0xFFFFFF,
                1.0f,
                1.0f
        );
    }

    public static CrosshairData getActiveCrosshair() {
        return activeCrosshair;
    }

    public static void setActiveCrosshair(CrosshairData data) {
        activeCrosshair = new CrosshairData(data);
    }

    public static void load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                String json = Files.readString(CONFIG_PATH);
                activeCrosshair = GSON.fromJson(json, CrosshairData.class);
                System.out.println("[CustomCrosshair] Loaded config from " + CONFIG_PATH);
            } else {
                System.out.println("[CustomCrosshair] No config found, using defaults");
                save();
            }
        } catch (IOException e) {
            System.err.println("[CustomCrosshair] Failed to load config: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            String json = GSON.toJson(activeCrosshair);
            Files.writeString(CONFIG_PATH, json);
            System.out.println("[CustomCrosshair] Saved config to " + CONFIG_PATH);
        } catch (IOException e) {
            System.err.println("[CustomCrosshair] Failed to save config: " + e.getMessage());
        }
    }

    public static void applyPreset(CrosshairPresets preset) {
        activeCrosshair.setPixelGrid(preset.getPattern());
        save();
    }
}