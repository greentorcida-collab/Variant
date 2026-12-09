package com.example.blockvariation.client;

import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

public class VariationConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static VariationConfig instance = new VariationConfig();

    public boolean enabled = true;
    public String block1 = "minecraft:stone";
    public String block2 = "minecraft:cobblestone";
    public int chance = 30;
    public int mode = 0; // 0 = acak, 1 = selang-seling

    public static VariationConfig get() {
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("blockvariation.json");
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                VariationConfig c = GSON.fromJson(Files.readString(p), VariationConfig.class);
                if (c != null) instance = c;
            }
        } catch (Exception e) {
            System.err.println("[BlockVariation] Gagal membaca config: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(instance));
        } catch (Exception e) {
            System.err.println("[BlockVariation] Gagal menyimpan config: " + e);
        }
    }
}
