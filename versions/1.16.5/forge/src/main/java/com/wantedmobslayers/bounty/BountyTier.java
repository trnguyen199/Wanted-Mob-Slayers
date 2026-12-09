package com.wantedmobslayers.bounty;

import net.minecraft.util.IStringSerializable;
import net.minecraft.util.text.TextFormatting;

/**
 * Difficulty and reward tier for a bounty contract.
 */
public enum BountyTier implements IStringSerializable {
    COMMON("common", TextFormatting.GREEN, 0x55FF55),
    UNCOMMON("uncommon", TextFormatting.AQUA, 0x55FFFF),
    RARE("rare", TextFormatting.LIGHT_PURPLE, 0xFF55FF),
    LEGENDARY("legendary", TextFormatting.GOLD, 0xFFAA00);

    private final String id;
    private final TextFormatting formatting;
    private final int colorRgb;

    BountyTier(String id, TextFormatting formatting, int colorRgb) {
        this.id = id;
        this.formatting = formatting;
        this.colorRgb = colorRgb;
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public TextFormatting getFormatting() {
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
