package com.soulcontinent.soul;

public enum SoulBoneType {
    HEAD("head"),
    TORSO("torso"),
    LEFT_ARM("left_arm"),
    RIGHT_ARM("right_arm"),
    LEFT_LEG("left_leg"),
    RIGHT_LEG("right_leg"),
    EXTERNAL("external");

    public final String id;

    SoulBoneType(String id) {
        this.id = id;
    }

    public static SoulBoneType byId(String id) {
        for (SoulBoneType t : values()) if (t.id.equals(id)) return t;
        return null;
    }
}
