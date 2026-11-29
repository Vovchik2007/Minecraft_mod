package com.soulcontinent.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.soulcontinent.entity.SoulBoltEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Светящаяся сфера энергии души: белое ядро + цветной ореол, пульсирует. */
public class SoulBoltRenderer extends EntityRenderer<SoulBoltEntity> {
    public SoulBoltRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(SoulBoltEntity e, float yaw, float partial, PoseStack pose, MultiBufferSource buf, int light) {
        float t = e.tickCount + partial;
        float size = e.getSize() * (1f + 0.12f * Mth.sin(t * 0.6f));
        pose.pushPose();
        pose.translate(0, e.getBbHeight() / 2, 0);
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        pose.mulPose(Axis.ZP.rotationDegrees(t * 12f));
        RingDraw.billboard(pose, buf.getBuffer(RenderType.eyes(RingDraw.ORB)), size * 1.6f, e.getColor(), 0.9f);
        RingDraw.billboard(pose, buf.getBuffer(RenderType.entityTranslucentEmissive(RingDraw.ORB)), size * 0.7f, 0xFFFFFF, 1f);
        pose.popPose();
        if (e.getKind() == SoulBoltEntity.METEOR) {
            pose.pushPose();
            pose.translate(0, e.getBbHeight() / 2, 0);
            RingDraw.soulRing(pose, buf, size * 1.4f, 0.3f, e.getColor(), e.getColor(), 0.8f, t * 0.1f);
            pose.popPose();
        }
        super.render(e, yaw, partial, pose, buf, light);
    }

    @Override
    public ResourceLocation getTextureLocation(SoulBoltEntity e) {
        return RingDraw.ORB;
    }
}
