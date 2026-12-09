package com.wantedmobslayers.bounty;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

/**
 * Represents a bounty offer displayed on a Bounty Board before a player accepts it.
 */
public record BountyBoardOffer(
        String offerId,
        BountyType bountyType,
        BountyTier tier,
        String targetEntityId,
        String wantedTitle,
        int requiredCount,
        int rewardCoins,
        int rewardXp,
        String bonusItemId,
        int bonusItemCount,
        boolean taken
) {
    public static final StreamCodec<FriendlyByteBuf, BountyBoardOffer> STREAM_CODEC = StreamCodec.of(
            (buf, offer) -> {
                buf.writeUtf(offer.offerId);
                buf.writeEnum(offer.bountyType);
                buf.writeEnum(offer.tier);
                buf.writeUtf(offer.targetEntityId);
                buf.writeUtf(offer.wantedTitle);
                buf.writeVarInt(offer.requiredCount);
                buf.writeVarInt(offer.rewardCoins);
                buf.writeVarInt(offer.rewardXp);
                buf.writeUtf(offer.bonusItemId);
                buf.writeVarInt(offer.bonusItemCount);
                buf.writeBoolean(offer.taken);
            },
            buf -> new BountyBoardOffer(
                    buf.readUtf(),
                    buf.readEnum(BountyType.class),
                    buf.readEnum(BountyTier.class),
                    buf.readUtf(),
                    buf.readUtf(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readUtf(),
                    buf.readVarInt(),
                    buf.readBoolean()
            )
    );

    public BountyContractData toContractData() {
        return new BountyContractData(
                UUID.randomUUID().toString(),
                bountyType,
                tier,
                targetEntityId,
                wantedTitle,
                requiredCount,
                0,
                rewardCoins,
                rewardXp,
                bonusItemId,
                bonusItemCount,
                false,
                0,
                0,
                false,
                false
        );
    }

    public BountyBoardOffer markTaken() {
        return new BountyBoardOffer(
                offerId, bountyType, tier, targetEntityId, wantedTitle,
                requiredCount, rewardCoins, rewardXp, bonusItemId, bonusItemCount, true
        );
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        tag.putString("OfferId", offerId);
        tag.putString("Type", bountyType.getSerializedName());
        tag.putString("Tier", tier.getSerializedName());
        tag.putString("EntityId", targetEntityId);
        tag.putString("WantedTitle", wantedTitle);
        tag.putInt("RequiredCount", requiredCount);
        tag.putInt("RewardCoins", rewardCoins);
        tag.putInt("RewardXp", rewardXp);
        tag.putString("BonusItemId", bonusItemId);
        tag.putInt("BonusItemCount", bonusItemCount);
        tag.putBoolean("Taken", taken);
        return tag;
    }

    public static BountyBoardOffer fromTag(CompoundTag tag) {
        return new BountyBoardOffer(
                tag.getString("OfferId"),
                BountyType.fromString(tag.getString("Type")),
                BountyTier.fromString(tag.getString("Tier")),
                tag.getString("EntityId"),
                tag.getString("WantedTitle"),
                Math.max(1, tag.getInt("RequiredCount")),
                Math.max(1, tag.getInt("RewardCoins")),
                Math.max(0, tag.getInt("RewardXp")),
                tag.getString("BonusItemId"),
                Math.max(0, tag.getInt("BonusItemCount")),
                tag.getBoolean("Taken")
        );
    }
}
