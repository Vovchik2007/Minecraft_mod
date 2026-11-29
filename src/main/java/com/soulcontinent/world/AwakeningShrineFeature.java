package com.soulcontinent.world;

import com.mojang.serialization.Codec;
import com.soulcontinent.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Деревенское святилище пробуждения: круглая площадка из камня души, 6 колонн со светящимися навершиями
 * и алтарь пробуждения в центре. Именно здесь дети получают свою боевую душу.
 */
public class AwakeningShrineFeature extends Feature<NoneFeatureConfiguration> {
    private final boolean grand;

    public AwakeningShrineFeature(Codec<NoneFeatureConfiguration> codec, boolean grand) {
        super(codec);
        this.grand = grand;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rnd = ctx.random();
        BlockPos origin = ctx.origin();
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX(), origin.getZ());
        BlockPos c = new BlockPos(origin.getX(), y, origin.getZ());
        if (!level.getBlockState(c.below()).isSolid() || level.getBlockState(c.below()).getFluidState().isSource()) return false;

        int r = grand ? 9 : 4;
        BlockState stone = ModBlocks.SOUL_STONE.get().defaultBlockState();
        BlockState glow = ModBlocks.SOUL_STONE_GLOWING.get().defaultBlockState();
        BlockState bricks = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        BlockState quartz = Blocks.QUARTZ_PILLAR.defaultBlockState();

        // Площадка и фундамент
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > r + 0.5) continue;
                BlockPos p = c.offset(dx, -1, dz);
                boolean ringLine = Math.abs(d - (r - 1)) < 0.6 || (grand && Math.abs(d - 4.5) < 0.6);
                setBlock(level, p, ringLine ? glow : (rnd.nextInt(6) == 0 ? bricks : stone));
                for (int k = 2; k < 7; k++) {
                    BlockPos f = c.offset(dx, -k, dz);
                    if (level.getBlockState(f).isSolid()) break;
                    setBlock(level, f, stone);
                }
                for (int k = 0; k < 6; k++) setBlock(level, c.offset(dx, k, dz), Blocks.AIR.defaultBlockState());
            }
        }
        // Колонны
        int pillars = grand ? 10 : 6;
        int ph = grand ? 7 : 4;
        for (int i = 0; i < pillars; i++) {
            double a = Math.PI * 2 * i / pillars;
            int px = (int) Math.round(Math.cos(a) * (r - 1)), pz = (int) Math.round(Math.sin(a) * (r - 1));
            int broken = grand ? rnd.nextInt(3) : 0;
            for (int k = 0; k < ph - broken; k++) setBlock(level, c.offset(px, k, pz), grand ? quartz : stone);
            setBlock(level, c.offset(px, ph - broken, pz), glow);
        }
        // Алтарь на ступени
        setBlock(level, c, Blocks.CHISELED_DEEPSLATE.defaultBlockState());
        // Алтари пробуждения есть только в городах; в руинах — светящийся камень души
        setBlock(level, c.above(), ModBlocks.SOUL_STONE_GLOWING.get().defaultBlockState());
        if (grand) {
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if (dx != 0 || dz != 0)
                setBlock(level, c.offset(dx, 0, dz), Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState());
            // Сундук с припасами для новичков
            BlockPos chest = c.offset(2, 0, 2);
            setBlock(level, chest, Blocks.CHEST.defaultBlockState());
            net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity.setLootTable(level, rnd, chest,
                    com.soulcontinent.SoulContinent.id("chests/temple"));
        }
        return true;
    }
}
