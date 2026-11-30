package com.soulcontinent.soul;

import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * Ранг боевой души: определяет шанс выпадения при пробуждении.
 * Мусорная 30% … Божественная ~0.5% — как в аниме, сильные души рождаются крайне редко.
 */
public enum SoulRank {
    TRASH(60, 0x8A8A8A), COMMON(36, 0xE0E0E0), RARE(18, 0x5FB8FF), EPIC(8, 0xB86CFF), LEGENDARY(3, 0xFFB030), DIVINE(1, 0xFFE860);

    /** Вес одной души этого ранга при случайном пробуждении. */
    public final int weight;
    public final int color;

    SoulRank(int weight, int color) {
        this.weight = weight;
        this.color = color;
    }

    public Component displayName() {
        return Component.translatable("soulrank.soulcontinent." + name().toLowerCase(Locale.ROOT));
    }

    public static SoulRank of(MartialSoul s) {
        if (s.isUseless()) return TRASH;
        double p = s.powerMult;
        if (p >= 1.45) return DIVINE;
        if (p >= 1.3) return LEGENDARY;
        if (p >= 1.2) return EPIC;
        if (p >= 1.1) return RARE;
        if (p >= 0.8) return COMMON;
        return TRASH;
    }
}
