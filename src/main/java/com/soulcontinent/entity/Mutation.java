package com.soulcontinent.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

import java.util.Locale;

/**
 * Мутация (эволюция) зверя духа. С шансом 10% зверь рождается мутантом: он больше, страшнее и сильнее,
 * а его кольцо души несёт особую силу мутации (×1.5 к силе кольца и особый эффект навыка).
 */
public enum Mutation {
    NONE(0xFFFFFF, 1f, 1f, 1f, 0, 0, 1.0),
    /** Гигантизм: огромный, много здоровья, удары сотрясают землю. */
    GIANT(0xFFB060, 1.5f, 2.4f, 1.4f, 4, -0.02, 1.5),
    /** Кровавое безумие: красный, быстрый, вампиризм. */
    BLOODLUST(0xFF2030, 1.12f, 1.4f, 2.0f, 0, 0.06, 1.5),
    /** Кристаллизация: тело из кристалла, отражает урон. */
    CRYSTAL(0x9AF8FF, 1.18f, 1.6f, 1.2f, 12, 0, 1.5),
    /** Грозовая кровь: молнии бьют по врагам. */
    STORM(0x7FD4FF, 1.15f, 1.5f, 1.5f, 2, 0.03, 1.5),
    /** Адское пламя: горит, поджигает всё рядом, не боится огня. */
    INFERNO(0xFF6A10, 1.15f, 1.5f, 1.6f, 2, 0, 1.5),
    /** Вечный лёд: ледяная аура замедляет и замораживает. */
    FROST(0xCFF6FF, 1.15f, 1.7f, 1.4f, 4, 0, 1.5),
    /** Призрачная: полупрозрачный, уклоняется от ударов. */
    SPECTRAL(0xC8B0FF, 1.1f, 1.3f, 1.5f, 0, 0.08, 1.5),
    /** Пустотная: мерцает сквозь пространство, иссушает. */
    VOID(0x8030C0, 1.2f, 1.7f, 1.7f, 4, 0.02, 1.6),
    /** Золотая кровь: редчайшая, сияет золотом, богатая добыча. */
    GOLDEN(0xFFD700, 1.25f, 2.0f, 1.5f, 6, 0, 1.8);

    public final int color;
    public final float scale, hp, dmg;
    public final int armor;
    public final double speed;
    /** Множитель силы кольца души этого зверя. */
    public final double ringMult;

    Mutation(int color, float scale, float hp, float dmg, int armor, double speed, double ringMult) {
        this.color = color;
        this.scale = scale;
        this.hp = hp;
        this.dmg = dmg;
        this.armor = armor;
        this.speed = speed;
        this.ringMult = ringMult;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("mutation.soulcontinent." + id());
    }

    public static Mutation byId(String id) {
        for (Mutation m : values()) if (m.id().equals(id)) return m;
        return NONE;
    }

    /** Мутация из строки вида кольца ("moon_wolf#giant"). */
    public static Mutation ofSpecies(String species) {
        if (species == null) return NONE;
        int i = species.indexOf('#');
        return i < 0 ? NONE : byId(species.substring(i + 1));
    }

    public static Mutation roll(RandomSource rnd) {
        // Золотая — в 4 раза реже остальных
        int total = (values().length - 2) * 4 + 1;
        int r = rnd.nextInt(total);
        if (r == 0) return GOLDEN;
        return values()[1 + (r - 1) / 4];
    }
}
