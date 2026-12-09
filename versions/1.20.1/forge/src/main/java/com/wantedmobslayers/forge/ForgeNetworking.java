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
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Forge 1.20.1 SimpleChannel networking.
 */
public final class ForgeNetworking {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            Constants.id("main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static boolean registered = false;

    private ForgeNetworking() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        int id = 0;
        CHANNEL.registerMessage(
                id++,
                BoardActionPacket.class,
                BoardActionPacket::encode,
                BoardActionPacket::decode,
                BoardActionPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );
        CHANNEL.registerMessage(
                id++,
                BoardSyncPacket.class,
                BoardSyncPacket::encode,
                BoardSyncPacket::decode,
                BoardSyncPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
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

        public void handle(Supplier<NetworkEvent.Context> ctxSupplier) {
            NetworkEvent.Context ctx = ctxSupplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer sender = ctx.getSender();
                if (sender != null) {
                    BountyEventHandlers.handleBoardAction(sender, boardPos, action, index);
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    public record BoardSyncPacket(BountyBoardOpenData openData) {
        public void encode(FriendlyByteBuf buf) {
            openData.encode(buf);
        }

        public static BoardSyncPacket decode(FriendlyByteBuf buf) {
            return new BoardSyncPacket(BountyBoardOpenData.decode(buf));
        }

        public void handle(Supplier<NetworkEvent.Context> ctxSupplier) {
            NetworkEvent.Context ctx = ctxSupplier.get();
            ctx.enqueueWork(() -> {
                Minecraft client = Minecraft.getInstance();
                if (client.player != null && client.player.containerMenu instanceof BountyBoardMenu menu) {
                    menu.updateOpenData(openData);
                    if (client.screen instanceof BountyBoardScreen screen) {
                        screen.onSyncReceived();
                    }
                }
            });
            ctx.setPacketHandled(true);
        }
    }
}
