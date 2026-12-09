package com.wantedmobslayers.item;

import com.wantedmobslayers.config.ModConfigManager;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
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
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> tooltip, ITooltipFlag flag) {
        int pct = (int) Math.round(ModConfigManager.get().talismanBonusDamageMultiplier * 100.0);
        tooltip.add(new TranslationTextComponent("tooltip.wantedmobslayers.slayer_talisman.desc", pct)
                .withStyle(TextFormatting.GOLD));
        tooltip.add(new TranslationTextComponent("tooltip.wantedmobslayers.slayer_talisman.passive")
                .withStyle(TextFormatting.GRAY));
    }
}
