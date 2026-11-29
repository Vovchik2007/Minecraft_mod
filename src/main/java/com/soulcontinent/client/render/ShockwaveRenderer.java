package com.soulcontinent.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.soulcontinent.entity.ShockwaveEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Ударная волна — расходящееся кольцо; домен — вращающийся круг рун и полупрозрачная стена. */
public class ShockwaveRenderer extends EntityRenderer<ShockwaveEntity> {
    public ShockwaveRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0;
    }

    @Override
    public void render(ShockwaveEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
        float t = e.tickCount + partial;
        float r = e.currentRadius(partial);
        int col = e.getColor();
        pose.pushPose();
        pose.translate(0, 0.08, 0);
        switch (e.getMode()) {
            case ShockwaveEntity.WAVE -> {
                float p = Mth.clamp(t / e.getDuration(), 0, 1);
                float a = (1 - p) * 0.9f;
                RingDraw.annulus(pose, buf.getBuffer(RenderType.eyes(RingDraw.RING_GLOW)), r, 1.6f * (1 - p * 0.5f), col, a, t * 0.05f, 0);
                RingDraw.annulus(pose, buf.getBuffer(RenderType.entityTranslucentEmissive(RingDraw.RING)), r, 0.4f, 0xFFFFFF, a * 0.8f, 0, 0.02f);
            }
            case ShockwaveEntity.GRAVITY -> {
                float a = Mth.clamp(t / 10f, 0, 1) * Mth.clamp((e.getDuration() - t) / 10f, 0, 1);
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(t * 4f));
                RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), r, col, a);
                pose.popPose();
                for (int i = 0; i < 4; i++) {
                    float rr = r * (1 - ((t * 0.03f + i * 0.25f) % 1f));
                    pose.pushPose();
                    pose.translate(0, 1.5, 0);
                    pose.mulPose(Axis.XP.rotationDegrees(70 + i * 10));
                    pose.mulPose(Axis.YP.rotationDegrees(t * 6 + i * 45));
                    RingDraw.torus(pose, buf.getBuffer(RenderType.eyes(RingDraw.TUBE)), rr, 0.08f, col, a * (rr / r), t * 0.1f);
                    pose.popPose();
                }
            }
            case ShockwaveEntity.DOMAIN -> {
                float fadeIn = Mth.clamp(t / 10f, 0, 1);
                float fadeOut = Mth.clamp((e.getDuration() - t) / 20f, 0, 1);
                float a = fadeIn * fadeOut;
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(t * 0.6f));
                RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), r, col, 0.85f * a);
                pose.popPose();
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(-t * 1.1f));
                RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), r * 0.55f, col, 0.6f * a);
                pose.popPose();
                RingDraw.cylinder(pose, buf.getBuffer(RenderType.eyes(RingDraw.WALL)), r, 3.5f + Mth.sin(t * 0.1f) * 0.3f, col, 0.5f * a, t * 0.01f);
                RingDraw.annulus(pose, buf.getBuffer(RenderType.eyes(RingDraw.RING_GLOW)), r, 0.5f, col, a, t * 0.02f, 0.02f);
            }
            case ShockwaveEntity.POISON_FIELD -> {
                float fadeOut = Mth.clamp((e.getDuration() - t) / 20f, 0, 1);
                pose.mulPose(Axis.YP.rotationDegrees(t * 0.4f));
                RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), r, col, 0.5f * fadeOut);
            }
            default -> {}
        }
        pose.popPose();
        super.render(e, yaw, partial, pose, buf, light);
    }

    @Override
    public ResourceLocation getTextureLocation(ShockwaveEntity e) {
        return RingDraw.CIRCLE;
    }
}
