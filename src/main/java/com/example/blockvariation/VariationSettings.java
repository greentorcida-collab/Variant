package com.example.blockvariation;

import net.minecraft.util.Identifier;

/** Pengaturan variasi milik satu pemain (disimpan di server). mode: 0 = acak, 1 = selang-seling (papan catur). */
public record VariationSettings(boolean enabled, Identifier block1, Identifier block2, int chance, int mode) {
}
