package com.wantedmobslayers.config;

import java.util.ArrayList;
import java.util.List;

/**
 * Root JSON configuration for Wanted Mob Slayers.
 * Designed to be human-readable and easily editable by modpack creators.
 */
public class WantedMobSlayersConfig {
    public String _comment = "Wanted Mob Slayers configuration - 100% Modpack Friendly. Edit pools, rewards, and balance freely.";

    public boolean enableNaturalVillageSpawn = true;
    public int villageCheckIntervalTicks = 100;
    public int villageBoardSearchRadius = 32;
    public int boardOfferCount = 4;
    public int boardRefreshMinutes = 20;
    public int rerollCostEmeralds = 2;

    public int maxActiveContractsPerPlayer = 3;
    public boolean allowInstantClaimFromHand = false;
    public boolean allowMultipleBoardsPerVillage = false;
    public boolean enableHudTracker = true;
    public boolean enableSoundNotifications = true;

    public int eliteSpawnDistanceMin = 48;
    public int eliteSpawnDistanceMax = 88;
    public int eliteTriggerRadius = 36;
    public boolean eliteGlowingEffect = true;
    public double eliteHealthMultiplier = 1.85;
    public double eliteDamageMultiplier = 1.35;

    public double talismanBonusDamageMultiplier = 0.25;

    public List<BountyPoolEntry> bountyPool = defaultBountyPool();
    public List<RewardShopEntry> rewardShop = defaultRewardShop();

    public static List<BountyPoolEntry> defaultBountyPool() {
        List<BountyPoolEntry> list = new ArrayList<>();

        list.add(new BountyPoolEntry("minecraft:zombie", "HUNT_PACK", "COMMON", 6, 12, 2, 4, 20, 15, "", 0));
        list.add(new BountyPoolEntry("minecraft:skeleton", "HUNT_PACK", "COMMON", 5, 10, 2, 4, 20, 15, "", 0));
        list.add(new BountyPoolEntry("minecraft:spider", "HUNT_PACK", "COMMON", 5, 10, 2, 4, 18, 12, "", 0));
        list.add(new BountyPoolEntry("minecraft:creeper", "HUNT_PACK", "COMMON", 4, 8, 3, 5, 16, 15, "minecraft:gunpowder", 4));
        list.add(new BountyPoolEntry("minecraft:drowned", "HUNT_PACK", "COMMON", 5, 9, 3, 5, 14, 14, "", 0));

        list.add(new BountyPoolEntry("minecraft:pillager", "HUNT_PACK", "UNCOMMON", 5, 8, 4, 7, 14, 22, "minecraft:emerald", 2));
        list.add(new BountyPoolEntry("minecraft:witch", "HUNT_PACK", "UNCOMMON", 2, 4, 5, 8, 10, 24, "minecraft:glowstone_dust", 4));
        list.add(new BountyPoolEntry("minecraft:slime", "HUNT_PACK", "UNCOMMON", 6, 10, 4, 6, 10, 20, "minecraft:slime_ball", 4));
        list.add(new BountyPoolEntry("minecraft:phantom", "HUNT_PACK", "UNCOMMON", 3, 6, 5, 8, 10, 25, "minecraft:phantom_membrane", 2));

        list.add(new BountyPoolEntry("minecraft:enderman", "HUNT_PACK", "RARE", 3, 5, 7, 11, 9, 35, "minecraft:ender_pearl", 2));
        list.add(new BountyPoolEntry("minecraft:vindicator", "HUNT_PACK", "RARE", 3, 5, 8, 12, 8, 36, "minecraft:emerald", 4));
        list.add(new BountyPoolEntry("minecraft:blaze", "HUNT_PACK", "RARE", 4, 8, 8, 12, 8, 40, "minecraft:blaze_rod", 2));
        list.add(new BountyPoolEntry("minecraft:wither_skeleton", "HUNT_PACK", "RARE", 3, 6, 10, 15, 7, 45, "minecraft:coal", 8));

        list.add(new BountyPoolEntry("minecraft:zombie", "WANTED_ELITE", "UNCOMMON", 1, 1, 6, 10, 10, 30, "minecraft:iron_ingot", 4));
        list.add(new BountyPoolEntry("minecraft:skeleton", "WANTED_ELITE", "UNCOMMON", 1, 1, 7, 11, 10, 32, "minecraft:arrow", 16));
        list.add(new BountyPoolEntry("minecraft:pillager", "WANTED_ELITE", "RARE", 1, 1, 10, 14, 8, 45, "minecraft:emerald", 5));
        list.add(new BountyPoolEntry("minecraft:enderman", "WANTED_ELITE", "LEGENDARY", 1, 1, 14, 20, 6, 65, "minecraft:ender_pearl", 4));
        list.add(new BountyPoolEntry("minecraft:vindicator", "WANTED_ELITE", "LEGENDARY", 1, 1, 15, 22, 6, 70, "minecraft:golden_apple", 1));
        list.add(new BountyPoolEntry("minecraft:ravager", "WANTED_ELITE", "LEGENDARY", 1, 1, 18, 26, 4, 85, "minecraft:saddle", 1));

        return list;
    }

    public static List<RewardShopEntry> defaultRewardShop() {
        List<RewardShopEntry> list = new ArrayList<>();
        list.add(new RewardShopEntry("minecraft:iron_ingot", 8, 3));
        list.add(new RewardShopEntry("minecraft:experience_bottle", 8, 5));
        list.add(new RewardShopEntry("minecraft:name_tag", 2, 4));
        list.add(new RewardShopEntry("minecraft:golden_apple", 2, 5));
        list.add(new RewardShopEntry("minecraft:ender_pearl", 4, 6));
        list.add(new RewardShopEntry("minecraft:diamond", 2, 10));
        list.add(new RewardShopEntry("wantedmobslayers:slayer_talisman", 1, 16));
        list.add(new RewardShopEntry("minecraft:netherite_scrap", 1, 24));
        return list;
    }

    public static class BountyPoolEntry {
        public String entityId = "minecraft:zombie";
        public String type = "HUNT_PACK";
        public String tier = "COMMON";
        public int minCount = 5;
        public int maxCount = 10;
        public int minCoins = 2;
        public int maxCoins = 4;
        public int weight = 10;
        public int rewardXp = 15;
        public String bonusItemId = "";
        public int bonusItemCount = 0;

        public BountyPoolEntry() {
        }

        public BountyPoolEntry(
                String entityId, String type, String tier,
                int minCount, int maxCount, int minCoins, int maxCoins,
                int weight, int rewardXp, String bonusItemId, int bonusItemCount
        ) {
            this.entityId = entityId;
            this.type = type;
            this.tier = tier;
            this.minCount = minCount;
            this.maxCount = maxCount;
            this.minCoins = minCoins;
            this.maxCoins = maxCoins;
            this.weight = weight;
            this.rewardXp = rewardXp;
            this.bonusItemId = bonusItemId;
            this.bonusItemCount = bonusItemCount;
        }
    }

    public static class RewardShopEntry {
        public String itemId = "minecraft:iron_ingot";
        public int count = 1;
        public int costCoins = 3;

        public RewardShopEntry() {
        }

        public RewardShopEntry(String itemId, int count, int costCoins) {
            this.itemId = itemId;
            this.count = count;
            this.costCoins = costCoins;
        }
    }
}
