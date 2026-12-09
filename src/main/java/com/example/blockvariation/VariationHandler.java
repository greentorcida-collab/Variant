package com.example.blockvariation;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

public final class VariationHandler {
    private static final Map<UUID, VariationSettings> SETTINGS = new ConcurrentHashMap<>();

    private VariationHandler() {
    }

    public static void init() {
        ServerPlayNetworking.registerGlobalReceiver(BlockVariationMod.SETTINGS_PACKET,
                (server, player, handler, buf, responseSender) -> {
                    boolean enabled = buf.readBoolean();
                    Identifier b1 = buf.readIdentifier();
                    Identifier b2 = buf.readIdentifier();
                    int chance = MathHelper.clamp(buf.readInt(), 0, 100);
                    int mode = MathHelper.clamp(buf.readInt(), 0, 1);
                    VariationSettings s = new VariationSettings(enabled, b1, b2, chance, mode);
                    server.execute(() -> SETTINGS.put(player.getUuid(), s));
                });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                SETTINGS.remove(handler.player.getUuid()));
    }

    /**
     * Dipanggil dari mixin saat blok hendak dipasang.
     * Mengembalikan hasil penempatan Blok 2, atau null kalau penempatan normal harus lanjut.
     */
    public static ActionResult tryVariant(BlockItem held, ItemPlacementContext ctx) {
        World world = ctx.getWorld();
        if (world.isClient) return null;

        PlayerEntity player = ctx.getPlayer();
        if (!(player instanceof ServerPlayerEntity)) return null;

        VariationSettings s = SETTINGS.get(player.getUuid());
        if (s == null || !s.enabled()) return null;

        Block b1 = Registry.BLOCK.get(s.block1());
        Block b2 = Registry.BLOCK.get(s.block2());
        if (b1 == Blocks.AIR || b2 == Blocks.AIR || b1 == b2) return null;
        if (held.getBlock() != b1) return null;

        Item variantItem = b2.asItem();
        if (!(variantItem instanceof BlockItem variantBlockItem) || variantBlockItem == held) return null;

        // Tentukan apakah blok ini jadi variasi
        boolean useVariant;
        if (s.mode() == 0) {
            useVariant = world.random.nextInt(100) < s.chance();
        } else {
            BlockPos pos = ctx.getBlockPos();
            useVariant = ((pos.getX() + pos.getY() + pos.getZ()) & 1) == 1;
        }
        if (!useVariant) return null;

        // Sumber item Blok 2
        ItemStack variantStack = null;
        if (player.getAbilities().creativeMode) {
            variantStack = new ItemStack(variantBlockItem);
        } else {
            PlayerInventory inv = player.getInventory();
            for (ItemStack st : inv.main) {
                if (!st.isEmpty() && st.isOf(variantBlockItem)) {
                    variantStack = st;
                    break;
                }
            }
            if (variantStack == null && inv.offHand.get(0).isOf(variantBlockItem)) {
                variantStack = inv.offHand.get(0);
            }
        }
        if (variantStack == null) return null; // tidak punya Blok 2 -> pasang Blok 1 biasa

        ItemPlacementContext newCtx = new ItemPlacementContext(world, player, ctx.getHand(), variantStack, ctx.getHitResult());
        ActionResult result = variantBlockItem.place(newCtx);
        return result.isAccepted() ? result : null;
    }
}
