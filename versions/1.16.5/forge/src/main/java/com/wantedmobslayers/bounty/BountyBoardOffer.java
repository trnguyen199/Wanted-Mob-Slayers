package com.wantedmobslayers.bounty;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;

import java.util.UUID;

/**
 * Represents a bounty offer displayed on a Bounty Board before a player accepts it.
 */
public final class BountyBoardOffer {
    private final String offerId;
    private final BountyType bountyType;
    private final BountyTier tier;
    private final String targetEntityId;
    private final String wantedTitle;
    private final int requiredCount;
    private final int rewardCoins;
    private final int rewardXp;
    private final String bonusItemId;
    private final int bonusItemCount;
    private final boolean taken;

    public BountyBoardOffer(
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
        this.offerId = offerId == null ? "" : offerId;
        this.bountyType = bountyType == null ? BountyType.HUNT_PACK : bountyType;
        this.tier = tier == null ? BountyTier.COMMON : tier;
        this.targetEntityId = targetEntityId == null ? "" : targetEntityId;
        this.wantedTitle = wantedTitle == null ? "" : wantedTitle;
        this.requiredCount = requiredCount;
        this.rewardCoins = rewardCoins;
        this.rewardXp = rewardXp;
        this.bonusItemId = bonusItemId == null ? "" : bonusItemId;
        this.bonusItemCount = bonusItemCount;
        this.taken = taken;
    }

    public String offerId() { return offerId; }
    public BountyType bountyType() { return bountyType; }
    public BountyTier tier() { return tier; }
    public String targetEntityId() { return targetEntityId; }
    public String wantedTitle() { return wantedTitle; }
    public int requiredCount() { return requiredCount; }
    public int rewardCoins() { return rewardCoins; }
    public int rewardXp() { return rewardXp; }
    public String bonusItemId() { return bonusItemId; }
    public int bonusItemCount() { return bonusItemCount; }
    public boolean taken() { return taken; }

    public void encode(PacketBuffer buf) {
        buf.writeUtf(offerId);
        buf.writeEnum(bountyType);
        buf.writeEnum(tier);
        buf.writeUtf(targetEntityId);
        buf.writeUtf(wantedTitle);
        buf.writeVarInt(requiredCount);
        buf.writeVarInt(rewardCoins);
        buf.writeVarInt(rewardXp);
        buf.writeUtf(bonusItemId);
        buf.writeVarInt(bonusItemCount);
        buf.writeBoolean(taken);
    }

    public static BountyBoardOffer decode(PacketBuffer buf) {
        return new BountyBoardOffer(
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
        );
    }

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

    public CompoundNBT toTag() {
        CompoundNBT tag = new CompoundNBT();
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

    public static BountyBoardOffer fromTag(CompoundNBT tag) {
        return new BountyBoardOffer(
                tag.getString("OfferId"),
                BountyType.fromString(tag.getString("Type")),
                BountyTier.fromString(tag.getString("Tier")),
                tag.getString("EntityId"),
                tag.getString("WantedTitle"),
                Math.max(1, tag.getInt("RequiredCount")),
                Math.max(0, tag.getInt("RewardCoins")),
                Math.max(0, tag.getInt("RewardXp")),
                tag.getString("BonusItemId"),
                Math.max(0, tag.getInt("BonusItemCount")),
                tag.getBoolean("Taken")
        );
    }
}
