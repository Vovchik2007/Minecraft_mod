package com.soulcontinent.block;

import com.soulcontinent.particle.SoulParticleOptions;
import com.soulcontinent.soul.SoulManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Алтарь пробуждения боевой души: ПКМ — ритуал пробуждения (один раз в жизни). */
public class AwakeningAltarBlock extends Block {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 4, 16),
            Block.box(3, 4, 3, 13, 10, 13),
            Block.box(1, 10, 1, 15, 13, 15));

    public AwakeningAltarBlock(Properties props) {
        super(props);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            SoulManager.beginAwakening(sp);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rnd) {
        double cx = pos.getX() + 0.5, cy = pos.getY() + 0.9, cz = pos.getZ() + 0.5;
        double a = (level.getGameTime() % 80) / 80.0 * Math.PI * 2 + rnd.nextDouble() * 0.4;
        int[] colors = {0xF2F2F2, 0xFFCC2E, 0x9B3BFF, 0xFF2424};
        int col = colors[rnd.nextInt(colors.length)];
        level.addParticle(SoulParticleOptions.flare(col, 0.25f, 30), cx + Math.cos(a) * 0.55, cy, cz + Math.sin(a) * 0.55, 0, 0.03, 0);
        if (rnd.nextInt(3) == 0)
            level.addParticle(SoulParticleOptions.rune(0xC9A8FF, 0.25f, 40), cx, cy + 0.3, cz, (rnd.nextDouble() - 0.5) * 0.02, 0.02, (rnd.nextDouble() - 0.5) * 0.02);
    }
}
