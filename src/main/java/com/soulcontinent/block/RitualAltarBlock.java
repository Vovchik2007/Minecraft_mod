package com.soulcontinent.block;

import com.soulcontinent.particle.SoulParticleOptions;
import net.minecraft.core.BlockPos;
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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/** Алтарь Перерождения (смена души с 20 уровня) и Алтарь Разрушения (разбить выбранное кольцо). */
public class RitualAltarBlock extends Block {
    public enum Kind { REBIRTH, SHATTER }

    private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 0, 0, 16, 4, 16), Block.box(3, 4, 3, 13, 12, 13), Block.box(1, 12, 1, 15, 14, 15));
    public final Kind kind;

    public RitualAltarBlock(Kind kind, Properties props) {
        super(props);
        this.kind = kind;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.soulcontinent.client.RitualScreen.open(kind, pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rnd) {
        double a = (level.getGameTime() % 60) / 60.0 * Math.PI * 2;
        int col = kind == Kind.REBIRTH ? 0xFFD27A : 0xFF3040;
        level.addParticle(SoulParticleOptions.flare(col, 0.3f, 30), pos.getX() + 0.5 + Math.cos(a) * 0.6, pos.getY() + 1.1, pos.getZ() + 0.5 + Math.sin(a) * 0.6, 0, 0.02, 0);
        if (rnd.nextInt(3) == 0) level.addParticle(SoulParticleOptions.rune(col, 0.3f, 40), pos.getX() + 0.5, pos.getY() + 1.4, pos.getZ() + 0.5, 0, 0.03, 0);
    }
}
