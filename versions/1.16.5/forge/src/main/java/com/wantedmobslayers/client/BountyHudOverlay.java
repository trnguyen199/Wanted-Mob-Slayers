package com.wantedmobslayers.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.bounty.BountyType;
import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.item.BountyContractItem;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

import java.util.ArrayList;
import java.util.List;

/**
 * Lightweight, non-intrusive HUD tracker displaying active bounty progress in the top-left corner (1.16.5).
 */
public final class BountyHudOverlay {
    private BountyHudOverlay() {
    }

    public static void render(MatrixStack matrixStack) {
        if (!ModConfigManager.get().enableHudTracker) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        PlayerEntity player = client.player;
        if (player == null || client.options.hideGui || client.screen != null) {
            return;
        }

        List<BountyContractData> active = collectActiveContracts(player.inventory);
        if (active.isEmpty()) {
            return;
        }

        FontRenderer font = client.font;
        int x = 8;
        int y = 8;
        int maxShown = Math.min(3, active.size());
        int boxWidth = 148;

        for (int i = 0; i < maxShown; i++) {
            BountyContractData data = active.get(i);
            int cardY = y + i * 24;

            AbstractGui.fill(matrixStack, x, cardY, x + boxWidth, cardY + 21, 0x9014100D);
            AbstractGui.fill(matrixStack, x, cardY, x + 3, cardY + 21, 0xFF000000 | data.tier().getColorRgb());

            ITextComponent title = (data.bountyType() == BountyType.WANTED_ELITE && !data.wantedTitle().isEmpty())
                    ? new StringTextComponent("★ " + data.wantedTitle()).withStyle(data.tier().getFormatting())
                    : BountyContractItem.getTargetDisplayName(data.targetEntityId()).copy().withStyle(data.tier().getFormatting());

            String titleStr = font.plainSubstrByWidth(title.getString(), boxWidth - 12);
            font.drawShadow(matrixStack, titleStr, x + 6, cardY + 3, 0xFFFFFFFF);

            ITextComponent statusText = data.isCompleted()
                    ? new TranslationTextComponent("hud.wantedmobslayers.ready").withStyle(TextFormatting.GREEN)
                    : new StringTextComponent(data.currentCount() + " / " + data.requiredCount()).withStyle(TextFormatting.YELLOW);
            font.draw(matrixStack, statusText, x + 6, cardY + 12, 0xFFE0E0E0);
        }
    }

    private static List<BountyContractData> collectActiveContracts(PlayerInventory inv) {
        List<BountyContractData> list = new ArrayList<>();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() == ModRegistries.BOUNTY_CONTRACT.get()) {
                BountyContractData data = BountyContractData.get(stack);
                if (data != null && !data.claimed()) {
                    list.add(data);
                }
            }
        }
        return list;
    }
}
