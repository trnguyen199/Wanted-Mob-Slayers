package com.wantedmobslayers;

import com.wantedmobslayers.client.BountyBoardScreen;
import com.wantedmobslayers.client.BountyHudOverlay;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.function.Consumer;

/**
 * Forge 1.21.8+ client setup for Bounty Board screen and HUD overlay registration.
 */
public final class WantedMobSlayersForgeClient {
    private WantedMobSlayersForgeClient() {
    }

    public static void init(BusGroup modBusGroup) {
        FMLClientSetupEvent.getBus(modBusGroup).addListener(event ->
                event.enqueueWork(() ->
                        MenuScreens.register(ModRegistries.BOUNTY_BOARD_MENU.get(), BountyBoardScreen::new)));
        CustomizeGuiOverlayEvent.Chat.BUS.addListener((Consumer<CustomizeGuiOverlayEvent.Chat>) e ->
                BountyHudOverlay.render(e.getGuiGraphics()));
    }
}
