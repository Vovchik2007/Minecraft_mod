package com.soulcontinent.block;

import com.soulcontinent.particle.SoulParticleOptions;
import com.soulcontinent.registry.ModItems;
import com.soulcontinent.soul.SoulCapability;
import com.soulcontinent.soul.SoulData;
import com.soulcontinent.soul.SoulManager;
import com.soulcontinent.world.ContinentLayout;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Объёмные рабочие блоки мастера души. Ауры (знамя, барабан, фонтан, колокольчики, табличка, пруд лотосов,
 * жаровня) раз в 2 секунды дают эффект всем игрокам рядом — работают через случайный тик и «планировщик» блока.
 */
public class FunctionBlock extends HorizontalDirectionalBlock {
    public enum Kind {
        SECT_BANNER(MobEffects.REGENERATION, 0x60FF90), WAR_DRUM(MobEffects.DAMAGE_BOOST, 0xFF6040), SPIRIT_FOUNTAIN(MobEffects.SATURATION, 0x60D0FF),
        WIND_CHIME(MobEffects.MOVEMENT_SPEED, 0xC0FFE8), ANCESTRAL_TABLET(MobEffects.LUCK, 0xFFD27A), LOTUS_POOL(MobEffects.HEAL, 0xFFB8E0),
        ICE_BRAZIER(MobEffects.FIRE_RESISTANCE, 0xA0E8FF),
        HERB_PLANTER(null, 0x80FF80), GATHERING_ARRAY(null, 0xC9A8FF), CORE_LAMP(null, 0xFF9A40), RETURN_STONE(null, 0x7CFFC0),
        WEAPON_RACK(null, 0xC0C0C0), TRAINING_DUMMY(null, 0xD0A060), STAR_GLOBE(null, 0x90A8FF), BEAST_TRAP(null, 0xFF4040),
        ALCHEMY_SHELF(null, 0xFFB060), STONE_LANTERN(null, 0xFFE0A0), GUARDIAN_STATUE(null, 0xE0E0E0), GOD_ALTAR(null, 0xFFD700);

        public final MobEffect aura;
        public final int color;

        Kind(MobEffect aura, int color) {
            this.aura = aura;
            this.color = color;
        }
    }

    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    public final Kind kind;
    private final VoxelShape shape;

    public FunctionBlock(Kind kind, VoxelShape shape, Properties props) {
        super(props.randomTicks());
        this.kind = kind;
        this.shape = shape;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, AGE);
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
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (!level.isClientSide && kind.aura != null) level.scheduleTick(pos, this, 40);
    }

    /** Аура: каждые 2 секунды. */
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rnd) {
        if (kind.aura != null) {
            for (Player p : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(pos).inflate(8))) {
                if (kind == Kind.LOTUS_POOL) p.heal(1f);
                else p.addEffect(new MobEffectInstance(kind.aura, 100, kind == Kind.SPIRIT_FOUNTAIN ? 0 : 0, true, true));
            }
            level.sendParticles(SoulParticleOptions.flare(kind.color, 0.4f, 30), pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 6, 0.4, 0.3, 0.4, 0.02);
            level.scheduleTick(pos, this, 40);
        }
    }

    /** Горшок трав растёт со временем. */
    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rnd) {
        if (kind == Kind.HERB_PLANTER && state.getValue(AGE) < 3 && rnd.nextInt(3) == 0) level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), 2);
        if (kind.aura != null && !level.getBlockTicks().hasScheduledTick(pos, this)) level.scheduleTick(pos, this, 40);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        ServerPlayer sp = (ServerPlayer) player;
        switch (kind) {
            case HERB_PLANTER -> {
                if (state.getValue(AGE) < 3) {
                    sp.displayClientMessage(Component.translatable("msg.soulcontinent.planter_growing", state.getValue(AGE) * 33).withStyle(ChatFormatting.GREEN), true);
                    return InteractionResult.CONSUME;
                }
                var herbs = new ItemStack[]{new ItemStack(ModItems.MOON_ORCHID.get()), new ItemStack(ModItems.SUN_GRASS.get(), 2), new ItemStack(ModItems.BLOOD_GINSENG.get()),
                        new ItemStack(ModItems.GHOST_MUSHROOM.get()), new ItemStack(ModItems.SNOW_CHRYSANTHEMUM.get()), new ItemStack(ModItems.ICE_LOTUS.get())};
                Block.popResource(level, pos.above(), herbs[level.random.nextInt(level.random.nextInt(8) == 0 ? herbs.length : 4)].copy());
                level.setBlock(pos, state.setValue(AGE, 0), 2);
                level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1f, 1.2f);
            }
            case RETURN_STONE -> {
                sp.setRespawnPosition(level.dimension(), pos.above(), sp.getYRot(), true, false);
                sp.displayClientMessage(Component.translatable("msg.soulcontinent.return_stone").withStyle(ChatFormatting.AQUA), true);
                level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS, 1f, 1f);
            }
            case STAR_GLOBE -> {
                int tier = com.soulcontinent.world.ContinentMap.beastTierAt(sp.serverLevel(), pos.getX(), pos.getZ());
                ContinentLayout.City city = null;
                double bd = Double.MAX_VALUE;
                for (ContinentLayout.City c : ContinentLayout.cities()) { double d = c.dist(pos.getX(), pos.getZ()); if (d < bd) { bd = d; city = c; } }
                sp.sendSystemMessage(Component.translatable("msg.soulcontinent.globe", Component.translatable("ring.soulcontinent.tier." + Math.min(4, tier)),
                        city == null ? Component.literal("?") : Component.translatable("region.soulcontinent." + city.key()), (int) bd).withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            case WEAPON_RACK -> sp.displayClientMessage(Component.translatable("msg.soulcontinent.rack").withStyle(ChatFormatting.GRAY), true);
            case GOD_ALTAR -> com.soulcontinent.world.GodTombs.useAltar(sp, pos);
            default -> { return InteractionResult.PASS; }
        }
        return InteractionResult.CONSUME;
    }

    /** Тренировочный манекен: удары по нему закаляют тело. */
    @Override
    @SuppressWarnings("deprecation")
    public void attack(BlockState state, Level level, BlockPos pos, Player player) {
        if (kind != Kind.TRAINING_DUMMY || level.isClientSide || !(player instanceof ServerPlayer sp)) return;
        if (sp.getCooldowns().isOnCooldown(ModItems.SOUL_CRYSTAL.get())) return;
        SoulData d = SoulCapability.get(sp);
        if (d.awakened) {
            SoulManager.addXp(sp, d, 0.3 + d.level * 0.01, false);
            if (level.random.nextInt(20) == 0) d.bodyTempering++;
            SoulManager.sync(sp);
        }
        ((ServerLevel) level).sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 6, 0.2, 0.3, 0.2, 0.1);
        level.playSound(null, pos, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.BLOCKS, 0.6f, 1.2f);
    }

    /** Ловушка для зверей: сковывает зверей духа. */
    @Override
    @SuppressWarnings("deprecation")
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity e) {
        if (kind == Kind.BEAST_TRAP && !level.isClientSide && e instanceof com.soulcontinent.entity.SpiritBeastEntity b) {
            b.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 5));
            if (level.getGameTime() % 20 == 0) b.hurt(level.damageSources().cactus(), 2f);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rnd) {
        double x = pos.getX() + 0.5, y = pos.getY(), z = pos.getZ() + 0.5;
        if (rnd.nextInt(3) == 0) level.addParticle(SoulParticleOptions.flare(kind.color, 0.22f, 30), x + (rnd.nextDouble() - 0.5) * 0.8, y + 0.4 + rnd.nextDouble() * 0.8, z + (rnd.nextDouble() - 0.5) * 0.8, 0, 0.02, 0);
        if (kind == Kind.GATHERING_ARRAY && rnd.nextInt(2) == 0) level.addParticle(SoulParticleOptions.rune(kind.color, 0.3f, 40), x, y + 0.2, z, 0, 0.04, 0);
        if (kind == Kind.SPIRIT_FOUNTAIN) level.addParticle(net.minecraft.core.particles.ParticleTypes.SPLASH, x, y + 1.1, z, 0, 0.1, 0);
        if (kind == Kind.ICE_BRAZIER) level.addParticle(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, x, y + 1.0, z, 0, 0.03, 0);
    }
}
