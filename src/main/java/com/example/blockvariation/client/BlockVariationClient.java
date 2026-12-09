package com.example.blockvariation.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class BlockVariationClient implements ClientModInitializer {
    public static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        VariationConfig.load();

        // Terdaftar di Options > Controls (Kontrol), jadi bisa diganti tombolnya di sana.
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockvariation.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "key.categories.blockvariation"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null && client.player != null) {
                    client.setScreen(new VariationScreen(null));
                }
            }
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> ClientNetworking.sendSettings());
    }
}
