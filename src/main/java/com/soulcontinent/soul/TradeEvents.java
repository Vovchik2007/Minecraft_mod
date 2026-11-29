package com.soulcontinent.soul;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.registry.ModItems;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Торговля жителей городов Континента: монеты душ, травы, пилюли, ядра зверей. */
@Mod.EventBusSubscriber(modid = SoulContinent.MODID)
public class TradeEvents {
    @SubscribeEvent
    public static void trades(VillagerTradesEvent event) {
        var t = event.getTrades();
        if (event.getType() == VillagerProfession.CLERIC) {
            t.get(1).add((e, r) -> new MerchantOffer(new ItemStack(ModItems.SILVER_SOUL_COIN.get(), 6), new ItemStack(ModItems.MOON_ORCHID.get()), 12, 5, 0.05f));
            t.get(1).add((e, r) -> new MerchantOffer(new ItemStack(ModItems.COPPER_SOUL_COIN.get(), 20), new ItemStack(ModItems.SUN_GRASS.get(), 2), 16, 2, 0.05f));
            t.get(2).add((e, r) -> new MerchantOffer(new ItemStack(ModItems.SILVER_SOUL_COIN.get(), 12), new ItemStack(ModItems.SOUL_ORB.get()), 4, 10, 0.05f));
            t.get(3).add((e, r) -> new MerchantOffer(new ItemStack(ModItems.GOLD_SOUL_COIN.get(), 4), new ItemStack(ModItems.SOUL_POWER_PILL.get()), 6, 15, 0.05f));
            t.get(4).add((e, r) -> new MerchantOffer(new ItemStack(ModItems.GOLD_SOUL_COIN.get(), 12), new ItemStack(ModItems.RECOVERY_PILL.get()), 4, 20, 0.05f));
            t.get(5).add((e, r) -> new MerchantOffer(new ItemStack(ModItems.GOLD_SOUL_COIN.get(), 32), new ItemStack(ModItems.MERIDIAN_PILL.get()), 2, 30, 0.05f));
        }
        if (event.getType() == VillagerProfession.ARMORER || event.getType() == VillagerProfession.WEAPONSMITH) {
            t.get(1).add((e, r) -> new MerchantOffer(new ItemStack(ModItems.SILVER_SOUL_COIN.get(), 8), new ItemStack(ModItems.THROWING_NEEDLES.get(), 4), 12, 5, 0.05f));
            t.get(3).add((e, r) -> new MerchantOffer(new ItemStack(ModItems.GOLD_SOUL_COIN.get(), 10), new ItemStack(ModItems.SPIRIT_BLADE.get()), 2, 20, 0.05f));
        }
        if (event.getType() == VillagerProfession.LEATHERWORKER) {
            t.get(1).add((e, r) -> new MerchantOffer(new ItemStack(ModItems.BEAST_HIDE.get(), 6), new ItemStack(ModItems.SILVER_SOUL_COIN.get(), 3), 16, 3, 0.05f));
        }
        if (event.getType() == VillagerProfession.FARMER || event.getType() == VillagerProfession.BUTCHER) {
            t.get(1).add((e, r) -> new MerchantOffer(new ItemStack(ModItems.BEAST_MEAT.get(), 4), new ItemStack(ModItems.COPPER_SOUL_COIN.get(), 6), 16, 2, 0.05f));
        }
        if (event.getType() == VillagerProfession.LIBRARIAN || event.getType() == VillagerProfession.CARTOGRAPHER) {
            // Ядра зверей скупаются за золото душ
            t.get(2).add((e, r) -> new MerchantOffer(new ItemStack(ModItems.BEAST_CORES.get(1).get(), 2), new ItemStack(ModItems.SILVER_SOUL_COIN.get(), 10), 12, 8, 0.05f));
            t.get(3).add((e, r) -> new MerchantOffer(new ItemStack(ModItems.BEAST_CORES.get(2).get()), new ItemStack(ModItems.GOLD_SOUL_COIN.get(), 3), 8, 15, 0.05f));
            t.get(1).add((e, r) -> new MerchantOffer(new ItemStack(Items.EMERALD, 1), new ItemStack(ModItems.SILVER_SOUL_COIN.get(), 2), 16, 2, 0.05f));
        }
    }
}
