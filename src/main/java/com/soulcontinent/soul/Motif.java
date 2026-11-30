package com.soulcontinent.soul;

/**
 * Образ души для кинематографичного ульта 9-го кольца: что заполняет небо и землю.
 * CLOCK — циферблаты и стрелки, STARS — созвездия, PETALS — лепестки, FEATHERS — перья, BLADES — падающие клинки,
 * FLAMES — море огня, SNOW — ледяные кристаллы, THUNDER — молнии, NOTES — звуковые волны, EYES — глаза-печати,
 * WAVES — водные кольца, BONES — костяные шипы, SHADOW — тьма и разломы, HOLY — золотые крылья и свет.
 */
public enum Motif {
    CLOCK, STARS, PETALS, FEATHERS, BLADES, FLAMES, SNOW, THUNDER, NOTES, EYES, WAVES, BONES, SHADOW, HOLY;

    public static Motif of(MartialSoul s) {
        return switch (s) {
            case MOON_RABBIT, MOON_WOLF, STAR_MIRROR, STAR_STAFF, CRYSTAL_UNICORN, ICE_PHOENIX -> s == MartialSoul.ICE_PHOENIX ? SNOW : STARS;
            case FLAME_TIGER, BLAZE_LION, FLAME_CRANE, FIRE_PHOENIX, SUN_FLOWER, WHITE_TIGER -> FLAMES;
            case SHADOW_LEOPARD, GHOST_SPIDER, NETHER_CAT, DARK_PHOENIX, REAPER_SCYTHE, ABYSS_CENTIPEDE -> SHADOW;
            case SPIRIT_FOX, ETERNAL_SAKURA, BLOOD_ROSE, HEAVEN_LOTUS, ILLUSION_FAN -> PETALS;
            case MIST_DEER, GHOST_VINE, WILD_GRASS, JADE_BAMBOO, THOUSAND_CYPRESS, SILVER_EMPEROR_GRASS, STORM_EAGLE -> s == MartialSoul.STORM_EAGLE ? FEATHERS : PETALS;
            case IRON_BOAR, ROCK_BULL, STONE_TURTLE, MOUNTAIN_APE, CRUSH_HAMMER, RUSTY_HOE, JADE_SHIELD, BINDING_CHAIN -> CLOCK;
            case CRYSTAL_RHINO, FROST_OWL, FROST_LILY -> SNOW;
            case THUNDER_BEAR, THUNDER_SPEAR, AZURE_DRAGON -> THUNDER;
            case JADE_SERPENT, BLOOD_SCORPION, MANDALA_SERPENT, BONE_DRAGON -> BONES;
            case SHADOW_BLADE, SEVEN_KILL_SWORD, WIND_BOW -> BLADES;
            case SOUL_BELL, HEAVEN_HARP -> NOTES;
            case STAR_EYE, SPIRIT_BRUSH -> EYES;
            case SEA_TRIDENT -> WAVES;
            case GOLDEN_DRAGON, ANGEL_SWORD, SEVEN_PAGODA, SOUL_SAUSAGE -> HOLY;
            default -> STARS;
        };
    }
}
