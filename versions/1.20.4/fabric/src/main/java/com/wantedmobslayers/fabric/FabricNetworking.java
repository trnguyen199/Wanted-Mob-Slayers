package com.wantedmobslayers.fabric;

import com.wantedmobslayers.Constants;
import com.wantedmobslayers.bounty.BountyBoardAction;
import com.wantedmobslayers.bounty.BountyEventHandlers;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/**
 * Fabric 1.20.x FriendlyByteBuf channel networking.
 */
public final class FabricNetworking {
    public static final ResourceLocation ACTION_CHANNEL = Constants.id("board_action");
    public static final ResourceLocation SYNC_CHANNEL = Constants.id("board_sync");

    private FabricNetworking() {
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(ACTION_CHANNEL, (server, player, handler, buf, responseSender) -> {
            BlockPos pos = buf.readBlockPos();
            BountyBoardAction action = buf.readEnum(BountyBoardAction.class);
            int index = buf.readVarInt();
            server.execute(() -> BountyEventHandlers.handleBoardAction(player, pos, action, index));
        });
    }
}
