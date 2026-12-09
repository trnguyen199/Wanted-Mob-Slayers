package com.wantedmobslayers.item;

import com.wantedmobslayers.config.ModConfigManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * Relic charm purchasable with Ancient Coins; boosts damage dealt to active bounty targets and Wanted Elites.
 */
public class SlayerTalismanItem extends Item {
    public SlayerTalismanItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        int pct = (int) Math.round(ModConfigManager.get().talismanBonusDamageMultiplier * 100.0);
        tooltip.accept(Component.translatable("tooltip.wantedmobslayers.slayer_talisman.desc", pct)
                .withStyle(ChatFormatting.GOLD));
        tooltip.accept(Component.translatable("tooltip.wantedmobslayers.slayer_talisman.passive")
                .withStyle(ChatFormatting.GRAY));
    }
}
