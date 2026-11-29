package com.soulcontinent.soul;

import com.soulcontinent.entity.BeastSpecies;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;

import static com.soulcontinent.soul.SkillEffect.*;

/**
 * 40 боевых душ: 20 звериных (каждая — дух одного из видов зверей), 8 растительных, 12 орудийных.
 * У каждой души своя последовательность из 9 навыков; 7-й — всегда Истинное тело.
 * Итоговый навык = душа × номер кольца × аспект кольца (стихия убитого зверя).
 */
public enum MartialSoul {
    NONE("none", SoulKind.NONE, 0xFFFFFF, 0, 0.0, null, null, false),

    // ---------------- звериные души
    MOON_RABBIT("moon_rabbit", SoulKind.BEAST, 0xE8EEFF, 14, 0.85, BeastSpecies.MOON_RABBIT, null, false,
            BLINK, HEAL, LEAP_SLAM, SHIELD, SPIRIT_SWARM, DOMAIN, TRUE_BODY, REFLECT, STARFALL),
    MOON_WOLF("moon_wolf", SoulKind.BEAST, 0x9CC8FF, 12, 1.0, BeastSpecies.MOON_WOLF, null, false,
            DASH_STRIKE, ROAR, EMPOWER, BARRAGE, BLINK, DOMAIN, TRUE_BODY, LEAP_SLAM, METEOR),
    FLAME_TIGER("flame_tiger", SoulKind.BEAST, 0xFF7A1E, 9, 1.1, BeastSpecies.FLAME_TIGER, null, false,
            LEAP_SLAM, FLAME_BURST, EMPOWER, ROAR, SLAM, SHIELD, TRUE_BODY, BLADE_STORM, METEOR),
    SHADOW_LEOPARD("shadow_leopard", SoulKind.BEAST, 0x9A6AE8, 7, 1.12, BeastSpecies.SHADOW_LEOPARD, null, false,
            BLINK, DASH_STRIKE, WEAKEN, BLADE_STORM, PULL, POISON_CLOUD, TRUE_BODY, DOMAIN, STARFALL),
    BLAZE_LION("blaze_lion", SoulKind.BEAST, 0xFFB030, 5, 1.2, BeastSpecies.BLAZE_LION, null, false,
            ROAR, FLAME_BURST, SHIELD, EMPOWER, SLAM, HEAL, TRUE_BODY, DOMAIN, METEOR),
    SPIRIT_FOX("spirit_fox", SoulKind.BEAST, 0xFFB8E8, 4, 1.2, BeastSpecies.SPIRIT_FOX, null, false,
            SPIRIT_SWARM, BLINK, WEAKEN, BOLT, REFLECT, PULL, TRUE_BODY, DOMAIN, STARFALL),
    MIST_DEER("mist_deer", SoulKind.BEAST, 0xC0F0FF, 8, 0.95, BeastSpecies.MIST_DEER, null, false,
            HEAL, ROOT, BLINK, SHIELD, BARRAGE, DOMAIN, TRUE_BODY, SPIRIT_SWARM, GRAVITY_WELL),
    IRON_BOAR("iron_boar", SoulKind.BEAST, 0xB08A70, 10, 1.0, BeastSpecies.IRON_BOAR, null, false,
            DASH_STRIKE, SLAM, SHIELD, EMPOWER, LEAP_SLAM, ROAR, TRUE_BODY, BLADE_STORM, METEOR),
    ROCK_BULL("rock_bull", SoulKind.BEAST, 0xC9A67A, 9, 1.05, BeastSpecies.ROCK_BULL, null, false,
            TOOL_STRIKE, DASH_STRIKE, SHIELD, SLAM, ROAR, EMPOWER, TRUE_BODY, GRAVITY_WELL, METEOR),
    CRYSTAL_RHINO("crystal_rhino", SoulKind.BEAST, 0x9AF0FF, 5, 1.15, BeastSpecies.CRYSTAL_RHINO, null, false,
            DASH_STRIKE, FROST_NOVA, SHIELD, BARRAGE, SLAM, REFLECT, TRUE_BODY, DOMAIN, STARFALL),
    THUNDER_BEAR("thunder_bear", SoulKind.BEAST, 0x66D9FF, 7, 1.1, BeastSpecies.THUNDER_BEAR, null, false,
            TOOL_STRIKE, ROAR, SHIELD, SLAM, LIGHTNING, EMPOWER, TRUE_BODY, DOMAIN, METEOR),
    STONE_TURTLE("stone_turtle", SoulKind.BEAST, 0x8ACF80, 8, 0.95, BeastSpecies.STONE_TURTLE, null, false,
            SHIELD, SLAM, REFLECT, HEAL, PULL, DOMAIN, TRUE_BODY, GRAVITY_WELL, METEOR),
    MOUNTAIN_APE("mountain_ape", SoulKind.BEAST, 0xD0A070, 6, 1.15, BeastSpecies.MOUNTAIN_APE, null, false,
            TOOL_STRIKE, LEAP_SLAM, ROAR, BOLT, EMPOWER, SLAM, TRUE_BODY, BLADE_STORM, METEOR),
    JADE_SERPENT("jade_serpent", SoulKind.BEAST, 0x3FE39A, 7, 1.15, BeastSpecies.JADE_SERPENT, null, false,
            BOLT, POISON_CLOUD, ROOT, BLINK, LIGHTNING, SHIELD, TRUE_BODY, DOMAIN, METEOR),
    ABYSS_CENTIPEDE("abyss_centipede", SoulKind.BEAST, 0xC060FF, 5, 1.12, BeastSpecies.ABYSS_CENTIPEDE, null, false,
            POISON_CLOUD, DASH_STRIKE, PULL, WEAKEN, BARRAGE, BLADE_STORM, TRUE_BODY, GRAVITY_WELL, STARFALL),
    GHOST_SPIDER("ghost_spider", SoulKind.BEAST, 0xB088FF, 7, 1.05, BeastSpecies.GHOST_SPIDER, null, false,
            ROOT, BOLT, PULL, POISON_CLOUD, WEAKEN, BLINK, TRUE_BODY, DOMAIN, GRAVITY_WELL),
    BLOOD_SCORPION("blood_scorpion", SoulKind.BEAST, 0xFF4058, 6, 1.12, BeastSpecies.BLOOD_SCORPION, null, false,
            DASH_STRIKE, POISON_CLOUD, WEAKEN, BLADE_STORM, ROOT, EMPOWER, TRUE_BODY, PULL, METEOR),
    FLAME_CRANE("flame_crane", SoulKind.BEAST, 0xFF6A3A, 3, 1.25, BeastSpecies.FLAME_CRANE, null, false,
            BOLT, FLAME_BURST, BLINK, BARRAGE, HEAL, SPIRIT_SWARM, TRUE_BODY, DOMAIN, STARFALL),
    STORM_EAGLE("storm_eagle", SoulKind.BEAST, 0x88CCFF, 4, 1.2, BeastSpecies.STORM_EAGLE, null, false,
            DASH_STRIKE, LIGHTNING, BARRAGE, BLINK, SPIRIT_SWARM, ROAR, TRUE_BODY, BLADE_STORM, STARFALL),
    FROST_OWL("frost_owl", SoulKind.BEAST, 0xD8F4FF, 4, 1.15, BeastSpecies.FROST_OWL, null, false,
            BOLT, FROST_NOVA, WEAKEN, SPIRIT_SWARM, BLINK, SHIELD, TRUE_BODY, DOMAIN, GRAVITY_WELL),

    // ---------------- растительные души
    FROST_LILY("frost_lily", SoulKind.PLANT, 0xB8F0FF, 7, 1.0, null, "soul_lily", true,
            BOLT, ROOT, HEAL, FROST_NOVA, SHIELD, BARRAGE, TRUE_BODY, DOMAIN, METEOR),
    GHOST_VINE("ghost_vine", SoulKind.PLANT, 0x7BFF9E, 9, 0.95, null, "soul_vine", false,
            ROOT, HEAL, POISON_CLOUD, BARRAGE, SHIELD, WEAKEN, TRUE_BODY, DOMAIN, GRAVITY_WELL),
    WILD_GRASS("wild_grass", SoulKind.PLANT, 0x8FD14F, 22, 0.45, null, "soul_vine", false,
            ROOT, HEAL, POISON_CLOUD, SHIELD, BARRAGE, WEAKEN, TRUE_BODY, DOMAIN, METEOR),
    BLOOD_ROSE("blood_rose", SoulKind.PLANT, 0xFF3060, 5, 1.1, null, "soul_rose", false,
            BARRAGE, WEAKEN, ROOT, HEAL, BLADE_STORM, PULL, TRUE_BODY, DOMAIN, STARFALL),
    HEAVEN_LOTUS("heaven_lotus", SoulKind.PLANT, 0xFFD8F0, 3, 1.1, null, "soul_lotus", true,
            HEAL, SHIELD, BOLT, REFLECT, EMPOWER, SPIRIT_SWARM, TRUE_BODY, DOMAIN, STARFALL),
    JADE_BAMBOO("jade_bamboo", SoulKind.PLANT, 0x60E090, 7, 1.0, null, "soul_bamboo", false,
            TOOL_STRIKE, BARRAGE, ROOT, SHIELD, BLADE_STORM, LEAP_SLAM, TRUE_BODY, DOMAIN, METEOR),
    SUN_FLOWER("sun_flower", SoulKind.PLANT, 0xFFD040, 6, 1.0, null, "soul_sunflower", true,
            BOLT, HEAL, FLAME_BURST, EMPOWER, SHIELD, BARRAGE, TRUE_BODY, DOMAIN, METEOR),
    ETERNAL_SAKURA("eternal_sakura", SoulKind.PLANT, 0xFFA8D0, 4, 1.1, null, "soul_sakura", false,
            BARRAGE, BLINK, HEAL, WEAKEN, SPIRIT_SWARM, BLADE_STORM, TRUE_BODY, DOMAIN, STARFALL),

    // ---------------- орудийные души
    CRUSH_HAMMER("crush_hammer", SoulKind.TOOL, 0xFFB347, 5, 1.3, null, "soul_hammer", false,
            TOOL_STRIKE, SLAM, EMPOWER, ROAR, DASH_STRIKE, SHIELD, TRUE_BODY, LIGHTNING, METEOR),
    SHADOW_BLADE("shadow_blade", SoulKind.TOOL, 0xB066FF, 7, 1.15, null, "soul_blade", false,
            DASH_STRIKE, BLINK, BARRAGE, WEAKEN, EMPOWER, POISON_CLOUD, TRUE_BODY, DOMAIN, METEOR),
    STAR_MIRROR("star_mirror", SoulKind.TOOL, 0xFFF3A0, 5, 0.9, null, "soul_mirror", true,
            HEAL, SHIELD, WEAKEN, REFLECT, EMPOWER, BOLT, TRUE_BODY, DOMAIN, METEOR),
    RUSTY_HOE("rusty_hoe", SoulKind.TOOL, 0xA0815C, 22, 0.45, null, "soul_hoe", false,
            TOOL_STRIKE, SLAM, EMPOWER, SHIELD, ROAR, HEAL, TRUE_BODY, DOMAIN, METEOR),
    THUNDER_SPEAR("thunder_spear", SoulKind.TOOL, 0x7FD4FF, 5, 1.2, null, "soul_spear", false,
            DASH_STRIKE, LIGHTNING, BOLT, PULL, EMPOWER, BLADE_STORM, TRUE_BODY, DOMAIN, STARFALL),
    WIND_BOW("wind_bow", SoulKind.TOOL, 0xA8FFD8, 6, 1.1, null, "soul_bow", false,
            BOLT, BARRAGE, BLINK, SPIRIT_SWARM, WEAKEN, LEAP_SLAM, TRUE_BODY, DOMAIN, STARFALL),
    SOUL_BELL("soul_bell", SoulKind.TOOL, 0xFFE070, 4, 1.0, null, "soul_bell", true,
            ROAR, SHIELD, WEAKEN, HEAL, PULL, REFLECT, TRUE_BODY, DOMAIN, GRAVITY_WELL),
    ILLUSION_FAN("illusion_fan", SoulKind.TOOL, 0xFF90E0, 4, 1.1, null, "soul_fan", false,
            BARRAGE, BLINK, WEAKEN, FLAME_BURST, SPIRIT_SWARM, REFLECT, TRUE_BODY, DOMAIN, STARFALL),
    BINDING_CHAIN("binding_chain", SoulKind.TOOL, 0xC0C8D8, 5, 1.1, null, "soul_chain", false,
            PULL, ROOT, TOOL_STRIKE, WEAKEN, BLADE_STORM, SHIELD, TRUE_BODY, GRAVITY_WELL, METEOR),
    STAR_STAFF("star_staff", SoulKind.TOOL, 0xD0B8FF, 3, 1.2, null, "soul_staff", false,
            BOLT, HEAL, LIGHTNING, SHIELD, SPIRIT_SWARM, EMPOWER, TRUE_BODY, DOMAIN, STARFALL),
    SPIRIT_BRUSH("spirit_brush", SoulKind.TOOL, 0x404050, 4, 1.05, null, "soul_brush", false,
            BOLT, ROOT, WEAKEN, BARRAGE, HEAL, PULL, TRUE_BODY, DOMAIN, GRAVITY_WELL),
    JADE_SHIELD("jade_shield", SoulKind.TOOL, 0x60D8A8, 6, 1.0, null, "soul_shield", false,
            SHIELD, REFLECT, SLAM, TOOL_STRIKE, HEAL, ROAR, TRUE_BODY, DOMAIN, METEOR);

    public final String id;
    public final SoulKind kind;
    public final int color;
    public final int weight;
    public final double powerMult;
    public final BeastSpecies avatar;
    /** id предмета-проекции (для растительных и орудийных душ). */
    public final String tool;
    /** Проекция парит над плечом, а не лежит в руке. */
    public final boolean floating;
    private final SkillEffect[] skills;

    MartialSoul(String id, SoulKind kind, int color, int weight, double powerMult, BeastSpecies avatar, String tool, boolean floating, SkillEffect... skills) {
        this.id = id;
        this.kind = kind;
        this.color = color;
        this.weight = weight;
        this.powerMult = powerMult;
        this.avatar = avatar;
        this.tool = tool;
        this.floating = floating;
        this.skills = skills;
    }

    public boolean isUseless() {
        return this == RUSTY_HOE || this == WILD_GRASS;
    }

    public SkillEffect skill(int ringIndex) {
        if (ringIndex < 0 || ringIndex >= skills.length) return null;
        return skills[ringIndex];
    }

    public Component displayName() {
        return Component.translatable("soul.soulcontinent." + id);
    }

    /** Базовое имя навыка кольца (без аспекта). */
    public Component skillName(int ringIndex) {
        return Component.translatable("skill.soulcontinent." + id + "." + (ringIndex + 1));
    }

    /** Полное имя навыка: зависит от души, номера кольца и аспекта (вида убитого зверя). */
    public Component skillName(int ringIndex, Aspect aspect) {
        return Component.translatable("skill.soulcontinent.full", skillName(ringIndex), aspect.displayName());
    }

    public static MartialSoul byId(String id) {
        for (MartialSoul s : values()) if (s.id.equals(id)) return s;
        return NONE;
    }

    public static MartialSoul roll(RandomSource rnd) {
        return rollExcept(rnd, NONE);
    }

    public static MartialSoul rollExcept(RandomSource rnd, MartialSoul except) {
        int total = 0;
        for (MartialSoul s : values()) if (s != except) total += s.weight;
        int r = rnd.nextInt(Math.max(1, total));
        for (MartialSoul s : values()) {
            if (s == except) continue;
            r -= s.weight;
            if (r < 0) return s;
        }
        return MOON_WOLF;
    }

    /** Врождённая сила души 0..10. 10 — «полная врождённая сила души», очень редко. */
    public static int rollInnate(MartialSoul soul, RandomSource rnd) {
        if (soul.isUseless()) return rnd.nextInt(100) < 8 ? 1 : 0;
        int r = rnd.nextInt(1000);
        if (r < 6) return 10;
        if (r < 30) return 9;
        if (r < 80) return 8;
        if (r < 170) return 7;
        if (r < 320) return 6;
        if (r < 520) return 5;
        if (r < 700) return 4;
        if (r < 840) return 3;
        if (r < 940) return 2;
        return 1;
    }
}
