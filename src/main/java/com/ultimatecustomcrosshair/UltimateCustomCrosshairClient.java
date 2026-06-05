package com.ultimatecustomcrosshair;

import com.ultimatecustomcrosshair.data.CrosshairConfig;
import com.ultimatecustomcrosshair.keybind.ModKeybindings;
import com.ultimatecustomcrosshair.screen.CrosshairEditorScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class UltimateCustomCrosshairClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        System.out.println("[UltimateCustomCrosshair] Initializing...");

        CrosshairConfig.load();

        ModKeybindings.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (ModKeybindings.openEditorKey != null) {
                while (ModKeybindings.openEditorKey.wasPressed()) {
                    client.setScreen(new CrosshairEditorScreen(client.currentScreen));
                }
            }
        });

        System.out.println("[UltimateCustomCrosshair] Initialized successfully!");
    }
}