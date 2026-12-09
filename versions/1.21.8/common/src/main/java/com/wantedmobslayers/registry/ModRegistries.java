package com.wantedmobslayers.registry;

import com.wantedmobslayers.Constants;
import com.wantedmobslayers.block.BountyBoardBlock;
import com.wantedmobslayers.block.BountyBoardBlockEntity;
import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.item.AncientCoinItem;
import com.wantedmobslayers.item.BountyContractItem;
import com.wantedmobslayers.item.SlayerTalismanItem;
import com.wantedmobslayers.menu.BountyBoardMenu;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

/**
 * Shared registry holders populated by each loader during startup, plus common object factories.
 */
public final class ModRegistries {
    public static Supplier<DataComponentType<BountyContractData>> BOUNTY_CONTRACT_COMPONENT;
    public static Supplier<Block> BOUNTY_BOARD_BLOCK;
    public static Supplier<Item> BOUNTY_BOARD_ITEM;
    public static Supplier<Item> BOUNTY_CONTRACT;
    public static Supplier<Item> ANCIENT_COIN;
    public static Supplier<Item> SLAYER_TALISMAN;
    public static Supplier<BlockEntityType<BountyBoardBlockEntity>> BOUNTY_BOARD_BLOCK_ENTITY;
    public static Supplier<MenuType<BountyBoardMenu>> BOUNTY_BOARD_MENU;
    public static Supplier<CreativeModeTab> MAIN_TAB;

    private ModRegistries() {
    }

    public static DataComponentType<BountyContractData> createContractComponentType() {
        return DataComponentType.<BountyContractData>builder()
                .persistent(BountyContractData.CODEC)
                .networkSynchronized(BountyContractData.STREAM_CODEC)
                .build();
    }

    public static Block createBountyBoardBlock() {
        return new BountyBoardBlock(BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, Constants.id("bounty_board")))
                .mapColor(MapColor.WOOD)
                .strength(2.0F, 3.0F)
                .sound(SoundType.WOOD)
                .noOcclusion());
    }

    public static Item createBountyBoardItem() {
        return new BlockItem(BOUNTY_BOARD_BLOCK.get(), new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, Constants.id("bounty_board")))
                .useBlockDescriptionPrefix());
    }

    public static Item createBountyContractItem() {
        return new BountyContractItem(new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, Constants.id("bounty_contract")))
                .stacksTo(1)
                .rarity(Rarity.UNCOMMON));
    }

    public static Item createAncientCoinItem() {
        return new AncientCoinItem(new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, Constants.id("ancient_coin")))
                .stacksTo(64)
                .rarity(Rarity.UNCOMMON));
    }

    public static Item createSlayerTalismanItem() {
        return new SlayerTalismanItem(new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, Constants.id("slayer_talisman")))
                .stacksTo(1)
                .rarity(Rarity.RARE));
    }

    public static CreativeModeTab.Builder configureMainTab(CreativeModeTab.Builder builder) {
        return builder
                .icon(() -> new ItemStack(ANCIENT_COIN.get()))
                .title(Component.translatable("itemGroup.wantedmobslayers.main"))
                .displayItems((params, output) -> {
                    output.accept(BOUNTY_BOARD_ITEM.get());
                    output.accept(ANCIENT_COIN.get());
                    output.accept(SLAYER_TALISMAN.get());
                });
    }
}
