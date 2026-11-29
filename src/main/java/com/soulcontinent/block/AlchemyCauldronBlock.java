package com.soulcontinent.block;

import com.soulcontinent.block.entity.AlchemyCauldronBlockEntity;
import com.soulcontinent.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Котёл алхимии. ПКМ ведром воды — наполнить; ПКМ травой/ядром — добавить ингредиент;
 * ПКМ пустой рукой — начать варку (нужен огонь снизу); Shift+ПКМ пустой рукой — достать последний ингредиент.
 */
public class AlchemyCauldronBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(Block.box(1, 2, 1, 15, 13, 15), Block.box(2, 0, 2, 14, 2, 14));

    public AlchemyCauldronBlock(Properties props) {
        super(props);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AlchemyCauldronBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.CAULDRON.get(), AlchemyCauldronBlockEntity::serverTick);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof AlchemyCauldronBlockEntity be)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (held.is(Items.WATER_BUCKET) && !be.water) {
            be.water = true;
            be.changed();
            if (!player.getAbilities().instabuild) player.setItemInHand(hand, new ItemStack(Items.BUCKET));
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
            player.displayClientMessage(Component.translatable("msg.soulcontinent.cauldron_filled").withStyle(ChatFormatting.AQUA), true);
            return InteractionResult.CONSUME;
        }
        if (!held.isEmpty() && AlchemyCauldronBlockEntity.isIngredient(held)) {
            if (!be.water) {
                player.displayClientMessage(Component.translatable("msg.soulcontinent.cauldron_water").withStyle(ChatFormatting.AQUA), true);
                return InteractionResult.CONSUME;
            }
            if (be.addIngredient(held)) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.5f, 1.4f);
            }
            return InteractionResult.CONSUME;
        }
        if (held.isEmpty()) {
            if (player.isShiftKeyDown()) {
                ItemStack back = be.takeLast();
                if (!back.isEmpty()) player.getInventory().add(back);
            } else if (player instanceof ServerPlayer sp) {
                if (!be.start(sp) && be.brewTicks <= 0) {
                    player.displayClientMessage(Component.translatable(be.water ? "msg.soulcontinent.cauldron_empty" : "msg.soulcontinent.cauldron_water").withStyle(ChatFormatting.GRAY), true);
                }
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof AlchemyCauldronBlockEntity be) {
            for (ItemStack s : be.ingredients) Block.popResource(level, pos, s);
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rnd) {
        if (level.getBlockEntity(pos) instanceof AlchemyCauldronBlockEntity be && be.water && rnd.nextInt(3) == 0) {
            level.addParticle(net.minecraft.core.particles.ParticleTypes.CLOUD, pos.getX() + 0.3 + rnd.nextDouble() * 0.4, pos.getY() + 0.95, pos.getZ() + 0.3 + rnd.nextDouble() * 0.4, 0, 0.02, 0);
        }
    }
}
