package com.soulcontinent.client;

import com.soulcontinent.network.SyncVisualPacket;
import com.soulcontinent.soul.MartialSoul;
import net.minecraft.client.Minecraft;

import java.util.HashMap;
import java.util.Map;

/** Клиентский кэш визуального состояния душ всех видимых игроков. */
public final class ClientSoulCache {
    private ClientSoulCache() {}

    public static final class Visual {
        public MartialSoul soul = MartialSoul.NONE;
        public boolean released, trueBody, meditating, absorbing, domain;
        public int[] rings = new int[0];
        public int absorbAge;
        public float absorbProgress;
        /** Время (в тиках клиента), когда душа была выпущена — для анимации появления колец. */
        public long releasedAt = -1000;
        public long trueBodyAt = -1000;
        public int[] boneSpecies = new int[0];
        public int[] boneAges = new int[0];
        public int stage;
        /** Текущая поза каста: тип и время окончания. */
        public int pose = -1;
        public long poseUntil;
        public int poseColor;

        public boolean hasBone(com.soulcontinent.soul.SoulBoneType t) {
            return t.ordinal() < boneSpecies.length && boneSpecies[t.ordinal()] >= 0;
        }

        public com.soulcontinent.entity.BeastSpecies boneSpecies(com.soulcontinent.soul.SoulBoneType t) {
            return hasBone(t) ? com.soulcontinent.entity.BeastSpecies.values()[boneSpecies[t.ordinal()]] : null;
        }
    }

    private static final Map<Integer, Visual> VISUALS = new HashMap<>();

    public static void update(SyncVisualPacket p) {
        Visual v = VISUALS.computeIfAbsent(p.entityId, k -> new Visual());
        long now = Minecraft.getInstance().level != null ? Minecraft.getInstance().level.getGameTime() : 0;
        if (p.released && !v.released) v.releasedAt = now;
        if (p.trueBody && !v.trueBody) v.trueBodyAt = now;
        v.soul = MartialSoul.byId(p.soul);
        v.released = p.released;
        v.trueBody = p.trueBody;
        v.meditating = p.meditating;
        v.absorbing = p.absorbing;
        v.domain = p.domain;
        v.rings = p.rings;
        v.absorbAge = p.absorbAge;
        v.absorbProgress = p.absorbProgress;
        v.boneSpecies = p.boneSpecies;
        v.boneAges = p.boneAges;
        v.stage = p.stage;
    }

    public static Visual getOrCreate(int entityId) {
        return VISUALS.computeIfAbsent(entityId, k -> new Visual());
    }

    public static Visual get(int entityId) {
        return VISUALS.get(entityId);
    }

    public static void clear() {
        VISUALS.clear();
    }
}
