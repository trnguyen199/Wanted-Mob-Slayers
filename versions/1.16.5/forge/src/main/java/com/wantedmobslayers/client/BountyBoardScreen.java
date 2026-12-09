package com.wantedmobslayers.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.wantedmobslayers.bounty.BountyBoardAction;
import com.wantedmobslayers.bounty.BountyBoardOffer;
import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.bounty.BountyType;
import com.wantedmobslayers.item.BountyContractItem;
import com.wantedmobslayers.menu.BountyBoardContainer;
import com.wantedmobslayers.network.ForgeNetworking;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

import java.util.List;

/**
 * Custom RPG-styled Bounty Board screen for 1.16.5 Forge.
 */
public class BountyBoardScreen extends ContainerScreen<BountyBoardContainer> {
    private static final int BOARD_WIDTH = 296;
    private static final int BOARD_HEIGHT = 214;

    private enum Tab {
        BOUNTIES,
        SHOP
    }

    private Tab currentTab = Tab.BOUNTIES;
    private int shopScrollOffset = 0;

    public BountyBoardScreen(BountyBoardContainer menu, PlayerInventory inventory, ITextComponent title) {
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
        this.buttons.clear();
        this.children.clear();

        BountyBoardOpenData data = this.menu.getOpenData();
        int left = this.leftPos;
        int top = this.topPos;

        Button bountiesTabBtn = new Button(
                left + 10, top + 28, 86, 18,
                new TranslationTextComponent("gui.wantedmobslayers.tab.bounties"),
                btn -> {
                    currentTab = Tab.BOUNTIES;
                    refreshWidgets();
                }
        );
        bountiesTabBtn.active = (currentTab != Tab.BOUNTIES);
        addButton(bountiesTabBtn);

        Button shopTabBtn = new Button(
                left + 100, top + 28, 86, 18,
                new TranslationTextComponent("gui.wantedmobslayers.tab.shop"),
                btn -> {
                    currentTab = Tab.SHOP;
                    refreshWidgets();
                }
        );
        shopTabBtn.active = (currentTab != Tab.SHOP);
        addButton(shopTabBtn);

        if (currentTab == Tab.BOUNTIES) {
            List<BountyBoardOffer> offers = data.offers();
            int visibleCount = Math.min(4, offers.size());
            for (int i = 0; i < visibleCount; i++) {
                final int index = i;
                BountyBoardOffer offer = offers.get(i);
                int cardY = top + 52 + i * 32;
                ITextComponent btnLabel = offer.taken()
                        ? new TranslationTextComponent("gui.wantedmobslayers.taken")
                        : new TranslationTextComponent("gui.wantedmobslayers.accept");
                Button acceptBtn = new Button(
                        left + BOARD_WIDTH - 68, cardY + 5, 56, 18,
                        btnLabel,
                        btn -> sendAction(BountyBoardAction.ACCEPT_OFFER, index)
                );
                acceptBtn.active = !offer.taken();
                addButton(acceptBtn);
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
                Button buyBtn = new Button(
                        left + BOARD_WIDTH - 76, cardY + 5, 64, 18,
                        new TranslationTextComponent("gui.wantedmobslayers.buy", entry.costCoins()),
                        btn -> sendAction(BountyBoardAction.BUY_SHOP, shopIdx)
                );
                buyBtn.active = coins >= entry.costCoins();
                addButton(buyBtn);
            }

            if (shop.size() > pageSize) {
                Button prevBtn = new Button(
                        left + BOARD_WIDTH - 54, top + 28, 20, 18,
                        new StringTextComponent("<"),
                        btn -> {
                            shopScrollOffset = Math.max(0, shopScrollOffset - 1);
                            refreshWidgets();
                        }
                );
                prevBtn.active = shopScrollOffset > 0;
                addButton(prevBtn);

                Button nextBtn = new Button(
                        left + BOARD_WIDTH - 30, top + 28, 20, 18,
                        new StringTextComponent(">"),
                        btn -> {
                            shopScrollOffset = Math.min(maxOffset, shopScrollOffset + 1);
                            refreshWidgets();
                        }
                );
                nextBtn.active = shopScrollOffset < maxOffset;
                addButton(nextBtn);
            }
        }

        int claimable = countClaimableContracts();
        Button claimBtn = new Button(
                left + 10, top + BOARD_HEIGHT - 26, 134, 18,
                new TranslationTextComponent("gui.wantedmobslayers.claim_all", claimable),
                btn -> sendAction(BountyBoardAction.CLAIM_ALL, 0)
        );
        claimBtn.active = claimable > 0;
        addButton(claimBtn);

        int rerollCost = data.rerollCostEmeralds();
        ITextComponent rerollText = rerollCost > 0
                ? new TranslationTextComponent("gui.wantedmobslayers.reroll_cost", rerollCost)
                : new TranslationTextComponent("gui.wantedmobslayers.reroll_free");
        Button rerollBtn = new Button(
                left + 152, top + BOARD_HEIGHT - 26, 134, 18,
                rerollText,
                btn -> sendAction(BountyBoardAction.REROLL, 0)
        );
        rerollBtn.active = rerollCost <= 0 || countPlayerItem(Items.EMERALD) >= rerollCost;
        addButton(rerollBtn);
    }

    private void sendAction(BountyBoardAction action, int index) {
        ForgeNetworking.sendBoardActionToServer(this.menu.getOpenData().boardPos(), action, index);
    }

    @Override
    protected void renderBg(MatrixStack matrixStack, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;

        AbstractGui.fill(matrixStack, left, top, left + BOARD_WIDTH, top + BOARD_HEIGHT, 0xFF3E2716);
        AbstractGui.fill(matrixStack, left + 3, top + 3, left + BOARD_WIDTH - 3, top + BOARD_HEIGHT - 3, 0xFF5C3A21);
        AbstractGui.fill(matrixStack, left + 6, top + 6, left + BOARD_WIDTH - 6, top + BOARD_HEIGHT - 6, 0xFF231B15);

        AbstractGui.fill(matrixStack, left + 8, top + 24, left + BOARD_WIDTH - 8, top + 25, 0xFF6B482B);

        this.font.drawShadow(matrixStack, this.title, left + 12, top + 11, 0xFFF3D28C);

        int coins = countPlayerItem(ModRegistries.ANCIENT_COIN.get());
        this.itemRenderer.renderAndDecorateItem(new ItemStack(ModRegistries.ANCIENT_COIN.get()), left + BOARD_WIDTH - 108, top + 7);
        this.font.drawShadow(matrixStack, new StringTextComponent(String.valueOf(coins)), left + BOARD_WIDTH - 90, top + 11, 0xFFFFD54F);

        int secs = this.menu.getOpenData().secondsUntilRefresh();
        String timerStr = String.format("%02d:%02d", secs / 60, secs % 60);
        this.font.draw(matrixStack, new StringTextComponent(timerStr).withStyle(TextFormatting.GRAY), left + BOARD_WIDTH - 48, top + 11, 0xFFBBBBBB);

        if (currentTab == Tab.BOUNTIES) {
            drawBountyCards(matrixStack, left, top);
        } else {
            drawShopCards(matrixStack, left, top);
        }
    }

    private void drawBountyCards(MatrixStack matrixStack, int left, int top) {
        List<BountyBoardOffer> offers = this.menu.getOpenData().offers();
        int visibleCount = Math.min(4, offers.size());
        for (int i = 0; i < visibleCount; i++) {
            BountyBoardOffer offer = offers.get(i);
            int cardX = left + 10;
            int cardY = top + 52 + i * 32;
            int cardW = BOARD_WIDTH - 20;
            int cardH = 28;

            int bgColor = offer.taken() ? 0xFF1A1614 : 0xFF2E241C;
            AbstractGui.fill(matrixStack, cardX, cardY, cardX + cardW, cardY + cardH, bgColor);
            AbstractGui.fill(matrixStack, cardX, cardY, cardX + 3, cardY + cardH, 0xFF000000 | offer.tier().getColorRgb());

            ITextComponent targetName = BountyContractItem.getTargetDisplayName(offer.targetEntityId());
            ITextComponent headline;
            if (offer.bountyType() == BountyType.WANTED_ELITE && !offer.wantedTitle().isEmpty()) {
                headline = new StringTextComponent("★ " + offer.wantedTitle() + " (")
                        .append(targetName)
                        .append(")")
                        .withStyle(offer.tier().getFormatting());
            } else {
                headline = new TranslationTextComponent("gui.wantedmobslayers.slay_line", offer.requiredCount(), targetName)
                        .withStyle(offer.tier().getFormatting());
            }

            this.font.draw(matrixStack, headline, cardX + 8, cardY + 5, 0xFFFFFFFF);

            ITextComponent rewardInfo = new TranslationTextComponent("gui.wantedmobslayers.reward_line",
                    offer.rewardCoins(), offer.rewardXp());
            this.font.draw(matrixStack, rewardInfo, cardX + 8, cardY + 16, 0xFFD9B86C);
        }
    }

    private void drawShopCards(MatrixStack matrixStack, int left, int top) {
        List<BountyBoardOpenData.ShopOfferView> shop = this.menu.getOpenData().shopEntries();
        int pageSize = 4;
        for (int row = 0; row < pageSize && (shopScrollOffset + row) < shop.size(); row++) {
            BountyBoardOpenData.ShopOfferView entry = shop.get(shopScrollOffset + row);
            int cardX = left + 10;
            int cardY = top + 52 + row * 32;
            int cardW = BOARD_WIDTH - 20;
            int cardH = 28;

            AbstractGui.fill(matrixStack, cardX, cardY, cardX + cardW, cardY + cardH, 0xFF2B241E);
            AbstractGui.fill(matrixStack, cardX, cardY, cardX + 3, cardY + cardH, 0xFFFFC107);

            ResourceLocation ident = ResourceLocation.tryParse(entry.itemId());
            Item item = (ident != null && Registry.ITEM.containsKey(ident))
                    ? Registry.ITEM.get(ident)
                    : Items.BARRIER;
            ItemStack preview = new ItemStack(item, entry.count());

            this.itemRenderer.renderAndDecorateItem(preview, cardX + 7, cardY + 6);
            ITextComponent label = new StringTextComponent(entry.count() + "x ").append(preview.getHoverName());
            this.font.draw(matrixStack, label, cardX + 28, cardY + 9, 0xFFF2ECE1);
        }
    }

    @Override
    protected void renderLabels(MatrixStack matrixStack, int mouseX, int mouseY) {
        // Rendered inside renderBg
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTick) {
        renderBackground(matrixStack);
        super.render(matrixStack, mouseX, mouseY, partialTick);
        renderTooltip(matrixStack, mouseX, mouseY);
    }

    private int countPlayerItem(Item item) {
        int total = 0;
        PlayerInventory inv = this.menu.getPlayerInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() == item) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private int countClaimableContracts() {
        int count = 0;
        PlayerInventory inv = this.menu.getPlayerInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getItem() == ModRegistries.BOUNTY_CONTRACT.get()) {
                BountyContractData data = BountyContractData.get(stack);
                if (data != null && data.canClaim()) {
                    count++;
                }
            }
        }
        return count;
    }
}
