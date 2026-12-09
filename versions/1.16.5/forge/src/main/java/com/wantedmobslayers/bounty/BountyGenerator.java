package com.wantedmobslayers.bounty;

import com.wantedmobslayers.config.WantedMobSlayersConfig;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.function.IntUnaryOperator;

/**
 * Weighted generator for Bounty Board offers using the active configuration.
 */
public final class BountyGenerator {
    private static final String[] ELITE_PREFIXES = {
            "Grimfang", "Ashbone", "Bloodclaw", "Ironjaw", "Shadowveil",
            "Dreadhorn", "Vilethorn", "Bonebreaker", "Nightstalker", "Cinderheart",
            "Stormreaver", "Blackhand", "Rotting", "Frostbite", "Fleshripper"
    };

    private static final String[] ELITE_TITLES = {
            "the Marauder", "the Outlaw", "the Butcher", "the Marked",
            "the Scarred", "the Relentless", "the Ravager", "the Executioner",
            "the Despoiler", "the Huntsman"
    };

    private BountyGenerator() {
    }

    public static List<BountyBoardOffer> generateOffers(
            WantedMobSlayersConfig config,
            final Random random,
            boolean checkRegistries
    ) {
        return generateOffers(config, new IntUnaryOperator() {
            @Override
            public int applyAsInt(int bound) {
                return random.nextInt(bound);
            }
        }, checkRegistries);
    }

    public static List<BountyBoardOffer> generateOffers(
            WantedMobSlayersConfig config,
            IntUnaryOperator nextIntFn,
            boolean checkRegistries
    ) {
        List<WantedMobSlayersConfig.BountyPoolEntry> validEntries = new ArrayList<>();
        for (WantedMobSlayersConfig.BountyPoolEntry entry : config.bountyPool) {
            if (checkRegistries) {
                ResourceLocation entityId = ResourceLocation.tryParse(entry.entityId);
                if (entityId == null || !Registry.ENTITY_TYPE.containsKey(entityId)) {
                    continue;
                }
            }
            validEntries.add(entry);
        }

        List<BountyBoardOffer> offers = new ArrayList<>();
        if (validEntries.isEmpty()) {
            return offers;
        }

        int offerCount = Math.max(1, config.boardOfferCount);
        for (int i = 0; i < offerCount; i++) {
            WantedMobSlayersConfig.BountyPoolEntry picked = pickWeighted(validEntries, nextIntFn);
            offers.add(createOfferFromEntry(picked, nextIntFn, checkRegistries));
        }
        return offers;
    }

    public static BountyBoardOffer createOfferFromEntry(
            WantedMobSlayersConfig.BountyPoolEntry entry,
            IntUnaryOperator nextIntFn,
            boolean checkRegistries
    ) {
        BountyType type = BountyType.fromString(entry.type);
        BountyTier tier = BountyTier.fromString(entry.tier);

        int count = (type == BountyType.WANTED_ELITE)
                ? 1
                : nextIntInclusive(nextIntFn, entry.minCount, entry.maxCount);
        int coins = nextIntInclusive(nextIntFn, entry.minCoins, entry.maxCoins);

        String wantedTitle = "";
        if (type == BountyType.WANTED_ELITE) {
            wantedTitle = ELITE_PREFIXES[nextIntFn.applyAsInt(ELITE_PREFIXES.length)]
                    + " "
                    + ELITE_TITLES[nextIntFn.applyAsInt(ELITE_TITLES.length)];
        }

        String bonusItemId = entry.bonusItemId == null ? "" : entry.bonusItemId.trim();
        int bonusItemCount = entry.bonusItemCount;
        if (!bonusItemId.isEmpty() && checkRegistries) {
            ResourceLocation itemIdent = ResourceLocation.tryParse(bonusItemId);
            if (itemIdent == null || !Registry.ITEM.containsKey(itemIdent)) {
                bonusItemId = "";
                bonusItemCount = 0;
            }
        }

        return new BountyBoardOffer(
                UUID.randomUUID().toString(),
                type,
                tier,
                entry.entityId,
                wantedTitle,
                count,
                coins,
                entry.rewardXp,
                bonusItemId,
                bonusItemCount,
                false
        );
    }

    private static WantedMobSlayersConfig.BountyPoolEntry pickWeighted(
            List<WantedMobSlayersConfig.BountyPoolEntry> entries,
            IntUnaryOperator nextIntFn
    ) {
        int totalWeight = 0;
        for (WantedMobSlayersConfig.BountyPoolEntry entry : entries) {
            totalWeight += Math.max(1, entry.weight);
        }
        int roll = nextIntFn.applyAsInt(totalWeight);
        int running = 0;
        for (WantedMobSlayersConfig.BountyPoolEntry entry : entries) {
            running += Math.max(1, entry.weight);
            if (roll < running) {
                return entry;
            }
        }
        return entries.get(0);
    }

    private static int nextIntInclusive(IntUnaryOperator nextIntFn, int min, int max) {
        if (max <= min) {
            return min;
        }
        return min + nextIntFn.applyAsInt(max - min + 1);
    }
}
