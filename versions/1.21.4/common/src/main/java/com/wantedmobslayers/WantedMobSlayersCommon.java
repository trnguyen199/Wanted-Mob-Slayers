package com.wantedmobslayers;

import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.platform.Services;

/**
 * Common initialization entrypoint called by Fabric, NeoForge, and Forge adapters.
 */
public final class WantedMobSlayersCommon {
    private WantedMobSlayersCommon() {
    }

    public static void init() {
        ModConfigManager.load();
        Constants.LOG.info("{} initialized on {} ({})",
                Constants.MOD_NAME, Services.PLATFORM.getPlatformName(), Services.PLATFORM.getEnvironmentName());
    }
}
