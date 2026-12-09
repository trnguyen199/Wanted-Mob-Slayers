package com.wantedmobslayers.bounty;

import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.config.WantedMobSlayersConfig;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared server-side helpers for contract inspection, rewards, and talisman checks.
 */
public final class BountyRewardHelper {
    private BountyRewardHelper() {
    }

    public static int countActiveContracts(ServerPlayerEntity player) {
        int count = 0;
        PlayerInventory inv = player.inventory;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() == ModRegistries.BOUNTY_CONTRACT.get()) {
                BountyContractData data = BountyContractData.get(stack);
                if (data != null && !data.claimed()) {
                    count++;
                }
            }
        }
        return count;
    }

    public static boolean hasSlayerTalisman(ServerPlayerEntity player) {
        PlayerInventory inv = player.inventory;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).getItem() == ModRegistries.SLAYER_TALISMAN.get()) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasActiveContractForEntity(ServerPlayerEntity player, String entityId) {
        PlayerInventory inv = player.inventory;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() == ModRegistries.BOUNTY_CONTRACT.get()) {
                BountyContractData data = BountyContractData.get(stack);
                if (data != null && !data.claimed() && !data.isCompleted() && data.targetEntityId().equals(entityId)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static List<ItemStack> getClaimableContracts(ServerPlayerEntity player) {
        List<ItemStack> list = new ArrayList<>();
        PlayerInventory inv = player.inventory;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() == ModRegistries.BOUNTY_CONTRACT.get()) {
                BountyContractData data = BountyContractData.get(stack);
                if (data != null && data.canClaim()) {
                    list.add(stack);
                }
            }
        }
        return list;
    }

    public static boolean claimContract(ServerPlayerEntity player, ItemStack contractStack) {
        BountyContractData data = BountyContractData.get(contractStack);
        if (data == null || !data.canClaim()) {
            return false;
        }

        contractStack.shrink(1);

        if (data.rewardCoins() > 0) {
            giveOrDrop(player, new ItemStack(ModRegistries.ANCIENT_COIN.get(), data.rewardCoins()));
        }

        if (data.rewardXp() > 0) {
            player.giveExperiencePoints(data.rewardXp());
        }

        if (!data.bonusItemId().isEmpty() && data.bonusItemCount() > 0) {
            ResourceLocation itemIdent = ResourceLocation.tryParse(data.bonusItemId());
            if (itemIdent != null && Registry.ITEM.containsKey(itemIdent)) {
                Item bonusItem = Registry.ITEM.get(itemIdent);
                int remaining = data.bonusItemCount();
                int maxStack = Math.max(1, bonusItem.getMaxStackSize());
                while (remaining > 0) {
                    int give = Math.min(remaining, maxStack);
                    giveOrDrop(player, new ItemStack(bonusItem, give));
                    remaining -= give;
                }
            }
        }

        if (ModConfigManager.get().enableSoundNotifications) {
            player.level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                    SoundCategory.PLAYERS,
                    0.85F,
                    1.15F
            );
        }

        player.displayClientMessage(
                new TranslationTextComponent("message.wantedmobslayers.bounty_claimed", data.rewardCoins(), data.rewardXp())
                        .withStyle(TextFormatting.GREEN),
                false
        );
        return true;
    }

    public static int claimAllCompletedContracts(ServerPlayerEntity player) {
        List<ItemStack> claimable = getClaimableContracts(player);
        int claimedCount = 0;
        for (ItemStack stack : claimable) {
            if (claimContract(player, stack)) {
                claimedCount++;
            }
        }
        return claimedCount;
    }

    public static int countItemInInventory(ServerPlayerEntity player, Item item) {
        int total = 0;
        PlayerInventory inv = player.inventory;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() == item) {
                total += stack.getCount();
            }
        }
        return total;
    }

    public static boolean consumeItemFromInventory(ServerPlayerEntity player, Item item, int amount) {
        if (amount <= 0) {
            return true;
        }
        if (countItemInInventory(player, item) < amount) {
            return false;
        }
        int remaining = amount;
        PlayerInventory inv = player.inventory;
        for (int i = 0; i < inv.getContainerSize() && remaining > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() == item) {
                int take = Math.min(remaining, stack.getCount());
                stack.shrink(take);
                remaining -= take;
            }
        }
        return true;
    }

    public static void giveOrDrop(ServerPlayerEntity player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (!player.inventory.add(stack.copy())) {
            player.drop(stack.copy(), false);
        }
    }

    public static boolean purchaseShopEntry(ServerPlayerEntity player, int shopIndex) {
        WantedMobSlayersConfig config = ModConfigManager.get();
        if (shopIndex < 0 || shopIndex >= config.rewardShop.size()) {
            return false;
        }
        WantedMobSlayersConfig.RewardShopEntry entry = config.rewardShop.get(shopIndex);
        ResourceLocation itemIdent = ResourceLocation.tryParse(entry.itemId);
        if (itemIdent == null || !Registry.ITEM.containsKey(itemIdent)) {
            player.displayClientMessage(
                    new TranslationTextComponent("message.wantedmobslayers.invalid_shop_item").withStyle(TextFormatting.RED),
                    true
            );
            return false;
        }

        if (!consumeItemFromInventory(player, ModRegistries.ANCIENT_COIN.get(), entry.costCoins)) {
            player.displayClientMessage(
                    new TranslationTextComponent("message.wantedmobslayers.not_enough_coins", entry.costCoins)
                            .withStyle(TextFormatting.RED),
                    true
            );
            return false;
        }

        Item item = Registry.ITEM.get(itemIdent);
        ItemStack purchased = new ItemStack(item, Math.max(1, entry.count));
        giveOrDrop(player, purchased);

        if (config.enableSoundNotifications) {
            player.level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundCategory.PLAYERS,
                    0.8F,
                    1.2F
            );
        }

        player.displayClientMessage(
                new TranslationTextComponent("message.wantedmobslayers.shop_purchased", purchased.getCount(), purchased.getHoverName())
                        .withStyle(TextFormatting.GOLD),
                true
        );
        return true;
    }
}
