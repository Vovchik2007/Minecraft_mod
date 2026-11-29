package com.soulcontinent.network;

import com.soulcontinent.soul.SoulFX;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Объёмный визуальный эффект: удар-полумесяц, луч, столп света, круг иероглифов, сфера, тряска камеры… */
public class FxPacket {
    public final SoulFX.Fx type;
    public final double x, y, z;
    public final float dx, dy, dz;
    public final int color;
    public final float scale;
    public final int duration;
    public final int entityId;
    public final int data;

    public FxPacket(SoulFX.Fx type, Vec3 pos, Vec3 dir, int color, float scale, int duration, int entityId, int data) {
        this.type = type;
        this.x = pos.x;
        this.y = pos.y;
        this.z = pos.z;
        this.dx = (float) dir.x;
        this.dy = (float) dir.y;
        this.dz = (float) dir.z;
        this.color = color;
        this.scale = scale;
        this.duration = duration;
        this.entityId = entityId;
        this.data = data;
    }

    public FxPacket(FriendlyByteBuf buf) {
        this.type = buf.readEnum(SoulFX.Fx.class);
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();
        this.dx = buf.readFloat();
        this.dy = buf.readFloat();
        this.dz = buf.readFloat();
        this.color = buf.readInt();
        this.scale = buf.readFloat();
        this.duration = buf.readVarInt();
        this.entityId = buf.readVarInt();
        this.data = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(type);
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
        buf.writeFloat(dx);
        buf.writeFloat(dy);
        buf.writeFloat(dz);
        buf.writeInt(color);
        buf.writeFloat(scale);
        buf.writeVarInt(duration);
        buf.writeVarInt(entityId);
        buf.writeVarInt(data);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler.handleFx(this)));
        ctx.get().setPacketHandled(true);
    }
}
