package com.wantedmobslayers.platform;

import com.wantedmobslayers.block.BountyBoardBlockEntity;
import com.wantedmobslayers.bounty.BountyBoardAction;
import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.fabric.FabricNetworking;
import com.wantedmobslayers.menu.BountyBoardMenu;
import com.wantedmobslayers.platform.services.IPlatformHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.nio.file.Path;

/**
 * Fabric 1.20.x implementation of {@link IPlatformHelper}.
 */
public class FabricPlatformHelper implements IPlatformHelper {
    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public void openBountyBoardScreen(ServerPlayer player, BountyBoardBlockEntity board) {
        player.openMenu(new ExtendedScreenHandlerFactory() {
            @Override
            public void writeScreenOpeningData(ServerPlayer serverPlayer, FriendlyByteBuf buf) {
                board.createOpenData().encode(buf);
            }

            @Override
            public Component getDisplayName() {
                return board.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player p) {
                return new BountyBoardMenu(containerId, playerInventory, board.createOpenData());
            }
        });
    }

    @Override
    public void sendBoardSyncToPlayer(ServerPlayer player, BountyBoardOpenData openData) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        openData.encode(buf);
        ServerPlayNetworking.send(player, FabricNetworking.SYNC_CHANNEL, buf);
    }

    @Override
    public void sendBoardActionToServer(BlockPos boardPos, BountyBoardAction action, int index) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeBlockPos(boardPos);
        buf.writeEnum(action);
        buf.writeVarInt(index);
        ClientPlayNetworking.send(FabricNetworking.ACTION_CHANNEL, buf);
    }
}
