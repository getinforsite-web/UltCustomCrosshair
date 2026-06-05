package com.ultimatecustomcrosshair.keybind;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ModKeybindings {

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of("customcrosshair", "main"));

    public static KeyBinding openEditorKey;

    public static void register() {
        openEditorKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.customcrosshair.openeditor",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_G,
                        CATEGORY
                )
        );
    }
}