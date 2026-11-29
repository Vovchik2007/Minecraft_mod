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
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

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
        com.soulcontinent.entity.Mutation m = e.getMutation();
        if (m == com.soulcontinent.entity.Mutation.NONE) return;
        float t = e.tickCount + partial;
        float h = e.getBbHeight();
        // Корона мутации: вращающийся круг иероглифов над зверем
        pose.pushPose();
        pose.translate(0, h + 0.25 + Mth.sin(t * 0.06f) * 0.06f, 0);
        pose.mulPose(Axis.YP.rotationDegrees(t * 2f));
        float rr = Math.max(0.45f, e.getBbWidth() * 0.45f);
        RingDraw.torus(pose, buf.getBuffer(RenderType.eyes(RingDraw.TUBE)), rr, 0.04f, m.color, 0.9f, t * 0.04f);
        RingDraw.glyphBand(pose, buf.getBuffer(RenderType.eyes(RingDraw.GLYPHS)), rr * 1.1f, 0.16f, m.color, 0.85f, t * 0.01f);
        pose.popPose();
        // Кольцо-печать под лапами
        pose.pushPose();
        pose.translate(0, 0.05, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-t * 1.2f));
        RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), Math.max(1f, e.getBbWidth() * 1.1f), m.color, 0.55f);
        pose.popPose();
        // Надпись мутации над именем
        if (this.entityRenderDispatcher.distanceToSqr(e) < 32 * 32) {
            Component label = Component.literal("✦ ").append(Component.translatable("mutation.soulcontinent.label")).append(": ")
                    .append(m.displayName()).append(" ✦");
            pose.pushPose();
            pose.translate(0, h + 0.85, 0);
            pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
            pose.scale(-0.03f, -0.03f, 0.03f);
            Font font = getFont();
            float x = -font.width(label) / 2f;
            Matrix4f mat = pose.last().pose();
            font.drawInBatch(label, x, 0, 0xFF000000 | m.color, false, mat, buf, Font.DisplayMode.NORMAL, 0x60000000, 0xF000F0);
            pose.popPose();
        }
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
            com.soulcontinent.entity.Mutation m = e.getMutation();
            float mr = 1, mg = 1, mb = 1;
            if (m != com.soulcontinent.entity.Mutation.NONE) {
                // глаза и руны мутанта горят цветом мутации
                mr = ((m.color >> 16) & 255) / 255f; mg = ((m.color >> 8) & 255) / 255f; mb = (m.color & 255) / 255f;
                pulse = 0.85f + 0.15f * (float) Math.sin(age * 0.3f);
            }
            getParentModel().renderToBuffer(pose, vc, 0xF000F0, OverlayTexture.NO_OVERLAY, pulse * mr, pulse * mg, pulse * mb, 1f);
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
            com.soulcontinent.entity.Mutation mu = e.getMutation();
            boolean mutant = mu != com.soulcontinent.entity.Mutation.NONE;
            if (beastAge < 10000 && !mutant) return;
            float t = age * (mutant ? 0.02f : 0.01f);
            VertexConsumer vc = buf.getBuffer(RenderType.energySwirl(AURA, t % 1f, (t * 0.7f) % 1f));
            int c = mutant ? mu.color : RingAge.glowColor(beastAge);
            float r = ((c >> 16) & 255) / 255f, g = ((c >> 8) & 255) / 255f, b = (c & 255) / 255f;
            float a = mutant ? 0.8f : beastAge >= 100000 ? 0.9f : 0.55f;
            pose.pushPose();
            pose.scale(1.06f, 1.04f, 1.06f);
            pose.translate(0, -0.03, 0);
            getParentModel().renderToBuffer(pose, vc, 0xF000F0, OverlayTexture.NO_OVERLAY, r * a, g * a, b * a, 1f);
            pose.popPose();
        }
    }
}
