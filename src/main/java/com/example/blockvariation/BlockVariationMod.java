package com.example.blockvariation;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

public class BlockVariationMod implements ModInitializer {
    public static final String MOD_ID = "blockvariation";
    public static final Identifier SETTINGS_PACKET = new Identifier(MOD_ID, "settings");

    @Override
    public void onInitialize() {
        VariationHandler.init();
    }
}
