package com.soulcontinent.registry;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

/** Материалы снаряжения: сталь духа и шкура зверя духа. */
public final class ModTiers {
    private ModTiers() {}

    public static final Tier SPIRIT_STEEL = new Tier() {
        @Override public int getUses() { return 1600; }
        @Override public float getSpeed() { return 8.5f; }
        @Override public float getAttackDamageBonus() { return 3.5f; }
        @Override public int getLevel() { return 3; }
        @Override public int getEnchantmentValue() { return 18; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(ModItems.SOUL_CRYSTAL.get()); }
    };

    public static final ArmorMaterial BEAST_HIDE = new ArmorMaterial() {
        private final int[] durability = {13, 15, 16, 11};
        private final int[] defense = {3, 6, 7, 3}; // boots, leggings, chest, helmet (по ordinal Type: HELMET, CHEST, LEGS, BOOTS)

        @Override public int getDurabilityForType(ArmorItem.Type type) {
            return switch (type) { case HELMET -> 11 * 28; case CHESTPLATE -> 16 * 28; case LEGGINGS -> 15 * 28; case BOOTS -> 13 * 28; };
        }
        @Override public int getDefenseForType(ArmorItem.Type type) {
            return switch (type) { case HELMET -> 3; case CHESTPLATE -> 7; case LEGGINGS -> 6; case BOOTS -> 3; };
        }
        @Override public int getEnchantmentValue() { return 15; }
        @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(ModItems.BEAST_HIDE.get()); }
        @Override public String getName() { return "soulcontinent:beast_hide"; }
        @Override public float getToughness() { return 1.5f; }
        @Override public float getKnockbackResistance() { return 0.05f; }
    };
}
