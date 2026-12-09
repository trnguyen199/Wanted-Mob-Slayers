package com.wantedmobslayers.block;

import com.wantedmobslayers.bounty.BountyBoardOffer;
import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.bounty.BountyGenerator;
import com.wantedmobslayers.bounty.BountyRewardHelper;
import com.wantedmobslayers.bounty.BountyType;
import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.config.WantedMobSlayersConfig;
import com.wantedmobslayers.menu.BountyBoardContainer;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores active bounty offers and refresh timing for a Bounty Board block (1.16.5).
 */
public class BountyBoardTileEntity extends TileEntity implements INamedContainerProvider {
    private final List<BountyBoardOffer> offers = new ArrayList<>();
    private long lastRefreshTime = -1L;

    public BountyBoardTileEntity() {
        super(ModRegistries.BOUNTY_BOARD_TILE_ENTITY.get());
    }

    public void ensureInitializedAndFresh() {
        if (!(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld serverLevel = (ServerWorld) this.level;
        long now = serverLevel.getGameTime();
        long refreshTicks = ModConfigManager.get().boardRefreshMinutes * 60L * 20L;
        if (lastRefreshTime < 0 || offers.isEmpty() || (now - lastRefreshTime) >= refreshTicks) {
            refreshOffers(serverLevel);
        }
    }

    public void refreshOffers(ServerWorld serverLevel) {
        offers.clear();
        offers.addAll(BountyGenerator.generateOffers(ModConfigManager.get(), serverLevel.random, true));
        lastRefreshTime = serverLevel.getGameTime();
        setChanged();
    }

    public int getSecondsUntilRefresh() {
        if (!(this.level instanceof ServerWorld) || lastRefreshTime < 0) {
            return 0;
        }
        ServerWorld serverLevel = (ServerWorld) this.level;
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
                this.worldPosition,
                Collections.unmodifiableList(new ArrayList<>(offers)),
                shopViews,
                getSecondsUntilRefresh(),
                config.rerollCostEmeralds
        );
    }

    public boolean acceptOffer(ServerPlayerEntity player, int offerIndex) {
        ensureInitializedAndFresh();
        if (offerIndex < 0 || offerIndex >= offers.size()) {
            return false;
        }
        BountyBoardOffer offer = offers.get(offerIndex);
        if (offer.taken()) {
            player.displayClientMessage(
                    new TranslationTextComponent("message.wantedmobslayers.offer_already_taken").withStyle(TextFormatting.RED),
                    true
            );
            return false;
        }

        WantedMobSlayersConfig config = ModConfigManager.get();
        int activeCount = BountyRewardHelper.countActiveContracts(player);
        if (activeCount >= config.maxActiveContractsPerPlayer) {
            player.displayClientMessage(
                    new TranslationTextComponent("message.wantedmobslayers.max_contracts", config.maxActiveContractsPerPlayer)
                            .withStyle(TextFormatting.RED),
                    true
            );
            return false;
        }

        BountyContractData contractData = offer.toContractData();
        if (contractData.bountyType() == BountyType.WANTED_ELITE && this.level instanceof ServerWorld) {
            ServerWorld serverLevel = (ServerWorld) this.level;
            double angle = serverLevel.random.nextDouble() * Math.PI * 2.0;
            int minDist = config.eliteSpawnDistanceMin;
            int maxDist = config.eliteSpawnDistanceMax;
            int dist = minDist + serverLevel.random.nextInt(Math.max(1, maxDist - minDist + 1));
            int targetX = this.worldPosition.getX() + (int) Math.round(Math.cos(angle) * dist);
            int targetZ = this.worldPosition.getZ() + (int) Math.round(Math.sin(angle) * dist);
            contractData = contractData.withLocationHint(targetX, targetZ);
        }

        ItemStack contractStack = new ItemStack(ModRegistries.BOUNTY_CONTRACT.get());
        BountyContractData.set(contractStack, contractData);
        BountyRewardHelper.giveOrDrop(player, contractStack);

        offers.set(offerIndex, offer.markTaken());
        setChanged();

        if (config.enableSoundNotifications) {
            player.level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.BOOK_PAGE_TURN,
                    SoundCategory.PLAYERS,
                    0.9F,
                    1.0F
            );
        }

        player.displayClientMessage(
                new TranslationTextComponent("message.wantedmobslayers.contract_accepted").withStyle(TextFormatting.GREEN),
                true
        );
        return true;
    }

    public boolean rerollWithEmeralds(ServerPlayerEntity player) {
        if (!(this.level instanceof ServerWorld)) {
            return false;
        }
        ServerWorld serverLevel = (ServerWorld) this.level;
        int cost = ModConfigManager.get().rerollCostEmeralds;
        if (cost > 0 && !BountyRewardHelper.consumeItemFromInventory(player, Items.EMERALD, cost)) {
            player.displayClientMessage(
                    new TranslationTextComponent("message.wantedmobslayers.not_enough_emeralds", cost)
                            .withStyle(TextFormatting.RED),
                    true
            );
            return false;
        }
        refreshOffers(serverLevel);
        if (ModConfigManager.get().enableSoundNotifications) {
            player.level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT,
                    SoundCategory.BLOCKS,
                    0.85F,
                    1.05F
            );
        }
        player.displayClientMessage(
                new TranslationTextComponent("message.wantedmobslayers.board_refreshed").withStyle(TextFormatting.AQUA),
                true
        );
        return true;
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        tag.putLong("LastRefreshTime", lastRefreshTime);
        ListNBT list = new ListNBT();
        for (BountyBoardOffer offer : offers) {
            list.add(offer.toTag());
        }
        tag.put("Offers", list);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        lastRefreshTime = tag.contains("LastRefreshTime") ? tag.getLong("LastRefreshTime") : -1L;
        offers.clear();
        if (tag.contains("Offers", Constants.NBT.TAG_LIST)) {
            ListNBT list = tag.getList("Offers", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                offers.add(BountyBoardOffer.fromTag(list.getCompound(i)));
            }
        }
    }

    @Override
    public ITextComponent getDisplayName() {
        return new TranslationTextComponent("block.wantedmobslayers.bounty_board");
    }

    @Override
    public Container createMenu(int containerId, PlayerInventory playerInventory, PlayerEntity player) {
        return new BountyBoardContainer(containerId, playerInventory, createOpenData());
    }
}
