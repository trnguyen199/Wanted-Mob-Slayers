package com.wantedmobslayers;

import com.wantedmobslayers.block.BountyBoardTileEntity;
import com.wantedmobslayers.bounty.BountyEventHandlers;
import com.wantedmobslayers.command.BountyCommands;
import com.wantedmobslayers.config.ModConfigManager;
import com.wantedmobslayers.menu.BountyBoardContainer;
import com.wantedmobslayers.network.ForgeNetworking;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.block.Block;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.server.ServerLifecycleHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Forge 1.16.5 entrypoint for Wanted Mob Slayers.
 */
@Mod(Constants.MOD_ID)
public class WantedMobSlayersForge {
    private static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Constants.MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID);
    private static final DeferredRegister<TileEntityType<?>> TILE_ENTITIES =
            DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, Constants.MOD_ID);
    private static final DeferredRegister<ContainerType<?>> CONTAINERS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, Constants.MOD_ID);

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
    private static final RegistryObject<TileEntityType<BountyBoardTileEntity>> BOARD_TE =
            TILE_ENTITIES.register("bounty_board", () ->
                    TileEntityType.Builder.of(BountyBoardTileEntity::new, BOARD_BLOCK.get()).build(null));
    private static final RegistryObject<ContainerType<BountyBoardContainer>> BOARD_CONTAINER =
            CONTAINERS.register("bounty_board", () -> IForgeContainerType.create(BountyBoardContainer::new));

    public WantedMobSlayersForge() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModRegistries.BOUNTY_BOARD_BLOCK = BOARD_BLOCK;
        ModRegistries.BOUNTY_BOARD_ITEM = BOARD_ITEM;
        ModRegistries.BOUNTY_CONTRACT = CONTRACT_ITEM;
        ModRegistries.ANCIENT_COIN = COIN_ITEM;
        ModRegistries.SLAYER_TALISMAN = TALISMAN_ITEM;
        ModRegistries.BOUNTY_BOARD_TILE_ENTITY = BOARD_TE;
        ModRegistries.BOUNTY_BOARD_CONTAINER = BOARD_CONTAINER;

        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        TILE_ENTITIES.register(modEventBus);
        CONTAINERS.register(modEventBus);

        modEventBus.addListener(this::onCommonSetup);

        MinecraftForge.EVENT_BUS.addListener(this::onEntityDeath);
        MinecraftForge.EVENT_BUS.addListener(this::onAfterDamage);
        MinecraftForge.EVENT_BUS.addListener(this::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        ForgeNetworking.register();
        ModConfigManager.load();
        Constants.LOG.info("{} initialized for Forge 1.16.5!", Constants.MOD_NAME);
    }

    private void onEntityDeath(LivingDeathEvent event) {
        BountyEventHandlers.onEntityDeath(event.getEntityLiving(), event.getSource());
    }

    private void onAfterDamage(LivingDamageEvent event) {
        BountyEventHandlers.onAfterDamage(event.getEntityLiving(), event.getSource(), event.getAmount());
    }

    private void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            BountyEventHandlers.onServerTick(ServerLifecycleHooks.getCurrentServer());
        }
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        BountyCommands.register(event.getDispatcher());
    }
}
