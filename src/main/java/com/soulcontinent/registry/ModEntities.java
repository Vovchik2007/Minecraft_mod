package com.soulcontinent.registry;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SoulContinent.MODID);

    /** Все звери духа: по одному типу сущности на вид. */
    public static final Map<BeastSpecies, RegistryObject<EntityType<SpiritBeastEntity>>> BEASTS = new EnumMap<>(BeastSpecies.class);

    static {
        for (BeastSpecies sp : BeastSpecies.values()) {
            BEASTS.put(sp, ENTITIES.register(sp.id, () -> EntityType.Builder.<SpiritBeastEntity>of(
                            (type, level) -> new SpiritBeastEntity(type, level, sp), MobCategory.MONSTER)
                    .sized(sp.width, sp.height).clientTrackingRange(10)
                    .build(SoulContinent.MODID + ":" + sp.id)));
        }
    }

    public static EntityType<SpiritBeastEntity> beast(BeastSpecies sp) {
        return BEASTS.get(sp).get();
    }

    public static final RegistryObject<EntityType<com.soulcontinent.entity.SoulTraderEntity>> TRADER = ENTITIES.register("soul_trader",
            () -> EntityType.Builder.<com.soulcontinent.entity.SoulTraderEntity>of(com.soulcontinent.entity.SoulTraderEntity::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.95f).clientTrackingRange(10).build(SoulContinent.MODID + ":soul_trader"));

    public static final RegistryObject<EntityType<SoulRingEntity>> SOUL_RING = ENTITIES.register("soul_ring",
            () -> EntityType.Builder.<SoulRingEntity>of(SoulRingEntity::new, MobCategory.MISC)
                    .sized(1.6f, 0.6f).clientTrackingRange(10).updateInterval(2).fireImmune()
                    .build(SoulContinent.MODID + ":soul_ring"));

    public static final RegistryObject<EntityType<SoulBoltEntity>> SOUL_BOLT = ENTITIES.register("soul_bolt",
            () -> EntityType.Builder.<SoulBoltEntity>of(SoulBoltEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f).clientTrackingRange(8).updateInterval(1).fireImmune()
                    .build(SoulContinent.MODID + ":soul_bolt"));

    public static final RegistryObject<EntityType<ShockwaveEntity>> SHOCKWAVE = ENTITIES.register("shockwave",
            () -> EntityType.Builder.<ShockwaveEntity>of(ShockwaveEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f).clientTrackingRange(8).updateInterval(1).fireImmune()
                    .build(SoulContinent.MODID + ":shockwave"));

    public static final RegistryObject<EntityType<ThrownNeedleEntity>> NEEDLE = ENTITIES.register("thrown_needle",
            () -> EntityType.Builder.<ThrownNeedleEntity>of(ThrownNeedleEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(6).updateInterval(1)
                    .build(SoulContinent.MODID + ":thrown_needle"));
}
