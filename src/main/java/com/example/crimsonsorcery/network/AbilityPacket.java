package com.example.crimsonsorcery.network;

import com.example.crimsonsorcery.ability.Ability;
import com.example.crimsonsorcery.ability.AbilityHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class AbilityPacket {
    private final int id;

    public AbilityPacket(Ability ability) {
        this.id = ability.ordinal();
    }

    private AbilityPacket(int id) {
        this.id = id;
    }

    public static void encode(AbilityPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.id);
    }

    public static AbilityPacket decode(FriendlyByteBuf buf) {
        return new AbilityPacket(buf.readVarInt());
    }

    public static void handle(AbilityPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;
            Ability[] all = Ability.values();
            if (msg.id < 0 || msg.id >= all.length) return;
            AbilityHandler.use(player, all[msg.id]);
        });
        ctx.get().setPacketHandled(true);
    }
}
