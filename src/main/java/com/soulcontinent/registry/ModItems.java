package com.soulcontinent.registry;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.entity.BeastSpecies;
import com.soulcontinent.item.*;
import com.soulcontinent.soul.SoulBoneType;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, SoulContinent.MODID);

    // Блоки
    public static final RegistryObject<Item> AWAKENING_ALTAR = ITEMS.register("awakening_altar",
            () -> new BlockItem(ModBlocks.AWAKENING_ALTAR.get(), new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SOUL_STONE = block("soul_stone", ModBlocks.SOUL_STONE);
    public static final RegistryObject<Item> SOUL_STONE_GLOWING = block("soul_stone_glowing", ModBlocks.SOUL_STONE_GLOWING);
    public static final RegistryObject<Item> SPIRIT_LOG = block("spirit_log", ModBlocks.SPIRIT_LOG);
    public static final RegistryObject<Item> SPIRIT_PLANKS = block("spirit_planks", ModBlocks.SPIRIT_PLANKS);
    public static final RegistryObject<Item> SPIRIT_LEAVES_AZURE = block("spirit_leaves_azure", ModBlocks.SPIRIT_LEAVES_AZURE);
    public static final RegistryObject<Item> SPIRIT_LEAVES_VIOLET = block("spirit_leaves_violet", ModBlocks.SPIRIT_LEAVES_VIOLET);
    public static final RegistryObject<Item> SPIRIT_LEAVES_GOLD = block("spirit_leaves_gold", ModBlocks.SPIRIT_LEAVES_GOLD);
    public static final RegistryObject<Item> SPIRIT_LEAVES_CRIMSON = block("spirit_leaves_crimson", ModBlocks.SPIRIT_LEAVES_CRIMSON);
    public static final RegistryObject<Item> SPIRIT_GRASS = block("spirit_grass", ModBlocks.SPIRIT_GRASS);

    // Духовные травы: блок-растение + съедобный предмет
    public static final RegistryObject<Item> MOON_ORCHID = herb("moon_orchid", ModBlocks.MOON_ORCHID, SpiritHerbItem.Kind.MOON_ORCHID);
    public static final RegistryObject<Item> BLOOD_GINSENG = herb("blood_ginseng", ModBlocks.BLOOD_GINSENG, SpiritHerbItem.Kind.BLOOD_GINSENG);
    public static final RegistryObject<Item> ICE_LOTUS = herb("ice_lotus", ModBlocks.ICE_LOTUS, SpiritHerbItem.Kind.ICE_LOTUS);
    public static final RegistryObject<Item> FLAME_LILY = herb("flame_lily", ModBlocks.FLAME_LILY, SpiritHerbItem.Kind.FLAME_LILY);
    public static final RegistryObject<Item> SKY_PEONY = herb("sky_peony", ModBlocks.SKY_PEONY, SpiritHerbItem.Kind.SKY_PEONY);
    public static final RegistryObject<Item> GHOST_MUSHROOM = herb("ghost_mushroom", ModBlocks.GHOST_MUSHROOM, SpiritHerbItem.Kind.GHOST_MUSHROOM);
    public static final RegistryObject<Item> SNOW_CHRYSANTHEMUM = herb("snow_chrysanthemum", ModBlocks.SNOW_CHRYSANTHEMUM, SpiritHerbItem.Kind.SNOW_CHRYSANTHEMUM);
    public static final RegistryObject<Item> SUN_GRASS = herb("sun_grass", ModBlocks.SUN_GRASS, SpiritHerbItem.Kind.SUN_GRASS);

    // Инструменты мастера души
    public static final RegistryObject<Item> SOUL_ORB = ITEMS.register("soul_orb",
            () -> new SoulOrbItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> SOUL_SCROLL = ITEMS.register("soul_scroll",
            () -> new SoulScrollItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    // Трофеи зверей духа
    public static final RegistryObject<Item> BEAST_HIDE = ITEMS.register("beast_hide", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BEAST_BLOOD = ITEMS.register("beast_blood", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> BEAST_MEAT = ITEMS.register("beast_meat",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationMod(0.4f).meat().build())));
    public static final RegistryObject<Item> COOKED_BEAST_MEAT = ITEMS.register("cooked_beast_meat",
            () -> new SoulFoodItem(new Item.Properties().food(new FoodProperties.Builder().nutrition(9).saturationMod(0.9f).meat().build()), 15));
    public static final RegistryObject<Item> SOUL_CRYSTAL = ITEMS.register("soul_crystal", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    /** Ядра зверей духа по цвету кольца: белое, жёлтое, фиолетовое, чёрное, красное. */
    public static final List<RegistryObject<Item>> BEAST_CORES = new ArrayList<>();
    static {
        String[] names = {"white", "yellow", "purple", "black", "red"};
        Rarity[] r = {Rarity.COMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.EPIC, Rarity.EPIC};
        for (int i = 0; i < 5; i++) {
            final int t = i;
            BEAST_CORES.add(ITEMS.register("beast_core_" + names[i], () -> new BeastCoreItem(t, new Item.Properties().rarity(r[t]))));
        }
    }

    // Монеты душ — валюта континента
    public static final RegistryObject<Item> COPPER_SOUL_COIN = ITEMS.register("copper_soul_coin", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SILVER_SOUL_COIN = ITEMS.register("silver_soul_coin", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GOLD_SOUL_COIN = ITEMS.register("gold_soul_coin", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    // Пилюли
    public static final RegistryObject<Item> SOUL_POWER_PILL = ITEMS.register("soul_power_pill", () -> new PillItem(PillItem.Kind.SOUL_POWER));
    public static final RegistryObject<Item> MERIDIAN_PILL = ITEMS.register("meridian_pill", () -> new PillItem(PillItem.Kind.MERIDIAN));
    public static final RegistryObject<Item> RECOVERY_PILL = ITEMS.register("recovery_pill", () -> new PillItem(PillItem.Kind.RECOVERY));
    // v4: травы, части зверей, пилюли
    public static final RegistryObject<Item> EIGHT_PETAL_LOTUS = herb("eight_petal_lotus", ModBlocks.EIGHT_PETAL_LOTUS, SpiritHerbItem.Kind.EIGHT_PETAL_LOTUS);
    public static final RegistryObject<Item> WIND_REED = herb("wind_reed", ModBlocks.WIND_REED, SpiritHerbItem.Kind.WIND_REED);
    public static final RegistryObject<Item> STAR_MOSS = herb("star_moss", ModBlocks.STAR_MOSS, SpiritHerbItem.Kind.STAR_MOSS);
    public static final RegistryObject<Item> DRAGON_FERN = herb("dragon_fern", ModBlocks.DRAGON_FERN, SpiritHerbItem.Kind.DRAGON_FERN);
    public static final RegistryObject<Item> JADE_GINSENG = herb("jade_ginseng", ModBlocks.JADE_GINSENG, SpiritHerbItem.Kind.JADE_GINSENG);
    public static final RegistryObject<Item> FROST_CRYSTAL_FLOWER = herb("frost_crystal_flower", ModBlocks.FROST_CRYSTAL_FLOWER, SpiritHerbItem.Kind.FROST_CRYSTAL_FLOWER);
    public static final RegistryObject<Item> SAND_SUNBLOOM = herb("sand_sunbloom", ModBlocks.SAND_SUNBLOOM, SpiritHerbItem.Kind.SAND_SUNBLOOM);
    public static final RegistryObject<Item> NIGHT_POISON_LILY = herb("night_poison_lily", ModBlocks.NIGHT_POISON_LILY, SpiritHerbItem.Kind.NIGHT_POISON_LILY);
    public static final RegistryObject<Item> BEAST_FANG = ITEMS.register("beast_fang", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> BEAST_CLAW = ITEMS.register("beast_claw", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SPIRIT_PELT = ITEMS.register("spirit_pelt", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SPIRIT_FEATHER = ITEMS.register("spirit_feather", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SERPENT_SCALE = ITEMS.register("serpent_scale", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SPIRIT_HORN = ITEMS.register("spirit_horn", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SHELL_FRAGMENT = ITEMS.register("shell_fragment", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SPIRIT_SILK = ITEMS.register("spirit_silk", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> VENOM_STINGER = ITEMS.register("venom_stinger", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> INK_SAC_ABYSS = ITEMS.register("ink_sac_abyss", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SEA_PEARL = ITEMS.register("sea_pearl", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> DRAGON_SCALE = ITEMS.register("dragon_scale", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> PHOENIX_PLUME = ITEMS.register("phoenix_plume", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> CRYSTAL_SHARD = ITEMS.register("crystal_shard", () -> new com.soulcontinent.item.BeastPartItem(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> CLEAR_MIND_PILL = ITEMS.register("clear_mind_pill", () -> new PillItem(PillItem.Kind.CLEAR_MIND));
    public static final RegistryObject<Item> IRON_SKIN_PILL = ITEMS.register("iron_skin_pill", () -> new PillItem(PillItem.Kind.IRON_SKIN));
    public static final RegistryObject<Item> WIND_STEP_PILL = ITEMS.register("wind_step_pill", () -> new PillItem(PillItem.Kind.WIND_STEP));
    public static final RegistryObject<Item> MERIDIAN_EXPANSION_PILL = ITEMS.register("meridian_expansion_pill", () -> new PillItem(PillItem.Kind.MERIDIAN_EXPANSION));
    public static final RegistryObject<Item> BONE_FORGING_PILL = ITEMS.register("bone_forging_pill", () -> new PillItem(PillItem.Kind.BONE_FORGING));
    public static final RegistryObject<Item> DIVINE_ESSENCE_PILL = ITEMS.register("divine_essence_pill", () -> new PillItem(PillItem.Kind.DIVINE_ESSENCE));
    public static final RegistryObject<Item> TEMPERING_PILL = ITEMS.register("tempering_pill", () -> new PillItem(PillItem.Kind.BODY_TEMPERING));
    public static final RegistryObject<Item> BREAKTHROUGH_PILL = ITEMS.register("breakthrough_pill", () -> new PillItem(PillItem.Kind.BREAKTHROUGH));

    // Алхимия, ритуалы, быт мастера души (объёмные блоки)
    public static final RegistryObject<Item> ALCHEMY_CAULDRON = block("alchemy_cauldron", ModBlocks.ALCHEMY_CAULDRON);
    public static final RegistryObject<Item> INCENSE_BURNER = block("incense_burner", ModBlocks.INCENSE_BURNER);
    public static final RegistryObject<Item> MEDITATION_CUSHION = block("meditation_cushion", ModBlocks.MEDITATION_CUSHION);
    public static final RegistryObject<Item> SOUL_LANTERN = block("soul_lantern", ModBlocks.SOUL_LANTERN);
    public static final RegistryObject<Item> REBIRTH_ALTAR = ITEMS.register("rebirth_altar", () -> new BlockItem(ModBlocks.REBIRTH_ALTAR.get(), new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> SHATTER_ALTAR = ITEMS.register("shatter_altar", () -> new BlockItem(ModBlocks.SHATTER_ALTAR.get(), new Item.Properties().rarity(Rarity.EPIC)));

    // ---------------- v4: объёмные рабочие блоки и полезные предметы
    public static final RegistryObject<Item> SECT_BANNER = block("sect_banner", ModBlocks.SECT_BANNER);
    public static final RegistryObject<Item> WAR_DRUM = block("war_drum", ModBlocks.WAR_DRUM);
    public static final RegistryObject<Item> SPIRIT_FOUNTAIN = block("spirit_fountain", ModBlocks.SPIRIT_FOUNTAIN);
    public static final RegistryObject<Item> WIND_CHIME = block("wind_chime", ModBlocks.WIND_CHIME);
    public static final RegistryObject<Item> ANCESTRAL_TABLET = block("ancestral_tablet", ModBlocks.ANCESTRAL_TABLET);
    public static final RegistryObject<Item> LOTUS_POOL = block("lotus_pool", ModBlocks.LOTUS_POOL);
    public static final RegistryObject<Item> ICE_BRAZIER = block("ice_brazier", ModBlocks.ICE_BRAZIER);
    public static final RegistryObject<Item> HERB_PLANTER = block("herb_planter", ModBlocks.HERB_PLANTER);
    public static final RegistryObject<Item> GATHERING_ARRAY = block("gathering_array", ModBlocks.GATHERING_ARRAY);
    public static final RegistryObject<Item> CORE_LAMP = block("core_lamp", ModBlocks.CORE_LAMP);
    public static final RegistryObject<Item> RETURN_STONE = block("return_stone", ModBlocks.RETURN_STONE);
    public static final RegistryObject<Item> WEAPON_RACK = block("weapon_rack", ModBlocks.WEAPON_RACK);
    public static final RegistryObject<Item> TRAINING_DUMMY = block("training_dummy", ModBlocks.TRAINING_DUMMY);
    public static final RegistryObject<Item> STAR_GLOBE = block("star_globe", ModBlocks.STAR_GLOBE);
    public static final RegistryObject<Item> BEAST_TRAP = block("beast_trap", ModBlocks.BEAST_TRAP);
    public static final RegistryObject<Item> ALCHEMY_SHELF = block("alchemy_shelf", ModBlocks.ALCHEMY_SHELF);
    public static final RegistryObject<Item> STONE_LANTERN = block("stone_lantern", ModBlocks.STONE_LANTERN);
    public static final RegistryObject<Item> GUARDIAN_STATUE = block("guardian_statue", ModBlocks.GUARDIAN_STATUE);
    public static final RegistryObject<Item> GOD_ALTAR = block("god_altar", ModBlocks.GOD_ALTAR);
    public static final RegistryObject<Item> SOUL_COMPASS = ITEMS.register("soul_compass", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.SOUL_COMPASS, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> BEAST_TRACKER = ITEMS.register("beast_tracker", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.BEAST_TRACKER, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> APPRAISAL_MIRROR = ITEMS.register("appraisal_mirror", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.APPRAISAL_MIRROR, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> MANA_ELIXIR = ITEMS.register("mana_elixir", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.MANA_ELIXIR, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SPIRIT_WINE = ITEMS.register("spirit_wine", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.SPIRIT_WINE, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> IMMORTAL_PEACH = ITEMS.register("immortal_peach", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.IMMORTAL_PEACH, new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> DRAGON_BLOOD = ITEMS.register("dragon_blood", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.DRAGON_BLOOD, new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> BODHI_BEADS = ITEMS.register("bodhi_beads", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.BODHI_BEADS, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> JADE_PENDANT = ITEMS.register("jade_pendant", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.JADE_PENDANT, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> FOREST_SCROLL = ITEMS.register("forest_scroll", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.FOREST_SCROLL, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> BEAST_BAIT = ITEMS.register("beast_bait", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.BEAST_BAIT, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> TOMB_MAP = ITEMS.register("tomb_map", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.TOMB_MAP, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> SEA_CONCH = ITEMS.register("sea_conch", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.SEA_CONCH, new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> PHOENIX_FEATHER = ITEMS.register("phoenix_feather", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.PHOENIX_FEATHER, new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> BEAST_NET = ITEMS.register("beast_net", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.BEAST_NET, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> THUNDER_BOMB = ITEMS.register("thunder_bomb", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.THUNDER_BOMB, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> CLEAR_SKY_TEA = ITEMS.register("clear_sky_tea", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.CLEAR_SKY_TEA, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SHADOW_POWDER = ITEMS.register("shadow_powder", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.SHADOW_POWDER, new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SECRET_MANUAL = ITEMS.register("secret_manual", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.SECRET_MANUAL, new Item.Properties().stacksTo(16).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> JADE_FLUTE = ITEMS.register("jade_flute", () -> new com.soulcontinent.item.UtilityItem(com.soulcontinent.item.UtilityItem.Kind.JADE_FLUTE, new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> SOUL_DART = ITEMS.register("soul_dart", () -> new NeedleItem(new Item.Properties().stacksTo(32)));
    public static final RegistryObject<Item> PILL_BOOK = ITEMS.register("pill_book", () -> new com.soulcontinent.item.PillBookItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> RETURN_TALISMAN = ITEMS.register("return_talisman", () -> new ReturnTalismanItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    // Оружие и снаряжение
    public static final RegistryObject<Item> SPIRIT_BLADE = ITEMS.register("spirit_blade",
            () -> new SwordItem(ModTiers.SPIRIT_STEEL, 5, -2.2f, new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> THROWING_NEEDLES = ITEMS.register("throwing_needles",
            () -> new NeedleItem(new Item.Properties().stacksTo(32)));
    public static final RegistryObject<Item> HIDE_HELMET = armor("beast_hide_helmet", ArmorItem.Type.HELMET);
    public static final RegistryObject<Item> HIDE_CHESTPLATE = armor("beast_hide_chestplate", ArmorItem.Type.CHESTPLATE);
    public static final RegistryObject<Item> HIDE_LEGGINGS = armor("beast_hide_leggings", ArmorItem.Type.LEGGINGS);
    public static final RegistryObject<Item> HIDE_BOOTS = armor("beast_hide_boots", ArmorItem.Type.BOOTS);

    // Проекции орудийных боевых душ (для рендера в руке и истинного тела)
    public static final RegistryObject<Item> SOUL_HAMMER = ITEMS.register("soul_hammer", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SOUL_BLADE = ITEMS.register("soul_blade", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SOUL_MIRROR = ITEMS.register("soul_mirror", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SOUL_LILY = ITEMS.register("soul_lily", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SOUL_VINE = ITEMS.register("soul_vine", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SOUL_HOE = ITEMS.register("soul_hoe", () -> new Item(new Item.Properties().stacksTo(1)));
    static {
        for (String t : new String[]{"soul_spear", "soul_bow", "soul_bell", "soul_fan", "soul_chain", "soul_staff", "soul_brush", "soul_shield",
                "soul_rose", "soul_lotus", "soul_bamboo", "soul_sunflower", "soul_sakura",
                "soul_pagoda", "soul_kill_sword", "soul_scythe", "soul_trident", "soul_harp", "soul_eye", "soul_angel_sword", "soul_sausage",
                "soul_cypress", "soul_silver_grass"}) {
            ITEMS.register(t, () -> new Item(new Item.Properties().stacksTo(1)));
        }
    }

    public static final Map<SoulBoneType, RegistryObject<Item>> SOUL_BONES = new EnumMap<>(SoulBoneType.class);
    static {
        for (SoulBoneType t : SoulBoneType.values()) {
            SOUL_BONES.put(t, ITEMS.register("soul_bone_" + t.id, () -> new SoulBoneItem(t)));
        }
    }

    public static final Map<BeastSpecies, RegistryObject<Item>> EGGS = new EnumMap<>(BeastSpecies.class);
    static {
        for (BeastSpecies sp : BeastSpecies.values()) {
            int dark = ((sp.color >> 1) & 0x7F7F7F);
            EGGS.put(sp, ITEMS.register(sp.id + "_spawn_egg", () -> new ForgeSpawnEggItem(ModEntities.BEASTS.get(sp), sp.color, dark, new Item.Properties())));
        }
    }

    private static RegistryObject<Item> block(String name, RegistryObject<? extends net.minecraft.world.level.block.Block> b) {
        return ITEMS.register(name, () -> new BlockItem(b.get(), new Item.Properties()));
    }

    private static RegistryObject<Item> herb(String name, RegistryObject<? extends net.minecraft.world.level.block.Block> b, SpiritHerbItem.Kind kind) {
        return ITEMS.register(name, () -> new SpiritHerbItem(b.get(), kind));
    }

    private static RegistryObject<Item> armor(String name, ArmorItem.Type type) {
        return ITEMS.register(name, () -> new ArmorItem(ModTiers.BEAST_HIDE, type, new Item.Properties()));
    }
}
