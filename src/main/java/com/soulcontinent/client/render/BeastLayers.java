package com.soulcontinent.client.render;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** СГЕНЕРИРОВАНО tools/gen_models.py — не редактировать вручную. */
public final class BeastLayers {
    private BeastLayers() {}

    public static LayerDefinition createMoonRabbit() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -2.5F, -4F, 5F, 5F, 8F), PartPose.offsetAndRotation(0F, 19F, 0F, 0F, 0F, 0F)));
        p.put("leg_fl", p.get("root").addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(56, 0).addBox(-1F, 0F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(-1.3F, 20F, -2F, 0F, 0F, 0F)));
        p.put("leg_fr", p.get("root").addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(64, 0).addBox(-1F, 0F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(1.3F, 20F, -2F, 0F, 0F, 0F)));
        p.put("leg_bl", p.get("root").addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(72, 0).addBox(-1F, 0F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(-1.3F, 20F, 2F, 0F, 0F, 0F)));
        p.put("leg_br", p.get("root").addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(80, 0).addBox(-1F, 0F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(1.3F, 20F, 2F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(38, 0).addBox(-2.5F, -2F, -4F, 5F, 4F, 4F), PartPose.offsetAndRotation(0F, 17F, -4F, 0F, 0F, 0F)));
        p.put("snout", p.get("head").addOrReplaceChild("snout", CubeListBuilder.create().texOffs(98, 0).addBox(-1.5F, -0.5F, -6F, 3F, 2F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(108, 0).addBox(-1F, 0F, -1.5F, 2F, 1F, 1F), PartPose.offsetAndRotation(0F, 1.5F, -4F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(88, 0).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 2F), PartPose.offsetAndRotation(0F, 18F, 3.5F, -0.6F, 0F, 0F)));
        p.put("tail_tip", p.get("tail").addOrReplaceChild("tail_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 1.5F, 0F, 0F, 0F)));
        p.put("ear_long_l", p.get("head").addOrReplaceChild("ear_long_l", CubeListBuilder.create().texOffs(26, 0).addBox(-0.5F, -7F, -1F, 1F, 7F, 2F), PartPose.offsetAndRotation(-1.5F, -2F, -2F, -0.2F, 0F, -0.15F)));
        p.put("ear_long_r", p.get("head").addOrReplaceChild("ear_long_r", CubeListBuilder.create().texOffs(32, 0).addBox(-0.5F, -7F, -1F, 1F, 7F, 2F), PartPose.offsetAndRotation(1.5F, -2F, -2F, -0.2F, 0F, 0.15F)));
        p.put("gem", p.get("head").addOrReplaceChild("gem", CubeListBuilder.create().texOffs(114, 0).addBox(-0.5F, -2.5F, -4.5F, 1F, 1F, 1F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 32);
    }

    public static LayerDefinition createMoonWolf() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -4F, -8F, 8F, 8F, 16F), PartPose.offsetAndRotation(0F, 13F, 0F, 0F, 0F, 0F)));
        p.put("leg_fl", p.get("root").addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(108, 0).addBox(-1.5F, 0F, -1.5F, 3F, 8F, 3F), PartPose.offsetAndRotation(-2.3F, 16F, -5.5F, 0F, 0F, 0F)));
        p.put("leg_fr", p.get("root").addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(0, 24).addBox(-1.5F, 0F, -1.5F, 3F, 8F, 3F), PartPose.offsetAndRotation(2.3F, 16F, -5.5F, 0F, 0F, 0F)));
        p.put("leg_bl", p.get("root").addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(12, 24).addBox(-1.5F, 0F, -1.5F, 3F, 8F, 3F), PartPose.offsetAndRotation(-2.3F, 16F, 5.5F, 0F, 0F, 0F)));
        p.put("leg_br", p.get("root").addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(24, 24).addBox(-1.5F, 0F, -1.5F, 3F, 8F, 3F), PartPose.offsetAndRotation(2.3F, 16F, 5.5F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(82, 0).addBox(-3.5F, -3.5F, -6F, 7F, 7F, 6F), PartPose.offsetAndRotation(0F, 10F, -8F, 0F, 0F, 0F)));
        p.put("snout", p.get("head").addOrReplaceChild("snout", CubeListBuilder.create().texOffs(58, 24).addBox(-2F, 0F, -10F, 4F, 3F, 4F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(88, 24).addBox(-1.5F, 0F, -3.5F, 3F, 1F, 3F), PartPose.offsetAndRotation(0F, 3F, -6F, 0F, 0F, 0F)));
        p.put("ear_l", p.get("head").addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(100, 24).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F), PartPose.offsetAndRotation(-2.5F, -3.5F, -3F, 0F, 0F, 0F)));
        p.put("ear_r", p.get("head").addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(106, 24).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F), PartPose.offsetAndRotation(2.5F, -3.5F, -3F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(36, 24).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 8F), PartPose.offsetAndRotation(0F, 10.5F, 7.5F, -0.6F, 0F, 0F)));
        p.put("tail_tip", p.get("tail").addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(74, 24).addBox(-1F, -1F, 0F, 2F, 2F, 5F), PartPose.offsetAndRotation(0F, 0F, 7.5F, 0F, 0F, 0F)));
        p.put("mane", p.get("body").addOrReplaceChild("mane", CubeListBuilder.create().texOffs(48, 0).addBox(-5F, -5F, -8.5F, 10F, 10F, 7F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("crest", p.get("head").addOrReplaceChild("crest", CubeListBuilder.create().texOffs(112, 24).addBox(-1F, -4.5F, -5F, 2F, 1F, 3F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createFlameTiger() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -5F, -10F, 10F, 10F, 20F), PartPose.offsetAndRotation(0F, 11F, 0F, 0F, 0F, 0F)));
        p.put("leg_fl", p.get("root").addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(28, 30).addBox(-2F, 0F, -2F, 4F, 9F, 4F), PartPose.offsetAndRotation(-2.8F, 15F, -7F, 0F, 0F, 0F)));
        p.put("leg_fr", p.get("root").addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(44, 30).addBox(-2F, 0F, -2F, 4F, 9F, 4F), PartPose.offsetAndRotation(2.8F, 15F, -7F, 0F, 0F, 0F)));
        p.put("leg_bl", p.get("root").addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(60, 30).addBox(-2F, 0F, -2F, 4F, 9F, 4F), PartPose.offsetAndRotation(-2.8F, 15F, 7F, 0F, 0F, 0F)));
        p.put("leg_br", p.get("root").addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(76, 30).addBox(-2F, 0F, -2F, 4F, 9F, 4F), PartPose.offsetAndRotation(2.8F, 15F, 7F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(96, 0).addBox(-4.5F, -4F, -7F, 9F, 8F, 7F), PartPose.offsetAndRotation(0F, 9F, -10F, 0F, 0F, 0F)));
        p.put("snout", p.get("head").addOrReplaceChild("snout", CubeListBuilder.create().texOffs(108, 30).addBox(-2.5F, -0.5F, -10F, 5F, 4F, 3F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 44).addBox(-2F, 0F, -2.5F, 4F, 1F, 2F), PartPose.offsetAndRotation(0F, 3.5F, -7F, 0F, 0F, 0F)));
        p.put("ear_l", p.get("head").addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(12, 44).addBox(-1.5F, -2F, -0.5F, 3F, 2F, 1F), PartPose.offsetAndRotation(-3.5F, -4F, -3.5F, 0F, 0F, 0F)));
        p.put("ear_r", p.get("head").addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(20, 44).addBox(-1.5F, -2F, -0.5F, 3F, 2F, 1F), PartPose.offsetAndRotation(3.5F, -4F, -3.5F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 30).addBox(-1F, -1F, 0F, 2F, 2F, 12F), PartPose.offsetAndRotation(0F, 7.5F, 9.5F, -0.6F, 0F, 0F)));
        p.put("tail_tip", p.get("tail").addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(92, 30).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 7F), PartPose.offsetAndRotation(0F, 0F, 11.5F, 0F, 0F, 0F)));
        p.put("brow", p.get("head").addOrReplaceChild("brow", CubeListBuilder.create().texOffs(28, 44).addBox(-4.5F, -4.5F, -7.2F, 9F, 2F, 1F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("flame", p.get("body").addOrReplaceChild("flame", CubeListBuilder.create().texOffs(60, 0).addBox(-1F, -2F, -8F, 2F, 2F, 16F), PartPose.offsetAndRotation(0F, -5F, 0F, 0F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createShadowLeopard() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, -8.5F, 7F, 7F, 17F), PartPose.offsetAndRotation(0F, 13F, 0F, 0F, 0F, 0F)));
        p.put("leg_fl", p.get("root").addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(30, 24).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F), PartPose.offsetAndRotation(-1.8F, 15F, -6F, 0F, 0F, 0F)));
        p.put("leg_fr", p.get("root").addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(42, 24).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F), PartPose.offsetAndRotation(1.8F, 15F, -6F, 0F, 0F, 0F)));
        p.put("leg_bl", p.get("root").addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(54, 24).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F), PartPose.offsetAndRotation(-1.8F, 15F, 6F, 0F, 0F, 0F)));
        p.put("leg_br", p.get("root").addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(66, 24).addBox(-1.5F, 0F, -1.5F, 3F, 9F, 3F), PartPose.offsetAndRotation(1.8F, 15F, 6F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(78, 24).addBox(-3F, -3F, -6F, 6F, 6F, 6F), PartPose.offsetAndRotation(0F, 11F, -8.5F, 0F, 0F, 0F)));
        p.put("snout", p.get("head").addOrReplaceChild("snout", CubeListBuilder.create().texOffs(0, 39).addBox(-2F, -0.5F, -9F, 4F, 3F, 3F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(14, 39).addBox(-1.5F, 0F, -2.5F, 3F, 1F, 2F), PartPose.offsetAndRotation(0F, 2.5F, -6F, 0F, 0F, 0F)));
        p.put("ear_l", p.get("head").addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(24, 39).addBox(-1.5F, -2F, -0.5F, 3F, 2F, 1F), PartPose.offsetAndRotation(-2F, -3F, -3F, 0F, 0F, 0F)));
        p.put("ear_r", p.get("head").addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(32, 39).addBox(-1.5F, -2F, -0.5F, 3F, 2F, 1F), PartPose.offsetAndRotation(2F, -3F, -3F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 24).addBox(-1F, -1F, 0F, 2F, 2F, 13F), PartPose.offsetAndRotation(0F, 11F, 8F, -0.6F, 0F, 0F)));
        p.put("tail_tip", p.get("tail").addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(102, 24).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 8F), PartPose.offsetAndRotation(0F, 0F, 12.5F, 0F, 0F, 0F)));
        p.put("shadow", p.get("body").addOrReplaceChild("shadow", CubeListBuilder.create().texOffs(48, 0).addBox(-4F, -4F, -9F, 8F, 1F, 18F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createBlazeLion() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -5.5F, -10F, 11F, 11F, 20F), PartPose.offsetAndRotation(0F, 11F, 0F, 0F, 0F, 0F)));
        p.put("leg_fl", p.get("root").addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(32, 31).addBox(-2F, 0F, -2F, 4F, 9F, 4F), PartPose.offsetAndRotation(-3.3F, 15F, -7F, 0F, 0F, 0F)));
        p.put("leg_fr", p.get("root").addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(48, 31).addBox(-2F, 0F, -2F, 4F, 9F, 4F), PartPose.offsetAndRotation(3.3F, 15F, -7F, 0F, 0F, 0F)));
        p.put("leg_bl", p.get("root").addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(64, 31).addBox(-2F, 0F, -2F, 4F, 9F, 4F), PartPose.offsetAndRotation(-3.3F, 15F, 7F, 0F, 0F, 0F)));
        p.put("leg_br", p.get("root").addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(80, 31).addBox(-2F, 0F, -2F, 4F, 9F, 4F), PartPose.offsetAndRotation(3.3F, 15F, 7F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 31).addBox(-4.5F, -4.5F, -7F, 9F, 9F, 7F), PartPose.offsetAndRotation(0F, 9F, -10F, 0F, 0F, 0F)));
        p.put("snout", p.get("head").addOrReplaceChild("snout", CubeListBuilder.create().texOffs(0, 47).addBox(-2.5F, 0F, -10F, 5F, 4F, 3F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(42, 47).addBox(-2F, 0F, -2.5F, 4F, 1F, 2F), PartPose.offsetAndRotation(0F, 4F, -7F, 0F, 0F, 0F)));
        p.put("ear_l", p.get("head").addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(54, 47).addBox(-1.5F, -2F, -0.5F, 3F, 2F, 1F), PartPose.offsetAndRotation(-3.5F, -4.5F, -3.5F, 0F, 0F, 0F)));
        p.put("ear_r", p.get("head").addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(62, 47).addBox(-1.5F, -2F, -0.5F, 3F, 2F, 1F), PartPose.offsetAndRotation(3.5F, -4.5F, -3.5F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(96, 31).addBox(-1F, -1F, 0F, 2F, 2F, 11F), PartPose.offsetAndRotation(0F, 7F, 9.5F, -0.6F, 0F, 0F)));
        p.put("tail_tip", p.get("tail").addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(16, 47).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 6F), PartPose.offsetAndRotation(0F, 0F, 10.5F, 0F, 0F, 0F)));
        p.put("big_mane", p.get("head").addOrReplaceChild("big_mane", CubeListBuilder.create().texOffs(62, 0).addBox(-7F, -7F, -3F, 14F, 14F, 5F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("tuft", p.get("tail_tip").addOrReplaceChild("tuft", CubeListBuilder.create().texOffs(30, 47).addBox(-1.5F, -1.5F, 5F, 3F, 3F, 3F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createSpiritFox() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -3F, -6.5F, 6F, 6F, 13F), PartPose.offsetAndRotation(0F, 17F, 0F, 0F, 0F, 0F)));
        p.put("leg_fl", p.get("root").addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(72, 32).addBox(-1F, 0F, -1F, 2F, 7F, 2F), PartPose.offsetAndRotation(-1.8F, 17F, -4.5F, 0F, 0F, 0F)));
        p.put("leg_fr", p.get("root").addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(80, 32).addBox(-1F, 0F, -1F, 2F, 7F, 2F), PartPose.offsetAndRotation(1.8F, 17F, -4.5F, 0F, 0F, 0F)));
        p.put("leg_bl", p.get("root").addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(88, 32).addBox(-1F, 0F, -1F, 2F, 7F, 2F), PartPose.offsetAndRotation(-1.8F, 17F, 4.5F, 0F, 0F, 0F)));
        p.put("leg_br", p.get("root").addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(96, 32).addBox(-1F, 0F, -1F, 2F, 7F, 2F), PartPose.offsetAndRotation(1.8F, 17F, 4.5F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(50, 32).addBox(-3F, -2.5F, -5F, 6F, 5F, 5F), PartPose.offsetAndRotation(0F, 15F, -6.5F, 0F, 0F, 0F)));
        p.put("snout", p.get("head").addOrReplaceChild("snout", CubeListBuilder.create().texOffs(0, 45).addBox(-1.5F, 0F, -8F, 3F, 2F, 3F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(24, 45).addBox(-1F, 0F, -2.5F, 2F, 1F, 2F), PartPose.offsetAndRotation(0F, 2F, -5F, 0F, 0F, 0F)));
        p.put("ear_l", p.get("head").addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(12, 45).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F), PartPose.offsetAndRotation(-2F, -2.5F, -2.5F, 0F, 0F, 0F)));
        p.put("ear_r", p.get("head").addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(18, 45).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F), PartPose.offsetAndRotation(2F, -2.5F, -2.5F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(26, 32).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 9F), PartPose.offsetAndRotation(0F, 15.5F, 6F, -0.6F, 0F, 0F)));
        p.put("tail_tip", p.get("tail").addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(104, 32).addBox(-1F, -1F, 0F, 2F, 2F, 5F), PartPose.offsetAndRotation(0F, 0F, 8.5F, 0F, 0F, 0F)));
        p.put("mark", p.get("head").addOrReplaceChild("mark", CubeListBuilder.create().texOffs(32, 45).addBox(-1F, -3F, -5.2F, 2F, 2F, 1F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("tail1", p.get("root").addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(38, 0).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 10F), PartPose.offsetAndRotation(0F, 15.5F, 6F, -0.55F, -0.22F, 0F)));
        p.put("tail2", p.get("root").addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(64, 0).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 10F), PartPose.offsetAndRotation(0F, 15.5F, 6F, -0.55F, 0.22F, 0F)));
        p.put("tail3", p.get("root").addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(90, 0).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 10F), PartPose.offsetAndRotation(0F, 15.5F, 6F, -0.55F, -0.44F, 0F)));
        p.put("tail4", p.get("root").addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(0, 19).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 10F), PartPose.offsetAndRotation(0F, 15.5F, 6F, -0.55F, 0.44F, 0F)));
        p.put("tail5", p.get("root").addOrReplaceChild("tail5", CubeListBuilder.create().texOffs(26, 19).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 10F), PartPose.offsetAndRotation(0F, 15.5F, 6F, -0.55F, -0.66F, 0F)));
        p.put("tail6", p.get("root").addOrReplaceChild("tail6", CubeListBuilder.create().texOffs(52, 19).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 10F), PartPose.offsetAndRotation(0F, 15.5F, 6F, -0.55F, 0.66F, 0F)));
        p.put("tail7", p.get("root").addOrReplaceChild("tail7", CubeListBuilder.create().texOffs(78, 19).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 10F), PartPose.offsetAndRotation(0F, 15.5F, 6F, -0.55F, -0.88F, 0F)));
        p.put("tail8", p.get("root").addOrReplaceChild("tail8", CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 10F), PartPose.offsetAndRotation(0F, 15.5F, 6F, -0.55F, 0.88F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createMistDeer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -4F, -7.5F, 7F, 8F, 15F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F)));
        p.put("leg_fl", p.get("root").addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(44, 0).addBox(-1F, 0F, -1F, 2F, 12F, 2F), PartPose.offsetAndRotation(-2.3F, 12F, -5.5F, 0F, 0F, 0F)));
        p.put("leg_fr", p.get("root").addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(52, 0).addBox(-1F, 0F, -1F, 2F, 12F, 2F), PartPose.offsetAndRotation(2.3F, 12F, -5.5F, 0F, 0F, 0F)));
        p.put("leg_bl", p.get("root").addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(60, 0).addBox(-1F, 0F, -1F, 2F, 12F, 2F), PartPose.offsetAndRotation(-2.3F, 12F, 5.5F, 0F, 0F, 0F)));
        p.put("leg_br", p.get("root").addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(68, 0).addBox(-1F, 0F, -1F, 2F, 12F, 2F), PartPose.offsetAndRotation(2.3F, 12F, 5.5F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(76, 0).addBox(-2.5F, -2.5F, -6F, 5F, 5F, 6F), PartPose.offsetAndRotation(0F, 6F, -7.5F, 0F, 0F, 0F)));
        p.put("snout", p.get("head").addOrReplaceChild("snout", CubeListBuilder.create().texOffs(106, 0).addBox(-1.5F, -1F, -9F, 3F, 3F, 3F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(28, 23).addBox(-1F, 0F, -2.5F, 2F, 1F, 2F), PartPose.offsetAndRotation(0F, 2F, -6F, 0F, 0F, 0F)));
        p.put("ear_l", p.get("head").addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(0, 23).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F), PartPose.offsetAndRotation(-1.5F, -2.5F, -3F, 0F, 0F, 0F)));
        p.put("ear_r", p.get("head").addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(6, 23).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F), PartPose.offsetAndRotation(1.5F, -2.5F, -3F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(12, 23).addBox(-1F, -1F, 0F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, 7.5F, 7F, -0.6F, 0F, 0F)));
        p.put("tail_tip", p.get("tail").addOrReplaceChild("tail_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 1.5F, 0F, 0F, 0F)));
        p.put("antler_l", p.get("head").addOrReplaceChild("antler_l", CubeListBuilder.create().texOffs(98, 0).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F), PartPose.offsetAndRotation(-1.5F, -2.5F, -2F, -0.3F, 0F, -0.45F)));
        p.put("antler_l2", p.get("antler_l").addOrReplaceChild("antler_l2", CubeListBuilder.create().texOffs(118, 0).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F), PartPose.offsetAndRotation(0F, -3F, 0F, -0.6F, 0F, 0.5F)));
        p.put("antler_l3", p.get("antler_l").addOrReplaceChild("antler_l3", CubeListBuilder.create().texOffs(20, 23).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F), PartPose.offsetAndRotation(0F, -5.5F, 0F, 0.5F, 0F, -0.3F)));
        p.put("antler_r", p.get("head").addOrReplaceChild("antler_r", CubeListBuilder.create().texOffs(102, 0).addBox(-0.5F, -6F, -0.5F, 1F, 6F, 1F), PartPose.offsetAndRotation(1.5F, -2.5F, -2F, -0.3F, 0F, 0.45F)));
        p.put("antler_r2", p.get("antler_r").addOrReplaceChild("antler_r2", CubeListBuilder.create().texOffs(122, 0).addBox(-0.5F, -4F, -0.5F, 1F, 4F, 1F), PartPose.offsetAndRotation(0F, -3F, 0F, -0.6F, 0F, -0.5F)));
        p.put("antler_r3", p.get("antler_r").addOrReplaceChild("antler_r3", CubeListBuilder.create().texOffs(24, 23).addBox(-0.5F, -3F, -0.5F, 1F, 3F, 1F), PartPose.offsetAndRotation(0F, -5.5F, 0F, 0.5F, 0F, 0.3F)));
        return LayerDefinition.create(mesh, 128, 32);
    }

    public static LayerDefinition createIronBoar() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -5F, -8F, 10F, 10F, 16F), PartPose.offsetAndRotation(0F, 14F, 0F, 0F, 0F, 0F)));
        p.put("leg_fl", p.get("root").addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(112, 0).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F), PartPose.offsetAndRotation(-3.3F, 18F, -5.5F, 0F, 0F, 0F)));
        p.put("leg_fr", p.get("root").addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(0, 26).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F), PartPose.offsetAndRotation(3.3F, 18F, -5.5F, 0F, 0F, 0F)));
        p.put("leg_bl", p.get("root").addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(12, 26).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F), PartPose.offsetAndRotation(-3.3F, 18F, 5.5F, 0F, 0F, 0F)));
        p.put("leg_br", p.get("root").addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(24, 26).addBox(-1.5F, 0F, -1.5F, 3F, 6F, 3F), PartPose.offsetAndRotation(3.3F, 18F, 5.5F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(84, 0).addBox(-4F, -3.5F, -6F, 8F, 7F, 6F), PartPose.offsetAndRotation(0F, 13F, -8F, 0F, 0F, 0F)));
        p.put("snout", p.get("head").addOrReplaceChild("snout", CubeListBuilder.create().texOffs(36, 26).addBox(-2.5F, -1F, -8F, 5F, 4F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(78, 26).addBox(-2F, 0F, -1.5F, 4F, 1F, 1F), PartPose.offsetAndRotation(0F, 3F, -6F, 0F, 0F, 0F)));
        p.put("ear_l", p.get("head").addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(50, 26).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F), PartPose.offsetAndRotation(-3F, -3.5F, -3F, 0F, 0F, 0F)));
        p.put("ear_r", p.get("head").addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(56, 26).addBox(-1F, -3F, -0.5F, 2F, 3F, 1F), PartPose.offsetAndRotation(3F, -3.5F, -3F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(62, 26).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F), PartPose.offsetAndRotation(0F, 10.5F, 7.5F, -0.6F, 0F, 0F)));
        p.put("tail_tip", p.get("tail").addOrReplaceChild("tail_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 2.5F, 0F, 0F, 0F)));
        p.put("tusk_l", p.get("head").addOrReplaceChild("tusk_l", CubeListBuilder.create().texOffs(70, 26).addBox(-0.5F, -3F, -1F, 1F, 3F, 1F), PartPose.offsetAndRotation(-2.5F, 2F, -7F, -0.3F, 0F, 0F)));
        p.put("tusk_r", p.get("head").addOrReplaceChild("tusk_r", CubeListBuilder.create().texOffs(74, 26).addBox(-0.5F, -3F, -1F, 1F, 3F, 1F), PartPose.offsetAndRotation(2.5F, 2F, -7F, -0.3F, 0F, 0F)));
        p.put("bristle", p.get("body").addOrReplaceChild("bristle", CubeListBuilder.create().texOffs(52, 0).addBox(-1F, -2F, -7F, 2F, 2F, 14F), PartPose.offsetAndRotation(0F, -5F, 0F, 0F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createRockBull() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -6F, -10F, 12F, 12F, 20F), PartPose.offsetAndRotation(0F, 11F, 0F, 0F, 0F, 0F)));
        p.put("leg_fl", p.get("root").addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(94, 0).addBox(-2F, 0F, -2F, 4F, 9F, 4F), PartPose.offsetAndRotation(-3.8F, 15F, -7F, 0F, 0F, 0F)));
        p.put("leg_fr", p.get("root").addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(110, 0).addBox(-2F, 0F, -2F, 4F, 9F, 4F), PartPose.offsetAndRotation(3.8F, 15F, -7F, 0F, 0F, 0F)));
        p.put("leg_bl", p.get("root").addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(0, 32).addBox(-2F, 0F, -2F, 4F, 9F, 4F), PartPose.offsetAndRotation(-3.8F, 15F, 7F, 0F, 0F, 0F)));
        p.put("leg_br", p.get("root").addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(16, 32).addBox(-2F, 0F, -2F, 4F, 9F, 4F), PartPose.offsetAndRotation(3.8F, 15F, 7F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(64, 0).addBox(-4F, -4F, -7F, 8F, 8F, 7F), PartPose.offsetAndRotation(0F, 10F, -10F, 0F, 0F, 0F)));
        p.put("snout", p.get("head").addOrReplaceChild("snout", CubeListBuilder.create().texOffs(86, 32).addBox(-3F, -0.5F, -9F, 6F, 4F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(28, 45).addBox(-2.5F, 0F, -1.5F, 5F, 1F, 1F), PartPose.offsetAndRotation(0F, 3.5F, -7F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(70, 32).addBox(-1F, -1F, 0F, 2F, 2F, 6F), PartPose.offsetAndRotation(0F, 6.5F, 9.5F, -0.6F, 0F, 0F)));
        p.put("tail_tip", p.get("tail").addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(118, 32).addBox(-0.5F, -0.5F, 0F, 1F, 1F, 3F), PartPose.offsetAndRotation(0F, 0F, 5.5F, 0F, 0F, 0F)));
        p.put("hump", p.get("body").addOrReplaceChild("hump", CubeListBuilder.create().texOffs(32, 32).addBox(-5F, -9F, -9F, 10F, 4F, 9F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("horn_l", p.get("head").addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(0, 45).addBox(-5F, -1F, -1F, 5F, 2F, 2F), PartPose.offsetAndRotation(-4F, -3F, -4F, 0F, 0F, 0.4F)));
        p.put("horn_r", p.get("head").addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(14, 45).addBox(0F, -1F, -1F, 5F, 2F, 2F), PartPose.offsetAndRotation(4F, -3F, -4F, 0F, 0F, -0.4F)));
        p.put("horn_lt", p.get("horn_l").addOrReplaceChild("horn_lt", CubeListBuilder.create().texOffs(102, 32).addBox(-1F, -4F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(-5F, 0F, 0F, 0F, 0F, 0F)));
        p.put("horn_rt", p.get("horn_r").addOrReplaceChild("horn_rt", CubeListBuilder.create().texOffs(110, 32).addBox(-1F, -4F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(5F, 0F, 0F, 0F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createCrystalRhino() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7F, -6.5F, -11F, 14F, 13F, 22F), PartPose.offsetAndRotation(0F, 10F, 0F, 0F, 0F, 0F)));
        p.put("leg_fl", p.get("root").addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(106, 0).addBox(-2.5F, 0F, -2.5F, 5F, 9F, 5F), PartPose.offsetAndRotation(-4.3F, 15F, -7.5F, 0F, 0F, 0F)));
        p.put("leg_fr", p.get("root").addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(0, 35).addBox(-2.5F, 0F, -2.5F, 5F, 9F, 5F), PartPose.offsetAndRotation(4.3F, 15F, -7.5F, 0F, 0F, 0F)));
        p.put("leg_bl", p.get("root").addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(20, 35).addBox(-2.5F, 0F, -2.5F, 5F, 9F, 5F), PartPose.offsetAndRotation(-4.3F, 15F, 7.5F, 0F, 0F, 0F)));
        p.put("leg_br", p.get("root").addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(40, 35).addBox(-2.5F, 0F, -2.5F, 5F, 9F, 5F), PartPose.offsetAndRotation(4.3F, 15F, 7.5F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(72, 0).addBox(-4.5F, -4F, -8F, 9F, 8F, 8F), PartPose.offsetAndRotation(0F, 11F, -11F, 0F, 0F, 0F)));
        p.put("snout", p.get("head").addOrReplaceChild("snout", CubeListBuilder.create().texOffs(60, 35).addBox(-3F, -1.5F, -11F, 6F, 5F, 3F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(8, 49).addBox(-2.5F, 0F, -2.5F, 5F, 1F, 2F), PartPose.offsetAndRotation(0F, 3.5F, -8F, 0F, 0F, 0F)));
        p.put("ear_l", p.get("head").addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(22, 49).addBox(-1.5F, -2F, -0.5F, 3F, 2F, 1F), PartPose.offsetAndRotation(-3.5F, -4F, -4F, 0F, 0F, 0F)));
        p.put("ear_r", p.get("head").addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(30, 49).addBox(-1.5F, -2F, -0.5F, 3F, 2F, 1F), PartPose.offsetAndRotation(3.5F, -4F, -4F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(102, 35).addBox(-1F, -1F, 0F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 5F, 10.5F, -0.6F, 0F, 0F)));
        p.put("tail_tip", p.get("tail").addOrReplaceChild("tail_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 3.5F, 0F, 0F, 0F)));
        p.put("nose_horn", p.get("head").addOrReplaceChild("nose_horn", CubeListBuilder.create().texOffs(78, 35).addBox(-1F, -6F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(0F, 0F, -10F, -0.4F, 0F, 0F)));
        p.put("nose_horn2", p.get("head").addOrReplaceChild("nose_horn2", CubeListBuilder.create().texOffs(0, 49).addBox(-1F, -3F, -1F, 2F, 3F, 2F), PartPose.offsetAndRotation(0F, -2F, -7F, -0.2F, 0F, 0F)));
        p.put("crys1", p.get("body").addOrReplaceChild("crys1", CubeListBuilder.create().texOffs(94, 35).addBox(-1F, -5F, -1F, 2F, 5F, 2F), PartPose.offsetAndRotation(-3F, -6F, -4F, 0F, 0F, 0.3F)));
        p.put("crys2", p.get("body").addOrReplaceChild("crys2", CubeListBuilder.create().texOffs(86, 35).addBox(-1F, -6F, -1F, 2F, 6F, 2F), PartPose.offsetAndRotation(3F, -6F, 2F, 0F, 0F, -0.3F)));
        p.put("crys3", p.get("body").addOrReplaceChild("crys3", CubeListBuilder.create().texOffs(114, 35).addBox(-1F, -4F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, -6F, 7F, 0.3F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createThunderBear() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -6F, -9F, 12F, 12F, 18F), PartPose.offsetAndRotation(0F, 11F, 0F, 0F, 0F, 0F)));
        p.put("leg_fl", p.get("root").addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(90, 0).addBox(-2.5F, 0F, -2.5F, 5F, 9F, 5F), PartPose.offsetAndRotation(-3.3F, 15F, -5.5F, 0F, 0F, 0F)));
        p.put("leg_fr", p.get("root").addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(0, 30).addBox(-2.5F, 0F, -2.5F, 5F, 9F, 5F), PartPose.offsetAndRotation(3.3F, 15F, -5.5F, 0F, 0F, 0F)));
        p.put("leg_bl", p.get("root").addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(20, 30).addBox(-2.5F, 0F, -2.5F, 5F, 9F, 5F), PartPose.offsetAndRotation(-3.3F, 15F, 5.5F, 0F, 0F, 0F)));
        p.put("leg_br", p.get("root").addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(40, 30).addBox(-2.5F, 0F, -2.5F, 5F, 9F, 5F), PartPose.offsetAndRotation(3.3F, 15F, 5.5F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(60, 0).addBox(-4F, -4F, -7F, 8F, 8F, 7F), PartPose.offsetAndRotation(0F, 9F, -9F, 0F, 0F, 0F)));
        p.put("snout", p.get("head").addOrReplaceChild("snout", CubeListBuilder.create().texOffs(68, 30).addBox(-2F, 0.5F, -10F, 4F, 3F, 3F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 44).addBox(-1.5F, 0F, -2.5F, 3F, 1F, 2F), PartPose.offsetAndRotation(0F, 3.5F, -7F, 0F, 0F, 0F)));
        p.put("ear_l", p.get("head").addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(10, 44).addBox(-1.5F, -2F, -0.5F, 3F, 2F, 1F), PartPose.offsetAndRotation(-3F, -4F, -3.5F, 0F, 0F, 0F)));
        p.put("ear_r", p.get("head").addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(18, 44).addBox(-1.5F, -2F, -0.5F, 3F, 2F, 1F), PartPose.offsetAndRotation(3F, -4F, -3.5F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(82, 30).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 3F), PartPose.offsetAndRotation(0F, 6.5F, 8.5F, -0.6F, 0F, 0F)));
        p.put("tail_tip", p.get("tail").addOrReplaceChild("tail_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 2.5F, 0F, 0F, 0F)));
        p.put("spike1", p.get("body").addOrReplaceChild("spike1", CubeListBuilder.create().texOffs(94, 30).addBox(-1F, -4F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, -6F, -5F, -0.3F, 0F, 0F)));
        p.put("spike2", p.get("body").addOrReplaceChild("spike2", CubeListBuilder.create().texOffs(60, 30).addBox(-1F, -5F, -1F, 2F, 5F, 2F), PartPose.offsetAndRotation(0F, -6F, 0F, -0.2F, 0F, 0F)));
        p.put("spike3", p.get("body").addOrReplaceChild("spike3", CubeListBuilder.create().texOffs(102, 30).addBox(-1F, -3F, -1F, 2F, 3F, 2F), PartPose.offsetAndRotation(0F, -6F, 5F, 0.2F, 0F, 0F)));
        p.put("spike4", p.get("body").addOrReplaceChild("spike4", CubeListBuilder.create().texOffs(110, 30).addBox(-1F, -3F, -1F, 2F, 3F, 2F), PartPose.offsetAndRotation(-4F, -6F, -2F, 0F, 0F, 0.4F)));
        p.put("spike5", p.get("body").addOrReplaceChild("spike5", CubeListBuilder.create().texOffs(118, 30).addBox(-1F, -3F, -1F, 2F, 3F, 2F), PartPose.offsetAndRotation(4F, -6F, -2F, 0F, 0F, -0.4F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createStoneTurtle() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(68, 0).addBox(-6F, -2.5F, -7F, 12F, 5F, 14F), PartPose.offsetAndRotation(0F, 19F, 0F, 0F, 0F, 0F)));
        p.put("leg_fl", p.get("root").addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(100, 23).addBox(-2F, 0F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-3.8F, 20F, -4F, 0F, 0F, 0F)));
        p.put("leg_fr", p.get("root").addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(0, 40).addBox(-2F, 0F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(3.8F, 20F, -4F, 0F, 0F, 0F)));
        p.put("leg_bl", p.get("root").addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(16, 40).addBox(-2F, 0F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(-3.8F, 20F, 4F, 0F, 0F, 0F)));
        p.put("leg_br", p.get("root").addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(32, 40).addBox(-2F, 0F, -2F, 4F, 4F, 4F), PartPose.offsetAndRotation(3.8F, 20F, 4F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(80, 23).addBox(-2.5F, -2F, -5F, 5F, 4F, 5F), PartPose.offsetAndRotation(0F, 19F, -7F, 0F, 0F, 0F)));
        p.put("snout", p.get("head").addOrReplaceChild("snout", CubeListBuilder.create().texOffs(58, 40).addBox(-1.5F, -0.5F, -7F, 3F, 2F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(68, 40).addBox(-1F, 0F, -1.5F, 2F, 1F, 1F), PartPose.offsetAndRotation(0F, 1.5F, -5F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(48, 40).addBox(-1F, -1F, 0F, 2F, 2F, 3F), PartPose.offsetAndRotation(0F, 18F, 6.5F, -0.6F, 0F, 0F)));
        p.put("tail_tip", p.get("tail").addOrReplaceChild("tail_tip", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 2.5F, 0F, 0F, 0F)));
        p.put("shell", p.get("body").addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-8F, -8F, -9F, 16F, 5F, 18F).texOffs(0, 23).addBox(-6F, -11F, -7F, 12F, 3F, 14F).texOffs(52, 23).addBox(-3F, -13F, -4F, 6F, 2F, 8F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createMountainApe() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(40, 0).addBox(-6F, -13F, -4F, 12F, 13F, 8F).texOffs(30, 24).addBox(-5F, -12F, -4.5F, 10F, 9F, 1F), PartPose.offsetAndRotation(0F, 12F, 0F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 24).addBox(-4F, -8F, -4F, 8F, 8F, 7F), PartPose.offsetAndRotation(0F, -1F, -2F, 0F, 0F, 0F)));
        p.put("brow", p.get("head").addOrReplaceChild("brow", CubeListBuilder.create().texOffs(0, 39).addBox(-4.5F, -7F, -4.6F, 9F, 2F, 1F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(100, 24).addBox(-3F, 0F, -2.5F, 6F, 2F, 4F), PartPose.offsetAndRotation(0F, -1.5F, -3F, 0F, 0F, 0F)));
        p.put("arm_l", p.get("root").addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -1F, -2.5F, 5F, 19F, 5F), PartPose.offsetAndRotation(-7.5F, 1F, 0F, 0F, 0F, 0F)));
        p.put("arm_r", p.get("root").addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(20, 0).addBox(-2.5F, -1F, -2.5F, 5F, 19F, 5F), PartPose.offsetAndRotation(7.5F, 1F, 0F, 0F, 0F, 0F)));
        p.put("fist_l", p.get("arm_l").addOrReplaceChild("fist_l", CubeListBuilder.create().texOffs(52, 24).addBox(-3F, 0F, -3F, 6F, 4F, 6F), PartPose.offsetAndRotation(0F, 17F, 0F, 0F, 0F, 0F)));
        p.put("fist_r", p.get("arm_r").addOrReplaceChild("fist_r", CubeListBuilder.create().texOffs(76, 24).addBox(-3F, 0F, -3F, 6F, 4F, 6F), PartPose.offsetAndRotation(0F, 17F, 0F, 0F, 0F, 0F)));
        p.put("leg_l", p.get("root").addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(80, 0).addBox(-2.5F, 0F, -2.5F, 5F, 12F, 5F), PartPose.offsetAndRotation(-3F, 12F, 0F, 0F, 0F, 0F)));
        p.put("leg_r", p.get("root").addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(100, 0).addBox(-2.5F, 0F, -2.5F, 5F, 12F, 5F), PartPose.offsetAndRotation(3F, 12F, 0F, 0F, 0F, 0F)));
        p.put("rune", p.get("body").addOrReplaceChild("rune", CubeListBuilder.create().texOffs(120, 24).addBox(-1F, -10F, -5F, 2F, 4F, 1F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createJadeSerpent() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -2.5F, -8F, 7F, 5F, 8F), PartPose.offsetAndRotation(0F, 19F, -24F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 24).addBox(-3F, 0F, -7F, 6F, 1F, 7F), PartPose.offsetAndRotation(0F, 2.5F, -1F, 0F, 0F, 0F)));
        p.put("horn_l", p.get("head").addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(26, 24).addBox(-0.5F, -1F, 0F, 1F, 1F, 5F), PartPose.offsetAndRotation(-2.5F, -2.5F, -1F, 0.5F, -0.3F, 0F)));
        p.put("horn_r", p.get("head").addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(38, 24).addBox(-0.5F, -1F, 0F, 1F, 1F, 5F), PartPose.offsetAndRotation(2.5F, -2.5F, -1F, 0.5F, 0.3F, 0F)));
        p.put("frill", p.get("head").addOrReplaceChild("frill", CubeListBuilder.create().texOffs(50, 24).addBox(-5F, -3F, 0F, 10F, 5F, 1F), PartPose.offsetAndRotation(0F, -1F, 0F, 0F, 0F, 0F)));
        p.put("seg0", p.get("root").addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(30, 0).addBox(-3F, -3F, 0F, 6F, 6F, 6F), PartPose.offsetAndRotation(0F, 21F, -24F, 0F, 0F, 0F)));
        p.put("seg1", p.get("root").addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(54, 0).addBox(-3F, -3F, 0F, 6F, 6F, 6F), PartPose.offsetAndRotation(0F, 21F, -18F, 0F, 0F, 0F)));
        p.put("seg2", p.get("root").addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(78, 0).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 6F), PartPose.offsetAndRotation(0F, 21.5F, -12F, 0F, 0F, 0F)));
        p.put("seg3", p.get("root").addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(100, 0).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 6F), PartPose.offsetAndRotation(0F, 21.5F, -6F, 0F, 0F, 0F)));
        p.put("seg4", p.get("root").addOrReplaceChild("seg4", CubeListBuilder.create().texOffs(0, 13).addBox(-2.5F, -2.5F, 0F, 5F, 5F, 6F), PartPose.offsetAndRotation(0F, 21.5F, 0F, 0F, 0F, 0F)));
        p.put("seg5", p.get("root").addOrReplaceChild("seg5", CubeListBuilder.create().texOffs(22, 13).addBox(-2F, -2F, 0F, 4F, 4F, 6F), PartPose.offsetAndRotation(0F, 22F, 6F, 0F, 0F, 0F)));
        p.put("seg6", p.get("root").addOrReplaceChild("seg6", CubeListBuilder.create().texOffs(42, 13).addBox(-2F, -2F, 0F, 4F, 4F, 6F), PartPose.offsetAndRotation(0F, 22F, 12F, 0F, 0F, 0F)));
        p.put("seg7", p.get("root").addOrReplaceChild("seg7", CubeListBuilder.create().texOffs(62, 13).addBox(-2F, -2F, 0F, 4F, 4F, 6F), PartPose.offsetAndRotation(0F, 22F, 18F, 0F, 0F, 0F)));
        p.put("seg8", p.get("root").addOrReplaceChild("seg8", CubeListBuilder.create().texOffs(82, 13).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F), PartPose.offsetAndRotation(0F, 22.5F, 24F, 0F, 0F, 0F)));
        p.put("seg9", p.get("root").addOrReplaceChild("seg9", CubeListBuilder.create().texOffs(100, 13).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 6F), PartPose.offsetAndRotation(0F, 22.5F, 30F, 0F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 32);
    }

    public static LayerDefinition createAbyssCentipede() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -2.5F, -5F, 6F, 5F, 5F), PartPose.offsetAndRotation(0F, 20F, -26F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(98, 19).addBox(-3F, 0F, -2F, 2F, 2F, 3F).texOffs(108, 19).addBox(1F, 0F, -2F, 2F, 2F, 3F), PartPose.offsetAndRotation(0F, 1.5F, -5F, 0F, 0F, 0F)));
        p.put("antenna_l", p.get("head").addOrReplaceChild("antenna_l", CubeListBuilder.create().texOffs(66, 19).addBox(-0.5F, -0.5F, -7F, 1F, 1F, 7F), PartPose.offsetAndRotation(-2F, -2.5F, -4F, 0.6F, -0.3F, 0F)));
        p.put("antenna_r", p.get("head").addOrReplaceChild("antenna_r", CubeListBuilder.create().texOffs(82, 19).addBox(-0.5F, -0.5F, -7F, 1F, 1F, 7F), PartPose.offsetAndRotation(2F, -2.5F, -4F, 0.6F, 0.3F, 0F)));
        p.put("seg0", p.get("root").addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(22, 0).addBox(-3F, -2.5F, 0F, 6F, 4F, 5F), PartPose.offsetAndRotation(0F, 21F, -26F, 0F, 0F, 0F)));
        p.put("legl0", p.get("seg0").addOrReplaceChild("legl0", CubeListBuilder.create().texOffs(0, 28).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(-3F, 0.5F, 2.5F, 0F, 0F, -0.6F)));
        p.put("legr0", p.get("seg0").addOrReplaceChild("legr0", CubeListBuilder.create().texOffs(14, 28).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(3F, 0.5F, 2.5F, 0F, 0F, 0.6F)));
        p.put("seg1", p.get("root").addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(44, 0).addBox(-3F, -2.5F, 0F, 6F, 4F, 5F), PartPose.offsetAndRotation(0F, 21F, -21.5F, 0F, 0F, 0F)));
        p.put("legl1", p.get("seg1").addOrReplaceChild("legl1", CubeListBuilder.create().texOffs(28, 28).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(-3F, 0.5F, 2.5F, 0F, 0F, -0.6F)));
        p.put("legr1", p.get("seg1").addOrReplaceChild("legr1", CubeListBuilder.create().texOffs(42, 28).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(3F, 0.5F, 2.5F, 0F, 0F, 0.6F)));
        p.put("seg2", p.get("root").addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(66, 0).addBox(-3F, -2.5F, 0F, 6F, 4F, 5F), PartPose.offsetAndRotation(0F, 21F, -17F, 0F, 0F, 0F)));
        p.put("legl2", p.get("seg2").addOrReplaceChild("legl2", CubeListBuilder.create().texOffs(56, 28).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(-3F, 0.5F, 2.5F, 0F, 0F, -0.6F)));
        p.put("legr2", p.get("seg2").addOrReplaceChild("legr2", CubeListBuilder.create().texOffs(70, 28).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(3F, 0.5F, 2.5F, 0F, 0F, 0.6F)));
        p.put("seg3", p.get("root").addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(88, 0).addBox(-3F, -2.5F, 0F, 6F, 4F, 5F), PartPose.offsetAndRotation(0F, 21F, -12.5F, 0F, 0F, 0F)));
        p.put("legl3", p.get("seg3").addOrReplaceChild("legl3", CubeListBuilder.create().texOffs(84, 28).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(-3F, 0.5F, 2.5F, 0F, 0F, -0.6F)));
        p.put("legr3", p.get("seg3").addOrReplaceChild("legr3", CubeListBuilder.create().texOffs(98, 28).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(3F, 0.5F, 2.5F, 0F, 0F, 0.6F)));
        p.put("seg4", p.get("root").addOrReplaceChild("seg4", CubeListBuilder.create().texOffs(0, 10).addBox(-3F, -2.5F, 0F, 6F, 4F, 5F), PartPose.offsetAndRotation(0F, 21F, -8F, 0F, 0F, 0F)));
        p.put("legl4", p.get("seg4").addOrReplaceChild("legl4", CubeListBuilder.create().texOffs(112, 28).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(-3F, 0.5F, 2.5F, 0F, 0F, -0.6F)));
        p.put("legr4", p.get("seg4").addOrReplaceChild("legr4", CubeListBuilder.create().texOffs(0, 30).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(3F, 0.5F, 2.5F, 0F, 0F, 0.6F)));
        p.put("seg5", p.get("root").addOrReplaceChild("seg5", CubeListBuilder.create().texOffs(22, 10).addBox(-3F, -2.5F, 0F, 6F, 4F, 5F), PartPose.offsetAndRotation(0F, 21F, -3.5F, 0F, 0F, 0F)));
        p.put("legl5", p.get("seg5").addOrReplaceChild("legl5", CubeListBuilder.create().texOffs(14, 30).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(-3F, 0.5F, 2.5F, 0F, 0F, -0.6F)));
        p.put("legr5", p.get("seg5").addOrReplaceChild("legr5", CubeListBuilder.create().texOffs(28, 30).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(3F, 0.5F, 2.5F, 0F, 0F, 0.6F)));
        p.put("seg6", p.get("root").addOrReplaceChild("seg6", CubeListBuilder.create().texOffs(44, 10).addBox(-3F, -2.5F, 0F, 6F, 4F, 5F), PartPose.offsetAndRotation(0F, 21F, 1F, 0F, 0F, 0F)));
        p.put("legl6", p.get("seg6").addOrReplaceChild("legl6", CubeListBuilder.create().texOffs(42, 30).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(-3F, 0.5F, 2.5F, 0F, 0F, -0.6F)));
        p.put("legr6", p.get("seg6").addOrReplaceChild("legr6", CubeListBuilder.create().texOffs(56, 30).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(3F, 0.5F, 2.5F, 0F, 0F, 0.6F)));
        p.put("seg7", p.get("root").addOrReplaceChild("seg7", CubeListBuilder.create().texOffs(66, 10).addBox(-3F, -2.5F, 0F, 6F, 4F, 5F), PartPose.offsetAndRotation(0F, 21F, 5.5F, 0F, 0F, 0F)));
        p.put("legl7", p.get("seg7").addOrReplaceChild("legl7", CubeListBuilder.create().texOffs(70, 30).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(-3F, 0.5F, 2.5F, 0F, 0F, -0.6F)));
        p.put("legr7", p.get("seg7").addOrReplaceChild("legr7", CubeListBuilder.create().texOffs(84, 30).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(3F, 0.5F, 2.5F, 0F, 0F, 0.6F)));
        p.put("seg8", p.get("root").addOrReplaceChild("seg8", CubeListBuilder.create().texOffs(88, 10).addBox(-3F, -2.5F, 0F, 6F, 4F, 5F), PartPose.offsetAndRotation(0F, 21F, 10F, 0F, 0F, 0F)));
        p.put("legl8", p.get("seg8").addOrReplaceChild("legl8", CubeListBuilder.create().texOffs(98, 30).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(-3F, 0.5F, 2.5F, 0F, 0F, -0.6F)));
        p.put("legr8", p.get("seg8").addOrReplaceChild("legr8", CubeListBuilder.create().texOffs(112, 30).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(3F, 0.5F, 2.5F, 0F, 0F, 0.6F)));
        p.put("seg9", p.get("root").addOrReplaceChild("seg9", CubeListBuilder.create().texOffs(0, 19).addBox(-3F, -2.5F, 0F, 6F, 4F, 5F), PartPose.offsetAndRotation(0F, 21F, 14.5F, 0F, 0F, 0F)));
        p.put("legl9", p.get("seg9").addOrReplaceChild("legl9", CubeListBuilder.create().texOffs(0, 32).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(-3F, 0.5F, 2.5F, 0F, 0F, -0.6F)));
        p.put("legr9", p.get("seg9").addOrReplaceChild("legr9", CubeListBuilder.create().texOffs(14, 32).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(3F, 0.5F, 2.5F, 0F, 0F, 0.6F)));
        p.put("seg10", p.get("root").addOrReplaceChild("seg10", CubeListBuilder.create().texOffs(22, 19).addBox(-3F, -2.5F, 0F, 6F, 4F, 5F), PartPose.offsetAndRotation(0F, 21F, 19F, 0F, 0F, 0F)));
        p.put("legl10", p.get("seg10").addOrReplaceChild("legl10", CubeListBuilder.create().texOffs(28, 32).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(-3F, 0.5F, 2.5F, 0F, 0F, -0.6F)));
        p.put("legr10", p.get("seg10").addOrReplaceChild("legr10", CubeListBuilder.create().texOffs(42, 32).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(3F, 0.5F, 2.5F, 0F, 0F, 0.6F)));
        p.put("seg11", p.get("root").addOrReplaceChild("seg11", CubeListBuilder.create().texOffs(44, 19).addBox(-3F, -2.5F, 0F, 6F, 4F, 5F), PartPose.offsetAndRotation(0F, 21F, 23.5F, 0F, 0F, 0F)));
        p.put("legl11", p.get("seg11").addOrReplaceChild("legl11", CubeListBuilder.create().texOffs(56, 32).addBox(-6F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(-3F, 0.5F, 2.5F, 0F, 0F, -0.6F)));
        p.put("legr11", p.get("seg11").addOrReplaceChild("legr11", CubeListBuilder.create().texOffs(70, 32).addBox(0F, -0.5F, -0.5F, 6F, 1F, 1F), PartPose.offsetAndRotation(3F, 0.5F, 2.5F, 0F, 0F, 0.6F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createGhostSpider() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(50, 0).addBox(-4F, -3F, -4F, 8F, 6F, 8F), PartPose.offsetAndRotation(0F, 15F, 0F, 0F, 0F, 0F)));
        p.put("abdomen", p.get("root").addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -5F, 0F, 12F, 9F, 13F), PartPose.offsetAndRotation(0F, 14F, 4F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(82, 0).addBox(-4F, -3.5F, -7F, 8F, 7F, 7F), PartPose.offsetAndRotation(0F, 15F, -4F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(112, 0).addBox(-3F, 0F, -2F, 2F, 3F, 2F).texOffs(120, 0).addBox(1F, 0F, -2F, 2F, 3F, 2F), PartPose.offsetAndRotation(0F, 2F, -7F, 0F, 0F, 0F)));
        p.put("leg_l0", p.get("root").addOrReplaceChild("leg_l0", CubeListBuilder.create().texOffs(0, 22).addBox(-15F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(-4F, 15F, -2.5F, 0F, 0F, 0F)));
        p.put("leg_r0", p.get("root").addOrReplaceChild("leg_r0", CubeListBuilder.create().texOffs(34, 22).addBox(0F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(4F, 15F, -2.5F, 0F, 0F, 0F)));
        p.put("leg_l1", p.get("root").addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(68, 22).addBox(-15F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(-4F, 15F, -0.8F, 0F, 0F, 0F)));
        p.put("leg_r1", p.get("root").addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(0, 26).addBox(0F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(4F, 15F, -0.8F, 0F, 0F, 0F)));
        p.put("leg_l2", p.get("root").addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(34, 26).addBox(-15F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(-4F, 15F, 0.9F, 0F, 0F, 0F)));
        p.put("leg_r2", p.get("root").addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(68, 26).addBox(0F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(4F, 15F, 0.9F, 0F, 0F, 0F)));
        p.put("leg_l3", p.get("root").addOrReplaceChild("leg_l3", CubeListBuilder.create().texOffs(0, 30).addBox(-15F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(-4F, 15F, 2.6F, 0F, 0F, 0F)));
        p.put("leg_r3", p.get("root").addOrReplaceChild("leg_r3", CubeListBuilder.create().texOffs(34, 30).addBox(0F, -1F, -1F, 15F, 2F, 2F), PartPose.offsetAndRotation(4F, 15F, 2.6F, 0F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createBloodScorpion() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5F, -3F, -6F, 10F, 5F, 12F), PartPose.offsetAndRotation(0F, 18F, 0F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(80, 0).addBox(-3F, -2.5F, -4F, 6F, 4F, 4F), PartPose.offsetAndRotation(0F, 18F, -6F, 0F, 0F, 0F)));
        p.put("claw_l", p.get("root").addOrReplaceChild("claw_l", CubeListBuilder.create().texOffs(44, 0).addBox(-1F, -1F, -7F, 2F, 2F, 7F), PartPose.offsetAndRotation(-4F, 18F, -7F, 0F, 0.5F, 0F)));
        p.put("claw_r", p.get("root").addOrReplaceChild("claw_r", CubeListBuilder.create().texOffs(62, 0).addBox(-1F, -1F, -7F, 2F, 2F, 7F), PartPose.offsetAndRotation(4F, 18F, -7F, 0F, -0.5F, 0F)));
        p.put("pincer_l", p.get("claw_l").addOrReplaceChild("pincer_l", CubeListBuilder.create().texOffs(100, 0).addBox(-2F, -1.5F, -5F, 4F, 3F, 5F), PartPose.offsetAndRotation(0F, 0F, -7F, 0F, 0F, 0F)));
        p.put("pincer_r", p.get("claw_r").addOrReplaceChild("pincer_r", CubeListBuilder.create().texOffs(0, 17).addBox(-2F, -1.5F, -5F, 4F, 3F, 5F), PartPose.offsetAndRotation(0F, 0F, -7F, 0F, 0F, 0F)));
        p.put("tail0", p.get("root").addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(18, 17).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F), PartPose.offsetAndRotation(0F, 16F, 6F, 0.6F, 0F, 0F)));
        p.put("tail1", p.get("tail0").addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(32, 17).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F), PartPose.offsetAndRotation(0F, 0F, 4F, 0.5F, 0F, 0F)));
        p.put("tail2", p.get("tail1").addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(46, 17).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F), PartPose.offsetAndRotation(0F, 0F, 4F, 0.5F, 0F, 0F)));
        p.put("tail3", p.get("tail2").addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(60, 17).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 4F), PartPose.offsetAndRotation(0F, 0F, 4F, 0.6F, 0F, 0F)));
        p.put("stinger", p.get("tail3").addOrReplaceChild("stinger", CubeListBuilder.create().texOffs(74, 17).addBox(-1F, -1F, 0F, 2F, 2F, 4F), PartPose.offsetAndRotation(0F, 0F, 4F, 0.9F, 0F, 0F)));
        p.put("leg_l0", p.get("root").addOrReplaceChild("leg_l0", CubeListBuilder.create().texOffs(86, 17).addBox(-10F, -1F, -1F, 10F, 2F, 2F), PartPose.offsetAndRotation(-5F, 18F, -3F, 0F, 0F, 0F)));
        p.put("leg_r0", p.get("root").addOrReplaceChild("leg_r0", CubeListBuilder.create().texOffs(0, 25).addBox(0F, -1F, -1F, 10F, 2F, 2F), PartPose.offsetAndRotation(5F, 18F, -3F, 0F, 0F, 0F)));
        p.put("leg_l1", p.get("root").addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(24, 25).addBox(-10F, -1F, -1F, 10F, 2F, 2F), PartPose.offsetAndRotation(-5F, 18F, -0.5F, 0F, 0F, 0F)));
        p.put("leg_r1", p.get("root").addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(48, 25).addBox(0F, -1F, -1F, 10F, 2F, 2F), PartPose.offsetAndRotation(5F, 18F, -0.5F, 0F, 0F, 0F)));
        p.put("leg_l2", p.get("root").addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(72, 25).addBox(-10F, -1F, -1F, 10F, 2F, 2F), PartPose.offsetAndRotation(-5F, 18F, 2F, 0F, 0F, 0F)));
        p.put("leg_r2", p.get("root").addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(96, 25).addBox(0F, -1F, -1F, 10F, 2F, 2F), PartPose.offsetAndRotation(5F, 18F, 2F, 0F, 0F, 0F)));
        p.put("leg_l3", p.get("root").addOrReplaceChild("leg_l3", CubeListBuilder.create().texOffs(0, 29).addBox(-10F, -1F, -1F, 10F, 2F, 2F), PartPose.offsetAndRotation(-5F, 18F, 4.5F, 0F, 0F, 0F)));
        p.put("leg_r3", p.get("root").addOrReplaceChild("leg_r3", CubeListBuilder.create().texOffs(24, 29).addBox(0F, -1F, -1F, 10F, 2F, 2F), PartPose.offsetAndRotation(5F, 18F, 4.5F, 0F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createFlameCrane() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3F, -3F, -5F, 6F, 6F, 10F), PartPose.offsetAndRotation(0F, 11F, 0F, 0F, 0F, 0F)));
        p.put("neck", p.get("root").addOrReplaceChild("neck", CubeListBuilder.create().texOffs(32, 0).addBox(-1.5F, -8F, -1.5F, 3F, 8F, 3F), PartPose.offsetAndRotation(0F, 9F, -4F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(52, 0).addBox(-2F, -4F, -3.5F, 4F, 4F, 5F), PartPose.offsetAndRotation(0F, 1F, -5F, 0F, 0F, 0F)));
        p.put("beak", p.get("head").addOrReplaceChild("beak", CubeListBuilder.create().texOffs(68, 16).addBox(-1F, -1F, -6F, 2F, 2F, 6F), PartPose.offsetAndRotation(0F, -2F, -3.5F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(44, 25).addBox(-0.5F, 0F, -5F, 1F, 1F, 5F), PartPose.offsetAndRotation(0F, -1F, -3.5F, 0F, 0F, 0F)));
        p.put("wing_l", p.get("root").addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(70, 0).addBox(-11F, 0F, -2F, 11F, 1F, 8F), PartPose.offsetAndRotation(-3F, 9F, -2F, 0F, 0F, 0F)));
        p.put("wing_l_tip", p.get("wing_l").addOrReplaceChild("wing_l_tip", CubeListBuilder.create().texOffs(84, 16).addBox(-10F, 0F, -1F, 10F, 1F, 7F), PartPose.offsetAndRotation(-11F, 0F, 0F, 0F, 0F, 0F)));
        p.put("wing_r", p.get("root").addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 16).addBox(0F, 0F, -2F, 11F, 1F, 8F), PartPose.offsetAndRotation(3F, 9F, -2F, 0F, 0F, 0F)));
        p.put("wing_r_tip", p.get("wing_r").addOrReplaceChild("wing_r_tip", CubeListBuilder.create().texOffs(0, 25).addBox(0F, 0F, -1F, 10F, 1F, 7F), PartPose.offsetAndRotation(11F, 0F, 0F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(38, 16).addBox(-3.5F, 0F, 0F, 7F, 1F, 8F), PartPose.offsetAndRotation(0F, 10F, 4F, -0.2F, 0F, 0F)));
        p.put("leg_l", p.get("root").addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(44, 0).addBox(-0.5F, 0F, -0.5F, 1F, 10F, 1F).texOffs(56, 25).addBox(-1.5F, 9F, -2F, 3F, 1F, 3F), PartPose.offsetAndRotation(-1.5F, 14F, 1F, 0F, 0F, 0F)));
        p.put("leg_r", p.get("root").addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(48, 0).addBox(-0.5F, 0F, -0.5F, 1F, 10F, 1F).texOffs(68, 25).addBox(-1.5F, 9F, -2F, 3F, 1F, 3F), PartPose.offsetAndRotation(1.5F, 14F, 1F, 0F, 0F, 0F)));
        p.put("crest", p.get("head").addOrReplaceChild("crest", CubeListBuilder.create().texOffs(34, 25).addBox(-0.5F, -3F, -1F, 1F, 3F, 4F), PartPose.offsetAndRotation(0F, -4F, 0F, 0.6F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createStormEagle() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.5F, -5.5F, 7F, 7F, 11F), PartPose.offsetAndRotation(0F, 15F, 0F, 0F, 0F, 0F)));
        p.put("neck", p.get("root").addOrReplaceChild("neck", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 12.5F, -4.5F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(36, 0).addBox(-2.5F, -5F, -4F, 5F, 5F, 6F), PartPose.offsetAndRotation(0F, 12.5F, -5.5F, 0F, 0F, 0F)));
        p.put("beak", p.get("head").addOrReplaceChild("beak", CubeListBuilder.create().texOffs(40, 28).addBox(-1F, -1F, -3F, 2F, 2F, 3F), PartPose.offsetAndRotation(0F, -2.5F, -4F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(90, 28).addBox(-0.5F, 0F, -2F, 1F, 1F, 2F), PartPose.offsetAndRotation(0F, -1.5F, -4F, 0F, 0F, 0F)));
        p.put("wing_l", p.get("root").addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(58, 0).addBox(-14F, 0F, -2F, 14F, 1F, 9F), PartPose.offsetAndRotation(-3.5F, 12.5F, -2F, 0F, 0F, 0F)));
        p.put("wing_l_tip", p.get("wing_l").addOrReplaceChild("wing_l_tip", CubeListBuilder.create().texOffs(46, 18).addBox(-12F, 0F, -1F, 12F, 1F, 8F), PartPose.offsetAndRotation(-14F, 0F, 0F, 0F, 0F, 0F)));
        p.put("wing_r", p.get("root").addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 18).addBox(0F, 0F, -2F, 14F, 1F, 9F), PartPose.offsetAndRotation(3.5F, 12.5F, -2F, 0F, 0F, 0F)));
        p.put("wing_r_tip", p.get("wing_r").addOrReplaceChild("wing_r_tip", CubeListBuilder.create().texOffs(86, 18).addBox(0F, 0F, -1F, 12F, 1F, 8F), PartPose.offsetAndRotation(14F, 0F, 0F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 28).addBox(-4F, 0F, 0F, 8F, 1F, 8F), PartPose.offsetAndRotation(0F, 14F, 4.5F, -0.2F, 0F, 0F)));
        p.put("leg_l", p.get("root").addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(32, 28).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F).texOffs(66, 28).addBox(-1.5F, 4F, -2F, 3F, 1F, 3F), PartPose.offsetAndRotation(-1.5F, 19F, 1F, 0F, 0F, 0F)));
        p.put("leg_r", p.get("root").addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(36, 28).addBox(-0.5F, 0F, -0.5F, 1F, 5F, 1F).texOffs(78, 28).addBox(-1.5F, 4F, -2F, 3F, 1F, 3F), PartPose.offsetAndRotation(1.5F, 19F, 1F, 0F, 0F, 0F)));
        p.put("crown", p.get("head").addOrReplaceChild("crown", CubeListBuilder.create().texOffs(50, 28).addBox(-2F, -1F, -2F, 4F, 1F, 4F), PartPose.offsetAndRotation(0F, -5F, 0F, 0F, 0F, 0F)));
        return LayerDefinition.create(mesh, 128, 64);
    }

    public static LayerDefinition createFrostOwl() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        java.util.Map<String, PartDefinition> p = new java.util.HashMap<>();
        p.put("root", root);
        p.put("body", p.get("root").addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -4.5F, -4F, 8F, 9F, 8F), PartPose.offsetAndRotation(0F, 16F, 0F, 0F, 0F, 0F)));
        p.put("neck", p.get("root").addOrReplaceChild("neck", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 12.5F, -3F, 0F, 0F, 0F)));
        p.put("head", p.get("root").addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 0).addBox(-4F, -7F, -4.5F, 8F, 7F, 7F), PartPose.offsetAndRotation(0F, 12.5F, -4F, 0F, 0F, 0F)));
        p.put("beak", p.get("head").addOrReplaceChild("beak", CubeListBuilder.create().texOffs(114, 17).addBox(-1F, -1F, -2F, 2F, 2F, 2F), PartPose.offsetAndRotation(0F, -3.5F, -4.5F, 0F, 0F, 0F)));
        p.put("jaw", p.get("head").addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(36, 26).addBox(-0.5F, 0F, -1F, 1F, 1F, 1F), PartPose.offsetAndRotation(0F, -2.5F, -4.5F, 0F, 0F, 0F)));
        p.put("wing_l", p.get("root").addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(62, 0).addBox(-10F, 0F, -2F, 10F, 1F, 8F), PartPose.offsetAndRotation(-4F, 12.5F, -2F, 0F, 0F, 0F)));
        p.put("wing_l_tip", p.get("wing_l").addOrReplaceChild("wing_l_tip", CubeListBuilder.create().texOffs(36, 17).addBox(-8F, 0F, -1F, 8F, 1F, 6F), PartPose.offsetAndRotation(-10F, 0F, 0F, 0F, 0F, 0F)));
        p.put("wing_r", p.get("root").addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 17).addBox(0F, 0F, -2F, 10F, 1F, 8F), PartPose.offsetAndRotation(4F, 12.5F, -2F, 0F, 0F, 0F)));
        p.put("wing_r_tip", p.get("wing_r").addOrReplaceChild("wing_r_tip", CubeListBuilder.create().texOffs(64, 17).addBox(0F, 0F, -1F, 8F, 1F, 6F), PartPose.offsetAndRotation(10F, 0F, 0F, 0F, 0F, 0F)));
        p.put("tail", p.get("root").addOrReplaceChild("tail", CubeListBuilder.create().texOffs(92, 17).addBox(-3F, 0F, 0F, 6F, 1F, 5F), PartPose.offsetAndRotation(0F, 15F, 3F, -0.2F, 0F, 0F)));
        p.put("leg_l", p.get("root").addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(122, 17).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F).texOffs(0, 26).addBox(-1.5F, 2F, -2F, 3F, 1F, 3F), PartPose.offsetAndRotation(-1.5F, 21F, 1F, 0F, 0F, 0F)));
        p.put("leg_r", p.get("root").addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(12, 26).addBox(-0.5F, 0F, -0.5F, 1F, 3F, 1F).texOffs(16, 26).addBox(-1.5F, 2F, -2F, 3F, 1F, 3F), PartPose.offsetAndRotation(1.5F, 21F, 1F, 0F, 0F, 0F)));
        p.put("tuft_l", p.get("head").addOrReplaceChild("tuft_l", CubeListBuilder.create().texOffs(28, 26).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F), PartPose.offsetAndRotation(-3F, -7F, 0F, 0F, 0F, -0.3F)));
        p.put("tuft_r", p.get("head").addOrReplaceChild("tuft_r", CubeListBuilder.create().texOffs(32, 26).addBox(-0.5F, -2F, -0.5F, 1F, 2F, 1F), PartPose.offsetAndRotation(3F, -7F, 0F, 0F, 0F, 0.3F)));
        return LayerDefinition.create(mesh, 128, 32);
    }

    /** Диспетчер по id вида. */
    public static LayerDefinition create(String id) {
        return switch (id) {
            case "moon_rabbit" -> createMoonRabbit();
            case "moon_wolf" -> createMoonWolf();
            case "flame_tiger" -> createFlameTiger();
            case "shadow_leopard" -> createShadowLeopard();
            case "blaze_lion" -> createBlazeLion();
            case "spirit_fox" -> createSpiritFox();
            case "mist_deer" -> createMistDeer();
            case "iron_boar" -> createIronBoar();
            case "rock_bull" -> createRockBull();
            case "crystal_rhino" -> createCrystalRhino();
            case "thunder_bear" -> createThunderBear();
            case "stone_turtle" -> createStoneTurtle();
            case "mountain_ape" -> createMountainApe();
            case "jade_serpent" -> createJadeSerpent();
            case "abyss_centipede" -> createAbyssCentipede();
            case "ghost_spider" -> createGhostSpider();
            case "blood_scorpion" -> createBloodScorpion();
            case "flame_crane" -> createFlameCrane();
            case "storm_eagle" -> createStormEagle();
            case "frost_owl" -> createFrostOwl();
            default -> createMoonWolf();
        };
    }
}
