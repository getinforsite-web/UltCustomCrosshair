package com.ultimatecustomcrosshair.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.ultimatecustomcrosshair.screen.CrosshairEditorScreen;

public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return CrosshairEditorScreen::new;
    }
}