package com.wantedmobslayers;

import com.wantedmobslayers.bounty.BountyBoardOffer;
import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.bounty.BountyGenerator;
import com.wantedmobslayers.bounty.BountyTier;
import com.wantedmobslayers.bounty.BountyType;
import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.config.WantedMobSlayersConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BountySystemTest {
    @Test
    void configLoadSaveAndSanitizeRoundTrip(@TempDir Path tempDir) {
        Path configPath = tempDir.resolve("wantedmobslayers.json");
        WantedMobSlayersConfig initial = ModConfigManager.loadFromPath(configPath);
        assertTrue(Files.exists(configPath));
        assertFalse(initial.bountyPool.isEmpty());
        assertFalse(initial.rewardShop.isEmpty());

        initial.boardOfferCount = 99;
        initial.maxActiveContractsPerPlayer = 0;
        ModConfigManager.sanitize(initial);
        assertEquals(6, initial.boardOfferCount);
        assertEquals(1, initial.maxActiveContractsPerPlayer);
    }

    @Test
    void contractProgressAndClaimLifecycle() {
        BountyContractData data = new BountyContractData(
                "test-uuid",
                BountyType.HUNT_PACK,
                BountyTier.UNCOMMON,
                "minecraft:skeleton",
                "",
                3,
                0,
                5,
                25,
                "minecraft:emerald",
                2,
                false,
                0,
                0,
                false,
                false
        );

        assertFalse(data.isCompleted());
        assertFalse(data.canClaim());

        data = data.withIncrementedProgress();
        assertEquals(1, data.currentCount());
        data = data.withIncrementedProgress().withIncrementedProgress();
        assertEquals(3, data.currentCount());
        assertTrue(data.isCompleted());
        assertTrue(data.canClaim());

        data = data.withIncrementedProgress();
        assertEquals(3, data.currentCount());

        data = data.withClaimed();
        assertFalse(data.canClaim());
    }

    @Test
    void bountyGeneratorRespectsOfferCountAndEliteTitles() {
        WantedMobSlayersConfig cfg = new WantedMobSlayersConfig();
        cfg.boardOfferCount = 5;
        cfg.bountyPool = Collections.singletonList(
                new WantedMobSlayersConfig.BountyPoolEntry(
                        "minecraft:pillager", "WANTED_ELITE", "RARE",
                        1, 1, 10, 14, 10, 45, "minecraft:emerald", 3
                )
        );

        List<BountyBoardOffer> offers = BountyGenerator.generateOffers(cfg, new Random(42L), false);
        assertEquals(5, offers.size());
        for (BountyBoardOffer offer : offers) {
            assertEquals(BountyType.WANTED_ELITE, offer.bountyType());
            assertEquals(BountyTier.RARE, offer.tier());
            assertEquals(1, offer.requiredCount());
            assertFalse(offer.wantedTitle().trim().isEmpty());
            assertTrue(offer.rewardCoins() >= 10 && offer.rewardCoins() <= 14);

            BountyContractData contract = offer.toContractData();
            assertEquals(offer.targetEntityId(), contract.targetEntityId());
            assertEquals(0, contract.currentCount());
            assertFalse(contract.isCompleted());
        }
    }
}
