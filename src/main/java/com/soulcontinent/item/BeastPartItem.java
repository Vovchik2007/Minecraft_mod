package com.soulcontinent.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Части зверей духа (клыки, когти, чешуя, перья, жемчуг…) — ингредиенты пилюль и редкий товар для скупщиков. */
public class BeastPartItem extends Item {
    public BeastPartItem(Properties props) {
        super(props);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.soulcontinent.beast_part").withStyle(ChatFormatting.GRAY));
    }
}
