package com.soulcontinent.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.soulcontinent.SoulContinent;
import com.soulcontinent.entity.SpiritBeastEntity;
import com.soulcontinent.soul.RingAge;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Рендер зверя духа: масштаб по возрасту, светящиеся глаза/руны, и у 10000+ лет — вихрь ауры
 * цвета их будущего кольца (чёрно-фиолетовый / кроваво-красный).
 */
public class SpiritBeastRenderer extends MobRenderer<SpiritBeastEntity, EntityModel<SpiritBeastEntity>> {
    private static final ResourceLocation AURA = SoulContinent.id("textures/entity/aura_swirl.png");
    private final ResourceLocation texture;
    private final ResourceLocation glow;
    private final float baseShadow;

    public SpiritBeastRenderer(EntityRendererProvider.Context ctx, EntityModel<SpiritBeastEntity> model, String id, float shadow) {
        super(ctx, model, shadow);
        this.baseShadow = shadow;
        this.texture = SoulContinent.id("textures/entity/" + id + ".png");
        this.glow = SoulContinent.id("textures/entity/" + id + "_glow.png");
        this.addLayer(new GlowLayer(this));
        this.addLayer(new AuraLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(SpiritBeastEntity e) {
        return texture;
    }

    @Override
    protected void scale(SpiritBeastEntity e, PoseStack pose, float partial) {
        float s = e.getScale();
        pose.scale(s, s, s);
        this.shadowRadius = baseShadow * s;
    }

    @Override
    public void render(SpiritBeastEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
        super.render(e, yaw, partial, pose, buf, light);
    }

    @Override
    protected boolean shouldShowName(SpiritBeastEntity e) {
        return super.shouldShowName(e) && this.entityRenderDispatcher.distanceToSqr(e) < 24 * 24;
    }

    class GlowLayer extends RenderLayer<SpiritBeastEntity, EntityModel<SpiritBeastEntity>> {
        GlowLayer(RenderLayerParent<SpiritBeastEntity, EntityModel<SpiritBeastEntity>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buf, int light, SpiritBeastEntity e, float limbSwing, float limbAmount,
                           float partial, float age, float headYaw, float headPitch) {
            VertexConsumer vc = buf.getBuffer(RenderType.eyes(glow));
            float pulse = 0.75f + 0.25f * (float) Math.sin(age * 0.15f);
            getParentModel().renderToBuffer(pose, vc, 0xF000F0, OverlayTexture.NO_OVERLAY, pulse, pulse, pulse, 1f);
        }
    }

    class AuraLayer extends RenderLayer<SpiritBeastEntity, EntityModel<SpiritBeastEntity>> {
        AuraLayer(RenderLayerParent<SpiritBeastEntity, EntityModel<SpiritBeastEntity>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buf, int light, SpiritBeastEntity e, float limbSwing, float limbAmount,
                           float partial, float age, float headYaw, float headPitch) {
            int beastAge = e.getBeastAge();
            if (beastAge < 10000) return;
            float t = age * 0.01f;
            VertexConsumer vc = buf.getBuffer(RenderType.energySwirl(AURA, t % 1f, (t * 0.7f) % 1f));
            int c = RingAge.glowColor(beastAge);
            float r = ((c >> 16) & 255) / 255f, g = ((c >> 8) & 255) / 255f, b = (c & 255) / 255f;
            float a = beastAge >= 100000 ? 0.9f : 0.55f;
            pose.pushPose();
            pose.scale(1.06f, 1.04f, 1.06f);
            pose.translate(0, -0.03, 0);
            getParentModel().renderToBuffer(pose, vc, 0xF000F0, OverlayTexture.NO_OVERLAY, r * a, g * a, b * a, 1f);
            pose.popPose();
        }
    }
}
