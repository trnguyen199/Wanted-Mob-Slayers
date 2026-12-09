package com.wantedmobslayers.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.wantedmobslayers.Constants;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads, validates, and saves {@link WantedMobSlayersConfig}.
 */
public final class ModConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static WantedMobSlayersConfig instance = new WantedMobSlayersConfig();

    private ModConfigManager() {
    }

    public static WantedMobSlayersConfig get() {
        return instance;
    }

    public static Path getDefaultConfigPath() {
        return FMLPaths.CONFIGDIR.get().resolve("wantedmobslayers.json");
    }

    public static WantedMobSlayersConfig load() {
        return loadFromPath(getDefaultConfigPath());
    }

    public static WantedMobSlayersConfig reload() {
        return load();
    }

    public static WantedMobSlayersConfig loadFromPath(Path path) {
        WantedMobSlayersConfig loaded = null;
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                loaded = GSON.fromJson(reader, WantedMobSlayersConfig.class);
            } catch (IOException | JsonSyntaxException e) {
                Constants.LOG.error("Failed to read config at {}, falling back to defaults.", path, e);
            }
        }

        if (loaded == null) {
            loaded = new WantedMobSlayersConfig();
        }

        sanitize(loaded);
        instance = loaded;
        saveToPath(path, loaded);
        return loaded;
    }

    public static void saveToPath(Path path, WantedMobSlayersConfig config) {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            Constants.LOG.error("Failed to write config to {}", path, e);
        }
    }

    public static void sanitize(WantedMobSlayersConfig cfg) {
        cfg.villageCheckIntervalTicks = Math.max(20, cfg.villageCheckIntervalTicks);
        cfg.villageBoardSearchRadius = Math.max(8, Math.min(96, cfg.villageBoardSearchRadius));
        cfg.boardOfferCount = Math.max(1, Math.min(6, cfg.boardOfferCount));
        cfg.boardRefreshMinutes = Math.max(1, cfg.boardRefreshMinutes);
        cfg.rerollCostEmeralds = Math.max(0, cfg.rerollCostEmeralds);
        cfg.maxActiveContractsPerPlayer = Math.max(1, Math.min(18, cfg.maxActiveContractsPerPlayer));

        cfg.eliteSpawnDistanceMin = Math.max(16, cfg.eliteSpawnDistanceMin);
        cfg.eliteSpawnDistanceMax = Math.max(cfg.eliteSpawnDistanceMin + 8, cfg.eliteSpawnDistanceMax);
        cfg.eliteTriggerRadius = Math.max(12, Math.min(64, cfg.eliteTriggerRadius));
        cfg.eliteHealthMultiplier = Math.max(1.0, Math.min(10.0, cfg.eliteHealthMultiplier));
        cfg.eliteDamageMultiplier = Math.max(1.0, Math.min(5.0, cfg.eliteDamageMultiplier));
        cfg.talismanBonusDamageMultiplier = Math.max(0.0, Math.min(2.0, cfg.talismanBonusDamageMultiplier));

        if (cfg.bountyPool == null || cfg.bountyPool.isEmpty()) {
            cfg.bountyPool = WantedMobSlayersConfig.defaultBountyPool();
        } else {
            for (WantedMobSlayersConfig.BountyPoolEntry entry : cfg.bountyPool) {
                if (isNullOrBlank(entry.entityId)) {
                    entry.entityId = "minecraft:zombie";
                }
                if (isNullOrBlank(entry.type)) {
                    entry.type = "HUNT_PACK";
                }
                if (isNullOrBlank(entry.tier)) {
                    entry.tier = "COMMON";
                }
                entry.minCount = Math.max(1, entry.minCount);
                entry.maxCount = Math.max(entry.minCount, entry.maxCount);
                entry.minCoins = Math.max(1, entry.minCoins);
                entry.maxCoins = Math.max(entry.minCoins, entry.maxCoins);
                entry.weight = Math.max(1, entry.weight);
                entry.rewardXp = Math.max(0, entry.rewardXp);
                if (entry.bonusItemId == null) {
                    entry.bonusItemId = "";
                }
                entry.bonusItemCount = Math.max(0, entry.bonusItemCount);
            }
        }

        if (cfg.rewardShop == null || cfg.rewardShop.isEmpty()) {
            cfg.rewardShop = WantedMobSlayersConfig.defaultRewardShop();
        } else {
            for (WantedMobSlayersConfig.RewardShopEntry entry : cfg.rewardShop) {
                if (isNullOrBlank(entry.itemId)) {
                    entry.itemId = "minecraft:iron_ingot";
                }
                entry.count = Math.max(1, Math.min(64, entry.count));
                entry.costCoins = Math.max(1, entry.costCoins);
            }
        }
    }

    private static boolean isNullOrBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
