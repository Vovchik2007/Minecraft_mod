package com.soulcontinent.item;

import com.soulcontinent.registry.ModItems;
import com.soulcontinent.soul.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Кость души — сокровище зверя 10000+ лет. ПКМ — слияние с телом (по одной кости в каждый слот). */
public class SoulBoneItem extends Item {
    public final SoulBoneType type;

    public SoulBoneItem(SoulBoneType type) {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
        this.type = type;
    }

    public static ItemStack create(SoulBoneType type, int age, com.soulcontinent.entity.BeastSpecies species) {
        ItemStack s = new ItemStack(ModItems.SOUL_BONES.get(type).get());
        s.getOrCreateTag().putInt("BoneAge", age);
        s.getOrCreateTag().putString("BoneSpecies", species.id);
        return s;
    }

    public static String species(ItemStack s) {
        return s.hasTag() && s.getTag().contains("BoneSpecies") ? s.getTag().getString("BoneSpecies") : "moon_wolf";
    }

    public static int age(ItemStack s) {
        return s.hasTag() && s.getTag().contains("BoneAge") ? s.getTag().getInt("BoneAge") : 10000;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return age(stack) >= 100000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        ServerPlayer p = (ServerPlayer) player;
        SoulData d = SoulCapability.get(p);
        if (!d.awakened) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.not_awakened").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (d.bones.containsKey(type)) {
            p.displayClientMessage(Component.translatable("msg.soulcontinent.bone_slot_taken").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        int age = age(stack);
        d.bones.put(type, new SoulData.Bone(age, species(stack)));
        p.hurt(p.damageSources().magic(), Math.min(p.getHealth() - 1, 4 + RingAge.tier(age) * 2));
        p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0));
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
        SoulFX.column(p.serverLevel(), p.position(), 4, 50, RingAge.glowColor(age));
        SoulFX.fx(p.serverLevel(), SoulFX.Fx.PILLAR, p.position(), net.minecraft.world.phys.Vec3.ZERO, RingAge.glowColor(age), 4, 50, p.getId());
        SoulFX.fx(p.serverLevel(), SoulFX.Fx.GLYPH_CIRCLE, p.position(), net.minecraft.world.phys.Vec3.ZERO, 0xFFD700, 3, 60, p.getId());
        SoulFX.fx(p.serverLevel(), SoulFX.Fx.SHAKE, p.position(), net.minecraft.world.phys.Vec3.ZERO, 0, 0.8f, 20, -1);
        SoulFX.burst(p.serverLevel(), p.position().add(0, 1, 0), 80, 0.6, 0xFFD700, 0.8f);
        level.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1f, 0.6f);
        p.sendSystemMessage(Component.translatable("msg.soulcontinent.bone_fused",
                Component.translatable("bone.soulcontinent." + type.id), RingAge.format(age)).withStyle(ChatFormatting.GOLD));
        SoulManager.applyStats(p, d);
        SoulManager.sync(p);
        if (!p.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int age = age(stack);
        tooltip.add(Component.translatable("tooltip.soulcontinent.bone_age", RingAge.format(age)).withStyle(s -> s.withColor(RingAge.glowColor(age))));
        tooltip.add(Component.translatable("entity.soulcontinent." + species(stack)).withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable("tooltip.soulcontinent.bone." + type.id).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("boneskill.soulcontinent." + type.id).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.soulcontinent.bone_use").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
