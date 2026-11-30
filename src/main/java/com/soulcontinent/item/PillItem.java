package com.soulcontinent.item;

import com.soulcontinent.registry.ModItems;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * Пилюли, сваренные в котле алхимии. Ранг: 0 обычная, 1 хорошая, 2 превосходная, 3 небесная, 4 божественная.
 * Ранг умножает силу эффекта.
 */
public class PillItem extends Item {
    public enum Kind {
        SOUL_POWER(0x7FD8FF), MERIDIAN(0xFFD040), RECOVERY(0x7CF09A), BODY_TEMPERING(0xFF7A50), BREAKTHROUGH(0xC070FF),
        CLEAR_MIND(0x9AB8FF), IRON_SKIN(0xB0B8C8), WIND_STEP(0x9AFFD0), MERIDIAN_EXPANSION(0xFF9AE0), BONE_FORGING(0xF0E6C8), DIVINE_ESSENCE(0xFFE860);

        public final int color;

        Kind(int color) {
            this.color = color;
        }
    }

    public static final double[] GRADE_MULT = {1.0, 1.5, 2.2, 3.5, 6.0};
    public static final int[] GRADE_COLORS = {0xDDDDDD, 0x7CF09A, 0x6FB8FF, 0xC070FF, 0xFFD700};

    public final Kind kind;

    public PillItem(Kind kind) {
        super(new Properties().stacksTo(16).rarity(Rarity.RARE)
                .food(new FoodProperties.Builder().nutrition(1).saturationMod(0.2f).alwaysEat().fast().build()));
        this.kind = kind;
    }

    public static ItemStack create(Kind kind, int grade, int count) {
        Item item = switch (kind) {
            case SOUL_POWER -> ModItems.SOUL_POWER_PILL.get();
            case MERIDIAN -> ModItems.MERIDIAN_PILL.get();
            case RECOVERY -> ModItems.RECOVERY_PILL.get();
            case BODY_TEMPERING -> ModItems.TEMPERING_PILL.get();
            case BREAKTHROUGH -> ModItems.BREAKTHROUGH_PILL.get();
            case CLEAR_MIND -> ModItems.CLEAR_MIND_PILL.get();
            case IRON_SKIN -> ModItems.IRON_SKIN_PILL.get();
            case WIND_STEP -> ModItems.WIND_STEP_PILL.get();
            case MERIDIAN_EXPANSION -> ModItems.MERIDIAN_EXPANSION_PILL.get();
            case BONE_FORGING -> ModItems.BONE_FORGING_PILL.get();
            case DIVINE_ESSENCE -> ModItems.DIVINE_ESSENCE_PILL.get();
        };
        ItemStack s = new ItemStack(item, count);
        s.getOrCreateTag().putInt("Grade", grade);
        return s;
    }

    public static int grade(ItemStack s) {
        return s.hasTag() ? Math.max(0, Math.min(4, s.getTag().getInt("Grade"))) : 0;
    }

    @Override
    public Component getName(ItemStack stack) {
        int g = grade(stack);
        return Component.translatable("pill.soulcontinent.grade." + g).append(" ").append(super.getName(stack))
                .withStyle(s -> s.withColor(GRADE_COLORS[g]));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return grade(stack) >= 3;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer p) {
            SoulData d = SoulCapability.get(p);
            int g = grade(stack);
            double m = GRADE_MULT[g];
            switch (kind) {
                case SOUL_POWER -> SoulManager.addXp(p, d, (120 + d.level * 10) * m, true);
                case MERIDIAN -> {
                    d.bodyTempering += (int) (10 * m);
                    int chance = 35 + g * 15;
                    if (d.awakened && d.innate < 10 && p.getRandom().nextInt(100) < chance) {
                        d.innate++;
                        p.sendSystemMessage(Component.translatable("msg.soulcontinent.innate_up", d.innate).withStyle(ChatFormatting.GOLD));
                    }
                    p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0));
                }
                case RECOVERY -> {
                    p.heal(p.getMaxHealth());
                    d.mana = d.maxMana();
                    p.removeAllEffects();
                    p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, (int) (160 * m), Math.min(3, g)));
                }
                case BODY_TEMPERING -> {
                    d.bodyTempering += (int) (12 * m);
                    p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, (int) (600 * m), Math.min(2, g / 2)));
                    p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, (int) (600 * m), Math.min(2, g / 2)));
                }
                case CLEAR_MIND -> {
                    d.mana = d.maxMana();
                    p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, (int) (2400 * m), Math.min(2, g / 2)));
                    p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, (int) (2400 * m), 0));
                    SoulManager.addXp(p, d, (60 + d.level * 4) * m, true);
                }
                case IRON_SKIN -> {
                    p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, (int) (1800 * m), Math.min(3, 1 + g / 2)));
                    p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, (int) (1800 * m), Math.min(4, 1 + g)));
                }
                case WIND_STEP -> {
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, (int) (3600 * m), Math.min(3, 1 + g / 2)));
                    p.addEffect(new MobEffectInstance(MobEffects.JUMP, (int) (3600 * m), Math.min(2, g / 2)));
                    p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, (int) (1200 * m), 0));
                }
                case MERIDIAN_EXPANSION -> {
                    d.breakthroughTicks = Math.max(d.breakthroughTicks, (int) (24000 * m));
                    d.bodyTempering += (int) (8 * m);
                    p.sendSystemMessage(Component.translatable("msg.soulcontinent.breakthrough").withStyle(ChatFormatting.LIGHT_PURPLE));
                }
                case BONE_FORGING -> {
                    d.bodyTempering += (int) (25 * m);
                    p.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, (int) (6000 * m), Math.min(4, 1 + g)));
                }
                case DIVINE_ESSENCE -> {
                    SoulManager.addXp(p, d, (600 + d.level * 30) * m, true);
                    d.bodyTempering += (int) (20 * m);
                    if (d.awakened && d.innate < 10 && p.getRandom().nextInt(100) < 20 + g * 15) {
                        d.innate++;
                        p.sendSystemMessage(Component.translatable("msg.soulcontinent.innate_up", d.innate).withStyle(ChatFormatting.GOLD));
                    }
                }
                case BREAKTHROUGH -> {
                    d.breakthroughTicks = Math.max(d.breakthroughTicks, (int) (6000 * m));
                    p.sendSystemMessage(Component.translatable("msg.soulcontinent.breakthrough").withStyle(ChatFormatting.LIGHT_PURPLE));
                }
            }
            int col = GRADE_COLORS[g];
            SoulFX.fx(p.serverLevel(), SoulFX.Fx.PILLAR, p.position(), net.minecraft.world.phys.Vec3.ZERO, col, 2 + g, 30 + g * 8, p.getId());
            if (g >= 4) SoulFX.fx(p.serverLevel(), SoulFX.Fx.GLYPH_CIRCLE, p.position(), net.minecraft.world.phys.Vec3.ZERO, 0xFFD700, 3, 60, p.getId());
            SoulManager.applyStats(p, d);
            SoulManager.sync(p);
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int g = grade(stack);
        tooltip.add(Component.translatable("tooltip.soulcontinent.pill." + kind.name().toLowerCase(Locale.ROOT)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.soulcontinent.pill_grade", String.format("×%.1f", GRADE_MULT[g])).withStyle(s -> s.withColor(GRADE_COLORS[g])));
    }
}
