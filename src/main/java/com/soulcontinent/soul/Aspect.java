package com.soulcontinent.soul;

import com.soulcontinent.entity.BeastSpecies;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;

/**
 * Аспект кольца — стихия зверя, из которого оно получено. Один и тот же навык души
 * меняет урон, эффекты, цвет и частицы в зависимости от аспекта кольца.
 */
public enum Aspect {
    FIRE(0xFF6A1E), FROST(0xA8ECFF), THUNDER(0x7FD4FF), POISON(0x5FE05A), SHADOW(0x8A4CFF),
    EARTH(0xC8A060), WIND(0xC8FFE8), LIGHT(0xFFF0A0), LIFE(0x8CFF9C), MOON(0xC8D8FF),
    /** Вода и бездна: звери моря. */
    WATER(0x3AA8FF), DRAGON(0xFFC040);

    public final int color;

    Aspect(int color) {
        this.color = color;
    }

    public String id() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("aspect.soulcontinent." + id());
    }

    public ParticleOptions particle() {
        return switch (this) {
            case FIRE -> ParticleTypes.FLAME;
            case FROST -> ParticleTypes.SNOWFLAKE;
            case THUNDER -> ParticleTypes.ELECTRIC_SPARK;
            case POISON -> ParticleTypes.ITEM_SLIME;
            case SHADOW -> ParticleTypes.SQUID_INK;
            case EARTH -> ParticleTypes.CAMPFIRE_COSY_SMOKE;
            case WIND -> ParticleTypes.CLOUD;
            case LIGHT -> ParticleTypes.END_ROD;
            case LIFE -> ParticleTypes.HAPPY_VILLAGER;
            case MOON -> ParticleTypes.GLOW;
            case WATER -> ParticleTypes.BUBBLE_POP;
            case DRAGON -> ParticleTypes.DRAGON_BREATH;
        };
    }

    public static Aspect of(BeastSpecies sp) {
        if (sp == null) return MOON;
        return switch (sp) {
            case MOON_RABBIT, MIST_DEER -> LIFE;
            case MOON_WOLF, SPIRIT_FOX -> MOON;
            case FLAME_TIGER, FLAME_CRANE -> FIRE;
            case SHADOW_LEOPARD, GHOST_SPIDER -> SHADOW;
            case BLAZE_LION -> LIGHT;
            case IRON_BOAR, ROCK_BULL, STONE_TURTLE, MOUNTAIN_APE -> EARTH;
            case CRYSTAL_RHINO, FROST_OWL -> FROST;
            case THUNDER_BEAR -> THUNDER;
            case JADE_SERPENT, ABYSS_CENTIPEDE, BLOOD_SCORPION -> POISON;
            case STORM_EAGLE, WIND_HAWK -> WIND;
            case WHITE_TIGER, TERROR_BEAR -> LIGHT;
            case NETHER_CAT, GHOST_BAT, DARK_PHOENIX, FACE_SPIDER -> SHADOW;
            case AZURE_DRAGON -> THUNDER;
            case GOLDEN_DRAGON, SILVER_DRAGON -> DRAGON;
            case BONE_DRAGON, MANDALA_SERPENT, GOLDEN_CENTIPEDE -> POISON;
            case CRYSTAL_UNICORN -> LIFE;
            case TITAN_APE, ARMORED_PANGOLIN -> EARTH;
            case SKY_PYTHON -> THUNDER;
            case ICE_BEAR, ICE_SCORPION, ICE_PHOENIX -> FROST;
            case FIRE_PHOENIX, LAVA_LIZARD -> FIRE;
            case CLOUD_KIRIN, STORM_ROC -> THUNDER;
            case DEEP_WHALE, BLOOD_SHARK, SPIRIT_SEAHORSE, KRAKEN, ABYSS_RAY, LANTERN_JELLY, GOLDEN_KOI, SEA_CRAB -> WATER;
        };
    }

    public static Aspect of(String speciesId) {
        if (speciesId == null || speciesId.isEmpty()) return MOON;
        if (speciesId.startsWith("god:")) return com.soulcontinent.world.GodTombs.aspect(speciesId.substring(4));
        return of(BeastSpecies.byId(speciesId));
    }
}
