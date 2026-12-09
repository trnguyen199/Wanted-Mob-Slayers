package com.wantedmobslayers.bounty;

import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

/**
 * Snapshot sent when opening or syncing a Bounty Board screen.
 */
public final class BountyBoardOpenData {
    private final BlockPos boardPos;
    private final List<BountyBoardOffer> offers;
    private final List<ShopOfferView> shopEntries;
    private final int secondsUntilRefresh;
    private final int rerollCostEmeralds;

    public BountyBoardOpenData(
            BlockPos boardPos,
            List<BountyBoardOffer> offers,
            List<ShopOfferView> shopEntries,
            int secondsUntilRefresh,
            int rerollCostEmeralds
    ) {
        this.boardPos = boardPos;
        this.offers = offers;
        this.shopEntries = shopEntries;
        this.secondsUntilRefresh = secondsUntilRefresh;
        this.rerollCostEmeralds = rerollCostEmeralds;
    }

    public BlockPos boardPos() { return boardPos; }
    public List<BountyBoardOffer> offers() { return offers; }
    public List<ShopOfferView> shopEntries() { return shopEntries; }
    public int secondsUntilRefresh() { return secondsUntilRefresh; }
    public int rerollCostEmeralds() { return rerollCostEmeralds; }

    public void encode(PacketBuffer buf) {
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

    public static BountyBoardOpenData decode(PacketBuffer buf) {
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

    public static final class ShopOfferView {
        private final String itemId;
        private final int count;
        private final int costCoins;

        public ShopOfferView(String itemId, int count, int costCoins) {
            this.itemId = itemId;
            this.count = count;
            this.costCoins = costCoins;
        }

        public String itemId() { return itemId; }
        public int count() { return count; }
        public int costCoins() { return costCoins; }

        public void encode(PacketBuffer buf) {
            buf.writeUtf(itemId);
            buf.writeVarInt(count);
            buf.writeVarInt(costCoins);
        }

        public static ShopOfferView decode(PacketBuffer buf) {
            return new ShopOfferView(buf.readUtf(), buf.readVarInt(), buf.readVarInt());
        }
    }
}
