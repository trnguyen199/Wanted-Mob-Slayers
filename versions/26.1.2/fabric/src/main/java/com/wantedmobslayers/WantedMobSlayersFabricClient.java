package com.wantedmobslayers;

import com.wantedmobslayers.client.BountyBoardScreen;
import com.wantedmobslayers.client.BountyHudOverlay;
import com.wantedmobslayers.fabric.FabricNetworking;
import com.wantedmobslayers.menu.BountyBoardMenu;
import com.wantedmobslayers.registry.ModRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.screens.MenuScreens;

/**
 * Fabric 26.1.2 ClientModInitializer entrypoint.
 */
public class WantedMobSlayersFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModRegistries.BOUNTY_BOARD_MENU.get(), BountyBoardScreen::new);

        ClientPlayNetworking.registerGlobalReceiver(FabricNetworking.BoardSyncPayload.TYPE, (payload, context) ->
                context.client().execute(() -> {
                    if (context.client().player != null
                            && context.client().player.containerMenu instanceof BountyBoardMenu menu) {
                        menu.updateOpenData(payload.openData());
                        if (context.client().screen instanceof BountyBoardScreen screen) {
                            screen.onSyncReceived();
                        }
                    }
                }));

        HudElementRegistry.addLast(Constants.id("bounty_hud"), (guiGraphics, deltaTracker) ->
                BountyHudOverlay.render(guiGraphics));
    }
}
