package com.wantedmobslayers.bounty;

import com.wantedmobslayers.block.BountyBoardTileEntity;
import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.config.WantedMobSlayersConfig;
import com.wantedmobslayers.menu.BountyBoardContainer;
import com.wantedmobslayers.network.ForgeNetworking;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Core gameplay event handlers for 1.16.5 Forge.
 */
public final class BountyEventHandlers {
    private static final ThreadLocal<Boolean> APPLYING_TALISMAN_BONUS = new ThreadLocal<Boolean>() {
        @Override
        protected Boolean initialValue() {
            return Boolean.FALSE;
        }
    };
    private static long tickCounter = 0L;

    private BountyEventHandlers() {
    }

    public static void onServerTick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        tickCounter++;
        WantedMobSlayersConfig config = ModConfigManager.get();

        if (tickCounter % 40 == 0) {
            for (ServerPlayerEntity player : server.getPlayerList().getPlayers()) {
                WantedEliteManager.checkAndSpawnForPlayer(player);
            }
        }

        if (config.enableNaturalVillageSpawn && (tickCounter % config.villageCheckIntervalTicks == 0)) {
            for (ServerPlayerEntity player : server.getPlayerList().getPlayers()) {
                VillageBoardPlacer.tryPlaceNearPlayer(player);
            }
        }
    }

    public static void onAfterDamage(LivingEntity entity, DamageSource source, float damageTaken) {
        if (Boolean.TRUE.equals(APPLYING_TALISMAN_BONUS.get()) || damageTaken <= 0.0F || !entity.isAlive()) {
            return;
        }
        if (!(entity instanceof MobEntity)) {
            return;
        }
        Entity attacker = source.getEntity();
        if (!(attacker instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) attacker;

        double bonusMult = ModConfigManager.get().talismanBonusDamageMultiplier;
        if (bonusMult <= 0.0 || !BountyRewardHelper.hasSlayerTalisman(player)) {
            return;
        }

        ResourceLocation killedTypeId = Registry.ENTITY_TYPE.getKey(entity.getType());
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
            APPLYING_TALISMAN_BONUS.set(Boolean.TRUE);
            entity.hurt(DamageSource.playerAttack(player), extraDamage);
        } finally {
            APPLYING_TALISMAN_BONUS.set(Boolean.FALSE);
        }
    }

    public static void onEntityDeath(LivingEntity entity, DamageSource damageSource) {
        Entity attacker = damageSource.getEntity();
        if (!(attacker instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) attacker;

        ResourceLocation entityTypeId = Registry.ENTITY_TYPE.getKey(entity.getType());
        String killedId = entityTypeId.toString();
        String killedBountyTag = WantedEliteManager.getBountyIdTag(entity);
        boolean wasElite = WantedEliteManager.isEliteMob(entity);

        PlayerInventory inv = player.inventory;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() != ModRegistries.BOUNTY_CONTRACT.get()) {
                continue;
            }
            BountyContractData data = BountyContractData.get(stack);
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
            BountyContractData.set(stack, updated);

            if (updated.isCompleted()) {
                if (ModConfigManager.get().enableSoundNotifications) {
                    player.level.playSound(
                            null,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            SoundEvents.PLAYER_LEVELUP,
                            SoundCategory.PLAYERS,
                            0.75F,
                            1.25F
                    );
                }
                player.displayClientMessage(
                        new TranslationTextComponent("message.wantedmobslayers.bounty_completed_actionbar")
                                .withStyle(TextFormatting.GREEN, TextFormatting.BOLD),
                        true
                );
            } else {
                if (ModConfigManager.get().enableSoundNotifications) {
                    player.level.playSound(
                            null,
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            SoundEvents.EXPERIENCE_ORB_PICKUP,
                            SoundCategory.PLAYERS,
                            0.5F,
                            1.1F
                    );
                }
                player.displayClientMessage(
                        new TranslationTextComponent(
                                "message.wantedmobslayers.bounty_progress_actionbar",
                                entity.getType().getDescription(),
                                updated.currentCount(),
                                updated.requiredCount()
                        ).withStyle(TextFormatting.YELLOW),
                        true
                );
            }
            break;
        }
    }

    public static void handleBoardAction(ServerPlayerEntity player, BlockPos boardPos, BountyBoardAction action, int index) {
        if (!(player.containerMenu instanceof BountyBoardContainer)) {
            return;
        }
        BountyBoardContainer menu = (BountyBoardContainer) player.containerMenu;
        if (!menu.getOpenData().boardPos().equals(boardPos)) {
            return;
        }
        if (player.distanceToSqr(boardPos.getX() + 0.5, boardPos.getY() + 0.5, boardPos.getZ() + 0.5) > 64.0) {
            return;
        }
        TileEntity te = player.level.getBlockEntity(boardPos);
        if (!(te instanceof BountyBoardTileEntity)) {
            return;
        }
        BountyBoardTileEntity board = (BountyBoardTileEntity) te;

        switch (action) {
            case ACCEPT_OFFER:
                board.acceptOffer(player, index);
                break;
            case CLAIM_ALL:
                BountyRewardHelper.claimAllCompletedContracts(player);
                break;
            case REROLL:
                board.rerollWithEmeralds(player);
                break;
            case BUY_SHOP:
                BountyRewardHelper.purchaseShopEntry(player, index);
                break;
        }

        BountyBoardOpenData updated = board.createOpenData();
        menu.updateOpenData(updated);
        ForgeNetworking.sendBoardSyncToPlayer(player, updated);
    }
}
