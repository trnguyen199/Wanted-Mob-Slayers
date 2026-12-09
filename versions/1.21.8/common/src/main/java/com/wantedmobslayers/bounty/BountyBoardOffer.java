package com.wantedmobslayers.bounty;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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

    public void saveTo(ValueOutput out) {
        out.putString("OfferId", offerId);
        out.putString("Type", bountyType.getSerializedName());
        out.putString("Tier", tier.getSerializedName());
        out.putString("EntityId", targetEntityId);
        out.putString("WantedTitle", wantedTitle);
        out.putInt("RequiredCount", requiredCount);
        out.putInt("RewardCoins", rewardCoins);
        out.putInt("RewardXp", rewardXp);
        out.putString("BonusItemId", bonusItemId);
        out.putInt("BonusItemCount", bonusItemCount);
        out.putBoolean("Taken", taken);
    }

    public static BountyBoardOffer loadFrom(ValueInput in) {
        return new BountyBoardOffer(
                in.getStringOr("OfferId", ""),
                BountyType.fromString(in.getStringOr("Type", "hunt_pack")),
                BountyTier.fromString(in.getStringOr("Tier", "common")),
                in.getStringOr("EntityId", "minecraft:zombie"),
                in.getStringOr("WantedTitle", ""),
                Math.max(1, in.getIntOr("RequiredCount", 1)),
                Math.max(1, in.getIntOr("RewardCoins", 1)),
                Math.max(0, in.getIntOr("RewardXp", 0)),
                in.getStringOr("BonusItemId", ""),
                Math.max(0, in.getIntOr("BonusItemCount", 0)),
                in.getBooleanOr("Taken", false)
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
                tag.getStringOr("OfferId", ""),
                BountyType.fromString(tag.getStringOr("Type", "hunt_pack")),
                BountyTier.fromString(tag.getStringOr("Tier", "common")),
                tag.getStringOr("EntityId", "minecraft:zombie"),
                tag.getStringOr("WantedTitle", ""),
                Math.max(1, tag.getIntOr("RequiredCount", 1)),
                Math.max(1, tag.getIntOr("RewardCoins", 1)),
                Math.max(0, tag.getIntOr("RewardXp", 0)),
                tag.getStringOr("BonusItemId", ""),
                Math.max(0, tag.getIntOr("BonusItemCount", 0)),
                tag.getBooleanOr("Taken", false)
        );
    }
}
