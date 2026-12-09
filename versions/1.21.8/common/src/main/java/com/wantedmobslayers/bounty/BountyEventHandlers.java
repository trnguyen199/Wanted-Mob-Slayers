package com.wantedmobslayers.bounty;

import com.wantedmobslayers.block.BountyBoardBlockEntity;
import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.config.WantedMobSlayersConfig;
import com.wantedmobslayers.menu.BountyBoardMenu;
import com.wantedmobslayers.platform.Services;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Loader-agnostic gameplay event handlers invoked by Fabric, NeoForge, and Forge adapters.
 */
public final class BountyEventHandlers {
    private static final ThreadLocal<Boolean> APPLYING_TALISMAN_BONUS = ThreadLocal.withInitial(() -> false);
    private static long tickCounter = 0L;

    private BountyEventHandlers() {
    }

    public static void onServerTick(MinecraftServer server) {
        tickCounter++;
        WantedMobSlayersConfig config = ModConfigManager.get();

        if (tickCounter % 40 == 0) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                WantedEliteManager.checkAndSpawnForPlayer(player);
            }
        }

        if (config.enableNaturalVillageSpawn && (tickCounter % config.villageCheckIntervalTicks == 0)) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                VillageBoardPlacer.tryPlaceNearPlayer(player);
            }
        }
    }

    public static void onAfterDamage(LivingEntity entity, DamageSource source, float damageTaken) {
        if (APPLYING_TALISMAN_BONUS.get() || damageTaken <= 0.0F || !entity.isAlive()) {
            return;
        }
        if (!(entity instanceof Mob)) {
            return;
        }
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        double bonusMult = ModConfigManager.get().talismanBonusDamageMultiplier;
        if (bonusMult <= 0.0 || !BountyRewardHelper.hasSlayerTalisman(player)) {
            return;
        }

        ResourceLocation killedTypeId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        boolean isBountyTarget = WantedEliteManager.isEliteMob(entity)
                || BountyRewardHelper.hasActiveContractForEntity(player, killedTypeId.toString());

        if (!isBountyTarget) {
            return;
        }

        float extraDamage = (float) (damageTaken * bonusMult);
        if (extraDamage <= 0.05F) {
            return;
        }

        try {
            APPLYING_TALISMAN_BONUS.set(true);
            if (entity.level() instanceof ServerLevel serverLevel) {
                entity.hurtServer(serverLevel, player.damageSources().playerAttack(player), extraDamage);
            }
        } finally {
            APPLYING_TALISMAN_BONUS.set(false);
        }
    }

    public static void onEntityDeath(LivingEntity entity, DamageSource damageSource) {
        Entity attacker = damageSource.getEntity();
        if (!(attacker instanceof ServerPlayer player)) {
            return;
        }

        ResourceLocation entityTypeId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        String killedId = entityTypeId.toString();
        String killedBountyTag = WantedEliteManager.getBountyIdTag(entity);
        boolean wasElite = WantedEliteManager.isEliteMob(entity);

        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.is(ModRegistries.BOUNTY_CONTRACT.get())) {
                continue;
            }
            BountyContractData data = stack.get(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get());
            if (data == null || data.claimed() || data.isCompleted()) {
                continue;
            }

            boolean matches;
            if (data.bountyType() == BountyType.WANTED_ELITE) {
                if (killedBountyTag != null) {
                    matches = killedBountyTag.equals(data.bountyId());
                } else {
                    matches = wasElite && data.targetEntityId().equals(killedId);
                }
            } else {
                matches = data.targetEntityId().equals(killedId);
            }

            if (!matches) {
                continue;
            }

            BountyContractData updated = data.withIncrementedProgress();
            stack.set(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get(), updated);

            if (updated.isCompleted()) {
                if (ModConfigManager.get().enableSoundNotifications) {
                    player.level().playSound(
                            null,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            SoundEvents.PLAYER_LEVELUP,
                            SoundSource.PLAYERS,
                            0.75F,
                            1.25F
                    );
                }
                player.displayClientMessage(
                        Component.translatable("message.wantedmobslayers.bounty_completed_actionbar")
                                .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD),
                        true
                );
            } else {
                if (ModConfigManager.get().enableSoundNotifications) {
                    player.level().playSound(
                            null,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            SoundEvents.EXPERIENCE_ORB_PICKUP,
                            SoundSource.PLAYERS,
                            0.5F,
                            1.1F
                    );
                }
                player.displayClientMessage(
                        Component.translatable(
                                "message.wantedmobslayers.bounty_progress_actionbar",
                                entity.getType().getDescription(),
                                updated.currentCount(),
                                updated.requiredCount()
                        ).withStyle(ChatFormatting.YELLOW),
                        true
                );
            }
            break;
        }
    }

    public static void handleBoardAction(ServerPlayer player, BlockPos boardPos, BountyBoardAction action, int index) {
        if (!(player.containerMenu instanceof BountyBoardMenu menu)) {
            return;
        }
        if (!menu.getOpenData().boardPos().equals(boardPos)) {
            return;
        }
        if (player.distanceToSqr(boardPos.getX() + 0.5, boardPos.getY() + 0.5, boardPos.getZ() + 0.5) > 64.0) {
            return;
        }
        if (!(player.level().getBlockEntity(boardPos) instanceof BountyBoardBlockEntity board)) {
            return;
        }

        switch (action) {
            case ACCEPT_OFFER -> board.acceptOffer(player, index);
            case CLAIM_ALL -> BountyRewardHelper.claimAllCompletedContracts(player);
            case REROLL -> board.rerollWithEmeralds(player);
            case BUY_SHOP -> BountyRewardHelper.purchaseShopEntry(player, index);
        }

        BountyBoardOpenData updated = board.createOpenData();
        menu.updateOpenData(updated);
        Services.PLATFORM.sendBoardSyncToPlayer(player, updated);
    }
}
