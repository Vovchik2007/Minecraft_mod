package com.soulcontinent.soul;

import net.minecraft.network.chat.Component;

/** Ранги мастеров души по уровню силы души. */
public record RankInfo(int index, int color) {
    private static final int[] COLORS = {
            0xBFBFBF, 0xFFFFFF, 0xFFE27A, 0xFFC23D, 0xD58CFF, 0xB050FF,
            0x7A2BFF, 0x5A5A5A, 0x2B2B2B, 0xFF4040, 0xFF2020, 0xFFD700
    };

    public static RankInfo of(int level) {
        int idx;
        if (level <= 0) idx = 0;
        else if (level <= 10) idx = 1;
        else if (level >= 100) idx = 11;
        else idx = Math.min(10, (level - 1) / 10 + 1);
        return new RankInfo(idx, COLORS[idx]);
    }

    public Component name() {
        return Component.translatable("rank.soulcontinent." + index);
    }
}
