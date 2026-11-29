package com.soulcontinent.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.function.Supplier;

/**
 * Духовное дерево лесов зверей духа: толстый ствол с корнями, раскидистые ветви, облака светящейся листвы
 * и свисающие лианы со светящимися ягодами. Гигантская версия растёт в сердце Великого леса.
 */
public class SpiritTreeFeature extends Feature<NoneFeatureConfiguration> {
    private final Supplier<BlockState> leaves;
    private final Supplier<BlockState> log;
    private final boolean giant;

    public SpiritTreeFeature(Codec<NoneFeatureConfiguration> codec, Supplier<BlockState> log, Supplier<BlockState> leaves, boolean giant) {
        super(codec);
        this.log = log;
        this.leaves = leaves;
        this.giant = giant;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource rnd = ctx.random();
        BlockPos origin = ctx.origin();
        BlockState ground = level.getBlockState(origin.below());
        if (!ground.is(BlockTags.DIRT) && !ground.is(Blocks.MOSS_BLOCK) && !ground.is(Blocks.CRIMSON_NYLIUM) && !ground.is(Blocks.PODZOL)) return false;
        if (ContinentLayout.cityAt(origin.getX(), origin.getZ(), 30) != null) return false;

        int height = giant ? 22 + rnd.nextInt(10) : 12 + rnd.nextInt(8);
        double r0 = giant ? 2.4 : 1.3;
        // Проверка места
        for (int y = 1; y < 6; y++) if (!level.getBlockState(origin.above(y)).canBeReplaced()) return false;

        // Ствол
        for (int y = -2; y < height; y++) {
            double r = r0 * (1 - 0.45 * y / height) + 0.3;
            int ir = (int) Math.ceil(r);
            for (int dx = -ir; dx <= ir; dx++) for (int dz = -ir; dz <= ir; dz++) {
                if (dx * dx + dz * dz <= r * r) setLog(level, origin.offset(dx, y, dz), Direction.Axis.Y);
            }
        }
        // Корни
        int roots = giant ? 6 : 4;
        for (int i = 0; i < roots; i++) {
            double a = Math.PI * 2 * i / roots + rnd.nextDouble() * 0.5;
            int len = (giant ? 6 : 4) + rnd.nextInt(3);
            for (int s = 0; s < len; s++) {
                int rx = (int) Math.round(Math.cos(a) * (r0 + s * 0.9)), rz = (int) Math.round(Math.sin(a) * (r0 + s * 0.9));
                int ry = (int) Math.round(2 - s * 0.6);
                setLog(level, origin.offset(rx, ry, rz), Math.abs(Math.cos(a)) > Math.abs(Math.sin(a)) ? Direction.Axis.X : Direction.Axis.Z);
                setLog(level, origin.offset(rx, ry - 1, rz), Direction.Axis.Y);
            }
        }
        // Ветви и облака листвы
        int branches = giant ? 6 + rnd.nextInt(3) : 4 + rnd.nextInt(2);
        for (int i = 0; i < branches; i++) {
            double a = Math.PI * 2 * i / branches + rnd.nextDouble() * 0.6;
            int by = (int) (height * (0.5 + rnd.nextDouble() * 0.35));
            int len = (giant ? 6 : 4) + rnd.nextInt(3);
            BlockPos end = origin.above(by);
            for (int s = 1; s <= len; s++) {
                end = origin.offset((int) Math.round(Math.cos(a) * s), by + (int) (s * 0.6), (int) Math.round(Math.sin(a) * s));
                setLog(level, end, Math.abs(Math.cos(a)) > Math.abs(Math.sin(a)) ? Direction.Axis.X : Direction.Axis.Z);
            }
            leafCloud(level, rnd, end.above(), giant ? 4.5 : 3.4, giant ? 2.6 : 2.2);
        }
        leafCloud(level, rnd, origin.above(height), giant ? 5.2 : 3.8, giant ? 3.0 : 2.5);
        return true;
    }

    private void leafCloud(WorldGenLevel level, RandomSource rnd, BlockPos c, double rh, double rv) {
        int ih = (int) Math.ceil(rh), iv = (int) Math.ceil(rv);
        BlockState leaf = leaves.get().setValue(LeavesBlock.PERSISTENT, true);
        for (int dx = -ih; dx <= ih; dx++) for (int dy = -iv; dy <= iv; dy++) for (int dz = -ih; dz <= ih; dz++) {
            double e = (dx * dx + dz * dz) / (rh * rh) + (dy * dy) / (rv * rv);
            if (e <= 1.0 && (e < 0.7 || rnd.nextFloat() < 0.65)) {
                BlockPos p = c.offset(dx, dy, dz);
                if (level.getBlockState(p).canBeReplaced()) setBlock(level, p, leaf);
            }
        }
        // Свисающие лианы со светящимися ягодами
        for (int i = 0; i < 5; i++) {
            int dx = rnd.nextInt(ih * 2 + 1) - ih, dz = rnd.nextInt(ih * 2 + 1) - ih;
            BlockPos p = c.offset(dx, -iv, dz);
            if (!level.getBlockState(p.above()).is(leaf.getBlock())) continue;
            int len = 2 + rnd.nextInt(5);
            for (int s = 0; s < len; s++) {
                BlockPos q = p.below(s);
                if (!level.getBlockState(q).isAir()) break;
                boolean last = s == len - 1 || !level.getBlockState(q.below()).isAir();
                BlockState v = (last ? Blocks.CAVE_VINES : Blocks.CAVE_VINES_PLANT).defaultBlockState().setValue(CaveVines.BERRIES, rnd.nextFloat() < 0.6f);
                setBlock(level, q, v);
                if (last) break;
            }
        }
    }

    private void setLog(WorldGenLevel level, BlockPos p, Direction.Axis axis) {
        BlockState cur = level.getBlockState(p);
        if (cur.canBeReplaced() || cur.is(BlockTags.LEAVES) || cur.is(BlockTags.DIRT) || cur.is(Blocks.MOSS_BLOCK)) {
            BlockState s = log.get();
            if (s.hasProperty(RotatedPillarBlock.AXIS)) s = s.setValue(RotatedPillarBlock.AXIS, axis);
            setBlock(level, p, s);
        }
    }
}
