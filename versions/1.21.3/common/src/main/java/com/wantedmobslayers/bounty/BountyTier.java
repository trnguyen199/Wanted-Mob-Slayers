package com.wantedmobslayers.bounty;

import net.minecraft.ChatFormatting;
import net.minecraft.util.StringRepresentable;

/**
 * Difficulty and reward tier for a bounty contract.
 */
public enum BountyTier implements StringRepresentable {
    COMMON("common", ChatFormatting.GREEN, 0x55FF55),
    UNCOMMON("uncommon", ChatFormatting.AQUA, 0x55FFFF),
    RARE("rare", ChatFormatting.LIGHT_PURPLE, 0xFF55FF),
    LEGENDARY("legendary", ChatFormatting.GOLD, 0xFFAA00);

    private final String id;
    private final ChatFormatting formatting;
    private final int colorRgb;

    BountyTier(String id, ChatFormatting formatting, int colorRgb) {
        this.id = id;
        this.formatting = formatting;
        this.colorRgb = colorRgb;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public ChatFormatting getFormatting() {
        return formatting;
    }

    public int getColorRgb() {
        return colorRgb;
    }

    public String getTranslationKey() {
        return "bounty.wantedmobslayers.tier." + id;
    }

    public static BountyTier fromString(String value) {
        if (value == null) {
            return COMMON;
        }
        for (BountyTier tier : values()) {
            if (tier.name().equalsIgnoreCase(value) || tier.id.equalsIgnoreCase(value)) {
                return tier;
            }
        }
        return COMMON;
    }
}
