package com.soulcontinent;

import com.mojang.logging.LogUtils;
import com.soulcontinent.network.ModNetwork;
import com.soulcontinent.registry.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(SoulContinent.MODID)
public class SoulContinent {
    public static final String MODID = "soulcontinent";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SoulContinent() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModBlockEntities.BLOCK_ENTITIES.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModParticles.PARTICLES.register(bus);
        ModCreativeTabs.TABS.register(bus);
        ModWorldgen.BIOME_SOURCES.register(bus);
        ModWorldgen.DENSITY_FUNCTIONS.register(bus);
        ModWorldgen.FEATURES.register(bus);
        bus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MODID, path);
    }
}
