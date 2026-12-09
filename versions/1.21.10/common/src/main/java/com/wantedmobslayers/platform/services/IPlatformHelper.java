package com.wantedmobslayers.platform.services;

import com.wantedmobslayers.block.BountyBoardBlockEntity;
import com.wantedmobslayers.bounty.BountyBoardAction;
import com.wantedmobslayers.bounty.BountyBoardOpenData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

/**
 * Loader abstraction implemented separately by Fabric, NeoForge, and Forge.
 */
public interface IPlatformHelper {
    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    default String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }

    Path getConfigDir();

    void openBountyBoardScreen(ServerPlayer player, BountyBoardBlockEntity board);

    void sendBoardSyncToPlayer(ServerPlayer player, BountyBoardOpenData openData);

    void sendBoardActionToServer(BlockPos boardPos, BountyBoardAction action, int index);
}
