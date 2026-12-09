package com.wantedmobslayers.bounty;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Immutable data payload stored on a Bounty Contract item via 1.21.1 DataComponents.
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
    public static final Codec<BountyContractData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("bounty_id").forGetter(BountyContractData::bountyId),
            Codec.STRING.xmap(BountyType::fromString, BountyType::getSerializedName).fieldOf("bounty_type").forGetter(BountyContractData::bountyType),
            Codec.STRING.xmap(BountyTier::fromString, BountyTier::getSerializedName).fieldOf("tier").forGetter(BountyContractData::tier),
            Codec.STRING.fieldOf("target_entity_id").forGetter(BountyContractData::targetEntityId),
            Codec.STRING.optionalFieldOf("wanted_title", "").forGetter(BountyContractData::wantedTitle),
            Codec.INT.fieldOf("required_count").forGetter(BountyContractData::requiredCount),
            Codec.INT.fieldOf("current_count").forGetter(BountyContractData::currentCount),
            Codec.INT.fieldOf("reward_coins").forGetter(BountyContractData::rewardCoins),
            Codec.INT.fieldOf("reward_xp").forGetter(BountyContractData::rewardXp),
            Codec.STRING.optionalFieldOf("bonus_item_id", "").forGetter(BountyContractData::bonusItemId),
            Codec.INT.optionalFieldOf("bonus_item_count", 0).forGetter(BountyContractData::bonusItemCount),
            Codec.BOOL.optionalFieldOf("has_location_hint", false).forGetter(BountyContractData::hasLocationHint),
            Codec.INT.optionalFieldOf("target_x", 0).forGetter(BountyContractData::targetX),
            Codec.INT.optionalFieldOf("target_z", 0).forGetter(BountyContractData::targetZ),
            Codec.BOOL.optionalFieldOf("elite_spawned", false).forGetter(BountyContractData::eliteSpawned),
            Codec.BOOL.optionalFieldOf("claimed", false).forGetter(BountyContractData::claimed)
    ).apply(instance, BountyContractData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BountyContractData> STREAM_CODEC = StreamCodec.of(
            (buf, data) -> {
                buf.writeUtf(data.bountyId);
                buf.writeEnum(data.bountyType);
                buf.writeEnum(data.tier);
                buf.writeUtf(data.targetEntityId);
                buf.writeUtf(data.wantedTitle);
                buf.writeVarInt(data.requiredCount);
                buf.writeVarInt(data.currentCount);
                buf.writeVarInt(data.rewardCoins);
                buf.writeVarInt(data.rewardXp);
                buf.writeUtf(data.bonusItemId);
                buf.writeVarInt(data.bonusItemCount);
                buf.writeBoolean(data.hasLocationHint);
                buf.writeInt(data.targetX);
                buf.writeInt(data.targetZ);
                buf.writeBoolean(data.eliteSpawned);
                buf.writeBoolean(data.claimed);
            },
            buf -> new BountyContractData(
                    buf.readUtf(),
                    buf.readEnum(BountyType.class),
                    buf.readEnum(BountyTier.class),
                    buf.readUtf(),
                    buf.readUtf(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readUtf(),
                    buf.readVarInt(),
                    buf.readBoolean(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readBoolean(),
                    buf.readBoolean()
            )
    );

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
