package com.soulcontinent.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Позиции всех игроков мира для карты (раз в секунду). */
public class MapPlayersPacket {
    public record Entry(String name, double x, double z, float yaw) {}

    public final List<MapPlayersPacket.Entry> players;

    public MapPlayersPacket(List<MapPlayersPacket.Entry> players) {
        this.players = players;
    }

    public MapPlayersPacket(FriendlyByteBuf buf) {
        int n = buf.readVarInt();
        players = new ArrayList<>(n);
        for (int i = 0; i < n; i++) players.add(new MapPlayersPacket.Entry(buf.readUtf(32), buf.readDouble(), buf.readDouble(), buf.readFloat()));
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(players.size());
        for (var p : players) {
            buf.writeUtf(p.name(), 32);
            buf.writeDouble(p.x());
            buf.writeDouble(p.z());
            buf.writeFloat(p.yaw());
        }
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.soulcontinent.client.ContinentMapScreen.PLAYERS = players));
        ctx.get().setPacketHandled(true);
    }
}
