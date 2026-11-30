package com.soulcontinent.registry;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.block.AwakeningAltarBlock;
import com.soulcontinent.block.SpiritHerbBlock;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, SoulContinent.MODID);

    public static final RegistryObject<Block> AWAKENING_ALTAR = BLOCKS.register("awakening_altar",
            () -> new AwakeningAltarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE)
                    .strength(5.0f, 1200f).requiresCorrectToolForDrops().lightLevel(s -> 11)
                    .sound(SoundType.AMETHYST).noOcclusion()));

    public static final RegistryObject<Block> SOUL_STONE = BLOCKS.register("soul_stone",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0f, 8f)
                    .requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_BRICKS)));

    public static final RegistryObject<Block> SOUL_STONE_GLOWING = BLOCKS.register("soul_stone_glowing",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 8f)
                    .requiresCorrectToolForDrops().lightLevel(s -> 13).sound(SoundType.DEEPSLATE_BRICKS)));

    private static BlockBehaviour.Properties herbProps(int light) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak()
                .sound(SoundType.GRASS).lightLevel(s -> light).offsetType(BlockBehaviour.OffsetType.XZ)
                .pushReaction(PushReaction.DESTROY);
    }

    public static final RegistryObject<Block> MOON_ORCHID = BLOCKS.register("moon_orchid",
            () -> new SpiritHerbBlock(() -> MobEffects.NIGHT_VISION, 200, herbProps(9)));
    public static final RegistryObject<Block> BLOOD_GINSENG = BLOCKS.register("blood_ginseng",
            () -> new SpiritHerbBlock(() -> MobEffects.REGENERATION, 100, herbProps(5)));
    public static final RegistryObject<Block> ICE_LOTUS = BLOCKS.register("ice_lotus",
            () -> new SpiritHerbBlock(() -> MobEffects.DAMAGE_RESISTANCE, 160, herbProps(12)));
    public static final RegistryObject<Block> FLAME_LILY = BLOCKS.register("flame_lily",
            () -> new SpiritHerbBlock(() -> MobEffects.FIRE_RESISTANCE, 200, herbProps(10)));
    public static final RegistryObject<Block> SKY_PEONY = BLOCKS.register("sky_peony",
            () -> new SpiritHerbBlock(() -> MobEffects.SLOW_FALLING, 200, herbProps(8)));
    public static final RegistryObject<Block> GHOST_MUSHROOM = BLOCKS.register("ghost_mushroom",
            () -> new SpiritHerbBlock(() -> MobEffects.INVISIBILITY, 100, herbProps(11)));
    public static final RegistryObject<Block> SNOW_CHRYSANTHEMUM = BLOCKS.register("snow_chrysanthemum",
            () -> new SpiritHerbBlock(() -> MobEffects.DAMAGE_RESISTANCE, 160, herbProps(6)));
    public static final RegistryObject<Block> SUN_GRASS = BLOCKS.register("sun_grass",
            () -> new SpiritHerbBlock(() -> MobEffects.SATURATION, 40, herbProps(7)));

    // v4: новые духовные травы
    public static final RegistryObject<Block> EIGHT_PETAL_LOTUS = BLOCKS.register("eight_petal_lotus",
            () -> new SpiritHerbBlock(() -> MobEffects.FIRE_RESISTANCE, 120, herbProps(12)));
    public static final RegistryObject<Block> WIND_REED = BLOCKS.register("wind_reed",
            () -> new SpiritHerbBlock(() -> MobEffects.MOVEMENT_SPEED, 120, herbProps(4)));
    public static final RegistryObject<Block> STAR_MOSS = BLOCKS.register("star_moss",
            () -> new SpiritHerbBlock(() -> MobEffects.NIGHT_VISION, 120, herbProps(10)));
    public static final RegistryObject<Block> DRAGON_FERN = BLOCKS.register("dragon_fern",
            () -> new SpiritHerbBlock(() -> MobEffects.DAMAGE_BOOST, 120, herbProps(8)));
    public static final RegistryObject<Block> JADE_GINSENG = BLOCKS.register("jade_ginseng",
            () -> new SpiritHerbBlock(() -> MobEffects.REGENERATION, 120, herbProps(6)));
    public static final RegistryObject<Block> FROST_CRYSTAL_FLOWER = BLOCKS.register("frost_crystal_flower",
            () -> new SpiritHerbBlock(() -> MobEffects.DAMAGE_RESISTANCE, 120, herbProps(12)));
    public static final RegistryObject<Block> SAND_SUNBLOOM = BLOCKS.register("sand_sunbloom",
            () -> new SpiritHerbBlock(() -> MobEffects.SATURATION, 120, herbProps(9)));
    public static final RegistryObject<Block> NIGHT_POISON_LILY = BLOCKS.register("night_poison_lily",
            () -> new SpiritHerbBlock(() -> MobEffects.POISON, 120, herbProps(7)));
    // Духовные деревья лесов зверей духа
    public static final RegistryObject<Block> SPIRIT_LOG = BLOCKS.register("spirit_log",
            () -> new net.minecraft.world.level.block.RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE)
                    .strength(2.5f).sound(SoundType.WOOD).lightLevel(s -> 3)));
    public static final RegistryObject<Block> SPIRIT_PLANKS = BLOCKS.register("spirit_planks",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(2.0f, 3f).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> SPIRIT_LEAVES_AZURE = leaves("spirit_leaves_azure", MapColor.COLOR_LIGHT_BLUE);
    public static final RegistryObject<Block> SPIRIT_LEAVES_VIOLET = leaves("spirit_leaves_violet", MapColor.COLOR_PURPLE);
    public static final RegistryObject<Block> SPIRIT_LEAVES_GOLD = leaves("spirit_leaves_gold", MapColor.GOLD);
    public static final RegistryObject<Block> SPIRIT_LEAVES_CRIMSON = leaves("spirit_leaves_crimson", MapColor.COLOR_RED);
    public static final RegistryObject<Block> SPIRIT_GRASS = BLOCKS.register("spirit_grass",
            () -> new net.minecraft.world.level.block.TallGrassBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).replaceable()
                    .noCollission().instabreak().sound(SoundType.GRASS).lightLevel(s -> 4).offsetType(BlockBehaviour.OffsetType.XYZ)
                    .pushReaction(PushReaction.DESTROY)));

    // Алхимия и ритуалы
    public static final RegistryObject<Block> ALCHEMY_CAULDRON = BLOCKS.register("alchemy_cauldron",
            () -> new com.soulcontinent.block.AlchemyCauldronBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
                    .strength(3.0f, 6f).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Block> INCENSE_BURNER = BLOCKS.register("incense_burner",
            () -> new com.soulcontinent.block.DecorBlock(com.soulcontinent.block.DecorBlock.Kind.INCENSE, Block.box(4, 0, 4, 12, 10, 12),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.5f).sound(SoundType.METAL).noOcclusion().lightLevel(s -> 6)));
    public static final RegistryObject<Block> MEDITATION_CUSHION = BLOCKS.register("meditation_cushion",
            () -> new com.soulcontinent.block.DecorBlock(com.soulcontinent.block.DecorBlock.Kind.CUSHION, Block.box(1, 0, 1, 15, 4, 15),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5f).sound(SoundType.WOOL).noOcclusion()));
    public static final RegistryObject<Block> SOUL_LANTERN = BLOCKS.register("soul_lantern",
            () -> new com.soulcontinent.block.DecorBlock(com.soulcontinent.block.DecorBlock.Kind.LANTERN, Block.box(3, 0, 3, 13, 15, 13),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.8f).sound(SoundType.BAMBOO_WOOD).noOcclusion().lightLevel(s -> 15)));

    // ---------------- v4: объёмные рабочие блоки
    public static final RegistryObject<Block> SECT_BANNER = BLOCKS.register("sect_banner",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.SECT_BANNER, Block.box(5, 0, 5, 11, 16, 11),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.8f).sound(SoundType.WOOL).noOcclusion()));
    public static final RegistryObject<Block> WAR_DRUM = BLOCKS.register("war_drum",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.WAR_DRUM, Block.box(2, 0, 2, 14, 14, 14),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.5f).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> SPIRIT_FOUNTAIN = BLOCKS.register("spirit_fountain",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.SPIRIT_FOUNTAIN, Block.box(1, 0, 1, 15, 14, 15),
                    BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(2f).sound(SoundType.STONE).noOcclusion().lightLevel(s -> 10)));
    public static final RegistryObject<Block> WIND_CHIME = BLOCKS.register("wind_chime",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.WIND_CHIME, Block.box(4, 0, 4, 12, 16, 12),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(0.6f).sound(SoundType.BAMBOO_WOOD).noOcclusion()));
    public static final RegistryObject<Block> ANCESTRAL_TABLET = BLOCKS.register("ancestral_tablet",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.ANCESTRAL_TABLET, Block.box(3, 0, 5, 13, 15, 11),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(1.5f).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> 6)));
    public static final RegistryObject<Block> LOTUS_POOL = BLOCKS.register("lotus_pool",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.LOTUS_POOL, Block.box(0, 0, 0, 16, 6, 16),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(2f).sound(SoundType.STONE).noOcclusion().lightLevel(s -> 8)));
    public static final RegistryObject<Block> ICE_BRAZIER = BLOCKS.register("ice_brazier",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.ICE_BRAZIER, Block.box(3, 0, 3, 13, 14, 13),
                    BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(1.5f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> 12)));
    public static final RegistryObject<Block> HERB_PLANTER = BLOCKS.register("herb_planter",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.HERB_PLANTER, Block.box(2, 0, 2, 14, 12, 14),
                    BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).strength(1f).sound(SoundType.DECORATED_POT).noOcclusion()));
    public static final RegistryObject<Block> GATHERING_ARRAY = BLOCKS.register("gathering_array",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.GATHERING_ARRAY, Block.box(0, 0, 0, 16, 3, 16),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(2f).sound(SoundType.STONE).noOcclusion().lightLevel(s -> 9)));
    public static final RegistryObject<Block> CORE_LAMP = BLOCKS.register("core_lamp",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.CORE_LAMP, Block.box(4, 0, 4, 12, 14, 12),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.8f).sound(SoundType.GLASS).noOcclusion().lightLevel(s -> 15)));
    public static final RegistryObject<Block> RETURN_STONE = BLOCKS.register("return_stone",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.RETURN_STONE, Block.box(3, 0, 3, 13, 16, 13),
                    BlockBehaviour.Properties.of().mapColor(MapColor.EMERALD).strength(3f).sound(SoundType.STONE).noOcclusion().lightLevel(s -> 7)));
    public static final RegistryObject<Block> WEAPON_RACK = BLOCKS.register("weapon_rack",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.WEAPON_RACK, Block.box(1, 0, 5, 15, 16, 11),
                    BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> TRAINING_DUMMY = BLOCKS.register("training_dummy",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.TRAINING_DUMMY, Block.box(4, 0, 4, 12, 16, 12),
                    BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1f).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> STAR_GLOBE = BLOCKS.register("star_globe",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.STAR_GLOBE, Block.box(3, 0, 3, 13, 16, 13),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).strength(2f).sound(SoundType.METAL).noOcclusion().lightLevel(s -> 8)));
    public static final RegistryObject<Block> BEAST_TRAP = BLOCKS.register("beast_trap",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.BEAST_TRAP, Block.box(0, 0, 0, 16, 4, 16),
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2f).sound(SoundType.METAL).noOcclusion().noCollission()));
    public static final RegistryObject<Block> ALCHEMY_SHELF = BLOCKS.register("alchemy_shelf",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.ALCHEMY_SHELF, Block.box(0, 0, 4, 16, 16, 12),
                    BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> 4)));
    public static final RegistryObject<Block> STONE_LANTERN = BLOCKS.register("stone_lantern",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.STONE_LANTERN, Block.box(3, 0, 3, 13, 16, 13),
                    BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2f).sound(SoundType.STONE).noOcclusion().lightLevel(s -> 15)));
    public static final RegistryObject<Block> GUARDIAN_STATUE = BLOCKS.register("guardian_statue",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.GUARDIAN_STATUE, Block.box(2, 0, 2, 14, 16, 14),
                    BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3f).sound(SoundType.STONE).noOcclusion()));
    public static final RegistryObject<Block> GOD_ALTAR = BLOCKS.register("god_altar",
            () -> new com.soulcontinent.block.FunctionBlock(com.soulcontinent.block.FunctionBlock.Kind.GOD_ALTAR, Block.box(0, 0, 0, 16, 14, 16),
                    BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(-1f, 3600000f).sound(SoundType.AMETHYST).noOcclusion().lightLevel(s -> 15)));
    public static final RegistryObject<Block> REBIRTH_ALTAR = BLOCKS.register("rebirth_altar",
            () -> new com.soulcontinent.block.RitualAltarBlock(com.soulcontinent.block.RitualAltarBlock.Kind.REBIRTH,
                    BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(5f, 1200f).requiresCorrectToolForDrops().sound(SoundType.AMETHYST).noOcclusion().lightLevel(s -> 12)));
    public static final RegistryObject<Block> SHATTER_ALTAR = BLOCKS.register("shatter_altar",
            () -> new com.soulcontinent.block.RitualAltarBlock(com.soulcontinent.block.RitualAltarBlock.Kind.SHATTER,
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(5f, 1200f).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE).noOcclusion().lightLevel(s -> 8)));

    private static RegistryObject<Block> leaves(String name, MapColor color) {
        return BLOCKS.register(name, () -> new net.minecraft.world.level.block.LeavesBlock(BlockBehaviour.Properties.of().mapColor(color)
                .strength(0.2f).randomTicks().sound(SoundType.AZALEA_LEAVES).noOcclusion().lightLevel(s -> 6)
                .isValidSpawn((st, l, p, t) -> false).isSuffocating((st, l, p) -> false).isViewBlocking((st, l, p) -> false)
                .ignitedByLava().pushReaction(PushReaction.DESTROY).isRedstoneConductor((st, l, p) -> false)));
    }
}
