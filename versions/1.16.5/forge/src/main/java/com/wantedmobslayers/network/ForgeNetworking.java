package com.wantedmobslayers.network;

import com.wantedmobslayers.Constants;
import com.wantedmobslayers.bounty.BountyBoardAction;
import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.bounty.BountyEventHandlers;
import com.wantedmobslayers.client.BountyBoardScreen;
import com.wantedmobslayers.menu.BountyBoardContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Forge 1.16.5 SimpleChannel networking.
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

    public static void sendBoardActionToServer(BlockPos boardPos, BountyBoardAction action, int index) {
        CHANNEL.sendToServer(new BoardActionPacket(boardPos, action, index));
    }

    public static void sendBoardSyncToPlayer(ServerPlayerEntity player, BountyBoardOpenData openData) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new BoardSyncPacket(openData));
    }

    public static final class BoardActionPacket {
        private final BlockPos boardPos;
        private final BountyBoardAction action;
        private final int index;

        public BoardActionPacket(BlockPos boardPos, BountyBoardAction action, int index) {
            this.boardPos = boardPos;
            this.action = action;
            this.index = index;
        }

        public void encode(PacketBuffer buf) {
            buf.writeBlockPos(boardPos);
            buf.writeEnum(action);
            buf.writeVarInt(index);
        }

        public static BoardActionPacket decode(PacketBuffer buf) {
            return new BoardActionPacket(
                    buf.readBlockPos(),
                    buf.readEnum(BountyBoardAction.class),
                    buf.readVarInt()
            );
        }

        public void handle(Supplier<NetworkEvent.Context> ctxSupplier) {
            final NetworkEvent.Context ctx = ctxSupplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayerEntity sender = ctx.getSender();
                if (sender != null) {
                    BountyEventHandlers.handleBoardAction(sender, boardPos, action, index);
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    public static final class BoardSyncPacket {
        private final BountyBoardOpenData openData;

        public BoardSyncPacket(BountyBoardOpenData openData) {
            this.openData = openData;
        }

        public void encode(PacketBuffer buf) {
            openData.encode(buf);
        }

        public static BoardSyncPacket decode(PacketBuffer buf) {
            return new BoardSyncPacket(BountyBoardOpenData.decode(buf));
        }

        public void handle(Supplier<NetworkEvent.Context> ctxSupplier) {
            final NetworkEvent.Context ctx = ctxSupplier.get();
            ctx.enqueueWork(() -> ClientHandler.handleBoardSync(openData));
            ctx.setPacketHandled(true);
        }
    }

    private static final class ClientHandler {
        private static void handleBoardSync(BountyBoardOpenData openData) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.player.containerMenu instanceof BountyBoardContainer) {
                BountyBoardContainer menu = (BountyBoardContainer) mc.player.containerMenu;
                menu.updateOpenData(openData);
                if (mc.screen instanceof BountyBoardScreen) {
                    ((BountyBoardScreen) mc.screen).onSyncReceived();
                }
            }
        }
    }
}
