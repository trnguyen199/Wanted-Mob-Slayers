package com.wantedmobslayers.neoforge;

import com.wantedmobslayers.Constants;
import com.wantedmobslayers.bounty.BountyBoardAction;
import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.bounty.BountyEventHandlers;
import com.wantedmobslayers.client.BountyBoardScreen;
import com.wantedmobslayers.menu.BountyBoardMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * NeoForge payload registration and C2S/S2C handling.
 */
public final class NeoForgeNetworking {
    private NeoForgeNetworking() {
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

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                BoardActionPayload.TYPE,
                BoardActionPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer serverPlayer) {
                        BountyEventHandlers.handleBoardAction(
                                serverPlayer,
                                payload.boardPos(),
                                payload.action(),
                                payload.index()
                        );
                    }
                })
        );

        registrar.playToClient(
                BoardSyncPayload.TYPE,
                BoardSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player != null && client.player.containerMenu instanceof BountyBoardMenu menu) {
                        menu.updateOpenData(payload.openData());
                        if (client.screen instanceof BountyBoardScreen screen) {
                            screen.onSyncReceived();
                        }
                    }
                })
        );
    }
}
