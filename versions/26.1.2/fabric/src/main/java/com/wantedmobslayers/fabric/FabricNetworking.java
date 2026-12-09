package com.wantedmobslayers.fabric;

import com.wantedmobslayers.Constants;
import com.wantedmobslayers.bounty.BountyBoardAction;
import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.bounty.BountyEventHandlers;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/**
 * Fabric C2S/S2C CustomPacketPayload registration and server receiver.
 */
public final class FabricNetworking {
    private FabricNetworking() {
    }

    public record BoardActionPayload(BlockPos boardPos, BountyBoardAction action, int index) implements CustomPacketPayload {
        public static final Type<BoardActionPayload> TYPE = new Type<>(Constants.id("board_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, BoardActionPayload> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> {
                    buf.writeBlockPos(payload.boardPos);
                    buf.writeEnum(payload.action);
                    buf.writeVarInt(payload.index);
                },
                buf -> new BoardActionPayload(
                        buf.readBlockPos(),
                        buf.readEnum(BountyBoardAction.class),
                        buf.readVarInt()
                )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record BoardSyncPayload(BountyBoardOpenData openData) implements CustomPacketPayload {
        public static final Type<BoardSyncPayload> TYPE = new Type<>(Constants.id("board_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, BoardSyncPayload> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> BountyBoardOpenData.STREAM_CODEC.encode(buf, payload.openData),
                buf -> new BoardSyncPayload(BountyBoardOpenData.STREAM_CODEC.decode(buf))
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.serverboundPlay().register(BoardActionPayload.TYPE, BoardActionPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(BoardSyncPayload.TYPE, BoardSyncPayload.STREAM_CODEC);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(BoardActionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() ->
                    BountyEventHandlers.handleBoardAction(player, payload.boardPos(), payload.action(), payload.index()));
        });
    }
}
