package com.wantedmobslayers.menu;

import com.wantedmobslayers.bounty.BountyBoardOpenData;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;

/**
 * Container for the Bounty Board UI, holding synced board offers and Ancient Coin shop data.
 */
public class BountyBoardContainer extends Container {
    private final PlayerInventory playerInventory;
    private BountyBoardOpenData openData;

    public BountyBoardContainer(int containerId, PlayerInventory playerInventory, PacketBuffer buf) {
        this(containerId, playerInventory, BountyBoardOpenData.decode(buf));
    }

    public BountyBoardContainer(int containerId, PlayerInventory playerInventory, BountyBoardOpenData openData) {
        super(ModRegistries.BOUNTY_BOARD_CONTAINER.get(), containerId);
        this.playerInventory = playerInventory;
        this.openData = openData;
    }

    public BountyBoardOpenData getOpenData() {
        return openData;
    }

    public void updateOpenData(BountyBoardOpenData updated) {
        this.openData = updated;
    }

    public PlayerInventory getPlayerInventory() {
        return playerInventory;
    }

    @Override
    public ItemStack quickMoveStack(PlayerEntity player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        BlockPos pos = openData.boardPos();
        if (player.level.getBlockState(pos).is(ModRegistries.BOUNTY_BOARD_BLOCK.get())) {
            return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
        }
        return false;
    }
}
