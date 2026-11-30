package com.soulcontinent.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.soulcontinent.SoulContinent;
import com.soulcontinent.client.ClientSoulCache;
import com.soulcontinent.registry.ModItems;
import com.soulcontinent.soul.MartialSoul;
import com.soulcontinent.soul.SoulKind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Слой игрока при выпущенной боевой душе: звериные черты (уши, хвост, рога), венок у растений,
 * проекция орудийной души в руке (молот, клинок) или парящая над плечом (зеркало, лилия).
 */
public class SoulPlayerLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEX = SoulContinent.id("textures/entity/soul_accessory.png");
    private final SoulAccessoryModel acc;

    public SoulPlayerLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, ModelPart accRoot) {
        super(parent);
        this.acc = new SoulAccessoryModel(accRoot);
    }

    public static Item toolItem(MartialSoul s) {
        if (s.tool == null) return null;
        return net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(com.soulcontinent.SoulContinent.id(s.tool));
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer player, float limbSwing, float limbAmount,
                       float partial, float age, float headYaw, float headPitch) {
        ClientSoulCache.Visual v = ClientSoulCache.get(player.getId());
        if (v == null || !v.released || player.isInvisible()) return;
        MartialSoul soul = v.soul;
        int c = soul.color;
        float r = ((c >> 16) & 255) / 255f, g = ((c >> 8) & 255) / 255f, b = (c & 255) / 255f;
        long now = player.level().getGameTime();
        float appear = Mth.clamp((now - v.releasedAt + partial) / 10f, 0f, 1f);
        PlayerModel<AbstractClientPlayer> m = getParentModel();
        VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucent(TEX));
        VertexConsumer glow = buf.getBuffer(RenderType.eyes(TEX));

        // Аура формы: с 4-й формы (40 ур.) тело окутывает вихрь энергии души
        if (v.stage >= 4) {
            float tt = age * 0.01f;
            float k = 0.25f + v.stage * 0.05f;
            pose.pushPose();
            pose.scale(1.04f, 1.02f, 1.04f);
            m.renderToBuffer(pose, buf.getBuffer(RenderType.energySwirl(SoulContinent.id("textures/entity/aura_swirl.png"), tt % 1f, (tt * 0.7f) % 1f)),
                    0xF000F0, OverlayTexture.NO_OVERLAY, r * k * appear, g * k * appear, b * k * appear, 1f);
            pose.popPose();
        }
        float formScale = 1f + v.stage * 0.07f;
        if (soul.kind == SoulKind.BEAST) {
            com.soulcontinent.entity.BeastSpecies sp = soul.avatar;
            pose.pushPose();
            m.head.translateAndRotate(pose);
            float sc = appear * formScale;
            pose.scale(sc, sc, sc);
            ModelPart ears = switch (sp == null ? com.soulcontinent.entity.BeastSpecies.MOON_WOLF : sp) {
                case FLAME_TIGER, THUNDER_BEAR, BLAZE_LION, SHADOW_LEOPARD, MOUNTAIN_APE, STONE_TURTLE, WHITE_TIGER, ICE_BEAR, TERROR_BEAR, TITAN_APE -> acc.earsRound;
                case JADE_SERPENT, ROCK_BULL, CRYSTAL_RHINO, MIST_DEER, IRON_BOAR, ABYSS_CENTIPEDE, AZURE_DRAGON, GOLDEN_DRAGON, BONE_DRAGON,
                     SILVER_DRAGON, CRYSTAL_UNICORN, SKY_PYTHON, MANDALA_SERPENT, GOLDEN_CENTIPEDE, LAVA_LIZARD -> acc.horns;
                case FLAME_CRANE, STORM_EAGLE, FROST_OWL, GHOST_SPIDER, BLOOD_SCORPION, FIRE_PHOENIX, ICE_PHOENIX, DARK_PHOENIX, WIND_HAWK,
                     FACE_SPIDER, ICE_SCORPION, DEEP_WHALE, BLOOD_SHARK, KRAKEN, ABYSS_RAY, LANTERN_JELLY, SEA_CRAB, SPIRIT_SEAHORSE, GOLDEN_KOI -> acc.crest;
                default -> acc.earsPointy;
            };
            ears.xRot = Mth.sin(age * 0.1f) * 0.04f;
            ears.render(pose, vc, light, OverlayTexture.NO_OVERLAY, r, g, b, 1f);
            ears.render(pose, glow, 0xF000F0, OverlayTexture.NO_OVERLAY, r * 0.25f * v.stage / 10f, g * 0.25f * v.stage / 10f, b * 0.25f * v.stage / 10f, 1f);
            if (v.stage >= 5 && ears != acc.crest) acc.crest.render(pose, glow, 0xF000F0, OverlayTexture.NO_OVERLAY, r * 0.6f, g * 0.6f, b * 0.6f, 1f);
            pose.popPose();

            pose.pushPose();
            m.body.translateAndRotate(pose);
            pose.scale(sc, sc, sc);
            ModelPart t = soul == MartialSoul.JADE_SERPENT || soul == MartialSoul.FLAME_TIGER || soul == MartialSoul.SHADOW_LEOPARD
                    || soul == MartialSoul.SPIRIT_FOX || soul == MartialSoul.ABYSS_CENTIPEDE ? acc.tailLong : acc.tail;
            t.yRot = Mth.sin(age * 0.15f) * 0.35f + Mth.cos(limbSwing * 0.6f) * 0.3f * limbAmount;
            t.xRot = (t == acc.tail ? -0.7f : -0.3f) + Mth.sin(age * 0.08f) * 0.08f + limbAmount * 0.4f;
            t.render(pose, vc, light, OverlayTexture.NO_OVERLAY, r, g, b, 1f);
            // Духовная лиса: число хвостов растёт с формой души (до 9)
            if (soul == MartialSoul.SPIRIT_FOX) {
                int tails = Math.min(9, 1 + v.stage);
                for (int i = 1; i < tails; i++) {
                    pose.pushPose();
                    pose.mulPose(com.mojang.math.Axis.YP.rotation((float) ((i % 2 == 0 ? 1 : -1) * 0.25 * ((i + 1) / 2))));
                    t.render(pose, vc, light, OverlayTexture.NO_OVERLAY, r, g, b, 1f);
                    pose.popPose();
                }
            }
            if (v.stage >= 6) t.render(pose, glow, 0xF000F0, OverlayTexture.NO_OVERLAY, r * 0.5f, g * 0.5f, b * 0.5f, 1f);
            pose.popPose();
            // Когти на руках с 2-й формы
            if (v.stage >= 2) {
                for (int side = 0; side < 2; side++) {
                    pose.pushPose();
                    (side == 0 ? m.rightArm : m.leftArm).translateAndRotate(pose);
                    pose.translate(side == 0 ? -1.0 / 16 : 1.0 / 16, 11.0 / 16, -2.2 / 16);
                    pose.scale(0.5f, 0.45f, 0.5f);
                    acc.horns.render(pose, glow, 0xF000F0, OverlayTexture.NO_OVERLAY, r, g, b, 1f);
                    pose.popPose();
                }
            }
        } else if (soul.kind == SoulKind.PLANT) {
            pose.pushPose();
            m.head.translateAndRotate(pose);
            pose.mulPose(Axis.YP.rotation(age * 0.01f));
            pose.scale(appear * formScale, appear * formScale, appear * formScale);
            acc.crown.render(pose, glow, 0xF000F0, OverlayTexture.NO_OVERLAY, r * 0.8f, g * 0.8f, b * 0.8f, 1f);
            pose.popPose();
        }

        Item tool = toolItem(soul);
        if (tool == null || appear < 0.3f) return;
        ItemStack stack = new ItemStack(tool);
        var itemRenderer = Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer();
        boolean floating = soul.floating;
        if (floating) {
            // Парит над правым плечом и медленно вращается
            pose.pushPose();
            m.body.translateAndRotate(pose);
            pose.translate(-0.55, -0.35 + Mth.sin(age * 0.08f) * 0.06, 0.1);
            pose.mulPose(Axis.YP.rotationDegrees(age * 2f));
            pose.mulPose(Axis.ZP.rotationDegrees(180));
            pose.scale(0.7f, 0.7f, 0.7f);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, 0xF000F0, OverlayTexture.NO_OVERLAY, pose, buf, player.level(), player.getId());
            pose.popPose();
        } else if (player.getMainHandItem().isEmpty()) {
            pose.pushPose();
            m.translateToHand(HumanoidArm.RIGHT, pose);
            pose.mulPose(Axis.XP.rotationDegrees(-90f));
            pose.mulPose(Axis.YP.rotationDegrees(180f));
            pose.translate(1f / 16f, 0.125f, -0.625f);
            float ws = (soul == MartialSoul.CRUSH_HAMMER ? 1.4f : 1f) * (1f + v.stage * 0.04f);
            pose.scale(ws, ws, ws);
            itemRenderer.renderItem(player, stack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, pose, buf, light);
            pose.popPose();
        }
    }
}
