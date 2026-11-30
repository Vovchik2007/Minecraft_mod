package com.soulcontinent.soul;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.entity.SpiritBeastEntity;
import com.soulcontinent.registry.ModEntities;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SoulContinent.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModBusEvents {

    @SubscribeEvent
    public static void caps(RegisterCapabilitiesEvent event) {
        event.register(SoulData.class);
    }

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        for (var b : ModEntities.BEASTS.values()) event.put(b.get(), SpiritBeastEntity.createAttributes().build());
        event.put(ModEntities.TRADER.get(), net.minecraft.world.entity.Mob.createMobAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.5).build());
    }

    @SubscribeEvent
    public static void spawns(SpawnPlacementRegisterEvent event) {
        for (var b : ModEntities.BEASTS.values()) {
            event.register(b.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    SpiritBeastEntity::checkBeastSpawn, SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
    }
}
