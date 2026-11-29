package com.soulcontinent.item;

import com.soulcontinent.soul.SoulFX;
import com.soulcontinent.world.ContinentLayout;
import com.soulcontinent.world.ContinentMap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Нефритовый талисман возвращения: переносит на площадь ближайшего города. */
public class ReturnTalismanItem extends Item {
    public ReturnTalismanItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer sp)) return InteractionResultHolder.success(stack);
        if (!ContinentMap.isContinent(sp.serverLevel())) {
            sp.displayClientMessage(Component.translatable("msg.soulcontinent.not_continent").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        ContinentLayout.City best = null;
        double bd = Double.MAX_VALUE;
        for (ContinentLayout.City c : ContinentLayout.cities()) {
            double d = c.dist(sp.getX(), sp.getZ());
            if (d < bd) { bd = d; best = c; }
        }
        if (best == null) return InteractionResultHolder.fail(stack);
        SoulFX.fx(sp.serverLevel(), SoulFX.Fx.PILLAR, sp.position(), Vec3.ZERO, 0x7CFFC0, 4, 20, -1);
        sp.teleportTo(best.cx() + 0.5, best.baseY() + 0.1, best.cz() + 6.5);
        sp.fallDistance = 0;
        SoulFX.fx(sp.serverLevel(), SoulFX.Fx.PILLAR, sp.position(), Vec3.ZERO, 0x7CFFC0, 4, 30, -1);
        level.playSound(null, sp.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1f, 0.8f);
        sp.displayClientMessage(Component.translatable("region.soulcontinent." + best.key()).withStyle(ChatFormatting.GREEN), true);
        sp.getCooldowns().addCooldown(this, 200);
        if (!sp.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.soulcontinent.return_talisman").withStyle(ChatFormatting.GRAY));
    }
}
