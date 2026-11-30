package com.soulcontinent.entity;

import com.soulcontinent.item.PillItem;
import com.soulcontinent.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

/**
 * Торговцы городов Континента. Живут в своих лавках и не уходят. Продают предметы мода
 * и скупают добычу мастеров души за монеты душ.
 * 0 — алхимик (пилюли, травы), 1 — скупщик зверей (ядра, кровь, кости), 2 — оружейник (снаряжение, бомбы),
 * 3 — книжник (трактаты, карты, компасы), 4 — чайный мастер (эликсиры, угощения), 5 — ювелир (талисманы, редкости).
 */
public class SoulTraderEntity extends WanderingTrader {
    private static final EntityDataAccessor<Integer> TYPE = SynchedEntityData.defineId(SoulTraderEntity.class, EntityDataSerializers.INT);
    public static final int TYPES = 6;

    public SoulTraderEntity(EntityType<? extends WanderingTrader> type, Level level) {
        super(type, level);
        setDespawnDelay(0);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(TYPE, 0);
    }

    public int getTraderType() {
        return entityData.get(TYPE);
    }

    public void setTraderType(int t) {
        entityData.set(TYPE, Math.floorMod(t, TYPES));
        offers = null;
        setCustomName(Component.translatable("trader.soulcontinent." + Math.floorMod(t, TYPES)));
        setCustomNameVisible(true);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("TraderType", getTraderType());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(TYPE, tag.getInt("TraderType"));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        setDespawnDelay(0);
        // торговец живёт в своей лавке: не уходит дальше 5 блоков от места появления
        if (!hasRestriction()) restrictTo(blockPosition(), 5);
        if (!level().isClientSide && getRestrictCenter().distSqr(blockPosition()) > 64 && tickCount % 40 == 0)
            getNavigation().moveTo(getRestrictCenter().getX() + 0.5, getRestrictCenter().getY(), getRestrictCenter().getZ() + 0.5, 0.5);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // убираем «бродячие» цели: торговец не уходит за край города
        goalSelector.getAvailableGoals().removeIf(g -> g.getGoal() instanceof net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal
                || g.getGoal().getClass().getSimpleName().contains("Wander"));
        goalSelector.addGoal(6, new net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal(this, 0.35));
    }



    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    private static ItemStack st(Item i, int n) {
        return new ItemStack(i, n);
    }

    private static ItemStack copper(int n) { return st(ModItems.COPPER_SOUL_COIN.get(), n); }
    private static ItemStack silver(int n) { return st(ModItems.SILVER_SOUL_COIN.get(), n); }
    private static ItemStack gold(int n) { return st(ModItems.GOLD_SOUL_COIN.get(), n); }

    private void sell(MerchantOffers o, ItemStack price, ItemStack what, int uses) {
        o.add(new MerchantOffer(price, what, uses, 4, 0.05f));
    }

    private void buy(MerchantOffers o, ItemStack what, ItemStack pay, int uses) {
        o.add(new MerchantOffer(what, pay, uses, 4, 0.05f));
    }

    @Override
    protected void updateTrades() {
        MerchantOffers o = getOffers();
        switch (getTraderType()) {
            case 0 -> { // алхимик
                sell(o, silver(6), PillItem.create(PillItem.Kind.SOUL_POWER, 0, 1), 8);
                sell(o, silver(10), PillItem.create(PillItem.Kind.RECOVERY, 1, 1), 6);
                sell(o, gold(3), PillItem.create(PillItem.Kind.BODY_TEMPERING, 1, 1), 4);
                sell(o, gold(8), PillItem.create(PillItem.Kind.MERIDIAN, 2, 1), 2);
                sell(o, gold(16), PillItem.create(PillItem.Kind.BREAKTHROUGH, 2, 1), 1);
                sell(o, silver(4), st(ModItems.MOON_ORCHID.get(), 1), 12);
                sell(o, silver(8), st(ModItems.BLOOD_GINSENG.get(), 1), 8);
                sell(o, gold(2), st(ModItems.ICE_LOTUS.get(), 1), 4);
                sell(o, silver(12), st(ModItems.MANA_ELIXIR.get(), 1), 8);
                buy(o, st(ModItems.SUN_GRASS.get(), 6), silver(1), 16);
                buy(o, st(ModItems.GHOST_MUSHROOM.get(), 3), silver(2), 12);
                buy(o, st(ModItems.FLAME_LILY.get(), 1), silver(5), 8);
            }
            case 1 -> { // скупщик зверей
                buy(o, st(ModItems.BEAST_CORES.get(0).get(), 4), silver(2), 16);
                buy(o, st(ModItems.BEAST_CORES.get(1).get(), 2), silver(6), 12);
                buy(o, st(ModItems.BEAST_CORES.get(2).get(), 1), gold(2), 8);
                buy(o, st(ModItems.BEAST_CORES.get(3).get(), 1), gold(8), 4);
                buy(o, st(ModItems.BEAST_CORES.get(4).get(), 1), gold(24), 2);
                buy(o, st(ModItems.BEAST_BLOOD.get(), 2), silver(5), 12);
                buy(o, st(ModItems.BEAST_HIDE.get(), 4), silver(2), 16);
                sell(o, silver(10), st(ModItems.BEAST_BAIT.get(), 1), 6);
                sell(o, silver(16), st(ModItems.BEAST_NET.get(), 2), 4);
                sell(o, gold(4), st(ModItems.BEAST_TRACKER.get(), 1), 2);
                sell(o, gold(3), st(ModItems.APPRAISAL_MIRROR.get(), 1), 2);
                sell(o, gold(2), st(ModItems.BEAST_CORES.get(2).get(), 1), 4);
            }
            case 2 -> { // оружейник
                sell(o, silver(8), st(ModItems.THROWING_NEEDLES.get(), 4), 12);
                sell(o, silver(10), st(ModItems.SOUL_DART.get(), 4), 12);
                sell(o, gold(10), st(ModItems.SPIRIT_BLADE.get(), 1), 2);
                sell(o, silver(14), st(ModItems.THUNDER_BOMB.get(), 2), 6);
                sell(o, silver(20), st(ModItems.WEAPON_RACK.get(), 1), 2);
                sell(o, silver(12), st(ModItems.TRAINING_DUMMY.get(), 1), 2);
                sell(o, silver(18), st(ModItems.BEAST_TRAP.get(), 2), 4);
                sell(o, gold(4), st(ModItems.WAR_DRUM.get(), 1), 2);
                buy(o, st(net.minecraft.world.item.Items.IRON_INGOT, 6), silver(3), 16);
            }
            case 3 -> { // книжник
                sell(o, silver(12), st(ModItems.PILL_BOOK.get(), 1), 2);
                sell(o, silver(10), st(ModItems.SOUL_COMPASS.get(), 1), 4);
                sell(o, gold(5), st(ModItems.TOMB_MAP.get(), 1), 2);
                sell(o, gold(20), st(ModItems.SECRET_MANUAL.get(), 1), 1);
                sell(o, silver(16), st(ModItems.FOREST_SCROLL.get(), 2), 4);
                sell(o, gold(3), st(ModItems.STAR_GLOBE.get(), 1), 2);
                sell(o, silver(8), st(ModItems.RETURN_TALISMAN.get(), 1), 6);
                buy(o, st(net.minecraft.world.item.Items.BOOK, 3), silver(2), 12);
                buy(o, st(net.minecraft.world.item.Items.PAPER, 12), copper(10), 16);
            }
            case 4 -> { // чайный мастер
                sell(o, silver(6), st(ModItems.CLEAR_SKY_TEA.get(), 1), 12);
                sell(o, silver(10), st(ModItems.SPIRIT_WINE.get(), 1), 8);
                sell(o, gold(6), st(ModItems.IMMORTAL_PEACH.get(), 1), 2);
                sell(o, gold(4), st(ModItems.DRAGON_BLOOD.get(), 1), 2);
                sell(o, silver(18), st(ModItems.MEDITATION_CUSHION.get(), 1), 4);
                sell(o, silver(14), st(ModItems.INCENSE_BURNER.get(), 1), 4);
                sell(o, silver(12), st(ModItems.BODHI_BEADS.get(), 1), 2);
                buy(o, st(ModItems.BEAST_MEAT.get(), 6), silver(1), 16);
                buy(o, st(net.minecraft.world.item.Items.SWEET_BERRIES, 16), copper(12), 16);
            }
            default -> { // ювелир
                sell(o, gold(6), st(ModItems.JADE_PENDANT.get(), 1), 2);
                sell(o, gold(14), st(ModItems.PHOENIX_FEATHER.get(), 1), 1);
                sell(o, gold(5), st(ModItems.SEA_CONCH.get(), 1), 2);
                sell(o, gold(4), st(ModItems.JADE_FLUTE.get(), 1), 2);
                sell(o, silver(10), st(ModItems.SHADOW_POWDER.get(), 1), 4);
                sell(o, gold(3), st(ModItems.SOUL_CRYSTAL.get(), 4), 6);
                buy(o, st(net.minecraft.world.item.Items.DIAMOND, 1), gold(2), 12);
                buy(o, st(net.minecraft.world.item.Items.EMERALD, 4), silver(6), 16);
                buy(o, st(ModItems.SOUL_CRYSTAL.get(), 2), silver(8), 12);
            }
        }
        // размен монет у любого торговца
        buy(o, copper(32), silver(1), 64);
        buy(o, silver(16), gold(1), 64);
        sell(o, gold(1), silver(15), 64);
    }
}
