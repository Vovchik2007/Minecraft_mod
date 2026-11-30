package com.soulcontinent.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.soulcontinent.SoulContinent;
import com.soulcontinent.client.fx.ClientFx;
import com.soulcontinent.client.render.RingDraw;
import com.soulcontinent.client.render.SoulPlayerLayer;
import com.soulcontinent.network.KeyActionPacket;
import com.soulcontinent.network.ModNetwork;
import com.soulcontinent.soul.MartialSoul;
import com.soulcontinent.soul.RingAge;
import com.soulcontinent.soul.SoulBoneType;
import com.soulcontinent.soul.SoulCapability;
import com.soulcontinent.soul.SoulData;
import com.soulcontinent.soul.SoulManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SoulContinent.MODID, value = Dist.CLIENT)
public class ClientEvents {
    private static boolean jumpWasDown;

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        // Двойной прыжок (кость левой ноги)
        boolean jump = mc.options.keyJump.isDown();
        if (jump && !jumpWasDown && !mc.player.onGround() && !mc.player.getAbilities().flying && !mc.player.isInWater()) {
            SoulData d = SoulCapability.get(mc.player);
            if (d.bones.containsKey(SoulBoneType.LEFT_LEG)) send(SoulManager.Action.DOUBLE_JUMP);
        }
        jumpWasDown = jump;
        if (mc.screen != null) return;
        while (KeyBindings.RELEASE.consumeClick()) send(SoulManager.Action.RELEASE);
        while (KeyBindings.CAST.consumeClick()) send(SoulManager.Action.CAST);
        while (KeyBindings.NEXT.consumeClick()) send(SoulManager.Action.NEXT);
        while (KeyBindings.PREV.consumeClick()) send(SoulManager.Action.PREV);
        while (KeyBindings.MEDITATE.consumeClick()) send(SoulManager.Action.MEDITATE);
        while (KeyBindings.BONE.consumeClick()) send(SoulManager.Action.BONE_SKILL);
        while (KeyBindings.NEXT_BONE.consumeClick()) send(SoulManager.Action.NEXT_BONE);
        while (KeyBindings.SCREEN.consumeClick()) mc.setScreen(new SoulScreen());
        while (KeyBindings.MAP.consumeClick()) mc.setScreen(new ContinentMapScreen());
    }

    private static void send(SoulManager.Action a) {
        ModNetwork.CHANNEL.sendToServer(new KeyActionPacket(a));
    }

    /** Alt + колесо мыши — выбор кольца, пока душа выпущена. */
    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        long w = mc.getWindow().getWindow();
        if (!com.mojang.blaze3d.platform.InputConstants.isKeyDown(w, org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_ALT)) return;
        SoulData d = SoulCapability.get(mc.player);
        if (!d.released || d.rings.isEmpty()) return;
        send(event.getScrollDelta() > 0 ? SoulManager.Action.PREV : SoulManager.Action.NEXT);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientSoulCache.clear();
        SoulAvatars.clear();
        ClientFx.clear();
    }

    // ------------------------------------------------------------------ позы игрока

    @SubscribeEvent
    public static void preRenderPlayer(RenderPlayerEvent.Pre event) {
        Player p = event.getEntity();
        ClientSoulCache.Visual v = ClientSoulCache.get(p.getId());
        if (v == null) return;
        PlayerModel<AbstractClientPlayer> model = event.getRenderer().getModel();
        long now = p.level().getGameTime();
        // Истинное тело звериной души: мастер превращается в своего зверя
        if (v.trueBody && v.soul.avatar != null) {
            event.setCanceled(true);
            SoulAvatars.renderTransformed(p, v, event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), event.getPartialTick());
            return;
        }
        if (v.meditating || v.absorbing) {
            model.rightArmPose = ClientPoses.MEDITATE;
            model.leftArmPose = ClientPoses.MEDITATE;
            event.getPoseStack().pushPose();
            event.getPoseStack().translate(0, -0.62, 0);
            SITTING.add(p.getId());
        } else if (v.pose >= 0 && now < v.poseUntil) {
            var pose = ClientPoses.byIndex(v.pose);
            if (pose != null) {
                model.rightArmPose = pose;
                if (pose != ClientPoses.ONE_HAND) model.leftArmPose = pose;
            }
        }
    }

    private static final java.util.Set<Integer> SITTING = new java.util.HashSet<>();

    @SubscribeEvent
    public static void postRenderPlayer(RenderPlayerEvent.Post event) {
        if (SITTING.remove(event.getEntity().getId())) event.getPoseStack().popPose();
    }

    // ------------------------------------------------------------------ тряска камеры

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        double m = com.soulcontinent.client.fx.UltimateClient.fovMultiplier((float) event.getPartialTick());
        if (m != 1) event.setFOV(event.getFOV() * m);
    }

    @SubscribeEvent
    public static void hudUltimate(net.minecraftforge.client.event.RenderGuiEvent.Post event) {
        com.soulcontinent.client.fx.SkillFxPlus.renderHud(event.getGuiGraphics(), event.getPartialTick());
        com.soulcontinent.client.fx.UltimateClient.renderHud(event.getGuiGraphics(), event.getPartialTick());
    }

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        float[] s = ClientFx.cameraShake((float) event.getPartialTick());
        if (s == null) return;
        event.setPitch(event.getPitch() + s[0]);
        event.setYaw(event.getYaw() + s[1]);
        event.setRoll(event.getRoll() + s[2]);
    }

    // ------------------------------------------------------------------ кольца души, истинное тело, эффекты

    @SubscribeEvent
    public static void renderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float partial = event.getPartialTick();
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        com.soulcontinent.client.fx.UltimateClient.renderWorld(pose, buf, cam, partial);
        for (Player p : mc.level.players()) {
            ClientSoulCache.Visual v = ClientSoulCache.get(p.getId());
            if (v == null || p.isInvisible()) continue;
            boolean self = p == mc.player && mc.options.getCameraType().isFirstPerson();
            Vec3 at = p.getPosition(partial);
            pose.pushPose();
            pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
            float t = p.tickCount + partial;
            long now = mc.level.getGameTime();
            if (v.released && v.rings.length > 0) drawRings(pose, buf, v, t, (now - v.releasedAt) + partial, self);
            if (v.meditating) {
                float a = 0.45f + 0.15f * Mth.sin(t * 0.1f);
                pose.pushPose();
                pose.translate(0, 0.05, 0);
                pose.mulPose(Axis.YP.rotationDegrees(t * 0.8f));
                RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), 1.6f, v.soul.color, a);
                pose.popPose();
                pose.pushPose();
                pose.translate(0, 0.6 + Mth.sin(t * 0.08f) * 0.1f, 0);
                pose.mulPose(Axis.YP.rotationDegrees(-t * 1.2f));
                RingDraw.glyphBand(pose, buf.getBuffer(RenderType.eyes(RingDraw.GLYPHS)), 1.1f, 0.3f, v.soul.color, a, 0);
                pose.popPose();
            }
            if (v.trueBody) drawTrueBody(pose, buf, p, v, t, partial, (now - v.trueBodyAt) + partial, self);
            if (v.released) drawForm(pose, buf, p, v, t, partial, self);
            pose.popPose();
        }
        ClientFx.render(pose, buf, cam, partial);
        buf.endBatch();
    }

    /**
     * Кольца появляются из-под ног одно за другим и распределяются вдоль тела,
     * медленно поднимаясь и опускаясь; каждое вращается в свою сторону, по поясу бегут иероглифы.
     */
    /**
     * Кольца души как в аниме: лежат горизонтально и расходятся вширь концентрическими кругами вокруг мастера
     * (1-е — ближе всех, 9-е — дальше всех), а не стопкой вверх. От первого лица кольца опускаются к ногам
     * и становятся полупрозрачными, чтобы не мешать обзору.
     */
    private static void drawRings(PoseStack pose, MultiBufferSource buf, ClientSoulCache.Visual v, float t, float sinceRelease, boolean firstPerson) {
        int n = v.rings.length;
        float scale = v.trueBody ? 1.8f : 1.0f;
        float baseY = firstPerson ? 0.04f : (v.trueBody ? 1.6f : 0.95f);
        for (int i = 0; i < n; i++) {
            float appear = Mth.clamp((sinceRelease - i * 4f) / 12f, 0f, 1f);
            if (appear <= 0) continue;
            int age = v.rings[i];
            // каждое следующее кольцо шире предыдущего; лёгкое «дыхание» по высоте
            float radius = (0.75f + i * 0.38f) * scale * (0.55f + 0.45f * easeOut(appear));
            float yy = baseY + (firstPerson ? i * 0.004f : i * 0.012f + Mth.sin(t * 0.04f + i * 0.8f) * 0.05f);
            float alpha = (firstPerson ? 0.45f : 0.95f) * appear;
            pose.pushPose();
            pose.translate(0, yy, 0);
            if (!firstPerson) {
                pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(t * 0.03f + i) * 2.5f));
                pose.mulPose(Axis.ZP.rotationDegrees(Mth.cos(t * 0.027f + i * 0.7f) * 2.5f));
            }
            float spin = (i % 2 == 0 ? 1 : -1) * t * (0.01f - i * 0.0006f);
            pose.mulPose(Axis.YP.rotation(spin * 3));
            RingDraw.soulRing(pose, buf, radius, (0.14f + i * 0.01f) * scale, RingAge.color(age), RingAge.glowColor(age), alpha, spin);
            pose.popPose();
        }
    }

    /**
     * Облик выпущенной души растёт каждые 10 уровней:
     * 3+ — огоньки души по орбите, 6+ — призрачные копии орудия за спиной, 8+ — нимб с иероглифами, 10 — крылья света.
     */
    private static void drawForm(PoseStack pose, MultiBufferSource buf, Player p, ClientSoulCache.Visual v, float t, float partial, boolean firstPerson) {
        int stage = v.stage;
        int col = v.soul.color;
        float bodyYaw = Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot);
        if (stage >= 3 && !firstPerson) {
            int n = Math.min(10, stage);
            for (int i = 0; i < n; i++) {
                double a = t * 0.06 + Math.PI * 2 * i / n;
                pose.pushPose();
                pose.translate(Math.cos(a) * 1.1, 1.0 + Math.sin(t * 0.08 + i) * 0.4, Math.sin(a) * 1.1);
                RingDraw.sphere(pose, buf.getBuffer(RenderType.eyes(RingDraw.SHELL)), 0.09f + stage * 0.006f, col, 0.9f, 0);
                pose.popPose();
            }
        }
        if (stage >= 6 && v.soul.tool != null && !firstPerson) {
            net.minecraft.world.item.Item tool = SoulPlayerLayer.toolItem(v.soul);
            if (tool != null) {
                int copies = stage >= 9 ? 4 : 2;
                for (int i = 0; i < copies; i++) {
                    pose.pushPose();
                    pose.mulPose(Axis.YP.rotationDegrees(180f - bodyYaw));
                    double a = Math.PI * (0.25 + 0.5 * i / Math.max(1, copies - 1));
                    pose.translate(Math.cos(a) * 1.3, 1.6 + Math.sin(t * 0.07 + i) * 0.15, 0.7 + Math.sin(a) * 0.4);
                    pose.mulPose(Axis.ZP.rotationDegrees((float) Math.toDegrees(a) - 90));
                    pose.scale(0.8f, 0.8f, 0.8f);
                    Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(tool), ItemDisplayContext.FIXED, 0xF000F0,
                            net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, pose, buf, p.level(), p.getId() + i);
                    pose.popPose();
                }
            }
        }
        if (stage >= 8 && !firstPerson) {
            pose.pushPose();
            pose.translate(0, 2.25 + Mth.sin(t * 0.05f) * 0.04f, 0);
            pose.mulPose(Axis.YP.rotationDegrees(t * 1.5f));
            RingDraw.torus(pose, buf.getBuffer(RenderType.eyes(RingDraw.TUBE)), 0.38f, 0.035f, 0xFFE9A0, 0.95f, t * 0.05f);
            RingDraw.glyphBand(pose, buf.getBuffer(RenderType.eyes(RingDraw.GLYPHS)), 0.42f, 0.12f, col, 0.9f, 0);
            pose.popPose();
        }
        if (stage >= 10 && !firstPerson) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(180f - bodyYaw));
            pose.translate(0, 1.35, 0.35);
            float flap = Mth.sin(t * 0.08f) * 8f;
            for (int side = -1; side <= 1; side += 2) {
                pose.pushPose();
                pose.mulPose(Axis.ZP.rotationDegrees(side * (20 + flap)));
                pose.mulPose(Axis.XP.rotationDegrees(90));
                for (int k = 0; k < 3; k++) {
                    float a0 = side < 0 ? (float) Math.PI * 0.55f : -(float) Math.PI * 0.05f;
                    float a1 = side < 0 ? (float) Math.PI * 1.05f : (float) Math.PI * 0.45f;
                    RingDraw.arc(pose, buf.getBuffer(RenderType.eyes(RingDraw.SLASH)), 1.4f + k * 0.35f, 0.5f, a0, a1, col, 0.55f - k * 0.12f);
                }
                pose.popPose();
            }
            pose.popPose();
        }
    }

    private static float easeOut(float x) {
        return 1 - (1 - x) * (1 - x) * (1 - x);
    }

    /**
     * Истинное тело (7-е кольцо): столп света с небес и волны при явлении, двойной вращающийся круг печатей,
     * огромная душа за спиной с двумя светящимися оболочками, орбиты колец рун и энергетические ленты вокруг тела.
     */
    private static void drawTrueBody(PoseStack pose, MultiBufferSource buf, Player p, ClientSoulCache.Visual v, float t, float partial, float since, boolean firstPerson) {
        float grow = easeOut(Mth.clamp(since / 25f, 0, 1));
        float bodyYaw = Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot);
        int col = v.soul.color;
        // круги печатей на земле
        pose.pushPose();
        pose.translate(0, 0.06, 0);
        pose.mulPose(Axis.YP.rotationDegrees(t * 0.6f));
        RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), 4.8f * grow, col, 0.85f);
        pose.mulPose(Axis.YP.rotationDegrees(-t * 1.5f));
        RingDraw.groundQuad(pose, buf.getBuffer(RenderType.eyes(RingDraw.CIRCLE)), 2.6f * grow, 0xFFFFFF, 0.55f);
        RingDraw.annulus(pose, buf.getBuffer(RenderType.eyes(RingDraw.RING_GLOW)), 5.2f * grow, 0.5f, col, 0.7f, t * 0.01f, 0);
        pose.popPose();
        // явление: столп света и расходящиеся волны
        if (since < 40) {
            float k = 1 - since / 40f;
            RingDraw.beam(pose, buf.getBuffer(RenderType.eyes(RingDraw.BEAM)), 90, 0.8f + 2.5f * k, col, k, t * 0.1f);
            RingDraw.beam(pose, buf.getBuffer(RenderType.eyes(RingDraw.BEAM)), 90, 0.3f + 1.2f * k, 0xFFFFFF, k, -t * 0.15f);
            for (int w = 0; w < 3; w++) {
                float ws = Mth.clamp((since - w * 6) / 20f, 0, 1);
                if (ws > 0 && ws < 1) RingDraw.annulus(pose, buf.getBuffer(RenderType.eyes(RingDraw.RING_GLOW)), 1 + ws * 9, 0.8f * (1 - ws), 0xFFFFFF, 1 - ws, 0, 0.1f);
            }
        }
        // ленты энергии вокруг мастера
        if (!firstPerson) {
            var rib = buf.getBuffer(RenderType.eyes(com.soulcontinent.client.fx.SkillFxPlus.RIBBON));
            for (int k = 0; k < 3; k++)
                com.soulcontinent.client.fx.SkillFxPlus.helix(pose, rib, 1.1f * grow, 2.6f, 1.3f, k == 2 ? 0xFFFFFF : col, 0.75f, t * 0.08f + k * Mth.TWO_PI / 3, 0.25f, t * 0.02f);
        }
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180f - bodyYaw));
        if (v.soul.avatar != null) {
            // звериная душа: мастер сам стал зверем (см. preRenderPlayer); от первого лица — призрачный отблеск впереди
            if (firstPerson) {
                pose.translate(0, 0.2, 2.6);
                SoulAvatars.renderSoul(v.soul, pose, buf, 2.0f * grow, t, 0.35f);
            }
        } else {
            float bob = Mth.sin(t * 0.06f) * 0.2f;
            pose.translate(0, 2.4 + bob, firstPerson ? 2.8 : 1.5);
            // орбиты рун вокруг души
            for (int k = 0; k < 3; k++) {
                pose.pushPose();
                pose.mulPose(Axis.XP.rotationDegrees(55 + k * 35));
                pose.mulPose(Axis.ZP.rotationDegrees(t * (1.5f + k)));
                RingDraw.torus(pose, buf.getBuffer(RenderType.eyes(RingDraw.TUBE)), 2.2f * grow, 0.05f, k == 1 ? 0xFFFFFF : col, 0.8f, t * 0.04f);
                RingDraw.glyphBand(pose, buf.getBuffer(RenderType.eyes(RingDraw.GLYPHS)), 2.2f * grow, 0.3f, col, 0.6f, -t * 0.01f);
                pose.popPose();
            }
            pose.mulPose(Axis.YP.rotationDegrees(t * 1.2f));
            float sc = 3.0f * grow;
            SoulAvatars.renderSoul(v.soul, pose, buf, sc, t, 1f);
            // две светящиеся оболочки (мягкое свечение вокруг души)
            SoulAvatars.renderSoul(v.soul, pose, buf, sc * 1.07f, t, 0.35f);
            SoulAvatars.renderSoul(v.soul, pose, buf, sc * 1.16f, t, 0.15f);
            // сияние позади
            pose.pushPose();
            pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
            RingDraw.billboard(pose, buf.getBuffer(RenderType.eyes(RingDraw.ORB)), 3.4f * grow, col, 0.55f + 0.15f * Mth.sin(t * 0.1f));
            pose.popPose();
        }
        pose.popPose();
    }

    // ------------------------------------------------------------------ орудийная душа от первого лица

    @SubscribeEvent
    public static void renderHand(RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || event.getHand() != InteractionHand.MAIN_HAND || !event.getItemStack().isEmpty()) return;
        ClientSoulCache.Visual v = ClientSoulCache.get(mc.player.getId());
        if (v == null || !v.released) return;
        MartialSoul s = v.soul;
        if (s.tool == null || s.floating) return;
        Item tool = SoulPlayerLayer.toolItem(s);
        if (tool == null) return;
        event.setCanceled(true);
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        float swing = event.getSwingProgress();
        float sq = Mth.sin(swing * swing * Mth.PI);
        float sr = Mth.sin(Mth.sqrt(swing) * Mth.PI);
        pose.translate(0.56f, -0.52f + event.getEquipProgress() * -0.6f, -0.72f);
        pose.mulPose(Axis.YP.rotationDegrees(45f + sq * -20f));
        pose.mulPose(Axis.ZP.rotationDegrees(sr * -20f));
        pose.mulPose(Axis.XP.rotationDegrees(sr * -80f));
        pose.mulPose(Axis.YP.rotationDegrees(-45f));
        mc.getEntityRenderDispatcher().getItemInHandRenderer().renderItem(mc.player, new ItemStack(tool),
                ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, false, pose, event.getMultiBufferSource(), event.getPackedLight());
        pose.popPose();
    }
}
