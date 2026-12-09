package com.example.blockvariation.client;

import com.example.blockvariation.BlockVariationMod;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public final class ClientNetworking {
    private ClientNetworking() {
    }

    public static void sendSettings() {
        if (!ClientPlayNetworking.canSend(BlockVariationMod.SETTINGS_PACKET)) return;

        VariationConfig c = VariationConfig.get();
        Identifier b1 = Identifier.tryParse(c.block1);
        Identifier b2 = Identifier.tryParse(c.block2);
        if (b1 == null) b1 = new Identifier("minecraft:stone");
        if (b2 == null) b2 = new Identifier("minecraft:cobblestone");

        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(c.enabled);
        buf.writeIdentifier(b1);
        buf.writeIdentifier(b2);
        buf.writeInt(c.chance);
        buf.writeInt(c.mode);
        ClientPlayNetworking.send(BlockVariationMod.SETTINGS_PACKET, buf);
    }
}
