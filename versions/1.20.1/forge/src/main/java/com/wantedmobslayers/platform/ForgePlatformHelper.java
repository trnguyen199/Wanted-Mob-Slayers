package com.wantedmobslayers.platform;

import com.wantedmobslayers.block.BountyBoardBlockEntity;
import com.wantedmobslayers.bounty.BountyBoardAction;
import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.forge.ForgeNetworking;
import com.wantedmobslayers.platform.services.IPlatformHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PacketDistributor;

import java.nio.file.Path;

/**
 * Forge 1.20.1 implementation of {@link IPlatformHelper}.
 */
public class ForgePlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() {
        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.isProduction();
    }

    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void openBountyBoardScreen(ServerPlayer player, BountyBoardBlockEntity board) {
        NetworkHooks.openScreen(player, board, buf -> board.createOpenData().encode(buf));
    }

    @Override
    public void sendBoardSyncToPlayer(ServerPlayer player, BountyBoardOpenData openData) {
        ForgeNetworking.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new ForgeNetworking.BoardSyncPacket(openData)
        );
    }

    @Override
    public void sendBoardActionToServer(BlockPos boardPos, BountyBoardAction action, int index) {
        ForgeNetworking.CHANNEL.sendToServer(new ForgeNetworking.BoardActionPacket(boardPos, action, index));
    }
}
