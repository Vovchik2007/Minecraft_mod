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
                for (var it : new net.minecraft.world.item.Item[]{ModItems.EIGHT_PETAL_LOTUS.get(), ModItems.WIND_REED.get(), ModItems.STAR_MOSS.get(), ModItems.DRAGON_FERN.get(),
                        ModItems.JADE_GINSENG.get(), ModItems.FROST_CRYSTAL_FLOWER.get(), ModItems.SAND_SUNBLOOM.get(), ModItems.NIGHT_POISON_LILY.get(),
                        ModItems.BEAST_FANG.get(), ModItems.BEAST_CLAW.get(), ModItems.SPIRIT_PELT.get(), ModItems.SPIRIT_FEATHER.get(), ModItems.SERPENT_SCALE.get(),
                        ModItems.SPIRIT_HORN.get(), ModItems.SHELL_FRAGMENT.get(), ModItems.SPIRIT_SILK.get(), ModItems.VENOM_STINGER.get(), ModItems.INK_SAC_ABYSS.get(),
                        ModItems.SEA_PEARL.get(), ModItems.DRAGON_SCALE.get(), ModItems.PHOENIX_PLUME.get(), ModItems.CRYSTAL_SHARD.get()})
                    out.accept(it);
                out.accept(ModItems.SECT_BANNER.get());
                out.accept(ModItems.WAR_DRUM.get());
                out.accept(ModItems.SPIRIT_FOUNTAIN.get());
                out.accept(ModItems.WIND_CHIME.get());
                out.accept(ModItems.ANCESTRAL_TABLET.get());
                out.accept(ModItems.LOTUS_POOL.get());
                out.accept(ModItems.ICE_BRAZIER.get());
                out.accept(ModItems.HERB_PLANTER.get());
                out.accept(ModItems.GATHERING_ARRAY.get());
                out.accept(ModItems.CORE_LAMP.get());
                out.accept(ModItems.RETURN_STONE.get());
                out.accept(ModItems.WEAPON_RACK.get());
                out.accept(ModItems.TRAINING_DUMMY.get());
                out.accept(ModItems.STAR_GLOBE.get());
                out.accept(ModItems.BEAST_TRAP.get());
                out.accept(ModItems.ALCHEMY_SHELF.get());
                out.accept(ModItems.STONE_LANTERN.get());
                out.accept(ModItems.GUARDIAN_STATUE.get());
                out.accept(ModItems.SOUL_COMPASS.get());
                out.accept(ModItems.BEAST_TRACKER.get());
                out.accept(ModItems.APPRAISAL_MIRROR.get());
                out.accept(ModItems.MANA_ELIXIR.get());
                out.accept(ModItems.SPIRIT_WINE.get());
                out.accept(ModItems.IMMORTAL_PEACH.get());
                out.accept(ModItems.DRAGON_BLOOD.get());
                out.accept(ModItems.BODHI_BEADS.get());
                out.accept(ModItems.JADE_PENDANT.get());
                out.accept(ModItems.FOREST_SCROLL.get());
                out.accept(ModItems.BEAST_BAIT.get());
                out.accept(ModItems.TOMB_MAP.get());
                out.accept(ModItems.SEA_CONCH.get());
                out.accept(ModItems.PHOENIX_FEATHER.get());
                out.accept(ModItems.BEAST_NET.get());
                out.accept(ModItems.THUNDER_BOMB.get());
                out.accept(ModItems.CLEAR_SKY_TEA.get());
                out.accept(ModItems.SHADOW_POWDER.get());
                out.accept(ModItems.SECRET_MANUAL.get());
                out.accept(ModItems.JADE_FLUTE.get());
                out.accept(ModItems.SOUL_DART.get());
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
