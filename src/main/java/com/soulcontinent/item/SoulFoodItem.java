package com.soulcontinent.item;

import com.soulcontinent.soul.SoulCapability;
import com.soulcontinent.soul.SoulData;
import com.soulcontinent.soul.SoulManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Еда из зверей духа: немного силы души и закалки тела. */
public class SoulFoodItem extends Item {
    private final int xp;

    public SoulFoodItem(Properties props, int xp) {
        super(props);
        this.xp = xp;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer p) {
            SoulData d = SoulCapability.get(p);
            SoulManager.addXp(p, d, xp, false);
            if (p.getRandom().nextInt(3) == 0) d.bodyTempering++;
            SoulManager.sync(p);
        }
        return super.finishUsingItem(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.soulcontinent.beast_meat").withStyle(ChatFormatting.GRAY));
    }
}
