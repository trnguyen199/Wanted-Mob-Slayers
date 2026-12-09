package com.wantedmobslayers.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Ancient Coin currency earned from completed Bounty Contracts.
 */
public class AncientCoinItem extends Item {
    public AncientCoinItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.wantedmobslayers.ancient_coin").withStyle(ChatFormatting.GOLD));
    }
}
