package com.wantedmobslayers;

import com.wantedmobslayers.client.BountyBoardScreen;
import com.wantedmobslayers.client.BountyHudOverlay;
import com.wantedmobslayers.registry.ModRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * NeoForge client-side event subscriber for GUI screen and HUD overlay.
 */
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public final class WantedMobSlayersNeoForgeClient {
    private WantedMobSlayersNeoForgeClient() {
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModRegistries.BOUNTY_BOARD_MENU.get(), BountyBoardScreen::new);
    }

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(Constants.id("bounty_hud"), (guiGraphics, deltaTracker) ->
                BountyHudOverlay.render(guiGraphics));
    }
}
