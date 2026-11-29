package com.soulcontinent.item;

import com.soulcontinent.soul.RingAge;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Ядро зверя духа — сгусток силы его кольца. Ингредиент пилюль. */
public class BeastCoreItem extends Item {
    public final int tier;

    public BeastCoreItem(int tier, Properties props) {
        super(props);
        this.tier = tier;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return tier >= 3;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int[] ages = {10, 100, 1000, 10000, 100000};
        tooltip.add(Component.translatable("ring.soulcontinent.tier." + tier).withStyle(s -> s.withColor(RingAge.glowColor(ages[tier]))));
        tooltip.add(Component.translatable("tooltip.soulcontinent.core").withStyle(ChatFormatting.GRAY));
    }
}
