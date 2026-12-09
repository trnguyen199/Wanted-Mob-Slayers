package com.wantedmobslayers.bounty;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;

/**
 * Snapshot sent when opening or syncing a Bounty Board screen.
 */
public record BountyBoardOpenData(
        BlockPos boardPos,
        List<BountyBoardOffer> offers,
        List<ShopOfferView> shopEntries,
        int secondsUntilRefresh,
        int rerollCostEmeralds
) {
    public static final StreamCodec<FriendlyByteBuf, BountyBoardOpenData> STREAM_CODEC = StreamCodec.of(
            (buf, data) -> {
                buf.writeBlockPos(data.boardPos);
                buf.writeVarInt(data.offers.size());
                for (BountyBoardOffer offer : data.offers) {
                    BountyBoardOffer.STREAM_CODEC.encode(buf, offer);
                }
                buf.writeVarInt(data.shopEntries.size());
                for (ShopOfferView shop : data.shopEntries) {
                    ShopOfferView.STREAM_CODEC.encode(buf, shop);
                }
                buf.writeVarInt(data.secondsUntilRefresh);
                buf.writeVarInt(data.rerollCostEmeralds);
            },
            buf -> {
                BlockPos pos = buf.readBlockPos();
                int offerLen = buf.readVarInt();
                List<BountyBoardOffer> offers = new ArrayList<>(offerLen);
                for (int i = 0; i < offerLen; i++) {
                    offers.add(BountyBoardOffer.STREAM_CODEC.decode(buf));
                }
                int shopLen = buf.readVarInt();
                List<ShopOfferView> shopEntries = new ArrayList<>(shopLen);
                for (int i = 0; i < shopLen; i++) {
                    shopEntries.add(ShopOfferView.STREAM_CODEC.decode(buf));
                }
                int seconds = buf.readVarInt();
                int rerollCost = buf.readVarInt();
                return new BountyBoardOpenData(pos, offers, shopEntries, seconds, rerollCost);
            }
    );

    public record ShopOfferView(String itemId, int count, int costCoins) {
        public static final StreamCodec<FriendlyByteBuf, ShopOfferView> STREAM_CODEC = StreamCodec.of(
                (buf, entry) -> {
                    buf.writeUtf(entry.itemId);
                    buf.writeVarInt(entry.count);
                    buf.writeVarInt(entry.costCoins);
                },
                buf -> new ShopOfferView(buf.readUtf(), buf.readVarInt(), buf.readVarInt())
        );
    }
}
