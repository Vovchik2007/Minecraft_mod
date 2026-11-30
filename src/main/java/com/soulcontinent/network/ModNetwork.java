package com.soulcontinent.network;

import com.soulcontinent.SoulContinent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(SoulContinent.id("main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(SyncSoulPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncSoulPacket::encode).decoder(SyncSoulPacket::new)
                .consumerMainThread(SyncSoulPacket::handle).add();
        CHANNEL.messageBuilder(MapPlayersPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(MapPlayersPacket::encode).decoder(MapPlayersPacket::new)
                .consumerMainThread(MapPlayersPacket::handle).add();
        CHANNEL.messageBuilder(SyncVisualPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncVisualPacket::encode).decoder(SyncVisualPacket::new)
                .consumerMainThread(SyncVisualPacket::handle).add();
        CHANNEL.messageBuilder(FxPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(FxPacket::encode).decoder(FxPacket::new)
                .consumerMainThread(FxPacket::handle).add();
        CHANNEL.messageBuilder(AdminSoulPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(AdminSoulPacket::encode).decoder(AdminSoulPacket::new)
                .consumerMainThread(AdminSoulPacket::handle).add();
        CHANNEL.messageBuilder(RitualPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RitualPacket::encode).decoder(RitualPacket::new)
                .consumerMainThread(RitualPacket::handle).add();
        CHANNEL.messageBuilder(KeyActionPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(KeyActionPacket::encode).decoder(KeyActionPacket::new)
                .consumerMainThread(KeyActionPacket::handle).add();
    }
}
