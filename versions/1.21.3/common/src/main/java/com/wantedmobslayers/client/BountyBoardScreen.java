package com.wantedmobslayers.client;

import com.wantedmobslayers.bounty.BountyBoardAction;
import com.wantedmobslayers.bounty.BountyBoardOffer;
import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.bounty.BountyType;
import com.wantedmobslayers.item.BountyContractItem;
import com.wantedmobslayers.menu.BountyBoardMenu;
import com.wantedmobslayers.platform.Services;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * Custom RPG-styled Bounty Board screen shared across Fabric, NeoForge, and Forge.
 */
public class BountyBoardScreen extends AbstractContainerScreen<BountyBoardMenu> {
    private static final int BOARD_WIDTH = 296;
    private static final int BOARD_HEIGHT = 214;

    private enum Tab {
        BOUNTIES,
        SHOP
    }

    private Tab currentTab = Tab.BOUNTIES;
    private int shopScrollOffset = 0;

    public BountyBoardScreen(BountyBoardMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = BOARD_WIDTH;
        this.imageHeight = BOARD_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        refreshWidgets();
    }

    public void onSyncReceived() {
        refreshWidgets();
    }

    public void selectShopTab() {
        this.currentTab = Tab.SHOP;
        refreshWidgets();
    }

    private void refreshWidgets() {
        clearWidgets();

        BountyBoardOpenData data = menu.getOpenData();
        int left = this.leftPos;
        int top = this.topPos;

        Button bountiesTabBtn = Button.builder(
                        Component.translatable("gui.wantedmobslayers.tab.bounties"),
                        btn -> {
                            currentTab = Tab.BOUNTIES;
                            refreshWidgets();
                        })
                .bounds(left + 10, top + 28, 86, 18)
                .build();
        bountiesTabBtn.active = (currentTab != Tab.BOUNTIES);
        addRenderableWidget(bountiesTabBtn);

        Button shopTabBtn = Button.builder(
                        Component.translatable("gui.wantedmobslayers.tab.shop"),
                        btn -> {
                            currentTab = Tab.SHOP;
                            refreshWidgets();
                        })
                .bounds(left + 100, top + 28, 86, 18)
                .build();
        shopTabBtn.active = (currentTab != Tab.SHOP);
        addRenderableWidget(shopTabBtn);

        if (currentTab == Tab.BOUNTIES) {
            List<BountyBoardOffer> offers = data.offers();
            int visibleCount = Math.min(4, offers.size());
            for (int i = 0; i < visibleCount; i++) {
                final int index = i;
                BountyBoardOffer offer = offers.get(i);
                int cardY = top + 52 + i * 32;
                Component btnLabel = offer.taken()
                        ? Component.translatable("gui.wantedmobslayers.taken")
                        : Component.translatable("gui.wantedmobslayers.accept");
                Button acceptBtn = Button.builder(btnLabel, btn ->
                                sendAction(BountyBoardAction.ACCEPT_OFFER, index))
                        .bounds(left + BOARD_WIDTH - 68, cardY + 5, 56, 18)
                        .build();
                acceptBtn.active = !offer.taken();
                addRenderableWidget(acceptBtn);
            }
        } else {
            List<BountyBoardOpenData.ShopOfferView> shop = data.shopEntries();
            int pageSize = 4;
            int maxOffset = Math.max(0, shop.size() - pageSize);
            shopScrollOffset = Math.min(shopScrollOffset, maxOffset);

            int coins = countPlayerItem(ModRegistries.ANCIENT_COIN.get());
            for (int row = 0; row < pageSize && (shopScrollOffset + row) < shop.size(); row++) {
                final int shopIdx = shopScrollOffset + row;
                BountyBoardOpenData.ShopOfferView entry = shop.get(shopIdx);
                int cardY = top + 52 + row * 32;
                Button buyBtn = Button.builder(
                                Component.translatable("gui.wantedmobslayers.buy", entry.costCoins()),
                                btn -> sendAction(BountyBoardAction.BUY_SHOP, shopIdx))
                        .bounds(left + BOARD_WIDTH - 76, cardY + 5, 64, 18)
                        .build();
                buyBtn.active = coins >= entry.costCoins();
                addRenderableWidget(buyBtn);
            }

            if (shop.size() > pageSize) {
                Button prevBtn = Button.builder(Component.literal("<"), btn -> {
                            shopScrollOffset = Math.max(0, shopScrollOffset - 1);
                            refreshWidgets();
                        })
                        .bounds(left + BOARD_WIDTH - 54, top + 28, 20, 18)
                        .build();
                prevBtn.active = shopScrollOffset > 0;
                addRenderableWidget(prevBtn);

                Button nextBtn = Button.builder(Component.literal(">"), btn -> {
                            shopScrollOffset = Math.min(maxOffset, shopScrollOffset + 1);
                            refreshWidgets();
                        })
                        .bounds(left + BOARD_WIDTH - 30, top + 28, 20, 18)
                        .build();
                nextBtn.active = shopScrollOffset < maxOffset;
                addRenderableWidget(nextBtn);
            }
        }

        int claimable = countClaimableContracts();
        Button claimBtn = Button.builder(
                        Component.translatable("gui.wantedmobslayers.claim_all", claimable),
                        btn -> sendAction(BountyBoardAction.CLAIM_ALL, 0))
                .bounds(left + 10, top + BOARD_HEIGHT - 26, 134, 18)
                .build();
        claimBtn.active = claimable > 0;
        addRenderableWidget(claimBtn);

        int rerollCost = data.rerollCostEmeralds();
        Component rerollText = rerollCost > 0
                ? Component.translatable("gui.wantedmobslayers.reroll_cost", rerollCost)
                : Component.translatable("gui.wantedmobslayers.reroll_free");
        Button rerollBtn = Button.builder(rerollText, btn ->
                        sendAction(BountyBoardAction.REROLL, 0))
                .bounds(left + 152, top + BOARD_HEIGHT - 26, 134, 18)
                .build();
        rerollBtn.active = rerollCost <= 0 || countPlayerItem(Items.EMERALD) >= rerollCost;
        addRenderableWidget(rerollBtn);
    }

    private void sendAction(BountyBoardAction action, int index) {
        Services.PLATFORM.sendBoardActionToServer(menu.getOpenData().boardPos(), action, index);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;

        guiGraphics.fill(left, top, left + BOARD_WIDTH, top + BOARD_HEIGHT, 0xFF3E2716);
        guiGraphics.fill(left + 3, top + 3, left + BOARD_WIDTH - 3, top + BOARD_HEIGHT - 3, 0xFF5C3A21);
        guiGraphics.fill(left + 6, top + 6, left + BOARD_WIDTH - 6, top + BOARD_HEIGHT - 6, 0xFF231B15);

        guiGraphics.fill(left + 8, top + 24, left + BOARD_WIDTH - 8, top + 25, 0xFF6B482B);

        guiGraphics.drawString(this.font, this.title, left + 12, top + 11, 0xFFF3D28C, true);

        int coins = countPlayerItem(ModRegistries.ANCIENT_COIN.get());
        guiGraphics.renderItem(new ItemStack(ModRegistries.ANCIENT_COIN.get()), left + BOARD_WIDTH - 108, top + 7);
        guiGraphics.drawString(this.font, Component.literal(String.valueOf(coins)), left + BOARD_WIDTH - 90, top + 11, 0xFFFFD54F, true);

        int secs = menu.getOpenData().secondsUntilRefresh();
        String timerStr = String.format("%02d:%02d", secs / 60, secs % 60);
        guiGraphics.drawString(this.font, Component.literal(timerStr).withStyle(ChatFormatting.GRAY), left + BOARD_WIDTH - 48, top + 11, 0xFFBBBBBB, false);

        if (currentTab == Tab.BOUNTIES) {
            drawBountyCards(guiGraphics, left, top);
        } else {
            drawShopCards(guiGraphics, left, top);
        }
    }

    private void drawBountyCards(GuiGraphics guiGraphics, int left, int top) {
        List<BountyBoardOffer> offers = menu.getOpenData().offers();
        int visibleCount = Math.min(4, offers.size());
        for (int i = 0; i < visibleCount; i++) {
            BountyBoardOffer offer = offers.get(i);
            int cardX = left + 10;
            int cardY = top + 52 + i * 32;
            int cardW = BOARD_WIDTH - 20;
            int cardH = 28;

            int bgColor = offer.taken() ? 0xFF1A1614 : 0xFF2E241C;
            guiGraphics.fill(cardX, cardY, cardX + cardW, cardY + cardH, bgColor);
            guiGraphics.fill(cardX, cardY, cardX + 3, cardY + cardH, 0xFF000000 | offer.tier().getColorRgb());

            Component targetName = BountyContractItem.getTargetDisplayName(offer.targetEntityId());
            Component headline;
            if (offer.bountyType() == BountyType.WANTED_ELITE && !offer.wantedTitle().isEmpty()) {
                headline = Component.literal("★ " + offer.wantedTitle() + " (")
                        .append(targetName)
                        .append(")")
                        .withStyle(offer.tier().getFormatting());
            } else {
                headline = Component.translatable("gui.wantedmobslayers.slay_line", offer.requiredCount(), targetName)
                        .withStyle(offer.tier().getFormatting());
            }

            guiGraphics.drawString(this.font, headline, cardX + 8, cardY + 5, 0xFFFFFFFF, false);

            Component rewardInfo = Component.translatable("gui.wantedmobslayers.reward_line",
                    offer.rewardCoins(), offer.rewardXp());
            guiGraphics.drawString(this.font, rewardInfo, cardX + 8, cardY + 16, 0xFFD9B86C, false);
        }
    }

    private void drawShopCards(GuiGraphics guiGraphics, int left, int top) {
        List<BountyBoardOpenData.ShopOfferView> shop = menu.getOpenData().shopEntries();
        int pageSize = 4;
        for (int row = 0; row < pageSize && (shopScrollOffset + row) < shop.size(); row++) {
            BountyBoardOpenData.ShopOfferView entry = shop.get(shopScrollOffset + row);
            int cardX = left + 10;
            int cardY = top + 52 + row * 32;
            int cardW = BOARD_WIDTH - 20;
            int cardH = 28;

            guiGraphics.fill(cardX, cardY, cardX + cardW, cardY + cardH, 0xFF2B241E);
            guiGraphics.fill(cardX, cardY, cardX + 3, cardY + cardH, 0xFFFFC107);

            ResourceLocation ident = ResourceLocation.tryParse(entry.itemId());
            Item item = (ident != null && BuiltInRegistries.ITEM.containsKey(ident))
                    ? BuiltInRegistries.ITEM.getValue(ident)
                    : Items.BARRIER;
            ItemStack preview = new ItemStack(item, entry.count());

            guiGraphics.renderItem(preview, cardX + 7, cardY + 6);
            Component label = Component.literal(entry.count() + "x ").append(preview.getHoverName());
            guiGraphics.drawString(this.font, label, cardX + 28, cardY + 9, 0xFFF2ECE1, false);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Rendered inside renderBg
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    private int countPlayerItem(Item item) {
        int total = 0;
        Inventory inv = menu.getPlayerInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private int countClaimableContracts() {
        int count = 0;
        Inventory inv = menu.getPlayerInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(ModRegistries.BOUNTY_CONTRACT.get())) {
                BountyContractData data = stack.get(ModRegistries.BOUNTY_CONTRACT_COMPONENT.get());
                if (data != null && data.canClaim()) {
                    count++;
                }
            }
        }
        return count;
    }
}
