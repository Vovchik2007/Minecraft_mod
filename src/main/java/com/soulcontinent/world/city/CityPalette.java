package com.soulcontinent.world.city;

import com.soulcontinent.registry.ModBlocks;
import com.soulcontinent.world.ContinentLayout;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;

/** Материалы города по стилю. */
public record CityPalette(
        BlockState street, BlockState streetAlt, BlockState avenue, BlockState plaza, BlockState plazaAccent,
        BlockState houseWall, Block pillarLog, Block beamLog, BlockState floor, Block roofStair, BlockState roofRidge,
        BlockState window, Block door, BlockState cityWall, BlockState cityWallTop, BlockState accent, BlockState glow,
        BlockState lampPost, BlockState lamp, BlockState platform, BlockState palacePillar, int wallHeight, boolean palisade) {

    public BlockState pillar() {
        return pillarLog.defaultBlockState().hasProperty(RotatedPillarBlock.AXIS)
                ? pillarLog.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y) : pillarLog.defaultBlockState();
    }

    public BlockState beam(Direction.Axis axis) {
        BlockState s = beamLog.defaultBlockState();
        return s.hasProperty(RotatedPillarBlock.AXIS) ? s.setValue(RotatedPillarBlock.AXIS, axis) : s;
    }

    public static CityPalette of(ContinentLayout.Style style) {
        BlockState soulGlow = ModBlocks.SOUL_STONE_GLOWING.get().defaultBlockState();
        return switch (style) {
            case WOOD -> new CityPalette(Blocks.DIRT_PATH.defaultBlockState(), Blocks.COARSE_DIRT.defaultBlockState(), Blocks.GRAVEL.defaultBlockState(),
                    Blocks.COBBLESTONE.defaultBlockState(), Blocks.MOSSY_COBBLESTONE.defaultBlockState(),
                    Blocks.SPRUCE_PLANKS.defaultBlockState(), Blocks.SPRUCE_LOG, Blocks.STRIPPED_SPRUCE_LOG, Blocks.OAK_PLANKS.defaultBlockState(),
                    Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_PLANKS.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState(), Blocks.SPRUCE_DOOR,
                    Blocks.SPRUCE_LOG.defaultBlockState(), Blocks.SPRUCE_FENCE.defaultBlockState(), Blocks.HAY_BLOCK.defaultBlockState(), soulGlow,
                    Blocks.SPRUCE_FENCE.defaultBlockState(), Blocks.LANTERN.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(),
                    Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), 6, true);
            case IMPERIAL -> new CityPalette(Blocks.STONE_BRICKS.defaultBlockState(), Blocks.POLISHED_ANDESITE.defaultBlockState(), Blocks.POLISHED_DEEPSLATE.defaultBlockState(),
                    Blocks.SMOOTH_STONE.defaultBlockState(), Blocks.CHISELED_STONE_BRICKS.defaultBlockState(),
                    Blocks.WHITE_TERRACOTTA.defaultBlockState(), Blocks.DARK_OAK_LOG, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.DARK_OAK_PLANKS.defaultBlockState(),
                    Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILES.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState(), Blocks.DARK_OAK_DOOR,
                    Blocks.STONE_BRICKS.defaultBlockState(), Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), soulGlow,
                    Blocks.DARK_OAK_FENCE.defaultBlockState(), Blocks.LANTERN.defaultBlockState(), Blocks.POLISHED_DEEPSLATE.defaultBlockState(),
                    Blocks.RED_TERRACOTTA.defaultBlockState(), 13, false);
            case BORDER -> new CityPalette(Blocks.COBBLESTONE.defaultBlockState(), Blocks.MOSSY_COBBLESTONE.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(),
                    Blocks.STONE_BRICKS.defaultBlockState(), Blocks.MOSSY_STONE_BRICKS.defaultBlockState(),
                    Blocks.SPRUCE_PLANKS.defaultBlockState(), Blocks.SPRUCE_LOG, Blocks.STRIPPED_OAK_LOG, Blocks.SPRUCE_PLANKS.defaultBlockState(),
                    Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_PLANKS.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState(), Blocks.SPRUCE_DOOR,
                    Blocks.COBBLESTONE.defaultBlockState(), Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState(), soulGlow,
                    Blocks.SPRUCE_FENCE.defaultBlockState(), Blocks.LANTERN.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(),
                    Blocks.SPRUCE_LOG.defaultBlockState(), 10, false);
            case JADE -> new CityPalette(Blocks.SMOOTH_STONE.defaultBlockState(), Blocks.POLISHED_DIORITE.defaultBlockState(), Blocks.PRISMARINE_BRICKS.defaultBlockState(),
                    Blocks.POLISHED_DIORITE.defaultBlockState(), Blocks.DARK_PRISMARINE.defaultBlockState(),
                    Blocks.CALCITE.defaultBlockState(), Blocks.STRIPPED_WARPED_STEM, Blocks.STRIPPED_BIRCH_LOG, Blocks.BIRCH_PLANKS.defaultBlockState(),
                    Blocks.WARPED_STAIRS, Blocks.WARPED_PLANKS.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState(), Blocks.WARPED_DOOR,
                    Blocks.POLISHED_DIORITE.defaultBlockState(), Blocks.PRISMARINE_BRICKS.defaultBlockState(), Blocks.EMERALD_BLOCK.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState(),
                    Blocks.WARPED_FENCE.defaultBlockState(), Blocks.LANTERN.defaultBlockState(), Blocks.POLISHED_DIORITE.defaultBlockState(),
                    Blocks.STRIPPED_WARPED_STEM.defaultBlockState(), 13, false);
            case HOLY -> new CityPalette(Blocks.QUARTZ_BRICKS.defaultBlockState(), Blocks.SMOOTH_QUARTZ.defaultBlockState(), Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState(),
                    Blocks.SMOOTH_QUARTZ.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(),
                    Blocks.QUARTZ_BRICKS.defaultBlockState(), Blocks.QUARTZ_PILLAR, Blocks.QUARTZ_PILLAR, Blocks.BIRCH_PLANKS.defaultBlockState(),
                    Blocks.OXIDIZED_CUT_COPPER_STAIRS, Blocks.OXIDIZED_CUT_COPPER.defaultBlockState(), Blocks.LIGHT_BLUE_STAINED_GLASS_PANE.defaultBlockState(), Blocks.BIRCH_DOOR,
                    Blocks.QUARTZ_BRICKS.defaultBlockState(), Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), soulGlow,
                    Blocks.BIRCH_FENCE.defaultBlockState(), Blocks.SOUL_LANTERN.defaultBlockState(), Blocks.QUARTZ_BRICKS.defaultBlockState(),
                    Blocks.QUARTZ_PILLAR.defaultBlockState(), 11, false);
            case ASH -> new CityPalette(Blocks.BLACKSTONE.defaultBlockState(), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
                    Blocks.POLISHED_BLACKSTONE.defaultBlockState(), Blocks.GILDED_BLACKSTONE.defaultBlockState(),
                    Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.POLISHED_BASALT, Blocks.CRIMSON_STEM, Blocks.CRIMSON_PLANKS.defaultBlockState(),
                    Blocks.NETHER_BRICK_STAIRS, Blocks.NETHER_BRICKS.defaultBlockState(), Blocks.RED_STAINED_GLASS_PANE.defaultBlockState(), Blocks.CRIMSON_DOOR,
                    Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState(), Blocks.GILDED_BLACKSTONE.defaultBlockState(), Blocks.SHROOMLIGHT.defaultBlockState(),
                    Blocks.NETHER_BRICK_FENCE.defaultBlockState(), Blocks.SOUL_LANTERN.defaultBlockState(), Blocks.POLISHED_BLACKSTONE.defaultBlockState(),
                    Blocks.CRIMSON_HYPHAE.defaultBlockState(), 11, false);
            case PORT -> new CityPalette(Blocks.SMOOTH_SANDSTONE.defaultBlockState(), Blocks.CUT_SANDSTONE.defaultBlockState(), Blocks.BRICKS.defaultBlockState(),
                    Blocks.SMOOTH_SANDSTONE.defaultBlockState(), Blocks.CHISELED_SANDSTONE.defaultBlockState(),
                    Blocks.SANDSTONE.defaultBlockState(), Blocks.JUNGLE_LOG, Blocks.STRIPPED_JUNGLE_LOG, Blocks.JUNGLE_PLANKS.defaultBlockState(),
                    Blocks.BRICK_STAIRS, Blocks.BRICKS.defaultBlockState(), Blocks.GLASS_PANE.defaultBlockState(), Blocks.JUNGLE_DOOR,
                    Blocks.SANDSTONE.defaultBlockState(), Blocks.CUT_SANDSTONE.defaultBlockState(), Blocks.LAPIS_BLOCK.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState(),
                    Blocks.JUNGLE_FENCE.defaultBlockState(), Blocks.LANTERN.defaultBlockState(), Blocks.CUT_SANDSTONE.defaultBlockState(),
                    Blocks.STRIPPED_JUNGLE_LOG.defaultBlockState(), 10, false);
        };
    }
}
