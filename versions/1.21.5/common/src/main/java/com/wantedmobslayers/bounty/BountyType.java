package com.wantedmobslayers.bounty;

import net.minecraft.util.StringRepresentable;

/**
 * Supported bounty contract mechanics.
 */
public enum BountyType implements StringRepresentable {
    HUNT_PACK("hunt_pack"),
    WANTED_ELITE("wanted_elite");

    private final String id;

    BountyType(String id) {
        this.id = id;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public String getTranslationKey() {
        return "bounty.wantedmobslayers.type." + id;
    }

    public static BountyType fromString(String value) {
        if (value == null) {
            return HUNT_PACK;
        }
        for (BountyType type : values()) {
            if (type.name().equalsIgnoreCase(value) || type.id.equalsIgnoreCase(value)) {
                return type;
            }
        }
        return HUNT_PACK;
    }
}
