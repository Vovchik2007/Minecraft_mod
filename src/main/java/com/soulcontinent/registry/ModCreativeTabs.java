package com.soulcontinent.registry;

import com.soulcontinent.SoulContinent;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SoulContinent.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.soulcontinent"))
            .icon(() -> new ItemStack(ModItems.SOUL_SCROLL.get()))
            .displayItems((params, out) -> {
                out.accept(ModItems.SOUL_SCROLL.get());
                out.accept(ModItems.AWAKENING_ALTAR.get());
                out.accept(ModItems.SOUL_ORB.get());
                out.accept(ModItems.SOUL_STONE.get());
                out.accept(ModItems.SOUL_STONE_GLOWING.get());
                out.accept(ModItems.SPIRIT_LOG.get());
                out.accept(ModItems.SPIRIT_PLANKS.get());
                out.accept(ModItems.SPIRIT_LEAVES_AZURE.get());
                out.accept(ModItems.SPIRIT_LEAVES_VIOLET.get());
                out.accept(ModItems.SPIRIT_LEAVES_GOLD.get());
                out.accept(ModItems.SPIRIT_LEAVES_CRIMSON.get());
                out.accept(ModItems.SPIRIT_GRASS.get());
                for (var h : new net.minecraftforge.registries.RegistryObject[]{ModItems.MOON_ORCHID, ModItems.BLOOD_GINSENG, ModItems.ICE_LOTUS, ModItems.FLAME_LILY,
                        ModItems.SKY_PEONY, ModItems.GHOST_MUSHROOM, ModItems.SNOW_CHRYSANTHEMUM, ModItems.SUN_GRASS}) out.accept((net.minecraft.world.item.Item) h.get());
                out.accept(ModItems.PILL_BOOK.get());
                out.accept(ModItems.ALCHEMY_CAULDRON.get());
                out.accept(ModItems.INCENSE_BURNER.get());
                out.accept(ModItems.MEDITATION_CUSHION.get());
                out.accept(ModItems.SOUL_LANTERN.get());
                out.accept(ModItems.REBIRTH_ALTAR.get());
                out.accept(ModItems.SHATTER_ALTAR.get());
                out.accept(ModItems.RETURN_TALISMAN.get());
                for (com.soulcontinent.item.PillItem.Kind k : com.soulcontinent.item.PillItem.Kind.values()) {
                    out.accept(com.soulcontinent.item.PillItem.create(k, 0, 1));
                    out.accept(com.soulcontinent.item.PillItem.create(k, 4, 1));
                }
                ModItems.BEAST_CORES.forEach(r -> out.accept(r.get()));
                out.accept(ModItems.COPPER_SOUL_COIN.get());
                out.accept(ModItems.SILVER_SOUL_COIN.get());
                out.accept(ModItems.GOLD_SOUL_COIN.get());
                out.accept(ModItems.SOUL_CRYSTAL.get());
                out.accept(ModItems.BEAST_HIDE.get());
                out.accept(ModItems.BEAST_BLOOD.get());
                out.accept(ModItems.BEAST_MEAT.get());
                out.accept(ModItems.COOKED_BEAST_MEAT.get());
                out.accept(ModItems.SPIRIT_BLADE.get());
                out.accept(ModItems.THROWING_NEEDLES.get());
                out.accept(ModItems.HIDE_HELMET.get());
                out.accept(ModItems.HIDE_CHESTPLATE.get());
                out.accept(ModItems.HIDE_LEGGINGS.get());
                out.accept(ModItems.HIDE_BOOTS.get());
                ModItems.SOUL_BONES.values().forEach(r -> out.accept(r.get()));
                ModItems.EGGS.values().forEach(r -> out.accept(r.get()));
            }).build());
}
