package com.wantedmobslayers.bounty;

import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.config.WantedMobSlayersConfig;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared server-side helpers for contract inspection, rewards, and talisman checks.
 */
public final class BountyRewardHelper {
    private BountyRewardHelper() {
    }

    public static int countActiveContracts(ServerPlayer player) {
        int count = 0;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(ModRegistries.BOUNTY_CONTRACT.get())) {
                BountyContractData data = stack.get(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get());
                if (data != null && !data.claimed()) {
                    count++;
                }
            }
        }
        return count;
    }

    public static boolean hasSlayerTalisman(ServerPlayer player) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).is(ModRegistries.SLAYER_TALISMAN.get())) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasActiveContractForEntity(ServerPlayer player, String entityId) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(ModRegistries.BOUNTY_CONTRACT.get())) {
                BountyContractData data = stack.get(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get());
                if (data != null && !data.claimed() && !data.isCompleted() && data.targetEntityId().equals(entityId)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static List<ItemStack> getClaimableContracts(ServerPlayer player) {
        List<ItemStack> list = new ArrayList<>();
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(ModRegistries.BOUNTY_CONTRACT.get())) {
                BountyContractData data = stack.get(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get());
                if (data != null && data.canClaim()) {
                    list.add(stack);
                }
            }
        }
        return list;
    }

    public static boolean claimContract(ServerPlayer player, ItemStack contractStack) {
        BountyContractData data = contractStack.get(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get());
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
            if (itemIdent != null && BuiltInRegistries.ITEM.containsKey(itemIdent)) {
                Item bonusItem = BuiltInRegistries.ITEM.getValue(itemIdent);
                int remaining = data.bonusItemCount();
                int maxStack = Math.max(1, bonusItem.getDefaultMaxStackSize());
                while (remaining > 0) {
                    int give = Math.min(remaining, maxStack);
                    giveOrDrop(player, new ItemStack(bonusItem, give));
                    remaining -= give;
                }
            }
        }

        if (ModConfigManager.get().enableSoundNotifications) {
            player.level().playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                    SoundSource.PLAYERS,
                    0.85F,
                    1.15F
            );
        }

        player.displayClientMessage(
                Component.translatable("message.wantedmobslayers.bounty_claimed", data.rewardCoins(), data.rewardXp())
                        .withStyle(ChatFormatting.GREEN),
                false
        );
        return true;
    }

    public static int claimAllCompletedContracts(ServerPlayer player) {
        List<ItemStack> claimable = getClaimableContracts(player);
        int claimedCount = 0;
        for (ItemStack stack : claimable) {
            if (claimContract(player, stack)) {
                claimedCount++;
            }
        }
        return claimedCount;
    }

    public static int countItemInInventory(ServerPlayer player, Item item) {
        int total = 0;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    public static boolean consumeItemFromInventory(ServerPlayer player, Item item, int amount) {
        if (amount <= 0) {
            return true;
        }
        if (countItemInInventory(player, item) < amount) {
            return false;
        }
        int remaining = amount;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize() && remaining > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(item)) {
                int take = Math.min(remaining, stack.getCount());
                stack.shrink(take);
                remaining -= take;
            }
        }
        return true;
    }

    public static void giveOrDrop(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (!player.getInventory().add(stack.copy())) {
            player.drop(stack.copy(), false);
        }
    }

    public static boolean purchaseShopEntry(ServerPlayer player, int shopIndex) {
        WantedMobSlayersConfig config = ModConfigManager.get();
        if (shopIndex < 0 || shopIndex >= config.rewardShop.size()) {
            return false;
        }
        WantedMobSlayersConfig.RewardShopEntry entry = config.rewardShop.get(shopIndex);
        ResourceLocation itemIdent = ResourceLocation.tryParse(entry.itemId);
        if (itemIdent == null || !BuiltInRegistries.ITEM.containsKey(itemIdent)) {
            player.displayClientMessage(
                    Component.translatable("message.wantedmobslayers.invalid_shop_item").withStyle(ChatFormatting.RED),
                    true
            );
            return false;
        }

        if (!consumeItemFromInventory(player, ModRegistries.ANCIENT_COIN.get(), entry.costCoins)) {
            player.displayClientMessage(
                    Component.translatable("message.wantedmobslayers.not_enough_coins", entry.costCoins)
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return false;
        }

        Item item = BuiltInRegistries.ITEM.getValue(itemIdent);
        ItemStack purchased = new ItemStack(item, Math.max(1, entry.count));
        giveOrDrop(player, purchased);

        if (config.enableSoundNotifications) {
            player.level().playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS,
                    0.8F,
                    1.2F
            );
        }

        player.displayClientMessage(
                Component.translatable("message.wantedmobslayers.shop_purchased", purchased.getCount(), purchased.getHoverName())
                        .withStyle(ChatFormatting.GOLD),
                true
        );
        return true;
    }
}
