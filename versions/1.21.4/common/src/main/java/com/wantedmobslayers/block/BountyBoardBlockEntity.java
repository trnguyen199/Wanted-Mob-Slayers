package com.wantedmobslayers.block;

import com.wantedmobslayers.bounty.BountyBoardOffer;
import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.bounty.BountyGenerator;
import com.wantedmobslayers.bounty.BountyRewardHelper;
import com.wantedmobslayers.bounty.BountyType;
import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.config.WantedMobSlayersConfig;
import com.wantedmobslayers.menu.BountyBoardMenu;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores active bounty offers and refresh timing for a Bounty Board block.
 */
public class BountyBoardBlockEntity extends BlockEntity implements MenuProvider {
    private final List<BountyBoardOffer> offers = new ArrayList<>();
    private long lastRefreshTime = -1L;

    public BountyBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistries.BOUNTY_BOARD_BLOCK_ENTITY.get(), pos, state);
    }

    public void ensureInitializedAndFresh() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        long now = serverLevel.getGameTime();
        long refreshTicks = ModConfigManager.get().boardRefreshMinutes * 60L * 20L;
        if (lastRefreshTime < 0 || offers.isEmpty() || (now - lastRefreshTime) >= refreshTicks) {
            refreshOffers(serverLevel);
        }
    }

    public void refreshOffers(ServerLevel serverLevel) {
        offers.clear();
        offers.addAll(BountyGenerator.generateOffers(ModConfigManager.get(), serverLevel.getRandom()::nextInt, true));
        lastRefreshTime = serverLevel.getGameTime();
        setChanged();
    }

    public int getSecondsUntilRefresh() {
        if (!(level instanceof ServerLevel serverLevel) || lastRefreshTime < 0) {
            return 0;
        }
        long refreshTicks = ModConfigManager.get().boardRefreshMinutes * 60L * 20L;
        long elapsed = serverLevel.getGameTime() - lastRefreshTime;
        long remaining = Math.max(0L, refreshTicks - elapsed);
        return (int) (remaining / 20L);
    }

    public List<BountyBoardOffer> getOffers() {
        return offers;
    }

    public BountyBoardOpenData createOpenData() {
        ensureInitializedAndFresh();
        WantedMobSlayersConfig config = ModConfigManager.get();
        List<BountyBoardOpenData.ShopOfferView> shopViews = new ArrayList<>();
        for (WantedMobSlayersConfig.RewardShopEntry entry : config.rewardShop) {
            shopViews.add(new BountyBoardOpenData.ShopOfferView(entry.itemId, entry.count, entry.costCoins));
        }
        return new BountyBoardOpenData(
                worldPosition,
                List.copyOf(offers),
                shopViews,
                getSecondsUntilRefresh(),
                config.rerollCostEmeralds
        );
    }

    public boolean acceptOffer(ServerPlayer player, int offerIndex) {
        ensureInitializedAndFresh();
        if (offerIndex < 0 || offerIndex >= offers.size()) {
            return false;
        }
        BountyBoardOffer offer = offers.get(offerIndex);
        if (offer.taken()) {
            player.displayClientMessage(
                    Component.translatable("message.wantedmobslayers.offer_already_taken").withStyle(ChatFormatting.RED),
                    true
            );
            return false;
        }

        WantedMobSlayersConfig config = ModConfigManager.get();
        int activeCount = BountyRewardHelper.countActiveContracts(player);
        if (activeCount >= config.maxActiveContractsPerPlayer) {
            player.displayClientMessage(
                    Component.translatable("message.wantedmobslayers.max_contracts", config.maxActiveContractsPerPlayer)
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return false;
        }

        BountyContractData contractData = offer.toContractData();
        if (contractData.bountyType() == BountyType.WANTED_ELITE && level instanceof ServerLevel serverLevel) {
            double angle = serverLevel.getRandom().nextDouble() * Math.PI * 2.0;
            int minDist = config.eliteSpawnDistanceMin;
            int maxDist = config.eliteSpawnDistanceMax;
            int dist = minDist + serverLevel.getRandom().nextInt(Math.max(1, maxDist - minDist + 1));
            int targetX = worldPosition.getX() + (int) Math.round(Math.cos(angle) * dist);
            int targetZ = worldPosition.getZ() + (int) Math.round(Math.sin(angle) * dist);
            contractData = contractData.withLocationHint(targetX, targetZ);
        }

        ItemStack contractStack = new ItemStack(ModRegistries.BOUNTY_CONTRACT.get());
        contractStack.set(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get(), contractData);
        BountyRewardHelper.giveOrDrop(player, contractStack);

        offers.set(offerIndex, offer.markTaken());
        setChanged();

        if (config.enableSoundNotifications) {
            player.level().playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.BOOK_PAGE_TURN,
                    SoundSource.PLAYERS,
                    0.9F,
                    1.0F
            );
        }

        player.displayClientMessage(
                Component.translatable("message.wantedmobslayers.contract_accepted").withStyle(ChatFormatting.GREEN),
                true
        );
        return true;
    }

    public boolean rerollWithEmeralds(ServerPlayer player) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        int cost = ModConfigManager.get().rerollCostEmeralds;
        if (cost > 0 && !BountyRewardHelper.consumeItemFromInventory(player, Items.EMERALD, cost)) {
            player.displayClientMessage(
                    Component.translatable("message.wantedmobslayers.not_enough_emeralds", cost)
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return false;
        }
        refreshOffers(serverLevel);
        if (ModConfigManager.get().enableSoundNotifications) {
            player.level().playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT,
                    SoundSource.BLOCKS,
                    0.85F,
                    1.05F
            );
        }
        player.displayClientMessage(
                Component.translatable("message.wantedmobslayers.board_refreshed").withStyle(ChatFormatting.AQUA),
                true
        );
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLong("LastRefreshTime", lastRefreshTime);
        ListTag list = new ListTag();
        for (BountyBoardOffer offer : offers) {
            list.add(offer.toTag());
        }
        tag.put("Offers", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lastRefreshTime = tag.contains("LastRefreshTime") ? tag.getLong("LastRefreshTime") : -1L;
        offers.clear();
        if (tag.contains("Offers", Tag.TAG_LIST)) {
            ListTag list = tag.getList("Offers", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                offers.add(BountyBoardOffer.fromTag(list.getCompound(i)));
            }
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.wantedmobslayers.bounty_board");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new BountyBoardMenu(containerId, playerInventory, createOpenData());
    }
}
