package com.soulcontinent.block;

import com.soulcontinent.particle.SoulParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Объёмные декоративно-функциональные блоки: курильница, подушка медитации, фонарь души. */
public class DecorBlock extends HorizontalDirectionalBlock {
    public enum Kind { INCENSE, CUSHION, LANTERN }

    private final Kind kind;
    private final VoxelShape shape;

    public DecorBlock(Kind kind, VoxelShape shape, Properties props) {
        super(props);
        this.kind = kind;
        this.shape = shape;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return shape;
    }

    @Override
    @SuppressWarnings("deprecation")
    public net.minecraft.world.InteractionResult use(BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.player.Player player,
                                                    net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
        if (kind != Kind.CUSHION || !player.getItemInHand(hand).isEmpty()) return net.minecraft.world.InteractionResult.PASS;
        if (!level.isClientSide && player instanceof net.minecraft.server.level.ServerPlayer sp) {
            // Садимся в центр подушки и начинаем медитацию
            sp.teleportTo(pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5);
            sp.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            var d = com.soulcontinent.soul.SoulCapability.get(sp);
            if (!d.meditating) com.soulcontinent.soul.SoulManager.startMeditation(sp, d);
        }
        return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rnd) {
        double x = pos.getX() + 0.5, y = pos.getY(), z = pos.getZ() + 0.5;
        switch (kind) {
            case INCENSE -> {
                level.addParticle(ParticleTypes.SMOKE, x + (rnd.nextDouble() - 0.5) * 0.2, y + 0.75, z + (rnd.nextDouble() - 0.5) * 0.2, 0, 0.03, 0);
                if (rnd.nextInt(3) == 0) level.addParticle(SoulParticleOptions.rune(0xFFD27A, 0.25f, 40), x, y + 0.9, z, 0, 0.02, 0);
            }
            case LANTERN -> {
                if (rnd.nextInt(2) == 0) level.addParticle(SoulParticleOptions.flare(0xFF9A50, 0.25f, 30), x + (rnd.nextDouble() - 0.5) * 0.4, y + 0.5, z + (rnd.nextDouble() - 0.5) * 0.4, 0, 0.01, 0);
            }
            case CUSHION -> {
                if (rnd.nextInt(6) == 0) level.addParticle(SoulParticleOptions.flare(0xC9A8FF, 0.2f, 40), x + (rnd.nextDouble() - 0.5) * 0.8, y + 0.25, z + (rnd.nextDouble() - 0.5) * 0.8, 0, 0.02, 0);
            }
        }
    }
}
