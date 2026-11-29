package com.soulcontinent.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.soulcontinent.block.entity.AlchemyCauldronBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Котёл: поверхность воды/зелья и ингредиенты, медленно кружащиеся над ней. */
public class CauldronRenderer implements BlockEntityRenderer<AlchemyCauldronBlockEntity> {
    private static final ResourceLocation WATER = new ResourceLocation("minecraft", "textures/block/water_still.png");

    public CauldronRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public void render(AlchemyCauldronBlockEntity be, float partial, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
        if (!be.water) return;
        float t = (be.getLevel() == null ? 0 : be.getLevel().getGameTime()) + partial;
        boolean brewing = be.brewTicks > 0;
        int col = brewing ? be.brewColor() : 0x3F76E4;
        float r = ((col >> 16) & 255) / 255f, g = ((col >> 8) & 255) / 255f, b = (col & 255) / 255f;
        float y = 11.5f / 16f + (brewing ? Mth.sin(t * 0.5f) * 0.01f : 0);
        // Поверхность
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(WATER));
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        float a0 = 2.5f / 16f, a1 = 13.5f / 16f;
        float frame = ((int) (t / 2) % 32) / 32f;
        int li = brewing ? 0xF000F0 : light;
        vc.vertex(m, a0, y, a0).color(r, g, b, 0.85f).uv(0, frame).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(li).normal(n, 0, 1, 0).endVertex();
        vc.vertex(m, a0, y, a1).color(r, g, b, 0.85f).uv(0, frame + 1 / 32f).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(li).normal(n, 0, 1, 0).endVertex();
        vc.vertex(m, a1, y, a1).color(r, g, b, 0.85f).uv(1, frame + 1 / 32f).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(li).normal(n, 0, 1, 0).endVertex();
        vc.vertex(m, a1, y, a0).color(r, g, b, 0.85f).uv(1, frame).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(li).normal(n, 0, 1, 0).endVertex();
        if (brewing) {
            // Свечение зелья и вращающийся круг иероглифов над котлом
            pose.pushPose();
            pose.translate(0.5, y + 0.02, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(t * 3));
            RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), 0.45f, col, 0.8f);
            pose.translate(0, 0.5 + Mth.sin(t * 0.1f) * 0.05, 0);
            RingDraw.glyphBand(pose, buf.getBuffer(RenderType.eyes(RingDraw.GLYPHS)), 0.55f, 0.18f, col, 0.9f, t * 0.01f);
            pose.popPose();
        }
        // Ингредиенты
        int n_ = be.ingredients.size();
        for (int i = 0; i < n_; i++) {
            ItemStack s = be.ingredients.get(i);
            double ang = Math.PI * 2 * i / Math.max(1, n_) + t * (brewing ? 0.08 : 0.02);
            pose.pushPose();
            pose.translate(0.5 + Math.cos(ang) * 0.25, y + 0.08 + Mth.sin(t * 0.1f + i) * 0.03 + (brewing ? 0.15 : 0), 0.5 + Math.sin(ang) * 0.25);
            pose.mulPose(Axis.YP.rotationDegrees(t * 2 + i * 60));
            pose.scale(0.35f, 0.35f, 0.35f);
            Minecraft.getInstance().getItemRenderer().renderStatic(s, ItemDisplayContext.FIXED, brewing ? 0xF000F0 : light, OverlayTexture.NO_OVERLAY, pose, buf, be.getLevel(), i);
            pose.popPose();
        }
    }
}
