package com.soulcontinent.item;

import com.soulcontinent.soul.SoulCapability;
import com.soulcontinent.soul.SoulData;
import com.soulcontinent.soul.SoulFX;
import com.soulcontinent.soul.SoulManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Духовная трава: можно посадить (ПКМ по земле) или съесть. Ускоряет культивацию и закаляет тело. */
public class SpiritHerbItem extends ItemNameBlockItem {
    public enum Kind { MOON_ORCHID, BLOOD_GINSENG, ICE_LOTUS, FLAME_LILY, SKY_PEONY, GHOST_MUSHROOM, SNOW_CHRYSANTHEMUM, SUN_GRASS,
        EIGHT_PETAL_LOTUS, WIND_REED, STAR_MOSS, DRAGON_FERN, JADE_GINSENG, FROST_CRYSTAL_FLOWER, SAND_SUNBLOOM, NIGHT_POISON_LILY }

    private final Kind kind;

    public SpiritHerbItem(Block block, Kind kind) {
        super(block, new Properties().rarity(kind == Kind.ICE_LOTUS ? Rarity.EPIC : Rarity.RARE)
                .food(new FoodProperties.Builder().nutrition(2).saturationMod(0.6f).alwaysEat().build()));
        this.kind = kind;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer p) {
            SoulData d = SoulCapability.get(p);
            switch (kind) {
                case MOON_ORCHID -> {
                    SoulManager.addXp(p, d, 60 + d.level * 4, true);
                    p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0));
                    d.mana = d.maxMana();
                }
                case BLOOD_GINSENG -> {
                    p.heal(p.getMaxHealth());
                    p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 1));
                    d.bodyTempering += 4;
                }
                case ICE_LOTUS -> {
                    d.bodyTempering += 20;
                    SoulManager.addXp(p, d, 200 + d.level * 10, true);
                    p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 1));
                    if (d.awakened && d.innate < 10 && p.getRandom().nextInt(4) == 0) {
                        d.innate++;
                        p.sendSystemMessage(Component.translatable("msg.soulcontinent.innate_up", d.innate).withStyle(ChatFormatting.GOLD));
                    }
                }
                case FLAME_LILY -> {
                    d.bodyTempering += 8;
                    p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 2400, 0));
                    p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 0));
                }
                case SKY_PEONY -> {
                    SoulManager.addXp(p, d, 40 + d.level * 3, true);
                    p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 1200, 0));
                    p.addEffect(new MobEffectInstance(MobEffects.JUMP, 1200, 1));
                }
                case GHOST_MUSHROOM -> {
                    p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 1200, 0));
                    d.mana = Math.min(d.maxMana(), d.mana + d.maxMana() * 0.5f);
                }
                case SNOW_CHRYSANTHEMUM -> {
                    d.bodyTempering += 6;
                    p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 0));
                }
                case SUN_GRASS -> {
                    SoulManager.addXp(p, d, 15 + d.level, false);
                    p.getFoodData().eat(4, 0.6f);
                }
                case EIGHT_PETAL_LOTUS -> { d.bodyTempering += 15; SoulManager.addXp(p, d, 150 + d.level * 8, true); p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 3600, 0)); }
                case WIND_REED -> p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1));
                case STAR_MOSS -> { d.mana = d.maxMana(); p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 2400, 0)); }
                case DRAGON_FERN -> { d.bodyTempering += 10; p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 1)); }
                case JADE_GINSENG -> { p.heal(p.getMaxHealth() * 0.5f); SoulManager.addXp(p, d, 80 + d.level * 5, true); }
                case FROST_CRYSTAL_FLOWER -> { d.bodyTempering += 12; p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 1200, 1)); }
                case SAND_SUNBLOOM -> { p.getFoodData().eat(8, 1f); SoulManager.addXp(p, d, 30 + d.level * 2, false); }
                case NIGHT_POISON_LILY -> { p.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0)); SoulManager.addXp(p, d, 120 + d.level * 6, true); }
            }
            SoulFX.spiral(p.serverLevel(), p.position(), 1.0, 2.2, 30, kind == Kind.BLOOD_GINSENG ? 0xFF3355 : kind == Kind.FLAME_LILY ? 0xFF8C1A : 0xBFF6FF, 0);
            SoulManager.sync(p);
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.soulcontinent.herb." + kind.name().toLowerCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.GRAY));
    }
}
