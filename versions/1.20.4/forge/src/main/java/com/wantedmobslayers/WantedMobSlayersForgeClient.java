package com.wantedmobslayers;

import com.wantedmobslayers.client.BountyBoardScreen;
import com.wantedmobslayers.client.BountyHudOverlay;
import com.wantedmobslayers.registry.ModRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Forge 1.20.x client setup for Bounty Board screen and HUD overlay registration.
 */
@Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class WantedMobSlayersForgeClient {
    private WantedMobSlayersForgeClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() ->
                MenuScreens.register(ModRegistries.BOUNTY_BOARD_MENU.get(), BountyBoardScreen::new));
    }

    @SubscribeEvent
    public static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("bounty_hud", (gui, guiGraphics, partialTick, screenWidth, screenHeight) ->
                BountyHudOverlay.render(guiGraphics));
    }
}
