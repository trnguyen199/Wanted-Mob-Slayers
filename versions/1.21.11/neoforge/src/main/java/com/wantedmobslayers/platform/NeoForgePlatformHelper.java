package com.wantedmobslayers.platform;

import com.wantedmobslayers.block.BountyBoardBlockEntity;
import com.wantedmobslayers.bounty.BountyBoardAction;
import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.neoforge.NeoForgeNetworking;
import com.wantedmobslayers.platform.services.IPlatformHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;

import java.nio.file.Path;

/**
 * NeoForge implementation of {@link IPlatformHelper}.
 */
public class NeoForgePlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.getCurrent().isProduction();
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void openBountyBoardScreen(ServerPlayer player, BountyBoardBlockEntity board) {
        player.openMenu(board, buf -> BountyBoardOpenData.STREAM_CODEC.encode(buf, board.createOpenData()));
    }

    @Override
    public void sendBoardSyncToPlayer(ServerPlayer player, BountyBoardOpenData openData) {
        PacketDistributor.sendToPlayer(player, new NeoForgeNetworking.BoardSyncPayload(openData));
    }

    @Override
    public void sendBoardActionToServer(BlockPos boardPos, BountyBoardAction action, int index) {
        ClientPacketDistributor.sendToServer(new NeoForgeNetworking.BoardActionPayload(boardPos, action, index));
    }
}
