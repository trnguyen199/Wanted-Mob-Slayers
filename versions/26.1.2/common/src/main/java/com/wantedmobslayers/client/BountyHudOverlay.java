package com.wantedmobslayers.client;

import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.bounty.BountyType;
import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.item.BountyContractItem;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Lightweight, non-intrusive HUD tracker displaying active bounty progress in the top-left corner.
 */
public final class BountyHudOverlay {
    private BountyHudOverlay() {
    }

    public static void render(GuiGraphicsExtractor guiGraphics) {
        if (!ModConfigManager.get().enableHudTracker) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        if (player == null || client.options.hideGui || client.screen != null) {
            return;
        }

        List<BountyContractData> active = collectActiveContracts(player.getInventory());
        if (active.isEmpty()) {
            return;
        }

        Font font = client.font;
        int x = 8;
        int y = 8;
        int maxShown = Math.min(3, active.size());
        int boxWidth = 148;

        for (int i = 0; i < maxShown; i++) {
            BountyContractData data = active.get(i);
            int cardY = y + i * 24;

            guiGraphics.fill(x, cardY, x + boxWidth, cardY + 21, 0x9014100D);
            guiGraphics.fill(x, cardY, x + 3, cardY + 21, 0xFF000000 | data.tier().getColorRgb());

            Component title = (data.bountyType() == BountyType.WANTED_ELITE && !data.wantedTitle().isEmpty())
                    ? Component.literal("★ " + data.wantedTitle()).withStyle(data.tier().getFormatting())
                    : BountyContractItem.getTargetDisplayName(data.targetEntityId()).copy().withStyle(data.tier().getFormatting());

            String titleStr = font.plainSubstrByWidth(title.getString(), boxWidth - 12);
            guiGraphics.text(font, titleStr, x + 6, cardY + 3, 0xFFFFFFFF, true);

            Component statusText = data.isCompleted()
                    ? Component.translatable("hud.wantedmobslayers.ready").withStyle(ChatFormatting.GREEN)
                    : Component.literal(data.currentCount() + " / " + data.requiredCount()).withStyle(ChatFormatting.YELLOW);
            guiGraphics.text(font, statusText, x + 6, cardY + 12, 0xFFE0E0E0, false);
        }
    }

    private static List<BountyContractData> collectActiveContracts(Inventory inv) {
        List<BountyContractData> list = new ArrayList<>();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(ModRegistries.BOUNTY_CONTRACT.get())) {
                BountyContractData data = stack.get(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get());
                if (data != null && !data.claimed()) {
                    list.add(data);
                }
            }
        }
        return list;
    }
}
