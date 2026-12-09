package com.wantedmobslayers.registry;

import com.wantedmobslayers.Constants;
import com.wantedmobslayers.block.BountyBoardBlock;
import com.wantedmobslayers.block.BountyBoardTileEntity;
import com.wantedmobslayers.item.AncientCoinItem;
import com.wantedmobslayers.item.BountyContractItem;
import com.wantedmobslayers.item.SlayerTalismanItem;
import com.wantedmobslayers.menu.BountyBoardContainer;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Rarity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.fml.RegistryObject;

/**
 * Shared registry holders for Wanted Mob Slayers (1.16.5 Forge).
 */
public final class ModRegistries {
    public static final ItemGroup MAIN_TAB = new ItemGroup(Constants.MOD_ID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(BOUNTY_BOARD_ITEM.get());
        }
    };

    public static RegistryObject<Block> BOUNTY_BOARD_BLOCK;
    public static RegistryObject<Item> BOUNTY_BOARD_ITEM;
    public static RegistryObject<Item> BOUNTY_CONTRACT;
    public static RegistryObject<Item> ANCIENT_COIN;
    public static RegistryObject<Item> SLAYER_TALISMAN;
    public static RegistryObject<TileEntityType<BountyBoardTileEntity>> BOUNTY_BOARD_TILE_ENTITY;
    public static RegistryObject<ContainerType<BountyBoardContainer>> BOUNTY_BOARD_CONTAINER;

    private ModRegistries() {
    }

    public static Block createBountyBoardBlock() {
        return new BountyBoardBlock(
                AbstractBlock.Properties.of(Material.WOOD)
                        .strength(2.5F)
                        .sound(SoundType.WOOD)
        );
    }

    public static Item createBountyBoardItem() {
        return new BlockItem(BOUNTY_BOARD_BLOCK.get(), new Item.Properties().tab(MAIN_TAB));
    }

    public static Item createBountyContractItem() {
        return new BountyContractItem(new Item.Properties().tab(MAIN_TAB).stacksTo(1));
    }

    public static Item createAncientCoinItem() {
        return new AncientCoinItem(new Item.Properties().tab(MAIN_TAB).stacksTo(64).rarity(Rarity.UNCOMMON));
    }

    public static Item createSlayerTalismanItem() {
        return new SlayerTalismanItem(new Item.Properties().tab(MAIN_TAB).stacksTo(1).rarity(Rarity.RARE));
    }
}
