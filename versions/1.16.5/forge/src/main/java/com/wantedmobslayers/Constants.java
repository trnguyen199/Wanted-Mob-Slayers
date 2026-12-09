package com.wantedmobslayers;

import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Shared mod identifiers and logging utilities for Minecraft 1.16.5 Forge.
 */
public final class Constants {
    public static final String MOD_ID = "wantedmobslayers";
    public static final String MOD_NAME = "Wanted Mob Slayers";
    public static final Logger LOG = LogManager.getLogger(MOD_NAME);

    private Constants() {
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
