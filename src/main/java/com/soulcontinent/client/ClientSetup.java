package com.soulcontinent.client;

import com.soulcontinent.SoulContinent;
import com.soulcontinent.client.particle.SoulFlareParticle;
import com.soulcontinent.client.render.*;
import com.soulcontinent.entity.BeastSpecies;
import com.soulcontinent.registry.ModEntities;
import com.soulcontinent.registry.ModParticles;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SoulContinent.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    public static final java.util.Map<BeastSpecies, ModelLayerLocation> BEAST_LAYERS = new java.util.EnumMap<>(BeastSpecies.class);
    static {
        for (BeastSpecies sp : BeastSpecies.values()) BEAST_LAYERS.put(sp, layer(sp.id));
    }
    public static final ModelLayerLocation BONES = layer("soul_bones");
    public static final ModelLayerLocation ACCESSORY = layer("soul_accessory");

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(SoulContinent.id(name), "main");
    }

    @SubscribeEvent
    public static void clientSetup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e) {
        e.enqueueWork(ClientPoses::init);
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        for (BeastSpecies sp : BeastSpecies.values()) e.registerLayerDefinition(BEAST_LAYERS.get(sp), () -> BeastLayers.create(sp.id));
        e.registerLayerDefinition(BONES, SoulBoneModel::create);
        e.registerLayerDefinition(ACCESSORY, SoulAccessoryModel::create);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        for (BeastSpecies sp : BeastSpecies.values()) {
            e.registerEntityRenderer(ModEntities.beast(sp), c -> new SpiritBeastRenderer(c, modelFor(sp, c.bakeLayer(BEAST_LAYERS.get(sp))), sp.id, sp.width * 0.6f));
        }
        e.registerEntityRenderer(ModEntities.NEEDLE.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        e.registerBlockEntityRenderer(com.soulcontinent.registry.ModBlockEntities.CAULDRON.get(), CauldronRenderer::new);
        e.registerEntityRenderer(ModEntities.SOUL_RING.get(), SoulRingRenderer::new);
        e.registerEntityRenderer(ModEntities.TRADER.get(), net.minecraft.client.renderer.entity.WanderingTraderRenderer::new);
        e.registerEntityRenderer(ModEntities.SOUL_BOLT.get(), SoulBoltRenderer::new);
        e.registerEntityRenderer(ModEntities.SHOCKWAVE.get(), ShockwaveRenderer::new);
    }

    private static net.minecraft.client.model.EntityModel<com.soulcontinent.entity.SpiritBeastEntity> modelFor(BeastSpecies sp, net.minecraft.client.model.geom.ModelPart root) {
        return switch (sp.body) {
            case QUAD -> new QuadBeastModel(root, sp);
            case BIPED -> new BipedBeastModel(root);
            case SERPENT -> new SerpentBeastModel(root);
            case CENTIPEDE -> new CentipedeModel(root);
            case SPIDER -> new SpiderBeastModel(root);
            case SCORPION -> new ScorpionModel(root);
            case BIRD -> new BirdModel(root);
            case FISH -> new AquaticModel(root, false);
            case WHALE -> new AquaticModel(root, true);
            case SQUID -> new SquidBeastModel(root);
            case CRAB -> new CrabModel(root);
        };
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers e) {
        for (String skin : e.getSkins()) {
            PlayerRenderer r = e.getSkin(skin);
            if (r != null) {
                r.addLayer(new SoulPlayerLayer(r, e.getEntityModels().bakeLayer(ACCESSORY)));
                r.addLayer(new SoulBoneLayer(r, e.getEntityModels().bakeLayer(BONES)));
            }
        }
    }

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) {
        e.register(KeyBindings.RELEASE);
        e.register(KeyBindings.CAST);
        e.register(KeyBindings.NEXT);
        e.register(KeyBindings.PREV);
        e.register(KeyBindings.MEDITATE);
        e.register(KeyBindings.BONE);
        e.register(KeyBindings.NEXT_BONE);
        e.register(KeyBindings.SCREEN);
        e.register(KeyBindings.MAP);
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent e) {
        e.registerAboveAll("soul_hud", new SoulHud());
    }

    @SubscribeEvent
    public static void particles(RegisterParticleProvidersEvent e) {
        e.registerSpriteSet(ModParticles.SOUL_FLARE.get(), SoulFlareParticle.Provider::new);
        e.registerSpriteSet(ModParticles.SOUL_RUNE.get(), SoulFlareParticle.Provider::new);
    }
}
