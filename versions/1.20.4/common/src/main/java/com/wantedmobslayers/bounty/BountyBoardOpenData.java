package com.wantedmobslayers.bounty;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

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
    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(boardPos);
        buf.writeVarInt(offers.size());
        for (BountyBoardOffer offer : offers) {
            offer.encode(buf);
        }
        buf.writeVarInt(shopEntries.size());
        for (ShopOfferView shop : shopEntries) {
            shop.encode(buf);
        }
        buf.writeVarInt(secondsUntilRefresh);
        buf.writeVarInt(rerollCostEmeralds);
    }

    public static BountyBoardOpenData decode(FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        int offerLen = buf.readVarInt();
        List<BountyBoardOffer> offers = new ArrayList<>(offerLen);
        for (int i = 0; i < offerLen; i++) {
            offers.add(BountyBoardOffer.decode(buf));
        }
        int shopLen = buf.readVarInt();
        List<ShopOfferView> shopEntries = new ArrayList<>(shopLen);
        for (int i = 0; i < shopLen; i++) {
            shopEntries.add(ShopOfferView.decode(buf));
        }
        int seconds = buf.readVarInt();
        int rerollCost = buf.readVarInt();
        return new BountyBoardOpenData(pos, offers, shopEntries, seconds, rerollCost);
    }

    public record ShopOfferView(String itemId, int count, int costCoins) {
        public void encode(FriendlyByteBuf buf) {
            buf.writeUtf(itemId);
            buf.writeVarInt(count);
            buf.writeVarInt(costCoins);
        }

        public static ShopOfferView decode(FriendlyByteBuf buf) {
            return new ShopOfferView(buf.readUtf(), buf.readVarInt(), buf.readVarInt());
        }
    }
}
