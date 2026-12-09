package com.wantedmobslayers;

import com.wantedmobslayers.block.BountyBoardBlockEntity;
import com.wantedmobslayers.bounty.BountyContractData;
import com.wantedmobslayers.bounty.BountyEventHandlers;
import com.wantedmobslayers.command.BountyCommands;
import com.wantedmobslayers.forge.ForgeNetworking;
import com.wantedmobslayers.menu.BountyBoardMenu;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Set;

/**
 * Forge 1.21.8+ entrypoint (EventBus 7).
 */
@Mod(Constants.MOD_ID)
public class WantedMobSlayersForge {
    private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Constants.MOD_ID);
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Constants.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Constants.MOD_ID);
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, Constants.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID);

    private static final RegistryObject<DataComponentType<BountyContractData>> CONTRACT_COMPONENT =
            DATA_COMPONENTS.register("bounty_contract", ModRegistries::createContractComponentType);
    private static final RegistryObject<Block> BOARD_BLOCK =
            BLOCKS.register("bounty_board", ModRegistries::createBountyBoardBlock);
    private static final RegistryObject<Item> BOARD_ITEM =
            ITEMS.register("bounty_board", ModRegistries::createBountyBoardItem);
    private static final RegistryObject<Item> CONTRACT_ITEM =
            ITEMS.register("bounty_contract", ModRegistries::createBountyContractItem);
    private static final RegistryObject<Item> COIN_ITEM =
            ITEMS.register("ancient_coin", ModRegistries::createAncientCoinItem);
    private static final RegistryObject<Item> TALISMAN_ITEM =
            ITEMS.register("slayer_talisman", ModRegistries::createSlayerTalismanItem);
    private static final RegistryObject<BlockEntityType<BountyBoardBlockEntity>> BOARD_BE =
            BLOCK_ENTITIES.register("bounty_board", () ->
                    new BlockEntityType<>(BountyBoardBlockEntity::new, Set.of(BOARD_BLOCK.get())));
    private static final RegistryObject<MenuType<BountyBoardMenu>> BOARD_MENU =
            MENUS.register("bounty_board", () -> IForgeMenuType.create(BountyBoardMenu::new));
    private static final RegistryObject<CreativeModeTab> MAIN_TAB =
            TABS.register("main", () -> ModRegistries.configureMainTab(CreativeModeTab.builder()).build());

    public WantedMobSlayersForge(FMLJavaModLoadingContext context) {
        BusGroup modBusGroup = context.getModBusGroup();

        ModRegistries.BOUNTY_CONTRACT_COMPONENT = CONTRACT_COMPONENT;
        ModRegistries.BOUNTY_BOARD_BLOCK = BOARD_BLOCK;
        ModRegistries.BOUNTY_BOARD_ITEM = BOARD_ITEM;
        ModRegistries.BOUNTY_CONTRACT = CONTRACT_ITEM;
        ModRegistries.ANCIENT_COIN = COIN_ITEM;
        ModRegistries.SLAYER_TALISMAN = TALISMAN_ITEM;
        ModRegistries.BOUNTY_BOARD_BLOCK_ENTITY = BOARD_BE;
        ModRegistries.BOUNTY_BOARD_MENU = BOARD_MENU;
        ModRegistries.MAIN_TAB = MAIN_TAB;

        DATA_COMPONENTS.register(modBusGroup);
        BLOCKS.register(modBusGroup);
        ITEMS.register(modBusGroup);
        BLOCK_ENTITIES.register(modBusGroup);
        MENUS.register(modBusGroup);
        TABS.register(modBusGroup);

        FMLCommonSetupEvent.getBus(modBusGroup).addListener(this::onCommonSetup);

        LivingDeathEvent.BUS.addListener(this::onEntityDeath);
        LivingDamageEvent.BUS.addListener(this::onAfterDamage);
        TickEvent.ServerTickEvent.Post.BUS.addListener(this::onServerTick);
        RegisterCommandsEvent.BUS.addListener(this::onRegisterCommands);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            WantedMobSlayersForgeClient.init(modBusGroup);
        }
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        ForgeNetworking.register();
        WantedMobSlayersCommon.init();
    }

    private void onEntityDeath(LivingDeathEvent event) {
        BountyEventHandlers.onEntityDeath(event.getEntity(), event.getSource());
    }

    private void onAfterDamage(LivingDamageEvent event) {
        BountyEventHandlers.onAfterDamage(event.getEntity(), event.getSource(), event.getAmount());
    }

    private void onServerTick(TickEvent.ServerTickEvent.Post event) {
        BountyEventHandlers.onServerTick(event.getServer());
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        BountyCommands.register(event.getDispatcher());
    }
}
