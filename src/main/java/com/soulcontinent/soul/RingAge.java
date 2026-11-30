package com.soulcontinent.soul;

import net.minecraft.network.chat.Component;

/**
 * Возраст кольца души → цвет, сила, пределы поглощения.
 * 10–99 лет: белое, 100–999: жёлтое, 1000–9999: фиолетовое,
 * 10000–99999: чёрное, 100000+: красное.
 */
public final class RingAge {
    private RingAge() {}

    public static final int WHITE = 0xF2F2F2;
    public static final int YELLOW = 0xFFCC2E;
    public static final int PURPLE = 0x9B3BFF;
    public static final int BLACK = 0x1A1020;
    public static final int RED = 0xFF2424;

    /** Базовый максимальный возраст кольца, который можно поглотить в слот 1..9. */
    public static final int[] BASE_LIMITS = {423, 764, 1760, 5000, 12000, 22000, 50000, 100000, 1000000};

    public static int tier(int age) {
        if (age >= 100000) return 4;
        if (age >= 10000) return 3;
        if (age >= 1000) return 2;
        if (age >= 100) return 1;
        return 0;
    }

    /** Золотое кольцо — миллион лет и божественные кольца. */
    public static final int GOLD = 0xFFD700;
    public static final int DIVINE_AGE = 1000000;

    public static boolean golden(int age) {
        return age >= DIVINE_AGE;
    }

    public static int color(int age) {
        if (golden(age)) return GOLD;
        return switch (tier(age)) {
            case 4 -> RED;
            case 3 -> BLACK;
            case 2 -> PURPLE;
            case 1 -> YELLOW;
            default -> WHITE;
        };
    }

    /** Цвет «свечения» кромки — у чёрных колец кромка тёмно-пурпурная, чтобы они читались на тёмном фоне. */
    public static int glowColor(int age) {
        if (golden(age)) return 0xFFF2A0;
        return switch (tier(age)) {
            case 4 -> 0xFF6A3A;
            case 3 -> 0x8A2BE2;
            case 2 -> 0xD08CFF;
            case 1 -> 0xFFF08A;
            default -> 0xFFFFFF;
        };
    }

    /** Множитель силы навыка от возраста кольца: 10 лет ×1.0 … 100000 лет ×5.6. */
    public static double power(int age) {
        double l = Math.log10(Math.max(10, age)) - 1.0;
        return 1.0 + 0.5 * Math.pow(l, 1.6);
    }

    public static Component tierName(int age) {
        return Component.translatable("ring.soulcontinent.tier." + (golden(age) ? 5 : tier(age)));
    }

    public static String format(int age) {
        return String.format("%,d", age).replace(',', ' ');
    }
}
