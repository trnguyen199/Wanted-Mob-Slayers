package com.wantedmobslayers.bounty;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/**
 * Immutable data payload stored on a Bounty Contract ItemStack via NBT (1.20.x).
 */
public record BountyContractData(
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
    private static final String NBT_KEY = "WantedBountyContract";

    public static BountyContractData get(ItemStack stack) {
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(NBT_KEY, Tag.TAG_COMPOUND)) {
            return null;
        }
        return fromTag(root.getCompound(NBT_KEY));
    }

    public static void set(ItemStack stack, BountyContractData data) {
        if (data == null) {
            CompoundTag root = stack.getTag();
            if (root != null) {
                root.remove(NBT_KEY);
            }
            return;
        }
        stack.getOrCreateTag().put(NBT_KEY, data.toTag());
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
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

    public static BountyContractData fromTag(CompoundTag tag) {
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
