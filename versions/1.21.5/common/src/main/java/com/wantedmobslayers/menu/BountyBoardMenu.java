package com.wantedmobslayers.menu;

import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * ContainerMenu for the Bounty Board UI, holding synced board offers and Ancient Coin shop data.
 */
public class BountyBoardMenu extends AbstractContainerMenu {
    private final Inventory playerInventory;
    private BountyBoardOpenData openData;

    public BountyBoardMenu(int containerId, Inventory playerInventory, FriendlyByteBuf buf) {
        this(containerId, playerInventory, BountyBoardOpenData.STREAM_CODEC.decode(buf));
    }

    public BountyBoardMenu(int containerId, Inventory playerInventory, BountyBoardOpenData openData) {
        super(ModRegistries.BOUNTY_BOARD_MENU.get(), containerId);
        this.playerInventory = playerInventory;
        this.openData = openData;
    }

    public BountyBoardOpenData getOpenData() {
        return openData;
    }

    public void updateOpenData(BountyBoardOpenData updated) {
        this.openData = updated;
    }

    public Inventory getPlayerInventory() {
        return playerInventory;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        BlockPos pos = openData.boardPos();
        if (player.level().getBlockState(pos).is(ModRegistries.BOUNTY_BOARD_BLOCK.get())) {
            return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
        }
        return false;
    }
}
