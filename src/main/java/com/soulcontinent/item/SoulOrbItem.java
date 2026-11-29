package com.soulcontinent.item;

import com.soulcontinent.soul.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Сфера измерения души: показывает боевую душу, врождённую силу, уровень и кольца. */
public class SoulOrbItem extends Item {
    public SoulOrbItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            SoulData d = SoulCapability.get(player);
            if (!d.awakened) {
                player.sendSystemMessage(Component.translatable("msg.soulcontinent.orb_dark").withStyle(ChatFormatting.GRAY));
            } else {
                player.sendSystemMessage(Component.translatable("msg.soulcontinent.orb_header").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
                player.sendSystemMessage(Component.translatable("msg.soulcontinent.orb_soul", d.soul.displayName().copy().withStyle(s -> s.withColor(d.soul.color))));
                player.sendSystemMessage(Component.translatable("msg.soulcontinent.orb_innate", d.innate));
                player.sendSystemMessage(Component.translatable("msg.soulcontinent.orb_level", d.level, d.rank().name()));
                for (int i = 0; i < d.rings.size(); i++) {
                    int age = d.rings.get(i);
                    player.sendSystemMessage(Component.literal("  ◯ ").withStyle(s -> s.withColor(RingAge.glowColor(age)))
                            .append(Component.translatable("msg.soulcontinent.orb_ring", i + 1, RingAge.format(age), d.soul.skillName(i, d.ringAspect(i)))));
                }
                player.sendSystemMessage(Component.translatable("msg.soulcontinent.orb_limit", RingAge.format(d.nextRingLimit())).withStyle(ChatFormatting.GOLD));
            }
        }
        player.getCooldowns().addCooldown(this, 20);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.soulcontinent.soul_orb").withStyle(ChatFormatting.GRAY));
    }
}
