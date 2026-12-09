package com.wantedmobslayers.item;

import com.wantedmobslayers.config.ModConfigManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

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
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int pct = (int) Math.round(ModConfigManager.get().talismanBonusDamageMultiplier * 100.0);
        tooltip.add(Component.translatable("tooltip.wantedmobslayers.slayer_talisman.desc", pct)
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.wantedmobslayers.slayer_talisman.passive")
                .withStyle(ChatFormatting.GRAY));
    }
}
