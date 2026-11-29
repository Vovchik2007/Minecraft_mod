package com.soulcontinent.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.soulcontinent.client.render.SoulPlayerLayer;
import com.soulcontinent.entity.BeastSpecies;
import com.soulcontinent.entity.SpiritBeastEntity;
import com.soulcontinent.registry.ModEntities;
import com.soulcontinent.soul.MartialSoul;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;
import java.util.Map;

/** Отрисовка проекций боевых душ (истинное тело, пробуждение): звериные — моделью зверя, орудийные — предметом. */
public final class SoulAvatars {
    private SoulAvatars() {}

    private static final Map<BeastSpecies, SpiritBeastEntity> DUMMIES = new EnumMap<>(BeastSpecies.class);

    public static SpiritBeastEntity dummy(BeastSpecies sp) {
        Minecraft mc = Minecraft.getInstance();
        return DUMMIES.computeIfAbsent(sp, s -> new SpiritBeastEntity(ModEntities.beast(s), mc.level, s));
    }

    public static void clear() {
        DUMMIES.clear();
    }

    /** Превращение мастера в зверя своей души (Истинное тело): модель зверя вместо модели игрока. */
    @SuppressWarnings("unchecked")
    public static void renderTransformed(net.minecraft.world.entity.player.Player p, ClientSoulCache.Visual v, PoseStack pose, MultiBufferSource buf, int light, float partial) {
        MartialSoul soul = v.soul;
        Minecraft mc = Minecraft.getInstance();
        SpiritBeastEntity d = dummy(soul.avatar);
        EntityRenderer<? super SpiritBeastEntity> renderer = mc.getEntityRenderDispatcher().getRenderer(d);
        if (!(renderer instanceof LivingEntityRenderer<?, ?> lr)) return;
        EntityModel<SpiritBeastEntity> model = (EntityModel<SpiritBeastEntity>) lr.getModel();
        float age = p.tickCount + partial;
        d.tickCount = p.tickCount;
        model.attackTime = p.getAttackAnim(partial);
        model.setupAnim(d, p.walkAnimation.position(partial), p.walkAnimation.speed(partial), age,
                0, net.minecraft.util.Mth.lerp(partial, p.xRotO, p.getXRot()));
        ResourceLocation tex = ((EntityRenderer<SpiritBeastEntity>) (Object) renderer).getTextureLocation(d);
        float bodyYaw = net.minecraft.util.Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot);
        float s = 1.4f + v.stage * 0.06f;
        int c = soul.color;
        float r = ((c >> 16) & 255) / 255f, g = ((c >> 8) & 255) / 255f, b = (c & 255) / 255f;
        pose.pushPose();
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180f - bodyYaw));
        pose.scale(-s, -s, s);
        pose.translate(0, -1.501, 0);
        model.renderToBuffer(pose, buf.getBuffer(RenderType.entityCutoutNoCull(tex)), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        model.renderToBuffer(pose, buf.getBuffer(RenderType.eyes(new ResourceLocation(tex.getNamespace(), tex.getPath().replace(".png", "_glow.png")))), 0xF000F0, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        // Энергетический покров души
        float tt = age * 0.01f;
        pose.scale(1.05f, 1.03f, 1.05f);
        model.renderToBuffer(pose, buf.getBuffer(RenderType.energySwirl(com.soulcontinent.SoulContinent.id("textures/entity/aura_swirl.png"), tt % 1f, (tt * 0.7f) % 1f)),
                0xF000F0, OverlayTexture.NO_OVERLAY, r * 0.6f, g * 0.6f, b * 0.6f, 1f);
        pose.popPose();
    }

    /** Рисует душу в текущей позе (центр — у ног модели), полупрозрачной и светящейся. */
    @SuppressWarnings("unchecked")
    public static void renderSoul(MartialSoul soul, PoseStack pose, MultiBufferSource buf, float scale, float age, float alpha) {
        int c = soul.color;
        float r = ((c >> 16) & 255) / 255f, g = ((c >> 8) & 255) / 255f, b = (c & 255) / 255f;
        if (soul.avatar != null) {
            Minecraft mc = Minecraft.getInstance();
            SpiritBeastEntity d = dummy(soul.avatar);
            EntityRenderer<? super SpiritBeastEntity> renderer = mc.getEntityRenderDispatcher().getRenderer(d);
            if (renderer instanceof LivingEntityRenderer<?, ?> lr) {
                EntityModel<SpiritBeastEntity> model = (EntityModel<SpiritBeastEntity>) lr.getModel();
                d.tickCount = (int) age;
                model.attackTime = 0;
                model.setupAnim(d, age * 0.3f, 0.4f, age, 0, 0);
                ResourceLocation tex = ((EntityRenderer<SpiritBeastEntity>) (Object) renderer).getTextureLocation(d);
                pose.pushPose();
                pose.scale(-scale, -scale, scale);
                pose.translate(0, -1.501, 0);
                model.renderToBuffer(pose, buf.getBuffer(RenderType.entityTranslucentEmissive(tex)), 0xF000F0, OverlayTexture.NO_OVERLAY, r * 0.9f + 0.1f, g * 0.9f + 0.1f, b * 0.9f + 0.1f, 0.55f * alpha);
                model.renderToBuffer(pose, buf.getBuffer(RenderType.eyes(tex)), 0xF000F0, OverlayTexture.NO_OVERLAY, r * 0.4f * alpha, g * 0.4f * alpha, b * 0.4f * alpha, 1f);
                pose.popPose();
            }
        } else {
            Item tool = SoulPlayerLayer.toolItem(soul);
            if (tool != null) {
                pose.pushPose();
                pose.scale(scale * 2.2f, scale * 2.2f, scale * 2.2f);
                pose.translate(0, 0.4, 0);
                Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(tool), ItemDisplayContext.FIXED, 0xF000F0,
                        OverlayTexture.NO_OVERLAY, pose, buf, Minecraft.getInstance().level, 0);
                pose.popPose();
            }
        }
    }
}
