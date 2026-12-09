package com.wantedmobslayers.forge;

import com.wantedmobslayers.Constants;
import com.wantedmobslayers.bounty.BountyBoardAction;
import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.bounty.BountyEventHandlers;
import com.wantedmobslayers.client.BountyBoardScreen;
import com.wantedmobslayers.menu.BountyBoardMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.SimpleChannel;

/**
 * Forge SimpleChannel networking for Bounty Board actions and syncing.
 */
public final class ForgeNetworking {
    private static final int PROTOCOL_VERSION = 1;

    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(Constants.id("main"))
            .networkProtocolVersion(PROTOCOL_VERSION)
            .simpleChannel();

    private static boolean registered = false;

    private ForgeNetworking() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        int id = 0;
        CHANNEL.messageBuilder(BoardActionPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(BoardActionPacket::encode)
                .decoder(BoardActionPacket::decode)
                .consumerMainThread(BoardActionPacket::handle)
                .add();

        CHANNEL.messageBuilder(BoardSyncPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(BoardSyncPacket::encode)
                .decoder(BoardSyncPacket::decode)
                .consumerMainThread(BoardSyncPacket::handle)
                .add();
    }

    public record BoardActionPacket(BlockPos boardPos, BountyBoardAction action, int index) {
        public void encode(FriendlyByteBuf buf) {
            buf.writeBlockPos(boardPos);
            buf.writeEnum(action);
            buf.writeVarInt(index);
        }

        public static BoardActionPacket decode(FriendlyByteBuf buf) {
            return new BoardActionPacket(
                    buf.readBlockPos(),
                    buf.readEnum(BountyBoardAction.class),
                    buf.readVarInt()
            );
        }

        public void handle(CustomPayloadEvent.Context ctx) {
            ServerPlayer sender = ctx.getSender();
            if (sender != null) {
                BountyEventHandlers.handleBoardAction(sender, boardPos, action, index);
            }
            ctx.setPacketHandled(true);
        }
    }

    public record BoardSyncPacket(BountyBoardOpenData openData) {
        public void encode(FriendlyByteBuf buf) {
            BountyBoardOpenData.STREAM_CODEC.encode(buf, openData);
        }

        public static BoardSyncPacket decode(FriendlyByteBuf buf) {
            return new BoardSyncPacket(BountyBoardOpenData.STREAM_CODEC.decode(buf));
        }

        public void handle(CustomPayloadEvent.Context ctx) {
            Minecraft client = Minecraft.getInstance();
            if (client.player != null && client.player.containerMenu instanceof BountyBoardMenu menu) {
                menu.updateOpenData(openData);
                if (client.screen instanceof BountyBoardScreen screen) {
                    screen.onSyncReceived();
                }
            }
            ctx.setPacketHandled(true);
        }
    }
}
