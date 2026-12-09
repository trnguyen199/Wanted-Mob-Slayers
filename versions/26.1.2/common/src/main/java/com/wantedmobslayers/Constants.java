package com.wantedmobslayers;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shared constants for Wanted Mob Slayers across all loaders.
 */
public final class Constants {
    public static final String MOD_ID = "wantedmobslayers";
    public static final String MOD_NAME = "Wanted Mob Slayers";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);

    private Constants() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
