package com.soulcontinent.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.soulcontinent.entity.SoulTraderEntity;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Торговцы городов выглядят как обычные жители с одеждой своей профессии. */
public class SoulTraderRenderer extends MobRenderer<SoulTraderEntity, VillagerModel<SoulTraderEntity>> {
    private static final ResourceLocation BASE = new ResourceLocation("textures/entity/villager/villager.png");
    private static final ResourceLocation[] TYPE = {
            new ResourceLocation("textures/entity/villager/type/plains.png"), new ResourceLocation("textures/entity/villager/type/taiga.png"),
            new ResourceLocation("textures/entity/villager/type/savanna.png"), new ResourceLocation("textures/entity/villager/type/plains.png"),
            new ResourceLocation("textures/entity/villager/type/jungle.png"), new ResourceLocation("textures/entity/villager/type/desert.png")};
    private static final ResourceLocation[] PROF = {
            new ResourceLocation("textures/entity/villager/profession/cleric.png"), new ResourceLocation("textures/entity/villager/profession/butcher.png"),
            new ResourceLocation("textures/entity/villager/profession/weaponsmith.png"), new ResourceLocation("textures/entity/villager/profession/librarian.png"),
            new ResourceLocation("textures/entity/villager/profession/farmer.png"), new ResourceLocation("textures/entity/villager/profession/cartographer.png")};

    public SoulTraderRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new VillagerModel<>(ctx.bakeLayer(ModelLayers.VILLAGER)), 0.5f);
        addLayer(new CustomHeadLayer<>(this, ctx.getModelSet(), ctx.getItemInHandRenderer()));
        addLayer(new Clothes(this));
    }

    @Override
    public ResourceLocation getTextureLocation(SoulTraderEntity e) {
        return BASE;
    }

    @Override
    protected void scale(SoulTraderEntity e, PoseStack pose, float partial) {
        pose.scale(0.9375f, 0.9375f, 0.9375f);
    }

    static class Clothes extends RenderLayer<SoulTraderEntity, VillagerModel<SoulTraderEntity>> {
        Clothes(RenderLayerParent<SoulTraderEntity, VillagerModel<SoulTraderEntity>> p) {
            super(p);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buf, int light, SoulTraderEntity e, float ls, float la, float pt, float age, float hy, float hp) {
            if (e.isInvisible()) return;
            int t = Math.floorMod(e.getTraderType(), PROF.length);
            getParentModel().renderToBuffer(pose, buf.getBuffer(RenderType.entityCutoutNoCull(TYPE[t])), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
            getParentModel().renderToBuffer(pose, buf.getBuffer(RenderType.entityCutoutNoCull(PROF[t])), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }
}
