package com.wantedmobslayers;

import com.wantedmobslayers.block.BountyBoardBlockEntity;
import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.bounty.BountyEventHandlers;
import com.wantedmobslayers.command.BountyCommands;
import com.wantedmobslayers.menu.BountyBoardMenu;
import com.wantedmobslayers.neoforge.NeoForgeNetworking;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * NeoForge entrypoint.
 */
@Mod(Constants.MOD_ID)
public class WantedMobSlayersNeoForge {
    private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Constants.MOD_ID);
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, Constants.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, Constants.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Constants.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, Constants.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID);

    private static final DeferredHolder<DataComponentType<?>, DataComponentType<BountyContractData>> CONTRACT_COMPONENT =
            DATA_COMPONENTS.register("bounty_contract", ModRegistries::createContractComponentType);
    private static final DeferredHolder<Block, Block> BOARD_BLOCK =
            BLOCKS.register("bounty_board", ModRegistries::createBountyBoardBlock);
    private static final DeferredHolder<Item, Item> BOARD_ITEM =
            ITEMS.register("bounty_board", ModRegistries::createBountyBoardItem);
    private static final DeferredHolder<Item, Item> CONTRACT_ITEM =
            ITEMS.register("bounty_contract", ModRegistries::createBountyContractItem);
    private static final DeferredHolder<Item, Item> COIN_ITEM =
            ITEMS.register("ancient_coin", ModRegistries::createAncientCoinItem);
    private static final DeferredHolder<Item, Item> TALISMAN_ITEM =
            ITEMS.register("slayer_talisman", ModRegistries::createSlayerTalismanItem);
    private static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BountyBoardBlockEntity>> BOARD_BE =
            BLOCK_ENTITIES.register("bounty_board", () ->
                    new BlockEntityType<>(BountyBoardBlockEntity::new, java.util.Set.of(BOARD_BLOCK.get())));
    private static final DeferredHolder<MenuType<?>, MenuType<BountyBoardMenu>> BOARD_MENU =
            MENUS.register("bounty_board", () -> IMenuTypeExtension.create(BountyBoardMenu::new));
    private static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB =
            TABS.register("main", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(COIN_ITEM.get()))
                    .title(Component.translatable("itemGroup.wantedmobslayers.main"))
                    .displayItems((params, output) -> {
                        output.accept(BOARD_ITEM.get());
                        output.accept(COIN_ITEM.get());
                        output.accept(TALISMAN_ITEM.get());
                    })
                    .build());

    public WantedMobSlayersNeoForge(IEventBus modEventBus) {
        ModRegistries.BOUNTY_CONTRACT_COMPONENT = CONTRACT_COMPONENT;
        ModRegistries.BOUNTY_BOARD_BLOCK = BOARD_BLOCK;
        ModRegistries.BOUNTY_BOARD_ITEM = BOARD_ITEM;
        ModRegistries.BOUNTY_CONTRACT = CONTRACT_ITEM;
        ModRegistries.ANCIENT_COIN = COIN_ITEM;
        ModRegistries.SLAYER_TALISMAN = TALISMAN_ITEM;
        ModRegistries.BOUNTY_BOARD_BLOCK_ENTITY = BOARD_BE;
        ModRegistries.BOUNTY_BOARD_MENU = BOARD_MENU;
        ModRegistries.MAIN_TAB = MAIN_TAB;

        DATA_COMPONENTS.register(modEventBus);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        MENUS.register(modEventBus);
        TABS.register(modEventBus);

        modEventBus.addListener(this::onCommonSetup);
        modEventBus.addListener(NeoForgeNetworking::registerPayloads);

        NeoForge.EVENT_BUS.addListener(this::onEntityDeath);
        NeoForge.EVENT_BUS.addListener(this::onAfterDamage);
        NeoForge.EVENT_BUS.addListener(this::onServerTick);
        NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        WantedMobSlayersCommon.init();
    }

    private void onEntityDeath(LivingDeathEvent event) {
        BountyEventHandlers.onEntityDeath(event.getEntity(), event.getSource());
    }

    private void onAfterDamage(LivingDamageEvent.Post event) {
        BountyEventHandlers.onAfterDamage(event.getEntity(), event.getSource(), event.getInflictedDamage());
    }

    private void onServerTick(ServerTickEvent.Post event) {
        BountyEventHandlers.onServerTick(event.getServer());
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        BountyCommands.register(event.getDispatcher());
    }
}
