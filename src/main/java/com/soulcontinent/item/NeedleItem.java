package com.soulcontinent.item;

import com.soulcontinent.entity.ThrownNeedleEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Метательные иглы — скрытое оружие: три иглы веером за бросок. */
public class NeedleItem extends Item {
    public NeedleItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.6f, 1.8f);
        if (!level.isClientSide) {
            for (int i = -1; i <= 1; i++) {
                ThrownNeedleEntity n = new ThrownNeedleEntity(level, player);
                n.setItem(stack.copyWithCount(1));
                n.shootFromRotation(player, player.getXRot(), player.getYRot() + i * 6f, 0f, 2.6f, 0.5f);
                level.addFreshEntity(n);
            }
        }
        player.getCooldowns().addCooldown(this, 12);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.soulcontinent.needles").withStyle(ChatFormatting.GRAY));
    }
}
