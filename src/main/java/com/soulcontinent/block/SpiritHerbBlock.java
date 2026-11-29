package com.soulcontinent.block;

import com.soulcontinent.particle.SoulParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/** Духовная трава. Растёт в глубинах лесов зверей духа, светится. */
public class SpiritHerbBlock extends FlowerBlock {
    public SpiritHerbBlock(Supplier<MobEffect> effect, int duration, Properties props) {
        super(effect, duration, props);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(state, level, pos) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.MUD)
                || state.is(Blocks.MOSS_BLOCK) || state.is(Blocks.PACKED_ICE) || state.is(Blocks.SAND);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rnd) {
        if (rnd.nextInt(3) != 0) return;
        Vec3 off = state.getOffset(level, pos);
        int col = state.getMapColor(level, pos).col;
        String name = state.getBlock().getDescriptionId();
        if (name.contains("moon")) col = 0xBFD8FF;
        else if (name.contains("blood")) col = 0xFF3355;
        else if (name.contains("ice")) col = 0xBFF6FF;
        else if (name.contains("flame")) col = 0xFF8C1A;
        level.addParticle(SoulParticleOptions.flare(col, 0.18f, 30),
                pos.getX() + 0.5 + off.x + (rnd.nextDouble() - 0.5) * 0.4, pos.getY() + 0.5 + rnd.nextDouble() * 0.4,
                pos.getZ() + 0.5 + off.z + (rnd.nextDouble() - 0.5) * 0.4, 0, 0.01, 0);
    }
}
