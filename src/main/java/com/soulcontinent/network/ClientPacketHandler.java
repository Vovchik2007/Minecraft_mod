package com.soulcontinent.network;

import com.soulcontinent.client.ClientSoulCache;
import com.soulcontinent.soul.SoulCapability;
import net.minecraft.client.Minecraft;

/** Вызывается только на клиенте. */
public class ClientPacketHandler {
    public static void handleSoul(SyncSoulPacket pkt) {
        var mc = Minecraft.getInstance();
        if (mc.player != null && pkt.tag != null) {
            SoulCapability.get(mc.player).load(pkt.tag);
        }
    }

    public static void handleVisual(SyncVisualPacket pkt) {
        ClientSoulCache.update(pkt);
    }

    public static void handleFx(FxPacket pkt) {
        com.soulcontinent.client.fx.ClientFx.add(pkt);
    }
}
