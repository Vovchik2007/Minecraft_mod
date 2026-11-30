package com.soulcontinent.block.entity;

import com.soulcontinent.item.BeastCoreItem;
import com.soulcontinent.item.PillItem;
import com.soulcontinent.item.SpiritHerbItem;
import com.soulcontinent.particle.SoulParticleOptions;
import com.soulcontinent.registry.ModBlockEntities;
import com.soulcontinent.registry.ModItems;
import com.soulcontinent.soul.SoulCapability;
import com.soulcontinent.soul.SoulData;
import com.soulcontinent.soul.SoulFX;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Котёл алхимии: вода + до 6 ингредиентов + огонь снизу → пилюля. Ранг пилюли (обычная … божественная)
 * зависит от качества ингредиентов, уровня и врождённой силы алхимика и удачи.
 */
public class AlchemyCauldronBlockEntity extends BlockEntity {
    public static final int MAX_INGREDIENTS = 6;
    public static final int BREW_TIME = 200;

    public boolean water;
    public final List<ItemStack> ingredients = new ArrayList<>();
    public int brewTicks;
    private int alchemistLevel;
    private int alchemistInnate;

    public AlchemyCauldronBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CAULDRON.get(), pos, state);
    }

    public static boolean isIngredient(ItemStack s) {
        Item i = s.getItem();
        return i instanceof BeastCoreItem || i == ModItems.MOON_ORCHID.get() || i == ModItems.BLOOD_GINSENG.get() || i == ModItems.ICE_LOTUS.get()
                || i == ModItems.FLAME_LILY.get() || i == ModItems.SKY_PEONY.get() || i == ModItems.GHOST_MUSHROOM.get()
                || i == ModItems.SNOW_CHRYSANTHEMUM.get() || i == ModItems.SUN_GRASS.get() || i == ModItems.BEAST_BLOOD.get()
                || i == ModItems.SOUL_CRYSTAL.get() || i instanceof SpiritHerbItem || i instanceof com.soulcontinent.item.BeastPartItem;
    }

    public static boolean hasHeat(Level level, BlockPos pos) {
        BlockState b = level.getBlockState(pos.below());
        if (b.is(Blocks.CAMPFIRE) || b.is(Blocks.SOUL_CAMPFIRE)) return b.getValue(CampfireBlock.LIT);
        return b.is(Blocks.FIRE) || b.is(Blocks.SOUL_FIRE) || b.is(Blocks.LAVA) || b.is(Blocks.MAGMA_BLOCK);
    }

    public boolean addIngredient(ItemStack s) {
        if (!water || brewTicks > 0 || ingredients.size() >= MAX_INGREDIENTS || !isIngredient(s)) return false;
        ingredients.add(s.copyWithCount(1));
        changed();
        return true;
    }

    public ItemStack takeLast() {
        if (ingredients.isEmpty() || brewTicks > 0) return ItemStack.EMPTY;
        ItemStack s = ingredients.remove(ingredients.size() - 1);
        changed();
        return s;
    }

    public boolean start(ServerPlayer p) {
        if (!water || ingredients.isEmpty() || brewTicks > 0) return false;
        if (!hasHeat(level, worldPosition)) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.cauldron_heat").withStyle(ChatFormatting.RED), true);
            return false;
        }
        SoulData d = SoulCapability.get(p);
        alchemistLevel = d.level;
        alchemistInnate = d.innate;
        brewTicks = BREW_TIME;
        level.playSound(null, worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1f, 0.7f);
        changed();
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AlchemyCauldronBlockEntity be) {
        if (be.brewTicks <= 0) return;
        ServerLevel sl = (ServerLevel) level;
        be.brewTicks--;
        if (be.brewTicks % 4 == 0) {
            sl.sendParticles(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5, pos.getY() + 0.75, pos.getZ() + 0.5, 4, 0.25, 0.02, 0.25, 0.01);
            sl.sendParticles(SoulParticleOptions.flare(be.brewColor(), 0.35f, 30), pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 2, 0.2, 0.2, 0.2, 0.02);
        }
        if (be.brewTicks % 40 == 0) sl.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.6f, 1.0f);
        if (!hasHeat(level, pos)) {
            // Огонь погас — варка сорвалась
            be.brewTicks = 0;
            be.fail(sl);
            return;
        }
        if (be.brewTicks == 0) be.finish(sl);
    }

    /** Цвет зелья по главному ингредиенту. */
    public int brewColor() {
        PillItem.Kind k = recipe();
        return k == null ? 0x6A8060 : k.color;
    }

    private int count(Item i) {
        int n = 0;
        for (ItemStack s : ingredients) if (s.is(i)) n++;
        return n;
    }

    private int maxCore() {
        int m = -1;
        for (ItemStack s : ingredients) if (s.getItem() instanceof BeastCoreItem c) m = Math.max(m, c.tier);
        return m;
    }

    /** Рецепты (порядок ингредиентов не важен). */
    public PillItem.Kind recipe() {
        // v4: новые рецепты (проверяются первыми — они требуют редких трав и частей зверей)
        if (count(ModItems.EIGHT_PETAL_LOTUS.get()) > 0 && count(ModItems.DRAGON_FERN.get()) > 0 && maxCore() >= 4) return PillItem.Kind.DIVINE_ESSENCE;
        if (count(ModItems.STAR_MOSS.get()) > 0 && (count(ModItems.INK_SAC_ABYSS.get()) > 0 || count(ModItems.SEA_PEARL.get()) > 0)) return PillItem.Kind.CLEAR_MIND;
        if (count(ModItems.JADE_GINSENG.get()) > 0 && (count(ModItems.SHELL_FRAGMENT.get()) > 0 || count(ModItems.SERPENT_SCALE.get()) > 0)) return PillItem.Kind.IRON_SKIN;
        if (count(ModItems.WIND_REED.get()) > 0 && count(ModItems.SPIRIT_FEATHER.get()) > 0) return PillItem.Kind.WIND_STEP;
        if (count(ModItems.FROST_CRYSTAL_FLOWER.get()) > 0 && count(ModItems.CRYSTAL_SHARD.get()) > 0 && maxCore() >= 2) return PillItem.Kind.MERIDIAN_EXPANSION;
        if ((count(ModItems.BEAST_FANG.get()) > 0 || count(ModItems.BEAST_CLAW.get()) > 0) && count(ModItems.SAND_SUNBLOOM.get()) > 0) return PillItem.Kind.BONE_FORGING;
        if (count(ModItems.NIGHT_POISON_LILY.get()) > 0 && count(ModItems.VENOM_STINGER.get()) > 0) return PillItem.Kind.BODY_TEMPERING;
        if (count(ModItems.FLAME_LILY.get()) > 0 && count(ModItems.SKY_PEONY.get()) > 0 && maxCore() >= 3) return PillItem.Kind.BREAKTHROUGH;
        if (count(ModItems.ICE_LOTUS.get()) > 0 && maxCore() >= 2) return PillItem.Kind.MERIDIAN;
        if (count(ModItems.SNOW_CHRYSANTHEMUM.get()) > 0 && count(ModItems.BEAST_BLOOD.get()) > 0) return PillItem.Kind.BODY_TEMPERING;
        if (count(ModItems.BLOOD_GINSENG.get()) > 0 && ingredients.size() >= 2) return PillItem.Kind.RECOVERY;
        if (count(ModItems.MOON_ORCHID.get()) > 0 && maxCore() >= 0) return PillItem.Kind.SOUL_POWER;
        return null;
    }

    private int quality() {
        int q = 0;
        for (ItemStack s : ingredients) {
            Item i = s.getItem();
            if (i instanceof BeastCoreItem c) q += 2 + c.tier * 2;
            else if (i == ModItems.ICE_LOTUS.get()) q += 4;
            else if (i == ModItems.SOUL_CRYSTAL.get() || i == ModItems.BEAST_BLOOD.get()) q += 2;
            else if (i == ModItems.SUN_GRASS.get()) q += 1;
            else q += 2;
        }
        q += alchemistLevel / 15 + alchemistInnate / 3;
        q += level.random.nextInt(5);
        return q;
    }

    private void finish(ServerLevel sl) {
        PillItem.Kind kind = recipe();
        if (kind == null) {
            fail(sl);
            return;
        }
        int q = quality();
        int grade = q < 7 ? 0 : q < 11 ? 1 : q < 16 ? 2 : q < 22 ? 3 : 4;
        int count = grade <= 1 ? 2 : 1;
        ItemStack pill = PillItem.create(kind, grade, count);
        Vec3 c = Vec3.atCenterOf(worldPosition).add(0, 0.6, 0);
        ItemEntity ie = new ItemEntity(sl, c.x, c.y, c.z, pill, 0, 0.35, 0);
        ie.setDefaultPickUpDelay();
        sl.addFreshEntity(ie);
        int col = PillItem.GRADE_COLORS[grade];
        SoulFX.fx(sl, SoulFX.Fx.PILLAR, Vec3.atBottomCenterOf(worldPosition).add(0, 1, 0), Vec3.ZERO, col, 2 + grade, 30 + grade * 10, -1);
        SoulFX.fx(sl, SoulFX.Fx.RING_BURST, c, Vec3.ZERO, col, 1.5f + grade * 0.6f, 16, -1);
        if (grade >= 4) {
            SoulFX.fx(sl, SoulFX.Fx.GLYPH_CIRCLE, Vec3.atBottomCenterOf(worldPosition), Vec3.ZERO, 0xFFD700, 4, 80, -1);
            sl.playSound(null, worldPosition, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 1f, 1f);
        }
        sl.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5f, 0.6f + grade * 0.15f);
        for (ServerPlayer pl : sl.getEntitiesOfClass(ServerPlayer.class, new net.minecraft.world.phys.AABB(worldPosition).inflate(8))) {
            pl.displayClientMessage(Component.translatable("msg.soulcontinent.cauldron_done",
                    Component.translatable("pill.soulcontinent.grade." + grade), pill.getHoverName()).withStyle(s -> s.withColor(col)), true);
        }
        reset();
    }

    private void fail(ServerLevel sl) {
        sl.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, 30, 0.3, 0.3, 0.3, 0.02);
        sl.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1f, 0.8f);
        for (ServerPlayer pl : sl.getEntitiesOfClass(ServerPlayer.class, new net.minecraft.world.phys.AABB(worldPosition).inflate(8))) {
            pl.displayClientMessage(Component.translatable("msg.soulcontinent.cauldron_fail").withStyle(ChatFormatting.GRAY), true);
        }
        reset();
    }

    private void reset() {
        ingredients.clear();
        water = false;
        brewTicks = 0;
        changed();
    }

    public void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("Water", water);
        tag.putInt("Brew", brewTicks);
        tag.putInt("AlcLevel", alchemistLevel);
        tag.putInt("AlcInnate", alchemistInnate);
        ListTag list = new ListTag();
        for (ItemStack s : ingredients) list.add(s.save(new CompoundTag()));
        tag.put("Items", list);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        water = tag.getBoolean("Water");
        brewTicks = tag.getInt("Brew");
        alchemistLevel = tag.getInt("AlcLevel");
        alchemistInnate = tag.getInt("AlcInnate");
        ingredients.clear();
        ListTag list = tag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) ingredients.add(ItemStack.of(list.getCompound(i)));
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag t = new CompoundTag();
        saveAdditional(t);
        return t;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
