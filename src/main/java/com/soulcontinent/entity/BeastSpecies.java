package com.soulcontinent.entity;

import com.soulcontinent.soul.SoulBoneType;

import static com.soulcontinent.entity.BeastSpecies.Ability.*;
import static com.soulcontinent.entity.BeastSpecies.Body.*;
import static com.soulcontinent.entity.BeastSpecies.External.*;
import static com.soulcontinent.entity.BeastSpecies.Voice.*;

/** Виды зверей духа. Возраст определяет размер, силу, навыки и кольцо души. */
public enum BeastSpecies {
    //            id               body      w     h   hp  dmg  spd    color     aggro  min  bone                     ext    voice    abilities
    MOON_RABBIT("moon_rabbit", QUAD, 0.5f, 0.5f, 8, 1.5, 0.34, 0xE8EEFF, 1000000, 10, SoulBoneType.LEFT_LEG, TAIL, RABBIT, LEAP),
    MOON_WOLF("moon_wolf", QUAD, 0.9f, 1.0f, 22, 4.0, 0.33, 0x9CC8FF, 1000, 10, SoulBoneType.LEFT_LEG, TAIL, WOLF, LEAP, ROAR),
    FLAME_TIGER("flame_tiger", QUAD, 1.2f, 1.25f, 30, 6.0, 0.31, 0xFF7A1E, 800, 50, SoulBoneType.RIGHT_ARM, TAIL, CAT, FIRE_BREATH, LEAP),
    SHADOW_LEOPARD("shadow_leopard", QUAD, 1.0f, 1.0f, 24, 6.5, 0.36, 0x7A5AC8, 500, 100, SoulBoneType.LEFT_ARM, TAIL, CAT, BLINK, LEAP),
    BLAZE_LION("blaze_lion", QUAD, 1.3f, 1.4f, 40, 7.0, 0.30, 0xFFB030, 600, 1000, SoulBoneType.TORSO, TAIL, CAT, FIRE_RING, ROAR),
    SPIRIT_FOX("spirit_fox", QUAD, 0.8f, 0.9f, 20, 4.5, 0.35, 0xFFE0F0, 2000, 100, SoulBoneType.HEAD, TAIL, FOX, FOX_FIRE, BLINK),
    MIST_DEER("mist_deer", QUAD, 1.0f, 1.6f, 26, 3.5, 0.34, 0xC0F0FF, 1000000, 10, SoulBoneType.HEAD, HORNS, DEER, HEAL_SELF, LEAP),
    IRON_BOAR("iron_boar", QUAD, 1.1f, 1.0f, 30, 5.0, 0.30, 0x8A6A5A, 300, 10, SoulBoneType.TORSO, HORNS, HOG, CHARGE),
    ROCK_BULL("rock_bull", QUAD, 1.3f, 1.4f, 40, 5.0, 0.27, 0xC9A67A, 3000, 50, SoulBoneType.TORSO, HORNS, COW, CHARGE, SLAM),
    CRYSTAL_RHINO("crystal_rhino", QUAD, 1.5f, 1.6f, 55, 7.0, 0.26, 0x9AF0FF, 800, 1000, SoulBoneType.EXTERNAL, HORNS, RHINO, CHARGE, CRYSTAL_SPIKES),
    THUNDER_BEAR("thunder_bear", QUAD, 1.3f, 1.5f, 44, 7.0, 0.26, 0x66D9FF, 2000, 100, SoulBoneType.LEFT_ARM, SHELL, BEAR, SLAM, LIGHTNING),
    STONE_TURTLE("stone_turtle", QUAD, 1.4f, 1.0f, 60, 4.0, 0.18, 0x7AA070, 1000000, 100, SoulBoneType.TORSO, SHELL, TURTLE, SHELL_GUARD, SLAM),
    MOUNTAIN_APE("mountain_ape", BIPED, 1.3f, 2.2f, 50, 8.0, 0.29, 0xB08A60, 1500, 1000, SoulBoneType.RIGHT_ARM, SHELL, APE, SLAM, ROCK_THROW),
    JADE_SERPENT("jade_serpent", SERPENT, 1.6f, 0.8f, 26, 5.0, 0.26, 0x3FE39A, 500, 10, SoulBoneType.HEAD, TAIL, SNAKE, POISON_SPIT, LIGHTNING),
    ABYSS_CENTIPEDE("abyss_centipede", CENTIPEDE, 1.4f, 0.7f, 30, 6.0, 0.30, 0xB040FF, 300, 1000, SoulBoneType.EXTERNAL, LEGS, SNAKE, POISON_SPIT, CHARGE),
    GHOST_SPIDER("ghost_spider", SPIDER, 1.3f, 0.8f, 24, 4.0, 0.32, 0xA070FF, 300, 10, SoulBoneType.EXTERNAL, LEGS, SPIDERV, WEB, POISON_SPIT),
    BLOOD_SCORPION("blood_scorpion", SCORPION, 1.4f, 0.9f, 32, 6.0, 0.30, 0xFF3048, 200, 100, SoulBoneType.EXTERNAL, LEGS, SPIDERV, STING, WEB),
    FLAME_CRANE("flame_crane", BIRD, 0.9f, 1.4f, 26, 5.5, 0.30, 0xFF5A2A, 1500, 1000, SoulBoneType.EXTERNAL, WINGS, BIRDV, DIVE, FIRE_BREATH),
    STORM_EAGLE("storm_eagle", BIRD, 1.0f, 1.0f, 28, 6.0, 0.30, 0x80C8FF, 800, 100, SoulBoneType.EXTERNAL, WINGS, BIRDV, DIVE, LIGHTNING),
    FROST_OWL("frost_owl", BIRD, 0.8f, 0.9f, 22, 4.5, 0.28, 0xD8F4FF, 1500, 100, SoulBoneType.HEAD, WINGS, BIRDV, ICE_BREATH, DIVE);

    public enum Body { QUAD, BIPED, SERPENT, CENTIPEDE, SPIDER, SCORPION, BIRD }

    /** Каким становится внешняя кость души этого вида. */
    public enum External { WINGS, LEGS, TAIL, HORNS, SHELL }

    public enum Voice { RABBIT, WOLF, CAT, FOX, DEER, HOG, COW, RHINO, BEAR, TURTLE, APE, SNAKE, SPIDERV, BIRDV }

    public enum Ability {
        LEAP, ROAR, FIRE_BREATH, ICE_BREATH, POISON_SPIT, CHARGE, WEB, SLAM, LIGHTNING, DIVE, BLINK,
        FIRE_RING, FOX_FIRE, HEAL_SELF, CRYSTAL_SPIKES, SHELL_GUARD, ROCK_THROW, STING
    }

    public final String id;
    public final Body body;
    public final float width, height;
    public final double baseHealth, baseDamage, speed;
    public final int color;
    /** С какого возраста зверь нападает первым. */
    public final int aggroAge;
    /** Минимальный возраст: некоторые виды не бывают совсем молодыми. */
    public final int minAge;
    public final SoulBoneType favoredBone;
    public final External external;
    public final Voice voice;
    public final Ability[] abilities;

    BeastSpecies(String id, Body body, float width, float height, double baseHealth, double baseDamage, double speed, int color,
                 int aggroAge, int minAge, SoulBoneType favoredBone, External external, Voice voice, Ability... abilities) {
        this.id = id;
        this.body = body;
        this.width = width;
        this.height = height;
        this.baseHealth = baseHealth;
        this.baseDamage = baseDamage;
        this.speed = speed;
        this.color = color;
        this.aggroAge = aggroAge;
        this.minAge = minAge;
        this.favoredBone = favoredBone;
        this.external = external;
        this.voice = voice;
        this.abilities = abilities;
    }

    public boolean flying() {
        return body == BIRD;
    }

    public boolean has(Ability a) {
        for (Ability x : abilities) if (x == a) return true;
        return false;
    }

    public static BeastSpecies byId(String id) {
        if (id != null && id.indexOf('#') >= 0) id = id.substring(0, id.indexOf('#'));
        for (BeastSpecies s : values()) if (s.id.equals(id)) return s;
        return MOON_WOLF;
    }
}
