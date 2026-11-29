package com.soulcontinent.network;

import com.soulcontinent.block.RitualAltarBlock;
import com.soulcontinent.soul.SoulManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Запрос ритуала у алтаря: перерождение души или разрушение кольца с индексом. */
public class RitualPacket {
    public final RitualAltarBlock.Kind kind;
    public final int index;
    public final BlockPos pos;

    public RitualPacket(RitualAltarBlock.Kind kind, int index, BlockPos pos) {
        this.kind = kind;
        this.index = index;
        this.pos = pos;
    }

    public RitualPacket(FriendlyByteBuf buf) {
        this.kind = buf.readEnum(RitualAltarBlock.Kind.class);
        this.index = buf.readVarInt();
        this.pos = buf.readBlockPos();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(kind);
        buf.writeVarInt(index);
        buf.writeBlockPos(pos);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer p = ctx.get().getSender();
            if (p == null || p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64) return;
            if (!(p.level().getBlockState(pos).getBlock() instanceof RitualAltarBlock altar) || altar.kind != kind) return;
            if (kind == RitualAltarBlock.Kind.REBIRTH) SoulManager.beginRebirth(p);
            else SoulManager.shatterRing(p, index);
        });
        ctx.get().setPacketHandled(true);
    }
}
