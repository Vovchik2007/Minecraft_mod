package com.soulcontinent.network;

import com.soulcontinent.soul.SoulManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class KeyActionPacket {
    public final SoulManager.Action action;

    public KeyActionPacket(SoulManager.Action action) {
        this.action = action;
    }

    public KeyActionPacket(FriendlyByteBuf buf) {
        this.action = buf.readEnum(SoulManager.Action.class);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(action);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer p = ctx.get().getSender();
            if (p != null) SoulManager.handleAction(p, action);
        });
        ctx.get().setPacketHandled(true);
    }
}
