package com.soulcontinent.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

/**
 * Позы мастера души (через расширяемые позы рук Forge): каст одной рукой, двумя руками, руки к небу,
 * удар сверху, ритуал пробуждения, медитация в позе лотоса.
 */
public final class ClientPoses {
    private ClientPoses() {}

    /** Вызывается при загрузке клиента: позы должны быть созданы до первого рендера игрока. */
    public static void init() {}

    public static final HumanoidModel.ArmPose ONE_HAND = HumanoidModel.ArmPose.create("SOULCONTINENT_ONE_HAND", false, (model, entity, arm) -> {
        if (arm == HumanoidArm.RIGHT) {
            model.rightArm.xRot = -1.45F + model.head.xRot;
            model.rightArm.yRot = model.head.yRot - 0.1F;
            model.rightArm.zRot = 0;
        }
    });

    public static final HumanoidModel.ArmPose BOTH_HANDS = HumanoidModel.ArmPose.create("SOULCONTINENT_BOTH_HANDS", true, (model, entity, arm) -> {
        if (arm == HumanoidArm.RIGHT) {
            model.rightArm.xRot = -1.35F + model.head.xRot * 0.5F;
            model.rightArm.yRot = -0.35F + model.head.yRot;
            model.rightArm.zRot = 0.1F;
        } else {
            model.leftArm.xRot = -1.35F + model.head.xRot * 0.5F;
            model.leftArm.yRot = 0.35F + model.head.yRot;
            model.leftArm.zRot = -0.1F;
        }
    });

    public static final HumanoidModel.ArmPose ARMS_UP = HumanoidModel.ArmPose.create("SOULCONTINENT_ARMS_UP", true, (model, entity, arm) -> {
        float sway = Mth.sin(entity.tickCount * 0.2F) * 0.05F;
        if (arm == HumanoidArm.RIGHT) {
            model.rightArm.xRot = -2.9F + sway;
            model.rightArm.zRot = 0.25F;
        } else {
            model.leftArm.xRot = -2.9F - sway;
            model.leftArm.zRot = -0.25F;
        }
    });

    public static final HumanoidModel.ArmPose SMASH = HumanoidModel.ArmPose.create("SOULCONTINENT_SMASH", true, (model, entity, arm) -> {
        float a = model.attackTime > 0 ? Mth.sin(model.attackTime * Mth.PI) : 0.6F;
        if (arm == HumanoidArm.RIGHT) {
            model.rightArm.xRot = -2.6F + a * 2.2F;
            model.rightArm.zRot = 0.15F;
        } else {
            model.leftArm.xRot = -2.4F + a * 2.0F;
            model.leftArm.zRot = -0.15F;
        }
    });

    public static final HumanoidModel.ArmPose AWAKEN = HumanoidModel.ArmPose.create("SOULCONTINENT_AWAKEN", true, (model, entity, arm) -> {
        float pulse = Mth.sin(entity.tickCount * 0.15F) * 0.08F;
        if (arm == HumanoidArm.RIGHT) {
            model.rightArm.xRot = -2.5F + pulse;
            model.rightArm.zRot = 0.75F;
        } else {
            model.leftArm.xRot = -2.5F + pulse;
            model.leftArm.zRot = -0.75F;
        }
        model.head.xRot = -0.5F;
    });

    public static final HumanoidModel.ArmPose MEDITATE = HumanoidModel.ArmPose.create("SOULCONTINENT_MEDITATE", true, (model, entity, arm) -> {
        if (arm == HumanoidArm.RIGHT) {
            model.rightArm.xRot = -0.85F;
            model.rightArm.yRot = -0.25F;
            model.rightArm.zRot = 0.35F;
            // Поза лотоса: ноги скрещены перед собой
            model.rightLeg.xRot = -1.45F;
            model.rightLeg.yRot = 0.45F;
            model.rightLeg.zRot = 0.1F;
            model.leftLeg.xRot = -1.45F;
            model.leftLeg.yRot = -0.45F;
            model.leftLeg.zRot = -0.1F;
        } else {
            model.leftArm.xRot = -0.85F;
            model.leftArm.yRot = 0.25F;
            model.leftArm.zRot = -0.35F;
        }
    });

    public static HumanoidModel.ArmPose byIndex(int i) {
        return switch (i) {
            case 0 -> ONE_HAND;
            case 1 -> BOTH_HANDS;
            case 2 -> ARMS_UP;
            case 3 -> SMASH;
            case 4 -> AWAKEN;
            default -> null;
        };
    }
}
