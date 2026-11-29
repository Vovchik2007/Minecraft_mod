package com.soulcontinent.network;

import com.soulcontinent.entity.BeastSpecies;
import com.soulcontinent.soul.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Команды Свитка Судьбы (только творческий режим или оператор). */
public class AdminSoulPacket {
    public enum Op { SET_SOUL, SET_LEVEL, ADD_RING, CLEAR_RINGS, ADD_BONE, CLEAR_BONES, RESET }

    public final Op op;
    public final int a, b, c;

    public AdminSoulPacket(Op op, int a, int b, int c) {
        this.op = op;
        this.a = a;
        this.b = b;
        this.c = c;
    }

    public AdminSoulPacket(FriendlyByteBuf buf) {
        this.op = buf.readEnum(Op.class);
        this.a = buf.readVarInt();
        this.b = buf.readVarInt();
        this.c = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(op);
        buf.writeVarInt(a);
        buf.writeVarInt(b);
        buf.writeVarInt(c);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer p = ctx.get().getSender();
            if (p == null || !(p.isCreative() || p.hasPermissions(2))) return;
            SoulData d = SoulCapability.get(p);
            switch (op) {
                case SET_SOUL -> {
                    MartialSoul[] all = MartialSoul.values();
                    MartialSoul s = all[Math.max(1, Math.min(a, all.length - 1))];
                    d.awakened = true;
                    d.soul = s;
                    d.innate = Math.max(0, Math.min(10, b));
                    if (d.level < d.innate) d.level = Math.max(1, d.innate);
                    d.released = false;
                    d.mana = d.maxMana();
                    SoulFX.fx(p.serverLevel(), SoulFX.Fx.SOUL_RISE, p.position(), Vec3.ZERO, s.color, 1, 80, p.getId(), s.ordinal());
                    SoulFX.fx(p.serverLevel(), SoulFX.Fx.PILLAR, p.position(), Vec3.ZERO, s.color, 5, 40, p.getId());
                }
                case SET_LEVEL -> {
                    if (!d.awakened) return;
                    d.level = Math.max(1, Math.min(SoulData.MAX_LEVEL, a));
                    d.xp = 0;
                }
                case ADD_RING -> {
                    if (!d.awakened || d.rings.size() >= SoulData.MAX_RINGS) return;
                    d.addRing(Math.max(10, a), BeastSpecies.values()[Math.floorMod(b, BeastSpecies.values().length)].id);
                    d.level = Math.max(d.level, d.rings.size() * 10 + 1);
                }
                case CLEAR_RINGS -> { d.rings.clear(); d.ringSpecies.clear(); }
                case ADD_BONE -> {
                    SoulBoneType[] types = SoulBoneType.values();
                    BeastSpecies[] sp = BeastSpecies.values();
                    d.bones.put(types[Math.floorMod(a, types.length)], new SoulData.Bone(Math.max(10000, b), sp[Math.floorMod(c, sp.length)].id));
                }
                case CLEAR_BONES -> d.bones.clear();
                case RESET -> d.reset();
            }
            d.mana = Math.min(d.mana, d.maxMana());
            SoulManager.applyStats(p, d);
            SoulManager.sync(p);
        });
        ctx.get().setPacketHandled(true);
    }
}
