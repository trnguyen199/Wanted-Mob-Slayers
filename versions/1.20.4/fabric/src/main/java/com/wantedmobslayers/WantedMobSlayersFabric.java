package com.wantedmobslayers;

import com.wantedmobslayers.block.BountyBoardBlockEntity;
import com.wantedmobslayers.bounty.BountyEventHandlers;
import com.wantedmobslayers.command.BountyCommands;
import com.wantedmobslayers.fabric.FabricNetworking;
import com.wantedmobslayers.menu.BountyBoardMenu;
import com.wantedmobslayers.registry.ModRegistries;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Fabric 1.20.4 ModInitializer entrypoint.
 */
public class WantedMobSlayersFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Block boardBlock = Registry.register(
                BuiltInRegistries.BLOCK,
                Constants.id("bounty_board"),
                ModRegistries.createBountyBoardBlock()
        );
        ModRegistries.BOUNTY_BOARD_BLOCK = () -> boardBlock;

        Item boardItem = Registry.register(
                BuiltInRegistries.ITEM,
                Constants.id("bounty_board"),
                ModRegistries.createBountyBoardItem()
        );
        ModRegistries.BOUNTY_BOARD_ITEM = () -> boardItem;

        Item contractItem = Registry.register(
                BuiltInRegistries.ITEM,
                Constants.id("bounty_contract"),
                ModRegistries.createBountyContractItem()
        );
        ModRegistries.BOUNTY_CONTRACT = () -> contractItem;

        Item coinItem = Registry.register(
                BuiltInRegistries.ITEM,
                Constants.id("ancient_coin"),
                ModRegistries.createAncientCoinItem()
        );
        ModRegistries.ANCIENT_COIN = () -> coinItem;

        Item talismanItem = Registry.register(
                BuiltInRegistries.ITEM,
                Constants.id("slayer_talisman"),
                ModRegistries.createSlayerTalismanItem()
        );
        ModRegistries.SLAYER_TALISMAN = () -> talismanItem;

        BlockEntityType<BountyBoardBlockEntity> boardBe = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                Constants.id("bounty_board"),
                FabricBlockEntityTypeBuilder.create(BountyBoardBlockEntity::new, boardBlock).build()
        );
        ModRegistries.BOUNTY_BOARD_BLOCK_ENTITY = () -> boardBe;

        MenuType<BountyBoardMenu> boardMenu = Registry.register(
                BuiltInRegistries.MENU,
                Constants.id("bounty_board"),
                new ExtendedScreenHandlerType<>(BountyBoardMenu::new)
        );
        ModRegistries.BOUNTY_BOARD_MENU = () -> boardMenu;

        CreativeModeTab tab = Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                Constants.id("main"),
                ModRegistries.configureMainTab(FabricItemGroup.builder()).build()
        );
        ModRegistries.MAIN_TAB = () -> tab;

        WantedMobSlayersCommon.init();

        FabricNetworking.registerServerReceivers();

        ServerLivingEntityEvents.AFTER_DEATH.register(BountyEventHandlers::onEntityDeath);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            BountyEventHandlers.onAfterDamage(entity, source, amount);
            return true;
        });
        ServerTickEvents.END_SERVER_TICK.register(BountyEventHandlers::onServerTick);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) -> BountyCommands.register(dispatcher));
    }
}
