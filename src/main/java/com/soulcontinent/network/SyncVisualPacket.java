package com.soulcontinent.network;

import com.soulcontinent.soul.SoulData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Визуальное состояние души игрока — всем, кто его видит (кольца, истинное тело, медитация). */
public class SyncVisualPacket {
    public final int entityId;
    public final String soul;
    public final boolean released, trueBody, meditating, absorbing, domain;
    public final int[] rings;
    public final int absorbAge;
    public final float absorbProgress;
    /** Для каждой кости (по ordinal SoulBoneType): ordinal вида или -1; и её возраст. */
    public final int[] boneSpecies;
    public final int[] boneAges;
    /** Форма души (уровень / 10). */
    public final int stage;

    public SyncVisualPacket(int entityId, String soul, boolean released, boolean trueBody, boolean meditating,
                            boolean absorbing, boolean domain, int[] rings, int absorbAge, float absorbProgress, int[] boneSpecies, int[] boneAges, int stage) {
        this.entityId = entityId;
        this.soul = soul;
        this.released = released;
        this.trueBody = trueBody;
        this.meditating = meditating;
        this.absorbing = absorbing;
        this.domain = domain;
        this.rings = rings;
        this.absorbAge = absorbAge;
        this.absorbProgress = absorbProgress;
        this.boneSpecies = boneSpecies;
        this.boneAges = boneAges;
        this.stage = stage;
    }

    public static SyncVisualPacket of(Player p, SoulData d) {
        int n = com.soulcontinent.soul.SoulBoneType.values().length;
        int[] bs = new int[n], ba = new int[n];
        for (int i = 0; i < n; i++) {
            SoulData.Bone b = d.bones.get(com.soulcontinent.soul.SoulBoneType.values()[i]);
            bs[i] = b == null ? -1 : com.soulcontinent.entity.BeastSpecies.byId(b.species()).ordinal();
            ba[i] = b == null ? 0 : b.age();
        }
        return new SyncVisualPacket(p.getId(), d.soul.id, d.released, d.trueBodyTicks > 0, d.meditating, d.isAbsorbing(),
                d.domainTicks > 0, d.rings.stream().mapToInt(Integer::intValue).toArray(), d.absorbAge,
                d.absorbDuration > 0 ? (float) d.absorbTicks / d.absorbDuration : 0f, bs, ba, d.formStage());
    }

    public SyncVisualPacket(FriendlyByteBuf buf) {
        this.entityId = buf.readVarInt();
        this.soul = buf.readUtf(64);
        int flags = buf.readByte();
        this.released = (flags & 1) != 0;
        this.trueBody = (flags & 2) != 0;
        this.meditating = (flags & 4) != 0;
        this.absorbing = (flags & 8) != 0;
        this.domain = (flags & 16) != 0;
        this.rings = buf.readVarIntArray();
        this.absorbAge = buf.readVarInt();
        this.absorbProgress = buf.readFloat();
        int[] bs = buf.readVarIntArray();
        for (int i = 0; i < bs.length; i++) bs[i] -= 1;
        this.boneSpecies = bs;
        this.boneAges = buf.readVarIntArray();
        this.stage = buf.readVarInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeUtf(soul, 64);
        int flags = (released ? 1 : 0) | (trueBody ? 2 : 0) | (meditating ? 4 : 0) | (absorbing ? 8 : 0) | (domain ? 16 : 0);
        buf.writeByte(flags);
        buf.writeVarIntArray(rings);
        buf.writeVarInt(absorbAge);
        buf.writeFloat(absorbProgress);
        int[] bs = new int[boneSpecies.length];
        for (int i = 0; i < bs.length; i++) bs[i] = boneSpecies[i] + 1;
        buf.writeVarIntArray(bs);
        buf.writeVarIntArray(boneAges);
        buf.writeVarInt(stage);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler.handleVisual(this)));
        ctx.get().setPacketHandled(true);
    }
}
