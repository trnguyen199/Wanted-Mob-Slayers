package com.wantedmobslayers.bounty;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraftforge.common.util.Constants;

/**
 * Immutable data payload stored on a Bounty Contract ItemStack via NBT (1.16.5).
 */
public final class BountyContractData {
    private static final String NBT_KEY = "WantedBountyContract";

    private final String bountyId;
    private final BountyType bountyType;
    private final BountyTier tier;
    private final String targetEntityId;
    private final String wantedTitle;
    private final int requiredCount;
    private final int currentCount;
    private final int rewardCoins;
    private final int rewardXp;
    private final String bonusItemId;
    private final int bonusItemCount;
    private final boolean hasLocationHint;
    private final int targetX;
    private final int targetZ;
    private final boolean eliteSpawned;
    private final boolean claimed;

    public BountyContractData(
            String bountyId,
            BountyType bountyType,
            BountyTier tier,
            String targetEntityId,
            String wantedTitle,
            int requiredCount,
            int currentCount,
            int rewardCoins,
            int rewardXp,
            String bonusItemId,
            int bonusItemCount,
            boolean hasLocationHint,
            int targetX,
            int targetZ,
            boolean eliteSpawned,
            boolean claimed
    ) {
        this.bountyId = bountyId == null ? "" : bountyId;
        this.bountyType = bountyType == null ? BountyType.HUNT_PACK : bountyType;
        this.tier = tier == null ? BountyTier.COMMON : tier;
        this.targetEntityId = targetEntityId == null ? "" : targetEntityId;
        this.wantedTitle = wantedTitle == null ? "" : wantedTitle;
        this.requiredCount = requiredCount;
        this.currentCount = currentCount;
        this.rewardCoins = rewardCoins;
        this.rewardXp = rewardXp;
        this.bonusItemId = bonusItemId == null ? "" : bonusItemId;
        this.bonusItemCount = bonusItemCount;
        this.hasLocationHint = hasLocationHint;
        this.targetX = targetX;
        this.targetZ = targetZ;
        this.eliteSpawned = eliteSpawned;
        this.claimed = claimed;
    }

    public String bountyId() { return bountyId; }
    public BountyType bountyType() { return bountyType; }
    public BountyTier tier() { return tier; }
    public String targetEntityId() { return targetEntityId; }
    public String wantedTitle() { return wantedTitle; }
    public int requiredCount() { return requiredCount; }
    public int currentCount() { return currentCount; }
    public int rewardCoins() { return rewardCoins; }
    public int rewardXp() { return rewardXp; }
    public String bonusItemId() { return bonusItemId; }
    public int bonusItemCount() { return bonusItemCount; }
    public boolean hasLocationHint() { return hasLocationHint; }
    public int targetX() { return targetX; }
    public int targetZ() { return targetZ; }
    public boolean eliteSpawned() { return eliteSpawned; }
    public boolean claimed() { return claimed; }

    public static BountyContractData get(ItemStack stack) {
        CompoundNBT root = stack.getTag();
        if (root == null || !root.contains(NBT_KEY, Constants.NBT.TAG_COMPOUND)) {
            return null;
        }
        return fromTag(root.getCompound(NBT_KEY));
    }

    public static void set(ItemStack stack, BountyContractData data) {
        if (data == null) {
            CompoundNBT root = stack.getTag();
            if (root != null) {
                root.remove(NBT_KEY);
            }
            return;
        }
        stack.getOrCreateTag().put(NBT_KEY, data.toTag());
    }

    public CompoundNBT toTag() {
        CompoundNBT tag = new CompoundNBT();
        tag.putString("BountyId", bountyId);
        tag.putString("BountyType", bountyType.getSerializedName());
        tag.putString("Tier", tier.getSerializedName());
        tag.putString("TargetEntityId", targetEntityId);
        tag.putString("WantedTitle", wantedTitle);
        tag.putInt("RequiredCount", requiredCount);
        tag.putInt("CurrentCount", currentCount);
        tag.putInt("RewardCoins", rewardCoins);
        tag.putInt("RewardXp", rewardXp);
        tag.putString("BonusItemId", bonusItemId);
        tag.putInt("BonusItemCount", bonusItemCount);
        tag.putBoolean("HasLocationHint", hasLocationHint);
        tag.putInt("TargetX", targetX);
        tag.putInt("TargetZ", targetZ);
        tag.putBoolean("EliteSpawned", eliteSpawned);
        tag.putBoolean("Claimed", claimed);
        return tag;
    }

    public static BountyContractData fromTag(CompoundNBT tag) {
        return new BountyContractData(
                tag.getString("BountyId"),
                BountyType.fromString(tag.getString("BountyType")),
                BountyTier.fromString(tag.getString("Tier")),
                tag.getString("TargetEntityId"),
                tag.getString("WantedTitle"),
                Math.max(1, tag.getInt("RequiredCount")),
                Math.max(0, tag.getInt("CurrentCount")),
                Math.max(0, tag.getInt("RewardCoins")),
                Math.max(0, tag.getInt("RewardXp")),
                tag.getString("BonusItemId"),
                Math.max(0, tag.getInt("BonusItemCount")),
                tag.getBoolean("HasLocationHint"),
                tag.getInt("TargetX"),
                tag.getInt("TargetZ"),
                tag.getBoolean("EliteSpawned"),
                tag.getBoolean("Claimed")
        );
    }

    public boolean isCompleted() {
        return currentCount >= requiredCount;
    }

    public boolean canClaim() {
        return isCompleted() && !claimed;
    }

    public BountyContractData withIncrementedProgress() {
        int next = Math.min(requiredCount, currentCount + 1);
        return new BountyContractData(
                bountyId, bountyType, tier, targetEntityId, wantedTitle,
                requiredCount, next, rewardCoins, rewardXp, bonusItemId, bonusItemCount,
                hasLocationHint, targetX, targetZ, eliteSpawned, claimed
        );
    }

    public BountyContractData withLocationHint(int x, int z) {
        return new BountyContractData(
                bountyId, bountyType, tier, targetEntityId, wantedTitle,
                requiredCount, currentCount, rewardCoins, rewardXp, bonusItemId, bonusItemCount,
                true, x, z, eliteSpawned, claimed
        );
    }

    public BountyContractData withEliteSpawned(boolean spawned) {
        return new BountyContractData(
                bountyId, bountyType, tier, targetEntityId, wantedTitle,
                requiredCount, currentCount, rewardCoins, rewardXp, bonusItemId, bonusItemCount,
                hasLocationHint, targetX, targetZ, spawned, claimed
        );
    }

    public BountyContractData withClaimed() {
        return new BountyContractData(
                bountyId, bountyType, tier, targetEntityId, wantedTitle,
                requiredCount, currentCount, rewardCoins, rewardXp, bonusItemId, bonusItemCount,
                hasLocationHint, targetX, targetZ, eliteSpawned, true
        );
    }
}
